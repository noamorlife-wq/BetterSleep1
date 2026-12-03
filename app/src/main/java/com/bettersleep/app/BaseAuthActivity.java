package com.bettersleep.app;

import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.bettersleep.app.auth.SessionManager;

/**
 * Base class for every screen that needs a signed-in local account.
 * Call {@code if (redirectIfSignedOut()) return;} right after {@code super.onCreate(...)}.
 */
public abstract class BaseAuthActivity extends AppCompatActivity {
    /** Sends the user to the login screen when there is no active session. Returns true if it redirected. */
    protected boolean redirectIfSignedOut() {
        if (SessionManager.isLoggedIn(this)) return false;
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        return true;
    }
}
