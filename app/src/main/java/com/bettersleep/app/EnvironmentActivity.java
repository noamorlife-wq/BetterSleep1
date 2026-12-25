package com.bettersleep.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.ui.GlassOptionPicker;
import com.bettersleep.app.ui.UiChrome;

/** Saves self-reported room context using 1-tap Warm Liquid Glass chips. */
public class EnvironmentActivity extends BaseAuthActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_environment);

        UiChrome.applySystemBarPadding(findViewById(R.id.environmentScroll), true, true, 16);
        UiChrome.animateEntrance(findViewById(R.id.environmentContent));
        findViewById(R.id.envBackButton).setOnClickListener(v -> finish());

        SharedPreferences preferences = getSharedPreferences(
                SessionManager.userScoped(this, "bettersleep_environment"), MODE_PRIVATE);

        GlassOptionPicker temperature = findViewById(R.id.temperaturePicker);
        GlassOptionPicker light = findViewById(R.id.lightPicker);
        GlassOptionPicker noise = findViewById(R.id.noisePicker);
        GlassOptionPicker screen = findViewById(R.id.screenPicker);
        GlassOptionPicker caffeine = findViewById(R.id.caffeinePicker);

        temperature.setOptions(new String[]{
                "Cool (<18°C)", "Comfy (18–22°C)", "Warm (23–25°C)", "Hot (>25°C)", "Not sure"
        }, preferences.getInt("temperature", 1), null);

        light.setOptions(new String[]{
                "Very dark", "A little light", "Bright light", "Not sure"
        }, preferences.getInt("light", 0), null);

        noise.setOptions(new String[]{
                "Quiet", "Occasional", "Frequent", "Not sure"
        }, preferences.getInt("noise", 0), null);

        screen.setOptions(new String[]{
                "No screen", "Some screen", "Bright before bed"
        }, preferences.getInt("screen", 0), null);

        caffeine.setOptions(new String[]{
                "None late", "4–6h before", "Within 4h", "Not sure"
        }, preferences.getInt("caffeine", 0), null);

        findViewById(R.id.saveEnvironmentButton).setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            preferences.edit()
                    .putInt("temperature", temperature.getSelectedIndex())
                    .putInt("light", light.getSelectedIndex())
                    .putInt("noise", noise.getSelectedIndex())
                    .putInt("screen", screen.getSelectedIndex())
                    .putInt("caffeine", caffeine.getSelectedIndex())
                    .apply();
            Toast.makeText(this, "Room context saved on this device", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
