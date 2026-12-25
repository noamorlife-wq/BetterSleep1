package com.bettersleep.app.data;

import android.content.Context;

import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.database.BetterSleepDatabase;
import com.bettersleep.app.database.entity.UserProfileEntity;
import com.bettersleep.app.domain.AgeBand;

/** Centralizes access to the user's onboarding profile and age-aware sleep goal. */
public final class ProfileRepository {
    private final BetterSleepDatabase db;

    public ProfileRepository(Context context) {
        this.db = BetterSleepDatabase.getInstance(context.getApplicationContext());
    }

    public UserProfileEntity getProfileBlocking(Context context) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return null;
        return db.userProfileDao().getProfile(userId);
    }

    public AgeBand getAgeBandBlocking(Context context) {
        UserProfileEntity profile = getProfileBlocking(context);
        return AgeBand.fromCode(profile != null ? profile.ageBand : null);
    }

    public void saveProfileBlocking(UserProfileEntity profile) {
        db.userProfileDao().upsert(profile);
    }
}
