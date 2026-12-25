package com.bettersleep.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.data.UserRepository;
import com.bettersleep.app.ui.ThemePreferences;
import com.bettersleep.app.ui.UiChrome;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Local-only registration; passwords are salted and hashed before SQLite storage. */
public class RegisterActivity extends AppCompatActivity {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private EditText nameField, emailField, passwordField, confirmField;
    private Button createButton;

    @Override protected void onCreate(Bundle state) {
        ThemePreferences.applySaved(this);
        super.onCreate(state);
        UiChrome.enableEdgeToEdge(this);
        setContentView(R.layout.activity_register);
        UiChrome.applySystemBarPadding(findViewById(R.id.registerScroll), true, true, 0);
        UiChrome.animateEntrance(findViewById(R.id.registerContent));

        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        confirmField = findViewById(R.id.confirmField);
        createButton = findViewById(R.id.createButton);
        createButton.setOnClickListener(v -> register());
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.registerTopBack).setOnClickListener(v -> finish());
    }

    private void register() {
        final String name = nameField.getText().toString().trim();
        final String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString();
        String confirm = confirmField.getText().toString();
        if (name.isEmpty()) { nameField.setError(getString(R.string.error_name_empty)); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { emailField.setError(getString(R.string.error_email_invalid)); return; }
        if (password.length() < 6) { passwordField.setError(getString(R.string.error_password_short)); return; }
        if (!password.equals(confirm)) { confirmField.setError(getString(R.string.error_password_mismatch)); return; }
        final char[] passwordChars = password.toCharArray();
        final Context app = getApplicationContext();
        createButton.setEnabled(false);
        createButton.setAlpha(0.7f);
        EXECUTOR.execute(() -> {
            long newId = -1L;
            boolean taken = false;
            boolean failed = false;
            UserRepository repo = new UserRepository(app);
            try {
                if (repo.emailExists(email)) taken = true;
                else newId = repo.registerUser(name, email, passwordChars);
            } catch (RuntimeException e) {
                failed = true;
            } finally {
                repo.close();
            }
            final long id = newId;
            final boolean emailTaken = taken;
            final boolean error = failed;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                createButton.setEnabled(true);
                createButton.setAlpha(1f);
                if (emailTaken) {
                    emailField.setError(getString(R.string.error_email_taken));
                } else if (error || id <= 0) {
                    Toast.makeText(this, R.string.error_register_failed, Toast.LENGTH_LONG).show();
                } else {
                    SessionManager.startSession(this, id, name);
                    Intent i = new Intent(this, HomeActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                }
            });
        });
    }
}
