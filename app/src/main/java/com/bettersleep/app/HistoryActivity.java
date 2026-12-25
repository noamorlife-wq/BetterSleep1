package com.bettersleep.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CalendarView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bettersleep.app.analytics.ConsistencyCalculator;
import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.presentation.history.SessionDetailActivity;
import com.bettersleep.app.ui.LiquidBottomNav;
import com.bettersleep.app.ui.SleepSessionAdapter;
import com.bettersleep.app.ui.SleepTrendChartView;
import com.bettersleep.app.ui.UiChrome;
import com.bettersleep.app.utils.AppExecutors;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Sleep history, score curve, consistency summary, calendar filtering & clickable detail timelines. */
public class HistoryActivity extends BaseAuthActivity {
    private List<SleepSession> allSessions = new ArrayList<>();
    private LinearLayout cardsContainer;
    private View emptyCard;
    private TextView emptyText;
    private TextView listHeader;
    private TextView clearFilterChip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_history);

        UiChrome.applySystemBarPadding(findViewById(R.id.historyScroll), true, true, 92);
        LiquidBottomNav.attach(this, findViewById(R.id.liquidBottomNav), LiquidBottomNav.Tab.HISTORY);
        UiChrome.animateEntrance(findViewById(R.id.historyContent));

        cardsContainer = findViewById(R.id.historyCardsContainer);
        emptyCard = findViewById(R.id.emptyHistoryCard);
        emptyText = findViewById(R.id.emptyHistoryText);
        listHeader = findViewById(R.id.historyListHeader);
        clearFilterChip = findViewById(R.id.clearDateFilterChip);
        CalendarView historyCalendar = findViewById(R.id.historyCalendar);

        clearFilterChip.setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            clearFilterChip.setVisibility(View.GONE);
            listHeader.setText("All saved nights");
            renderSessions(allSessions, false);
        });

        historyCalendar.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            List<SleepSession> filtered = new ArrayList<>();
            for (SleepSession session : allSessions) {
                if (matchesDate(session, year, month, dayOfMonth)) filtered.add(session);
            }
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dayOfMonth);
            String label = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.getTime());
            listHeader.setText("Entries on " + label);
            clearFilterChip.setVisibility(View.VISIBLE);
            renderSessions(filtered, true);
        });

        findViewById(R.id.newSessionButton).setOnClickListener(view -> {
            UiChrome.hapticTap(view);
            startActivity(new Intent(this, QuestionnaireActivity.class));
        });
        findViewById(R.id.homeButton).setOnClickListener(view ->
                UiChrome.navigateSmooth(this, HomeActivity.class));

        loadAndBind();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (findViewById(R.id.historyCardsContainer) != null) loadAndBind();
    }

    private void loadAndBind() {
        AppExecutors.diskIO().execute(() -> {
            List<SleepSession> loaded = SleepHistoryStore.loadSessions(getApplicationContext());
            ConsistencyCalculator.ConsistencyResult consistency = ConsistencyCalculator.compute(loaded);
            AppExecutors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) return;
                allSessions = loaded;
                ((SleepTrendChartView) findViewById(R.id.historyTrendChart)).setSessions(allSessions);

                TextView kpiCount = findViewById(R.id.historyKpiCount);
                TextView kpiAvg = findViewById(R.id.historyKpiAvg);
                TextView kpiBest = findViewById(R.id.historyKpiBest);
                TextView summary = findViewById(R.id.historySummary);

                if (!allSessions.isEmpty()) {
                    int total = 0, best = 0;
                    for (SleepSession s : allSessions) {
                        total += s.getSleepScore();
                        best = Math.max(best, s.getSleepScore());
                    }
                    int avg = total / allSessions.size();
                    kpiCount.setText(String.valueOf(allSessions.size()));
                    kpiAvg.setText(avg + "/100");
                    kpiBest.setText(best + "/100");
                    summary.setText(consistency.summary + "  ·  Tap any night for full breakdown & stages.");
                } else {
                    kpiCount.setText("0");
                    kpiAvg.setText("—");
                    kpiBest.setText("—");
                    summary.setText("Your trend will appear here after a few check-ins.");
                }

                clearFilterChip.setVisibility(View.GONE);
                listHeader.setText("All saved nights");
                renderSessions(allSessions, false);
            });
        });
    }

    private void renderSessions(List<SleepSession> list, boolean isFiltered) {
        cardsContainer.removeAllViews();
        if (list.isEmpty()) {
            emptyCard.setVisibility(View.VISIBLE);
            emptyText.setText(isFiltered
                    ? "No saved sleep entry for this date. Tap Show all or pick another day."
                    : "No sleep entries yet. Complete your first check-in to start your history.");
            cardsContainer.setVisibility(View.GONE);
        } else {
            emptyCard.setVisibility(View.GONE);
            cardsContainer.setVisibility(View.VISIBLE);
            SleepSessionAdapter adapter = new SleepSessionAdapter(this, list);
            for (int i = 0; i < adapter.getCount(); i++) {
                SleepSession s = list.get(i);
                View card = adapter.getView(i, null, cardsContainer);
                card.setClickable(true);
                card.setOnClickListener(v -> {
                    UiChrome.hapticTap(v);
                    Intent intent = new Intent(this, SessionDetailActivity.class);
                    intent.putExtra(SessionDetailActivity.EXTRA_SESSION_ID, s.getId());
                    intent.putExtra(SessionDetailActivity.EXTRA_DATE, s.getDate());
                    intent.putExtra(SessionDetailActivity.EXTRA_SCORE, s.getSleepScore());
                    intent.putExtra(SessionDetailActivity.EXTRA_DURATION, s.getDurationMinutes());
                    intent.putExtra(SessionDetailActivity.EXTRA_LATENCY, s.getLatencyMinutes());
                    intent.putExtra(SessionDetailActivity.EXTRA_AWAKENINGS, s.getAwakenings());
                    intent.putExtra(SessionDetailActivity.EXTRA_REFRESH, s.getRefreshRating());
                    intent.putExtra(SessionDetailActivity.EXTRA_ORIGIN, s.getDataOrigin().label);
                    intent.putExtra(SessionDetailActivity.EXTRA_EFFICIENCY,
                            s.getEfficiencyPercent() != null ? s.getEfficiencyPercent() : -1);
                    intent.putExtra(SessionDetailActivity.EXTRA_SOURCE_PKG, s.getSourcePackage());
                    startActivity(intent);
                });
                cardsContainer.addView(card);
            }
        }
    }

    private boolean matchesDate(SleepSession session, int year, int month, int day) {
        try {
            Date date;
            if (session.getEndMillis() != null) {
                date = new Date(session.getEndMillis());
            } else {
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
