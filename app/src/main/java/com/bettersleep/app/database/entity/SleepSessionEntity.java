package com.bettersleep.app.database.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Room entity for `sleep_sessions`, preserving v4 columns and adding v5 provenance metadata. */
@Entity(
        tableName = "sleep_sessions",
        foreignKeys = @ForeignKey(
                entity = UserEntity.class,
                parentColumns = "id",
                childColumns = "user_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index(value = {"date_text", "user_id"}, unique = true),
                @Index(name = "idx_sleep_user_source_id", value = {"user_id", "source_id"}, unique = true),
                @Index(name = "idx_sleep_sessions_user_date", value = {"user_id", "_id"})
        }
)
public class SleepSessionEntity {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "_id")
    public long id;

    @NonNull
    @ColumnInfo(name = "date_text")
    public String dateText = "";

    @ColumnInfo(name = "duration_minutes")
    public int durationMinutes;

    @ColumnInfo(name = "latency_minutes", defaultValue = "0")
    public int latencyMinutes;

    @ColumnInfo(name = "awakenings", defaultValue = "0")
    public int awakenings;

    @ColumnInfo(name = "refresh_rating", defaultValue = "0")
    public int refreshRating;

    @ColumnInfo(name = "sleep_score", defaultValue = "0")
    public int sleepScore;

    @Nullable
    @ColumnInfo(name = "user_id")
    public Long userId;

    @NonNull
    @ColumnInfo(name = "source", defaultValue = "'manual'")
    public String source = "manual";

    @Nullable
    @ColumnInfo(name = "source_id")
    public String sourceId;

    @Nullable
    @ColumnInfo(name = "start_time_millis")
    public Long startTimeMillis;

    @Nullable
    @ColumnInfo(name = "end_time_millis")
    public Long endTimeMillis;

    @Nullable
    @ColumnInfo(name = "sleep_efficiency_percent")
    public Integer sleepEfficiencyPercent;

    // v5 additive provenance & metadata columns
    @NonNull
    @ColumnInfo(name = "data_origin", defaultValue = "'MANUAL_SELF_REPORT'")
    public String dataOrigin = "MANUAL_SELF_REPORT";

    @Nullable
    @ColumnInfo(name = "source_package")
    public String sourcePackage;

    @Nullable
    @ColumnInfo(name = "updated_at")
    public Long updatedAt;
}
