package com.elkingtech.stackrecents;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String APP_VERSION = "1.1.0-beta.2";
    private static final String TELEGRAM_CHANNEL_URL = "https://t.me/ElKingTechSolutions";
    private static final String PAYPAL_DONATE_URL = "https://paypal.me/elkin1511";
    private static final String DIRECT_CONTACT_URL = "https://t.me/ELKING1511";
    private boolean isEs = true;
    private SharedPreferences prefs;
    private TextView xposedStatusTv;
    private TextView detectedLauncherTv;
    private TextView romInfoTv;
    private StackPreviewView previewView;
    private String detectedLauncherPkg = "com.transsion.XOSLauncher";
    private String detectedLauncherLabel = "XOS Launcher";
    private LinearLayout updateCard;
    private TextView updateTitleTv;
    private TextView updateBodyTv;
    private String pendingDownloadUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = StackPrefs.getPrefs(this);
        isEs = StackPrefs.isSpanish(this);
        detectHomeLauncher();
        buildUi();
        refreshStatus();
        syncPreview();
        runUpdateCheck(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        detectHomeLauncher();
        refreshStatus();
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

    private String t(String es, String en) {
        return isEs ? es : en;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable cardBg(int strokeColor) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(0xE0111826);
        gd.setCornerRadius(dp(18));
        gd.setStroke(dp(1), strokeColor);
        return gd;
    }

    private GradientDrawable pillBtnBg(int fillColor, int strokeColor) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(dp(14));
        gd.setStroke(dp(1), strokeColor);
        return gd;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF070B12);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(28));
        scroll.addView(root);

        // 1. Header Card
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackground(cardBg(0x6600E5FF));
        header.setPadding(dp(18), dp(16), dp(18), dp(16));
        root.addView(header);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(topRow);

        TextView brand = new TextView(this);
        brand.setText("ELKING TECH SOLUTIONS");
        brand.setTextColor(0xFFD4AF37);
        brand.setTextSize(12f);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        topRow.addView(brand, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView betaBadge = new TextView(this);
        betaBadge.setText("BETA");
        betaBadge.setTextColor(0xFFD4AF37);
        betaBadge.setTextSize(10.5f);
        betaBadge.setTypeface(Typeface.DEFAULT_BOLD);
        betaBadge.setPadding(dp(8), dp(4), dp(8), dp(4));
        betaBadge.setBackground(pillBtnBg(0x22D4AF37, 0x88D4AF37));
        LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bbLp.rightMargin = dp(8);
        topRow.addView(betaBadge, bbLp);

        TextView langBtn = new TextView(this);
        langBtn.setText(isEs ? "ES / EN" : "EN / ES");
        langBtn.setTextColor(0xFF00E5FF);
        langBtn.setTextSize(11f);
        langBtn.setTypeface(Typeface.DEFAULT_BOLD);
        langBtn.setPadding(dp(10), dp(4), dp(10), dp(4));
        langBtn.setBackground(pillBtnBg(0x2200E5FF, 0x6600E5FF));
        langBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isEs = !isEs;
                prefs.edit().putBoolean(StackPrefs.KEY_LANG_ES, isEs).apply();
                recreate();
            }
        });
        topRow.addView(langBtn);

        TextView title = new TextView(this);
        title.setText("ElKing StackRecents  v" + APP_VERSION);
        title.setTextColor(Color.WHITE);
        title.setTextSize(22f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, dp(6), 0, dp(2));
        header.addView(title);

        TextView slogan = new TextView(this);
        slogan.setText(t("Rey absoluto del sistema de tu equipo • Recientes estilo iOS",
                "Absolute king of your device's system • iOS-style Stacked Recents"));
        slogan.setTextColor(0xFFA9C0D8);
        slogan.setTextSize(12.5f);
        header.addView(slogan);

        // 1.5 Update Available Banner Card (shown when GitHub has a newer release)
        updateCard = new LinearLayout(this);
        updateCard.setOrientation(LinearLayout.VERTICAL);
        updateCard.setBackground(cardBg(0x88D4AF37));
        updateCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams ucLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ucLp.topMargin = dp(12);
        updateCard.setVisibility(View.GONE);
        root.addView(updateCard, ucLp);

        updateTitleTv = new TextView(this);
        updateTitleTv.setTextColor(0xFFD4AF37);
        updateTitleTv.setTextSize(14f);
        updateTitleTv.setTypeface(Typeface.DEFAULT_BOLD);
        updateCard.addView(updateTitleTv);

        updateBodyTv = new TextView(this);
        updateBodyTv.setTextColor(0xFFD8E4F0);
        updateBodyTv.setTextSize(12f);
        updateBodyTv.setPadding(0, dp(4), 0, dp(10));
        updateCard.addView(updateBodyTv);

        TextView downloadUpdBtn = new TextView(this);
        downloadUpdBtn.setText(t("DESCARGAR ACTUALIZACIÓN", "DOWNLOAD UPDATE"));
        downloadUpdBtn.setTextColor(0xFF070B12);
        downloadUpdBtn.setTextSize(12.5f);
        downloadUpdBtn.setTypeface(Typeface.DEFAULT_BOLD);
        downloadUpdBtn.setGravity(Gravity.CENTER);
        downloadUpdBtn.setPadding(dp(12), dp(10), dp(12), dp(10));
        downloadUpdBtn.setBackground(pillBtnBg(0xFFD4AF37, 0xFFFFFFFF));
        downloadUpdBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pendingDownloadUrl != null && !pendingDownloadUrl.isEmpty()) {
                    openUrl(pendingDownloadUrl);
                }
            }
        });
        updateCard.addView(downloadUpdBtn);

        // 2. Status Card
        LinearLayout statusCard = new LinearLayout(this);
        statusCard.setOrientation(LinearLayout.VERTICAL);
        statusCard.setBackground(cardBg(0x44FFFFFF));
        statusCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        scLp.topMargin = dp(12);
        root.addView(statusCard, scLp);

        xposedStatusTv = new TextView(this);
        xposedStatusTv.setTextSize(13.5f);
        xposedStatusTv.setTypeface(Typeface.DEFAULT_BOLD);
        statusCard.addView(xposedStatusTv);

        detectedLauncherTv = new TextView(this);
        detectedLauncherTv.setTextColor(0xFF00E5FF);
        detectedLauncherTv.setTextSize(12.5f);
        detectedLauncherTv.setTypeface(Typeface.DEFAULT_BOLD);
        detectedLauncherTv.setPadding(0, dp(6), 0, 0);
        statusCard.addView(detectedLauncherTv);

        romInfoTv = new TextView(this);
        romInfoTv.setTextColor(0xFFD4AF37);
        romInfoTv.setTextSize(12f);
        romInfoTv.setTypeface(Typeface.DEFAULT_BOLD);
        romInfoTv.setPadding(0, dp(4), 0, 0);
        statusCard.addView(romInfoTv);

        TextView scopeHint = new TextView(this);
        scopeHint.setText(t(
                "En Vector/LSPosed activa \"Mostrar apps del sistema\" (menú ⋮) si tu Launcher no aparece en el Scope.",
                "In Vector/LSPosed, enable \"Show system apps\" (⋮ menu) if your Launcher is hidden in Scope."));
        scopeHint.setTextColor(0xFFB8C7DB);
        scopeHint.setTextSize(11.5f);
        scopeHint.setPadding(0, dp(4), 0, 0);
        statusCard.addView(scopeHint);

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams arLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        arLp.topMargin = dp(10);
        statusCard.addView(actionRow, arLp);

        TextView copyBtn = new TextView(this);
        copyBtn.setText(t("Copiar paquete", "Copy package"));
        copyBtn.setTextColor(0xFFD4AF37);
        copyBtn.setTextSize(12f);
        copyBtn.setTypeface(Typeface.DEFAULT_BOLD);
        copyBtn.setGravity(Gravity.CENTER);
        copyBtn.setPadding(dp(8), dp(9), dp(8), dp(9));
        copyBtn.setBackground(pillBtnBg(0x22D4AF37, 0x66D4AF37));
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cbLp.rightMargin = dp(8);
        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Launcher", detectedLauncherPkg));
                        Toast.makeText(MainActivity.this,
                                t("Copiado: ", "Copied: ") + detectedLauncherPkg, Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable ignored) {}
            }
        });
        actionRow.addView(copyBtn, cbLp);

        TextView infoBtn = new TextView(this);
        infoBtn.setText(t("Info del Launcher", "Launcher App Info"));
        infoBtn.setTextColor(0xFF00E5FF);
        infoBtn.setTextSize(12f);
        infoBtn.setTypeface(Typeface.DEFAULT_BOLD);
        infoBtn.setGravity(Gravity.CENTER);
        infoBtn.setPadding(dp(8), dp(9), dp(8), dp(9));
        infoBtn.setBackground(pillBtnBg(0x2200E5FF, 0x6600E5FF));
        LinearLayout.LayoutParams ibLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        infoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    i.setData(Uri.parse("package:" + detectedLauncherPkg));
                    startActivity(i);
                } catch (Throwable ignored) {}
            }
        });
        actionRow.addView(infoBtn, ibLp);

        // 2.5 Quick Setup Guide Card (3 pasos)
        LinearLayout guideCard = new LinearLayout(this);
        guideCard.setOrientation(LinearLayout.VERTICAL);
        guideCard.setBackground(cardBg(0x4400E5FF));
        guideCard.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams gcLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        gcLp.topMargin = dp(10);
        root.addView(guideCard, gcLp);

        addSectionTitle(guideCard, t("GUÍA RÁPIDA DE ACTIVACIÓN (ANDROID 13–16)", "QUICK SETUP GUIDE (ANDROID 13–16)"));
        TextView guideTv = new TextView(this);
        guideTv.setText(t(
                "1. Activa ElKing StackRecents en LSPosed / Vector.\n"
                        + "2. En Scope toca ⋮ → Mostrar apps del sistema y marca tu Launcher detectado arriba.\n"
                        + "3. Toca \"Info del Launcher\" arriba → Forzar detención (sin reiniciar).",
                "1. Enable ElKing StackRecents inside LSPosed / Vector.\n"
                        + "2. In Scope tap ⋮ → Show system apps and check your detected Launcher above.\n"
                        + "3. Tap \"Launcher App Info\" above → Force Stop (no reboot needed)."));
        guideTv.setTextColor(0xFFC9D8E8);
        guideTv.setTextSize(11.5f);
        guideTv.setLineSpacing(dp(2), 1.1f);
        guideCard.addView(guideTv);

        // 3. Live Preview + Presets Card
        LinearLayout previewCard = new LinearLayout(this);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setBackground(cardBg(0x55D4AF37));
        previewCard.setPadding(dp(14), dp(12), dp(14), dp(14));
        LinearLayout.LayoutParams pcLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        pcLp.topMargin = dp(12);
        root.addView(previewCard, pcLp);

        addSectionTitle(previewCard, t("VISTA PREVIA EN VIVO Y PRESETS", "LIVE PREVIEW & PRESETS"));
        previewView = new StackPreviewView(this);
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(180));
        previewCard.addView(previewView, pvLp);

        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        prLp.topMargin = dp(8);
        previewCard.addView(presetRow, prLp);

        addPresetBtn(presetRow, t("iOS Clásico", "iOS Classic"), 80, 8, 70, 14, false, dp(6));
        addPresetBtn(presetRow, t("Compacto", "Compact"), 86, 10, 64, 18, false, dp(6));
        addPresetBtn(presetRow, t("Suave", "Soft"), 64, 6, 78, 10, true, 0);

        // 4. Toggles Card
        LinearLayout togglesCard = new LinearLayout(this);
        togglesCard.setOrientation(LinearLayout.VERTICAL);
        togglesCard.setBackground(cardBg(0x4400E5FF));
        togglesCard.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tcLp.topMargin = dp(12);
        root.addView(togglesCard, tcLp);

        addSectionTitle(togglesCard, t("COMPORTAMIENTO DE LA PILA", "STACK BEHAVIOR"));
        addToggle(togglesCard, StackPrefs.KEY_ENABLED, true,
                t("Activar ElKing StackRecents", "Enable ElKing StackRecents"),
                t("Aplica el diseño apilado fluido en Recientes", "Applies smooth stacked deck layout in Recents"));
        addToggle(togglesCard, StackPrefs.KEY_SYMMETRIC, false,
                t("Modo simétrico centrado", "Symmetric center deck"),
                t("Apagado = apilado clásico estilo iOS hacia la izquierda", "Off = classic iOS left-stacked deck"));
        addToggle(togglesCard, StackPrefs.KEY_FADE_BACK, true,
                t("Atenuar tarjetas traseras", "Dim background cards"),
                t("Oscurece progresivamente las apps detrás de la actual", "Progressively fades cards behind active app"));
        addToggle(togglesCard, StackPrefs.KEY_SMART_TRANSITION, true,
                t("Transición suave al abrir app", "Smooth app-launch transition"),
                t("Desapila automáticamente al expandir una app a pantalla completa", "Automatically un-stacks as an app zooms to fullscreen"));

        // 5. Sliders Card
        LinearLayout slidersCard = new LinearLayout(this);
        slidersCard.setOrientation(LinearLayout.VERTICAL);
        slidersCard.setBackground(cardBg(0x44FFFFFF));
        slidersCard.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams slLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slLp.topMargin = dp(12);
        root.addView(slidersCard, slLp);

        addSectionTitle(slidersCard, t("AJUSTES DE CURVA", "CURVE TUNING"));
        addIntSlider(slidersCard, StackPrefs.KEY_OVERLAP_PCT, 80, 30, 92,
                t("Superposición horizontal", "Horizontal overlap"), "%");
        addIntSlider(slidersCard, StackPrefs.KEY_SCALE_STEP_PCT, 8, 2, 18,
                t("Reducción por tarjeta", "Scale step per card"), "%");
        addIntSlider(slidersCard, StackPrefs.KEY_MIN_SCALE_PCT, 70, 50, 92,
                t("Escala mínima trasera", "Minimum back scale"), "%");
        addIntSlider(slidersCard, StackPrefs.KEY_FADE_STEP_PCT, 14, 0, 30,
                t("Atenuación por nivel", "Fade step per depth"), "%");

        // 5.5 Reset to Defaults Button
        TextView resetBtn = new TextView(this);
        resetBtn.setText(t("RESTABLECER PREDETERMINADOS", "RESET TO DEFAULTS"));
        resetBtn.setTextColor(0xFFFF8A80);
        resetBtn.setTextSize(13f);
        resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
        resetBtn.setGravity(Gravity.CENTER);
        resetBtn.setPadding(dp(14), dp(12), dp(14), dp(12));
        resetBtn.setBackground(pillBtnBg(0x28FF5252, 0x88FF5252));
        LinearLayout.LayoutParams rbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rbLp.topMargin = dp(14);
        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit()
                        .putBoolean(StackPrefs.KEY_ENABLED, true)
                        .putBoolean(StackPrefs.KEY_SYMMETRIC, false)
                        .putBoolean(StackPrefs.KEY_FADE_BACK, true)
                        .putBoolean(StackPrefs.KEY_SMART_TRANSITION, true)
                        .putInt(StackPrefs.KEY_OVERLAP_PCT, 80)
                        .putInt(StackPrefs.KEY_SCALE_STEP_PCT, 8)
                        .putInt(StackPrefs.KEY_MIN_SCALE_PCT, 70)
                        .putInt(StackPrefs.KEY_FADE_STEP_PCT, 14)
                        .putBoolean(StackPrefs.KEY_LANG_ES, isEs)
                        .apply();
                syncPreview();
                Toast.makeText(MainActivity.this,
                        t("Valores predeterminados restablecidos", "Defaults restored"),
                        Toast.LENGTH_SHORT).show();
                recreate();
            }
        });
        root.addView(resetBtn, rbLp);

        // 6. Footer Tip + GitHub Updater / Bug Report + Telegram
        TextView tip = new TextView(this);
        tip.setText(t("Sin permiso 'su' requerido. Tras activar tu Launcher en LSPosed/Vector, usa \"Info del Launcher\" → Forzar detención.",
                "No 'su' permission needed. After enabling your Launcher in LSPosed/Vector, tap \"Launcher App Info\" → Force stop."));
        tip.setTextColor(0xFF9FB4CC);
        tip.setTextSize(12f);
        tip.setGravity(Gravity.CENTER);
        tip.setPadding(dp(4), dp(14), dp(4), 0);
        root.addView(tip);

        LinearLayout ghActionRow = new LinearLayout(this);
        ghActionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams garLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        garLp.topMargin = dp(12);
        root.addView(ghActionRow, garLp);

        TextView checkUpdBtn = new TextView(this);
        checkUpdBtn.setText(t("Buscar actualizaciones", "Check Updates"));
        checkUpdBtn.setTextColor(0xFF00E5FF);
        checkUpdBtn.setTextSize(12.5f);
        checkUpdBtn.setTypeface(Typeface.DEFAULT_BOLD);
        checkUpdBtn.setGravity(Gravity.CENTER);
        checkUpdBtn.setPadding(dp(8), dp(11), dp(8), dp(11));
        checkUpdBtn.setBackground(pillBtnBg(0x2200E5FF, 0x8800E5FF));
        checkUpdBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runUpdateCheck(true);
            }
        });
        LinearLayout.LayoutParams cuLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cuLp.rightMargin = dp(8);
        ghActionRow.addView(checkUpdBtn, cuLp);

        TextView bugBtn = new TextView(this);
        bugBtn.setText(t("Reportar Bug", "Report Bug"));
        bugBtn.setTextColor(0xFFD4AF37);
        bugBtn.setTextSize(12.5f);
        bugBtn.setTypeface(Typeface.DEFAULT_BOLD);
        bugBtn.setGravity(Gravity.CENTER);
        bugBtn.setPadding(dp(8), dp(11), dp(8), dp(11));
        bugBtn.setBackground(pillBtnBg(0x22D4AF37, 0x88D4AF37));
        bugBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(UpdateChecker.BUG_REPORT_URL);
            }
        });
        ghActionRow.addView(bugBtn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout communityRow = new LinearLayout(this);
        communityRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        crLp.topMargin = dp(10);
        root.addView(communityRow, crLp);

        TextView tgBtn = new TextView(this);
        tgBtn.setText(t("Canal @ElKingTechSolutions", "Telegram Channel"));
        tgBtn.setTextColor(0xFF00E5FF);
        tgBtn.setTextSize(12.5f);
        tgBtn.setTypeface(Typeface.DEFAULT_BOLD);
        tgBtn.setGravity(Gravity.CENTER);
        tgBtn.setPadding(dp(8), dp(11), dp(8), dp(11));
        tgBtn.setBackground(pillBtnBg(0xFF151E2E, 0x8800E5FF));
        tgBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(TELEGRAM_CHANNEL_URL);
            }
        });
        LinearLayout.LayoutParams tgColLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tgColLp.rightMargin = dp(8);
        communityRow.addView(tgBtn, tgColLp);

        TextView donateBtn = new TextView(this);
        donateBtn.setText(t("☕ Donar / Café", "☕ Buy a Coffee"));
        donateBtn.setTextColor(0xFFFFD54F);
        donateBtn.setTextSize(12.5f);
        donateBtn.setTypeface(Typeface.DEFAULT_BOLD);
        donateBtn.setGravity(Gravity.CENTER);
        donateBtn.setPadding(dp(8), dp(11), dp(8), dp(11));
        donateBtn.setBackground(pillBtnBg(0x28D4AF37, 0xAAD4AF37));
        donateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(PAYPAL_DONATE_URL);
            }
        });
        communityRow.addView(donateBtn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        // 7. Mini-banner limpio de Soporte y Proyectos
        LinearLayout supportBanner = new LinearLayout(this);
        supportBanner.setOrientation(LinearLayout.VERTICAL);
        supportBanner.setBackground(cardBg(0x66D4AF37));
        supportBanner.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sbLp.topMargin = dp(12);

        TextView sbTag = new TextView(this);
        sbTag.setText(t("ELKING TECH SOLUTIONS • SOPORTE & PROYECTOS", "ELKING TECH SOLUTIONS • SUPPORT & PROJECTS"));
        sbTag.setTextColor(0xFFD4AF37);
        sbTag.setTextSize(10.5f);
        sbTag.setTypeface(Typeface.DEFAULT_BOLD);
        supportBanner.addView(sbTag);

        TextView sbTitle = new TextView(this);
        sbTitle.setText(t("¿Necesitas soporte o tienes algún proyecto en mente?",
                "Need support or have a project in mind?"));
        sbTitle.setTextColor(Color.WHITE);
        sbTitle.setTextSize(13.5f);
        sbTitle.setTypeface(Typeface.DEFAULT_BOLD);
        sbTitle.setPadding(0, dp(4), 0, dp(2));
        supportBanner.addView(sbTitle);

        TextView sbSub = new TextView(this);
        sbSub.setText(t("Apps a medida • Módulos Android • Desbrick remoto AMT",
                "Custom Apps • Android Modules • Remote AMT Unbrick"));
        sbSub.setTextColor(0xFFA9C0D8);
        sbSub.setTextSize(11.5f);
        sbSub.setPadding(0, 0, 0, dp(10));
        supportBanner.addView(sbSub);

        TextView sbCta = new TextView(this);
        sbCta.setText(t("ESCRÍBENOS / CONTACT US →", "CONTACT US →"));
        sbCta.setTextColor(0xFF00E5FF);
        sbCta.setTextSize(12f);
        sbCta.setTypeface(Typeface.DEFAULT_BOLD);
        sbCta.setGravity(Gravity.CENTER);
        sbCta.setPadding(dp(10), dp(9), dp(10), dp(9));
        sbCta.setBackground(pillBtnBg(0x2200E5FF, 0x8800E5FF));
        supportBanner.addView(sbCta);

        View.OnClickListener openContact = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(DIRECT_CONTACT_URL);
            }
        };
        supportBanner.setOnClickListener(openContact);
        sbCta.setOnClickListener(openContact);
        root.addView(supportBanner, sbLp);

        setContentView(scroll);
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable ignored) {}
    }

    private void runUpdateCheck(final boolean manual) {
        if (manual) {
            Toast.makeText(this,
                    t("Buscando actualizaciones en GitHub...", "Checking GitHub for updates..."),
                    Toast.LENGTH_SHORT).show();
        }
        UpdateChecker.check(this, APP_VERSION, new UpdateChecker.Callback() {
            @Override
            public void onResult(UpdateChecker.Result res) {
                if (isFinishing() || isDestroyed() || res == null) return;
                if (res.error != null) {
                    if (manual) {
                        Toast.makeText(MainActivity.this,
                                t("Sin conexión o límite de GitHub (" + res.error + ")",
                                        "Offline or GitHub rate limit (" + res.error + ")"),
                                Toast.LENGTH_SHORT).show();
                    }
                    return;
                }
                if (res.hasUpdate) {
                    pendingDownloadUrl = res.downloadUrl;
                    if (updateCard != null) {
                        String kind = res.isPrerelease ? " (Beta)" : "";
                        updateTitleTv.setText(t(
                                "Nueva actualización disponible: " + res.latestTag + kind,
                                "New update available: " + res.latestTag + kind));
                        String notes = (res.changelog != null && !res.changelog.isEmpty())
                                ? res.changelog
                                : t("Toca abajo para descargar el APK más reciente desde GitHub.",
                                        "Tap below to download the latest APK from GitHub.");
                        updateBodyTv.setText(notes);
                        updateCard.setVisibility(View.VISIBLE);
                    }
                    if (manual) {
                        showUpdateDialog(res);
                    }
                } else if (manual) {
                    Toast.makeText(MainActivity.this,
                            t("Tienes la última versión (v" + APP_VERSION + ")",
                                    "You are on the latest version (v" + APP_VERSION + ")"),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showUpdateDialog(final UpdateChecker.Result res) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(20));
        box.setBackground(cardBg(0xAA00E5FF));

        TextView h = new TextView(this);
        h.setText(t("Actualización disponible • " + res.latestTag,
                "Update available • " + res.latestTag));
        h.setTextColor(0xFFD4AF37);
        h.setTextSize(16f);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(h);

        TextView body = new TextView(this);
        body.setText((res.changelog != null && !res.changelog.isEmpty())
                ? res.changelog
                : t("Hay una nueva versión disponible en GitHub Releases.",
                        "A new release is available on GitHub Releases."));
        body.setTextColor(Color.WHITE);
        body.setTextSize(13f);
        body.setPadding(0, dp(10), 0, dp(16));
        box.addView(body);

        TextView dlBtn = new TextView(this);
        dlBtn.setText(t("DESCARGAR APK", "DOWNLOAD APK"));
        dlBtn.setTextColor(0xFF070B12);
        dlBtn.setTextSize(13f);
        dlBtn.setTypeface(Typeface.DEFAULT_BOLD);
        dlBtn.setGravity(Gravity.CENTER);
        dlBtn.setPadding(dp(14), dp(10), dp(14), dp(10));
        dlBtn.setBackground(pillBtnBg(0xFF00E5FF, 0xFFFFFFFF));
        dlBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
                openUrl(res.downloadUrl);
            }
        });
        box.addView(dlBtn);

        dlg.setContentView(box);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dlg.show();
    }

    private void addPresetBtn(LinearLayout row, String label, final int ov, final int step,
                              final int minSc, final int fadeStep, final boolean sym, int rightMarginPx) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setTextColor(0xFF00E5FF);
        btn.setTextSize(12f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(8), dp(9), dp(8), dp(9));
        btn.setBackground(pillBtnBg(0x1E00E5FF, 0x6600E5FF));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = rightMarginPx;
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit()
                        .putInt(StackPrefs.KEY_OVERLAP_PCT, ov)
                        .putInt(StackPrefs.KEY_SCALE_STEP_PCT, step)
                        .putInt(StackPrefs.KEY_MIN_SCALE_PCT, minSc)
                        .putInt(StackPrefs.KEY_FADE_STEP_PCT, fadeStep)
                        .putBoolean(StackPrefs.KEY_SYMMETRIC, sym)
                        .apply();
                recreate();
            }
        });
        row.addView(btn, lp);
    }

    private void addSectionTitle(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFF00E5FF);
        tv.setTextSize(11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, dp(2), 0, dp(8));
        parent.addView(tv);
    }

    private void addToggle(LinearLayout parent, final String key, boolean defVal, String title, String sub) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        colLp.rightMargin = dp(10);

        TextView tvT = new TextView(this);
        tvT.setText(title);
        tvT.setTextColor(Color.WHITE);
        tvT.setTextSize(14f);
        tvT.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvT);

        TextView tvS = new TextView(this);
        tvS.setText(sub);
        tvS.setTextColor(0xFF8FA5BE);
        tvS.setTextSize(11.5f);
        textCol.addView(tvS);

        row.addView(textCol, colLp);

        Switch sw = new Switch(this);
        sw.setChecked(prefs.getBoolean(key, defVal));
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean(key, isChecked).apply();
                syncPreview();
            }
        });
        row.addView(sw);
        parent.addView(row);
    }

    private void addIntSlider(LinearLayout parent, final String key, int defVal,
                              final int minVal, final int maxVal, final String title, final String unit) {
        int cur = prefs.getInt(key, defVal);
        final TextView label = new TextView(this);
        label.setText(String.format(Locale.US, "%s: %d%s", title, cur, unit));
        label.setTextColor(Color.WHITE);
        label.setTextSize(13f);
        label.setPadding(0, dp(8), 0, dp(2));
        parent.addView(label);

        SeekBar sb = new SeekBar(this);
        sb.setMax(maxVal - minVal);
        sb.setProgress(Math.max(0, Math.min(maxVal - minVal, cur - minVal)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = minVal + progress;
                label.setText(String.format(Locale.US, "%s: %d%s", title, val, unit));
                if (fromUser) {
                    prefs.edit().putInt(key, val).apply();
                    syncPreview();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb);
    }

    private void syncPreview() {
        if (previewView == null) return;
        previewView.setParams(
                prefs.getBoolean(StackPrefs.KEY_SYMMETRIC, false),
                prefs.getBoolean(StackPrefs.KEY_FADE_BACK, true),
                prefs.getInt(StackPrefs.KEY_OVERLAP_PCT, 80),
                prefs.getInt(StackPrefs.KEY_SCALE_STEP_PCT, 8),
                prefs.getInt(StackPrefs.KEY_MIN_SCALE_PCT, 70),
                prefs.getInt(StackPrefs.KEY_FADE_STEP_PCT, 14)
        );
    }

    private void refreshStatus() {
        boolean xposedReady = StackPrefs.isWorldReadableActive(this);
        if (xposedReady) {
            xposedStatusTv.setText(t("● LSPosed / Vector Activo (XSharedPreferences listo)",
                    "● LSPosed / Vector Active (XSharedPreferences ready)"));
            xposedStatusTv.setTextColor(0xFF00E676);
        } else {
            xposedStatusTv.setText(t("● Activa ElKing StackRecents en LSPosed / Vector",
                    "● Enable ElKing StackRecents inside LSPosed / Vector"));
            xposedStatusTv.setTextColor(0xFFFFD54F);
        }
        if (detectedLauncherTv != null) {
            detectedLauncherTv.setText(t("Launcher detectado: ", "Detected Launcher: ")
                    + detectedLauncherLabel + " (" + detectedLauncherPkg + ")");
        }
        if (romInfoTv != null) {
            romInfoTv.setText(t("Sistema detectado: ", "Detected OS: ") + RomDetector.getSummary());
        }
    }
}
