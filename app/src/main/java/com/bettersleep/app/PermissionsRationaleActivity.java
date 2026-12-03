package com.bettersleep.app;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/** Privacy rationale shown from Health Connect's permission screen. */
public class PermissionsRationaleActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        TextView message = new TextView(this);
        message.setText("BetterSleep requests permission to read sleep sessions from Health Connect. The sessions are summarized and saved only in the local BetterSleep database for the signed-in local account. The app does not upload health data to a server. You can disconnect Health Connect or delete imported records in Settings at any time.");
        message.setTextSize(18f);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        message.setPadding(pad, pad, pad, pad);
        message.setTextColor(0xFFF2F0E9);
        message.setBackgroundColor(0xFF151716);
        setContentView(message);
    }
}
