package com.bettersleep.app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.bettersleep.app.data.SleepHistoryStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Read-only inspection of the app's local SQLite records, plus an explicit clear action. */
public class DatabaseActivity extends BaseAuthActivity {
    private TextView summary;
    private ListView records;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_database);
        summary = findViewById(R.id.databaseSummary);
        records = findViewById(R.id.databaseRecords);
        findViewById(R.id.clearDatabaseButton).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete all sleep records?")
                .setMessage("This permanently removes the saved check-ins from this device.")
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .setPositiveButton("Delete", (d, w) -> {
                    SleepHistoryStore.deleteAll(this);
                    Toast.makeText(this, "Local records deleted", Toast.LENGTH_SHORT).show();
                    refresh();
                }).show());
        findViewById(R.id.databaseBackButton).setOnClickListener(v -> finish());
        refresh();
    }
    private void refresh() {
        List<SleepSession> sessions = SleepHistoryStore.loadSessions(this);
        summary.setText(String.format(Locale.getDefault(), "Database: bettersleep.db\nTable: sleep_sessions\nSaved records: %d", sessions.size()));
        List<String> lines = new ArrayList<>();
        for (SleepSession s : sessions) lines.add(String.format(Locale.getDefault(),
                "%s\nsource=%s | score=%d | duration=%d min | latency=%d min | awakenings=%d | refreshed=%s",
                s.getDate(), s.isFromHealthConnect() ? "health_connect" : "manual", s.getSleepScore(), s.getDurationMinutes(), s.getLatencyMinutes(), s.getAwakenings(), s.isEstimatedScore() ? "estimated" : s.getRefreshRating() + "/5"));
        if (lines.isEmpty()) lines.add("No records yet. Complete a sleep check-in to create the first SQLite row.");
        records.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lines));
    }
}
