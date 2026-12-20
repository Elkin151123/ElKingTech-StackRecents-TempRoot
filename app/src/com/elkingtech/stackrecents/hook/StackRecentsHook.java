package com.elkingtech.stackrecents.hook;

import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import com.elkingtech.stackrecents.RomDetector;
import com.elkingtech.stackrecents.StackPrefs;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Set;

public class StackRecentsHook implements IXposedHookLoadPackage {
    private static final String TAG = "ElKingStackRecents";
    private static final long RELOAD_INTERVAL_MS = 2000L;
    private static final long LOG_INTERVAL_MS = 5000L;

    private static final String[] RECENTS_CANDIDATES = new String[]{
            "com.android.quickstep.views.RecentsView",
            "com.android.launcher3.views.TrLauncherRecentsView",
            "com.android.quickstep.views.LauncherRecentsView",
            "com.transsion.quickstep.views.RecentsView",
            "com.transsion.launcher3.quickstep.views.RecentsView",
            "com.transsion.xoslauncher.quickstep.views.RecentsView",
            "com.transsion.hilauncher.quickstep.views.RecentsView"
    };

    private static final String[] TASKVIEW_CANDIDATES = new String[]{
            "com.android.quickstep.views.TaskView",
            "com.transsion.views.TrTaskView",
            "com.transsion.quickstep.views.TaskView",
            "com.transsion.launcher3.quickstep.views.TaskView"
    };

    private XSharedPreferences prefs;
    private long lastReloadAt = 0L;
    private long lastLogAt = 0L;
    private boolean applying = false;
    private boolean wasStacked = false;
    private volatile boolean fallbackHookInstalled = false;

    private boolean enabled = true;
    private boolean symmetric = false;
    private boolean fadeBack = true;
    private boolean smartTransition = true;
    private int overlapPct = 80;
    private int scaleStepPct = 8;
    private int minScalePct = 70;
    private int fadeStepPct = 14;

    private final Set<Class<?>> hookedRecentsClasses = Collections.newSetFromMap(new IdentityHashMap<Class<?>, Boolean>());
    private final Set<Class<?>> hookedPagedClasses = Collections.newSetFromMap(new IdentityHashMap<Class<?>, Boolean>());
    private final IdentityHashMap<Class<?>, Boolean> taskViewClassCache = new IdentityHashMap<>();
    private final IdentityHashMap<Class<?>, Boolean> inspectedViewGroupClasses = new IdentityHashMap<>();
    private final IdentityHashMap<View, Float> lastWrittenTx = new IdentityHashMap<>();
    private final IdentityHashMap<View, Float> lastLauncherTx = new IdentityHashMap<>();

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (lpparam == null || lpparam.packageName == null) return;
        final String pkg = lpparam.packageName;
        if (StackPrefs.PKG.equals(pkg) || "android".equals(pkg) || "com.android.systemui".equals(pkg)) {
            return;
        }

        final ClassLoader cl = lpparam.classLoader;
        final Class<?> taskViewCls = findFirstClass(cl, TASKVIEW_CANDIDATES);

        try {
            if (prefs == null) {
                prefs = new XSharedPreferences(StackPrefs.PKG, StackPrefs.PREFS_NAME);
            }
        } catch (Throwable ignored) {
            prefs = null;
        }
        reloadPrefs(true);

        boolean matchedKnown = false;
        for (String clsName : RECENTS_CANDIDATES) {
            Class<?> cand = XposedHelpers.findClassIfExists(clsName, cl);
            if (cand != null) {
                attachRecentsHooks(cand, taskViewCls, cl, pkg, false);
                matchedKnown = true;
            }
        }

