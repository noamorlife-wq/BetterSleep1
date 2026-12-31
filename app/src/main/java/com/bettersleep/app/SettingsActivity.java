package com.bettersleep.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.health.connect.client.PermissionController;

import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.health.HealthConnectBridge;
import com.bettersleep.app.health.HealthConnectSync;
import com.bettersleep.app.ui.GlassOptionPicker;
import com.bettersleep.app.ui.LiquidBottomNav;
import com.bettersleep.app.ui.ThemePreferences;
import com.bettersleep.app.ui.UiChrome;
import com.bettersleep.app.utils.AppExecutors;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Warm Liquid Glass settings, appearance switcher, Health Connect, and local data controls. */
public class SettingsActivity extends BaseAuthActivity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private TextView status;
    private TextView healthBadge;
    private ActivityResultLauncher<Set<String>> permissionLauncher;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_settings);

        UiChrome.applySystemBarPadding(findViewById(R.id.settingsScroll), true, true, 92);
        LiquidBottomNav.attach(this, findViewById(R.id.liquidBottomNav), LiquidBottomNav.Tab.SETTINGS);
        UiChrome.animateEntrance(findViewById(R.id.settingsContent));

        status = findViewById(R.id.accountStatus);
        healthBadge = findViewById(R.id.healthBadge);

        String fullName = SessionManager.getFullName(this);
        TextView profileName = findViewById(R.id.profileNameText);
        TextView profileInitials = findViewById(R.id.profileInitials);
        if (fullName != null && !fullName.trim().isEmpty()) {
            profileName.setText(fullName.trim());
            String[] parts = fullName.trim().split("\\s+");
            String initials = parts.length >= 2
                    ? ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase()
                    : fullName.trim().substring(0, Math.min(2, fullName.trim().length())).toUpperCase();
            profileInitials.setText(initials);
        }

        // Appearance selector (System / Light / Dark)
        GlassOptionPicker themePicker = findViewById(R.id.themeModePicker);
        themePicker.setOptions(new String[]{"System", "Light glass", "Dark glass"},
                ThemePreferences.getMode(this), mode -> {
                    ThemePreferences.setMode(this, mode);
                });

        permissionLauncher = registerForActivityResult(
                PermissionController.createRequestPermissionResultContract(), granted -> {
                    HealthConnectSync.setPermissionSeen(this, true);
                    boolean approved = granted != null && granted.contains(HealthConnectBridge.readPermission());
                    HealthConnectSync.setConnected(this, approved);
                    if (approved) {
                        Toast.makeText(this, "Sleep access granted. Syncing recent sessions…", Toast.LENGTH_LONG).show();
                        syncNow();
                    } else {
                        Toast.makeText(this, "No problem — manual sleep check-ins still work.", Toast.LENGTH_LONG).show();
                        refreshStatus();
                    }
                });

        findViewById(R.id.connectHealthButton).setOnClickListener(v -> connectHealthConnect());
        findViewById(R.id.syncHealthButton).setOnClickListener(v -> syncNow());
        findViewById(R.id.disconnectHealthButton).setOnClickListener(v -> disconnectHealthConnect());
        findViewById(R.id.deleteHealthButton).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete imported sleep records?")
                .setMessage("This removes only Health Connect records already copied into BetterSleep for this local account. It does not delete anything from Health Connect.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> AppExecutors.diskIO().execute(() -> {
                    int deleted = SleepHistoryStore.deleteHealthConnectSessions(getApplicationContext());
                    AppExecutors.mainThread().execute(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        Toast.makeText(this, "Deleted " + deleted + " imported records.", Toast.LENGTH_LONG).show();
                    });
                })).show());
        findViewById(R.id.databaseButton).setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            startActivity(new Intent(this, DatabaseActivity.class));
        });
        findViewById(R.id.editProfileButton).setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            startActivity(new Intent(this, com.bettersleep.app.presentation.onboarding.OnboardingActivity.class));
        });
        findViewById(R.id.signOutButton).setOnClickListener(v -> {
            SessionManager.clear(this);
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
        refreshStatus();
    }

    @Override protected void onResume() { super.onResume(); refreshStatus(); }

    private void connectHealthConnect() {
        int sdkStatus = HealthConnectBridge.sdkStatus(this);
        if (sdkStatus != HealthConnectBridge.STATUS_AVAILABLE) {
            String message = sdkStatus == 2
                    ? "Health Connect needs to be installed or updated before BetterSleep can read sleep sessions."
                    : "Health Connect is not available on this device yet. You can continue using manual sleep check-ins.";
            new AlertDialog.Builder(this).setTitle("Health Connect unavailable").setMessage(message)
                    .setNegativeButton("Not now", null)
                    .setPositiveButton("Open Play Store", (d, w) -> openHealthConnectStore()).show();
            return;
        }
        new AlertDialog.Builder(this).setTitle("Connect Health Connect")
                .setMessage("BetterSleep will read sleep sessions from the last 30 days and save summaries locally for this account. Sleep data is not uploaded to a server. You can revoke access or delete imported records in Settings.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", (d, w) -> permissionLauncher.launch(Collections.singleton(HealthConnectBridge.readPermission())))
                .show();
    }

    private void openHealthConnectStore() {
        Intent market = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + HealthConnectBridge.PROVIDER_PACKAGE));
        try { startActivity(market); }
        catch (Exception ignored) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + HealthConnectBridge.PROVIDER_PACKAGE)));
        }
    }

    private void syncNow() {
        if (HealthConnectBridge.sdkStatus(this) != HealthConnectBridge.STATUS_AVAILABLE) {
            Toast.makeText(this, "Health Connect is not available. Manual check-ins remain available.", Toast.LENGTH_LONG).show();
            return;
        }
        status.setText("Checking permission and syncing recent sleep sessions…");
        HealthConnectSync.sync(this, (count, error) -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (error != null) {
                String message = error instanceof SecurityException
                        ? "Sleep access is not granted. Choose Connect Health Connect to review permissions."
                        : error.getMessage() == null ? "Could not sync right now." : error.getMessage();
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Sync complete. " + count + " sessions processed.", Toast.LENGTH_LONG).show();
            }
            refreshStatus();
        }));
    }

    private void disconnectHealthConnect() {
        new AlertDialog.Builder(this).setTitle("Disconnect Health Connect?")
                .setMessage("BetterSleep will revoke its Health Connect permissions. Imported records already saved locally will remain until you delete them separately.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Disconnect", (d, w) -> executor.execute(() -> {
                    try {
                        HealthConnectBridge.revokePermissionsBlocking(getApplicationContext());
                        HealthConnectSync.setConnected(this, false);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Health Connect disconnected.", Toast.LENGTH_LONG).show();
                            refreshStatus();
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(this, "Could not disconnect right now.", Toast.LENGTH_LONG).show());
                    }
                })).show();
    }

    private void refreshStatus() {
        int sdk = HealthConnectBridge.sdkStatus(this);
        String connection;
        if (sdk != HealthConnectBridge.STATUS_AVAILABLE) {
            connection = "Health Connect: unavailable or needs an update";
            healthBadge.setText("Unavailable");
        } else if (HealthConnectSync.isConnected(this)) {
            connection = "Health Connect: connected (rechecked before sync)";
            healthBadge.setText("Connected");
        } else {
            connection = "Health Connect: not connected";
            healthBadge.setText("Not connected");
        }
        status.setText("Storage: SQLite database on this device\n" + connection
                + "\nRoom sensors: manual demo values  ·  Cloud sync: off");
    }
}
