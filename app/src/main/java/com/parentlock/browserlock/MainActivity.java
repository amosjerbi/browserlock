package com.parentlock.browserlock;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.security.MessageDigest;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private EditText pinInput;
    private TextView statusText;
    private DevicePolicyManager dpm;
    private ComponentName adminComponent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("BrowserLock", MODE_PRIVATE);
        dpm = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        adminComponent = new ComponentName(this, AdminReceiver.class);

        pinInput = findViewById(R.id.pinInput);
        statusText = findViewById(R.id.statusText);
        Button unlockBtn = findViewById(R.id.unlockBtn);
        Button lockBtn = findViewById(R.id.lockBtn);
        Button setupBtn = findViewById(R.id.setupBtn);
        Button adminBtn = findViewById(R.id.adminBtn);

        updateStatus();

        // Request Device Admin if not already granted
        if (!dpm.isAdminActive(adminComponent)) {
            statusText.setText("⚠️ Device Admin not active. Tap 'Activate Admin' first.");
        }

        adminBtn.setOnClickListener(v -> requestAdmin());
        lockBtn.setOnClickListener(v -> handleLock());
        unlockBtn.setOnClickListener(v -> handleUnlock());
        setupBtn.setOnClickListener(v -> {
            String pin = pinInput.getText().toString().trim();
            if (verifyPin(pin)) {
                startActivity(new Intent(this, SetupActivity.class));
            } else {
                toast("Wrong PIN");
            }
        });
    }

    private void requestAdmin() {
        Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent);
        intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
            "BrowserLock needs Device Admin to prevent kids from changing browser settings.");
        startActivity(intent);
    }

    private void handleLock() {
        String pin = pinInput.getText().toString().trim();
        if (!verifyPin(pin)) {
            toast("Wrong PIN");
            return;
        }
        if (!dpm.isAdminActive(adminComponent)) {
            toast("Please activate Device Admin first");
            requestAdmin();
            return;
        }
        prefs.edit().putBoolean("locked", true).apply();

        // Start monitor service
        Intent service = new Intent(this, LockService.class);
        startForegroundService(service);

        pinInput.setText("");
        updateStatus();
        toast("🔒 Device locked. Settings blocked.");
    }

    private void handleUnlock() {
        String pin = pinInput.getText().toString().trim();
        if (!verifyPin(pin)) {
            toast("Wrong PIN");
            return;
        }
        prefs.edit().putBoolean("locked", false).apply();

        // Stop monitor service
        stopService(new Intent(this, LockService.class));

        pinInput.setText("");
        updateStatus();
        toast("🔓 Device unlocked.");
    }

    private void updateStatus() {
        boolean locked = prefs.getBoolean("locked", false);
        statusText.setText(locked ? "🔒 Status: LOCKED" : "🔓 Status: UNLOCKED");
    }

    boolean verifyPin(String pin) {
        String storedHash = prefs.getString("pin_hash", null);
        if (storedHash == null) return false;
        return sha256(pin).equals(storedHash);
    }

    static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
