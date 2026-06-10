package com.parentlock.browserlock;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class SetupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        SharedPreferences prefs = getSharedPreferences("BrowserLock", MODE_PRIVATE);

        EditText newPin = findViewById(R.id.newPin);
        EditText confirmPin = findViewById(R.id.confirmPin);
        EditText nextdnsHost = findViewById(R.id.nextdnsHost);
        Button saveBtn = findViewById(R.id.saveBtn);

        // Pre-fill saved NextDNS host
        String savedHost = prefs.getString("nextdns_host", "");
        nextdnsHost.setText(savedHost);

        saveBtn.setOnClickListener(v -> {
            String pin1 = newPin.getText().toString().trim();
            String pin2 = confirmPin.getText().toString().trim();
            String host = nextdnsHost.getText().toString().trim();

            if (pin1.length() < 4) {
                toast("PIN must be at least 4 digits");
                return;
            }
            if (!pin1.equals(pin2)) {
                toast("PINs do not match");
                return;
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("pin_hash", MainActivity.sha256(pin1));
            if (!host.isEmpty()) {
                editor.putString("nextdns_host", host);
            }
            editor.apply();

            toast("✅ PIN saved!");
            finish();
        });
    }

    void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
