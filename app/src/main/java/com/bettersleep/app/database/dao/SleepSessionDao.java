package com.bettersleep.app.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.bettersleep.app.database.entity.ScoreSnapshotEntity;
import com.bettersleep.app.database.entity.SleepSessionEntity;
import com.bettersleep.app.database.entity.SleepStageEntity;

import java.util.List;

@Dao
public interface SleepSessionDao {
    @Query("SELECT * FROM sleep_sessions WHERE user_id = :userId ORDER BY COALESCE(end_time_millis, 0) DESC, _id DESC LIMIT :limit")
    List<SleepSessionEntity> getSessionsForUser(long userId, int limit);

    @Query("SELECT * FROM sleep_sessions WHERE _id = :id LIMIT 1")
    SleepSessionEntity getById(long id);

    @Query("SELECT * FROM sleep_sessions WHERE user_id = :userId AND source_id = :sourceId LIMIT 1")
    SleepSessionEntity findBySourceId(long userId, String sourceId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SleepSessionEntity entity);

    @Update
    int update(SleepSessionEntity entity);

    @Query("DELETE FROM sleep_sessions WHERE user_id = :userId AND source = 'health_connect'")
    int deleteHealthConnectForUser(long userId);

    @Query("DELETE FROM sleep_sessions WHERE user_id = :userId")
    void deleteAllForUser(long userId);

    @Query("DELETE FROM sleep_sessions WHERE _id IN (SELECT _id FROM sleep_sessions WHERE user_id = :userId ORDER BY COALESCE(end_time_millis, 0) DESC, _id DESC LIMIT -1 OFFSET :keep)")
    void pruneUserRows(long userId, int keep);

    // Stage intervals
    @Query("DELETE FROM sleep_stages WHERE session_id = :sessionId")
    void deleteStagesForSession(long sessionId);

    @Insert
    void insertStages(List<SleepStageEntity> stages);

    @Query("SELECT * FROM sleep_stages WHERE session_id = :sessionId ORDER BY start_time_millis ASC")
    List<SleepStageEntity> getStagesForSession(long sessionId);

    // Score snapshots
    @Insert
    long insertSnapshot(ScoreSnapshotEntity snapshot);

    @Query("SELECT * FROM sleep_score_snapshots WHERE session_id = :sessionId ORDER BY computed_at DESC LIMIT 1")
    ScoreSnapshotEntity getLatestSnapshot(long sessionId);
}
