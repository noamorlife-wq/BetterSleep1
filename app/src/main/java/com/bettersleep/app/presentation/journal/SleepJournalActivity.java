package com.bettersleep.app.presentation.journal;

import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.bettersleep.app.BaseAuthActivity;
import com.bettersleep.app.R;
import com.bettersleep.app.data.JournalRepository;
import com.bettersleep.app.database.entity.SleepJournalEntity;
import com.bettersleep.app.ui.GlassCardLayout;
import com.bettersleep.app.ui.GlassOptionPicker;
import com.bettersleep.app.ui.UiChrome;
import com.bettersleep.app.utils.AppExecutors;
import com.bettersleep.app.utils.DateTimeUtils;

import java.util.List;

/** Optional local sleep reflection journal backed by Room `sleep_journal_entries`. */
public class SleepJournalActivity extends BaseAuthActivity {
    private final String[] moods = {"Calm", "Rested", "Neutral", "Tired", "Restless"};
    private GlassOptionPicker moodPicker;
    private EditText noteInput;
    private LinearLayout historyBox;
    private JournalRepository repo;
    private String todayIso;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_sleep_journal);

        UiChrome.applySystemBarPadding(findViewById(R.id.journalScroll), true, true, 16);
        UiChrome.animateEntrance(findViewById(R.id.journalContent));
        findViewById(R.id.journalBackButton).setOnClickListener(v -> finish());

        repo = new JournalRepository(this);
        todayIso = DateTimeUtils.todayIsoLocalDate();
        ((TextView) findViewById(R.id.journalDateEyebrow)).setText(todayIso);

        moodPicker = findViewById(R.id.journalMoodPicker);
        noteInput = findViewById(R.id.journalNoteInput);
        historyBox = findViewById(R.id.journalHistoryContainer);

        moodPicker.setOptions(moods, 2, null);
        findViewById(R.id.saveJournalButton).setOnClickListener(v -> saveEntry());
        loadEntries();
    }

    private void loadEntries() {
        AppExecutors.diskIO().execute(() -> {
            SleepJournalEntity today = repo.getByDateBlocking(getApplicationContext(), todayIso);
            List<SleepJournalEntity> recent = repo.getRecentBlocking(getApplicationContext(), 14);
            AppExecutors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (today != null) {
                    noteInput.setText(today.noteText);
                    for (int i = 0; i < moods.length; i++) {
                        if (moods[i].equals(today.moodTag)) {
                            moodPicker.setSelectedIndex(i, false);
                            break;
                        }
                    }
                }
                renderRecent(recent);
            });
        });
    }

    private void saveEntry() {
        SleepJournalEntity entry = new SleepJournalEntity();
        entry.localDate = todayIso;
        entry.moodTag = moods[moodPicker.getSelectedIndex()];
        entry.noteText = noteInput.getText() == null ? "" : noteInput.getText().toString();
        entry.createdAt = System.currentTimeMillis();

        AppExecutors.diskIO().execute(() -> {
            repo.saveBlocking(getApplicationContext(), entry);
            List<SleepJournalEntity> recent = repo.getRecentBlocking(getApplicationContext(), 14);
            AppExecutors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(this, "Journal entry saved locally", Toast.LENGTH_SHORT).show();
                renderRecent(recent);
            });
        });
    }

    private void renderRecent(List<SleepJournalEntity> entries) {
        historyBox.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        int pad = Math.round(14 * d);
        int gap = Math.round(10 * d);
        Typeface strong = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_600);
        Typeface reg = ResourcesCompat.getFont(this, R.font.manrope_400);

        if (entries.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No journal reflections yet. Add a quick note anytime.");
            empty.setTextColor(ContextCompat.getColor(this, R.color.ink_tertiary));
            historyBox.addView(empty);
            return;
        }
        for (SleepJournalEntity e : entries) {
            GlassCardLayout card = new GlassCardLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(pad, pad, pad, pad);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = gap;
            card.setLayoutParams(lp);

            TextView header = new TextView(this);
            header.setText(e.localDate + "  ·  " + (e.moodTag != null ? e.moodTag : "Note"));
            header.setTextSize(14f);
            header.setTextColor(ContextCompat.getColor(this, R.color.accent_primary));
            if (strong != null) header.setTypeface(strong);
            card.addView(header);

            if (!e.noteText.isEmpty()) {
                TextView body = new TextView(this);
                body.setText(e.noteText);
                body.setTextSize(13.5f);
                body.setPadding(0, Math.round(4 * d), 0, 0);
                body.setTextColor(ContextCompat.getColor(this, R.color.ink_primary));
                if (reg != null) body.setTypeface(reg);
                card.addView(body);
            }
            historyBox.addView(card);
        }
    }
}
