package com.travelog.utils;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

public class AppLifecycleObserver implements DefaultLifecycleObserver {

    private final Context context;

    public AppLifecycleObserver(Context context) {
        // Use application context to avoid memory leaks
        this.context = context.getApplicationContext();
    }

    @Override
    public void onResume(@NonNull LifecycleOwner owner) {
        // App moved to the FOREGROUND
        // Log.d("AppLifecycle", "App is in FOREGROUND");

        // Stop your notification service
        Intent serviceIntent = new Intent(context, YourNotificationService.class);
        context.stopService(serviceIntent);
    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {
        // App moved to the BACKGROUND
        // Log.d("AppLifecycle", "App is in BACKGROUND");

        // Start your notification service
        Intent serviceIntent = new Intent(context, YourNotificationService.class);

        // Handle background service restrictions on Android 8 (Oreo) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }
}