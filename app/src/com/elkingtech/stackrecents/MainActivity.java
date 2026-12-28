package com.elkingtech.stackrecents;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import com.elkingtech.stackrecents.glass.GravitySpecularController;
import com.elkingtech.stackrecents.glass.LiquidGlassUiEngine;
import com.elkingtech.stackrecents.glass.ThermalGlassGovernor;
import com.elkingtech.stackrecents.i18n.UiStrings;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pantalla de configuración de ElKing StackRecents (Java 11 puro sobre Android Framework).
 * Estética basada en code.html bajo Liquid Glass v3.3 sin vidrio anidado y compatibilidad API 33–36.
 */
public class MainActivity extends Activity {
    private static final String APP_VERSION = "1.2.0-beta.2";
    private static final String TELEGRAM_CHANNEL_URL = "https://t.me/ElKingTechSolutions";
    private static final String PAYPAL_DONATE_URL = "https://paypal.me/elkin1511";
    private static final String DIRECT_CONTACT_URL = "https://t.me/ELKING1511";

    private static final String STATE_ACTIVE_TAB = "active_tab";
    private static final int TAB_PILA = 0;
    private static final int TAB_CURVA = 1;
    private static final int TAB_CRISTAL = 2;
    private static final int TAB_AJUSTES = 3;
    private static final int TAB_COUNT = 4;

    // Perfiles universales de densidad/ergonomía compatibles con los 8 estilos.
    private static final int PRESET_COUNT = 4;
    private static final int[] PRESET_OV = new int[]{80, 86, 64, 78};
    private static final int[] PRESET_STEP = new int[]{8, 10, 6, 8};
    private static final int[] PRESET_MIN_SC = new int[]{70, 64, 78, 70};
    private static final int[] PRESET_FADE = new int[]{14, 18, 10, 14};
    private static final int[] PRESET_TILT = new int[]{60, 75, 40, 60};
    private static final boolean[] PRESET_MINI = new boolean[]{false, false, false, true};

    // Curvas y tiempos nativos del Framework alineados con code.html / motion-maestro.
    private static final PathInterpolator INTERP_CAPSULE = new PathInterpolator(0.22f, 1f, 0.36f, 1f);
    private static final PathInterpolator INTERP_DROPLET = new PathInterpolator(0.2f, 0f, 0f, 1f);
    private static final PathInterpolator INTERP_SHEET = new PathInterpolator(0.16f, 1f, 0.3f, 1f);
    private static final PathInterpolator INTERP_TAB = new PathInterpolator(0.4f, 0f, 0.2f, 1f);
    private static final long DUR_CAPSULE_MS = 320L;
    private static final long DUR_TAB_MS = 250L;
    private static final long DUR_DROPLET_MS = 180L;
    private static final long DUR_SHEET_MS = 280L;
    private static final long TOAST_VISIBLE_MS = 2000L;

    // Radios concéntricos (dp).
    private static final float CARD_OUTER_RADIUS_DP = 22f;
    private static final float CARD_PADDING_DP = 14f;
    private static final float DOCK_RADIUS_DP = 32f;

    private String storedLangCode = StackPrefs.LANG_AUTO;
    private int langIdx = UiStrings.LANG_ES;
    private int uiGlassStyle = StackPrefs.DEF_UI_GLASS_STYLE;
    private int activeTab = TAB_PILA;
    private boolean reducedMotion = false;
    private boolean balancedMotion = false;
    private boolean programmaticSync = false;

    private SharedPreferences prefs;
    private GravitySpecularController gravityController;
    private ThermalGlassGovernor thermalGovernor;
    private GravitySpecularController.Listener gravityListener;
    private ThermalGlassGovernor.Listener thermalListener;
    private final List<LiquidGlassUiEngine.LiquidGlassDrawable> glassDrawables = new ArrayList<>();
    private final List<LiquidGlassUiEngine.LiquidGlassThumbDrawable> glassThumbs = new ArrayList<>();
    private final List<LiquidGlassSwitch> glassSwitches = new ArrayList<>();
    private static final OvershootInterpolator INTERP_BOUNCE = new OvershootInterpolator(1.35f);
    private boolean dockDragging = false;
    private int lastDockHoverTab = -1;
    private float dockLastX = 0f;
    private boolean presetDragging = false;
    private int lastPresetHoverIdx = -1;
    private float presetLastX = 0f;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable hideToastRunnable = new Runnable() {
        @Override
        public void run() {
            hideToastPill();
        }
    };

    // Referencias globales de UI y estado.
    private ScrollView scrollView;
    private View rootContent;
    private FrameLayout toastPill;
    private TextView toastTextTv;
    private LinearLayout dockWrap;
    private View dockIndicator;
    private FrameLayout dockGridHost;
    private final LinearLayout[] dockTabButtons = new LinearLayout[TAB_COUNT];
    private final TextView[] dockTabLabels = new TextView[TAB_COUNT];
    private final DockIconDrawable[] dockTabIcons = new DockIconDrawable[TAB_COUNT];
    private final LinearLayout[] tabPanels = new LinearLayout[TAB_COUNT];

    private TextView xposedStatusTv;
    private TextView detectedLauncherTv;
    private TextView romInfoTv;
    private TextView presetBadgeTv;
    private View presetIndicator;
    private FrameLayout presetHost;
    private final TextView[] presetButtons = new TextView[PRESET_COUNT];
    private final TextView[] styleChips = new TextView[StackPrefs.RECENTS_STYLE_COUNT];
    private StackPreviewView previewView;

    private LiquidGlassSwitch masterSwitch;
    private LiquidGlassSwitch symSwitch;
    private LiquidGlassSwitch fadeBackSwitch;
    private LiquidGlassSwitch smartTransSwitch;
    private LiquidGlassSwitch miniModeSwitch;
    private LiquidGlassSwitch hideRearHeadersSwitch;
    private LiquidGlassSwitch reverseStackSwitch;

    private SeekBar overlapSeek;
    private SeekBar scaleStepSeek;
    private SeekBar minScaleSeek;
    private SeekBar fadeStepSeek;
    private SeekBar tiltIntensitySeek;
    private SeekBar backBlurSeek;
    private TextView overlapValTv;
    private TextView scaleStepValTv;
    private TextView minScaleValTv;
    private TextView fadeStepValTv;
    private TextView tiltIntensityValTv;
    private TextView backBlurValTv;
    private LinearLayout fadeSliderRow;

    // Telemetría de solo lectura en Tab 3 (Cristal).
    private TextView telemetryRenderTv;
    private TextView telemetryThermalTv;
    private TextView telemetryAngleTv;
    private TextView telemetryMotionTv;

    // Actualizaciones de GitHub.
    private LinearLayout updateCard;
    private TextView updateTitleTv;
    private TextView updateBodyTv;
    private String pendingDownloadUrl;

