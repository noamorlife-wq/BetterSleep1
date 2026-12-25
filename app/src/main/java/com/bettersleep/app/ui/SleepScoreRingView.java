package com.bettersleep.app.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.bettersleep.app.R;

/** Animated warm-liquid gradient sleep score ring with tabular hero typography. */
public class SleepScoreRingView extends View {
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scoreTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unitTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private int ringStart, ringMid, ringEnd;
    private int targetScore = 0;
    private float animatedScore = 0f;
    private boolean hasScore = false;
    private ValueAnimator animator;
    private float strokePx;

    public SleepScoreRingView(Context context) {
        super(context);
        init(context);
    }

    public SleepScoreRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SleepScoreRingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        float sp = context.getResources().getDisplayMetrics().scaledDensity;
        strokePx = 11f * density;

        ringStart = ContextCompat.getColor(context, R.color.ring_start);
        ringMid = ContextCompat.getColor(context, R.color.ring_mid);
        ringEnd = ContextCompat.getColor(context, R.color.ring_end);

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(strokePx);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.ring_track));

        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(strokePx);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);

        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(Color.WHITE);

        dotHaloPaint.setStyle(Paint.Style.FILL);
        dotHaloPaint.setColor(ringEnd);

        scoreTextPaint.setColor(ContextCompat.getColor(context, R.color.ink_primary));
        scoreTextPaint.setTextAlign(Paint.Align.CENTER);
        scoreTextPaint.setTextSize(38f * sp);
        Typeface jakarta = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_700);
        if (jakarta != null) scoreTextPaint.setTypeface(jakarta);

        unitTextPaint.setColor(ContextCompat.getColor(context, R.color.ink_tertiary));
        unitTextPaint.setTextAlign(Paint.Align.CENTER);
        unitTextPaint.setTextSize(11f * sp);
        unitTextPaint.setLetterSpacing(0.08f);
        Typeface manrope = ResourcesCompat.getFont(context, R.font.manrope_700);
        if (manrope != null) unitTextPaint.setTypeface(manrope);
    }

    public void setScore(int score, boolean animate) {
        hasScore = true;
        targetScore = Math.max(0, Math.min(100, score));
        setContentDescription("Sleep score " + targetScore + " out of 100");
        if (animator != null) animator.cancel();
        if (!animate) {
            animatedScore = targetScore;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(0f, targetScore);
        animator.setDuration(920L);
        animator.setInterpolator(new DecelerateInterpolator(2.2f));
        animator.addUpdateListener(a -> {
            animatedScore = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    public void setEmpty() {
        hasScore = false;
        targetScore = 0;
        animatedScore = 0f;
        setContentDescription("No sleep score yet");
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float size = Math.min(w, h);
        float pad = strokePx * 0.9f;
        float left = (w - size) / 2f + pad;
        float top = (h - size) / 2f + pad;
        oval.set(left, top, left + size - pad * 2f, top + size - pad * 2f);

        SweepGradient sweep = new SweepGradient(
                w / 2f, h / 2f,
                new int[]{ringStart, ringMid, ringEnd, ringStart},
                new float[]{0f, 0.42f, 0.85f, 1f});
        Matrix rotate = new Matrix();
        rotate.setRotate(-90f, w / 2f, h / 2f);
        sweep.setLocalMatrix(rotate);
        arcPaint.setShader(sweep);

        // Scale score text nicely to ring size
        float textScale = size / (140f * getResources().getDisplayMetrics().density);
        scoreTextPaint.setTextSize(38f * getResources().getDisplayMetrics().scaledDensity * Math.max(0.78f, Math.min(1.45f, textScale)));
        unitTextPaint.setTextSize(10.5f * getResources().getDisplayMetrics().scaledDensity * Math.max(0.82f, Math.min(1.2f, textScale)));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (oval.isEmpty()) return;
        float cx = oval.centerX();
        float cy = oval.centerY();

        canvas.drawArc(oval, 0f, 360f, false, trackPaint);

        if (hasScore && animatedScore > 0.5f) {
            float sweepAngle = (animatedScore / 100f) * 360f;
            canvas.drawArc(oval, -90f, sweepAngle, false, arcPaint);

            double rad = Math.toRadians(-90f + sweepAngle);
            float r = oval.width() / 2f;
            float dx = cx + (float) (Math.cos(rad) * r);
            float dy = cy + (float) (Math.sin(rad) * r);
            canvas.drawCircle(dx, dy, strokePx * 0.52f, dotHaloPaint);
            canvas.drawCircle(dx, dy, strokePx * 0.28f, dotPaint);
        }

        String label = hasScore ? String.valueOf(Math.round(animatedScore)) : "—";
        Paint.FontMetrics fm = scoreTextPaint.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) / 2f - unitTextPaint.getTextSize() * 0.55f;
        canvas.drawText(label, cx, baseline, scoreTextPaint);
        canvas.drawText(hasScore ? "OF 100" : "READY", cx, baseline + unitTextPaint.getTextSize() * 1.65f, unitTextPaint);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }
}
