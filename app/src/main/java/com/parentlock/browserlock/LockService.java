package com.parentlock.browserlock;

import android.app.*;
import android.content.*;
import android.os.*;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import java.util.Arrays;
import java.util.List;

public class LockService extends Service {

    private static final String CHANNEL_ID = "BrowserLockChannel";
    private static final String TAG = "BrowserLock";
    private Handler handler;
    private Runnable monitorRunnable;

    // Packages to block when locked
    private static final List<String> BLOCKED_PACKAGES = Arrays.asList(
        "com.android.settings",
        "com.android.chrome",
        "org.mozilla.firefox",
        "org.mozilla.firefox_beta",
        "com.opera.browser",
        "com.UCMobile.intl",
        "com.sec.android.app.sbrowser" // Samsung Browser
    );

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1, buildNotification());
        startMonitoring();
    }

    private void startMonitoring() {
        handler = new Handler(Looper.getMainLooper());
        monitorRunnable = new Runnable() {
            @Override
            public void run() {
                checkForegroundApp();
                handler.postDelayed(this, 500); // check every 500ms
            }
        };
        handler.post(monitorRunnable);
    }

    private void checkForegroundApp() {
        SharedPreferences prefs = getSharedPreferences("BrowserLock", MODE_PRIVATE);
        if (!prefs.getBoolean("locked", false)) return;

        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> processes = am.getRunningAppProcesses();
        if (processes == null) return;

        for (ActivityManager.RunningAppProcessInfo proc : processes) {
            if (proc.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) {
                String pkg = proc.processName;
                if (BLOCKED_PACKAGES.contains(pkg)) {
                    Log.d(TAG, "Blocked package detected: " + pkg);
                    // Bring BrowserLock to front
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                }
            }
        }
    }

    private Notification buildNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("🔒 BrowserLock Active")
            .setContentText("Protecting browser settings")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(pi)
            .setOngoing(true)
            .build();
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
            CHANNEL_ID, "BrowserLock", NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("Monitors and enforces browser settings lock");
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(channel);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY; // restart automatically if killed
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (handler != null) handler.removeCallbacks(monitorRunnable);
    }
}
