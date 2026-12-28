package com.elkingtech.stackrecents;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Locale;

public final class StackPrefs {
    public static final String PKG = "com.elkingtech.stackrecents";
    public static final String PREFS_NAME = "elking_stackrecents_prefs";

    public static final String KEY_ENABLED = "enabled";
    public static final String KEY_SYMMETRIC = "symmetric";
    public static final String KEY_FADE_BACK = "fade_back";
    public static final String KEY_OVERLAP_PCT = "overlap_pct";
    public static final String KEY_SCALE_STEP_PCT = "scale_step_pct";
    public static final String KEY_MIN_SCALE_PCT = "min_scale_pct";
    public static final String KEY_FADE_STEP_PCT = "fade_step_pct";
    public static final String KEY_SMART_TRANSITION = "smart_transition";
    public static final String KEY_UI_GLASS_STYLE = "ui_glass_style";
    public static final String KEY_RECENTS_STYLE = "recents_style";
    public static final String KEY_TILT_INTENSITY_PCT = "tilt_intensity_pct";
    public static final String KEY_MINI_MODE = "mini_mode";
    public static final String KEY_BACK_BLUR_PX = "back_blur_px";
    public static final String KEY_HIDE_REAR_HEADERS = "hide_rear_headers";
    public static final String KEY_REVERSE_STACK = "reverse_stack";
    public static final String KEY_LANG_ES = "lang_es";
    public static final String KEY_LANG_CODE = "lang_code";
    public static final String LANG_AUTO = "auto";

    public static final int STYLE_NEUTRAL = 0;
    public static final int STYLE_FROSTED = 1;
    public static final int STYLE_AMOLED = 2;
    public static final int STYLE_ELKING_TECH = 3;
    public static final int STYLE_TRANSPARENT = 4;
    public static final int DEF_UI_GLASS_STYLE = STYLE_ELKING_TECH;

    // Estilos de recientes GPU-seguros compartidos entre hook y vista previa.
    public static final int RECENTS_STYLE_IOS_STACK = 0;
    public static final int RECENTS_STYLE_TILT_STACK = 1;
    public static final int RECENTS_STYLE_COVERFLOW = 2;
    public static final int RECENTS_STYLE_FAN_DECK = 3;
    public static final int RECENTS_STYLE_CASCADE = 4;
    public static final int RECENTS_STYLE_WHEEL_3D = 5;
    public static final int RECENTS_STYLE_FLAT_CAROUSEL = 6;
    public static final int RECENTS_STYLE_DEPTH_ZOOM = 7;
    public static final int RECENTS_STYLE_TUNNEL_3D = 8;
    public static final int RECENTS_STYLE_WAVE_3D = 9;
    public static final int RECENTS_STYLE_STAIRS_3D = 10;
    public static final int RECENTS_STYLE_HINGE_3D = 11;
    public static final int RECENTS_STYLE_CARD_DECK = 12;
    public static final int RECENTS_STYLE_COUNT = 13;
    public static final int DEF_RECENTS_STYLE = RECENTS_STYLE_IOS_STACK;
    public static final int DEF_TILT_INTENSITY_PCT = 60;
    public static final int DEF_BACK_BLUR_PX = 0;
    public static final int MAX_BACK_BLUR_PX = 12;

    private StackPrefs() {}

    @SuppressWarnings("deprecation")
    public static SharedPreferences getPrefs(Context ctx) {
        try {
            return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE);
        } catch (SecurityException ignored) {
            return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    @SuppressWarnings("deprecation")
    public static boolean isWorldReadableActive(Context ctx) {
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE);
            return true;
        } catch (SecurityException ignored) {
            return false;
        }
    }

    public static boolean isSpanish(Context ctx) {
        SharedPreferences sp = getPrefs(ctx);
        if (sp.contains(KEY_LANG_CODE)) {
            return "es".equals(resolveEffectiveLangCode(ctx));
        }
        if (sp.contains(KEY_LANG_ES)) {
            return sp.getBoolean(KEY_LANG_ES, true);
        }
        return "es".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    /** Devuelve la preferencia guardada ("auto" o código de idioma), migrando KEY_LANG_ES si falta. */
    public static String getStoredLangCode(Context ctx) {
        SharedPreferences sp = getPrefs(ctx);
        if (sp.contains(KEY_LANG_CODE)) {
            String code = sp.getString(KEY_LANG_CODE, LANG_AUTO);
            return (code == null || code.isEmpty()) ? LANG_AUTO : code;
        }
        if (sp.contains(KEY_LANG_ES)) {
            return sp.getBoolean(KEY_LANG_ES, true) ? "es" : "en";
        }
        return LANG_AUTO;
    }

    /** Resuelve el idioma efectivo del sistema o de la preferencia guardada. */
    public static String resolveEffectiveLangCode(Context ctx) {
        String stored = getStoredLangCode(ctx);
        if (LANG_AUTO.equals(stored)) {
            return resolveSystemLangCode();
        }
        return normalizeLangCode(stored);
    }

    /** Resuelve el código de idioma del dispositivo con soporte dual id/in y variantes de zh. */
    public static String resolveSystemLangCode() {
        Locale loc = Locale.getDefault();
        String lang = loc.getLanguage() != null ? loc.getLanguage().toLowerCase(Locale.US) : "";
        if ("id".equals(lang) || "in".equals(lang)) return "id";
        if ("es".equals(lang)) return "es";
        if ("pt".equals(lang)) return "pt-BR";
        if ("ru".equals(lang)) return "ru";
        if ("hi".equals(lang)) return "hi";
        if ("ar".equals(lang)) return "ar";
        if ("zh".equals(lang)) {
            String script = loc.getScript() != null ? loc.getScript() : "";
            String country = loc.getCountry() != null ? loc.getCountry().toUpperCase(Locale.US) : "";
            if ("Hant".equalsIgnoreCase(script) || "TW".equals(country) || "HK".equals(country)) {
                return "en";
            }
            if ("Hans".equalsIgnoreCase(script) || "CN".equals(country) || "SG".equals(country) || country.isEmpty()) {
                return "zh-CN";
            }
            return "en";
        }
        return "en";
    }

    public static String normalizeLangCode(String code) {
        if (code == null) return "en";
        String c = code.trim();
        if ("in".equalsIgnoreCase(c) || "id".equalsIgnoreCase(c)) return "id";
        if ("es".equalsIgnoreCase(c)) return "es";
        if ("pt-BR".equalsIgnoreCase(c) || "pt".equalsIgnoreCase(c)) return "pt-BR";
        if ("ru".equalsIgnoreCase(c)) return "ru";
        if ("zh-CN".equalsIgnoreCase(c) || "zh".equalsIgnoreCase(c)) return "zh-CN";
        if ("hi".equalsIgnoreCase(c)) return "hi";
        if ("ar".equalsIgnoreCase(c)) return "ar";
        return "en";
    }

    /** Guarda KEY_LANG_CODE y mantiene KEY_LANG_ES sincronizado sin romper XSharedPreferences. */
    public static void saveLanguage(Context ctx, String storedCode) {
        String safe = (storedCode == null || storedCode.isEmpty()) ? LANG_AUTO : storedCode;
        String effective = LANG_AUTO.equals(safe) ? resolveSystemLangCode() : normalizeLangCode(safe);
        getPrefs(ctx).edit()
                .putString(KEY_LANG_CODE, safe)
                .putBoolean(KEY_LANG_ES, "es".equals(effective))
                .apply();
    }
}
