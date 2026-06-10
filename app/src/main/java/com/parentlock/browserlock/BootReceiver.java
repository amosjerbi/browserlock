package com.parentlock.browserlock;

import android.content.*;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            SharedPreferences prefs = context.getSharedPreferences("BrowserLock", Context.MODE_PRIVATE);
            if (prefs.getBoolean("locked", false)) {
                Log.d("BrowserLock", "Boot detected, restarting lock service");
                Intent service = new Intent(context, LockService.class);
                context.startForegroundService(service);
            }
        }
    }
}
