package com.bettersleep.app.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bettersleep.app.R;

/**
 * Full-bleed warm liquid ambient backdrop with softly drifting color fields.
 * Uses GPU RenderEffect blur on Android 12+ so layered translucent glass panels
 * visibly refract rich peach, champagne, dusty blue, and lavender light.
 * Optimized for zero-allocation 60/120fps rendering.
 */
public class LiquidGlassBackdropView extends View {
    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint orbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int canvasTop, canvasMid, canvasBottom;
    private int orbPeach, orbBlue, orbLavender, orbChampagne, orbPeriwinkle;
    private float phase = 0f;
    private ValueAnimator animator;

    private RadialGradient shaderPeach, shaderBlue, shaderLavender, shaderChampagne, shaderPeriwinkle;
    private final Matrix orbMatrix = new Matrix();

    public LiquidGlassBackdropView(Context context) {
        super(context);
        init(context);
    }

    public LiquidGlassBackdropView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public LiquidGlassBackdropView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        canvasTop = ContextCompat.getColor(context, R.color.canvas_top);
        canvasMid = ContextCompat.getColor(context, R.color.canvas_mid);
        canvasBottom = ContextCompat.getColor(context, R.color.canvas_bottom);

        orbPeach = ContextCompat.getColor(context, R.color.orb_peach);
        orbBlue = ContextCompat.getColor(context, R.color.orb_dusty_blue);
        orbLavender = ContextCompat.getColor(context, R.color.orb_lavender);
        orbChampagne = ContextCompat.getColor(context, R.color.orb_champagne);
        orbPeriwinkle = ContextCompat.getColor(context, R.color.orb_periwinkle);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setRenderEffect(RenderEffect.createBlurEffect(40f, 40f, Shader.TileMode.CLAMP));
        }
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        basePaint.setShader(new LinearGradient(
                0f, 0f, w * 0.4f, h,
                new int[]{canvasTop, canvasMid, canvasBottom},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP));

        sheenPaint.setShader(new LinearGradient(
                0f, 0f, w, h * 0.85f,
                new int[]{withAlpha(Color.WHITE, 34), Color.TRANSPARENT, withAlpha(orbPeach, 24)},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP));

        shaderPeach = createOrbShader(w * 0.68f, orbPeach, 225);
        shaderBlue = createOrbShader(w * 0.72f, orbBlue, 220);
        shaderLavender = createOrbShader(w * 0.66f, orbLavender, 195);
        shaderChampagne = createOrbShader(w * 0.70f, orbChampagne, 215);
        shaderPeriwinkle = createOrbShader(w * 0.65f, orbPeriwinkle, 200);
    }

    private RadialGradient createOrbShader(float radius, int color, int centerAlpha) {
        int center = withAlpha(color, centerAlpha);
        int mid = withAlpha(color, centerAlpha / 3);
        int edge = withAlpha(color, 0);
        return new RadialGradient(
                0f, 0f, radius,
                new int[]{center, mid, edge},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0 || shaderPeach == null) return;

        canvas.drawRect(0f, 0f, w, h, basePaint);

        float driftX = (float) Math.sin(phase) * w * 0.045f;
        float driftY = (float) Math.cos(phase * 0.8f) * h * 0.03f;

        // Top-left warm peach aura
        drawOrbFast(canvas, shaderPeach, w * 0.14f + driftX, h * 0.11f + driftY, w * 0.68f);
        // Top-right dusty sky blue mist
        drawOrbFast(canvas, shaderBlue, w * 0.90f - driftX * 0.9f, h * 0.18f - driftY * 0.7f, w * 0.72f);
        // Mid-left soft lavender glow
        drawOrbFast(canvas, shaderLavender, w * 0.12f - driftX * 0.6f, h * 0.52f + driftY * 0.8f, w * 0.66f);
        // Lower-right warm champagne gold wash
        drawOrbFast(canvas, shaderChampagne, w * 0.84f + driftX * 0.7f, h * 0.74f - driftY * 0.6f, w * 0.70f);
        // Bottom-left periwinkle anchor behind floating nav bar
        drawOrbFast(canvas, shaderPeriwinkle, w * 0.25f + driftX * 0.4f, h * 0.94f, w * 0.65f);

        canvas.drawRect(0f, 0f, w, h, sheenPaint);
    }

    private void drawOrbFast(Canvas canvas, RadialGradient shader, float cx, float cy, float radius) {
        orbMatrix.setTranslate(cx, cy);
        shader.setLocalMatrix(orbMatrix);
        orbPaint.setShader(shader);
        canvas.drawCircle(cx, cy, radius, orbPaint);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color), Color.green(color), Color.blue(color));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startDrift();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopDrift();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) startDrift();
        else stopDrift();
    }

    private void startDrift() {
        if (animator != null && animator.isRunning()) return;
        animator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
        animator.setDuration(22000L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(anim -> {
            phase = (float) anim.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    private void stopDrift() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }
}
