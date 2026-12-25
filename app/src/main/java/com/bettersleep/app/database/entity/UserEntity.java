package com.bettersleep.app.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Local user account entity matching legacy SQLite table `users`. */
@Entity(tableName = "users", indices = {
        @Index(value = {"email"}, unique = true)
})
public class UserEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "full_name")
    public String fullName = "";

    @NonNull
    @ColumnInfo(name = "email", collate = ColumnInfo.NOCASE)
    public String email = "";

    @NonNull
    @ColumnInfo(name = "password_hash")
    public String passwordHash = "";

    @NonNull
    @ColumnInfo(name = "salt")
    public String salt = "";

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
