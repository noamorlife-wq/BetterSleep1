package com.bettersleep.app;

import android.os.Bundle;
import android.widget.TextView;
import com.bettersleep.app.data.SleepHistoryStore;
import java.util.List;

/** A simple personal comparison; it avoids claiming that two nights establish a medical trend. */
public class InsightsActivity extends BaseAuthActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_insights);
        List<SleepSession> sessions = SleepHistoryStore.loadSessions(this);
        String message;
        if (sessions.size() < 2) {
            message = "Complete at least two check-ins to begin comparing your own nights. For now, focus on one consistent habit rather than chasing a perfect score.";
        } else {
            int latest = sessions.get(0).getSleepScore();
            int previous = sessions.get(1).getSleepScore();
            if (latest > previous) {
                message = "Your latest " + (sessions.get(0).isEstimatedScore() ? "estimated watch-based score" : "sleep score") + " is up by " + (latest - previous)
                        + " points compared with the previous entry. Look at what changed; one night alone is not a trend.";
            } else if (latest < previous) {
                message = "Your latest " + (sessions.get(0).isEstimatedScore() ? "estimated watch-based score" : "sleep score") + " is down by " + (previous - latest)
                        + " points compared with the previous entry. Check your notes and room context before drawing conclusions.";
            } else {
                message = "Your last two self-reported scores are the same. More entries will help you notice patterns.";
            }
        }
        if (sessions.size() >= 2 && sessions.get(0).isFromHealthConnect() != sessions.get(1).isFromHealthConnect()) {
            message += "\n\nNote: these two entries come from different sources (self-reported vs. Health Connect estimate), so the scores are not directly comparable.";
        }
        ((TextView) findViewById(R.id.personalInsightText)).setText(message);
    }
}
