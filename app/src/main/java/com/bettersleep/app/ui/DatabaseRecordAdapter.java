package com.bettersleep.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.bettersleep.app.R;
import com.bettersleep.app.SleepSession;

import java.util.List;
import java.util.Locale;

/** Structured frosted card adapter for inspecting local SQLite sleep_sessions rows. */
public class DatabaseRecordAdapter extends BaseAdapter {
    private final List<SleepSession> sessions;
    private final LayoutInflater inflater;

    public DatabaseRecordAdapter(Context context, List<SleepSession> sessions) {
        this.sessions = sessions;
        this.inflater = LayoutInflater.from(context);
    }

    @Override public int getCount() { return sessions.size(); }
    @Override public SleepSession getItem(int position) { return sessions.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = inflater.inflate(R.layout.item_database_record, parent, false);
        }
        SleepSession s = sessions.get(position);
        ((TextView) row.findViewById(R.id.dbRowDate)).setText(s.getDate());
        ((TextView) row.findViewById(R.id.dbRowSource)).setText(s.isFromHealthConnect() ? "health_connect" : "manual");
        String refreshed = s.isEstimatedScore() ? "estimated" : (s.getRefreshRating() + "/5");
        String details = String.format(Locale.getDefault(),
                "score %d  ·  duration %d min  ·  latency %d min\nawakenings %d  ·  refreshed %s",
                s.getSleepScore(), s.getDurationMinutes(), s.getLatencyMinutes(), s.getAwakenings(), refreshed);
        ((TextView) row.findViewById(R.id.dbRowDetails)).setText(details);
        return row;
    }
}
