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
    public static final String KEY_LANG_ES = "lang_es";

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
        if (sp.contains(KEY_LANG_ES)) {
            return sp.getBoolean(KEY_LANG_ES, true);
        }
        return "es".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }
}
