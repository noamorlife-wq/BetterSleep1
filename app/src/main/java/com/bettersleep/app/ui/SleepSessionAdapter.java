package com.bettersleep.app.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.bettersleep.app.R;
import com.bettersleep.app.SleepSession;

import java.util.List;
import java.util.Locale;

/** Frosted Liquid Glass card adapter for saved sleep sessions. */
public class SleepSessionAdapter extends BaseAdapter {
    private final Context context;
    private final List<SleepSession> sessions;
    private final LayoutInflater inflater;

    public SleepSessionAdapter(Context context, List<SleepSession> sessions) {
        this.context = context;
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
            row = inflater.inflate(R.layout.item_sleep_session, parent, false);
        }
        SleepSession session = sessions.get(position);
        View badge = row.findViewById(R.id.sessionScoreBadge);
        TextView scoreText = row.findViewById(R.id.sessionScoreText);
        TextView dateText = row.findViewById(R.id.sessionDateText);
        TextView metricsText = row.findViewById(R.id.sessionMetricsText);
        TextView sourcePill = row.findViewById(R.id.sessionSourcePill);

        int score = session.getSleepScore();
        scoreText.setText(String.valueOf(score));
        scoreText.setTextColor(UiChrome.scoreTintText(context, score));

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.RECTANGLE);
        badgeBg.setCornerRadius(16f * context.getResources().getDisplayMetrics().density);
        badgeBg.setColor(UiChrome.scoreTintBg(context, score));
        badgeBg.setStroke(Math.round(context.getResources().getDisplayMetrics().density),
                ContextCompat.getColor(context, R.color.glass_border));
        badge.setBackground(badgeBg);

        dateText.setText(session.getDate());
        double hours = session.getDurationMinutes() / 60.0;
        StringBuilder metrics = new StringBuilder(String.format(Locale.getDefault(), "%.1f hrs sleep", hours));
        if (session.getEfficiencyPercent() != null) {
            metrics.append("  ·  ").append(session.getEfficiencyPercent()).append("% efficiency");
        } else if (!session.isFromHealthConnect()) {
            metrics.append("  ·  ").append(session.getAwakenings() >= 4 ? "4+" : session.getAwakenings()).append(" wake-ups");
        }
        metricsText.setText(metrics.toString());

        boolean hc = session.isFromHealthConnect();
        sourcePill.setText(hc
                ? (session.isEstimatedScore() ? "Health Connect · estimated" : "Health Connect")
                : "Manual check-in");
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setShape(GradientDrawable.RECTANGLE);
        pillBg.setCornerRadius(999f);
        pillBg.setColor(ContextCompat.getColor(context, hc ? R.color.accent_primary_soft : R.color.accent_peach_soft));
        sourcePill.setBackground(pillBg);
        sourcePill.setTextColor(ContextCompat.getColor(context, hc ? R.color.accent_primary : R.color.ink_on_peach));
        return row;
    }
}
