package com.mooddetection.journal.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.mooddetection.journal.AppContextProvider;
import com.mooddetection.journal.data.AppDatabase;
import com.mooddetection.journal.data.entities.Todo;

/**
 * Schedules three notifications for a todo: 30min before, on-time, 30min after.
 * Uses AlarmManager to fire a broadcast handled by NotificationReceiver.
 */
public class NotificationScheduler {
    private final Context ctx;

    public NotificationScheduler() {
        this.ctx = AppDatabase.getInstance() // hack to get app context via DB instance - not ideal but simple
                .getOpenHelper().getWritableDatabase().getPath().isEmpty() ? null : null;
        // Easier: use MyApp instance. We'll use MyApp via a static application context alternative.
    }

    private Context getContext() {
        return AppContextProvider.getContext();
    }

    public void scheduleTodoNotifications(Todo todo, long todoId) {
        Context context = getContext();
        if (context == null) return;
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        long onTime = todo.dueTimestamp;
        long before = onTime - 30 * 60 * 1000L;
        long after = onTime + 30 * 60 * 1000L;

        schedule(alarmIntent(context, todoId, "before"), before, am, 1000 + (int) todoId);
        schedule(alarmIntent(context, todoId, "ontime"), onTime, am, 2000 + (int) todoId);
        schedule(alarmIntent(context, todoId, "after"), after, am, 3000 + (int) todoId);
    }

    private void schedule(Intent intent, long time, AlarmManager am, int requestCode) {
        Context context = getContext();
        if (context == null) return;
        PendingIntent pi = PendingIntent.getBroadcast(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (time <= System.currentTimeMillis()) {
            // If time already passed, trigger immediately
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 1000, pi);
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi);
        }
    }

    private Intent alarmIntent(Context context, long todoId, String type) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra("todoId", todoId);
        intent.putExtra("type", type);
        return intent;
    }
}