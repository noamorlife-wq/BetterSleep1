package com.bettersleep.app.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bettersleep.app.R;

/**
 * Multi-layer Liquid Glass container with translucent frosted tint, soft ambient shadow,
 * specular top-left light reflection, thin gradient rim border, and tactile press feedback.
 */
public class GlassCardLayout extends LinearLayout {
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint reflectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF cardRect = new RectF();
    private final RectF shadowRect = new RectF();

    private float radiusPx;
    private float borderWidthPx;
    private float shadowOffsetPx;
    private float shadowInsetPx;
    private int fillColor;
    private int borderStrong;
    private int borderSubtle;
    private int reflectionTop;
    private int reflectionMid;
    private int shadowColor;
    private boolean showShadow = true;
    private boolean showReflection = true;
    private boolean pressScale = false;

    public GlassCardLayout(Context context) {
        super(context);
        init(context, null);
    }

    public GlassCardLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public GlassCardLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, @Nullable AttributeSet attrs) {
        float density = context.getResources().getDisplayMetrics().density;
        radiusPx = 22f * density;
        borderWidthPx = 1.1f * density;
        shadowOffsetPx = 3f * density;
        shadowInsetPx = 1.5f * density;

        borderStrong = ContextCompat.getColor(context, R.color.glass_border_strong);
        borderSubtle = ContextCompat.getColor(context, R.color.glass_border_subtle);
        reflectionTop = ContextCompat.getColor(context, R.color.glass_reflection_top);
        reflectionMid = ContextCompat.getColor(context, R.color.glass_reflection_mid);
        shadowColor = ContextCompat.getColor(context, R.color.glass_shadow);

        int strength = 1;
        int customTint = Color.TRANSPARENT;
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.GlassCardLayout);
            radiusPx = a.getDimension(R.styleable.GlassCardLayout_glassRadius, radiusPx);
            strength = a.getInt(R.styleable.GlassCardLayout_glassStrength, 1);
            customTint = a.getColor(R.styleable.GlassCardLayout_glassTint, Color.TRANSPARENT);
            showShadow = a.getBoolean(R.styleable.GlassCardLayout_glassShowShadow, true);
            showReflection = a.getBoolean(R.styleable.GlassCardLayout_glassShowReflection, true);
            pressScale = a.getBoolean(R.styleable.GlassCardLayout_glassPressScale, false);
            a.recycle();
        }

        if (customTint != Color.TRANSPARENT) {
            fillColor = customTint;
        } else if (strength == 0) {
            fillColor = ContextCompat.getColor(context, R.color.glass_surface_subtle);
        } else if (strength == 2) {
            fillColor = ContextCompat.getColor(context, R.color.glass_surface_strong);
        } else if (strength == 3) {
            fillColor = ContextCompat.getColor(context, R.color.glass_surface_elevated);
        } else {
            fillColor = ContextCompat.getColor(context, R.color.glass_surface);
        }

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(fillColor);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(borderWidthPx);

        shadowPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setColor(shadowColor);

        setWillNotDraw(false);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;

        float halfBorder = borderWidthPx / 2f;
        float bottomReserve = showShadow ? shadowOffsetPx : halfBorder;
        cardRect.set(halfBorder, halfBorder, w - halfBorder, h - bottomReserve);
        shadowRect.set(shadowInsetPx, shadowOffsetPx * 0.7f, w - shadowInsetPx, h);

        reflectionPaint.setShader(new LinearGradient(
                0f, 0f, w * 0.75f, h * 0.72f,
                new int[]{reflectionTop, reflectionMid, Color.TRANSPARENT},
                new float[]{0f, 0.36f, 0.92f},
                Shader.TileMode.CLAMP));

        borderPaint.setShader(new LinearGradient(
                0f, 0f, w, h,
                new int[]{borderStrong, borderStrong, borderSubtle},
                new float[]{0f, 0.35f, 1f},
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (showShadow) {
            canvas.drawRoundRect(shadowRect, radiusPx, radiusPx, shadowPaint);
        }
        canvas.drawRoundRect(cardRect, radiusPx, radiusPx, fillPaint);
        if (showReflection) {
            canvas.drawRoundRect(cardRect, radiusPx, radiusPx, reflectionPaint);
        }
        canvas.drawRoundRect(cardRect, radiusPx, radiusPx, borderPaint);
        super.onDraw(canvas);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (pressScale && isClickable()) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    animate().scaleX(0.972f).scaleY(0.972f).setDuration(110).start();
                    break;
                case MotionEvent.ACTION_UP:
                    performClick();
                    animate().scaleX(1f).scaleY(1f).setDuration(220)
                            .setInterpolator(new OvershootInterpolator(1.6f)).start();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    animate().scaleX(1f).scaleY(1f).setDuration(220)
                            .setInterpolator(new OvershootInterpolator(1.6f)).start();
                    break;
            }
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
