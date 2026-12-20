package com.elkingtech.stackrecents;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import com.elkingtech.stackrecents.glass.GravitySpecularController;
import com.elkingtech.stackrecents.glass.LiquidGlassUiEngine;

/**
 * Vista previa en vivo de ElKing StackRecents renderizada con Liquid Glass v3.3.
 * Pausa invalidaciones cuando la pestaña Pila está oculta y mantiene cero asignaciones en onDraw().
 */
public class StackPreviewView extends View {
    private static final float[] NORMS_ASYM = new float[]{-1.8f, -1.2f, -0.6f, 0.0f};
    private static final float[] NORMS_SYM = new float[]{-1.4f, -0.7f, 0.7f, 0.0f};
    private static final String[] BASE_LABELS = new String[]{"App 1", "App 2", "App 3", "Actual"};
    private static final int[] ACCENTS = new int[]{0xFF4F7CAC, 0xFF00B4D8, 0xFF00E5FF, 0xFFD4AF37};

    private final Paint headerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint.FontMetrics fontMetrics = new Paint.FontMetrics();
    private final RectF cardRect = new RectF();
    private final RectF barRect = new RectF();
    private final String[] drawLabels = new String[]{"App 1", "App 2", "App 3", "Actual"};
    private String rawCurrentLabel = "Actual";
    private float lastLabelWidthPx = -1f;

    private boolean symmetric = false;
    private boolean fadeBack = true;
    private boolean previewActive = true;
    private boolean pendingRedraw = false;
    private int overlapPct = 80;
    private int scaleStepPct = 8;
    private int minScalePct = 70;
    private int fadeStepPct = 14;
    private int glassStyle = StackPrefs.DEF_UI_GLASS_STYLE;
    private float lightAngleRad = GravitySpecularController.DEFAULT_ANGLE_RAD;
    private float density = 3f;

    public StackPreviewView(Context ctx) {
        super(ctx);
        // Bloquea espejado RTL en esta vista Canvas hasta validar geometría en dispositivo real.
        setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        density = ctx.getResources().getDisplayMetrics().density;
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(9.5f * density);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.getFontMetrics(fontMetrics);
    }

    /** Actualiza la etiqueta localizada de la tarjeta actual fuera de onDraw(). */
    public void setCurrentLabel(String label) {
        String safe = (label != null && !label.isEmpty()) ? label : BASE_LABELS[3];
        if (!safe.equals(rawCurrentLabel)) {
            rawCurrentLabel = safe;
            lastLabelWidthPx = -1f;
            requestRedraw();
        }
    }

    /** Compatibilidad mínima: delega en setCurrentLabel(). */
    public void setLanguage(boolean isEs) {
        setCurrentLabel(isEs ? "Actual" : "Current");
    }

    /** Pausa o reanuda redibujados innecesarios cuando la pestaña Pila está oculta. */
    public void setPreviewActive(boolean active) {
        if (this.previewActive == active) return;
        this.previewActive = active;
        if (active && pendingRedraw) {
            pendingRedraw = false;
            invalidate();
        }
    }

    private void requestRedraw() {
        if (previewActive) {
            invalidate();
        } else {
            pendingRedraw = true;
        }
    }

    public void setParams(boolean symmetric, boolean fadeBack, int overlapPct, int scaleStepPct, int minScalePct, int fadeStepPct) {
        this.symmetric = symmetric;
        this.fadeBack = fadeBack;
        this.overlapPct = overlapPct;
        this.scaleStepPct = scaleStepPct;
        this.minScalePct = minScalePct;
        this.fadeStepPct = fadeStepPct;
        requestRedraw();
    }

    public void setGlassAppearance(int style, float angleRad) {
        float safeAngle = Float.isFinite(angleRad) ? angleRad : GravitySpecularController.DEFAULT_ANGLE_RAD;
        boolean changed = (this.glassStyle != style) || Math.abs(this.lightAngleRad - safeAngle) >= 0.02f;
        if (changed) {
            this.glassStyle = style;
            this.lightAngleRad = safeAngle;
            requestRedraw();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float baseW = Math.min(w * 0.42f, 118f * density);
        float baseH = Math.min(h * 0.78f, 136f * density);
        float ov = overlapPct / 100f;
        float step = scaleStepPct / 100f;
        float minSc = minScalePct / 100f;
        float fade = fadeBack ? (fadeStepPct / 100f) : 0f;

        float[] norms = symmetric ? NORMS_SYM : NORMS_ASYM;
        boolean lightUi = LiquidGlassUiEngine.isLightSurface(glassStyle);
        float maxFrontLabelW = Math.max(24f * density, baseW - 18f * density);
        if (Math.abs(maxFrontLabelW - lastLabelWidthPx) > 1f) {
            lastLabelWidthPx = maxFrontLabelW;
            drawLabels[0] = BASE_LABELS[0];
            drawLabels[1] = BASE_LABELS[1];
            drawLabels[2] = BASE_LABELS[2];
            drawLabels[3] = TextUtils.ellipsize(
                    rawCurrentLabel, textPaint, maxFrontLabelW, TextUtils.TruncateAt.END).toString();
        }
        textPaint.getFontMetrics(fontMetrics);

        for (int i = 0; i < norms.length; i++) {
            float norm = norms[i];
            float d = Math.abs(norm);
            float scale = Math.max(minSc, 1.0f - d * step);
            float alpha = Math.max(0.32f, 1.0f - d * fade);

            float cw = baseW * scale;
            float ch = baseH * scale;
            float spacing = baseW * 0.92f * (1f - ov * 0.72f);
            float cx = symmetric
                    ? (w * 0.5f + norm * spacing)
                    : (w * 0.68f + norm * spacing);
            float cy = h * 0.52f;

            cardRect.set(cx - cw * 0.5f, cy - ch * 0.5f, cx + cw * 0.5f, cy + ch * 0.5f);
            int cardA = Math.max(150, Math.min(248, Math.round(alpha * (lightUi ? 236f : 226f))));
            int tintColor = lightUi
                    ? Color.argb(cardA, 240, 246, 253)
                    : (glassStyle == StackPrefs.STYLE_AMOLED
                            ? Color.argb(cardA, 8, 12, 18)
                            : Color.argb(cardA, 14, 22, 36));
            int rimColor = (i == 3) ? 0xFFD4AF37 : ACCENTS[i];
            float r = 14f * density * scale;

            LiquidGlassUiEngine.drawSurface(
                    canvas, cardRect, r, density, glassStyle, lightAngleRad, tintColor, rimColor);

            int textA = Math.max(120, Math.min(255, Math.round(alpha * 255f)));
            headerPaint.setColor(ACCENTS[i]);
            headerPaint.setAlpha(textA);
            barRect.set(cardRect.left + 8f * density * scale,
                    cardRect.top + 8f * density * scale,
                    cardRect.right - 8f * density * scale,
                    cardRect.top + 14f * density * scale);
            canvas.drawRoundRect(barRect, 3f * density, 3f * density, headerPaint);

            // Contraste alto sobre vidrio claro en modo FROSTED y baseline segura con FontMetrics (hi/ar/ru).
            textPaint.setColor(lightUi ? 0xFF0B1526 : Color.WHITE);
            textPaint.setAlpha(textA);
            float bottomPad = Math.max(8f * density * scale, 6f * density);
            float baselineY = cardRect.bottom - bottomPad - fontMetrics.descent;
            canvas.drawText(drawLabels[i], cardRect.left + 9f * density * scale, baselineY, textPaint);
        }
    }
}
