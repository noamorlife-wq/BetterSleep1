package com.bettersleep.app.presentation.history;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.bettersleep.app.BaseAuthActivity;
import com.bettersleep.app.R;
import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.database.entity.ScoreSnapshotEntity;
import com.bettersleep.app.database.entity.SleepStageEntity;
import com.bettersleep.app.presentation.library.ArticleDetailActivity;
import com.bettersleep.app.ui.SleepScoreRingView;
import com.bettersleep.app.ui.SleepStageTimelineView;
import com.bettersleep.app.ui.UiChrome;
import com.bettersleep.app.utils.AppExecutors;

import java.util.List;
import java.util.Locale;

/** Shows full provenance, derived score snapshot, and estimated sleep stage timeline for one night. */
public class SessionDetailActivity extends BaseAuthActivity {
    public static final String EXTRA_SESSION_ID = "session_id";
    public static final String EXTRA_DATE = "date_text";
    public static final String EXTRA_SCORE = "score";
    public static final String EXTRA_DURATION = "duration";
    public static final String EXTRA_LATENCY = "latency";
    public static final String EXTRA_AWAKENINGS = "awakenings";
    public static final String EXTRA_REFRESH = "refresh";
    public static final String EXTRA_ORIGIN = "origin";
    public static final String EXTRA_EFFICIENCY = "efficiency";
    public static final String EXTRA_SOURCE_PKG = "source_pkg";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_session_detail);

        UiChrome.applySystemBarPadding(findViewById(R.id.sessionDetailScroll), true, true, 16);
        findViewById(R.id.detailBackButton).setOnClickListener(v -> finish());

        long sessionId = getIntent().getLongExtra(EXTRA_SESSION_ID, -1L);
        String date = getIntent().getStringExtra(EXTRA_DATE);
        int score = getIntent().getIntExtra(EXTRA_SCORE, 0);
        int duration = getIntent().getIntExtra(EXTRA_DURATION, 0);
        int latency = getIntent().getIntExtra(EXTRA_LATENCY, 0);
        int awakenings = getIntent().getIntExtra(EXTRA_AWAKENINGS, 0);
        int refresh = getIntent().getIntExtra(EXTRA_REFRESH, 0);
        String origin = getIntent().getStringExtra(EXTRA_ORIGIN);
        int efficiency = getIntent().getIntExtra(EXTRA_EFFICIENCY, -1);
        String sourcePkg = getIntent().getStringExtra(EXTRA_SOURCE_PKG);

        ((TextView) findViewById(R.id.detailDateTitle)).setText(date != null ? date : "Sleep session");
        ((TextView) findViewById(R.id.detailOriginBadge)).setText(
                origin != null ? origin : "Self-reported");
        ((SleepScoreRingView) findViewById(R.id.detailScoreRing)).setScore(score, true);

        StringBuilder summary = new StringBuilder(String.format(Locale.getDefault(), "%.1f hrs sleep", duration / 60.0));
        if (efficiency >= 0) summary.append("  ·  ").append(efficiency).append("% est. efficiency");
        else summary.append("  ·  ").append(latency).append("m latency  ·  ").append(awakenings).append(" wake-ups  ·  ").append(refresh).append("/5 refreshed");
        ((TextView) findViewById(R.id.detailMetricsSummary)).setText(summary.toString());

        findViewById(R.id.detailReadWearableLimits).setOnClickListener(v -> {
            Intent i = new Intent(this, ArticleDetailActivity.class);
            i.putExtra(ArticleDetailActivity.EXTRA_ARTICLE_ID, "art_wearable_limits");
            startActivity(i);
        });

        AppExecutors.diskIO().execute(() -> {
            List<SleepStageEntity> stages = sessionId > 0
                    ? SleepHistoryStore.loadStages(getApplicationContext(), sessionId)
                    : null;
            ScoreSnapshotEntity snap = sessionId > 0
                    ? SleepHistoryStore.loadLatestSnapshot(getApplicationContext(), sessionId)
                    : null;

            AppExecutors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) return;
                View timelineCard = findViewById(R.id.detailTimelineCard);
                if (stages != null && !stages.isEmpty()) {
                    timelineCard.setVisibility(View.VISIBLE);
                    ((SleepStageTimelineView) findViewById(R.id.detailStageTimeline)).setStages(stages);
                    ((TextView) findViewById(R.id.detailStageLegend)).setText(
                            stages.size() + " estimated stage segments  ·  Awake (peach) · REM (lavender) · Light (blue) · Deep (indigo)\nConsumer wearables estimate stages without clinical EEG.");
                } else {
                    timelineCard.setVisibility(View.GONE);
                }

                StringBuilder meta = new StringBuilder();
                if (snap != null) {
                    meta.append("Algorithm: ").append(snap.algorithmVersion)
                            .append("\nAge band: ").append(snap.ageBand)
                            .append("\nEstimated: ").append(snap.isEstimated ? "Yes (wearable-derived)" : "No (self-reported heuristic)");
                    if (!snap.isEstimated) {
                        meta.append("\nSub-scores: Duration ").append(snap.durationSubscore)
                                .append(" · Latency ").append(snap.latencySubscore)
                                .append(" · Awakenings ").append(snap.awakeningsSubscore)
                                .append(" · Refreshed ").append(snap.refreshSubscore);
                    }
                } else {
                    meta.append("Legacy record saved before v5 calculation metadata existed.");
                }
                if (sourcePkg != null && !sourcePkg.isEmpty()) {
                    meta.append("\nSource app package: ").append(sourcePkg);
                }
                meta.append("\n\nBetterSleep scores are educational wellness estimates — not medical measurements or diagnoses.");
                ((TextView) findViewById(R.id.detailBreakdownText)).setText(meta.toString());
            });
        });
    }
}
