package com.bettersleep.app.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

/** Personalized onboarding profile stored per local user. */
@Entity(
        tableName = "user_profiles",
        foreignKeys = @ForeignKey(
                entity = UserEntity.class,
                parentColumns = "id",
                childColumns = "user_id",
                onDelete = ForeignKey.CASCADE
        )
)
public class UserProfileEntity {
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    public long userId;

    @NonNull
    @ColumnInfo(name = "age_band")
    public String ageBand = "ADULT_26_64";

    @NonNull
    @ColumnInfo(name = "goals_csv")
    public String goalsCsv = "";

    @NonNull
    @ColumnInfo(name = "schedule_type")
    public String scheduleType = "REGULAR";

    @ColumnInfo(name = "weekday_bed_min")
    public int weekdayBedMin = 23 * 60;

    @ColumnInfo(name = "weekday_wake_min")
    public int weekdayWakeMin = 7 * 60;

    @ColumnInfo(name = "weekend_differs")
    public boolean weekendDiffers;

    @ColumnInfo(name = "weekend_bed_min")
    public int weekendBedMin = 24 * 60 - 1;

    @ColumnInfo(name = "weekend_wake_min")
    public int weekendWakeMin = 8 * 60 + 30;

    @NonNull
    @ColumnInfo(name = "consistency_self_rating")
    public String consistencySelfRating = "SOMEWHAT";

    @NonNull
    @ColumnInfo(name = "typical_duration_hours")
    public String typicalDurationHours = "7_TO_8";

    @ColumnInfo(name = "perceived_quality")
    public int perceivedQuality = 3;

    @NonNull
    @ColumnInfo(name = "morning_feeling")
    public String morningFeeling = "NEUTRAL";

    @NonNull
    @ColumnInfo(name = "awakenings_freq")
    public String awakeningsFreq = "SOMETIMES";

    @NonNull
    @ColumnInfo(name = "bedtime_habits_csv")
    public String bedtimeHabitsCsv = "";

    @NonNull
    @ColumnInfo(name = "evening_screen_habit")
    public String eveningScreenHabit = "MODERATE";

    @NonNull
    @ColumnInfo(name = "caffeine_habit")
    public String caffeineHabit = "SKIPPED";

    @NonNull
    @ColumnInfo(name = "activity_habit")
    public String activityHabit = "MODERATE";

    @NonNull
    @ColumnInfo(name = "room_prefs_csv")
    public String roomPrefsCsv = "";

    @NonNull
    @ColumnInfo(name = "learning_style")
    public String learningStyle = "SHORT_CARDS";

    @NonNull
    @ColumnInfo(name = "wearable_mode")
    public String wearableMode = "MANUAL";

    @ColumnInfo(name = "journaling_enabled")
    public boolean journalingEnabled;

    @ColumnInfo(name = "reminder_enabled")
    public boolean reminderEnabled;

    @ColumnInfo(name = "quiet_start_min")
    public int quietStartMin = 22 * 60;

    @ColumnInfo(name = "quiet_end_min")
    public int quietEndMin = 8 * 60;

    @ColumnInfo(name = "onboarding_completed_at")
    public long onboardingCompletedAt;
}
