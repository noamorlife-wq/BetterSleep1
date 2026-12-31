package com.bettersleep.app.data;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import android.util.Base64;

import com.bettersleep.app.database.BetterSleepDatabase;
import com.bettersleep.app.database.entity.UserEntity;
import com.bettersleep.app.utils.InputValidator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Locale;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Local user account repository backed by Room `UserDao`. Passwords are salted PBKDF2-HMAC-SHA256. */
public final class UserRepository {
    private static final int SALT_BYTES = 16;
    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private final BetterSleepDatabase db;

    public UserRepository(Context context) {
        this.db = BetterSleepDatabase.getInstance(context.getApplicationContext());
    }

    public boolean emailExists(String email) {
        if (!InputValidator.isValidEmail(email)) return false;
        return db.userDao().findByEmail(normalizeEmail(email)) != null;
    }

    public long registerUser(String fullName, String email, char[] password) {
        if (!InputValidator.isValidFullName(fullName)
                || !InputValidator.isValidEmail(email)
                || !InputValidator.isValidRegistrationPassword(new String(password))) {
            Arrays.fill(password, '\0');
            return -1L;
        }

        byte[] saltBytes = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(saltBytes);
        String salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP);
        String hash = hashPassword(password, saltBytes);
        UserEntity user = new UserEntity();
        user.fullName = fullName.trim();
        user.email = normalizeEmail(email);
        user.passwordHash = hash;
        user.salt = salt;
        user.createdAt = System.currentTimeMillis();
        try {
            return db.userDao().insert(user);
        } catch (SQLiteConstraintException duplicate) {
            return -1L;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public User loginUser(String email, char[] password) {
        if (!InputValidator.isValidEmail(email) || !InputValidator.isValidLoginPassword(new String(password))) {
            Arrays.fill(password, '\0');
            return null;
        }

        try {
            UserEntity entity = db.userDao().findByEmail(normalizeEmail(email));
            if (entity == null) return null;
            byte[] salt = Base64.decode(entity.salt, Base64.NO_WRAP);
            String calculated = hashPassword(password, salt);
            byte[] expected = entity.passwordHash.getBytes(StandardCharsets.UTF_8);
            byte[] actual = calculated.getBytes(StandardCharsets.UTF_8);
            if (!MessageDigest.isEqual(expected, actual)) return null;
            return new User(entity.id, entity.fullName);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static String hashPassword(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing is unavailable on this device", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public void close() {
        // Room manages a singleton connection pool; do not close here.
    }

    public static final class User {
        public final long id;
        public final String fullName;
        User(long id, String fullName) {
            this.id = id;
            this.fullName = fullName;
        }
    }
}
