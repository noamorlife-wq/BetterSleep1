package com.bettersleep.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.health.HealthConnectBridge;
import com.bettersleep.app.health.HealthConnectSync;
import android.app.AlertDialog;
import java.util.List;

/** Main dashboard and entry point for the app's core features. */
public class HomeActivity extends BaseAuthActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_home);
        ((TextView) findViewById(R.id.greetingText)).setText("A gentler night starts here.");

        refreshLatestScore();

        findViewById(R.id.checkInButton).setOnClickListener(v ->
                startActivity(new Intent(this, QuestionnaireActivity.class)));
        findViewById(R.id.historyButton).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.roomButton).setOnClickListener(v ->
                startActivity(new Intent(this, EnvironmentActivity.class)));
        findViewById(R.id.insightsButton).setOnClickListener(v ->
                startActivity(new Intent(this, InsightsActivity.class)));
        findViewById(R.id.settingsButton).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
    }

    @Override protected void onResume() {
        super.onResume();
        if (!SessionManager.isLoggedIn(this) || HealthConnectBridge.sdkStatus(this) != HealthConnectBridge.STATUS_AVAILABLE) return;
        if (HealthConnectSync.isConnected(this)) {
            // Connected: refresh quietly in the background (upserts keep history order stable).
            HealthConnectSync.sync(this, (count, error) -> runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) refreshLatestScore();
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

    private void refreshLatestScore() {
        List<SleepSession> sessions = SleepHistoryStore.loadSessions(this);
        TextView latestScore = findViewById(R.id.latestScoreText);
        if (latestScore == null) return;
        if (sessions.isEmpty()) latestScore.setText("— / 100\nYour first check-in is waiting");
        else latestScore.setText(sessions.get(0).getSleepScore() + " / 100\n" +
                (sessions.get(0).isFromHealthConnect() ? "Estimated from Health Connect" : "Last self-reported night"));
    }
}
