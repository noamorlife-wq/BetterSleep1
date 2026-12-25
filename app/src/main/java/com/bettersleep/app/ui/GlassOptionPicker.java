package com.bettersleep.app.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.bettersleep.app.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Wrapping row of tactile 1-tap frosted glass option pills.
 * Replaces clunky Spinner dropdowns while keeping instant index parity.
 */
public class GlassOptionPicker extends ViewGroup {
    public interface OnSelectionListener {
        void onSelected(int index);
    }

    private final List<TextView> chips = new ArrayList<>();
    private int selectedIndex = 0;
    private int hSpacingPx;
    private int vSpacingPx;
    private OnSelectionListener listener;

    public GlassOptionPicker(Context context) {
        super(context);
        init(context);
    }

    public GlassOptionPicker(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GlassOptionPicker(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        float d = context.getResources().getDisplayMetrics().density;
        hSpacingPx = Math.round(8f * d);
        vSpacingPx = Math.round(8f * d);
    }

    public void setOptions(String[] options, int initialIndex, @Nullable OnSelectionListener listener) {
        this.listener = listener;
        removeAllViews();
        chips.clear();
        float d = getResources().getDisplayMetrics().density;
        int padH = Math.round(16f * d);
        int padV = Math.round(11f * d);
        Typeface font = ResourcesCompat.getFont(getContext(), R.font.manrope_600);

        for (int i = 0; i < options.length; i++) {
            final int index = i;
            TextView chip = new TextView(getContext());
            chip.setText(options[i]);
            chip.setTextSize(13.5f);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(padH, padV, padH, padV);
            chip.setMinimumHeight(Math.round(42f * d));
            if (font != null) chip.setTypeface(font);
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(v -> {
                UiChrome.hapticTap(v);
                setSelectedIndex(index, true);
                if (this.listener != null) this.listener.onSelected(index);
            });
            chips.add(chip);
            addView(chip);
        }
        setSelectedIndex(initialIndex, false);
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index, boolean animate) {
        if (chips.isEmpty()) return;
        selectedIndex = Math.max(0, Math.min(chips.size() - 1, index));
        int activeText = ContextCompat.getColor(getContext(), R.color.pill_active_text);
        int inactiveText = ContextCompat.getColor(getContext(), R.color.ink_primary);
        Typeface activeFont = ResourcesCompat.getFont(getContext(), R.font.manrope_700);
        Typeface inactiveFont = ResourcesCompat.getFont(getContext(), R.font.manrope_500);

        for (int i = 0; i < chips.size(); i++) {
            TextView chip = chips.get(i);
            boolean active = i == selectedIndex;
            chip.setSelected(active);
            chip.setBackgroundResource(active ? R.drawable.bg_pill_chip_active : R.drawable.bg_pill_chip_inactive);
            chip.setTextColor(active ? activeText : inactiveText);
            if (active && activeFont != null) chip.setTypeface(activeFont);
            else if (!active && inactiveFont != null) chip.setTypeface(inactiveFont);
            if (animate && active) {
                chip.setScaleX(0.93f);
                chip.setScaleY(0.93f);
                chip.animate().scaleX(1f).scaleY(1f).setDuration(220)
                        .setInterpolator(new OvershootInterpolator(2.0f)).start();
            }
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int maxWidth = MeasureSpec.getSize(widthMeasureSpec);
        int x = getPaddingLeft();
        int y = getPaddingTop();
        int rowHeight = 0;
        int count = getChildCount();

        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            measureChild(child,
                    MeasureSpec.makeMeasureSpec(maxWidth - getPaddingLeft() - getPaddingRight(), MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            int cw = child.getMeasuredWidth();
            int ch = child.getMeasuredHeight();
            if (x > getPaddingLeft() && x + cw > maxWidth - getPaddingRight()) {
                x = getPaddingLeft();
                y += rowHeight + vSpacingPx;
                rowHeight = 0;
            }
            x += cw + hSpacingPx;
            rowHeight = Math.max(rowHeight, ch);
        }
        int totalHeight = y + rowHeight + getPaddingBottom();
        setMeasuredDimension(resolveSize(maxWidth, widthMeasureSpec), resolveSize(totalHeight, heightMeasureSpec));
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int maxWidth = r - l;
        int x = getPaddingLeft();
        int y = getPaddingTop();
        int rowHeight = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            int cw = child.getMeasuredWidth();
            int ch = child.getMeasuredHeight();
            if (x > getPaddingLeft() && x + cw > maxWidth - getPaddingRight()) {
                x = getPaddingLeft();
                y += rowHeight + vSpacingPx;
                rowHeight = 0;
            }
            child.layout(x, y, x + cw, y + ch);
            x += cw + hSpacingPx;
            rowHeight = Math.max(rowHeight, ch);
        }
    }
}
