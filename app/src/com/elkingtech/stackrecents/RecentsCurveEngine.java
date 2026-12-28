package com.elkingtech.stackrecents;

/**
 * Motor matemático compartido para los 8 estilos de recientes GPU-seguros y Modo Mini.
 * Java 11 puro y Zero-GC: reutiliza la instancia CardTransform pasada por el llamador.
 */
public final class RecentsCurveEngine {

    /** Salida mutable reutilizable para evitar asignaciones por cuadro en hook y preview. */
    public static final class CardTransform {
        public float tx;
        public float ty;
        public float scale;
        public float rotZ;
        public float rotY;
        public float alpha;
        public float z;
        public float pivotXRatio;
        public float pivotYRatio;

        public CardTransform() {
            reset();
        }

        public void reset() {
            tx = 0f;
            ty = 0f;
            scale = 1f;
            rotZ = 0f;
            rotY = 0f;
            alpha = 1f;
            z = 0f;
            pivotXRatio = 0.5f;
            pivotYRatio = 0.5f;
        }
    }

    private RecentsCurveEngine() {}

    /**
     * Evalúa la transformación de una tarjeta según el estilo activo (0..12) y el Modo Mini.
     * En layouts con nativeTx (Transsion 17.3+), preserva el deslizamiento saliente (nativeTx >= 0) 1:1.
     */
    public static void evaluate(int style, float norm, boolean symmetric, boolean fadeBack,
                                float ov, float step, float minSc, float fade,
                                float tiltIntensity, boolean miniMode,
                                float cardW, float cardH, float actualStepW, float density,
                                boolean hasNativeTx, float nativeTxForStack,
                                CardTransform out) {
        if (out == null) return;
        out.reset();

        float safeNorm = Float.isFinite(norm) ? norm : 0f;
        float safeOv = clampFloat(Float.isFinite(ov) ? ov : 0.80f, 0.30f, 0.92f);
        float safeStep = clampFloat(Float.isFinite(step) ? step : 0.08f, 0.02f, 0.18f);
        float safeMinSc = clampFloat(Float.isFinite(minSc) ? minSc : 0.70f, 0.50f, 0.92f);
        float safeFade = fadeBack ? clampFloat(Float.isFinite(fade) ? fade : 0.14f, 0f, 0.30f) : 0f;
        float safeCardH = (Float.isFinite(cardH) && cardH > 0f) ? cardH : 1f;
        float safeStepW = (Float.isFinite(actualStepW) && actualStepW > 0f) ? actualStepW : Math.max(1f, cardW);
        float safeDensity = (Float.isFinite(density) && density > 0f) ? density : 1f;
        float safeNativeTx = Float.isFinite(nativeTxForStack) ? nativeTxForStack : 0f;

        float d = Math.abs(safeNorm);
        // A 60% => ~1.0x; a 0% => plano; a 100% => 1.67x.
        float tiltGain = clampFloat(Float.isFinite(tiltIntensity) ? tiltIntensity : 0.60f, 0f, 1f) * 1.67f;
        float frontBias = 16f * safeDensity;
        boolean outgoingNative = hasNativeTx && safeNativeTx >= 0f;

        switch (style) {
            case StackPrefs.RECENTS_STYLE_TILT_STACK: {
                evalBaseStack(safeNorm, symmetric, fadeBack, safeOv, safeStep, safeMinSc, safeFade,
                        safeStepW, safeDensity, frontBias, hasNativeTx, safeNativeTx, out);
                out.rotY = clampFloat(safeNorm * 14f * tiltGain, -32f, 32f);
                out.rotZ = clampFloat(safeNorm * 3.5f * tiltGain, -10f, 10f);
                boolean isRear = hasNativeTx ? (safeNativeTx < 0f) : (symmetric || safeNorm < 0f);
                if (isRear) {
                    out.ty = -d * 6f * safeDensity * Math.min(1.3f, tiltGain);
                }
                break;
            }
            case StackPrefs.RECENTS_STYLE_COVERFLOW: {
                if (hasNativeTx) {
                    if (outgoingNative) {
                        out.tx = safeNativeTx;
                        out.scale = 1f;
                        out.alpha = 1f;
                        out.rotY = clampFloat(-safeNorm * 18f * tiltGain, -32f, 32f);
                        out.z = Math.min(18f * safeDensity, (14f + d * 2.5f) * safeDensity);
                    } else {
                        float fanFactor = clampFloat(0.85f + (0.80f - safeOv) * 1.4f, 0.45f, 1.55f);
                        out.tx = safeNativeTx * fanFactor;
                        out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 1.15, d));
                        out.rotY = clampFloat(-safeNorm * 30f * tiltGain, -52f, 52f);
                        out.alpha = fadeBack ? Math.max(0.32f, (float) Math.pow(1.0 - safeFade, d)) : 1f;
                        out.z = Math.max(0f, (14f - d * 3.5f) * safeDensity);
                    }
                } else {
                    float dir = (safeNorm >= 0f) ? -1f : 1f;
                    out.tx = dir * d * safeStepW * (safeOv * 0.78f);
                    out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 1.15, d));
                    out.rotY = clampFloat(-safeNorm * 30f * tiltGain, -52f, 52f);
                    out.alpha = fadeBack ? Math.max(0.32f, (float) Math.pow(1.0 - safeFade, d)) : 1f;
                    out.z = Math.max(0f, (14f - d * 3.5f) * safeDensity);
                }
                break;
            }
            case StackPrefs.RECENTS_STYLE_FAN_DECK: {
                evalBaseStack(safeNorm, symmetric, fadeBack, safeOv, safeStep, safeMinSc, safeFade,
                        safeStepW, safeDensity, frontBias, hasNativeTx, safeNativeTx, out);
                out.pivotYRatio = 1.18f;
                out.rotZ = clampFloat(safeNorm * 9.5f * tiltGain, -26f, 26f);
                out.rotY = clampFloat(safeNorm * 5f * tiltGain, -15f, 15f);
                out.ty = d * d * 9f * safeDensity * Math.max(0.35f, tiltGain);
                break;
            }
            case StackPrefs.RECENTS_STYLE_CASCADE: {
                float ovAdj = clampFloat(safeOv * 1.06f, 0.35f, 0.94f);
                evalBaseStack(safeNorm, symmetric, fadeBack, ovAdj, safeStep, safeMinSc, safeFade,
                        safeStepW, safeDensity, frontBias, hasNativeTx, safeNativeTx, out);
                float rearD = hasNativeTx
                        ? (safeNativeTx < 0f ? d : 0f)
                        : (symmetric ? d : Math.max(0f, -safeNorm));
                out.ty = -rearD * 20f * safeDensity * Math.max(0.4f, tiltGain);
                out.rotZ = clampFloat(-safeNorm * 2.2f * tiltGain, -8f, 8f);
                break;
            }
            case StackPrefs.RECENTS_STYLE_WHEEL_3D: {
                float arc = (1f - (float) Math.cos(Math.min(1.25f, d * 0.48f)))
                        * safeCardH * 0.42f * Math.max(0.4f, tiltGain);
                out.rotZ = clampFloat(safeNorm * 12.5f * tiltGain, -32f, 32f);
                out.rotY = clampFloat(-safeNorm * 18f * tiltGain, -38f, 38f);
                out.ty = arc;
                if (hasNativeTx) {
                    if (outgoingNative) {
                        out.tx = safeNativeTx;
                        out.scale = 1f;
                        out.alpha = 1f;
                        out.z = Math.min(18f * safeDensity, (13f + d * 2.5f) * safeDensity);
                    } else {
                        float fanFactor = clampFloat(0.95f + (0.80f - safeOv) * 1.5f, 0.50f, 1.70f);
                        out.tx = safeNativeTx * fanFactor;
                        out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 0.9, d));
                        out.alpha = fadeBack ? Math.max(0.30f, (float) Math.pow(1.0 - safeFade, d)) : 1f;
                        out.z = Math.max(0f, (13f - d * 2.8f) * safeDensity);
                    }
                } else {
                    float dir = (safeNorm >= 0f) ? -1f : 1f;
                    out.tx = dir * d * safeStepW * (safeOv * 0.72f);
                    out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 0.9, d));
                    out.alpha = fadeBack ? Math.max(0.30f, (float) Math.pow(1.0 - safeFade, d)) : 1f;
                    out.z = Math.max(0f, (13f - d * 2.8f) * safeDensity);
                }
                break;
            }
            case StackPrefs.RECENTS_STYLE_FLAT_CAROUSEL: {
                out.rotZ = 0f;
                out.rotY = 0f;
                out.ty = 0f;
                if (hasNativeTx) {
                    if (outgoingNative) {
                        out.tx = safeNativeTx;
                        out.scale = 1f;
                        out.alpha = 1f;
                        out.z = Math.min(18f * safeDensity, (12f + d * 2.0f) * safeDensity);
                    } else {
                        float fanFactor = clampFloat(1.30f + (0.80f - safeOv) * 1.5f, 0.90f, 2.0f);
                        out.tx = safeNativeTx * fanFactor;
                        out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 0.55, d));
                        out.alpha = fadeBack ? Math.max(0.45f, (float) Math.pow(1.0 - safeFade * 0.7, d)) : 1f;
                        out.z = Math.max(0f, (12f - d * 2.0f) * safeDensity);
                    }
                } else {
                    float dir = (safeNorm >= 0f) ? -1f : 1f;
                    out.tx = dir * d * safeStepW * (safeOv * 0.42f);
                    float baseSc = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 0.55, d));
                    if (d < 0.2f) {
                        baseSc = lerp(1.02f, baseSc, d / 0.2f);
                    }
                    out.scale = baseSc;
                    out.alpha = fadeBack ? Math.max(0.45f, (float) Math.pow(1.0 - safeFade * 0.7, d)) : 1f;
                    out.z = Math.max(0f, (12f - d * 2.0f) * safeDensity);
                }
                break;
            }
            case StackPrefs.RECENTS_STYLE_DEPTH_ZOOM: {
                out.rotY = clampFloat(safeNorm * 8f * tiltGain, -20f, 20f);
                if (hasNativeTx) {
                    if (outgoingNative) {
                        out.tx = safeNativeTx;
                        out.scale = 1f;
                        out.alpha = 1f;
                        out.z = Math.min(20f * safeDensity, (18f + d * 2.0f) * safeDensity);
                    } else {
                        float fanFactor = clampFloat(0.70f + (0.80f - safeOv) * 1.2f, 0.40f, 1.30f);
                        out.tx = safeNativeTx * fanFactor;
                        out.scale = Math.max(safeMinSc * 0.86f, (float) Math.pow(1.0 - safeStep * 1.45, d));
                        out.alpha = fadeBack ? Math.max(0.22f, (float) Math.pow(1.0 - safeFade * 1.2, d)) : 1f;
                        out.z = Math.max(0f, (18f - d * 4.5f) * safeDensity);
                    }
                } else {
                    float dir = (safeNorm >= 0f) ? -1f : 1f;
                    out.tx = dir * d * safeStepW * Math.min(0.95f, safeOv * 1.12f);
                    out.scale = Math.max(safeMinSc * 0.86f, (float) Math.pow(1.0 - safeStep * 1.45, d));
                    out.alpha = fadeBack ? Math.max(0.22f, (float) Math.pow(1.0 - safeFade * 1.2, d)) : 1f;
                    out.z = Math.max(0f, (18f - d * 4.5f) * safeDensity);
                }
                break;
            }
            case StackPrefs.RECENTS_STYLE_TUNNEL_3D: {
                // Túnel 3D cóncavo (inverso de CoverFlow 3D), acotado a ±38° para GPUs API 33–35.
                if (hasNativeTx) {
                    if (outgoingNative) {
                        out.tx = safeNativeTx;
                        out.scale = 1f;
                        out.alpha = 1f;
                        out.rotY = clampFloat(safeNorm * 16f * tiltGain, -24f, 24f);
                        out.z = Math.min(18f * safeDensity, (14f + d * 2.5f) * safeDensity);
                    } else {
                        float fanFactor = clampFloat(0.88f + (0.80f - safeOv) * 1.4f, 0.48f, 1.58f);
                        out.tx = safeNativeTx * fanFactor;
                        out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 1.1, d));
                        out.rotY = clampFloat(safeNorm * 28f * tiltGain, -38f, 38f);
                        out.alpha = fadeBack ? Math.max(0.32f, (float) Math.pow(1.0 - safeFade, d)) : 1f;
                        out.z = Math.max(0f, (14f - d * 3.5f) * safeDensity);
                    }
                } else {
                    float dir = (safeNorm >= 0f) ? -1f : 1f;
                    out.tx = dir * d * safeStepW * (safeOv * 0.76f);
                    out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 1.1, d));
                    out.rotY = clampFloat(safeNorm * 28f * tiltGain, -38f, 38f);
                    out.alpha = fadeBack ? Math.max(0.32f, (float) Math.pow(1.0 - safeFade, d)) : 1f;
                    out.z = Math.max(0f, (14f - d * 3.5f) * safeDensity);
                }
                break;
            }
            case StackPrefs.RECENTS_STYLE_WAVE_3D: {
                // Ola 3D sinusoidal con rotación tangente que vuelve a 0° en la tarjeta activa.
                float waveGain = Math.max(0.4f, tiltGain);
                out.ty = (float) Math.sin(safeNorm * 1.45f) * safeCardH * 0.14f * Math.min(1.35f, waveGain);
                float tangentFade = smoothstep(0.05f, 0.35f, d);
                out.rotZ = clampFloat((float) Math.cos(safeNorm * 1.45f) * 6.5f * tiltGain * tangentFade, -14f, 14f);
                out.rotY = clampFloat(-safeNorm * 8f * tiltGain, -20f, 20f);
                if (hasNativeTx) {
                    if (outgoingNative) {
                        out.tx = safeNativeTx;
                        out.scale = 1f;
                        out.alpha = 1f;
                        out.z = Math.min(18f * safeDensity, (13f + d * 2.2f) * safeDensity);
                    } else {
                        float fanFactor = clampFloat(1.05f + (0.80f - safeOv) * 1.4f, 0.65f, 1.75f);
                        out.tx = safeNativeTx * fanFactor;
                        out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 0.75, d));
                        out.alpha = fadeBack ? Math.max(0.35f, (float) Math.pow(1.0 - safeFade * 0.85, d)) : 1f;
                        out.z = Math.max(0f, (13f - d * 2.5f) * safeDensity);
                    }
                } else {
                    float dir = (safeNorm >= 0f) ? -1f : 1f;
                    out.tx = dir * d * safeStepW * (safeOv * 0.62f);
                    out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 0.75, d));
                    out.alpha = fadeBack ? Math.max(0.35f, (float) Math.pow(1.0 - safeFade * 0.85, d)) : 1f;
                    out.z = Math.max(0f, (13f - d * 2.5f) * safeDensity);
                }
                break;
            }
            case StackPrefs.RECENTS_STYLE_STAIRS_3D: {
                // Escalera 3D descendente (inverso a Cascada).
                float ovAdj = clampFloat(safeOv * 1.06f, 0.35f, 0.94f);
                evalBaseStack(safeNorm, symmetric, fadeBack, ovAdj, safeStep, safeMinSc, safeFade,
                        safeStepW, safeDensity, frontBias, hasNativeTx, safeNativeTx, out);
                float rearD = hasNativeTx
                        ? (safeNativeTx < 0f ? d : 0f)
                        : (symmetric ? d : Math.max(0f, -safeNorm));
                out.ty = rearD * 20f * safeDensity * Math.max(0.4f, tiltGain);
                out.rotZ = clampFloat(safeNorm * 2.2f * tiltGain, -8f, 8f);
                break;
            }
            case StackPrefs.RECENTS_STYLE_HINGE_3D: {
                // Bisagra 3D: pivote lateral en el borde más cercano al centro, acotado a ±38°.
                out.pivotXRatio = (safeNorm < -0.001f) ? 1.0f : ((safeNorm > 0.001f) ? 0.0f : 0.5f);
                if (hasNativeTx) {
                    if (outgoingNative) {
                        out.tx = safeNativeTx;
                        out.scale = 1f;
                        out.alpha = 1f;
                        out.rotY = clampFloat(-safeNorm * 16f * tiltGain, -24f, 24f);
                        out.z = Math.min(18f * safeDensity, (14f + d * 2.5f) * safeDensity);
                    } else {
                        float fanFactor = clampFloat(0.92f + (0.80f - safeOv) * 1.4f, 0.50f, 1.65f);
                        out.tx = safeNativeTx * fanFactor;
                        out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 0.95, d));
                        out.rotY = clampFloat(-safeNorm * 26f * tiltGain, -38f, 38f);
                        out.alpha = fadeBack ? Math.max(0.32f, (float) Math.pow(1.0 - safeFade, d)) : 1f;
                        out.z = Math.max(0f, (14f - d * 3.0f) * safeDensity);
                    }
                } else {
                    float dir = (safeNorm >= 0f) ? -1f : 1f;
                    out.tx = dir * d * safeStepW * (safeOv * 0.68f);
                    out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 0.95, d));
                    out.rotY = clampFloat(-safeNorm * 26f * tiltGain, -38f, 38f);
                    out.alpha = fadeBack ? Math.max(0.32f, (float) Math.pow(1.0 - safeFade, d)) : 1f;
                    out.z = Math.max(0f, (14f - d * 3.0f) * safeDensity);
                }
                break;
            }
            case StackPrefs.RECENTS_STYLE_CARD_DECK: {
                // Mazo / Naipes: tarjetas traseras apiladas casi rectas en X con escala/alpha y salida lateral limpia.
                if (hasNativeTx) {
                    if (outgoingNative) {
                        out.tx = safeNativeTx;
                        out.ty = 0f;
                        out.scale = 1f;
                        out.alpha = 1f;
                        out.z = Math.min(18f * safeDensity, (14f + d * 2.5f) * safeDensity);
                    } else {
                        float fanFactor = clampFloat(0.32f + (0.80f - safeOv) * 0.65f, 0.18f, 0.72f);
                        out.tx = safeNativeTx * fanFactor;
                        out.ty = -d * 14f * safeDensity;
                        out.scale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 1.15, d));
                        out.alpha = fadeBack ? Math.max(0.26f, (float) Math.pow(1.0 - safeFade, d)) : 1f;
                        out.z = Math.max(0f, (14f - d * 3.0f) * safeDensity);
                    }
                } else {
                    float dLeft = Math.max(0f, -safeNorm);
                    float leftTx = frontBias + dLeft * safeStepW * Math.min(0.95f, safeOv * 1.12f);
                    float leftTy = -dLeft * 14f * safeDensity;
                    float leftScale = Math.max(safeMinSc, (float) Math.pow(1.0 - safeStep * 1.15, dLeft));
                    float leftAlpha = fadeBack ? Math.max(0.26f, (float) Math.pow(1.0 - safeFade, dLeft)) : 1f;
                    float leftZ = Math.max(0f, (14f - dLeft * 3.0f) * safeDensity);

                    float dRight = Math.max(0f, safeNorm);
                    float rightTx = frontBias + dRight * (24f * safeDensity);
                    float rightTy = 0f;
                    float rightScale = 1f;
                    float rightAlpha = 1f;
                    float rightZ = Math.min(18f * safeDensity, (14f + dRight * 2.5f) * safeDensity);

                    float blend = smoothstep(-0.30f, 0.30f, safeNorm);
                    out.tx = lerp(leftTx, rightTx, blend);
                    out.ty = lerp(leftTy, rightTy, blend);
                    out.scale = lerp(leftScale, rightScale, blend);
                    out.alpha = lerp(leftAlpha, rightAlpha, blend);
                    out.z = lerp(leftZ, rightZ, blend);
                }
                break;
            }
            case StackPrefs.RECENTS_STYLE_IOS_STACK:
            default: {
                evalBaseStack(safeNorm, symmetric, fadeBack, safeOv, safeStep, safeMinSc, safeFade,
                        safeStepW, safeDensity, frontBias, hasNativeTx, safeNativeTx, out);
                break;
            }
        }

        // Modo Mini global: encoge y baja todas las tarjetas para alcance con una mano.
        if (miniMode) {
            out.scale *= 0.78f;
            out.ty += safeCardH * 0.13f;
        }

        // Acota desplazamiento vertical combinado (ej. Escalera 3D + Modo Mini) para no tapar controles inferiores.
        out.ty = clampFloat(out.ty, -safeCardH * 0.30f, safeCardH * 0.32f);

        // Guarda anti-NaN/Inf en todas las propiedades antes de enviarlas a RenderNode/Canvas.
        if (!Float.isFinite(out.tx)) out.tx = 0f;
        if (!Float.isFinite(out.ty)) out.ty = 0f;
        if (!Float.isFinite(out.scale) || out.scale < 0.25f) out.scale = 1f;
        if (!Float.isFinite(out.rotZ)) out.rotZ = 0f;
        if (!Float.isFinite(out.rotY)) out.rotY = 0f;
        if (!Float.isFinite(out.alpha)) out.alpha = 1f;
        out.alpha = clamp01(out.alpha);
        if (!Float.isFinite(out.z)) out.z = 0f;
        if (!Float.isFinite(out.pivotXRatio)) out.pivotXRatio = 0.5f;
        out.pivotXRatio = clamp01(out.pivotXRatio);
        if (!Float.isFinite(out.pivotYRatio)) out.pivotYRatio = 0.5f;
    }

    /** Curva base exacta de v1.1.0-beta.4 (0 regresiones en estilo iOS Stack). */
    private static void evalBaseStack(float norm, boolean symmetric, boolean fadeBack,
                                      float ov, float step, float minSc, float fade,
                                      float actualStepW, float density, float frontBias,
                                      boolean hasNativeTx, float nativeTxForStack,
                                      CardTransform out) {
        if (hasNativeTx) {
            float fanFactor = clampFloat(1.0f + (0.80f - ov) * 2.0f, 0.55f, 1.85f);
            out.tx = (nativeTxForStack < 0f) ? (nativeTxForStack * fanFactor) : nativeTxForStack;
            float d = Math.abs(norm);
            float backScale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
            float backAlpha = fadeBack ? Math.max(0.28f, (float) Math.pow(1.0 - fade, d)) : 1.0f;
            out.scale = (nativeTxForStack < 0f) ? backScale : 1.0f;
            out.alpha = (nativeTxForStack < 0f) ? backAlpha : 1.0f;
            out.z = (nativeTxForStack < 0f)
                    ? Math.max(0f, (12f - d * 2.5f) * density)
                    : Math.min(18f * density, (12f + d * 2.5f) * density);
        } else if (!symmetric) {
            float dLeft = Math.max(0f, -norm);
            float leftScale = Math.max(minSc, (float) Math.pow(1.0 - step, dLeft));
            float leftTx = frontBias + dLeft * actualStepW * ov;
            float leftAlpha = fadeBack ? Math.max(0.28f, (float) Math.pow(1.0 - fade, dLeft)) : 1.0f;
            float leftZ = Math.max(0f, (12f - dLeft * 2.5f) * density);

            float dRight = Math.max(0f, norm);
            float rightScale = Math.min(1.03f, 1.0f + Math.min(dRight, 1.0f) * 0.015f);
            float rightTx = frontBias + dRight * (18f * density);
            float rightAlpha = 1.0f;
            float rightZ = Math.min(18f * density, (12f + dRight * 2.5f) * density);

            float blend = smoothstep(-0.35f, 0.35f, norm);
            out.scale = lerp(leftScale, rightScale, blend);
            out.tx = lerp(leftTx, rightTx, blend);
            out.alpha = lerp(leftAlpha, rightAlpha, blend);
            out.z = lerp(leftZ, rightZ, blend);
        } else {
            float d = Math.abs(norm);
            out.scale = Math.max(minSc, (float) Math.pow(1.0 - step, d));
            float symDir = (norm >= 0f) ? -1f : 1f;
            out.tx = symDir * d * actualStepW * ov;
            out.alpha = fadeBack ? Math.max(0.30f, (float) Math.pow(1.0 - fade, d)) : 1.0f;
            out.z = Math.max(0f, (12f - d * 2.5f) * density);
        }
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
}
