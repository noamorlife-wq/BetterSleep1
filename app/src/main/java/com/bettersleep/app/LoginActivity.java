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

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Local-only login screen. No credentials are sent over the network. */
public class LoginActivity extends AppCompatActivity {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private EditText emailField, passwordField;
    private Button loginButton;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (SessionManager.isLoggedIn(this)) { openHome(); return; }
        setContentView(R.layout.activity_login);
        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        loginButton = findViewById(R.id.loginButton);
        loginButton.setOnClickListener(v -> signIn());
        findViewById(R.id.registerLinkButton).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void signIn() {
        String email = emailField.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { emailField.setError(getString(R.string.error_email_invalid)); return; }
        if (passwordField.getText().length() == 0) { passwordField.setError(getString(R.string.error_password_empty)); return; }
        final char[] password = passwordField.getText().toString().toCharArray();
        final Context app = getApplicationContext();
        loginButton.setEnabled(false);
        // PBKDF2 is intentionally slow, so it runs off the UI thread.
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
                if (error) {
                    Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
                } else if (user == null) {
                    passwordField.setError(getString(R.string.error_credentials));
                    Toast.makeText(this, R.string.error_credentials, Toast.LENGTH_LONG).show();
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
        finish();
    }
}
