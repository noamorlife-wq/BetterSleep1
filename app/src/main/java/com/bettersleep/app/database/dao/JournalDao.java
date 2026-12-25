package com.bettersleep.app.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bettersleep.app.database.entity.SleepJournalEntity;

import java.util.List;

@Dao
public interface JournalDao {
    @Query("SELECT * FROM sleep_journal_entries WHERE user_id = :userId ORDER BY local_date DESC LIMIT :limit")
    List<SleepJournalEntity> getRecentEntries(long userId, int limit);

    @Query("SELECT * FROM sleep_journal_entries WHERE user_id = :userId AND local_date = :localDate LIMIT 1")
    SleepJournalEntity getByDate(long userId, String localDate);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long upsert(SleepJournalEntity entry);

    @Query("DELETE FROM sleep_journal_entries WHERE user_id = :userId")
    void deleteAllForUser(long userId);
}
