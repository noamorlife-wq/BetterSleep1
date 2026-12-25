package com.bettersleep.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.widget.ImageViewCompat;

import com.bettersleep.app.HistoryActivity;
import com.bettersleep.app.HomeActivity;
import com.bettersleep.app.InsightsActivity;
import com.bettersleep.app.QuestionnaireActivity;
import com.bettersleep.app.R;
import com.bettersleep.app.SettingsActivity;

/** Wires the shared floating Liquid Glass bottom navigation pill on top-level screens. */
public final class LiquidBottomNav {
    public enum Tab { HOME, HISTORY, INSIGHTS, SETTINGS }

    private LiquidBottomNav() { }

    public static void attach(Activity activity, View navRoot, Tab activeTab) {
        if (navRoot == null) return;
        UiChrome.applyFloatingBottomMargin(navRoot, 12);

        setupTab(activity, navRoot.findViewById(R.id.navHome),
                R.id.navHomeIcon, R.id.navHomeLabel, activeTab == Tab.HOME,
                () -> UiChrome.navigateSmooth(activity, HomeActivity.class));
        setupTab(activity, navRoot.findViewById(R.id.navHistory),
                R.id.navHistoryIcon, R.id.navHistoryLabel, activeTab == Tab.HISTORY,
                () -> UiChrome.navigateSmooth(activity, HistoryActivity.class));
        setupTab(activity, navRoot.findViewById(R.id.navInsights),
                R.id.navInsightsIcon, R.id.navInsightsLabel, activeTab == Tab.INSIGHTS,
                () -> UiChrome.navigateSmooth(activity, InsightsActivity.class));
        setupTab(activity, navRoot.findViewById(R.id.navSettings),
                R.id.navSettingsIcon, R.id.navSettingsLabel, activeTab == Tab.SETTINGS,
                () -> UiChrome.navigateSmooth(activity, SettingsActivity.class));

        View addBtn = navRoot.findViewById(R.id.navCheckIn);
        if (addBtn != null) {
            addBtn.setOnClickListener(v -> {
                UiChrome.hapticTap(v);
                activity.startActivity(new Intent(activity, QuestionnaireActivity.class));
                activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });
        }
    }

    private static void setupTab(Activity activity, View tab, int iconId, int labelId,
                                 boolean active, Runnable action) {
        if (tab == null) return;
        ImageView icon = tab.findViewById(iconId);
        TextView label = tab.findViewById(labelId);

        int tint = ContextCompat.getColor(activity, active ? R.color.accent_primary : R.color.ink_tertiary);
        if (icon != null) {
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(tint));
        }
        if (label != null) {
            label.setTextColor(tint);
            Typeface tf = ResourcesCompat.getFont(activity, active ? R.font.manrope_700 : R.font.manrope_500);
            if (tf != null) label.setTypeface(tf);
        }
        if (active) {
            GradientDrawable pill = new GradientDrawable();
            pill.setShape(GradientDrawable.RECTANGLE);
            pill.setCornerRadius(999f);
            pill.setColor(ContextCompat.getColor(activity, R.color.nav_indicator));
            tab.setBackground(pill);
        } else {
            tab.setBackground(null);
        }

        if (tab instanceof LinearLayout) {
            ((LinearLayout) tab).setGravity(Gravity.CENTER);
        }

        tab.setSelected(active);
        tab.setOnClickListener(v -> {
            if (!active) {
                UiChrome.hapticTap(v);
                action.run();
            }
        });
    }
}
