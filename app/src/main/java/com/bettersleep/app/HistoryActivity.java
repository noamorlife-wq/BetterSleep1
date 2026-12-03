package com.bettersleep.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ListView;
import android.widget.TextView;


import com.bettersleep.app.data.SleepHistoryStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class HistoryActivity extends BaseAuthActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_history);

        ListView historyList = findViewById(R.id.historyList);
        TextView emptyHistoryText = findViewById(R.id.emptyHistoryText);
        TextView historySummary = findViewById(R.id.historySummary);
        CalendarView historyCalendar = findViewById(R.id.historyCalendar);
        Button newSessionButton = findViewById(R.id.newSessionButton);
        Button homeButton = findViewById(R.id.homeButton);

        List<SleepSession> sessions = SleepHistoryStore.loadSessions(this);
        List<String> rows = new ArrayList<>();
        ArrayAdapter<String> historyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows);
        historyList.setAdapter(historyAdapter);
        for (SleepSession session : sessions) rows.add(formatRow(session));
        historyAdapter.notifyDataSetChanged();

        // Calendar tap filters the saved sessions to the selected local date.
        historyCalendar.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            rows.clear();
            for (SleepSession session : sessions) {
                if (matchesDate(session, year, month, dayOfMonth)) rows.add(formatRow(session));
            }
            historyAdapter.notifyDataSetChanged();
            if (rows.isEmpty()) {
                emptyHistoryText.setVisibility(View.VISIBLE);
                emptyHistoryText.setText("No saved sleep entry for this date. Choose another day or add a check-in.");
                historyList.setVisibility(View.GONE);
            } else {
                emptyHistoryText.setVisibility(View.GONE);
                historyList.setVisibility(View.VISIBLE);
            }
        });

        if (!sessions.isEmpty()) {
            int total = 0, best = 0;
            for (SleepSession session : sessions) { total += session.getSleepScore(); best = Math.max(best, session.getSleepScore()); }
            historySummary.setText("" + sessions.size() + " entries  ·  average " + (total / sessions.size()) + "/100  ·  best " + best + "/100");
        } else {
            historySummary.setText("Your trend will appear here after a few check-ins.");
        }

        if (rows.isEmpty()) {
            emptyHistoryText.setVisibility(View.VISIBLE);
            historyList.setVisibility(View.GONE);
        } else {
            emptyHistoryText.setVisibility(View.GONE);
            historyList.setVisibility(View.VISIBLE);
            historyList.setAdapter(historyAdapter);
        }

        newSessionButton.setOnClickListener(view ->
                startActivity(new Intent(this, QuestionnaireActivity.class)));
        homeButton.setText("Back to dashboard");
        homeButton.setOnClickListener(view -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private String formatRow(SleepSession session) {
        String origin = session.isFromHealthConnect() ? "⌚ Health Connect" : "✎ Manual check-in";
        String scoreLabel = session.isEstimatedScore() ? "Estimated score (watch data)" : "Score";
        String efficiency = session.getEfficiencyPercent() == null ? "" : "  •  efficiency " + session.getEfficiencyPercent() + "%";
        return String.format(Locale.getDefault(), "%s\n%s\n%s: %d/100  •  %.1f hours of sleep%s",
                session.getDate(), origin, scoreLabel, session.getSleepScore(), session.getDurationMinutes() / 60.0, efficiency);
    }

    private boolean matchesDate(SleepSession session, int year, int month, int day) {
        try {
            Date date;
            if (session.getEndMillis() != null) {
                date = new Date(session.getEndMillis());
            } else {
                // Legacy rows saved before timestamps existed: fall back to the stored display text.
                date = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).parse(session.getDate());
            }
            if (date == null) return false;
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            return calendar.get(Calendar.YEAR) == year
                    && calendar.get(Calendar.MONTH) == month
                    && calendar.get(Calendar.DAY_OF_MONTH) == day;
        } catch (ParseException exception) {
            return false;
        }
    }
}
