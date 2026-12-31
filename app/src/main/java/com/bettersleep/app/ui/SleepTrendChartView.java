package com.bettersleep.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.bettersleep.app.R;
import com.bettersleep.app.SleepSession;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Smooth liquid cubic-bezier area spline chart displaying recent sleep score progression. */
public class SleepTrendChartView extends View {
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint nodeOuterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint nodeInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path linePath = new Path();
    private final Path fillPath = new Path();

    private final List<Integer> scores = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    private final float[] xs = new float[16];
    private final float[] ys = new float[16];
    private int accentStart, accentEnd, fillTop, fillBottom;
    private float density;

    private LinearGradient fillGradient;
    private LinearGradient lineGradient;

    public SleepTrendChartView(Context context) {
        super(context);
        init(context);
    }

    public SleepTrendChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SleepTrendChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        density = context.getResources().getDisplayMetrics().density;
        float sp = context.getResources().getDisplayMetrics().scaledDensity;

        accentStart = ContextCompat.getColor(context, R.color.accent_peach);
        accentEnd = ContextCompat.getColor(context, R.color.accent_primary);
        fillTop = ContextCompat.getColor(context, R.color.chart_fill_top);
        fillBottom = ContextCompat.getColor(context, R.color.chart_fill_bottom);

        gridPaint.setColor(ContextCompat.getColor(context, R.color.chart_grid));
        gridPaint.setStrokeWidth(1f * density);

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(3f * density);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);

        nodeOuterPaint.setStyle(Paint.Style.FILL);
        nodeOuterPaint.setColor(ContextCompat.getColor(context, R.color.chart_node_border));

        nodeInnerPaint.setStyle(Paint.Style.FILL);
        nodeInnerPaint.setColor(accentEnd);

        Typeface manrope = ResourcesCompat.getFont(context, R.font.manrope_600);
        labelPaint.setColor(ContextCompat.getColor(context, R.color.ink_tertiary));
        labelPaint.setTextSize(10.5f * sp);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        if (manrope != null) labelPaint.setTypeface(manrope);

        emptyPaint.setColor(ContextCompat.getColor(context, R.color.ink_tertiary));
        emptyPaint.setTextSize(13f * sp);
        emptyPaint.setTextAlign(Paint.Align.CENTER);
        Typeface manropeReg = ResourcesCompat.getFont(context, R.font.manrope_500);
        if (manropeReg != null) emptyPaint.setTypeface(manropeReg);
    }

    /** Expects sessions sorted newest-first; renders up to the latest 10 nights left-to-right. */
    public void setSessions(List<SleepSession> sessions) {
        scores.clear();
        labels.clear();
        if (sessions != null && !sessions.isEmpty()) {
            int limit = Math.min(10, sessions.size());
            List<SleepSession> slice = new ArrayList<>(sessions.subList(0, limit));
            Collections.reverse(slice);
            for (SleepSession s : slice) {
                scores.add(Math.max(0, Math.min(100, s.getSleepScore())));
                labels.add(shortLabel(s.getDate()));
            }
        }
        invalidate();
    }

    private String shortLabel(String dateText) {
        if (dateText == null || dateText.isEmpty()) return "";
        String[] parts = dateText.trim().split("\\s+");
        if (parts.length >= 2) return parts[0] + " " + parts[1].replace(",", "");
        return dateText.length() > 5 ? dateText.substring(0, 5) : dateText;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        float padLeft = 28f * density;
        float padRight = 16f * density;
        float padTop = 18f * density;
        float padBottom = 26f * density;
        float plotH = h - padTop - padBottom;

        fillGradient = new LinearGradient(0f, padTop, 0f, padTop + plotH,
                fillTop, fillBottom, Shader.TileMode.CLAMP);
        lineGradient = new LinearGradient(padLeft, 0f, w - padRight, 0f,
                accentStart, accentEnd, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float padLeft = 28f * density;
        float padRight = 16f * density;
        float padTop = 18f * density;
        float padBottom = 26f * density;
        float plotW = w - padLeft - padRight;
        float plotH = h - padTop - padBottom;

        // Subtle reference gridlines
        labelPaint.setTextAlign(Paint.Align.RIGHT);
        int[] refs = {100, 75, 50};
        for (int ref : refs) {
            float y = padTop + plotH * (1f - (ref - 30f) / 70f);
            canvas.drawLine(padLeft, y, w - padRight, y, gridPaint);
            canvas.drawText(String.valueOf(ref), padLeft - 6f * density, y + 3.5f * density, labelPaint);
        }

        if (scores.size() < 2) {
            canvas.drawText("Log 2+ nights to see your sleep curve", w / 2f, padTop + plotH * 0.52f, emptyPaint);
            return;
        }

        int count = Math.min(scores.size(), xs.length);
        for (int i = 0; i < count; i++) {
            xs[i] = padLeft + (plotW * i) / (count - 1);
            float norm = (Math.max(30, scores.get(i)) - 30f) / 70f;
            ys[i] = padTop + plotH * (1f - norm);
        }

        linePath.reset();
        fillPath.reset();
        linePath.moveTo(xs[0], ys[0]);
        fillPath.moveTo(xs[0], padTop + plotH);
        fillPath.lineTo(xs[0], ys[0]);

        for (int i = 0; i < count - 1; i++) {
            float cx = (xs[i] + xs[i + 1]) / 2f;
            linePath.cubicTo(cx, ys[i], cx, ys[i + 1], xs[i + 1], ys[i + 1]);
            fillPath.cubicTo(cx, ys[i], cx, ys[i + 1], xs[i + 1], ys[i + 1]);
        }
        fillPath.lineTo(xs[count - 1], padTop + plotH);
        fillPath.close();

        if (fillGradient != null) fillPaint.setShader(fillGradient);
        canvas.drawPath(fillPath, fillPaint);

        if (lineGradient != null) linePaint.setShader(lineGradient);
        canvas.drawPath(linePath, linePaint);

        // Draw circular nodes & subtle labels (first, mid, last to stay uncluttered)
        labelPaint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < count; i++) {
            boolean isLatest = i == count - 1;
            float outerR = (isLatest ? 6.5f : 4.5f) * density;
            float innerR = (isLatest ? 4.2f : 2.8f) * density;
            canvas.drawCircle(xs[i], ys[i], outerR, nodeOuterPaint);
            nodeInnerPaint.setColor(isLatest ? accentEnd : accentStart);
            canvas.drawCircle(xs[i], ys[i], innerR, nodeInnerPaint);

            if (count <= 5 || i == 0 || i == count - 1 || i == count / 2) {
                canvas.drawText(labels.get(i), xs[i], h - 6f * density, labelPaint);
            }
        }
    }
}
