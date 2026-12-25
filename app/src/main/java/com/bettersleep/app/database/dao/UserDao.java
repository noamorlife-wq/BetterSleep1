package com.bettersleep.app.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bettersleep.app.database.entity.UserEntity;

@Dao
public interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity findByEmail(String email);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(UserEntity user);
}
