package com.bettersleep.app.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Derived score calculation separated from raw sleep records with algorithm & age metadata. */
@Entity(
        tableName = "sleep_score_snapshots",
        foreignKeys = @ForeignKey(
                entity = SleepSessionEntity.class,
                parentColumns = "_id",
                childColumns = "session_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = @Index(value = {"session_id"})
)
public class ScoreSnapshotEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "session_id")
    public long sessionId;

    @NonNull
    @ColumnInfo(name = "algorithm_version")
    public String algorithmVersion = "v2_age_aware_heuristic";

    @NonNull
    @ColumnInfo(name = "age_band")
    public String ageBand = "ADULT_26_64";

    @ColumnInfo(name = "duration_subscore")
    public int durationSubscore;

    @ColumnInfo(name = "latency_subscore")
    public int latencySubscore;

    @ColumnInfo(name = "awakenings_subscore")
    public int awakeningsSubscore;

    @ColumnInfo(name = "refresh_subscore")
    public int refreshSubscore;

    @ColumnInfo(name = "total_score")
    public int totalScore;

    @ColumnInfo(name = "is_estimated")
    public boolean isEstimated;

    @ColumnInfo(name = "computed_at")
    public long computedAt;
}