        if (!matchedKnown && !fallbackHookInstalled) {
            installDynamicDiscoveryHook(cl, taskViewCls, pkg);
        }
    }

    private void installDynamicDiscoveryHook(final ClassLoader cl, final Class<?> taskViewCls, final String pkg) {
        fallbackHookInstalled = true;
        String msg = "Installed dynamic Recents discovery v1.1.0-beta.2 in " + pkg
                + " [" + RomDetector.getSummary() + ", prefsReady=" + (prefs != null) + "]";
        Log.i(TAG, msg);
        XposedBridge.log("[" + TAG + "] " + msg);

        try {
            XposedBridge.hookAllMethods(ViewGroup.class, "dispatchDraw", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        if (applying || !(param.thisObject instanceof ViewGroup)) return;
                        ViewGroup vg = (ViewGroup) param.thisObject;
                        Class<?> cls = vg.getClass();
                        synchronized (hookedRecentsClasses) {
                            if (hookedRecentsClasses.contains(cls)) {
                                // Ya enganchado directamente; dispatchDraw propio de cls lo maneja
                                return;
                            }
                        }
                        Boolean knownMiss = inspectedViewGroupClasses.get(cls);
                        if (Boolean.FALSE.equals(knownMiss)) {
                            return;
                        }
                        if (vg.getWidth() <= 0 || isTaskView(vg, taskViewCls)) return;

                        boolean isRecents = nameLooksLikeRecents(cls) || hasTaskViewChild(vg, taskViewCls);
                        if (isRecents) {
                            attachRecentsHooks(cls, taskViewCls, cl, pkg, true);
                            applyStackCurve(vg, taskViewCls);
                        } else if (vg.getChildCount() > 0) {
                            inspectedViewGroupClasses.put(cls, Boolean.FALSE);
                        }
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
    }

    private void attachRecentsHooks(final Class<?> recentsCls, final Class<?> taskViewCls,
                                    ClassLoader cl, String pkg, boolean dynamic) {
        if (recentsCls == null) return;
        synchronized (hookedRecentsClasses) {
            if (!hookedRecentsClasses.add(recentsCls)) {
                return;
            }
        }

        String msg = (dynamic ? "Discovered RecentsView dynamically: " : "Loaded RecentsView hook v1.1.0-beta.2: ")
                + recentsCls.getName() + " in " + pkg
                + " [" + RomDetector.getSummary() + ", prefsReady=" + (prefs != null) + "]";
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

        // Engancha la superclase PagedView (AOSP o Transsion) si existe en la jerarquía
        Class<?> pagedViewCls = findPagedViewClass(recentsCls, cl);
        if (pagedViewCls != null && hookedPagedClasses.add(pagedViewCls)) {
            for (String m : new String[]{"computeScroll", "onScrollChanged"}) {
                try {
                    XposedBridge.hookAllMethods(pagedViewCls, m, new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                if (applying) return;
                                if (param.thisObject instanceof ViewGroup) {
                                    ViewGroup vg = (ViewGroup) param.thisObject;
                                    synchronized (hookedRecentsClasses) {
                                        if (!hookedRecentsClasses.contains(vg.getClass())) {
                                            boolean match = false;
                                            for (Class<?> rc : hookedRecentsClasses) {
                                                if (rc.isInstance(vg)) {
                                                    match = true;
                                                    break;
                                                }
                                            }
                                            if (!match) return;
                                        }
                                    }
                                    applyStackCurve(vg, taskViewCls);
                                }
                            } catch (Throwable ignored) {}
                        }
                    });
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

    private static Class<?> findFirstClass(ClassLoader cl, String[] names) {
        if (cl == null || names == null) return null;
        for (String name : names) {
            Class<?> c = XposedHelpers.findClassIfExists(name, cl);
            if (c != null) return c;
        }
        return null;
    }

    private static Class<?> findPagedViewClass(Class<?> recentsCls, ClassLoader cl) {
        Class<?> cur = recentsCls.getSuperclass();
        int depth = 0;
        while (cur != null && cur != ViewGroup.class && cur != Object.class && depth < 6) {
            if (cur.getSimpleName().toLowerCase(Locale.US).contains("pagedview")) {
                return cur;
            }
            cur = cur.getSuperclass();
            depth++;
        }
        return findFirstClass(cl, new String[]{
                "com.android.launcher3.PagedView",
                "com.transsion.launcher3.PagedView"
        });
    }

    private static boolean nameLooksLikeRecents(Class<?> cls) {
        Class<?> cur = cls;
        int depth = 0;
        while (cur != null && cur != ViewGroup.class && cur != Object.class && depth < 5) {
            String low = cur.getSimpleName().toLowerCase(Locale.US);
            if (low.contains("recentsview")) {
                return true;
            }
            cur = cur.getSuperclass();
            depth++;
        }
        return false;
    }

    private boolean hasTaskViewChild(ViewGroup vg, Class<?> taskViewCls) {
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = vg.getChildAt(i);
            if (child != null && isTaskView(child, taskViewCls)) {
                return true;
            }
        }
        return false;
    }

    private boolean isTaskView(View child, Class<?> taskViewCls) {
        if (child == null) return false;
        Class<?> cls = child.getClass();
        Boolean cached = taskViewClassCache.get(cls);
        if (cached != null) {
            return cached;
        }
        boolean match = (taskViewCls != null && taskViewCls.isInstance(child));
        if (!match) {
            Class<?> cur = cls;
            int depth = 0;
            while (cur != null && cur != View.class && cur != Object.class && depth < 4) {
                String low = cur.getSimpleName().toLowerCase(Locale.US);
                if (low.contains("taskview") || low.contains("recenttask")) {
                    match = true;
                    break;
                }
                cur = cur.getSuperclass();
                depth++;
            }
        }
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
        int[] rawLefts = new int[count];
        int minLeft = Integer.MAX_VALUE;
        int maxLeft = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            View child = recents.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE && isTaskView(child, taskViewCls)) {
                int l = child.getLeft();
                rawLefts[taskCount++] = l;
                if (l < minLeft) minLeft = l;
                if (l > maxLeft) maxLeft = l;
                if (firstCardW == 0 && child.getWidth() > 0) {
                    firstCardW = child.getWidth();
                }
            }
        }
        if (taskCount == 0) return;

        // Detecta layouts apilados (como Transsion X6886/HiOS 16) donde todos los TaskView comparten getLeft().
        boolean sameLeftLayout = (taskCount >= 2)
                && ((maxLeft - minLeft) <= Math.max(40, firstCardW / 3));

        float actualStepW = resolveActualStepWidth(rawLefts, taskCount, firstCardW, parentW);
        int screenW = recents.getResources().getDisplayMetrics().widthPixels;
        float recentsScaleX = recents.getScaleX();
        float renderedCardW = firstCardW * Math.abs(recentsScaleX);
        float fillRatio = (screenW > 0 && firstCardW > 0) ? (renderedCardW / (float) screenW) : 0.70f;

        float weight;
        if (!smartTransition || fillRatio <= 0.78f) {
            weight = 1.0f;
        } else if (fillRatio >= 0.975f) {
            weight = 0.0f;
        } else {
            float u = 1.0f - ((fillRatio - 0.78f) / 0.195f);
            weight = u * u * u * (u * (u * 6.0f - 15.0f) + 10.0f);
        }
        weight *= clamp01(recents.getAlpha());

        // Usamos getConfiguration().getLayoutDirection() para detectar idioma RTL real del sistema (árabe, etc.)
        // porque Transsion TrLauncherRecentsView fuerza View.LAYOUT_DIRECTION_RTL internamente incluso en español/inglés.
        boolean isRtl = (recents.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL);

        long now = SystemClock.uptimeMillis();
        if ((now - lastLogAt) >= LOG_INTERVAL_MS && firstCardW > 0) {
            lastLogAt = now;
            int sx = recents.getScrollX();
            StringBuilder diag = new StringBuilder();
            int shown = 0;
            for (int i = 0; i < count && shown < 3; i++) {
                View c = recents.getChildAt(i);
                if (c != null && c.getVisibility() == View.VISIBLE && isTaskView(c, taskViewCls)) {
                    Float lw = lastWrittenTx.get(c);
                    diag.append(" [").append(shown).append(":L=").append(c.getLeft())
                            .append(",tx=").append(Math.round(c.getTranslationX()))
                            .append(",lw=").append(lw == null ? "n" : Math.round(lw))
                            .append(",a=").append(Math.round(c.getAlpha() * 100)).append("]");
                    shown++;
                }
            }
            Log.i(TAG, "apply [" + RomDetector.getRomFlavor() + "]: ov=" + overlapPct
                    + " stepW=" + Math.round(actualStepW)
                    + " scaleX=" + recentsScaleX + " cardW=" + firstCardW
                    + " sx=" + sx + " w=" + weight + " tasks=" + taskCount
                    + " sameLeft=" + sameLeftLayout + diag.toString());
        }

        if (!enabled || weight <= 0.001f) {
            if (wasStacked) {
                wasStacked = false;
                applying = true;
                try {
                    for (int i = 0; i < count; i++) {
                        View child = recents.getChildAt(i);
                        if (child != null && isTaskView(child, taskViewCls)) {
                            child.setTranslationX(0f);
                            child.setScaleX(1f);
                            child.setScaleY(1f);
                            child.setAlpha(1f);
                            child.setTranslationZ(0f);
                            lastWrittenTx.remove(child);
                            lastLauncherTx.remove(child);
                            if (child instanceof ViewGroup) {
                                applyRearHeaderAlpha((ViewGroup) child, 1f, 0);
                            }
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
            float frontBias = 16f * density;
            float parentCenter = scrollX + parentW * 0.5f;
            int taskIdx = 0;

            for (int i = 0; i < count; i++) {
                View child = recents.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (!isTaskView(child, taskViewCls)) continue;

                int cardW = child.getWidth();
                int cardH = child.getHeight();
                if (cardW <= 0 || cardH <= 0) continue;

                child.setPivotX(cardW * 0.5f);
                child.setPivotY(cardH * 0.5f);

                float norm;
                float nativeTxForStack = 0f;
                boolean hasNativeTx = false;
                if (sameLeftLayout) {
                    // Launcher Transsion 17.3+ (X6886/HiOS) mueve los TaskView mediante translationX nativo con scrollX=0.
                    // Respetamos nativeTx 1:1 para no bloquear el deslizamiento del dedo y solo derivamos profundidad (norm).
                    float curTx = child.getTranslationX();
                    Float prevWritten = lastWrittenTx.get(child);
                    float nativeTx;
                    if (prevWritten == null || Math.abs(curTx - prevWritten) > 0.5f) {
                        nativeTx = curTx;
                        lastLauncherTx.put(child, curTx);
                    } else {
                        Float saved = lastLauncherTx.get(child);
                        nativeTx = (saved != null) ? saved : 0f;
                    }
                    nativeTxForStack = nativeTx;
                    hasNativeTx = true;
                    float leftStep = Math.max(80f, cardW * 0.22f);
                    float rightStep = Math.max(200f, cardW * 0.80f);
                    if (nativeTx < 0f) {
                        norm = clampFloat(nativeTx / leftStep, -5.0f, 0.0f);
                    } else if (nativeTx > 0f) {
                        norm = clampFloat(nativeTx / rightStep, 0.0f, 5.0f);
                    } else {
                        norm = 0f;
                    }
                } else {
                    float center = (child.getLeft() + child.getRight()) * 0.5f;
                    norm = clampFloat((center - parentCenter) / actualStepW, -5.0f, 5.0f);
                }
                taskIdx++;
                if (isRtl && !hasNativeTx) {
                    norm = -norm;
                }

                float ty = Math.abs(child.getTranslationY());
                boolean swipingDismiss = (ty > 8f * density);
                float swipeDecay = swipingDismiss
                        ? clamp01(1f - ((ty - 8f * density) / (cardH * 0.42f)))
                        : 1f;
                float effW = weight * swipeDecay;

                float targetScale;
                float targetTx;
                float targetAlpha;
                float targetZ;

                if (hasNativeTx) {
                    // Mantiene intacto el arrastre hacia la derecha y modula solo el abanico trasero con ov.
                    float fanFactor = clampFloat(1.0f + (0.80f - ov) * 2.0f, 0.55f, 1.85f);
                    targetTx = (nativeTxForStack < 0f) ? (nativeTxForStack * fanFactor) : nativeTxForStack;
                    float d = Math.abs(norm);
                    float backScale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
                    float backAlpha = fadeBack ? Math.max(0.28f, (float) Math.pow(1.0 - fade, d)) : 1.0f;
                    targetScale = (nativeTxForStack < 0f) ? backScale : 1.0f;
                    targetAlpha = (nativeTxForStack < 0f) ? backAlpha : 1.0f;
                    targetZ = (nativeTxForStack < 0f)
                            ? Math.max(0f, (12f - d * 2.5f) * density)
                            : Math.min(18f * density, (12f + d * 2.5f) * density);
                } else if (!symmetric) {
                    float dLeft = Math.max(0f, -norm);
                    float leftScale = Math.max(minSc, (float) Math.pow(1.0 - step, dLeft));
                    // En sameLeftLayout las tarjetas parten en la misma X: desplazamos hacia la izquierda por (1 - ov).
                    float leftTx = sameLeftLayout
                            ? (frontBias - dLeft * actualStepW * (1f - ov))
                            : (frontBias + dLeft * actualStepW * ov);
                    float leftAlpha = fadeBack ? Math.max(0.28f, (float) Math.pow(1.0 - fade, dLeft)) : 1.0f;
                    float leftZ = Math.max(0f, (12f - dLeft * 2.5f) * density);

                    float dRight = Math.max(0f, norm);
                    float rightScale = Math.min(1.03f, 1.0f + Math.min(dRight, 1.0f) * 0.015f);
                    float rightTx = frontBias + dRight * (18f * density);
                    float rightAlpha = 1.0f;
                    float rightZ = Math.min(18f * density, (12f + dRight * 2.5f) * density);

                    float blend = smoothstep(-0.35f, 0.35f, norm);
                    targetScale = lerp(leftScale, rightScale, blend);
                    targetTx = lerp(leftTx, rightTx, blend);
                    targetAlpha = lerp(leftAlpha, rightAlpha, blend);
                    targetZ = lerp(leftZ, rightZ, blend);
                } else {
                    float d = Math.abs(norm);
                    targetScale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
                    float symStep = sameLeftLayout ? (1f - ov) : ov;
                    float symDir = sameLeftLayout ? (norm >= 0f ? 1f : -1f) : (norm >= 0f ? -1f : 1f);
                    targetTx = symDir * d * actualStepW * symStep;
                    targetAlpha = fadeBack ? Math.max(0.30f, (float) Math.pow(1.0 - fade, d)) : 1.0f;
                    targetZ = Math.max(0f, (12f - d * 2.5f) * density);
                }

                if (isRtl && !hasNativeTx) {
                    targetTx = -targetTx;
                }

                float appliedTx = hasNativeTx ? targetTx : (targetTx * effW);
                child.setTranslationX(appliedTx);
                if (sameLeftLayout) {
                    lastWrittenTx.put(child, appliedTx);
                }
                float finalScale = 1.0f + (targetScale - 1.0f) * effW;
                child.setScaleX(finalScale);
                child.setScaleY(finalScale);
                if (fadeBack && !swipingDismiss) {
                    child.setAlpha(1.0f + (targetAlpha - 1.0f) * effW);
                }
                child.setTranslationZ(targetZ * effW);

                // Evita que la cabecera de la tarjeta trasera (icon_text_collapsed) se encime en layouts apilados.
                if (sameLeftLayout && child instanceof ViewGroup) {
                    float rearFade = (nativeTxForStack < 0f)
                            ? clamp01(1f - smoothstep(0.15f, 0.55f, Math.abs(norm)))
                            : 1f;
                    float headerAlpha = lerp(1f, rearFade, effW);
                    applyRearHeaderAlpha((ViewGroup) child, headerAlpha, 0);
                }
            }
        } finally {
            applying = false;
        }
    }

    private static void applyRearHeaderAlpha(ViewGroup vg, float alpha, int depth) {
        if (vg == null || depth > 3) return;
        int n = vg.getChildCount();
        for (int i = 0; i < n; i++) {
            View c = vg.getChildAt(i);
            if (c == null) continue;
            int id = c.getId();
            if (id != View.NO_ID) {
                try {
                    String name = c.getResources().getResourceEntryName(id);
                    if (name != null) {
                        String low = name.toLowerCase(Locale.US);
                        if (low.contains("icon_text") || low.contains("small_window") || low.contains("task_icon")) {
                            c.setAlpha(alpha);
                            continue;
                        }
                    }
                } catch (Throwable ignored) {}
            }
            if (c instanceof ViewGroup && depth < 3) {
                applyRearHeaderAlpha((ViewGroup) c, alpha, depth + 1);
            }
        }
    }

    private static float resolveActualStepWidth(int[] rawLefts, int taskCount, int firstCardW, int parentW) {
        float fallback = Math.max(firstCardW * 1.07f, parentW * 0.65f);
        if (taskCount < 2) return fallback;
        int[] sorted = Arrays.copyOf(rawLefts, taskCount);
        Arrays.sort(sorted);
        int[] diffs = new int[taskCount - 1];
        int diffCount = 0;
        for (int i = 0; i < taskCount - 1; i++) {
            int d = sorted[i + 1] - sorted[i];
            if (d > Math.max(40, firstCardW / 3)) {
                diffs[diffCount++] = d;
            }
        }
        if (diffCount == 0) return fallback;
        Arrays.sort(diffs, 0, diffCount);
        return (float) diffs[diffCount / 2];
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = clamp01((x - edge0) / (edge1 - edge0));
        return t * t * (3.0f - 2.0f * t);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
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
