package com.bettersleep.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;


import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.scoring.SleepScoreCalculator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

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

        if (!getIntent().hasExtra(EXTRA_DURATION_MINUTES)
                || !getIntent().hasExtra(EXTRA_LATENCY_MINUTES)
                || !getIntent().hasExtra(EXTRA_AWAKENINGS)
                || !getIntent().hasExtra(EXTRA_REFRESH_RATING)) {
            finish();
            return;
        }

        int duration = getIntent().getIntExtra(EXTRA_DURATION_MINUTES, 480);
        int latency = getIntent().getIntExtra(EXTRA_LATENCY_MINUTES, 10);
        int awakenings = getIntent().getIntExtra(EXTRA_AWAKENINGS, 0);
        int refreshed = getIntent().getIntExtra(EXTRA_REFRESH_RATING, 3);

        // החישוב מתבצע במקום אחד בלבד: SleepScoreCalculator.
        int score = SleepScoreCalculator.calculateScore(duration, latency, awakenings, refreshed);
        String date = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date());
        SleepSession session = new SleepSession(date, duration, latency, awakenings, refreshed, score);

        // שומרים היסטוריה מקומית רק בעת פתיחת המסך לראשונה,
        // כדי לא לשמור אותה תוצאה שוב בסיבוב מסך.
        if (savedInstanceState == null) {
            SleepHistoryStore.saveSession(this, session);
        }

        TextView scoreNumber = findViewById(R.id.scoreNumber);
        ProgressBar scoreProgress = findViewById(R.id.scoreProgress);
        TextView scoreMessage = findViewById(R.id.scoreMessage);
        TextView durationDetail = findViewById(R.id.durationDetail);
        TextView latencyDetail = findViewById(R.id.latencyDetail);
        TextView awakeningsDetail = findViewById(R.id.awakeningsDetail);
        TextView refreshedDetail = findViewById(R.id.refreshedDetail);
        TextView recommendationText = findViewById(R.id.recommendationText);
        Button historyButton = findViewById(R.id.historyButton);
        Button againButton = findViewById(R.id.againButton);

        scoreNumber.setText(String.valueOf(score));
        scoreProgress.setProgress(score);
        scoreMessage.setText(getScoreMessage(score));
        durationDetail.setText(String.format(Locale.getDefault(), "Sleep duration: %.1f hours", duration / 60.0));
        latencyDetail.setText("Time to fall asleep: " + latency + " minutes (estimate)");
        awakeningsDetail.setText("Awakenings: " + (awakenings >= 4 ? "4 or more" : awakenings));
        refreshedDetail.setText("How refreshed you felt: " + refreshed + "/5");
        recommendationText.setText(buildRecommendations(duration, latency, awakenings, refreshed));

        historyButton.setOnClickListener(view ->
                startActivity(new Intent(this, HistoryActivity.class)));
        againButton.setOnClickListener(view -> {
            Intent intent = new Intent(this, QuestionnaireActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    private String getScoreMessage(int score) {
        if (score >= 85) return "A strong night by your self-reported answers";
        if (score >= 70) return "A decent start — one habit may help";
        if (score >= 50) return "There is room to improve your sleep routine";
        return "Start with one small, consistent sleep habit";
    }

    private String buildRecommendations(int duration, int latency, int awakenings, int refreshed) {
        StringBuilder recommendations = new StringBuilder();
        if (duration < 480) {
            recommendations.append("• Try giving yourself a little more time for sleep.\n");
        } else if (duration > 540) {
            recommendations.append("• Keep track of whether this amount of sleep leaves you feeling rested.\n");
        }
        if (latency > 30) {
            recommendations.append("• Consider a calm wind-down routine and less bright screen light before bed.\n");
        }
        if (awakenings >= 2) {
            recommendations.append("• Notice whether noise, light, room temperature, or late caffeine affects your night.\n");
        }
        if (refreshed <= 2) {
            recommendations.append("• Keep a regular sleep and wake time for a few days and note how you feel.\n");
        }
        // הקשר סביבתי שנשמר במסך הסביבה. אלו דיווחים ידניים, לא קריאות מחיישן.
        android.content.SharedPreferences room = getSharedPreferences(SessionManager.userScoped(this, "bettersleep_environment"), MODE_PRIVATE);
        if (room.contains("temperature")) {
            int temperature = room.getInt("temperature", 1);
            int light = room.getInt("light", 0);
            int noise = room.getInt("noise", 0);
            int screen = room.getInt("screen", 0);
            int caffeine = room.getInt("caffeine", 0);
            if (temperature >= 2 && temperature <= 3) recommendations.append("• Your room was reported as warm/hot. Try a cooler, comfortable room if possible.\n");
            if (light == 2) recommendations.append("• You reported bright light in the room. Consider reducing light exposure during sleep.\n");
            if (noise >= 1 && noise <= 2) recommendations.append("• You reported overnight noise. Notice whether quieter surroundings change how rested you feel.\n");
            if (screen == 2) recommendations.append("• You reported bright screen use just before bed. Try a calmer wind-down and compare future nights.\n");
            if (caffeine == 1 || caffeine == 2) recommendations.append("• You reported caffeine within six hours of bedtime. Track its timing and how you feel the next morning.\n");
        }
        if (recommendations.length() == 0) {
            recommendations.append("• Keep your routine consistent and continue tracking how you feel.");
        }
        recommendations.append("\nThe score uses your self-reported sleep duration (40%), time to fall asleep (20%), awakenings (20%) and refreshed feeling (20%). Room context informs suggestions but is not yet part of the numeric score.\n\nEducational estimate only — not a medical measurement.");
        return recommendations.toString();
    }
}
