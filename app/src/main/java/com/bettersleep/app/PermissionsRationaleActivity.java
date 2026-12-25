package com.bettersleep.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.bettersleep.app.ui.ThemePreferences;
import com.bettersleep.app.ui.UiChrome;

/** Warm Liquid Glass privacy rationale shown from Health Connect's permission screen. */
public class PermissionsRationaleActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle state) {
        ThemePreferences.applySaved(this);
        super.onCreate(state);
        UiChrome.enableEdgeToEdge(this);
        setContentView(R.layout.activity_permissions_rationale);
        UiChrome.applySystemBarPadding(findViewById(R.id.rationaleScroll), true, true, 0);
        findViewById(R.id.rationaleCloseButton).setOnClickListener(v -> finish());
    }
}
