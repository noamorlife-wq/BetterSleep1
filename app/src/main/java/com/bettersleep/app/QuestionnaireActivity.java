package com.bettersleep.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;


public class QuestionnaireActivity extends BaseAuthActivity {
    private Spinner durationSpinner;
    private Spinner latencySpinner;
    private Spinner awakeningsSpinner;
    private Spinner refreshedSpinner;

    // הערכים המספריים תואמים לסדר האפשרויות שמוצג בכל Spinner.
    private final int[] durationValues = {240, 300, 360, 420, 480, 540, 600};
    private final int[] latencyValues = {10, 23, 38, 55};
    private final int[] awakeningsValues = {0, 1, 2, 3, 4};
    private final int[] refreshedValues = {1, 2, 3, 4, 5};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_questionnaire);

        durationSpinner = findViewById(R.id.durationSpinner);
        latencySpinner = findViewById(R.id.latencySpinner);
        awakeningsSpinner = findViewById(R.id.awakeningsSpinner);
        refreshedSpinner = findViewById(R.id.refreshedSpinner);
        Button calculateButton = findViewById(R.id.calculateButton);

        setSpinnerItems(durationSpinner, new String[]{
                "4 hours", "5 hours", "6 hours", "7 hours", "8 hours", "9 hours", "10 hours"
        });
        setSpinnerItems(latencySpinner, new String[]{
                "0–15 minutes", "16–30 minutes", "31–45 minutes", "46+ minutes"
        });
        setSpinnerItems(awakeningsSpinner, new String[]{
                "0 times", "1 time", "2 times", "3 times", "4 or more times"
        });
        setSpinnerItems(refreshedSpinner, new String[]{
                "1 — Not refreshed", "2 — A little", "3 — Okay", "4 — Refreshed", "5 — Very refreshed"
        });

        // בחירות ברירת מחדל הגיוניות לטופס הדגמה.
        durationSpinner.setSelection(4); // 8 שעות
        refreshedSpinner.setSelection(2); // דירוג 3 מתוך 5

        calculateButton.setOnClickListener(view -> submitAnswers());
    }

    private void setSpinnerItems(Spinner spinner, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void submitAnswers() {
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_DURATION_MINUTES,
                durationValues[durationSpinner.getSelectedItemPosition()]);
        intent.putExtra(ResultActivity.EXTRA_LATENCY_MINUTES,
                latencyValues[latencySpinner.getSelectedItemPosition()]);
        intent.putExtra(ResultActivity.EXTRA_AWAKENINGS,
                awakeningsValues[awakeningsSpinner.getSelectedItemPosition()]);
        intent.putExtra(ResultActivity.EXTRA_REFRESH_RATING,
                refreshedValues[refreshedSpinner.getSelectedItemPosition()]);
        startActivity(intent);
    }
}
