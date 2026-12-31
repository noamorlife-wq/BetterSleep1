package com.bettersleep.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.data.UserRepository;
import com.bettersleep.app.ui.ThemePreferences;
import com.bettersleep.app.ui.UiChrome;
import com.bettersleep.app.utils.InputValidator;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Local-only registration; passwords are salted and hashed before SQLite storage. */
public class RegisterActivity extends AppCompatActivity {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private EditText nameField, emailField, passwordField, confirmField;
    private android.widget.TextView registerErrorBanner, nameErrorText, emailErrorText, passwordErrorText, confirmErrorText;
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
        registerErrorBanner = findViewById(R.id.registerErrorBanner);
        nameErrorText = findViewById(R.id.nameErrorText);
        emailErrorText = findViewById(R.id.emailErrorText);
        passwordErrorText = findViewById(R.id.passwordErrorText);
        confirmErrorText = findViewById(R.id.confirmErrorText);

        createButton = findViewById(R.id.createButton);
        createButton.setOnClickListener(v -> register());
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.registerTopBack).setOnClickListener(v -> finish());
    }

    private void register() {
        registerErrorBanner.setVisibility(android.view.View.GONE);
        nameErrorText.setVisibility(android.view.View.GONE);
        emailErrorText.setVisibility(android.view.View.GONE);
        passwordErrorText.setVisibility(android.view.View.GONE);
        confirmErrorText.setVisibility(android.view.View.GONE);

        final String name = nameField.getText() == null ? "" : nameField.getText().toString().trim();
        final String email = emailField.getText() == null ? "" : emailField.getText().toString().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText().toString();
        String confirm = confirmField.getText() == null ? "" : confirmField.getText().toString();

        if (name.isEmpty()) {
            nameErrorText.setText(R.string.error_name_empty);
            nameErrorText.setVisibility(android.view.View.VISIBLE);
            nameField.setError(getString(R.string.error_name_empty));
            nameField.requestFocus();
            return;
        }
        if (!InputValidator.isValidFullName(name)) {
            nameErrorText.setText(R.string.error_name_invalid);
            nameErrorText.setVisibility(android.view.View.VISIBLE);
            nameField.setError(getString(R.string.error_name_invalid));
            nameField.requestFocus();
            return;
        }
        if (!InputValidator.isValidEmail(email)) {
            emailErrorText.setText(R.string.error_email_invalid);
            emailErrorText.setVisibility(android.view.View.VISIBLE);
            emailField.setError(getString(R.string.error_email_invalid));
            emailField.requestFocus();
            return;
        }
        if (!InputValidator.isValidRegistrationPassword(password)) {
            passwordErrorText.setText(R.string.error_password_requirements);
            passwordErrorText.setVisibility(android.view.View.VISIBLE);
            passwordField.setError(getString(R.string.error_password_requirements));
            passwordField.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            confirmErrorText.setText(R.string.error_password_mismatch);
            confirmErrorText.setVisibility(android.view.View.VISIBLE);
            confirmField.setError(getString(R.string.error_password_mismatch));
            confirmField.requestFocus();
            return;
        }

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
                    registerErrorBanner.setText(R.string.error_email_taken);
                    registerErrorBanner.setVisibility(android.view.View.VISIBLE);
                    emailErrorText.setText(R.string.error_email_taken);
                    emailErrorText.setVisibility(android.view.View.VISIBLE);
                    emailField.setError(getString(R.string.error_email_taken));
                    emailField.requestFocus();
                } else if (error || id <= 0) {
                    registerErrorBanner.setText(R.string.error_register_failed);
                    registerErrorBanner.setVisibility(android.view.View.VISIBLE);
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