    private String detectedLauncherPkg = "com.transsion.XOSLauncher";
    private String detectedLauncherLabel = "XOS Launcher";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            activeTab = clampTab(savedInstanceState.getInt(STATE_ACTIVE_TAB, TAB_PILA));
        }

        prefs = StackPrefs.getPrefs(this);
        storedLangCode = StackPrefs.getStoredLangCode(this);
        langIdx = UiStrings.indexOf(StackPrefs.resolveEffectiveLangCode(this));
        uiGlassStyle = prefs.getInt(StackPrefs.KEY_UI_GLASS_STYLE, StackPrefs.DEF_UI_GLASS_STYLE);

        detectHomeLauncher();

        gravityController = new GravitySpecularController(this);
        thermalGovernor = new ThermalGlassGovernor(this);
        thermalGovernor.bindGravityController(gravityController);
        refreshMotionBudget();

        gravityListener = new GravitySpecularController.Listener() {
            @Override
            public void onLightAngleChanged(float angleRad) {
                if (!Float.isFinite(angleRad)) return;
                for (int i = 0; i < glassDrawables.size(); i++) {
                    glassDrawables.get(i).setLightAngle(angleRad);
                }
                for (int i = 0; i < glassThumbs.size(); i++) {
                    glassThumbs.get(i).setLightAngle(angleRad);
                }
                for (int i = 0; i < glassSwitches.size(); i++) {
                    glassSwitches.get(i).setLightAngle(angleRad);
                }
                if (previewView != null && activeTab == TAB_PILA) {
                    previewView.setGlassAppearance(uiGlassStyle, angleRad);
                }
                if (telemetryAngleTv != null && activeTab == TAB_CRISTAL) {
                    updateTelemetryViews();
                }
            }
        };
        thermalListener = new ThermalGlassGovernor.Listener() {
            @Override
            public void onThermalTierChanged(int tier, float captureScale, boolean allowGravitySensor) {
                refreshMotionBudget();
                if (activeTab == TAB_CRISTAL) {
                    updateTelemetryViews();
                }
            }
        };
        gravityController.addListener(gravityListener);
        thermalGovernor.registerListener(thermalListener);

        buildUi();
        // Configura Edge-to-Edge e iconos de barras después de setContentView (cuando DecorView ya existe).
        configureEdgeToEdge();
        refreshStatus();
        syncControlsFromPrefs(false);
        syncPreview();
        applyActiveTab(activeTab, false);
        updateTelemetryViews();

        if (savedInstanceState == null && !reducedMotion) {
            playInitialStagger();
        }
        runUpdateCheck(false);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_ACTIVE_TAB, activeTab);
    }

    @Override
    protected void onStart() {
        super.onStart();
        refreshMotionBudget();
        if (thermalGovernor != null) {
            thermalGovernor.start();
            if (gravityController != null && thermalGovernor.allowGravitySensor()) {
                gravityController.start();
            }
        } else if (gravityController != null) {
            gravityController.start();
        }
        if (previewView != null) {
            previewView.setPreviewActive(activeTab == TAB_PILA);
        }
    }

    @Override
    protected void onStop() {
        // Se detienen siempre ambos controladores para evitar fuga del sensor en segundo plano.
        if (thermalGovernor != null) {
            thermalGovernor.stop();
        }
        if (gravityController != null) {
            gravityController.stop();
        }
        if (previewView != null) {
            previewView.setPreviewActive(false);
        }
        uiHandler.removeCallbacks(hideToastRunnable);
        if (toastPill != null) {
            toastPill.animate().cancel();
            toastPill.setVisibility(View.GONE);
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacksAndMessages(null);
        if (thermalGovernor != null && thermalListener != null) {
            thermalGovernor.unregisterListener(thermalListener);
        }
        if (gravityController != null && gravityListener != null) {
            gravityController.removeListener(gravityListener);
        }
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshMotionBudget();
        detectHomeLauncher();
        refreshStatus();
        if (activeTab == TAB_CRISTAL) {
            updateTelemetryViews();
        }
    }

    private void configureEdgeToEdge() {
        Window w = getWindow();
        if (w == null) return;
        w.setDecorFitsSystemWindows(false);
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        View decor = w.peekDecorView();
        if (decor == null) return;
        WindowInsetsController ctrl = decor.getWindowInsetsController();
        if (ctrl == null) {
            ctrl = w.getInsetsController();
        }
        if (ctrl != null) {
            int lightFlags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            ctrl.setSystemBarsAppearance(isFrostedUi() ? lightFlags : 0, lightFlags);
        }
    }

    /** Evalúa escala de animaciones del sistema, ahorro de energía y nivel térmico. */
    private void refreshMotionBudget() {
        boolean animDisabled = false;
        boolean powerSave = false;
        try {
            float scale = Settings.Global.getFloat(
                    getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
            animDisabled = (scale <= 0f);
        } catch (Throwable ignored) {}
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                powerSave = pm.isPowerSaveMode();
            }
        } catch (Throwable ignored) {}
        int tier = (thermalGovernor != null)
                ? thermalGovernor.getCurrentTier()
                : ThermalGlassGovernor.TIER_OPTIMAL;
        reducedMotion = animDisabled || powerSave;
        balancedMotion = !reducedMotion && (tier >= ThermalGlassGovernor.TIER_MODERATE);
        LiquidGlassUiEngine.setReducedMotion(reducedMotion);
    }

    private int clampTab(int tab) {
        if (tab < TAB_PILA) return TAB_PILA;
        if (tab >= TAB_COUNT) return TAB_AJUSTES;
        return tab;
    }

    private boolean isRtlLayout() {
        return getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
    }

    private void detectHomeLauncher() {
        try {
            PackageManager pm = getPackageManager();
            Intent homeIntent = new Intent(Intent.ACTION_MAIN);
            homeIntent.addCategory(Intent.CATEGORY_HOME);
            ResolveInfo ri = pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY);
            if (ri != null && ri.activityInfo != null && ri.activityInfo.packageName != null
                    && !"android".equals(ri.activityInfo.packageName)) {
                detectedLauncherPkg = ri.activityInfo.packageName;
                CharSequence lbl = ri.loadLabel(pm);
                detectedLauncherLabel = (lbl != null && lbl.length() > 0) ? lbl.toString() : detectedLauncherPkg;
                return;
            }
            for (ResolveInfo cand : pm.queryIntentActivities(homeIntent, 0)) {
                if (cand != null && cand.activityInfo != null && cand.activityInfo.packageName != null
                        && !"android".equals(cand.activityInfo.packageName)) {
                    detectedLauncherPkg = cand.activityInfo.packageName;
                    CharSequence lbl = cand.loadLabel(pm);
                    detectedLauncherLabel = (lbl != null && lbl.length() > 0) ? lbl.toString() : detectedLauncherPkg;
                    return;
                }
            }
        } catch (Throwable ignored) {}
    }

    private String s(int key) {
        return UiStrings.get(langIdx, key);
    }

    private String sf(int key, Object... args) {
        return UiStrings.fmt(langIdx, key, args);
    }

    private String techLtr(String value) {
        return UiStrings.isolateIfArabic(langIdx, value);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private float density() {
        return getResources().getDisplayMetrics().density;
    }

    private boolean isFrostedUi() {
        return LiquidGlassUiEngine.isLightSurface(uiGlassStyle);
    }

    // Paleta adaptativa: code.html en modos oscuros, tinta oscura legible en FROSTED.
    private int textPrimary() {
        return isFrostedUi() ? 0xFF0B1526 : 0xFFECF0FF;
    }

    private int textSecondary() {
        return isFrostedUi() ? 0xFF2D435E : 0xFFA5ABBC;
    }

    private int textMuted() {
        return isFrostedUi() ? 0xFF425975 : 0xFF8C97AB;
    }

    private int accentCyan() {
        return isFrostedUi() ? 0xFF007A8C : 0xFF00E5FF;
    }

    private int accentGold() {
        return isFrostedUi() ? 0xFF8A6800 : 0xFFD4AF37;
    }

    private int activePillBg() {
        return isFrostedUi() ? 0xFF0B1526 : 0xFF00E5FF;
    }

    private int activePillText() {
        return isFrostedUi() ? 0xFFFFFFFF : 0xFF001F24;
    }

    private int flatRowFill() {
        return isFrostedUi() ? 0x99FFFFFF : 0xCC0C1420;
    }

    private int flatRowStroke() {
        return isFrostedUi() ? 0x442D435E : 0xFF1D2738;
    }

    private int trackFill() {
        return isFrostedUi() ? 0x55DCE6F2 : 0xFF121B2B;
    }

    private int trackStroke() {
        return isFrostedUi() ? 0x552D435E : 0xFF2A3548;
    }

    private int cardRimColor(int darkColor) {
        return isFrostedUi() ? 0xAA0B1526 : darkColor;
    }

    // Superficies Liquid Glass SOLO para tarjetas raíz, dock flotante, toast y diálogo modal.
    private LiquidGlassUiEngine.LiquidGlassDrawable rootCardBg(int strokeColor) {
        LiquidGlassUiEngine.LiquidGlassDrawable d = new LiquidGlassUiEngine.LiquidGlassDrawable(
                uiGlassStyle, density(), CARD_OUTER_RADIUS_DP, 0, cardRimColor(strokeColor));
        glassDrawables.add(d);
        return d;
    }

    private LiquidGlassUiEngine.LiquidGlassDrawable floatingGlassBg(float cornerDp, int tintOverride, int strokeColor) {
        LiquidGlassUiEngine.LiquidGlassDrawable d = new LiquidGlassUiEngine.LiquidGlassDrawable(
                uiGlassStyle, density(), cornerDp, tintOverride, cardRimColor(strokeColor));
        glassDrawables.add(d);
        return d;
    }

    // Superficie plana con radio concéntrico para controles y filas internas (cero vidrio anidado).
    private GradientDrawable flatPillBg(int fillColor, int strokeColor, float cornerDp) {
        return LiquidGlassUiEngine.createFlatSurface(fillColor, strokeColor, 1f, cornerDp, density());
    }

    private void triggerHaptic(View v, boolean confirm) {
        if (v == null || reducedMotion) return;
        // Constantes seguras en API 33–36 sin necesidad de helper separado para API 34.
        v.performHapticFeedback(
                confirm ? HapticFeedbackConstants.KEYBOARD_TAP : HapticFeedbackConstants.CLOCK_TICK);
    }

    private void buildUi() {
        glassDrawables.clear();
        glassThumbs.clear();
        glassSwitches.clear();

        FrameLayout rootFrame = new FrameLayout(this);
        rootFrame.setBackground(new LiquidGlassUiEngine.AmbientGlassBackgroundDrawable(uiGlassStyle));

        scrollView = new ScrollView(this);
        scrollView.setClipToPadding(false);
        scrollView.setVerticalScrollBarEnabled(false);

        LinearLayout scrollContent = new LinearLayout(this);
        scrollContent.setOrientation(LinearLayout.VERTICAL);
        scrollContent.setPaddingRelative(dp(16), dp(14), dp(16), dp(16));
        rootContent = scrollContent;
        scrollView.addView(scrollContent, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        rootFrame.addView(scrollView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 1. Header Glass superior con estado, idioma y switch maestro.
        LinearLayout header = createRootCard(0x9900E5FF);
        scrollContent.addView(header);
        buildHeaderCard(header);

        // 2. Banner condicional de actualización (visible si GitHub tiene nueva versión).
        updateCard = createRootCard(0xAAD4AF37);
        LinearLayout.LayoutParams ucLp = cardLayoutParams(dp(12));
        updateCard.setVisibility(View.GONE);
        scrollContent.addView(updateCard, ucLp);
        buildUpdateBanner(updateCard);

        // 3. Contenedor de las 4 pestañas.
        tabPanels[TAB_PILA] = createTabPanel();
        tabPanels[TAB_CURVA] = createTabPanel();
        tabPanels[TAB_CRISTAL] = createTabPanel();
        tabPanels[TAB_AJUSTES] = createTabPanel();
        buildTabPila(tabPanels[TAB_PILA]);
        buildTabCurva(tabPanels[TAB_CURVA]);
        buildTabCristal(tabPanels[TAB_CRISTAL]);
        buildTabAjustes(tabPanels[TAB_AJUSTES]);

        for (int i = 0; i < TAB_COUNT; i++) {
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            plp.topMargin = dp(12);
            scrollContent.addView(tabPanels[i], plp);
        }

        // 4. Dock flotante inferior en cápsula Liquid Glass.
        dockWrap = buildFloatingDock();
        FrameLayout.LayoutParams dockLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        dockLp.setMarginStart(dp(16));
        dockLp.setMarginEnd(dp(16));
        dockLp.bottomMargin = dp(14);
        rootFrame.addView(dockWrap, dockLp);

        // 5. Dynamic Toast Pill flotante superior.
        toastPill = buildToastPill();
        FrameLayout.LayoutParams toastLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        toastLp.topMargin = dp(14);
        toastLp.setMarginStart(dp(16));
        toastLp.setMarginEnd(dp(16));
        toastPill.setVisibility(View.GONE);
        rootFrame.addView(toastPill, toastLp);

        // Protección Edge-to-Edge e insets (systemBars + displayCutout) para Android 15/16.
        rootFrame.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int mask = WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout();
                int topInset = insets.getInsets(mask).top;
                int bottomInset = insets.getInsets(mask).bottom;
                int leftInset = insets.getInsets(mask).left;
                int rightInset = insets.getInsets(mask).right;

                scrollView.setPadding(leftInset, topInset + dp(12), rightInset, bottomInset + dp(104));

                FrameLayout.LayoutParams tlp = (FrameLayout.LayoutParams) toastPill.getLayoutParams();
                tlp.topMargin = topInset + dp(10);
                toastPill.setLayoutParams(tlp);

                FrameLayout.LayoutParams dlp = (FrameLayout.LayoutParams) dockWrap.getLayoutParams();
                dlp.bottomMargin = bottomInset + dp(12);
                dlp.leftMargin = leftInset + dp(16);
                dlp.rightMargin = rightInset + dp(16);
                dockWrap.setLayoutParams(dlp);
                return insets;
            }
        });

        setContentView(rootFrame);
    }

    private LinearLayout createRootCard(int rimColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rootCardBg(rimColor));
        int p = dp(Math.round(CARD_PADDING_DP));
        card.setPaddingRelative(p, p, p, p);
        return card;
    }

    private LinearLayout.LayoutParams cardLayoutParams(int topMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMarginPx;
        return lp;
    }

    private LinearLayout createTabPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        return panel;
    }

    private void buildHeaderCard(LinearLayout header) {
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(topRow);

        View dot = new View(this);
        dot.setTag("status_dot");
        dot.setBackground(flatPillBg(0xFFF59E0B, 0, 99f));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(9), dp(9));
        dotLp.setMarginEnd(dp(6));
        topRow.addView(dot, dotLp);

        TextView brand = new TextView(this);
        brand.setText("ELKING TECH • LIQUID GLASS v3.3");
        brand.setTextDirection(View.TEXT_DIRECTION_LTR);
        brand.setTextColor(accentGold());
        brand.setTextSize(10.5f);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        brLp.setMarginEnd(dp(6));
        topRow.addView(brand, brLp);

        TextView betaBadge = new TextView(this);
        betaBadge.setText("BETA");
        betaBadge.setTextColor(accentGold());
        betaBadge.setTextSize(10f);
        betaBadge.setTypeface(Typeface.DEFAULT_BOLD);
        betaBadge.setPaddingRelative(dp(8), dp(4), dp(8), dp(4));
        betaBadge.setBackground(flatPillBg(
                isFrostedUi() ? 0x228A6800 : 0xFF3C2F00,
                isFrostedUi() ? 0x778A6800 : 0xAAD4AF37,
                99f));
        LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bbLp.setMarginEnd(dp(6));
        topRow.addView(betaBadge, bbLp);

        TextView langBtn = new TextView(this);
        langBtn.setText(UiStrings.shortChip(storedLangCode));
        langBtn.setTextDirection(View.TEXT_DIRECTION_LTR);
        langBtn.setTextColor(accentCyan());
        langBtn.setTextSize(10.5f);
        langBtn.setTypeface(Typeface.DEFAULT_BOLD);
        langBtn.setIncludeFontPadding(true);
        langBtn.setMinHeight(dp(28));
        langBtn.setGravity(Gravity.CENTER);
        langBtn.setPaddingRelative(dp(10), dp(4), dp(10), dp(4));
        langBtn.setBackground(flatPillBg(
                isFrostedUi() ? 0x22007A8C : 0xFF00363D,
                isFrostedUi() ? 0x77007A8C : 0xAA00E5FF,
                99f));
        LiquidGlassUiEngine.attachSquishTouch(langBtn);
        langBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                showLanguageDialog();
            }
        });
        topRow.addView(langBtn);

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.topMargin = dp(10);
        header.addView(titleRow, trLp);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tcLp.setMarginEnd(dp(10));

        TextView title = new TextView(this);
        title.setText("ElKing StackRecents");
        title.setTextColor(textPrimary());
        title.setTextSize(20f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titleCol.addView(title);

        TextView sub = new TextView(this);
        sub.setText("v" + APP_VERSION + " • " + detectedLauncherLabel + " • " + detectedLauncherPkg);
        sub.setTextDirection(View.TEXT_DIRECTION_LTR);
        sub.setTextColor(textSecondary());
        sub.setTextSize(11.5f);
        sub.setPaddingRelative(0, dp(2), 0, 0);
        titleCol.addView(sub);
        titleRow.addView(titleCol, tcLp);

        masterSwitch = createGlassSwitch();
        masterSwitch.setContentDescription(s(UiStrings.K_A11Y_ENABLE_MASTER));
        masterSwitch.setChecked(prefs.getBoolean(StackPrefs.KEY_ENABLED, true), false);
        masterSwitch.setOnCheckedChangeListener(new SwitchListener() {
            @Override
            public void onCheckedChanged(LiquidGlassSwitch view, boolean isChecked) {
                if (programmaticSync) return;
                triggerHaptic(view, false);
                prefs.edit().putBoolean(StackPrefs.KEY_ENABLED, isChecked).apply();
                showToastPill(s(isChecked ? UiStrings.K_MSG_MASTER_ON : UiStrings.K_MSG_MASTER_OFF));
            }
        });
        titleRow.addView(masterSwitch);
    }

    private void buildUpdateBanner(LinearLayout card) {
        updateTitleTv = new TextView(this);
        updateTitleTv.setTextColor(accentGold());
        updateTitleTv.setTextSize(13.5f);
        updateTitleTv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(updateTitleTv);

        updateBodyTv = new TextView(this);
        updateBodyTv.setTextColor(textSecondary());
        updateBodyTv.setTextSize(12f);
        updateBodyTv.setPaddingRelative(0, dp(4), 0, dp(10));
        card.addView(updateBodyTv);

        TextView downloadUpdBtn = createFlatButton(
                s(UiStrings.K_UPD_DOWNLOAD_BANNER),
                isFrostedUi() ? 0xFF8A6800 : 0xFFD4AF37,
                isFrostedUi() ? 0xFFFFFFFF : 0xFF070B12,
                0xFFFFFFFF,
                14f);
        downloadUpdBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                if (pendingDownloadUrl != null && !pendingDownloadUrl.isEmpty()) {
                    openUrl(pendingDownloadUrl);
                }
            }
        });
        card.addView(downloadUpdBtn);
    }

    private void buildTabPila(LinearLayout panel) {
        // Tarjeta 1: Vista previa en vivo + presets en cápsula.
        LinearLayout previewCard = createRootCard(0x99D4AF37);
        panel.addView(previewCard);

        LinearLayout pvHeader = new LinearLayout(this);
        pvHeader.setOrientation(LinearLayout.HORIZONTAL);
        pvHeader.setGravity(Gravity.CENTER_VERTICAL);
        previewCard.addView(pvHeader);

        TextView pvTitle = new TextView(this);
        pvTitle.setText(s(UiStrings.K_PREVIEW_TITLE));
        pvTitle.setTextColor(accentCyan());
        pvTitle.setTextSize(11f);
        pvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        pvTitle.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams pvTitleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        pvTitleLp.setMarginEnd(dp(10));
        pvHeader.addView(pvTitle, pvTitleLp);

        presetBadgeTv = new TextView(this);
        presetBadgeTv.setTextColor(accentGold());
        presetBadgeTv.setTextSize(11f);
        presetBadgeTv.setTypeface(Typeface.MONOSPACE);
        presetBadgeTv.setFontFeatureSettings("tnum");
        presetBadgeTv.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        pvHeader.addView(presetBadgeTv);

        // Viewport interno plano con recorte concéntrico (sin AGSL en el contenedor recortado).
        float innerRadiusDp = LiquidGlassUiEngine.concentricRadiusDp(CARD_OUTER_RADIUS_DP, CARD_PADDING_DP);
        FrameLayout previewFrame = new FrameLayout(this);
        previewFrame.setBackground(flatPillBg(
                isFrostedUi() ? 0x66DCE6F2 : 0xAA0C1420,
                flatRowStroke(),
                innerRadiusDp));
        previewFrame.setClipToOutline(true);
        LinearLayout.LayoutParams pfLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(192));
        pfLp.topMargin = dp(10);
        previewCard.addView(previewFrame, pfLp);

        previewView = new StackPreviewView(this);
        previewView.setCurrentLabel(s(UiStrings.K_PREVIEW_CURRENT));
        previewFrame.addView(previewView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Selector horizontal de los 8 estilos GPU-seguros (chips planos concéntricos, cero vidrio anidado).
        TextView styleTitleTv = new TextView(this);
        styleTitleTv.setText(s(UiStrings.K_STYLE_SECTION_TITLE));
        styleTitleTv.setTextColor(accentGold());
        styleTitleTv.setTextSize(10.5f);
        styleTitleTv.setTypeface(Typeface.DEFAULT_BOLD);
        styleTitleTv.setIncludeFontPadding(true);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = dp(10);
        previewCard.addView(styleTitleTv, stLp);

        HorizontalScrollView styleScroll = new HorizontalScrollView(this);
        styleScroll.setHorizontalScrollBarEnabled(false);
        styleScroll.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        LinearLayout.LayoutParams ssLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ssLp.topMargin = dp(6);
        previewCard.addView(styleScroll, ssLp);

        LinearLayout styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        styleRow.setGravity(Gravity.CENTER_VERTICAL);
        styleScroll.addView(styleRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        for (int i = 0; i < StackPrefs.RECENTS_STYLE_COUNT; i++) {
            final int styleIdx = i;
            TextView chip = new TextView(this);
            chip.setText(s(UiStrings.styleKey(i)));
            chip.setTextSize(11f);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setIncludeFontPadding(true);
            chip.setMaxLines(1);
            chip.setGravity(Gravity.CENTER);
            chip.setMinHeight(dp(34));
            chip.setPaddingRelative(dp(12), dp(6), dp(12), dp(6));
            LiquidGlassUiEngine.attachSquishTouch(chip);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    triggerHaptic(v, true);
                    prefs.edit().putInt(StackPrefs.KEY_RECENTS_STYLE, styleIdx).apply();
                    updateStyleChipVisuals();
                    syncPreview();
                    showToastPill(sf(UiStrings.K_MSG_STYLE_FMT, s(UiStrings.styleKey(styleIdx))));
                }
            });
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < StackPrefs.RECENTS_STYLE_COUNT - 1) {
                chipLp.setMarginEnd(dp(6));
            }
            styleChips[i] = chip;
            styleRow.addView(chip, chipLp);
        }
        updateStyleChipVisuals();

        // Selector segmentado de 3 presets con cápsula deslizante GPU (LTR fijo en vistas Canvas/arrastre).
        presetHost = new FrameLayout(this);
        presetHost.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        presetHost.setBackground(flatPillBg(trackFill(), trackStroke(), 99f));
        presetHost.setPaddingRelative(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phLp.topMargin = dp(10);
        previewCard.addView(presetHost, phLp);

        presetIndicator = new View(this);
        // Píldora Liquid Glass real con refracción/borde especular y arrastre táctil.
        presetIndicator.setBackground(floatingGlassBg(
                99f,
                isFrostedUi() ? 0xE60B1526 : 0x6600E5FF,
                isFrostedUi() ? 0xFF0B1526 : 0xFF00E5FF));
        // Altura 0 inicialmente: se ajusta al alto real de presetRow para no expandir el FrameLayout.
        FrameLayout.LayoutParams piLp = new FrameLayout.LayoutParams(
                0, 0, Gravity.START | Gravity.CENTER_VERTICAL);
        presetHost.addView(presetIndicator, piLp);

        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        presetHost.addView(presetRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String[] pNames = new String[]{
                s(UiStrings.K_PRESET_CLASSIC),
                s(UiStrings.K_PRESET_COMPACT),
                s(UiStrings.K_PRESET_SOFT),
                s(UiStrings.K_PRESET_ONE_HAND)
        };
        for (int i = 0; i < PRESET_COUNT; i++) {
            TextView btn = new TextView(this);
            btn.setText(pNames[i]);
            btn.setTextSize(10.0f);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setGravity(Gravity.CENTER);
            btn.setIncludeFontPadding(true);
            btn.setMaxLines(2);
            btn.setEllipsize(TextUtils.TruncateAt.END);
            btn.setMinHeight(dp(36));
            btn.setPaddingRelative(dp(4), dp(6), dp(4), dp(6));
            btn.setClickable(false);
            btn.setFocusable(false);
            presetButtons[i] = btn;
            presetRow.addView(btn, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        // Permite arrastrar la píldora Liquid Glass de perfiles con el dedo + agrandamiento/elasticidad.
        presetHost.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                if (ev == null) return false;
                int padS = v.getPaddingStart();
                int availW = v.getWidth() - padS - v.getPaddingEnd();
                if (availW <= 0) return false;
                int slotW = availW / PRESET_COUNT;
                float maxTx = slotW * (PRESET_COUNT - 1f);
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(true);
                    presetDragging = true;
                    presetLastX = ev.getX();
                    lastPresetHoverIdx = -1;
                    float localX = Math.max(0f, Math.min(availW - 1f, ev.getX() - padS));
                    int rawIdx = Math.max(0, Math.min(PRESET_COUNT - 1, (int) (localX / slotW)));
                    int idx = isRtlLayout() ? (PRESET_COUNT - 1 - rawIdx) : rawIdx;
                    lastPresetHoverIdx = idx;
                    float tx = Math.max(0f, Math.min(maxTx, localX - slotW * 0.5f));
                    presetIndicator.animate().cancel();
                    if (!reducedMotion) {
                        presetIndicator.setAlpha(1f);
                        presetIndicator.animate().translationX(tx).scaleX(1.10f).scaleY(1.10f)
                                .setDuration(90L).setInterpolator(INTERP_DROPLET).start();
                    } else {
                        presetIndicator.setAlpha(1f);
                        presetIndicator.setTranslationX(rawIdx * slotW);
                    }
                    updatePresetTextTint(idx);
                    triggerHaptic(v, false);
                    return true;
                } else if (action == MotionEvent.ACTION_MOVE && presetDragging) {
                    float dx = Math.abs(ev.getX() - presetLastX);
                    presetLastX = ev.getX();
                    float localX = Math.max(0f, Math.min(availW - 1f, ev.getX() - padS));
                    float tx = Math.max(0f, Math.min(maxTx, localX - slotW * 0.5f));
                    presetIndicator.setTranslationX(tx);
                    if (!reducedMotion) {
                        float stretch = Math.min(1.18f, 1.08f + dx * 0.008f);
                        presetIndicator.setScaleX(stretch);
                        presetIndicator.setScaleY(1f / (float) Math.sqrt(stretch));
                    }
                    int rawIdx = Math.max(0, Math.min(PRESET_COUNT - 1, (int) (localX / slotW)));
                    int idx = isRtlLayout() ? (PRESET_COUNT - 1 - rawIdx) : rawIdx;
                    if (idx != lastPresetHoverIdx) {
                        lastPresetHoverIdx = idx;
                        updatePresetTextTint(idx);
                        triggerHaptic(v, false);
                    }
                    return true;
                } else if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) && presetDragging) {
                    if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(false);
                    presetDragging = false;
                    int target = Math.max(0, Math.min(PRESET_COUNT - 1, lastPresetHoverIdx >= 0 ? lastPresetHoverIdx : 0));
                    if (!reducedMotion) {
                        presetIndicator.animate().cancel();
                        presetIndicator.animate().scaleX(1f).scaleY(1f)
                                .setDuration(DUR_CAPSULE_MS).setInterpolator(INTERP_BOUNCE).start();
                    }
                    if (action == MotionEvent.ACTION_UP) {
                        applyPreset(target);
                    } else {
                        updatePresetVisuals(!reducedMotion);
                    }
                    return true;
                }
                return false;
            }
        });
        presetHost.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if ((r - l) != (or - ol) || (b - t) != (ob - ot)) {
                    updatePresetVisuals(false);
                }
            }
        });

        // Tarjeta 2: Launcher detectado, estado LSPosed, ROM y acciones rápidas.
        LinearLayout launcherCard = createRootCard(0x7700E5FF);
        panel.addView(launcherCard, cardLayoutParams(dp(12)));

        LinearLayout lHead = new LinearLayout(this);
        lHead.setOrientation(LinearLayout.HORIZONTAL);
        lHead.setGravity(Gravity.CENTER_VERTICAL);
        launcherCard.addView(lHead);

        TextView lTitle = new TextView(this);
        lTitle.setText(s(UiStrings.K_LAUNCHER_TITLE));
        lTitle.setTextColor(accentCyan());
        lTitle.setTextSize(11f);
        lTitle.setTypeface(Typeface.DEFAULT_BOLD);
        lTitle.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lTitleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lTitleLp.setMarginEnd(dp(10));
        lHead.addView(lTitle, lTitleLp);

        TextView apiBadge = new TextView(this);
        apiBadge.setText("API " + Build.VERSION.SDK_INT);
        apiBadge.setTextDirection(View.TEXT_DIRECTION_LTR);
        apiBadge.setTextColor(isFrostedUi() ? 0xFF0A6B34 : 0xFF22C55E);
        apiBadge.setTextSize(11f);
        apiBadge.setTypeface(Typeface.MONOSPACE);
        apiBadge.setFontFeatureSettings("tnum");
        apiBadge.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        lHead.addView(apiBadge);

        xposedStatusTv = new TextView(this);
        xposedStatusTv.setTextSize(13f);
        xposedStatusTv.setTypeface(Typeface.DEFAULT_BOLD);
        xposedStatusTv.setPaddingRelative(0, dp(8), 0, 0);
        launcherCard.addView(xposedStatusTv);

        detectedLauncherTv = new TextView(this);
        detectedLauncherTv.setTextDirection(View.TEXT_DIRECTION_LTR);
        detectedLauncherTv.setTextColor(accentCyan());
        detectedLauncherTv.setTextSize(12f);
        detectedLauncherTv.setTypeface(Typeface.MONOSPACE);
        detectedLauncherTv.setPaddingRelative(0, dp(4), 0, 0);
        launcherCard.addView(detectedLauncherTv);

        romInfoTv = new TextView(this);
        romInfoTv.setTextColor(accentGold());
        romInfoTv.setTextSize(12f);
        romInfoTv.setTypeface(Typeface.DEFAULT_BOLD);
        romInfoTv.setPaddingRelative(0, dp(4), 0, 0);
        launcherCard.addView(romInfoTv);

        TextView scopeHint = new TextView(this);
        scopeHint.setText(s(UiStrings.K_SCOPE_HINT));
        scopeHint.setIncludeFontPadding(true);
        scopeHint.setTextColor(textSecondary());
        scopeHint.setTextSize(11.5f);
        scopeHint.setPaddingRelative(0, dp(6), 0, 0);
        launcherCard.addView(scopeHint);

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams arLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        arLp.topMargin = dp(12);
        launcherCard.addView(actionRow, arLp);

        TextView copyBtn = createFlatButton(
                s(UiStrings.K_ACTION_COPY_PKG),
                isFrostedUi() ? 0x228A6800 : 0xFF3C2F00,
                accentGold(),
                isFrostedUi() ? 0x778A6800 : 0xAAD4AF37,
                99f);
        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Launcher", detectedLauncherPkg));
                        showToastPill(s(UiStrings.K_MSG_PKG_COPIED));
                    }
                } catch (Throwable ignored) {}
            }
        });
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        cbLp.setMarginEnd(dp(8));
        actionRow.addView(copyBtn, cbLp);

        TextView infoBtn = createFlatButton(
                s(UiStrings.K_ACTION_LAUNCHER_INFO),
                isFrostedUi() ? 0x22007A8C : 0xFF00363D,
                accentCyan(),
                isFrostedUi() ? 0x77007A8C : 0xAA00E5FF,
                99f);
        infoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                try {
                    Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    i.setData(Uri.parse("package:" + detectedLauncherPkg));
                    startActivity(i);
                } catch (Throwable ignored) {}
            }
        });
        actionRow.addView(infoBtn, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
    }

    private void buildTabCurva(LinearLayout panel) {
        // Tarjeta 1: Comportamiento (3 switches reales).
        LinearLayout behaviorCard = createRootCard(0x8800E5FF);
        panel.addView(behaviorCard);

        addSectionTitle(behaviorCard, s(UiStrings.K_CURVE_BEHAVIOR_TITLE), accentCyan());

        symSwitch = addSwitchRow(behaviorCard, StackPrefs.KEY_SYMMETRIC, false,
                s(UiStrings.K_SW_SYM_TITLE), s(UiStrings.K_SW_SYM_SUB), true);
        fadeBackSwitch = addSwitchRow(behaviorCard, StackPrefs.KEY_FADE_BACK, true,
                s(UiStrings.K_SW_FADE_TITLE), s(UiStrings.K_SW_FADE_SUB), true);
        smartTransSwitch = addSwitchRow(behaviorCard, StackPrefs.KEY_SMART_TRANSITION, true,
                s(UiStrings.K_SW_SMART_TITLE), s(UiStrings.K_SW_SMART_SUB), true);
        miniModeSwitch = addSwitchRow(behaviorCard, StackPrefs.KEY_MINI_MODE, false,
                s(UiStrings.K_SW_MINI_TITLE), s(UiStrings.K_SW_MINI_SUB), true);
        hideRearHeadersSwitch = addSwitchRow(behaviorCard, StackPrefs.KEY_HIDE_REAR_HEADERS, true,
                s(UiStrings.K_SW_HIDE_HEADERS_TITLE), s(UiStrings.K_SW_HIDE_HEADERS_SUB), true);
        reverseStackSwitch = addSwitchRow(behaviorCard, StackPrefs.KEY_REVERSE_STACK, false,
                s(UiStrings.K_SW_REVERSE_TITLE), s(UiStrings.K_SW_REVERSE_SUB), false);

        // Tarjeta 2: 6 sliders reales con rangos exactos del hook.
        LinearLayout slidersCard = createRootCard(0x88D4AF37);
        panel.addView(slidersCard, cardLayoutParams(dp(12)));

        addSectionTitle(slidersCard, s(UiStrings.K_CURVE_TUNING_TITLE), accentGold());

        SliderHolder ov = addSliderRow(slidersCard, StackPrefs.KEY_OVERLAP_PCT, 80, 30, 92,
                s(UiStrings.K_SL_OVERLAP), "%", true);
        overlapSeek = ov.seekBar;
        overlapValTv = ov.valueTv;

        SliderHolder st = addSliderRow(slidersCard, StackPrefs.KEY_SCALE_STEP_PCT, 8, 2, 18,
                s(UiStrings.K_SL_SCALE_STEP), "%", true);
        scaleStepSeek = st.seekBar;
        scaleStepValTv = st.valueTv;

        SliderHolder ms = addSliderRow(slidersCard, StackPrefs.KEY_MIN_SCALE_PCT, 70, 50, 92,
                s(UiStrings.K_SL_MIN_SCALE), "%", true);
        minScaleSeek = ms.seekBar;
        minScaleValTv = ms.valueTv;

        SliderHolder fd = addSliderRow(slidersCard, StackPrefs.KEY_FADE_STEP_PCT, 14, 0, 30,
                s(UiStrings.K_SL_FADE_STEP), "%", true);
        fadeStepSeek = fd.seekBar;
        fadeStepValTv = fd.valueTv;
        fadeSliderRow = fd.container;

        SliderHolder ti = addSliderRow(slidersCard, StackPrefs.KEY_TILT_INTENSITY_PCT,
                StackPrefs.DEF_TILT_INTENSITY_PCT, 0, 100,
                s(UiStrings.K_SL_TILT_INTENSITY), "%", true);
        tiltIntensitySeek = ti.seekBar;
        tiltIntensityValTv = ti.valueTv;

        SliderHolder bb = addSliderRow(slidersCard, StackPrefs.KEY_BACK_BLUR_PX,
                StackPrefs.DEF_BACK_BLUR_PX, 0, StackPrefs.MAX_BACK_BLUR_PX,
                s(UiStrings.K_SL_BACK_BLUR), "px", false);
        backBlurSeek = bb.seekBar;
        backBlurValTv = bb.valueTv;

        // Regla UX: botón local para restablecer únicamente los 6 sliders de curva sin tocar idioma ni cristal.
        TextView resetCurveBtn = createFlatButton(
                s(UiStrings.K_ACTION_RESET),
                isFrostedUi() ? 0x22B3261E : 0xFF410002,
                isFrostedUi() ? 0xFFB3261E : 0xFFFFB4AB,
                isFrostedUi() ? 0xAAB3261E : 0xFFDE3730,
                99f);
        resetCurveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                prefs.edit()
                        .putInt(StackPrefs.KEY_OVERLAP_PCT, 80)
                        .putInt(StackPrefs.KEY_SCALE_STEP_PCT, 8)
                        .putInt(StackPrefs.KEY_MIN_SCALE_PCT, 70)
                        .putInt(StackPrefs.KEY_FADE_STEP_PCT, 14)
                        .putInt(StackPrefs.KEY_TILT_INTENSITY_PCT, StackPrefs.DEF_TILT_INTENSITY_PCT)
                        .putInt(StackPrefs.KEY_BACK_BLUR_PX, StackPrefs.DEF_BACK_BLUR_PX)
                        .apply();
                syncControlsFromPrefs(!reducedMotion);
                syncPreview();
                updatePresetVisuals(!reducedMotion);
                showToastPill(s(UiStrings.K_MSG_CURVE_RESET_DONE));
            }
        });
        LinearLayout.LayoutParams rcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rcLp.topMargin = dp(12);
        slidersCard.addView(resetCurveBtn, rcLp);
    }

    private void buildTabCristal(LinearLayout panel) {
        // Sin los 3 switches inertes de code.html: Tab 3 controla los 5 modos reales de Liquid Glass.
        LinearLayout modesCard = createRootCard(0x9900E5FF);
        panel.addView(modesCard);

        addSectionTitle(modesCard, s(UiStrings.K_GLASS_MODES_TITLE), accentCyan());

        TextView modesDesc = new TextView(this);
        modesDesc.setText(s(UiStrings.K_GLASS_MODES_DESC));
        modesDesc.setIncludeFontPadding(true);
        modesDesc.setTextColor(textSecondary());
        modesDesc.setTextSize(12f);
        modesDesc.setPaddingRelative(0, 0, 0, dp(10));
        modesCard.addView(modesDesc);

        String[] modeLabels = new String[]{
                s(UiStrings.K_MODE_NEUTRAL),
                s(UiStrings.K_MODE_FROSTED),
                "AMOLED",
                "ElKing Tech",
                s(UiStrings.K_MODE_CLEAR)
        };
        int[] modeIds = new int[]{
                StackPrefs.STYLE_NEUTRAL,
                StackPrefs.STYLE_FROSTED,
                StackPrefs.STYLE_AMOLED,
                StackPrefs.STYLE_ELKING_TECH,
                StackPrefs.STYLE_TRANSPARENT
        };

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        modesCard.addView(row1);
        for (int i = 0; i < 3; i++) {
            addModeButton(row1, modeLabels[i], modeIds[i], i < 2);
        }

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2Lp.topMargin = dp(8);
        modesCard.addView(row2, r2Lp);
        for (int i = 3; i < 5; i++) {
            addModeButton(row2, modeLabels[i], modeIds[i], i == 3);
        }

        // Tarjeta informativa de solo lectura con estado real del motor óptico.
        LinearLayout infoCard = createRootCard(0x88D4AF37);
        panel.addView(infoCard, cardLayoutParams(dp(12)));

        addSectionTitle(infoCard, s(UiStrings.K_TELEMETRY_TITLE), accentGold());

        telemetryRenderTv = addInfoRow(infoCard, s(UiStrings.K_TEL_RENDERER), true);
        telemetryThermalTv = addInfoRow(infoCard, s(UiStrings.K_TEL_THERMAL), true);
        telemetryAngleTv = addInfoRow(infoCard, s(UiStrings.K_TEL_ANGLE), true);
        telemetryAngleTv.setTextDirection(View.TEXT_DIRECTION_LTR);
        telemetryMotionTv = addInfoRow(infoCard, s(UiStrings.K_TEL_MOTION), false);
    }

    private void addModeButton(LinearLayout row, String label, final int styleId, boolean addEndMargin) {
        boolean active = (uiGlassStyle == styleId);
        TextView btn = createFlatButton(
                label,
                active ? activePillBg() : flatRowFill(),
                active ? activePillText() : textPrimary(),
                active ? (isFrostedUi() ? 0xFF0B1526 : 0xFF00E5FF) : flatRowStroke(),
                14f);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                if (uiGlassStyle != styleId) {
                    prefs.edit().putInt(StackPrefs.KEY_UI_GLASS_STYLE, styleId).apply();
                    recreate();
                }
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (addEndMargin) {
            lp.setMarginEnd(dp(8));
        }
        row.addView(btn, lp);
    }

    private TextView addInfoRow(LinearLayout parent, String label, boolean addBottomMargin) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(42));
        float innerR = LiquidGlassUiEngine.concentricRadiusDp(CARD_OUTER_RADIUS_DP, CARD_PADDING_DP);
        row.setBackground(flatPillBg(flatRowFill(), flatRowStroke(), innerR));
        row.setPaddingRelative(dp(12), dp(8), dp(12), dp(8));

        TextView k = new TextView(this);
        k.setText(label);
        k.setIncludeFontPadding(true);
        k.setMaxLines(2);
        k.setEllipsize(TextUtils.TruncateAt.END);
        k.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        k.setTextColor(textSecondary());
        k.setTextSize(12f);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        klp.setMarginEnd(dp(12));
        row.addView(k, klp);

        TextView val = new TextView(this);
        val.setIncludeFontPadding(true);
        val.setMaxLines(2);
        val.setEllipsize(TextUtils.TruncateAt.END);
        val.setTextColor(textPrimary());
        val.setTextSize(12f);
        val.setTypeface(Typeface.MONOSPACE);
        val.setFontFeatureSettings("tnum");
        val.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        row.addView(val);

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (addBottomMargin) {
            rlp.bottomMargin = dp(8);
        }
        parent.addView(row, rlp);
        return val;
    }

    private void buildTabAjustes(LinearLayout panel) {
        // Tarjeta 1: Guía rápida + nota sin su + botón Reset.
        LinearLayout guideCard = createRootCard(0x8800E5FF);
        panel.addView(guideCard);

        addSectionTitle(guideCard, s(UiStrings.K_GUIDE_TITLE), accentCyan());

        TextView guideTv = new TextView(this);
        guideTv.setText(s(UiStrings.K_GUIDE_BODY));
        guideTv.setIncludeFontPadding(true);
        guideTv.setTextColor(textSecondary());
        guideTv.setTextSize(12f);
        guideTv.setLineSpacing(dp(2), 1.15f);
        guideCard.addView(guideTv);

        TextView noSuNote = new TextView(this);
        noSuNote.setText(s(UiStrings.K_NO_SU_NOTE));
        noSuNote.setIncludeFontPadding(true);
        noSuNote.setTextColor(textMuted());
        noSuNote.setTextSize(11.5f);
        noSuNote.setPaddingRelative(0, dp(8), 0, dp(12));
        guideCard.addView(noSuNote);

        TextView resetBtn = createFlatButton(
                s(UiStrings.K_ACTION_RESET),
                isFrostedUi() ? 0x22B3261E : 0xFF410002,
                isFrostedUi() ? 0xFFB3261E : 0xFFFFB4AB,
                isFrostedUi() ? 0xAAB3261E : 0xFFDE3730,
                99f);
        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                String keepLangCode = StackPrefs.getStoredLangCode(MainActivity.this);
                boolean keepLangEs = "es".equals(StackPrefs.resolveEffectiveLangCode(MainActivity.this));
                prefs.edit()
                        .putBoolean(StackPrefs.KEY_ENABLED, true)
                        .putBoolean(StackPrefs.KEY_SYMMETRIC, false)
                        .putBoolean(StackPrefs.KEY_FADE_BACK, true)
                        .putBoolean(StackPrefs.KEY_SMART_TRANSITION, true)
                        .putInt(StackPrefs.KEY_OVERLAP_PCT, 80)
                        .putInt(StackPrefs.KEY_SCALE_STEP_PCT, 8)
                        .putInt(StackPrefs.KEY_MIN_SCALE_PCT, 70)
                        .putInt(StackPrefs.KEY_FADE_STEP_PCT, 14)
                        .putInt(StackPrefs.KEY_RECENTS_STYLE, StackPrefs.DEF_RECENTS_STYLE)
                        .putInt(StackPrefs.KEY_TILT_INTENSITY_PCT, StackPrefs.DEF_TILT_INTENSITY_PCT)
                        .putBoolean(StackPrefs.KEY_MINI_MODE, false)
                        .putInt(StackPrefs.KEY_BACK_BLUR_PX, StackPrefs.DEF_BACK_BLUR_PX)
                        .putBoolean(StackPrefs.KEY_HIDE_REAR_HEADERS, true)
                        .putBoolean(StackPrefs.KEY_REVERSE_STACK, false)
                        .putInt(StackPrefs.KEY_UI_GLASS_STYLE, StackPrefs.DEF_UI_GLASS_STYLE)
                        .putString(StackPrefs.KEY_LANG_CODE, keepLangCode)
                        .putBoolean(StackPrefs.KEY_LANG_ES, keepLangEs)
                        .apply();
                showToastPill(s(UiStrings.K_MSG_RESET_DONE));
                recreate();
            }
        });
        guideCard.addView(resetBtn);

        // Tarjeta 2: Soporte ElKing Tech + botones + mini-banner completo.
        LinearLayout supportCard = createRootCard(0x99D4AF37);
        panel.addView(supportCard, cardLayoutParams(dp(12)));

        addSectionTitle(supportCard, s(UiStrings.K_SUPPORT_TITLE), accentGold());

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        supportCard.addView(row1);

        TextView checkUpdBtn = createFlatButton(
                s(UiStrings.K_ACTION_CHECK_UPDATES),
                isFrostedUi() ? 0x22007A8C : 0xFF00363D,
                accentCyan(),
                isFrostedUi() ? 0x77007A8C : 0xAA00E5FF,
                99f);
        checkUpdBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                runUpdateCheck(true);
            }
        });
        LinearLayout.LayoutParams cuLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        cuLp.setMarginEnd(dp(8));
        row1.addView(checkUpdBtn, cuLp);

        TextView bugBtn = createFlatButton(
                s(UiStrings.K_ACTION_REPORT_BUG),
                isFrostedUi() ? 0x228A6800 : 0xFF3C2F00,
                accentGold(),
                isFrostedUi() ? 0x778A6800 : 0xAAD4AF37,
                99f);
        bugBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                openUrl(UpdateChecker.BUG_REPORT_URL);
            }
        });
        row1.addView(bugBtn, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2Lp.topMargin = dp(8);
        supportCard.addView(row2, r2Lp);

        TextView tgBtn = createFlatButton(
                s(UiStrings.K_ACTION_TELEGRAM),
                flatRowFill(),
                accentCyan(),
                isFrostedUi() ? 0x77007A8C : 0x8800E5FF,
                99f);
        tgBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                openUrl(TELEGRAM_CHANNEL_URL);
            }
        });
        LinearLayout.LayoutParams tgLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        tgLp.setMarginEnd(dp(8));
        row2.addView(tgBtn, tgLp);

        TextView donateBtn = createFlatButton(
                s(UiStrings.K_ACTION_DONATE),
                isFrostedUi() ? 0x228A6800 : 0x33D4AF37,
                accentGold(),
                isFrostedUi() ? 0x888A6800 : 0xAAD4AF37,
                99f);
        donateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                openUrl(PAYPAL_DONATE_URL);
            }
        });
        row2.addView(donateBtn, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        // Mini-banner plano interno (sin vidrio anidado) para contacto directo.
        float innerR = LiquidGlassUiEngine.concentricRadiusDp(CARD_OUTER_RADIUS_DP, CARD_PADDING_DP);
        LinearLayout supportBanner = new LinearLayout(this);
        supportBanner.setOrientation(LinearLayout.VERTICAL);
        supportBanner.setBackground(flatPillBg(flatRowFill(), isFrostedUi() ? 0x668A6800 : 0x66D4AF37, innerR));
        supportBanner.setPaddingRelative(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sbLp.topMargin = dp(10);

        TextView sbTag = new TextView(this);
        sbTag.setText(s(UiStrings.K_BANNER_TAG));
        sbTag.setIncludeFontPadding(true);
        sbTag.setTextColor(accentGold());
        sbTag.setTextSize(10f);
        sbTag.setTypeface(Typeface.DEFAULT_BOLD);
        supportBanner.addView(sbTag);

        TextView sbTitle = new TextView(this);
        sbTitle.setText(s(UiStrings.K_BANNER_TITLE));
        sbTitle.setIncludeFontPadding(true);
        sbTitle.setTextColor(textPrimary());
        sbTitle.setTextSize(13f);
        sbTitle.setTypeface(Typeface.DEFAULT_BOLD);
        sbTitle.setPaddingRelative(0, dp(4), 0, dp(2));
        supportBanner.addView(sbTitle);

        TextView sbSub = new TextView(this);
        sbSub.setText(s(UiStrings.K_BANNER_SUB));
        sbSub.setIncludeFontPadding(true);
        sbSub.setTextColor(textSecondary());
        sbSub.setTextSize(11.5f);
        sbSub.setPaddingRelative(0, 0, 0, dp(10));
        supportBanner.addView(sbSub);

        TextView sbCta = createFlatButton(
                s(UiStrings.K_BANNER_CTA),
                isFrostedUi() ? 0x22007A8C : 0xFF192438,
                textPrimary(),
                flatRowStroke(),
                99f);
        supportBanner.addView(sbCta);

        View.OnClickListener openContact = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                openUrl(DIRECT_CONTACT_URL);
            }
        };
        supportBanner.setOnClickListener(openContact);
        sbCta.setOnClickListener(openContact);
        supportCard.addView(supportBanner, sbLp);
    }

    private LinearLayout buildFloatingDock() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackground(floatingGlassBg(DOCK_RADIUS_DP, isFrostedUi() ? 0xC8F4F8FD : 0xC80A111E, 0xCC00E5FF));
        wrap.setPaddingRelative(dp(6), dp(6), dp(6), dp(6));

        dockGridHost = new FrameLayout(this);
        dockGridHost.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        wrap.addView(dockGridHost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dockIndicator = new View(this);
        // Píldora flotante Liquid Glass real con agrandamiento, elasticidad y arrastre táctil.
        dockIndicator.setBackground(floatingGlassBg(
                99f,
                isFrostedUi() ? 0xE60B1526 : 0x6B00E5FF,
                isFrostedUi() ? 0xFF0B1526 : 0xFF00E5FF));
        // Altura 0 inicialmente: se ajusta al alto real de tabRow para evitar que el dock ocupe toda la pantalla.
        FrameLayout.LayoutParams indLp = new FrameLayout.LayoutParams(
                0, 0, Gravity.START | Gravity.CENTER_VERTICAL);
        dockGridHost.addView(dockIndicator, indLp);

        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        dockGridHost.addView(tabRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String[] names = new String[]{
                s(UiStrings.K_TAB_STACK),
                s(UiStrings.K_TAB_CURVE),
                s(UiStrings.K_TAB_GLASS),
                s(UiStrings.K_TAB_SETTINGS)
        };

        for (int i = 0; i < TAB_COUNT; i++) {
            final int tabIdx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(dp(48));
            item.setPaddingRelative(dp(4), dp(6), dp(4), dp(6));

            DockIconDrawable icon = new DockIconDrawable(i, density());
            View iconView = new View(this);
            iconView.setBackground(icon);
            LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            item.addView(iconView, icLp);

            TextView lbl = new TextView(this);
            lbl.setText(names[i]);
            lbl.setTextSize(10.0f);
            lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setIncludeFontPadding(true);
            lbl.setMaxLines(2);
            lbl.setEllipsize(TextUtils.TruncateAt.END);
            lbl.setGravity(Gravity.CENTER);
            lbl.setPaddingRelative(0, dp(2), 0, 0);
            item.addView(lbl);
            item.setClickable(false);
            item.setFocusable(false);

            dockTabButtons[i] = item;
            dockTabIcons[i] = icon;
            dockTabLabels[i] = lbl;
            tabRow.addView(item, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        // Arrastre interactivo de la píldora Liquid Glass por el dock con lift, squash y snap con resorte.
        dockGridHost.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                if (ev == null) return false;
                int w = v.getWidth();
                if (w <= 0) return false;
                int slotW = w / TAB_COUNT;
                float maxTx = slotW * (TAB_COUNT - 1);
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    dockDragging = true;
                    dockLastX = ev.getX();
                    float clampedX = Math.max(0f, Math.min(w - 1f, ev.getX()));
                    int rawIdx = Math.max(0, Math.min(TAB_COUNT - 1, (int) (clampedX / slotW)));
                    int targetTab = isRtlLayout() ? (TAB_COUNT - 1 - rawIdx) : rawIdx;
                    lastDockHoverTab = targetTab;
                    float tx = Math.max(0f, Math.min(maxTx, clampedX - slotW * 0.5f));
                    dockIndicator.animate().cancel();
                    if (!reducedMotion) {
                        dockIndicator.animate().translationX(tx).scaleX(1.12f).scaleY(1.10f)
                                .setDuration(95L).setInterpolator(INTERP_DROPLET).start();
                    } else {
                        dockIndicator.setTranslationX(rawIdx * slotW);
                    }
                    updateDockTextTint(targetTab);
                    triggerHaptic(v, false);
                    return true;
                } else if (action == MotionEvent.ACTION_MOVE && dockDragging) {
                    float dx = Math.abs(ev.getX() - dockLastX);
                    dockLastX = ev.getX();
                    float clampedX = Math.max(0f, Math.min(w - 1f, ev.getX()));
                    float tx = Math.max(0f, Math.min(maxTx, clampedX - slotW * 0.5f));
                    dockIndicator.setTranslationX(tx);
                    if (!reducedMotion) {
                        float stretch = Math.min(1.20f, 1.10f + dx * 0.008f);
                        dockIndicator.setScaleX(stretch);
                        dockIndicator.setScaleY(1f / (float) Math.sqrt(stretch));
                    }
                    int rawIdx = Math.max(0, Math.min(TAB_COUNT - 1, (int) (clampedX / slotW)));
                    int targetTab = isRtlLayout() ? (TAB_COUNT - 1 - rawIdx) : rawIdx;
                    if (targetTab != lastDockHoverTab) {
                        lastDockHoverTab = targetTab;
                        updateDockTextTint(targetTab);
                        triggerHaptic(v, false);
                    }
                    return true;
                } else if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) && dockDragging) {
                    dockDragging = false;
                    int targetTab = (action == MotionEvent.ACTION_UP && lastDockHoverTab >= 0)
                            ? lastDockHoverTab : activeTab;
                    dockIndicator.animate().cancel();
                    if (!reducedMotion) {
                        dockIndicator.animate().scaleX(1f).scaleY(1f)
                                .setDuration(DUR_CAPSULE_MS).setInterpolator(INTERP_BOUNCE).start();
                    }
                    if (action == MotionEvent.ACTION_UP) {
                        applyActiveTab(targetTab, true);
                    } else {
                        updateDockTextTint(activeTab);
                        positionDockIndicator(activeTab, !reducedMotion);
                    }
                    return true;
                }
                return false;
            }
        });

        dockGridHost.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if ((r - l) != (or - ol) || (b - t) != (ob - ot)) {
                    positionDockIndicator(activeTab, false);
                }
            }
        });
        return wrap;
    }

    private FrameLayout buildToastPill() {
        FrameLayout pill = new FrameLayout(this);
        pill.setBackground(floatingGlassBg(99f, isFrostedUi() ? 0xE6F4F8FD : 0xE6192438, 0xCC00E5FF));
        pill.setPaddingRelative(dp(16), dp(8), dp(16), dp(8));

        toastTextTv = new TextView(this);
        toastTextTv.setTextColor(accentCyan());
        toastTextTv.setTextSize(12.5f);
        toastTextTv.setTypeface(Typeface.DEFAULT_BOLD);
        pill.addView(toastTextTv);
        return pill;
    }

    private void showToastPill(String msg) {
        if (toastPill == null || toastTextTv == null) return;
        toastTextTv.setText(msg);
        uiHandler.removeCallbacks(hideToastRunnable);
        toastPill.animate().cancel();
        toastPill.setVisibility(View.VISIBLE);
        if (reducedMotion) {
            toastPill.setAlpha(1f);
            toastPill.setTranslationY(0f);
            toastPill.setScaleX(1f);
            toastPill.setScaleY(1f);
        } else {
            toastPill.setAlpha(0f);
            toastPill.setTranslationY(-dp(18));
            toastPill.setScaleX(0.94f);
            toastPill.setScaleY(0.94f);
            toastPill.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(DUR_SHEET_MS)
                    .setInterpolator(INTERP_SHEET)
                    .start();
        }
        uiHandler.postDelayed(hideToastRunnable, TOAST_VISIBLE_MS);
    }

    private void hideToastPill() {
        if (toastPill == null || toastPill.getVisibility() != View.VISIBLE) return;
        toastPill.animate().cancel();
        if (reducedMotion) {
            toastPill.setVisibility(View.GONE);
            return;
        }
        toastPill.animate()
                .alpha(0f)
                .translationY(-dp(14))
                .setDuration(DUR_DROPLET_MS)
                .setInterpolator(INTERP_DROPLET)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        toastPill.setVisibility(View.GONE);
                    }
                })
                .start();
    }

    private void applyActiveTab(int nextTab, boolean animate) {
        int prevTab = activeTab;
        activeTab = clampTab(nextTab);

        // Pausa el redibujado de la vista previa mientras la pestaña Pila está oculta.
        if (previewView != null) {
            previewView.setPreviewActive(activeTab == TAB_PILA);
        }
        if (activeTab == TAB_CRISTAL) {
            updateTelemetryViews();
        }

        for (int i = 0; i < TAB_COUNT; i++) {
            boolean selected = (i == activeTab);
            dockTabButtons[i].setSelected(selected);
            int tint = selected ? (isFrostedUi() ? 0xFFFFFFFF : 0xFFECF0FF) : textSecondary();
            dockTabLabels[i].setTextColor(tint);
            dockTabIcons[i].setColor(tint);

            final LinearLayout panel = tabPanels[i];
            panel.animate().cancel();
            if (selected) {
                panel.setVisibility(View.VISIBLE);
                if (animate && !reducedMotion && prevTab != activeTab) {
                    float dir = (activeTab > prevTab ? 1f : -1f) * (isRtlLayout() ? -1f : 1f);
                    panel.setAlpha(0f);
                    panel.setTranslationX(dir * dp(24));
                    panel.animate()
                            .alpha(1f)
                            .translationX(0f)
                            .setDuration(DUR_TAB_MS)
                            .setInterpolator(INTERP_TAB)
                            .start();
                } else {
                    panel.setAlpha(1f);
                    panel.setTranslationX(0f);
                }
            } else {
                panel.setVisibility(View.GONE);
                panel.setAlpha(1f);
                panel.setTranslationX(0f);
            }
        }

        positionDockIndicator(activeTab, animate && !reducedMotion);
    }

    private void positionDockIndicator(int tabIdx, boolean animate) {
        if (dockGridHost == null || dockIndicator == null) return;
        int w = dockGridHost.getWidth();
        if (w <= 0) return;
        int slotW = w / TAB_COUNT;
        int slotH = dockGridHost.getChildCount() > 1 ? dockGridHost.getChildAt(1).getHeight() : dockGridHost.getHeight();
        if (slotH <= 0) return;
        ViewGroup.LayoutParams lp = dockIndicator.getLayoutParams();
        if (lp.width != slotW || lp.height != slotH) {
            lp.width = slotW;
            lp.height = slotH;
            dockIndicator.setLayoutParams(lp);
        }
        float targetX = (isRtlLayout() ? (TAB_COUNT - 1 - tabIdx) : tabIdx) * slotW;
        dockIndicator.animate().cancel();
        if (animate && !reducedMotion) {
            dockIndicator.animate()
                    .translationX(targetX)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(DUR_CAPSULE_MS)
                    .setInterpolator(INTERP_BOUNCE)
                    .start();
        } else {
            dockIndicator.setTranslationX(targetX);
            dockIndicator.setScaleX(1f);
            dockIndicator.setScaleY(1f);
        }
    }

    private void updateDockTextTint(int hoveredTab) {
        int activeTint = isFrostedUi() ? 0xFFFFFFFF : 0xFFECF0FF;
        for (int i = 0; i < TAB_COUNT; i++) {
            int tint = (i == hoveredTab) ? activeTint : textSecondary();
            if (dockTabLabels[i] != null) dockTabLabels[i].setTextColor(tint);
            if (dockTabIcons[i] != null) dockTabIcons[i].setColor(tint);
        }
    }

    private void updatePresetTextTint(int hoveredIdx) {
        int activeTint = isFrostedUi() ? 0xFFFFFFFF : 0xFFECF0FF;
        for (int i = 0; i < PRESET_COUNT; i++) {
            if (presetButtons[i] != null) {
                presetButtons[i].setTextColor(i == hoveredIdx ? activeTint : textSecondary());
            }
        }
    }

    private void applyPreset(int idx) {
        if (idx < 0 || idx >= PRESET_COUNT) return;
        triggerHaptic(presetButtons[idx], true);

        int ov = PRESET_OV[idx];
        int step = PRESET_STEP[idx];
        int minSc = PRESET_MIN_SC[idx];
        int fade = PRESET_FADE[idx];
        int tilt = PRESET_TILT[idx];
        boolean mini = PRESET_MINI[idx];

        prefs.edit()
                .putInt(StackPrefs.KEY_OVERLAP_PCT, ov)
                .putInt(StackPrefs.KEY_SCALE_STEP_PCT, step)
                .putInt(StackPrefs.KEY_MIN_SCALE_PCT, minSc)
                .putInt(StackPrefs.KEY_FADE_STEP_PCT, fade)
                .putInt(StackPrefs.KEY_TILT_INTENSITY_PCT, tilt)
                .putBoolean(StackPrefs.KEY_MINI_MODE, mini)
                .apply();

        syncControlsFromPrefs(!reducedMotion);
        syncPreview();
        updatePresetVisuals(!reducedMotion);

        String name = (idx == 0) ? s(UiStrings.K_PRESET_CLASSIC)
                : (idx == 1) ? s(UiStrings.K_PRESET_COMPACT)
                : (idx == 2) ? s(UiStrings.K_PRESET_SOFT)
                : s(UiStrings.K_PRESET_ONE_HAND);
        showToastPill(sf(UiStrings.K_MSG_PRESET_FMT, name));
    }

    private int detectMatchingPreset() {
        int ov = prefs.getInt(StackPrefs.KEY_OVERLAP_PCT, 80);
        int step = prefs.getInt(StackPrefs.KEY_SCALE_STEP_PCT, 8);
        int minSc = prefs.getInt(StackPrefs.KEY_MIN_SCALE_PCT, 70);
        int fade = prefs.getInt(StackPrefs.KEY_FADE_STEP_PCT, 14);
        int tilt = prefs.getInt(StackPrefs.KEY_TILT_INTENSITY_PCT, StackPrefs.DEF_TILT_INTENSITY_PCT);
        boolean mini = prefs.getBoolean(StackPrefs.KEY_MINI_MODE, false);
        for (int i = 0; i < PRESET_COUNT; i++) {
            if (ov == PRESET_OV[i] && step == PRESET_STEP[i]
                    && minSc == PRESET_MIN_SC[i] && fade == PRESET_FADE[i]
                    && tilt == PRESET_TILT[i] && mini == PRESET_MINI[i]) {
                return i;
            }
        }
        return -1;
    }

    private void updatePresetVisuals(boolean animate) {
        int matched = detectMatchingPreset();
        if (presetBadgeTv != null) {
            int activeStyle = Math.max(0, Math.min(StackPrefs.RECENTS_STYLE_COUNT - 1,
                    prefs.getInt(StackPrefs.KEY_RECENTS_STYLE, StackPrefs.DEF_RECENTS_STYLE)));
            presetBadgeTv.setText(s(UiStrings.styleKey(activeStyle)));
        }
        updatePresetTextTint(matched);
        if (presetHost == null || presetIndicator == null) return;
        int availW = presetHost.getWidth() - presetHost.getPaddingStart() - presetHost.getPaddingEnd();
        if (availW <= 0) return;

        if (matched < 0) {
            presetIndicator.animate().cancel();
            presetIndicator.setAlpha(0f);
            return;
        }
        int slotW = availW / PRESET_COUNT;
        int slotH = presetHost.getChildCount() > 1
                ? presetHost.getChildAt(1).getHeight()
                : (presetHost.getHeight() - presetHost.getPaddingTop() - presetHost.getPaddingBottom());
        if (slotH <= 0) return;
        ViewGroup.LayoutParams lp = presetIndicator.getLayoutParams();
        if (lp.width != slotW || lp.height != slotH) {
            lp.width = slotW;
            lp.height = slotH;
            presetIndicator.setLayoutParams(lp);
        }
        float targetX = (isRtlLayout() ? (PRESET_COUNT - 1 - matched) : matched) * slotW;
        presetIndicator.animate().cancel();
        if (animate && !reducedMotion) {
            presetIndicator.animate()
                    .alpha(1f)
                    .translationX(targetX)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(DUR_CAPSULE_MS)
                    .setInterpolator(INTERP_BOUNCE)
                    .start();
        } else {
            presetIndicator.setAlpha(1f);
            presetIndicator.setTranslationX(targetX);
            presetIndicator.setScaleX(1f);
            presetIndicator.setScaleY(1f);
        }
    }

    private void syncControlsFromPrefs(boolean animateSliders) {
        programmaticSync = true;
        try {
            if (masterSwitch != null) masterSwitch.setChecked(prefs.getBoolean(StackPrefs.KEY_ENABLED, true), false);
            if (symSwitch != null) symSwitch.setChecked(prefs.getBoolean(StackPrefs.KEY_SYMMETRIC, false), false);
            boolean fadeEnabled = prefs.getBoolean(StackPrefs.KEY_FADE_BACK, true);
            if (fadeBackSwitch != null) fadeBackSwitch.setChecked(fadeEnabled, false);
            if (smartTransSwitch != null) smartTransSwitch.setChecked(prefs.getBoolean(StackPrefs.KEY_SMART_TRANSITION, true), false);
            if (miniModeSwitch != null) miniModeSwitch.setChecked(prefs.getBoolean(StackPrefs.KEY_MINI_MODE, false), false);
            if (hideRearHeadersSwitch != null) hideRearHeadersSwitch.setChecked(prefs.getBoolean(StackPrefs.KEY_HIDE_REAR_HEADERS, true), false);
            if (reverseStackSwitch != null) reverseStackSwitch.setChecked(prefs.getBoolean(StackPrefs.KEY_REVERSE_STACK, false), false);

            setSliderTarget(overlapSeek, prefs.getInt(StackPrefs.KEY_OVERLAP_PCT, 80) - 30, animateSliders);
            setSliderTarget(scaleStepSeek, prefs.getInt(StackPrefs.KEY_SCALE_STEP_PCT, 8) - 2, animateSliders);
            setSliderTarget(minScaleSeek, prefs.getInt(StackPrefs.KEY_MIN_SCALE_PCT, 70) - 50, animateSliders);
            setSliderTarget(fadeStepSeek, prefs.getInt(StackPrefs.KEY_FADE_STEP_PCT, 14), animateSliders);
            setSliderTarget(tiltIntensitySeek,
                    prefs.getInt(StackPrefs.KEY_TILT_INTENSITY_PCT, StackPrefs.DEF_TILT_INTENSITY_PCT),
                    animateSliders);
            setSliderTarget(backBlurSeek,
                    prefs.getInt(StackPrefs.KEY_BACK_BLUR_PX, StackPrefs.DEF_BACK_BLUR_PX),
                    animateSliders);

            if (fadeSliderRow != null) {
                fadeSliderRow.setAlpha(fadeEnabled ? 1f : 0.45f);
            }
            if (fadeStepSeek != null) {
                fadeStepSeek.setEnabled(fadeEnabled);
            }
        } finally {
            programmaticSync = false;
        }
        updateStyleChipVisuals();
        updatePresetVisuals(false);
    }

    private void setSliderTarget(final SeekBar sb, int targetProgress, boolean animate) {
        if (sb == null) return;
        int clamped = Math.max(0, Math.min(sb.getMax(), targetProgress));
        if (!animate || reducedMotion) {
            sb.setProgress(clamped);
            return;
        }
        int start = sb.getProgress();
        if (start == clamped) return;
        ValueAnimator anim = ValueAnimator.ofInt(start, clamped);
        anim.setDuration(DUR_DROPLET_MS);
        anim.setInterpolator(INTERP_DROPLET);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                sb.setProgress((Integer) animation.getAnimatedValue());
            }
        });
        anim.start();
    }

    private void playInitialStagger() {
        LinearLayout panel = tabPanels[activeTab];
        if (panel == null) return;
        int count = panel.getChildCount();
        int stepMs = balancedMotion ? 20 : 35;
        int maxItems = balancedMotion ? Math.min(count, 2) : count;
        for (int i = 0; i < maxItems; i++) {
            View card = panel.getChildAt(i);
            card.setAlpha(0f);
            card.setTranslationY(dp(20));
            card.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(DUR_TAB_MS)
                    .setStartDelay(Math.min(280L, (long) i * stepMs))
                    .setInterpolator(INTERP_CAPSULE)
                    .start();
        }
    }

    private String getLocalizedRenderLabel() {
        int mode = LiquidGlassUiEngine.getActiveRenderMode();
        if (mode == LiquidGlassUiEngine.RENDER_AGSL_FULL) {
            return sf(UiStrings.K_RENDER_AGSL_FULL_FMT, String.valueOf(Build.VERSION.SDK_INT));
        } else if (mode == LiquidGlassUiEngine.RENDER_AGSL_LITE) {
            return s(UiStrings.K_RENDER_AGSL_LITE);
        } else if (mode == LiquidGlassUiEngine.RENDER_FALLBACK_2D) {
            return s(UiStrings.K_RENDER_FALLBACK_2D);
        }
        return Build.VERSION.SDK_INT >= 33 ? s(UiStrings.K_RENDER_READY) : s(UiStrings.K_RENDER_NO_AGSL);
    }

    private void updateTelemetryViews() {
        if (telemetryRenderTv != null) {
            telemetryRenderTv.setText(getLocalizedRenderLabel());
        }
        if (telemetryThermalTv != null) {
            int tier = (thermalGovernor != null)
                    ? thermalGovernor.getCurrentTier()
                    : ThermalGlassGovernor.TIER_OPTIMAL;
            float scale = (thermalGovernor != null) ? thermalGovernor.getCurrentCaptureScale() : 0.50f;
            String tierLabel = (tier == ThermalGlassGovernor.TIER_SEVERE_FALLBACK)
                    ? s(UiStrings.K_THERMAL_SEVERE)
                    : (tier == ThermalGlassGovernor.TIER_MODERATE
                            ? s(UiStrings.K_THERMAL_MODERATE)
                            : s(UiStrings.K_THERMAL_OPTIMAL));
            telemetryThermalTv.setText(String.format(Locale.US, "%s • %s", tierLabel,
                    techLtr(String.format(Locale.US, "%.2fx", scale))));
        }
        if (telemetryAngleTv != null) {
            boolean allowed = (thermalGovernor == null) || thermalGovernor.allowGravitySensor();
            float deg = (gravityController != null)
                    ? (float) Math.toDegrees(gravityController.getCurrentAngleRad())
                    : 30f;
            telemetryAngleTv.setText(allowed
                    ? String.format(Locale.US, "%.1f°", deg)
                    : s(UiStrings.K_ANGLE_PAUSED));
        }
        if (telemetryMotionTv != null) {
            String mode = reducedMotion
                    ? s(UiStrings.K_MOTION_REDUCED)
                    : (balancedMotion ? s(UiStrings.K_MOTION_BALANCED) : s(UiStrings.K_MOTION_FULL));
            telemetryMotionTv.setText(mode);
        }
    }

    private void addSectionTitle(LinearLayout parent, String text, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(11f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPaddingRelative(0, dp(2), 0, dp(8));
        parent.addView(tv);
    }

    private LiquidGlassSwitch createGlassSwitch() {
        LiquidGlassSwitch sw = new LiquidGlassSwitch(this, uiGlassStyle, density(), accentCyan(), isFrostedUi());
        glassSwitches.add(sw);
        return sw;
    }

    private TextView createFlatButton(String label, int fillColor, int textColor, int strokeColor, float cornerDp) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(12f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setIncludeFontPadding(true);
        btn.setMaxLines(2);
        btn.setEllipsize(TextUtils.TruncateAt.END);
        btn.setGravity(Gravity.CENTER);
        btn.setMinHeight(dp(42));
        btn.setPaddingRelative(dp(10), dp(9), dp(10), dp(9));
        btn.setBackground(flatPillBg(fillColor, strokeColor, cornerDp));
        LiquidGlassUiEngine.attachSquishTouch(btn);
        return btn;
    }

    private LiquidGlassSwitch addSwitchRow(LinearLayout parent, final String key, boolean defVal,
                                           final String title, String sub, boolean addBottomMargin) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(56));
        float innerR = LiquidGlassUiEngine.concentricRadiusDp(CARD_OUTER_RADIUS_DP, CARD_PADDING_DP);
        row.setBackground(flatPillBg(flatRowFill(), flatRowStroke(), innerR));
        row.setPaddingRelative(dp(12), dp(10), dp(12), dp(10));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        colLp.setMarginEnd(dp(10));

        TextView tvT = new TextView(this);
        tvT.setText(title);
        tvT.setTextColor(textPrimary());
        tvT.setTextSize(13.5f);
        tvT.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvT);

        TextView tvS = new TextView(this);
        tvS.setText(sub);
        tvS.setTextColor(textSecondary());
        tvS.setTextSize(11.5f);
        textCol.addView(tvS);

        row.addView(textCol, colLp);

        LiquidGlassSwitch sw = createGlassSwitch();
        sw.setContentDescription(title);
        sw.setChecked(prefs.getBoolean(key, defVal), false);
        sw.setOnCheckedChangeListener(new SwitchListener() {
            @Override
            public void onCheckedChanged(LiquidGlassSwitch view, boolean isChecked) {
                if (programmaticSync) return;
                triggerHaptic(view, false);
                prefs.edit().putBoolean(key, isChecked).apply();
                if (StackPrefs.KEY_FADE_BACK.equals(key)) {
                    if (fadeSliderRow != null) fadeSliderRow.setAlpha(isChecked ? 1f : 0.45f);
                    if (fadeStepSeek != null) fadeStepSeek.setEnabled(isChecked);
                }
                syncPreview();
                updatePresetVisuals(!reducedMotion);
                showToastPill(sf(isChecked ? UiStrings.K_MSG_TOGGLE_ON_FMT : UiStrings.K_MSG_TOGGLE_OFF_FMT, title));
            }
        });
        row.addView(sw);

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (addBottomMargin) {
            rlp.bottomMargin = dp(8);
        }
        parent.addView(row, rlp);
        return sw;
    }

    private static final class SliderHolder {
        final LinearLayout container;
        final SeekBar seekBar;
        final TextView valueTv;

        SliderHolder(LinearLayout container, SeekBar seekBar, TextView valueTv) {
            this.container = container;
            this.seekBar = seekBar;
            this.valueTv = valueTv;
        }
    }

    private SliderHolder addSliderRow(LinearLayout parent, final String key, int defVal,
                                      final int minVal, final int maxVal,
                                      final String title, final String unit, boolean addBottomMargin) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        float innerR = LiquidGlassUiEngine.concentricRadiusDp(CARD_OUTER_RADIUS_DP, CARD_PADDING_DP);
        box.setBackground(flatPillBg(flatRowFill(), flatRowStroke(), innerR));
        box.setPaddingRelative(dp(12), dp(10), dp(12), dp(8));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        box.addView(head);

        TextView labelTv = new TextView(this);
        labelTv.setText(title);
        labelTv.setTextColor(textPrimary());
        labelTv.setTextSize(13f);
        labelTv.setTypeface(Typeface.DEFAULT_BOLD);
        head.addView(labelTv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int cur = Math.max(minVal, Math.min(maxVal, prefs.getInt(key, defVal)));
        final TextView valTv = new TextView(this);
        valTv.setText(String.format(Locale.US, "%d%s", cur, unit));
        valTv.setTextColor(accentCyan());
        valTv.setTextSize(12.5f);
        valTv.setTypeface(Typeface.MONOSPACE);
        valTv.setFontFeatureSettings("tnum");
        head.addView(valTv);

        SeekBar sb = new SeekBar(this);
        sb.setMax(maxVal - minVal);
        sb.setProgress(cur - minVal);
        sb.setSplitTrack(false);

        // Pista redondeada + thumb gota Liquid Glass real.
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setShape(GradientDrawable.RECTANGLE);
        trackBg.setCornerRadius(dp(6));
        trackBg.setColor(isFrostedUi() ? 0x442D435E : 0xFF1E293B);
        trackBg.setSize(0, dp(8));

        GradientDrawable trackFill = new GradientDrawable();
        trackFill.setShape(GradientDrawable.RECTANGLE);
        trackFill.setCornerRadius(dp(6));
        trackFill.setColor(accentCyan());
        trackFill.setSize(0, dp(8));

        LayerDrawable layers = new LayerDrawable(new Drawable[]{
                trackBg,
                new ClipDrawable(trackFill, Gravity.START, ClipDrawable.HORIZONTAL)
        });
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        sb.setProgressDrawable(layers);

        LiquidGlassUiEngine.LiquidGlassThumbDrawable thumb = new LiquidGlassUiEngine.LiquidGlassThumbDrawable(
                uiGlassStyle, density(), 28f, 18f,
                isFrostedUi() ? 0xEEFFFFFF : 0xB8E6FAFF,
                accentCyan());
        glassThumbs.add(thumb);
        sb.setThumb(thumb);
        sb.setThumbOffset(dp(2));
        sb.setPaddingRelative(dp(6), dp(10), dp(6), dp(6));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = minVal + progress;
                valTv.setText(String.format(Locale.US, "%d%s", val, unit));
                if (fromUser && !programmaticSync) {
                    prefs.edit().putInt(key, val).apply();
                    syncPreview();
                    updatePresetVisuals(false);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                triggerHaptic(seekBar, false);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        box.addView(sb);

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (addBottomMargin) {
            blp.bottomMargin = dp(8);
        }
        parent.addView(box, blp);
        return new SliderHolder(box, sb, valTv);
    }

    private void updateStyleChipVisuals() {
        int activeStyle = Math.max(0, Math.min(StackPrefs.RECENTS_STYLE_COUNT - 1,
                prefs.getInt(StackPrefs.KEY_RECENTS_STYLE, StackPrefs.DEF_RECENTS_STYLE)));
        if (presetBadgeTv != null) {
            presetBadgeTv.setText(s(UiStrings.styleKey(activeStyle)));
        }
        for (int i = 0; i < StackPrefs.RECENTS_STYLE_COUNT; i++) {
            TextView chip = styleChips[i];
            if (chip == null) continue;
            boolean active = (i == activeStyle);
            chip.setTextColor(active ? activePillText() : textPrimary());
            chip.setBackground(flatPillBg(
                    active ? activePillBg() : flatRowFill(),
                    active ? (isFrostedUi() ? 0xFF0B1526 : 0xFF00E5FF) : flatRowStroke(),
                    99f));
        }
    }

    private void syncPreview() {
        if (previewView == null) return;
        float angle = (gravityController != null)
                ? gravityController.getCurrentAngleRad()
                : GravitySpecularController.DEFAULT_ANGLE_RAD;
        previewView.setCurrentLabel(s(UiStrings.K_PREVIEW_CURRENT));
        previewView.setGlassAppearance(uiGlassStyle, angle);
        previewView.setParams(
                prefs.getBoolean(StackPrefs.KEY_SYMMETRIC, false),
                prefs.getBoolean(StackPrefs.KEY_FADE_BACK, true),
                prefs.getInt(StackPrefs.KEY_OVERLAP_PCT, 80),
                prefs.getInt(StackPrefs.KEY_SCALE_STEP_PCT, 8),
                prefs.getInt(StackPrefs.KEY_MIN_SCALE_PCT, 70),
                prefs.getInt(StackPrefs.KEY_FADE_STEP_PCT, 14),
                prefs.getInt(StackPrefs.KEY_RECENTS_STYLE, StackPrefs.DEF_RECENTS_STYLE),
                prefs.getInt(StackPrefs.KEY_TILT_INTENSITY_PCT, StackPrefs.DEF_TILT_INTENSITY_PCT),
                prefs.getBoolean(StackPrefs.KEY_MINI_MODE, false),
                prefs.getBoolean(StackPrefs.KEY_REVERSE_STACK, false),
                prefs.getInt(StackPrefs.KEY_BACK_BLUR_PX, StackPrefs.DEF_BACK_BLUR_PX)
        );
    }

    private void refreshStatus() {
        boolean xposedReady = StackPrefs.isWorldReadableActive(this);
        if (rootContent != null) {
            View dot = rootContent.findViewWithTag("status_dot");
            if (dot != null) {
                dot.setBackground(flatPillBg(xposedReady ? 0xFF22C55E : 0xFFF59E0B, 0, 99f));
            }
        }
        if (xposedStatusTv != null) {
            if (xposedReady) {
                xposedStatusTv.setText(s(UiStrings.K_STATUS_READY));
                xposedStatusTv.setTextColor(isFrostedUi() ? 0xFF0A6B34 : 0xFF22C55E);
            } else {
                xposedStatusTv.setText(s(UiStrings.K_STATUS_PENDING));
                xposedStatusTv.setTextColor(isFrostedUi() ? 0xFF9A5B00 : 0xFFF59E0B);
            }
        }
        if (detectedLauncherTv != null) {
            detectedLauncherTv.setText(detectedLauncherLabel + " (" + detectedLauncherPkg + ")");
        }
        if (romInfoTv != null) {
            romInfoTv.setText(sf(UiStrings.K_SYSTEM_FMT, techLtr(RomDetector.getSummary())));
        }
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable ignored) {}
    }

    private void showLanguageDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPaddingRelative(dp(18), dp(16), dp(18), dp(16));
        box.setBackground(floatingGlassBg(22f, isFrostedUi() ? 0xF2F4F8FD : 0xF20C1420, 0xCC00E5FF));

        TextView h = new TextView(this);
        h.setText(s(UiStrings.K_LANG_DIALOG_TITLE));
        h.setIncludeFontPadding(true);
        h.setTextColor(accentCyan());
        h.setTextSize(15f);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        h.setPaddingRelative(0, 0, 0, dp(10));
        box.addView(h);

        ScrollView sv = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        sv.addView(list, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Opción Sistema / Auto + los 8 endónimos nativos.
        addLanguageOption(list, dlg, StackPrefs.LANG_AUTO, s(UiStrings.K_LANG_SYSTEM_AUTO), "AUTO");
        for (int i = 0; i < UiStrings.LANG_COUNT; i++) {
            addLanguageOption(list, dlg, UiStrings.LANG_CODES[i],
                    UiStrings.LANG_ENDONYMS[i], UiStrings.LANG_SHORT_CHIPS[i]);
        }
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(320));
        box.addView(sv, svLp);

        TextView closeBtn = createFlatButton(
                s(UiStrings.K_ACTION_CLOSE),
                flatRowFill(),
                textPrimary(),
                flatRowStroke(),
                99f);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, false);
                dlg.dismiss();
            }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(10);
        box.addView(closeBtn, clp);

        dlg.setContentView(box);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(Math.min(dp(340), getResources().getDisplayMetrics().widthPixels - dp(40)),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dlg.show();
    }

    private void addLanguageOption(LinearLayout list, final Dialog dlg, final String code,
                                   String label, String shortChip) {
        boolean active = code.equalsIgnoreCase(storedLangCode);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(44));
        row.setPaddingRelative(dp(12), dp(8), dp(12), dp(8));
        row.setBackground(flatPillBg(
                active ? activePillBg() : flatRowFill(),
                active ? (isFrostedUi() ? 0xFF0B1526 : 0xFF00E5FF) : flatRowStroke(),
                12f));

        TextView nameTv = new TextView(this);
        nameTv.setText(label);
        nameTv.setIncludeFontPadding(true);
        nameTv.setTextColor(active ? activePillText() : textPrimary());
        nameTv.setTextSize(13.5f);
        nameTv.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        row.addView(nameTv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView codeTv = new TextView(this);
        codeTv.setText(shortChip);
        codeTv.setTextDirection(View.TEXT_DIRECTION_LTR);
        codeTv.setTextColor(active ? activePillText() : accentCyan());
        codeTv.setTextSize(11f);
        codeTv.setTypeface(Typeface.MONOSPACE);
        row.addView(codeTv);

        LiquidGlassUiEngine.attachSquishTouch(row);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                dlg.dismiss();
                if (!code.equalsIgnoreCase(storedLangCode)) {
                    StackPrefs.saveLanguage(MainActivity.this, code);
                    recreate();
                }
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        list.addView(row, lp);
    }

    private void runUpdateCheck(final boolean manual) {
        if (manual) {
            showToastPill(s(UiStrings.K_UPD_CHECKING));
        }
        UpdateChecker.check(this, APP_VERSION, new UpdateChecker.Callback() {
            @Override
            public void onResult(UpdateChecker.Result res) {
                if (isFinishing() || isDestroyed() || res == null) return;
                if (res.error != null) {
                    if (manual) {
                        showToastPill(sf(UiStrings.K_UPD_OFFLINE_FMT, res.error));
                    }
                    return;
                }
                if (res.hasUpdate) {
                    pendingDownloadUrl = res.downloadUrl;
                    if (updateCard != null) {
                        String kind = res.isPrerelease ? " (Beta)" : "";
                        updateTitleTv.setText(sf(UiStrings.K_UPD_NEW_AVAIL_FMT, res.latestTag + kind));
                        String notes = (res.changelog != null && !res.changelog.isEmpty())
                                ? res.changelog
                                : s(UiStrings.K_UPD_BANNER_FALLBACK);
                        updateBodyTv.setText(notes);
                        updateCard.setVisibility(View.VISIBLE);
                    }
                    if (manual) {
                        showUpdateDialog(res);
                    }
                } else if (manual) {
                    showToastPill(sf(UiStrings.K_UPD_LATEST_FMT, "v" + APP_VERSION));
                }
            }
        });
    }

    private void showUpdateDialog(final UpdateChecker.Result res) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPaddingRelative(dp(20), dp(18), dp(20), dp(18));
        box.setBackground(floatingGlassBg(22f, isFrostedUi() ? 0xEEF4F8FD : 0xEE0C1420, 0xCC00E5FF));

        TextView h = new TextView(this);
        h.setText(sf(UiStrings.K_UPD_DIALOG_TITLE_FMT, res.latestTag));
        h.setTextColor(accentGold());
        h.setTextSize(16f);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(h);

        TextView body = new TextView(this);
        body.setText((res.changelog != null && !res.changelog.isEmpty())
                ? res.changelog
                : s(UiStrings.K_UPD_DIALOG_FALLBACK));
        body.setTextColor(textPrimary());
        body.setTextSize(13f);
        body.setPaddingRelative(0, dp(10), 0, dp(16));
        box.addView(body);

        TextView dlBtn = createFlatButton(
                s(UiStrings.K_UPD_DOWNLOAD_APK),
                activePillBg(),
                activePillText(),
                0xFFFFFFFF,
                99f);
        dlBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerHaptic(v, true);
                dlg.dismiss();
                openUrl(res.downloadUrl);
            }
        });
        box.addView(dlBtn);

        dlg.setContentView(box);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // Blur de compositor acotado (<= 20px) solo si está habilitado y sin estrés térmico severo.
            boolean thermalSafe = (thermalGovernor == null)
                    || (thermalGovernor.getCurrentTier() < ThermalGlassGovernor.TIER_SEVERE_FALLBACK);
            if (Build.VERSION.SDK_INT >= 31 && thermalSafe) {
                try {
                    WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
                    if (wm != null && wm.isCrossWindowBlurEnabled()) {
                        w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                        WindowManager.LayoutParams lp = w.getAttributes();
                        lp.setBlurBehindRadius(Math.min(20, dp(8)));
                        w.setAttributes(lp);
                        w.setBackgroundBlurRadius(Math.min(20, dp(8)));
                    }
                } catch (Throwable ignored) {}
            }
        }
        dlg.show();
    }

    /** Iconos minimalistas del dock dibujados en Canvas (cero GC en draw() y cero recursos extra). */
    private static final class DockIconDrawable extends Drawable {
        private final int kind;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float strokePx;

        DockIconDrawable(int kind, float density) {
            this.kind = kind;
            this.strokePx = Math.max(1.5f, 1.7f * density);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokePx);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(0xFFA5ABBC);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width();
            float h = b.height();
            if (w <= 0f || h <= 0f) return;
            float p = strokePx * 0.8f;

            if (kind == TAB_PILA) {
                rect.set(p, h * 0.24f, w * 0.34f, h * 0.76f);
                canvas.drawRoundRect(rect, w * 0.1f, w * 0.1f, paint);
                rect.set(w * 0.28f, h * 0.16f, w * 0.72f, h * 0.84f);
                canvas.drawRoundRect(rect, w * 0.12f, w * 0.12f, paint);
                rect.set(w * 0.66f, h * 0.24f, w - p, h * 0.76f);
                canvas.drawRoundRect(rect, w * 0.1f, w * 0.1f, paint);
            } else if (kind == TAB_CURVA) {
                canvas.drawLine(p, h * 0.28f, w - p, h * 0.28f, paint);
                canvas.drawCircle(w * 0.36f, h * 0.28f, w * 0.11f, paint);
                canvas.drawLine(p, h * 0.72f, w - p, h * 0.72f, paint);
                canvas.drawCircle(w * 0.64f, h * 0.72f, w * 0.11f, paint);
            } else if (kind == TAB_CRISTAL) {
                float cx = w * 0.5f;
                float cy = h * 0.5f;
                float r = Math.min(w, h) * 0.38f;
                canvas.drawLine(cx, cy - r, cx, cy + r, paint);
                canvas.drawLine(cx - r, cy, cx + r, cy, paint);
                float d = r * 0.52f;
                canvas.drawLine(cx - d, cy - d, cx + d, cy + d, paint);
                canvas.drawLine(cx + d, cy - d, cx - d, cy + d, paint);
            } else {
                float cx = w * 0.5f;
                float cy = h * 0.5f;
                canvas.drawCircle(cx, cy, Math.min(w, h) * 0.22f, paint);
                canvas.drawCircle(cx, cy, Math.min(w, h) * 0.38f, paint);
            }
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    interface SwitchListener {
        void onCheckedChanged(LiquidGlassSwitch view, boolean isChecked);
    }

    /** Switch personalizado Liquid Glass con pista luminosa, gota elástica y soporte de arrastre horizontal. */
    private final class LiquidGlassSwitch extends View {
        private final int style;
        private final float d;
        private final int onAccent;
        private final boolean lightUi;
        private final int widthPx;
        private final int heightPx;
        private final RectF trackRect = new RectF();
        private final RectF thumbRect = new RectF();
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private boolean checked = false;
        private float progress = 0f; // 0 = OFF, 1 = ON
        private float stretchX = 1f;
        private float scaleY = 1f;
        private float lightAngleRad = GravitySpecularController.DEFAULT_ANGLE_RAD;
        private boolean dragging = false;
        private float downX = 0f;
        private float startProgress = 0f;
        private ValueAnimator anim;
        private SwitchListener listener;

        LiquidGlassSwitch(Context ctx, int style, float density, int onAccent, boolean lightUi) {
            super(ctx);
            // Vista Canvas siempre LTR para evitar inversión geométrica en árabe.
            setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            this.style = style;
            this.d = (density > 0f) ? density : 3f;
            this.onAccent = onAccent;
            this.lightUi = lightUi;
            this.widthPx = Math.round(54f * this.d);
            this.heightPx = Math.round(30f * this.d);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(1f, 1.1f * this.d));
            setClickable(true);
            setFocusable(true);
        }

        void setOnCheckedChangeListener(SwitchListener l) {
            this.listener = l;
        }

        void setLightAngle(float angleRad) {
            if (!Float.isFinite(angleRad)) return;
            if (Math.abs(this.lightAngleRad - angleRad) >= 0.02f) {
                this.lightAngleRad = angleRad;
                invalidate();
            }
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean next, boolean notify) {
            boolean changed = (this.checked != next);
            this.checked = next;
            animateProgress(next ? 1f : 0f, false);
            if (changed && notify && listener != null) {
                listener.onCheckedChanged(this, next);
            }
        }

        private void animateProgress(float target, boolean bounce) {
            if (anim != null) anim.cancel();
            if (reducedMotion || Math.abs(progress - target) < 0.005f) {
                progress = target;
                stretchX = 1f;
                scaleY = 1f;
                invalidate();
                return;
            }
            anim = ValueAnimator.ofFloat(progress, target);
            anim.setDuration(bounce ? 240L : 180L);
            anim.setInterpolator(bounce ? INTERP_BOUNCE : INTERP_DROPLET);
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    progress = (Float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            anim.start();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(widthPx, heightPx);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (!isEnabled() || ev == null) return false;
            int action = ev.getActionMasked();
            float travel = Math.max(1f, widthPx - heightPx);
            if (action == MotionEvent.ACTION_DOWN) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                dragging = false;
                downX = ev.getX();
                startProgress = progress;
                if (!reducedMotion) {
                    stretchX = 1.24f;
                    scaleY = 0.92f;
                }
                invalidate();
                return true;
            } else if (action == MotionEvent.ACTION_MOVE) {
                float dx = ev.getX() - downX;
                if (Math.abs(dx) > 4f * d) {
                    dragging = true;
                }
                float delta = isRtlLayout() ? (-dx / travel) : (dx / travel);
                progress = Math.max(0f, Math.min(1f, startProgress + delta));
                invalidate();
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                boolean next = checked;
                if (action == MotionEvent.ACTION_UP) {
                    next = dragging ? (progress >= 0.5f) : !checked;
                    performClick();
                }
                stretchX = 1f;
                scaleY = 1f;
                boolean changed = (checked != next);
                checked = next;
                animateProgress(next ? 1f : 0f, true);
                if (changed && listener != null) {
                    listener.onCheckedChanged(this, next);
                }
                return true;
            }
            return super.onTouchEvent(ev);
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;

            float pad = 1.5f * d;
            float r = (h - pad * 2f) * 0.5f;
            trackRect.set(pad, pad, w - pad, h - pad);

            // Pista con transición suave de apagado a cian luminoso.
            int offTrack = lightUi ? 0x552D435E : 0xFF1A2436;
            int onTrack = lightUi ? 0xFF007A8C : 0xAA00E5FF;
            float pClamped = Math.max(0f, Math.min(1f, progress));
            trackPaint.setColor(blendArgb(offTrack, onTrack, pClamped));
            canvas.drawRoundRect(trackRect, r, r, trackPaint);

            int offRim = lightUi ? 0x552D435E : 0xFF2D3C54;
            int onRim = lightUi ? 0xFF0B1526 : 0xFF00E5FF;
            rimPaint.setColor(blendArgb(offRim, onRim, pClamped));
            canvas.drawRoundRect(trackRect, r, r, rimPaint);

            // Gota Liquid Glass real como thumb (se estira al presionar/arrastrar).
            float baseThumbH = h - 6f * d;
            float baseThumbW = baseThumbH;
            float tw = Math.min(w - 8f * d, baseThumbW * stretchX);
            float th = Math.min(h - 4f * d, baseThumbH * scaleY);
            float effProg = isRtlLayout() ? (1f - pClamped) : pClamped;
            float leftMin = 3f * d;
            float leftMax = w - 3f * d - tw;
            float tLeft = leftMin + (leftMax - leftMin) * effProg;
            float tTop = (h - th) * 0.5f;
            thumbRect.set(tLeft, tTop, tLeft + tw, tTop + th);

            int thumbTint = lightUi ? 0xEEFFFFFF : (pClamped > 0.5f ? 0xDCE8FCFF : 0xB8C5D4E8);
            int thumbRim = pClamped > 0.5f ? onAccent : (lightUi ? 0xAA0B1526 : 0xAAFFFFFF);
            LiquidGlassUiEngine.drawSurface(
                    canvas, thumbRect, th * 0.5f, d, style, lightAngleRad, thumbTint, thumbRim);
        }

        private int blendArgb(int c0, int c1, float t) {
            int a = Math.round(Color.alpha(c0) + (Color.alpha(c1) - Color.alpha(c0)) * t);
            int r = Math.round(Color.red(c0) + (Color.red(c1) - Color.red(c0)) * t);
            int g = Math.round(Color.green(c0) + (Color.green(c1) - Color.green(c0)) * t);
            int b = Math.round(Color.blue(c0) + (Color.blue(c1) - Color.blue(c0)) * t);
            return Color.argb(a, r, g, b);
        }
    }
}
