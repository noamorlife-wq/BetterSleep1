package com.bettersleep.app.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Preserves individual estimated sleep stage intervals (AWAKE/LIGHT/DEEP/REM/SLEEPING). */
@Entity(
        tableName = "sleep_stages",
        foreignKeys = @ForeignKey(
                entity = SleepSessionEntity.class,
                parentColumns = "_id",
                childColumns = "session_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = @Index(value = {"session_id", "start_time_millis"})
)
public class SleepStageEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "session_id")
    public long sessionId;

    @NonNull
    @ColumnInfo(name = "stage_type")
    public String stageType = "UNKNOWN";

    @ColumnInfo(name = "start_time_millis")
    public long startTimeMillis;

    @ColumnInfo(name = "end_time_millis")
    public long endTimeMillis;

    @ColumnInfo(name = "is_estimated", defaultValue = "1")
    public boolean isEstimated = true;
}
