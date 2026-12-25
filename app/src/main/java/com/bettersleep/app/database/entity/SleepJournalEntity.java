package com.bettersleep.app.database.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Nightly time-bound journal entry combining optional mood, notes, and room context. */
@Entity(
        tableName = "sleep_journal_entries",
        foreignKeys = @ForeignKey(
                entity = UserEntity.class,
                parentColumns = "id",
                childColumns = "user_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = @Index(value = {"user_id", "local_date"}, unique = true)
)
public class SleepJournalEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "user_id")
    public long userId;

    @NonNull
    @ColumnInfo(name = "local_date")
    public String localDate = "";

    @Nullable
    @ColumnInfo(name = "mood_tag")
    public String moodTag;

    @ColumnInfo(name = "energy_rating")
    public int energyRating = 3;

    @ColumnInfo(name = "temp_choice")
    public int tempChoice = 1;

    @ColumnInfo(name = "light_choice")
    public int lightChoice = 0;

    @ColumnInfo(name = "noise_choice")
    public int noiseChoice = 0;

    @ColumnInfo(name = "screen_choice")
    public int screenChoice = 0;

    @ColumnInfo(name = "caffeine_choice")
    public int caffeineChoice = 0;

    @NonNull
    @ColumnInfo(name = "note_text")
    public String noteText = "";

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
