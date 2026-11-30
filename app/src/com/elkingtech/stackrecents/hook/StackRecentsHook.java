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

public class StackRecentsHook implements IXposedHookLoadPackage {
    private static final String TAG = "ElKingStackRecents";
    private static final long RELOAD_INTERVAL_MS = 2000L;

    private XSharedPreferences prefs;
    private long lastReloadAt = 0L;
    private boolean applying = false;

    private boolean enabled = true;
    private boolean symmetric = false;
    private boolean fadeBack = true;
    private int overlapPct = 42;
    private int scaleStepPct = 8;
    private int minScalePct = 74;
    private int fadeStepPct = 14;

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

        try {
            prefs = new XSharedPreferences(StackPrefs.PKG, StackPrefs.PREFS_NAME);
        } catch (Throwable ignored) {
            prefs = null;
        }
        reloadPrefs(true);
        Log.i(TAG, "Loaded RecentsView hook in " + pkg);

        XC_MethodHook curveHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                try {
                    if (applying) return;
                    if (param.thisObject instanceof ViewGroup) {
                        applyStackCurve((ViewGroup) param.thisObject);
                    }
                } catch (Throwable ignored) {}
            }
        };

        for (String m : new String[]{"updateCurveProperties", "updatePageOffsets", "onLayout"}) {
            try {
                XposedBridge.hookAllMethods(recentsCls, m, curveHook);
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
        if (!enabled) return;

        int parentW = recents.getWidth();
        if (parentW <= 0) return;

        applying = true;
        try {
            if (recents.getClipChildren()) {
                recents.setClipChildren(false);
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
                if (!child.getClass().getSimpleName().contains("TaskView")) continue;

                float center = (child.getLeft() + child.getRight()) * 0.5f;
                float norm = (center - scrollX - parentW * 0.5f) / (float) parentW;

                float scale;
                float tx;
                float alpha;
                float z;

                if (!symmetric) {
                    if (norm <= 0f) {
                        float d = -norm;
                        scale = Math.max(minSc, 1.0f - d * step);
                        tx = d * parentW * ov;
                        alpha = Math.max(0.32f, 1.0f - d * fade);
                        z = Math.max(0f, (24f - d * 4f) * density);
                    } else {
                        scale = Math.max(0.88f, 1.0f - norm * (step * 0.45f));
                        tx = -norm * parentW * (ov * 0.35f);
                        alpha = Math.max(0.65f, 1.0f - norm * (fade * 0.5f));
                        z = (24f + norm * 4f) * density;
                    }
                } else {
                    float d = Math.abs(norm);
                    scale = Math.max(minSc, 1.0f - d * step);
                    tx = -norm * parentW * ov;
                    alpha = Math.max(0.35f, 1.0f - d * fade);
                    z = Math.max(0f, (24f - d * 4f) * density);
                }

                child.setTranslationX(tx);
                child.setScaleX(scale);
                child.setScaleY(scale);
                child.setAlpha(alpha);
                child.setTranslationZ(z);
            }
        } finally {
            applying = false;
        }
    }

    private static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
