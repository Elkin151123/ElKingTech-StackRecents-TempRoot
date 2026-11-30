package com.elkingtech.stackrecents;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

public class StackPreviewView extends View {
    private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint headerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF cardRect = new RectF();
    private final RectF barRect = new RectF();

    private boolean symmetric = false;
    private boolean fadeBack = true;
    private int overlapPct = 42;
    private int scaleStepPct = 8;
    private int minScalePct = 74;
    private int fadeStepPct = 14;
    private float density = 3f;

    public StackPreviewView(Context ctx) {
        super(ctx);
        density = ctx.getResources().getDisplayMetrics().density;
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.4f * density);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(11f * density);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
    }

    public void setParams(boolean symmetric, boolean fadeBack, int overlapPct, int scaleStepPct, int minScalePct, int fadeStepPct) {
        this.symmetric = symmetric;
        this.fadeBack = fadeBack;
        this.overlapPct = overlapPct;
        this.scaleStepPct = scaleStepPct;
        this.minScalePct = minScalePct;
        this.fadeStepPct = fadeStepPct;
        invalidate();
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

        float[] norms = symmetric
                ? new float[]{-1.4f, -0.7f, 0.7f, 0.0f}
                : new float[]{-1.8f, -1.2f, -0.6f, 0.0f};
        String[] labels = symmetric
                ? new String[]{"App 1", "App 2", "App 4", "App 3"}
                : new String[]{"App 1", "App 2", "App 3", "Actual"};
        int[] accents = new int[]{0xFF4F7CAC, 0xFF00B4D8, 0xFF00E5FF, 0xFFD4AF37};

        for (int i = 0; i < norms.length; i++) {
            float norm = norms[i];
            float d = Math.abs(norm);
            float scale = Math.max(minSc, 1.0f - d * step);
            float alpha = Math.max(0.32f, 1.0f - d * fade);

            float cw = baseW * scale;
            float ch = baseH * scale;
            float spacing = baseW * 0.85f * (1f - ov * 0.85f);
            float cx = symmetric
                    ? (w * 0.5f + norm * spacing)
                    : (w * 0.68f + norm * spacing);
            float cy = h * 0.52f;

            cardRect.set(cx - cw * 0.5f, cy - ch * 0.5f, cx + cw * 0.5f, cy + ch * 0.5f);
            int a = Math.max(60, Math.min(245, Math.round(alpha * 240)));

            cardPaint.setShader(new LinearGradient(
                    cardRect.left, cardRect.top, cardRect.left, cardRect.bottom,
                    Color.argb(a, 20, 30, 48),
                    Color.argb(a, 10, 15, 24),
                    Shader.TileMode.CLAMP));
            float r = 14f * density * scale;
            canvas.drawRoundRect(cardRect, r, r, cardPaint);

            headerPaint.setColor(accents[i]);
            headerPaint.setAlpha(a);
            barRect.set(cardRect.left + 8f * density * scale,
                    cardRect.top + 8f * density * scale,
                    cardRect.right - 8f * density * scale,
                    cardRect.top + 14f * density * scale);
            canvas.drawRoundRect(barRect, 3f * density, 3f * density, headerPaint);

            borderPaint.setColor(i == 3 ? 0xFFD4AF37 : 0xFF00E5FF);
            borderPaint.setAlpha(a);
            canvas.drawRoundRect(cardRect, r, r, borderPaint);

            textPaint.setAlpha(a);
            canvas.drawText(labels[i], cardRect.left + 10f * density * scale, cardRect.bottom - 12f * density * scale, textPaint);
        }
    }
}
