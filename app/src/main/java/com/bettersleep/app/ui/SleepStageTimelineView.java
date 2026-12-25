package com.bettersleep.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bettersleep.app.R;
import com.bettersleep.app.database.entity.SleepStageEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Horizontal Warm Liquid Glass sleep-stage timeline (estimated intervals only).
 * Colors: AWAKE=peach, REM=lavender, LIGHT=dusty blue, DEEP/SLEEPING=blue-indigo.
 */
public class SleepStageTimelineView extends View {
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final List<SleepStageEntity> stages = new ArrayList<>();

    private int colorAwake, colorRem, colorLight, colorDeep;
    private float density;

    public SleepStageTimelineView(Context context) { super(context); init(context); }
    public SleepStageTimelineView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(context); }
    public SleepStageTimelineView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(context); }

    private void init(Context context) {
        density = context.getResources().getDisplayMetrics().density;
        trackPaint.setColor(ContextCompat.getColor(context, R.color.ring_track));
        colorAwake = ContextCompat.getColor(context, R.color.accent_peach);
        colorRem = ContextCompat.getColor(context, R.color.accent_lavender);
        colorLight = ContextCompat.getColor(context, R.color.accent_dusty_blue);
        colorDeep = ContextCompat.getColor(context, R.color.accent_primary);
    }

    public void setStages(List<SleepStageEntity> items) {
        stages.clear();
        if (items != null) stages.addAll(items);
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float radius = 10f * density;
        rect.set(0f, 0f, w, h);
        canvas.drawRoundRect(rect, radius, radius, trackPaint);

        if (stages.isEmpty()) return;
        long minStart = Long.MAX_VALUE;
        long maxEnd = Long.MIN_VALUE;
        for (SleepStageEntity s : stages) {
            minStart = Math.min(minStart, s.startTimeMillis);
            maxEnd = Math.max(maxEnd, s.endTimeMillis);
        }
        long span = Math.max(1L, maxEnd - minStart);

        for (SleepStageEntity s : stages) {
            float left = ((s.startTimeMillis - minStart) / (float) span) * w;
            float right = ((s.endTimeMillis - minStart) / (float) span) * w;
            float topRatio;
            switch (s.stageType) {
                case "AWAKE": barPaint.setColor(colorAwake); topRatio = 0.06f; break;
                case "REM": barPaint.setColor(colorRem); topRatio = 0.24f; break;
                case "LIGHT": barPaint.setColor(colorLight); topRatio = 0.44f; break;
                default: barPaint.setColor(colorDeep); topRatio = 0.64f; break;
            }
            rect.set(left, h * topRatio, Math.max(left + 2f * density, right), h);
            canvas.drawRoundRect(rect, 4f * density, 4f * density, barPaint);
        }
    }
}
