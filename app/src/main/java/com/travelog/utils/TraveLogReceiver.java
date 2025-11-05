package com.travelog.utils;


import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.travelog.FeedActivity;
import com.travelog.R;


public class TraveLogReceiver extends BroadcastReceiver {


    private static final String APP_CHANNEL_ID = "APP_CHANNEL_ID";


    private static final String TAG = "MyReceiver";


    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "onReceive: called");

        if(intent.getAction().equals(Intent.ACTION_BOOT_COMPLETED))
        {
            Log.d(TAG, "onReceive: after boot");

            createAppNotificationChannel(context);
            sendAppNotification(context, 0,
                    "Welcome back!",
                    "Don't forget to check for new posts");
        }
        else
        {
            Log.d(TAG, "onReceive: action not supported");
        }


        Log.d(TAG, "onReceive: done");
    }


    private void sendAppNotification(Context context,
                                     int notificationId,
                                     String title,
                                     String content)
    {
        Log.d(TAG, "sendPostNotification: start");


        // Create an Intent for the activity you want to start.
        Intent resultIntent = new Intent(context.getApplicationContext(), FeedActivity.class);
        // Create the TaskStackBuilder and add the intent, which inflates the back
        // stack.
        TaskStackBuilder stackBuilder = TaskStackBuilder.create(context.getApplicationContext());
        stackBuilder.addNextIntentWithParentStack(resultIntent);
        // Get the PendingIntent containing the entire back stack.
        PendingIntent resultPendingIntent =
                stackBuilder.getPendingIntent(0,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);


        NotificationCompat.Builder builder = new NotificationCompat.Builder(context.getApplicationContext(), APP_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_background)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(resultPendingIntent);


        Notification notification = builder.build();
        NotificationManager notificationManager = (NotificationManager)context.getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(notificationId, notification);
        }
        Log.d(TAG, "sendPostNotification: done");
    }




    private void createAppNotificationChannel(Context context) {
        Log.d(TAG, "createPostNotificationChannel: start");
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is not in the Support Library.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Welcome back channel";
            String description = "A Welcome back channel";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(APP_CHANNEL_ID, name, importance);
            channel.setDescription(description);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this.
            NotificationManager notificationManager = (NotificationManager)context.getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
            notificationManager.createNotificationChannel(channel);
        }
        Log.d(TAG, "createPostNotificationChannel: done");
    }


}

