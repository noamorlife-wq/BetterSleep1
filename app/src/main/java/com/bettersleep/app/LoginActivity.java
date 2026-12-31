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

/** Local-only login screen. No credentials are sent over the network. */
public class LoginActivity extends AppCompatActivity {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private EditText emailField, passwordField;
    private android.widget.TextView loginErrorBanner, emailErrorText, passwordErrorText;
    private Button loginButton;

    @Override protected void onCreate(Bundle state) {
        ThemePreferences.applySaved(this);
        super.onCreate(state);
        UiChrome.enableEdgeToEdge(this);
        if (SessionManager.isLoggedIn(this)) { openHome(); return; }
        setContentView(R.layout.activity_login);
        UiChrome.applySystemBarPadding(findViewById(R.id.loginScroll), true, true, 0);
        UiChrome.animateEntrance(findViewById(R.id.loginContent));

        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        loginErrorBanner = findViewById(R.id.loginErrorBanner);
        emailErrorText = findViewById(R.id.emailErrorText);
        passwordErrorText = findViewById(R.id.passwordErrorText);

        loginButton = findViewById(R.id.loginButton);
        loginButton.setOnClickListener(v -> signIn());
        findViewById(R.id.registerLinkButton).setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void signIn() {
        loginErrorBanner.setVisibility(android.view.View.GONE);
        emailErrorText.setVisibility(android.view.View.GONE);
        passwordErrorText.setVisibility(android.view.View.GONE);

        String email = emailField.getText() == null ? "" : emailField.getText().toString().trim();
        String pwdText = passwordField.getText() == null ? "" : passwordField.getText().toString();

        if (!InputValidator.isValidEmail(email)) {
            emailErrorText.setText(R.string.error_email_invalid);
            emailErrorText.setVisibility(android.view.View.VISIBLE);
            emailField.setError(getString(R.string.error_email_invalid));
            emailField.requestFocus();
            return;
        }
        if (!InputValidator.isValidLoginPassword(pwdText)) {
            passwordErrorText.setText(R.string.error_password_empty);
            passwordErrorText.setVisibility(android.view.View.VISIBLE);
            passwordField.setError(getString(R.string.error_password_empty));
            passwordField.requestFocus();
            return;
        }

        final char[] password = pwdText.toCharArray();
        final Context app = getApplicationContext();
        loginButton.setEnabled(false);
        loginButton.setAlpha(0.7f);

        EXECUTOR.execute(() -> {
            UserRepository.User found = null;
            boolean failed = false;
            UserRepository repo = new UserRepository(app);
            try {
                found = repo.loginUser(email, password);
            } catch (RuntimeException e) {
                failed = true;
            } finally {
                repo.close();
            }
            final UserRepository.User user = found;
            final boolean error = failed;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                loginButton.setEnabled(true);
                loginButton.setAlpha(1f);
                if (error) {
                    loginErrorBanner.setText(R.string.error_generic);
                    loginErrorBanner.setVisibility(android.view.View.VISIBLE);
                    Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
                } else if (user == null) {
                    loginErrorBanner.setText(R.string.error_credentials);
                    loginErrorBanner.setVisibility(android.view.View.VISIBLE);
                    passwordErrorText.setText(R.string.error_credentials);
                    passwordErrorText.setVisibility(android.view.View.VISIBLE);
                    passwordField.setError(getString(R.string.error_credentials));
                } else {
                    SessionManager.startSession(this, user.id, user.fullName);
                    openHome();
                }
            });
        });
    }

    private void openHome() {
        Intent i = new Intent(this, HomeActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
