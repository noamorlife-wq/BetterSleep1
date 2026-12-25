package com.bettersleep.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.health.HealthConnectBridge;
import com.bettersleep.app.health.HealthConnectSync;
import com.bettersleep.app.presentation.home.HomeViewModel;
import com.bettersleep.app.presentation.journal.SleepJournalActivity;
import com.bettersleep.app.presentation.library.ScienceLibraryActivity;
import com.bettersleep.app.presentation.onboarding.OnboardingActivity;
import com.bettersleep.app.ui.LiquidBottomNav;
import com.bettersleep.app.ui.SleepScoreRingView;
import com.bettersleep.app.ui.SleepTrendChartView;
import com.bettersleep.app.ui.ThemePreferences;
import com.bettersleep.app.ui.UiChrome;

import java.util.List;
import java.util.Locale;

/** Main Warm Liquid Glass dashboard backed by lifecycle-safe HomeViewModel (zero UI-thread DB I/O). */
public class HomeActivity extends BaseAuthActivity {
    private HomeViewModel viewModel;
    private boolean firstRender = true;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_home);

        UiChrome.applySystemBarPadding(findViewById(R.id.homeScroll), true, true, 92);
        LiquidBottomNav.attach(this, findViewById(R.id.liquidBottomNav), LiquidBottomNav.Tab.HOME);

        String name = SessionManager.getFullName(this);
        TextView greeting = findViewById(R.id.greetingText);
        if (!name.trim().isEmpty()) {
            greeting.setText("Rest easy, " + name.trim().split("\\s+")[0] + ".");
        } else {
            greeting.setText("A gentler night starts here.");
        }

        ImageButton themeToggle = findViewById(R.id.themeToggleButton);
        boolean dark = ThemePreferences.isDarkActive(this);
        themeToggle.setImageResource(dark ? R.drawable.ic_sun : R.drawable.ic_moon);
        themeToggle.setContentDescription(dark ? "Switch to light theme" : "Switch to dark theme");
        themeToggle.setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            ThemePreferences.setMode(this, dark ? ThemePreferences.MODE_LIGHT : ThemePreferences.MODE_DARK);
        });

        findViewById(R.id.checkInButton).setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            startActivity(new Intent(this, QuestionnaireActivity.class));
        });
        findViewById(R.id.historyButton).setOnClickListener(v ->
                UiChrome.navigateSmooth(this, HistoryActivity.class));
        findViewById(R.id.trendCard).setOnClickListener(v ->
                UiChrome.navigateSmooth(this, HistoryActivity.class));
        findViewById(R.id.heroScoreCard).setOnClickListener(v ->
                UiChrome.navigateSmooth(this, HistoryActivity.class));
        findViewById(R.id.roomButton).setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            startActivity(new Intent(this, EnvironmentActivity.class));
        });
        findViewById(R.id.insightsButton).setOnClickListener(v ->
                UiChrome.navigateSmooth(this, InsightsActivity.class));
        findViewById(R.id.settingsButton).setOnClickListener(v ->
                UiChrome.navigateSmooth(this, SettingsActivity.class));
        findViewById(R.id.libraryQuickCard).setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            startActivity(new Intent(this, ScienceLibraryActivity.class));
        });
        findViewById(R.id.journalQuickCard).setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            startActivity(new Intent(this, SleepJournalActivity.class));
        });
        findViewById(R.id.onboardingBannerCard).setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            startActivity(new Intent(this, OnboardingActivity.class));
        });

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        viewModel.getState().observe(this, dash -> {
            renderDashboard(dash, firstRender);
            firstRender = false;
        });

        UiChrome.animateEntrance(findViewById(R.id.homeContent));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!SessionManager.isLoggedIn(this)) return;
        viewModel.refresh();
        if (HealthConnectBridge.sdkStatus(this) != HealthConnectBridge.STATUS_AVAILABLE) return;
        if (HealthConnectSync.isConnected(this)) {
            HealthConnectSync.sync(this, (count, error) -> runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) viewModel.refresh();
            }));
        } else if (!HealthConnectSync.wasAutoPromptShown(this)) {
            HealthConnectSync.setAutoPromptShown(this);
            new AlertDialog.Builder(this)
                    .setTitle("Connect your sleep data?")
                    .setMessage("If you use Health Connect, BetterSleep can import sleep sessions from the last 30 days. You can also keep using manual check-ins.")
                    .setNegativeButton("Maybe later", null)
                    .setPositiveButton("Open settings", (dialog, which) -> startActivity(new Intent(this, SettingsActivity.class)))
                    .show();
        }
    }

    private void renderDashboard(HomeViewModel.DashboardState dash, boolean animateRing) {
        List<SleepSession> sessions = dash.sessions;
        SleepScoreRingView ring = findViewById(R.id.homeScoreRing);
        SleepTrendChartView chart = findViewById(R.id.homeTrendChart);
        TextView latestScore = findViewById(R.id.latestScoreText);
        TextView sourceBadge = findViewById(R.id.latestSourceBadge);
        TextView durationStat = findViewById(R.id.heroStatDuration);
        TextView avgStat = findViewById(R.id.heroStatAverage);
        TextView countStat = findViewById(R.id.heroStatCount);
        TextView deltaPill = findViewById(R.id.trendDeltaPill);
        TextView insightsTeaser = findViewById(R.id.insightsSummaryText);
        TextView historyTeaser = findViewById(R.id.historyTeaserText);
        TextView roomSummary = findViewById(R.id.roomSummaryText);
        TextView subtitle = findViewById(R.id.greetingSubtitle);

        findViewById(R.id.onboardingBannerCard).setVisibility(
                dash.onboardingCompleted ? android.view.View.GONE : android.view.View.VISIBLE);

        subtitle.setText("Target for " + dash.ageBand.displayLabel + ": " + dash.ageBand.getRangeLabel()
                + (dash.consistency.hasEnoughData ? "  ·  " + dash.consistency.summary : ""));

        chart.setSessions(sessions);

        if (sessions.isEmpty()) {
            ring.setEmpty();
            latestScore.setText("Your first check-in is waiting");
            sourceBadge.setText("No entries yet");
            durationStat.setText("—");
            avgStat.setText("—");
            countStat.setText("0");
            deltaPill.setText("Ready");
            insightsTeaser.setText("Habits & patterns");
            historyTeaser.setText("Start your journal tonight");
        } else {
            SleepSession latest = sessions.get(0);
            int total = 0;
            for (SleepSession s : sessions) total += s.getSleepScore();
            int avg = total / sessions.size();

            ring.setScore(latest.getSleepScore(), animateRing);
            latestScore.setText(snapshotHeadline(latest.getSleepScore()));
            sourceBadge.setText(latest.getDataOrigin().label);
            durationStat.setText(String.format(Locale.getDefault(), "%.1fh", latest.getDurationMinutes() / 60.0));
            avgStat.setText(avg + "/100");
            countStat.setText(String.valueOf(sessions.size()));
            historyTeaser.setText(sessions.size() + " saved " + (sessions.size() == 1 ? "night" : "nights") + "  ·  Avg " + avg);

            if (sessions.size() >= 2) {
                int diff = latest.getSleepScore() - sessions.get(1).getSleepScore();
                if (diff > 0) {
                    deltaPill.setText("+" + diff + " pts");
                    insightsTeaser.setText("Up " + diff + " pts vs last");
                } else if (diff < 0) {
                    deltaPill.setText(diff + " pts");
                    insightsTeaser.setText("Down " + Math.abs(diff) + " pts vs last");
                } else {
                    deltaPill.setText("Steady");
                    insightsTeaser.setText("Same as last night");
                }
            } else {
                deltaPill.setText("1 night");
                insightsTeaser.setText("Log 1 more to compare");
            }
        }

        SharedPreferences room = getSharedPreferences(SessionManager.userScoped(this, "bettersleep_environment"), MODE_PRIVATE);
        if (room.contains("temperature")) {
            String[] temps = {"Cool", "Comfortable", "Warm", "Hot", "Unsure"};
            int t = Math.max(0, Math.min(temps.length - 1, room.getInt("temperature", 1)));
            roomSummary.setText(temps[t] + " room saved");
        } else {
            roomSummary.setText("Light, noise & temp");
        }
    }

    private String snapshotHeadline(int score) {
        if (score >= 85) return "Deeply restorative night";
        if (score >= 70) return "A solid, balanced night";
        if (score >= 50) return "Room for a calmer wind-down";
        return "Start with one gentle habit";
    }
}
