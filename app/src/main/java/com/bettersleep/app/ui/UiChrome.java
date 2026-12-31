package com.bettersleep.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.bettersleep.app.R;

/** Shared edge-to-edge chrome, inset handling, transitions, and gentle stagger animations. */
public final class UiChrome {
    private static final DecelerateInterpolator EASE_OUT = new DecelerateInterpolator(2.2f);

    private UiChrome() { }

    /** Enables transparent edge-to-edge system bars matching the current light/dark glass theme. */
    public static void enableEdgeToEdge(Activity activity) {
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);
        activity.getWindow().setStatusBarColor(Color.TRANSPARENT);
        activity.getWindow().setNavigationBarColor(Color.TRANSPARENT);
        boolean lightBars = !ThemePreferences.isDarkActive(activity);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                activity.getWindow(), activity.getWindow().getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(lightBars);
            controller.setAppearanceLightNavigationBars(lightBars);
        }
    }

    /** Applies top/bottom/side system bar insets as padding onto a scrolling or root content view. */
    public static void applySystemBarPadding(View target, boolean includeTop, boolean includeBottom, int extraBottomDp) {
        final int baseLeft = target.getPaddingLeft();
        final int baseTop = target.getPaddingTop();
        final int baseRight = target.getPaddingRight();
        final int baseBottom = target.getPaddingBottom();
        final int extraBottomPx = Math.round(extraBottomDp * target.getResources().getDisplayMetrics().density);

        ViewCompat.setOnApplyWindowInsetsListener(target, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int top = baseTop + (includeTop ? bars.top : 0);
            int bottom = baseBottom + (includeBottom ? Math.max(bars.bottom, ime.bottom) : 0) + extraBottomPx;
            v.setPadding(baseLeft + bars.left, top, baseRight + bars.right, bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(target);
    }

    /** Applies bottom system bar margin to a floating view (such as the liquid glass bottom nav pill). */
    public static void applyFloatingBottomMargin(View target, int extraBottomDp) {
        ViewGroup.LayoutParams lp = target.getLayoutParams();
        if (!(lp instanceof ViewGroup.MarginLayoutParams)) return;
        final ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
        final int baseBottom = mlp.bottomMargin;
        final int extraPx = Math.round(extraBottomDp * target.getResources().getDisplayMetrics().density);

        ViewCompat.setOnApplyWindowInsetsListener(target, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            params.bottomMargin = baseBottom + bars.bottom + extraPx;
            v.setLayoutParams(params);
            return insets;
        });
        ViewCompat.requestApplyInsets(target);
    }

    /** Smooth editorial entrance: subtle rise + fade across direct children of a container. */
    public static void animateEntrance(ViewGroup container) {
        if (container == null) return;
        int count = Math.min(container.getChildCount(), 10);
        float offset = 16f * container.getResources().getDisplayMetrics().density;
        for (int i = 0; i < count; i++) {
            final View child = container.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            child.setAlpha(0f);
            child.setTranslationY(offset);
            child.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            child.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setStartDelay(i * 35L)
                    .setInterpolator(EASE_OUT)
                    .withEndAction(() -> child.setLayerType(View.LAYER_TYPE_NONE, null))
                    .start();
        }
    }

    public static void hapticTap(View v) {
        if (v != null) v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    public static void navigateSmooth(Activity from, Class<?> target) {
        if (from.getClass().equals(target)) return;
        Intent intent = new Intent(from, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        from.startActivity(intent);
        if (android.os.Build.VERSION.SDK_INT >= 34) {
            from.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN,
                    android.R.anim.fade_in, android.R.anim.fade_out);
        } else {
            from.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    public static int scoreTintBg(android.content.Context ctx, int score) {
        if (score >= 80) return ContextCompat.getColor(ctx, R.color.accent_sage_soft);
        if (score >= 60) return ContextCompat.getColor(ctx, R.color.accent_primary_soft);
        return ContextCompat.getColor(ctx, R.color.accent_peach_soft);
    }

    public static int scoreTintText(android.content.Context ctx, int score) {
        if (score >= 80) return ContextCompat.getColor(ctx, R.color.accent_sage);
        if (score >= 60) return ContextCompat.getColor(ctx, R.color.accent_primary);
        return ContextCompat.getColor(ctx, R.color.accent_peach);
    }
}
