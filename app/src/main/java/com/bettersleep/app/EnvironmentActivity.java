package com.bettersleep.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import com.bettersleep.app.auth.SessionManager;

/** Saves self-reported room context. These values are not readings from physical sensors. */
public class EnvironmentActivity extends BaseAuthActivity {
    private Spinner temperature;
    private Spinner light;
    private Spinner noise;
    private Spinner screen;
    private Spinner caffeine;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_environment);
        temperature = setup(R.id.temperatureSpinner, new String[]{
                "Cool (under 18°C)", "Comfortable (18–22°C)", "Warm (23–25°C)", "Hot (over 25°C)", "Not sure"});
        light = setup(R.id.lightSpinner, new String[]{"Very dark", "A little light", "Bright / street light", "Not sure"});
        noise = setup(R.id.noiseSpinner, new String[]{"Quiet", "Occasional noise", "Frequent noise", "Not sure"});
        screen = setup(R.id.screenSpinner, new String[]{"No screen in last hour", "Some screen use", "Bright screen just before bed"});
        caffeine = setup(R.id.caffeineSpinner, new String[]{"No late caffeine", "Caffeine 4–6 hours before bed", "Caffeine within 4 hours of bed", "Not sure"});

        SharedPreferences preferences = getSharedPreferences(SessionManager.userScoped(this, "bettersleep_environment"), MODE_PRIVATE);
        temperature.setSelection(preferences.getInt("temperature", 1));
        light.setSelection(preferences.getInt("light", 0));
        noise.setSelection(preferences.getInt("noise", 0));
        screen.setSelection(preferences.getInt("screen", 0));
        caffeine.setSelection(preferences.getInt("caffeine", 0));

        findViewById(R.id.saveEnvironmentButton).setOnClickListener(v -> {
            preferences.edit()
                    .putInt("temperature", temperature.getSelectedItemPosition())
                    .putInt("light", light.getSelectedItemPosition())
                    .putInt("noise", noise.getSelectedItemPosition())
                    .putInt("screen", screen.getSelectedItemPosition())
                    .putInt("caffeine", caffeine.getSelectedItemPosition())
                    .apply();
            Toast.makeText(this, "Room context saved on this device", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private Spinner setup(int viewId, String[] options) {
        Spinner spinner = findViewById(viewId);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        return spinner;
    }
}
