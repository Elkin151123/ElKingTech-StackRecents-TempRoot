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
import java.util.IdentityHashMap;
import java.util.Set;

public class StackRecentsHook implements IXposedHookLoadPackage {
    private static final String TAG = "ElKingStackRecents";
    private static final long RELOAD_INTERVAL_MS = 2000L;
    private static final long LOG_INTERVAL_MS = 5000L;

    private XSharedPreferences prefs;
    private long lastReloadAt = 0L;
    private long lastLogAt = 0L;
    private boolean applying = false;
    private boolean wasStacked = false;

    private boolean enabled = true;
    private boolean symmetric = false;
    private boolean fadeBack = true;
    private boolean smartTransition = true;
    private int overlapPct = 48;
    private int scaleStepPct = 8;
    private int minScalePct = 74;
    private int fadeStepPct = 14;

    private Class<?> recentsCls;
    private Class<?> taskViewCls;
    private final IdentityHashMap<Class<?>, Boolean> taskViewClassCache = new IdentityHashMap<>();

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
        Log.i(TAG, "Loaded RecentsView hook v1.0.3 in " + pkg);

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

        for (String m : new String[]{"updateCurveProperties", "updatePageOffsets", "computeScroll", "onLayout"}) {
            try {
                XposedBridge.hookAllMethods(recentsCls, m, afterCurveHook);
            } catch (Throwable ignored) {}
        }

        try {
            XposedBridge.hookAllMethods(View.class, "onScrollChanged", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        if (applying) return;
                        if (recentsCls.isInstance(param.thisObject) && param.thisObject instanceof ViewGroup) {
                            applyStackCurve((ViewGroup) param.thisObject);
                        }
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}

        XC_MethodHook beforeDrawHook = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                try {
                    if (applying) return;
                    if (recentsCls.isInstance(param.thisObject) && param.thisObject instanceof ViewGroup) {
                        applyStackCurve((ViewGroup) param.thisObject);
                    }
                } catch (Throwable ignored) {}
            }
        };

        boolean hookedDispatchDraw = false;
        Class<?> walk = recentsCls;
        while (walk != null && walk != ViewGroup.class && walk != View.class && walk != Object.class) {
            try {
                Set<?> hooked = XposedBridge.hookAllMethods(walk, "dispatchDraw", beforeDrawHook);
                if (hooked != null && !hooked.isEmpty()) {
                    hookedDispatchDraw = true;
                }
            } catch (Throwable ignored) {}
            walk = walk.getSuperclass();
        }
        if (!hookedDispatchDraw) {
            try {
                XposedBridge.hookAllMethods(ViewGroup.class, "dispatchDraw", beforeDrawHook);
            } catch (Throwable ignored) {}
        }
    }

    private boolean isTaskView(View child) {
        if (child == null) return false;
        Class<?> cls = child.getClass();
        Boolean cached = taskViewClassCache.get(cls);
        if (cached != null) {
            return cached;
        }
        boolean match = (taskViewCls != null && taskViewCls.isInstance(child))
                || cls.getSimpleName().contains("TaskView");
        taskViewClassCache.put(cls, match);
        return match;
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
            smartTransition = prefs.getBoolean(StackPrefs.KEY_SMART_TRANSITION, true);
            overlapPct = clampInt(prefs.getInt(StackPrefs.KEY_OVERLAP_PCT, 48), 15, 72);
            scaleStepPct = clampInt(prefs.getInt(StackPrefs.KEY_SCALE_STEP_PCT, 8), 2, 18);
            minScalePct = clampInt(prefs.getInt(StackPrefs.KEY_MIN_SCALE_PCT, 74), 55, 92);
            fadeStepPct = clampInt(prefs.getInt(StackPrefs.KEY_FADE_STEP_PCT, 14), 0, 30);
        } catch (Throwable ignored) {}
    }

    private void applyStackCurve(ViewGroup recents) {
        reloadPrefs(false);

        int parentW = recents.getWidth();
        if (parentW <= 0) return;

        int count = recents.getChildCount();
        int firstCardW = 0;
        int taskCount = 0;
        for (int i = 0; i < count; i++) {
            View child = recents.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE && isTaskView(child)) {
                taskCount++;
                if (firstCardW == 0 && child.getWidth() > 0) {
                    firstCardW = child.getWidth();
                }
            }
        }

        int screenW = recents.getResources().getDisplayMetrics().widthPixels;
        float recentsScaleX = recents.getScaleX();
        float renderedCardW = firstCardW * Math.abs(recentsScaleX);
        float fillRatio = (screenW > 0 && firstCardW > 0) ? (renderedCardW / (float) screenW) : 0.70f;

        float weight;
        if (!smartTransition || fillRatio <= 0.93f) {
            weight = 1.0f;
        } else if (fillRatio >= 0.995f) {
            weight = 0.0f;
        } else {
            float t = 1.0f - ((fillRatio - 0.93f) / 0.065f);
            weight = t * t * (3.0f - 2.0f * t);
        }

        long now = SystemClock.uptimeMillis();
        if ((now - lastLogAt) >= LOG_INTERVAL_MS) {
            lastLogAt = now;
            Log.i(TAG, "apply: scaleX=" + recentsScaleX + " parentW=" + parentW
                    + " cardW=" + firstCardW + " fill=" + fillRatio
                    + " w=" + weight + " tasks=" + taskCount);
        }

        if (!enabled || weight <= 0.001f) {
            if (wasStacked) {
                wasStacked = false;
                applying = true;
                try {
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

            for (int i = 0; i < count; i++) {
                View child = recents.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (!isTaskView(child)) continue;

                int cardW = child.getWidth();
                int cardH = child.getHeight();
                if (cardW <= 0 || cardH <= 0) continue;

                child.setPivotX(cardW * 0.5f);
                child.setPivotY(cardH * 0.5f);

                float center = (child.getLeft() + child.getRight()) * 0.5f;
                float norm = clampFloat((center - scrollX - parentW * 0.5f) / (float) parentW, -4.5f, 4.5f);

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
                        float smoothD = (float) (d / (1.0 + 0.10 * d));
                        targetScale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
                        targetTx = smoothD * parentW * ov;
                        targetAlpha = fadeBack ? Math.max(0.28f, (float) Math.pow(1.0 - fade, d)) : 1.0f;
                        targetZ = Math.max(0f, (12f - d * 2.5f) * density);
                    } else {
                        float d = norm;
                        targetScale = Math.min(1.03f, 1.0f + Math.min(d, 1.0f) * 0.015f);
                        targetTx = -d * parentW * (ov * 0.20f);
                        targetAlpha = 1.0f;
                        targetZ = Math.min(18f * density, (12f + d * 2.5f) * density);
                    }
                } else {
                    float d = Math.abs(norm);
                    float smoothD = (float) (d / (1.0 + 0.10 * d));
                    targetScale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
                    targetTx = (norm >= 0f ? -1f : 1f) * smoothD * parentW * ov;
                    targetAlpha = fadeBack ? Math.max(0.30f, (float) Math.pow(1.0 - fade, d)) : 1.0f;
                    targetZ = Math.max(0f, (12f - d * 2.5f) * density);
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
