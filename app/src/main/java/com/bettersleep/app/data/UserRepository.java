package com.bettersleep.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Local user account storage. Passwords are never stored as plain text. */
public final class UserRepository {
    private static final int SALT_BYTES = 16;
    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private final SleepDatabaseHelper helper;
    public UserRepository(Context context) { helper = new SleepDatabaseHelper(context.getApplicationContext()); }

    public boolean emailExists(String email) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(SleepDatabaseHelper.TABLE_USERS, new String[]{"id"}, "email = ?",
                new String[]{normalizeEmail(email)}, null, null, null, "1")) { return c.moveToFirst(); }
    }

    public long registerUser(String fullName, String email, char[] password) {
        byte[] saltBytes = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(saltBytes);
        String salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP);
        String hash = hashPassword(password, saltBytes);
        ContentValues values = new ContentValues();
        values.put("full_name", fullName.trim());
        values.put("email", normalizeEmail(email));
        values.put("password_hash", hash);
        values.put("salt", salt);
        values.put("created_at", System.currentTimeMillis());
        try {
            return helper.getWritableDatabase().insertOrThrow(SleepDatabaseHelper.TABLE_USERS, null, values);
        } catch (android.database.sqlite.SQLiteConstraintException duplicate) { return -1L; }
        finally { java.util.Arrays.fill(password, '\0'); }
    }

    public User loginUser(String email, char[] password) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(SleepDatabaseHelper.TABLE_USERS,
                new String[]{"id", "full_name", "password_hash", "salt"}, "email = ?",
                new String[]{normalizeEmail(email)}, null, null, null, "1")) {
            if (!c.moveToFirst()) return null;
            byte[] salt = Base64.decode(c.getString(3), Base64.NO_WRAP);
            String calculated = hashPassword(password, salt);
            byte[] expected = c.getString(2).getBytes(StandardCharsets.UTF_8);
            byte[] actual = calculated.getBytes(StandardCharsets.UTF_8);
            if (!MessageDigest.isEqual(expected, actual)) return null;
            return new User(c.getLong(0), c.getString(1));
        } finally { java.util.Arrays.fill(password, '\0'); }
    }

    private static String hashPassword(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } catch (Exception e) { throw new IllegalStateException("Password hashing is unavailable on this device", e); }
        finally { spec.clearPassword(); }
    }
    private static String normalizeEmail(String email) { return email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT); }
    public void close() { helper.close(); }

    public static final class User {
        public final long id; public final String fullName;
        User(long id, String fullName) { this.id = id; this.fullName = fullName; }
    }
}
