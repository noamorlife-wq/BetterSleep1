package com.bettersleep.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.bettersleep.app.analytics.SleepScoreCalculatorV2;
import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.data.ProfileRepository;
import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.domain.AgeBand;
import com.bettersleep.app.domain.RecommendationItem;
import com.bettersleep.app.domain.ScoreBreakdown;
import com.bettersleep.app.presentation.library.ArticleDetailActivity;
import com.bettersleep.app.recommendations.RecommendationEngine;
import com.bettersleep.app.ui.GlassCardLayout;
import com.bettersleep.app.ui.SleepScoreRingView;
import com.bettersleep.app.ui.UiChrome;
import com.bettersleep.app.utils.AppExecutors;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Animated Warm Liquid Glass sleep reflection backed by age-aware scoring & cited recommendations. */
public class ResultActivity extends BaseAuthActivity {
    public static final String EXTRA_DURATION_MINUTES = "durationMinutes";
    public static final String EXTRA_LATENCY_MINUTES = "latencyMinutes";
    public static final String EXTRA_AWAKENINGS = "awakenings";
    public static final String EXTRA_REFRESH_RATING = "refreshRating";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_result);

        UiChrome.applySystemBarPadding(findViewById(R.id.resultScroll), true, true, 16);
        UiChrome.animateEntrance(findViewById(R.id.resultContent));
        findViewById(R.id.resultBackButton).setOnClickListener(v -> finish());

        if (!getIntent().hasExtra(EXTRA_DURATION_MINUTES)
                || !getIntent().hasExtra(EXTRA_LATENCY_MINUTES)
                || !getIntent().hasExtra(EXTRA_AWAKENINGS)
                || !getIntent().hasExtra(EXTRA_REFRESH_RATING)) {
            finish();
            return;
        }

        final int duration = getIntent().getIntExtra(EXTRA_DURATION_MINUTES, 480);
        final int latency = getIntent().getIntExtra(EXTRA_LATENCY_MINUTES, 10);
        final int awakenings = getIntent().getIntExtra(EXTRA_AWAKENINGS, 0);
        final int refreshed = getIntent().getIntExtra(EXTRA_REFRESH_RATING, 3);
        final boolean shouldSave = (savedInstanceState == null);
        final String date = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date());

        ((TextView) findViewById(R.id.durationDetail)).setText(String.format(Locale.getDefault(), "%.1f hrs", duration / 60.0));
        ((TextView) findViewById(R.id.latencyDetail)).setText(latency + " min");
        ((TextView) findViewById(R.id.awakeningsDetail)).setText(awakenings >= 4 ? "4+" : String.valueOf(awakenings));
        ((TextView) findViewById(R.id.refreshedDetail)).setText(refreshed + " / 5");

        AppExecutors.diskIO().execute(() -> {
            AgeBand ageBand = new ProfileRepository(getApplicationContext()).getAgeBandBlocking(getApplicationContext());
            ScoreBreakdown breakdown = SleepScoreCalculatorV2.calculate(duration, latency, awakenings, refreshed, ageBand);
            if (shouldSave) {
                SleepSession session = new SleepSession(date, duration, latency, awakenings, refreshed, breakdown.totalScore);
                SleepHistoryStore.saveSession(getApplicationContext(), session);
            }
            SharedPreferences room = getSharedPreferences(
                    SessionManager.userScoped(getApplicationContext(), "bettersleep_environment"), MODE_PRIVATE);
            RecommendationEngine.RoomContext roomCtx = new RecommendationEngine.RoomContext(
                    room.contains("temperature"),
                    room.getInt("temperature", 1),
                    room.getInt("light", 0),
                    room.getInt("noise", 0),
                    room.getInt("screen", 0),
                    room.getInt("caffeine", 0));
            List<RecommendationItem> recs = RecommendationEngine.buildRecommendations(
                    duration, latency, awakenings, refreshed, ageBand, roomCtx);

            AppExecutors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) return;
                renderResults(breakdown, recs);
            });
        });

        findViewById(R.id.historyButton).setOnClickListener(view ->
                UiChrome.navigateSmooth(this, HistoryActivity.class));
        findViewById(R.id.againButton).setOnClickListener(view -> {
            Intent intent = new Intent(this, QuestionnaireActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.resultHomeButton).setOnClickListener(view -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void renderResults(ScoreBreakdown b, List<RecommendationItem> recs) {
        SleepScoreRingView ring = findViewById(R.id.resultScoreRing);
        ring.setScore(b.totalScore, true);
        ((TextView) findViewById(R.id.scoreNumber)).setText(String.valueOf(b.totalScore));
        ((ProgressBar) findViewById(R.id.scoreProgress)).setProgress(b.totalScore);
        ((TextView) findViewById(R.id.scoreMessage)).setText(getScoreMessage(b.totalScore));

        TextView recText = findViewById(R.id.recommendationText);
        StringBuilder sb = new StringBuilder();
        sb.append(b.explanation).append("\n\n");
        sb.append("Sub-scores  ·  Duration ").append(b.durationScore)
                .append("  ·  Latency ").append(b.latencyScore)
                .append("  ·  Awakenings ").append(b.awakeningsScore)
                .append("  ·  Refreshed ").append(b.refreshScore)
                .append("\n\nTap a suggestion below to read its research source:");
        recText.setText(sb.toString());

        View parent = (View) recText.getParent();
        if (parent instanceof LinearLayout) {
            LinearLayout container = (LinearLayout) parent;
            // Remove any previously injected cards on refresh
            for (int i = container.getChildCount() - 1; i >= 0; i--) {
                if ("rec_card".equals(container.getChildAt(i).getTag())) container.removeViewAt(i);
            }
            float d = getResources().getDisplayMetrics().density;
            int pad = Math.round(14 * d);
            int gap = Math.round(10 * d);
            Typeface titleFont = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_600);
            Typeface badgeFont = ResourcesCompat.getFont(this, R.font.manrope_700);
            Typeface bodyFont = ResourcesCompat.getFont(this, R.font.manrope_400);

            for (RecommendationItem item : recs) {
                GlassCardLayout card = new GlassCardLayout(this);
                card.setTag("rec_card");
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(pad, pad, pad, pad);
                card.setClickable(true);
                card.setFocusable(true);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.topMargin = gap;
                card.setLayoutParams(lp);

                TextView tier = new TextView(this);
                tier.setText(item.evidenceTier.badgeLabel + "  ·  Read science ↗");
                tier.setTextSize(11f);
                tier.setTextColor(ContextCompat.getColor(this, R.color.accent_primary));
                if (badgeFont != null) tier.setTypeface(badgeFont);

                TextView t = new TextView(this);
                t.setText(item.title);
                t.setTextSize(15f);
                t.setPadding(0, Math.round(4 * d), 0, 0);
                t.setTextColor(ContextCompat.getColor(this, R.color.ink_primary));
                if (titleFont != null) t.setTypeface(titleFont);

                TextView m = new TextView(this);
                m.setText(item.message);
                m.setTextSize(13.5f);
                m.setPadding(0, Math.round(3 * d), 0, 0);
                m.setTextColor(ContextCompat.getColor(this, R.color.ink_secondary));
                if (bodyFont != null) m.setTypeface(bodyFont);

                card.addView(tier);
                card.addView(t);
                card.addView(m);
                card.setOnClickListener(v -> {
                    Intent i = new Intent(this, ArticleDetailActivity.class);
                    i.putExtra(ArticleDetailActivity.EXTRA_ARTICLE_ID, item.articleId);
                    startActivity(i);
                });
                container.addView(card);
            }
        }
    }

    private String getScoreMessage(int score) {
        if (score >= 85) return "A strong night by your self-reported answers";
        if (score >= 70) return "A solid start — one small habit may help";
        if (score >= 50) return "There is room to soften your evening routine";
        return "Start with one gentle, consistent habit";
    }
}
