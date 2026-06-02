package com.example.myapplication;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class notification extends BroadcastReceiver {
    private static final String CHANNEL_ID = "deadline_alerts";

    @Override
    public void onReceive(Context context, Intent intent) {
        String taskTitle = intent.getStringExtra("task_title");
        if (taskTitle == null || taskTitle.trim().isEmpty()) {
            taskTitle = "You have a task deadline scheduled for today!";
        }

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Build notification channel for Android 8.0+ devices
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Deadline Alarms", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Alerts for scheduled tasks and milestones");

            channel.enableVibration(true);
            channel.setBypassDnd(true);
            channel.setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    new AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .build()
            );

            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        // Action when user taps the notification banner - opens app
        Intent openAppIntent = new Intent(context, DeadlinesActivity.class);
        // CRITICAL BACKGROUND FIX: When the app is closed, you must use NEW_TASK and CLEAR_TASK
        // to recreate the activity stack cleanly from a cold state.
        openAppIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, (int) System.currentTimeMillis(), openAppIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Deadline Reminder!")
                .setContentText(taskTitle)
                .setPriority(NotificationCompat.PRIORITY_MAX) // Bumped to MAX for closed-state urgency
                .setCategory(NotificationCompat.CATEGORY_ALARM) // Categorizes as a system alarm
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setFullScreenIntent(pendingIntent, true);

        if (notificationManager != null) {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}