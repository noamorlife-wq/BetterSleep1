package com.bettersleep.app.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bettersleep.app.database.entity.UserProfileEntity;

@Dao
public interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE user_id = :userId LIMIT 1")
    UserProfileEntity getProfile(long userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(UserProfileEntity profile);
}
