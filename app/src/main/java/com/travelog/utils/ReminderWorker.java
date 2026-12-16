package com.travelog.utils;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.travelog.FeedActivity;
import com.travelog.R;

import java.util.List;

public class ReminderWorker extends Worker {

    private static final String TAG = "ReminderWorker";

    // A unique ID for this notification so you can update or cancel it later
    private static final int NOTIFICATION_ID = 1001;
    private static final String CHANNEL_ID = "reminder_channel";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "doWork: start");
        if (AppLifecycleObserver.isAppInForeground) {
            // App is in the foreground, so do nothing.
            Log.d(TAG, "doWork: app is in the foreground");
            return Result.success();
        }

        sendNotification("New story every minute","Don't miss out the newest stories!",NOTIFICATION_ID);

        return Result.success();
    }

    private void sendNotification(String title, String content, int notificationId)
    {
        Log.d(TAG, "sendNotification: start");

        Context context = getApplicationContext();

        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        if (notificationManager == null || !notificationManager.areNotificationsEnabled())
        {
            Log.d(TAG, "sendNotification: notifications are not allowed");
            return;
        }

        createNotificationChannel(context);

        // Create an Intent for the activity you want to start.
        Intent resultIntent = new Intent(getApplicationContext(), FeedActivity.class);
        // Create the TaskStackBuilder and add the intent, which inflates the back
        // stack.
        TaskStackBuilder stackBuilder = TaskStackBuilder.create(getApplicationContext());
        stackBuilder.addNextIntentWithParentStack(resultIntent);
        // Get the PendingIntent containing the entire back stack.
        PendingIntent resultPendingIntent =
                stackBuilder.getPendingIntent(0,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(resultPendingIntent);

        Notification notification = builder.build();

        notificationManager.notify(notificationId, notification);

        Log.d(TAG, "sendNotification: done");
    }


    private void createNotificationChannel(Context context) {
        Log.d(TAG, "createPostNotificationChannel: start");
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is not in the Support Library.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "New post channel";
            String description = "A new post channel";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this.
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
        Log.d(TAG, "createPostNotificationChannel: done");
    }
}
