package com.elkingtech.stackrecents.hook;

import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import com.elkingtech.stackrecents.RecentsCurveEngine;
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
    private int recentsStyle = StackPrefs.DEF_RECENTS_STYLE;
    private int tiltIntensityPct = StackPrefs.DEF_TILT_INTENSITY_PCT;
    private boolean miniMode = false;
    private int backBlurPx = StackPrefs.DEF_BACK_BLUR_PX;
    private boolean hideRearHeaders = true;
    private boolean reverseStack = false;

    private final Set<Class<?>> hookedRecentsClasses = Collections.newSetFromMap(new IdentityHashMap<Class<?>, Boolean>());
    private final Set<Class<?>> hookedPagedClasses = Collections.newSetFromMap(new IdentityHashMap<Class<?>, Boolean>());
    private final IdentityHashMap<Class<?>, Boolean> taskViewClassCache = new IdentityHashMap<>();
    private final IdentityHashMap<Class<?>, Boolean> inspectedViewGroupClasses = new IdentityHashMap<>();
    private final IdentityHashMap<View, Float> lastWrittenTx = new IdentityHashMap<>();
    private final IdentityHashMap<View, Float> lastLauncherTx = new IdentityHashMap<>();
    private final IdentityHashMap<View, Float> lastWrittenTy = new IdentityHashMap<>();
    private final IdentityHashMap<View, Float> lastLauncherTy = new IdentityHashMap<>();
    // Cachés de cámara y clipping para evitar llamadas repetidas y restaurar estado original del Launcher.
    private final IdentityHashMap<View, Float> origCameraDistance = new IdentityHashMap<>();
    private final IdentityHashMap<View, Float> lastCameraDistance = new IdentityHashMap<>();
    private final IdentityHashMap<ViewGroup, Boolean> origClipChildren = new IdentityHashMap<>();
    private final IdentityHashMap<ViewGroup, Boolean> origClipToPadding = new IdentityHashMap<>();
    // Caché Zero-GC de desenfoque por radio entero (1..MAX_BACK_BLUR_PX) para tarjetas traseras.
    private final RenderEffect[] blurEffectCache = new RenderEffect[StackPrefs.MAX_BACK_BLUR_PX + 1];
    private final IdentityHashMap<View, Integer> lastBlurRadius = new IdentityHashMap<>();
    // Instancia reutilizable Zero-GC para evaluar la curva por tarjeta.
    private final RecentsCurveEngine.CardTransform cardTransform = new RecentsCurveEngine.CardTransform();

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
        String msg = "Installed dynamic Recents discovery v1.2.0-beta.2 in " + pkg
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

        String msg = (dynamic ? "Discovered RecentsView dynamically: " : "Loaded RecentsView hook v1.2.0-beta.2: ")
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
            recentsStyle = clampInt(
                    prefs.getInt(StackPrefs.KEY_RECENTS_STYLE, StackPrefs.DEF_RECENTS_STYLE),
                    0, StackPrefs.RECENTS_STYLE_COUNT - 1);
            tiltIntensityPct = clampInt(
                    prefs.getInt(StackPrefs.KEY_TILT_INTENSITY_PCT, StackPrefs.DEF_TILT_INTENSITY_PCT),
                    0, 100);
            miniMode = prefs.getBoolean(StackPrefs.KEY_MINI_MODE, false);
            backBlurPx = clampInt(
                    prefs.getInt(StackPrefs.KEY_BACK_BLUR_PX, StackPrefs.DEF_BACK_BLUR_PX),
                    0, StackPrefs.MAX_BACK_BLUR_PX);
            hideRearHeaders = prefs.getBoolean(StackPrefs.KEY_HIDE_REAR_HEADERS, true);
            reverseStack = prefs.getBoolean(StackPrefs.KEY_REVERSE_STACK, false);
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
                    + " sameLeft=" + sameLeftLayout
                    + " style=" + recentsStyle + " mini=" + miniMode
                    + " blur=" + backBlurPx + " rev=" + reverseStack + diag.toString());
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
                            child.setTranslationY(0f);
                            child.setScaleX(1f);
                            child.setScaleY(1f);
                            child.setRotation(0f);
                            child.setRotationY(0f);
                            child.setRotationX(0f);
                            child.setAlpha(1f);
                            child.setTranslationZ(0f);
                            if (child.getWidth() > 0) {
                                child.setPivotX(child.getWidth() * 0.5f);
                            }
                            if (child.getHeight() > 0) {
                                child.setPivotY(child.getHeight() * 0.5f);
                            }
                            lastWrittenTx.remove(child);
                            lastLauncherTx.remove(child);
                            lastWrittenTy.remove(child);
                            lastLauncherTy.remove(child);
                            restoreCameraDistance(child);
                            clearCardBlur(child);
                            if (child instanceof ViewGroup) {
                                applyRearHeaderAlpha((ViewGroup) child, 1f, 0);
                            }
                        }
                    }
                    Boolean oldClip = origClipChildren.remove(recents);
                    if (oldClip != null) {
                        recents.setClipChildren(oldClip);
                    }
                    Boolean oldClipPad = origClipToPadding.remove(recents);
                    if (oldClipPad != null) {
                        recents.setClipToPadding(oldClipPad);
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
            if (!origClipChildren.containsKey(recents)) {
                origClipChildren.put(recents, recents.getClipChildren());
            }
            if (!origClipToPadding.containsKey(recents)) {
                origClipToPadding.put(recents, recents.getClipToPadding());
            }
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
            float tiltIntensity = tiltIntensityPct / 100f;
            float parentCenter = scrollX + parentW * 0.5f;

            for (int i = 0; i < count; i++) {
                View child = recents.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (!isTaskView(child, taskViewCls)) continue;

                int cardW = child.getWidth();
                int cardH = child.getHeight();
                if (cardW <= 0 || cardH <= 0) continue;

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
                boolean flipHorizontal = !hasNativeTx && (isRtl ^ reverseStack);
                if (flipHorizontal) {
                    norm = -norm;
                }

                // Tracking separado de translationY para distinguir el gesto swipe-up-to-dismiss del offset de Mini Mode/estilos.
                float curTy = child.getTranslationY();
                Float prevWrittenTy = lastWrittenTy.get(child);
                float nativeTy;
                if (prevWrittenTy == null || Math.abs(curTy - prevWrittenTy) > 1.0f) {
                    nativeTy = curTy;
                    lastLauncherTy.put(child, curTy);
                } else {
                    Float savedTy = lastLauncherTy.get(child);
                    nativeTy = (savedTy != null) ? savedTy : 0f;
                }
                float absNativeTy = Math.abs(nativeTy);
                boolean swipingDismiss = (absNativeTy > 8f * density);
                float swipeDecay = swipingDismiss
                        ? clamp01(1f - ((absNativeTy - 8f * density) / (cardH * 0.42f)))
                        : 1f;
                float effW = weight * swipeDecay;

                RecentsCurveEngine.evaluate(
                        recentsStyle, norm, symmetric, fadeBack,
                        ov, step, minSc, fade,
                        tiltIntensity, miniMode,
                        cardW, cardH, actualStepW, density,
                        hasNativeTx, nativeTxForStack,
                        cardTransform);

                float targetPivotXRatio = flipHorizontal ? (1f - cardTransform.pivotXRatio) : cardTransform.pivotXRatio;
                child.setPivotX(cardW * lerp(0.5f, targetPivotXRatio, effW));
                child.setPivotY(cardH * lerp(0.5f, cardTransform.pivotYRatio, effW));
                applyCameraDistance(child, Math.abs(cardTransform.rotY) > 0.05f ? (8000f * density) : -1f);

                float targetTx = flipHorizontal ? -cardTransform.tx : cardTransform.tx;
                float appliedTx = hasNativeTx ? targetTx : (targetTx * effW);
                child.setTranslationX(appliedTx);
                if (sameLeftLayout) {
                    lastWrittenTx.put(child, appliedTx);
                }

                if (swipingDismiss) {
                    lastWrittenTy.remove(child);
                } else if (Math.abs(cardTransform.ty) > 0.25f || prevWrittenTy != null) {
                    float appliedTy = nativeTy + cardTransform.ty * effW;
                    child.setTranslationY(appliedTy);
                    lastWrittenTy.put(child, appliedTy);
                }

                float finalScale = 1.0f + (cardTransform.scale - 1.0f) * effW;
                child.setScaleX(finalScale);
                child.setScaleY(finalScale);

                float targetRotZ = flipHorizontal ? -cardTransform.rotZ : cardTransform.rotZ;
                float targetRotY = flipHorizontal ? -cardTransform.rotY : cardTransform.rotY;
                child.setRotation(targetRotZ * effW);
                child.setRotationY(targetRotY * effW);

                if (fadeBack && !swipingDismiss) {
                    child.setAlpha(1.0f + (cardTransform.alpha - 1.0f) * effW);
                }
                child.setTranslationZ(cardTransform.z * effW);

                // Desenfoque Bokeh opcional en tarjetas traseras (RenderEffect cacheado API 33+).
                boolean centeredStyle = symmetric
                        || recentsStyle == StackPrefs.RECENTS_STYLE_COVERFLOW
                        || recentsStyle == StackPrefs.RECENTS_STYLE_WHEEL_3D
                        || recentsStyle == StackPrefs.RECENTS_STYLE_TUNNEL_3D
                        || recentsStyle == StackPrefs.RECENTS_STYLE_WAVE_3D
                        || recentsStyle == StackPrefs.RECENTS_STYLE_HINGE_3D;
                float blurD = hasNativeTx
                        ? (nativeTxForStack < 0f ? Math.abs(norm) : 0f)
                        : (centeredStyle ? Math.abs(norm) : Math.max(0f, -norm));
                if (backBlurPx <= 0 || swipingDismiss || effW <= 0.05f || blurD < 0.20f) {
                    applyCardBlur(child, 0);
                } else {
                    int r = clampInt(
                            Math.round(clamp01((blurD - 0.15f) / 1.15f) * backBlurPx * effW),
                            0, StackPrefs.MAX_BACK_BLUR_PX);
                    applyCardBlur(child, r);
                }

                // Evita que la cabecera de las tarjetas traseras se encime cuando la opción está activa.
                if (child instanceof ViewGroup) {
                    if (!hideRearHeaders) {
                        applyRearHeaderAlpha((ViewGroup) child, 1f, 0);
                    } else {
                        float rearFade;
                        if (sameLeftLayout) {
                            rearFade = (nativeTxForStack < 0f)
                                    ? clamp01(1f - smoothstep(0.15f, 0.55f, Math.abs(norm)))
                                    : 1f;
                        } else if (recentsStyle == StackPrefs.RECENTS_STYLE_FLAT_CAROUSEL || ov < 0.55f) {
                            rearFade = 1f;
                        } else if (centeredStyle) {
                            rearFade = clamp01(1f - smoothstep(0.28f, 0.82f, Math.abs(norm)));
                        } else {
                            rearFade = (norm < -0.15f)
                                    ? clamp01(1f - smoothstep(0.18f, 0.68f, -norm))
                                    : 1f;
                        }
                        float headerAlpha = lerp(1f, rearFade, effW);
                        applyRearHeaderAlpha((ViewGroup) child, headerAlpha, 0);
                    }
                }
            }
        } finally {
            applying = false;
        }
    }

    /** Aplica cameraDistance solo si cambia (evita llamadas repetidas por cuadro) y preserva el original. */
    private void applyCameraDistance(View child, float targetDist) {
        if (child == null) return;
        Float orig = origCameraDistance.get(child);
        if (orig == null) {
            try {
                orig = child.getCameraDistance();
                origCameraDistance.put(child, orig);
            } catch (Throwable ignored) {
                return;
            }
        }
        float desired = (targetDist > 0f) ? targetDist : orig;
        Float prev = lastCameraDistance.get(child);
        if (prev != null && Math.abs(prev - desired) <= 1f) {
            return;
        }
        if (prev == null && Math.abs(orig - desired) <= 1f) {
            return;
        }
        try {
            child.setCameraDistance(desired);
            lastCameraDistance.put(child, desired);
        } catch (Throwable ignored) {}
    }

    private void restoreCameraDistance(View child) {
        if (child == null) return;
        Float orig = origCameraDistance.remove(child);
        lastCameraDistance.remove(child);
        if (orig != null) {
            try {
                child.setCameraDistance(orig);
            } catch (Throwable ignored) {}
        }
    }

    private void applyCardBlur(View child, int radius) {
        if (child == null || Build.VERSION.SDK_INT < 33) return;
        Integer prev = lastBlurRadius.get(child);
        int prevVal = (prev != null) ? prev : 0;
        if (prevVal == radius) return;
        try {
            if (radius <= 0) {
                child.setRenderEffect(null);
                lastBlurRadius.remove(child);
            } else {
                RenderEffect eff = blurEffectCache[radius];
                if (eff == null) {
                    eff = RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP);
                    blurEffectCache[radius] = eff;
                }
                child.setRenderEffect(eff);
                lastBlurRadius.put(child, radius);
            }
        } catch (Throwable ignored) {}
    }

    private void clearCardBlur(View child) {
        if (child == null || Build.VERSION.SDK_INT < 33) return;
        if (lastBlurRadius.remove(child) != null) {
            try {
                child.setRenderEffect(null);
            } catch (Throwable ignored) {}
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
                        if (low.contains("icon_text") || low.contains("small_window")
                                || low.contains("task_icon") || low.equals("icon")
                                || low.contains("task_name")) {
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
