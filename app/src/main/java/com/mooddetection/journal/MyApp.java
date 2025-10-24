package com.mooddetection.journal;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import com.mooddetection.journal.data.AppDatabase;

/**
 * Application subclass - initialize DB and notification channels.
 */
public class MyApp extends Application {
    public static final String CHANNEL_TODO = "channel_todo";

    @Override
    public void onCreate() {
        super.onCreate();
        AppDatabase.init(this);
        createNotificationChannels();
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel todoChannel = new NotificationChannel(
                    CHANNEL_TODO,
                    "Todo Notifications",
                    NotificationManager.IMPORTANCE_HIGH);
            todoChannel.setDescription("Notifications for todo reminders");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(todoChannel);
        }
    }
}