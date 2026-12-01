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
import java.util.Collections;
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
    private int overlapPct = 80;
    private int scaleStepPct = 8;
    private int minScalePct = 70;
    private int fadeStepPct = 14;

    private final Set<Class<?>> hookedRecentsClasses = Collections.newSetFromMap(new IdentityHashMap<Class<?>, Boolean>());
    private final IdentityHashMap<Class<?>, Boolean> taskViewClassCache = new IdentityHashMap<>();

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (lpparam == null || lpparam.packageName == null) return;
        String pkg = lpparam.packageName;
        if (StackPrefs.PKG.equals(pkg) || "android".equals(pkg) || "com.android.systemui".equals(pkg)) {
            return;
        }

        final Class<?> recentsCls = XposedHelpers.findClassIfExists(
                "com.android.quickstep.views.RecentsView", lpparam.classLoader);
        if (recentsCls == null) {
            return;
        }
        if (!hookedRecentsClasses.add(recentsCls)) {
            return;
        }

        final Class<?> taskViewCls = XposedHelpers.findClassIfExists(
                "com.android.quickstep.views.TaskView", lpparam.classLoader);

        try {
            if (prefs == null) {
                prefs = new XSharedPreferences(StackPrefs.PKG, StackPrefs.PREFS_NAME);
            }
        } catch (Throwable ignored) {
            prefs = null;
        }
        reloadPrefs(true);
        String msg = "Loaded RecentsView hook v1.0.4 in " + pkg + " (prefsReady=" + (prefs != null) + ")";
        Log.i(TAG, msg);
        XposedBridge.log("[" + TAG + "] " + msg);

        XC_MethodHook afterCurveHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                try {
                    if (applying) return;
                    if (recentsCls.isInstance(param.thisObject) && param.thisObject instanceof ViewGroup) {
                        applyStackCurve((ViewGroup) param.thisObject, taskViewCls);
                    }
                } catch (Throwable ignored) {}
            }
        };

        for (String m : new String[]{"updateCurveProperties", "updatePageOffsets", "onLayout", "onScrollChanged", "computeScrollHelper"}) {
            try {
                XposedBridge.hookAllMethods(recentsCls, m, afterCurveHook);
            } catch (Throwable ignored) {}
        }

        Class<?> pagedViewCls = XposedHelpers.findClassIfExists(
                "com.android.launcher3.PagedView", lpparam.classLoader);
        if (pagedViewCls != null) {
            for (String m : new String[]{"computeScroll", "onScrollChanged"}) {
                try {
                    XposedBridge.hookAllMethods(pagedViewCls, m, afterCurveHook);
                } catch (Throwable ignored) {}
            }
        }

        XC_MethodHook beforeDrawHook = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                try {
                    if (applying) return;
                    if (recentsCls.isInstance(param.thisObject) && param.thisObject instanceof ViewGroup) {
                        applyStackCurve((ViewGroup) param.thisObject, taskViewCls);
                    }
                } catch (Throwable ignored) {}
            }
        };

        try {
            XposedBridge.hookAllMethods(recentsCls, "dispatchDraw", beforeDrawHook);
        } catch (Throwable ignored) {}
    }

    private boolean isTaskView(View child, Class<?> taskViewCls) {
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
            overlapPct = clampInt(prefs.getInt(StackPrefs.KEY_OVERLAP_PCT, 80), 30, 92);
            scaleStepPct = clampInt(prefs.getInt(StackPrefs.KEY_SCALE_STEP_PCT, 8), 2, 18);
            minScalePct = clampInt(prefs.getInt(StackPrefs.KEY_MIN_SCALE_PCT, 70), 50, 92);
            fadeStepPct = clampInt(prefs.getInt(StackPrefs.KEY_FADE_STEP_PCT, 14), 0, 30);
        } catch (Throwable ignored) {}
    }

    private void applyStackCurve(ViewGroup recents, Class<?> taskViewCls) {
        reloadPrefs(false);

        int parentW = recents.getWidth();
        if (parentW <= 0) return;

        int count = recents.getChildCount();
        int firstCardW = 0;
        int taskCount = 0;
        for (int i = 0; i < count; i++) {
            View child = recents.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE && isTaskView(child, taskViewCls)) {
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
        if ((now - lastLogAt) >= LOG_INTERVAL_MS && firstCardW > 0) {
            lastLogAt = now;
            Log.i(TAG, "apply: ov=" + overlapPct + " scaleX=" + recentsScaleX
                    + " cardW=" + firstCardW + " fill=" + fillRatio
                    + " w=" + weight + " tasks=" + taskCount + " scrollX=" + recents.getScrollX());
        }

        if (!enabled || weight <= 0.001f) {
            if (wasStacked) {
                wasStacked = false;
                applying = true;
                try {
                    for (int i = 0; i < count; i++) {
                        View child = recents.getChildAt(i);
                        if (child != null && isTaskView(child, taskViewCls)) {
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
                if (!isTaskView(child, taskViewCls)) continue;

                int cardW = child.getWidth();
                int cardH = child.getHeight();
                if (cardW <= 0 || cardH <= 0) continue;

                child.setPivotX(cardW * 0.5f);
                child.setPivotY(cardH * 0.5f);

                float stepW = Math.max((float) cardW * 1.07f, parentW * 0.65f);
                float center = (child.getLeft() + child.getRight()) * 0.5f;
                float norm = clampFloat((center - scrollX - parentW * 0.5f) / stepW, -5.0f, 5.0f);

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
                    // Slight rightward framing bias (+18dp) on active card so 3+ left cards peek cleanly
                    float frontBias = 18f * density;
                    if (norm <= 0f) {
                        float d = -norm;
                        targetScale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
                        // Visual center spacing = stepW * (1 - ov) + mild fan compression for deep cards
                        targetTx = frontBias + d * stepW * ov;
                        targetAlpha = fadeBack ? Math.max(0.28f, (float) Math.pow(1.0 - fade, d)) : 1.0f;
                        targetZ = Math.max(0f, (12f - d * 2.5f) * density);
                    } else {
                        float d = norm;
                        targetScale = Math.min(1.03f, 1.0f + Math.min(d, 1.0f) * 0.015f);
                        targetTx = frontBias + d * (18f * density);
                        targetAlpha = 1.0f;
                        targetZ = Math.min(18f * density, (12f + d * 2.5f) * density);
                    }
                } else {
                    float d = Math.abs(norm);
                    targetScale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
                    targetTx = (norm >= 0f ? -1f : 1f) * d * stepW * ov;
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
