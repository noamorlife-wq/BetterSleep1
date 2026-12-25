package com.bettersleep.app.data;

import android.content.Context;

import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.database.BetterSleepDatabase;
import com.bettersleep.app.database.entity.SleepJournalEntity;
import com.bettersleep.app.utils.InputValidator;

import java.util.ArrayList;
import java.util.List;

/** Repository for time-bound nightly journal notes, optional mood, and room context snapshots. */
public final class JournalRepository {
    private final BetterSleepDatabase db;

    public JournalRepository(Context context) {
        this.db = BetterSleepDatabase.getInstance(context.getApplicationContext());
    }

    public List<SleepJournalEntity> getRecentBlocking(Context context, int limit) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return new ArrayList<>();
        return db.journalDao().getRecentEntries(userId, limit);
    }

    public SleepJournalEntity getByDateBlocking(Context context, String isoLocalDate) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return null;
        return db.journalDao().getByDate(userId, isoLocalDate);
    }

    public long saveBlocking(Context context, SleepJournalEntity entry) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return -1L;
        entry.userId = userId;
        entry.noteText = InputValidator.sanitizeNote(entry.noteText);
        if (entry.createdAt <= 0) entry.createdAt = System.currentTimeMillis();
        return db.journalDao().upsert(entry);
    }
}
