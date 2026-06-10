package com.parentlock.browserlock;

import android.app.admin.DeviceAdminReceiver;
import android.content.*;
import android.widget.Toast;

public class AdminReceiver extends DeviceAdminReceiver {
    @Override
    public void onEnabled(Context context, Intent intent) {
        Toast.makeText(context, "✅ BrowserLock Device Admin enabled", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDisableRequested(Context context, Intent intent) {
        // This message shows when someone tries to remove admin — warn them
        Toast.makeText(context, "⚠️ Disabling will remove parental protection!", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDisabled(Context context, Intent intent) {
        Toast.makeText(context, "BrowserLock admin removed", Toast.LENGTH_SHORT).show();
    }
}
