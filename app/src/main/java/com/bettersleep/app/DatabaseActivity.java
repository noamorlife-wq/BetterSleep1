package com.bettersleep.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.ui.DatabaseRecordAdapter;
import com.bettersleep.app.ui.UiChrome;
import com.bettersleep.app.utils.AppExecutors;

import java.util.List;
import java.util.Locale;

/** Read-only Warm Liquid Glass inspection of local Room records (off-main-thread queries). */
public class DatabaseActivity extends BaseAuthActivity {
    private TextView summary;
    private ListView records;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_database);

        UiChrome.applySystemBarPadding(findViewById(R.id.databaseRoot), true, true, 12);

        summary = findViewById(R.id.databaseSummary);
        records = findViewById(R.id.databaseRecords);
        emptyText = findViewById(R.id.databaseEmptyText);

        findViewById(R.id.clearDatabaseButton).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete all sleep records?")
                .setMessage("This permanently removes the saved check-ins from this device.")
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .setPositiveButton("Delete", (d, w) -> AppExecutors.diskIO().execute(() -> {
                    SleepHistoryStore.deleteAll(getApplicationContext());
                    AppExecutors.mainThread().execute(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        Toast.makeText(this, "Local records deleted", Toast.LENGTH_SHORT).show();
                        refresh();
                    });
                })).show());
        findViewById(R.id.databaseBackButton).setOnClickListener(v -> finish());
        findViewById(R.id.databaseTopBack).setOnClickListener(v -> finish());
        refresh();
    }

    private void refresh() {
        AppExecutors.diskIO().execute(() -> {
            List<SleepSession> sessions = SleepHistoryStore.loadSessions(getApplicationContext());
            AppExecutors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) return;
                summary.setText(String.format(Locale.getDefault(),
                        "Database: bettersleep.db (Room v5)\nTable: sleep_sessions  ·  Saved records: %d", sessions.size()));
                if (sessions.isEmpty()) {
                    records.setVisibility(View.GONE);
                    emptyText.setVisibility(View.VISIBLE);
                } else {
                    emptyText.setVisibility(View.GONE);
                    records.setVisibility(View.VISIBLE);
                    records.setAdapter(new DatabaseRecordAdapter(this, sessions));
                }
            });
        });
    }
}
