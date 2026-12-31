package com.bettersleep.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.ui.LiquidBottomNav;
import com.bettersleep.app.ui.UiChrome;
import com.bettersleep.app.utils.AppExecutors;

import java.util.List;

/** Personal sleep comparison, gentle habit experiments, and clickable research links. */
public class InsightsActivity extends BaseAuthActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_insights);

        UiChrome.applySystemBarPadding(findViewById(R.id.insightsScroll), true, true, 92);
        LiquidBottomNav.attach(this, findViewById(R.id.liquidBottomNav), LiquidBottomNav.Tab.INSIGHTS);
        UiChrome.animateEntrance(findViewById(R.id.insightsContent));

        findViewById(R.id.cdcLinkCard).setOnClickListener(v ->
                openUrl("https://www.cdc.gov/sleep/"));
        findViewById(R.id.nhlbiLinkCard).setOnClickListener(v ->
                openUrl("https://www.nhlbi.nih.gov/health/sleep-deprivation/healthy-sleep-habits"));
        findViewById(R.id.openLibraryFromInsights).setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            startActivity(new Intent(this, com.bettersleep.app.presentation.library.ScienceLibraryActivity.class));
        });

        refreshInsights();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (findViewById(R.id.personalInsightText) != null) refreshInsights();
    }

    private void refreshInsights() {
        AppExecutors.diskIO().execute(() -> {
            List<SleepSession> sessions = SleepHistoryStore.loadSessions(getApplicationContext());
            AppExecutors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) return;
                TextView body = findViewById(R.id.personalInsightText);
                TextView pill = findViewById(R.id.insightDeltaPill);
                View compareRow = findViewById(R.id.insightCompareRow);
                TextView prevView = findViewById(R.id.insightPrevScore);
                TextView latestView = findViewById(R.id.insightLatestScore);

                if (body == null || pill == null || compareRow == null || prevView == null || latestView == null) return;

                String message;
                if (sessions.size() < 2) {
                    compareRow.setVisibility(View.GONE);
                    pill.setText("Getting started");
                    message = "Complete at least two check-ins to begin comparing your own nights. For now, focus on one consistent habit rather than chasing a perfect score.";
                } else {
                    int latest = sessions.get(0).getSleepScore();
                    int previous = sessions.get(1).getSleepScore();
                    int diff = latest - previous;
                    compareRow.setVisibility(View.VISIBLE);
                    prevView.setText(previous + "/100");
                    latestView.setText(latest + "/100");

                    if (diff > 0) {
                        pill.setText("+" + diff + " pts");
                        message = "Your latest " + (sessions.get(0).isEstimatedScore() ? "estimated watch-based score" : "sleep score")
                                + " is up by " + diff + " points compared with the previous entry. Notice what changed — one night alone is not a trend.";
                    } else if (diff < 0) {
                        pill.setText(diff + " pts");
                        message = "Your latest " + (sessions.get(0).isEstimatedScore() ? "estimated watch-based score" : "sleep score")
                                + " is down by " + Math.abs(diff) + " points compared with the previous entry. Check your notes and room context before drawing conclusions.";
                    } else {
                        pill.setText("Steady");
                        message = "Your last two entries share the same score. More nights will help you notice gentle patterns over time.";
                    }

                    if (sessions.get(0).isFromHealthConnect() != sessions.get(1).isFromHealthConnect()) {
                        message += "\n\nNote: these two entries come from different sources (self-reported vs. Health Connect estimate), so the scores are not directly comparable.";
                    }
                }
                body.setText(message);
            });
        });
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) { }
    }
}
