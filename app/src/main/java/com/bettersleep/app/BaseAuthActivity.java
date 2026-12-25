package com.bettersleep.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.ui.ThemePreferences;
import com.bettersleep.app.ui.UiChrome;

/**
 * Base class for every screen that needs a signed-in local account.
 * Applies the saved appearance mode and edge-to-edge Warm Liquid Glass chrome.
 */
public abstract class BaseAuthActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemePreferences.applySaved(this);
        super.onCreate(savedInstanceState);
        UiChrome.enableEdgeToEdge(this);
    }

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
