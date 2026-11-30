package com.elkingtech.stackrecents.hook;

import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import com.elkingtech.stackrecents.StackPrefs;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class StackRecentsHook implements IXposedHookLoadPackage {
    private static final String TAG = "ElKingStackRecents";
    private static final long RELOAD_INTERVAL_MS = 2000L;

    private XSharedPreferences prefs;
    private long lastReloadAt = 0L;
    private boolean applying = false;
    private boolean wasStacked = false;

    private boolean enabled = true;
    private boolean symmetric = false;
    private boolean fadeBack = true;
    private int overlapPct = 42;
    private int scaleStepPct = 8;
    private int minScalePct = 74;
    private int fadeStepPct = 14;

    private Class<?> recentsCls;
    private Class<?> taskViewCls;

    private boolean reflectionInitDone = false;
    private Method getFullscreenProgressMethod;
    private Field fullscreenProgressField;
    private Field taskModalnessField;
    private Field overviewEnabledField;
    private Field animatedFloatValueField;
    private Class<?> cachedWrapperCls;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (lpparam == null || lpparam.packageName == null) return;
        String pkg = lpparam.packageName;
        if (StackPrefs.PKG.equals(pkg) || "android".equals(pkg) || "com.android.systemui".equals(pkg)) {
            return;
        }

        recentsCls = XposedHelpers.findClassIfExists(
                "com.android.quickstep.views.RecentsView", lpparam.classLoader);
        if (recentsCls == null) {
            return;
        }
        taskViewCls = XposedHelpers.findClassIfExists(
                "com.android.quickstep.views.TaskView", lpparam.classLoader);

        try {
            prefs = new XSharedPreferences(StackPrefs.PKG, StackPrefs.PREFS_NAME);
        } catch (Throwable ignored) {
            prefs = null;
        }
        reloadPrefs(true);
        Log.i(TAG, "Loaded RecentsView hook v1.0.1 in " + pkg);

        XC_MethodHook afterCurveHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                try {
                    if (applying) return;
                    if (recentsCls.isInstance(param.thisObject) && param.thisObject instanceof ViewGroup) {
                        applyStackCurve((ViewGroup) param.thisObject);
                    }
                } catch (Throwable ignored) {}
            }
        };

        for (String m : new String[]{"updatePageOffsets", "updateCurveProperties", "computeScroll"}) {
            try {
                XposedBridge.hookAllMethods(recentsCls, m, afterCurveHook);
            } catch (Throwable ignored) {}
        }

        // Hook dispatchDraw right before every rendered frame so Launcher3/XOSLauncher
        // MultiPropertyFactory / scroll animations cannot snap cards back to normal.
        try {
            XposedBridge.hookAllMethods(ViewGroup.class, "dispatchDraw", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        if (applying) return;
                        if (recentsCls.isInstance(param.thisObject) && param.thisObject instanceof ViewGroup) {
                            applyStackCurve((ViewGroup) param.thisObject);
                        }
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
    }

    private void initReflectionOnce(Class<?> targetCls) {
        if (reflectionInitDone) return;
        reflectionInitDone = true;

        Class<?> cur = targetCls;
        while (cur != null && cur != ViewGroup.class && cur != Object.class) {
            if (getFullscreenProgressMethod == null) {
                try {
                    Method m = cur.getDeclaredMethod("getFullscreenProgress");
                    m.setAccessible(true);
                    getFullscreenProgressMethod = m;
                } catch (Throwable ignored) {}
            }
            if (fullscreenProgressField == null) {
                try {
                    Field f = cur.getDeclaredField("mFullscreenProgress");
                    f.setAccessible(true);
                    fullscreenProgressField = f;
                } catch (Throwable ignored) {}
            }
            if (taskModalnessField == null) {
                try {
                    Field f = cur.getDeclaredField("mTaskModalness");
                    f.setAccessible(true);
                    taskModalnessField = f;
                } catch (Throwable ignored) {}
            }
            if (overviewEnabledField == null) {
                for (String name : new String[]{"mOverviewStateEnabled", "mInOverviewState"}) {
                    try {
                        Field f = cur.getDeclaredField(name);
                        f.setAccessible(true);
                        overviewEnabledField = f;
                        break;
                    } catch (Throwable ignored) {}
                }
            }
            cur = cur.getSuperclass();
        }
    }

    private float readFloatOrAnimated(Object host, Field field, float fallback) {
        if (host == null || field == null) return fallback;
        try {
            Object val = field.get(host);
            if (val instanceof Number) {
                return ((Number) val).floatValue();
            }
            if (val != null) {
                Class<?> vc = val.getClass();
                if (cachedWrapperCls != vc || animatedFloatValueField == null) {
                    cachedWrapperCls = vc;
                    animatedFloatValueField = null;
                    Class<?> walk = vc;
                    while (walk != null && walk != Object.class) {
                        for (String fname : new String[]{"value", "mValue"}) {
                            try {
                                Field vf = walk.getDeclaredField(fname);
                                vf.setAccessible(true);
                                animatedFloatValueField = vf;
                                break;
                            } catch (Throwable ignored) {}
                        }
                        if (animatedFloatValueField != null) break;
                        walk = walk.getSuperclass();
                    }
                }
                if (animatedFloatValueField != null) {
                    Object inner = animatedFloatValueField.get(val);
                    if (inner instanceof Number) {
                        return ((Number) inner).floatValue();
                    }
                }
            }
        } catch (Throwable ignored) {}
        return fallback;
    }

    private float readFullscreenProgress(Object recents) {
        if (overviewEnabledField != null) {
            try {
                Object inOv = overviewEnabledField.get(recents);
                if (inOv instanceof Boolean && !((Boolean) inOv)) {
                    return 1.0f;
                }
            } catch (Throwable ignored) {}
        }
        if (getFullscreenProgressMethod != null) {
            try {
                Object res = getFullscreenProgressMethod.invoke(recents);
                if (res instanceof Number) {
                    return ((Number) res).floatValue();
                }
            } catch (Throwable ignored) {}
        }
        return readFloatOrAnimated(recents, fullscreenProgressField, 0f);
    }

    private float readTaskModalness(Object recents) {
        return readFloatOrAnimated(recents, taskModalnessField, 0f);
    }

    private boolean isTaskView(View child) {
        if (child == null) return false;
        if (taskViewCls != null) {
            return taskViewCls.isInstance(child);
        }
        return child.getClass().getSimpleName().contains("TaskView");
    }

    private void reloadPrefs(boolean force) {
        long now = SystemClock.uptimeMillis();
        if (!force && (now - lastReloadAt) < RELOAD_INTERVAL_MS) {
            return;
        }
        lastReloadAt = now;
        if (prefs == null) return;
        try {
            prefs.reload();
            enabled = prefs.getBoolean(StackPrefs.KEY_ENABLED, true);
            symmetric = prefs.getBoolean(StackPrefs.KEY_SYMMETRIC, false);
            fadeBack = prefs.getBoolean(StackPrefs.KEY_FADE_BACK, true);
            overlapPct = clampInt(prefs.getInt(StackPrefs.KEY_OVERLAP_PCT, 42), 15, 68);
            scaleStepPct = clampInt(prefs.getInt(StackPrefs.KEY_SCALE_STEP_PCT, 8), 2, 18);
            minScalePct = clampInt(prefs.getInt(StackPrefs.KEY_MIN_SCALE_PCT, 74), 55, 92);
            fadeStepPct = clampInt(prefs.getInt(StackPrefs.KEY_FADE_STEP_PCT, 14), 0, 30);
        } catch (Throwable ignored) {}
    }

    private void applyStackCurve(ViewGroup recents) {
        reloadPrefs(false);
        initReflectionOnce(recents.getClass());

        float fs = clamp01(readFullscreenProgress(recents));
        float modal = clamp01(readTaskModalness(recents));
        float transition = Math.max(fs, modal);

        float weight;
        if (transition >= 0.35f) {
            weight = 0f;
        } else {
            float t = 1.0f - (transition / 0.35f);
            weight = t * t * (3.0f - 2.0f * t);
        }

        if (!enabled || weight <= 0.001f) {
            if (wasStacked) {
                wasStacked = false;
                applying = true;
                try {
                    int count = recents.getChildCount();
                    for (int i = 0; i < count; i++) {
                        View child = recents.getChildAt(i);
                        if (child != null && isTaskView(child)) {
                            child.setTranslationZ(0f);
                        }
                    }
                } finally {
                    applying = false;
                }
            }
            return;
        }

        int parentW = recents.getWidth();
        if (parentW <= 0) return;

        wasStacked = true;
        applying = true;
        try {
            if (recents.getClipChildren()) {
                recents.setClipChildren(false);
            }
            if (recents.getClipToPadding()) {
                recents.setClipToPadding(false);
            }

            int scrollX = recents.getScrollX();
            float density = recents.getResources().getDisplayMetrics().density;
            float ov = overlapPct / 100f;
            float step = scaleStepPct / 100f;
            float minSc = minScalePct / 100f;
            float fade = fadeBack ? (fadeStepPct / 100f) : 0f;

            int count = recents.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = recents.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (!isTaskView(child)) continue;

                int cardW = child.getWidth();
                int cardH = child.getHeight();
                if (cardW <= 0 || cardH <= 0) continue;

                child.setPivotX(cardW * 0.5f);
                child.setPivotY(cardH * 0.5f);

                float stepW = Math.max((float) cardW, parentW * 0.65f);
                float center = (child.getLeft() + child.getRight()) * 0.5f;
                float norm = clampFloat((center - scrollX - parentW * 0.5f) / stepW, -4.5f, 4.5f);

                float ty = Math.abs(child.getTranslationY());
                float swipeFade = (ty > 12f * density)
                        ? clamp01(1f - ((ty - 12f * density) / (cardH * 0.45f)))
                        : 1f;
                float effW = weight * swipeFade;

                float targetScale;
                float targetTx;
                float targetAlpha;
                float targetZ;

                if (!symmetric) {
                    if (norm <= 0f) {
                        float d = -norm;
                        float smoothD = (float) (d / (1.0 + 0.14 * d));
                        targetScale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
                        targetTx = smoothD * stepW * ov;
                        targetAlpha = fadeBack ? Math.max(0.28f, (float) Math.pow(1.0 - fade, d)) : 1.0f;
                        targetZ = Math.max(0f, (10f - d * 2.2f) * density);
                    } else {
                        float d = norm;
                        targetScale = Math.min(1.03f, 1.0f + Math.min(d, 1.0f) * 0.015f);
                        targetTx = -d * stepW * (ov * 0.18f);
                        targetAlpha = 1.0f;
                        targetZ = Math.min(16f * density, (10f + d * 2.2f) * density);
                    }
                } else {
                    float d = Math.abs(norm);
                    float smoothD = (float) (d / (1.0 + 0.14 * d));
                    targetScale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
                    targetTx = (norm >= 0f ? -1f : 1f) * smoothD * stepW * ov;
                    targetAlpha = fadeBack ? Math.max(0.30f, (float) Math.pow(1.0 - fade, d)) : 1.0f;
                    targetZ = Math.max(0f, (10f - d * 2.2f) * density);
                }

                child.setTranslationX(targetTx * effW);
                float finalScale = 1.0f + (targetScale - 1.0f) * effW;
                child.setScaleX(finalScale);
                child.setScaleY(finalScale);
                if (fadeBack) {
                    child.setAlpha(1.0f + (targetAlpha - 1.0f) * effW);
                }
                child.setTranslationZ(targetZ * effW);
            }
        } finally {
            applying = false;
        }
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static float clampFloat(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
