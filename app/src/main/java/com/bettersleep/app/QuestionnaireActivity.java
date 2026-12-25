package com.bettersleep.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.bettersleep.app.scoring.SleepScoreCalculator;
import com.bettersleep.app.ui.GlassOptionPicker;
import com.bettersleep.app.ui.UiChrome;

/** Tactile 1-tap Warm Liquid Glass sleep check-in with live score preview. */
public class QuestionnaireActivity extends BaseAuthActivity {
    private GlassOptionPicker durationPicker;
    private GlassOptionPicker latencyPicker;
    private GlassOptionPicker awakeningsPicker;
    private GlassOptionPicker refreshedPicker;
    private TextView liveScorePill;

    // Numeric values match the exact order of options shown in each picker.
    private final int[] durationValues = {240, 300, 360, 420, 480, 540, 600};
    private final int[] latencyValues = {10, 23, 38, 55};
    private final int[] awakeningsValues = {0, 1, 2, 3, 4};
    private final int[] refreshedValues = {1, 2, 3, 4, 5};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_questionnaire);

        UiChrome.applySystemBarPadding(findViewById(R.id.questionnaireScroll), true, true, 16);
        UiChrome.animateEntrance(findViewById(R.id.questionnaireContent));

        findViewById(R.id.checkInBackButton).setOnClickListener(v -> finish());
        liveScorePill = findViewById(R.id.liveScorePreviewPill);
        durationPicker = findViewById(R.id.durationPicker);
        latencyPicker = findViewById(R.id.latencyPicker);
        awakeningsPicker = findViewById(R.id.awakeningsPicker);
        refreshedPicker = findViewById(R.id.refreshedPicker);
        Button calculateButton = findViewById(R.id.calculateButton);

        durationPicker.setOptions(new String[]{
                "4h", "5h", "6h", "7h", "8h", "9h", "10h"
        }, 4, idx -> updatePreview());

        latencyPicker.setOptions(new String[]{
                "0–15 min", "16–30 min", "31–45 min", "46+ min"
        }, 0, idx -> updatePreview());

        awakeningsPicker.setOptions(new String[]{
                "0", "1", "2", "3", "4+"
        }, 0, idx -> updatePreview());

        refreshedPicker.setOptions(new String[]{
                "1 · Low", "2 · Meh", "3 · Okay", "4 · Good", "5 · Great"
        }, 2, idx -> updatePreview());

        updatePreview();
        calculateButton.setOnClickListener(view -> submitAnswers());
    }

    private void updatePreview() {
        int score = SleepScoreCalculator.calculateScore(
                durationValues[durationPicker.getSelectedIndex()],
                latencyValues[latencyPicker.getSelectedIndex()],
                awakeningsValues[awakeningsPicker.getSelectedIndex()],
                refreshedValues[refreshedPicker.getSelectedIndex()]);
        liveScorePill.setText("Est. " + score);
    }

    private void submitAnswers() {
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_DURATION_MINUTES,
                durationValues[durationPicker.getSelectedIndex()]);
        intent.putExtra(ResultActivity.EXTRA_LATENCY_MINUTES,
                latencyValues[latencyPicker.getSelectedIndex()]);
        intent.putExtra(ResultActivity.EXTRA_AWAKENINGS,
                awakeningsValues[awakeningsPicker.getSelectedIndex()]);
        intent.putExtra(ResultActivity.EXTRA_REFRESH_RATING,
                refreshedValues[refreshedPicker.getSelectedIndex()]);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
