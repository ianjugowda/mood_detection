package com.mooddetection.journal.notifications;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.mooddetection.journal.MyApp;
import com.mooddetection.journal.data.AppDatabase;
import com.mooddetection.journal.data.entities.Todo;

/**
 * Receives scheduled alarms and displays notifications accordingly.
 */
public class NotificationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        long todoId = intent.getLongExtra("todoId", -1);
        String type = intent.getStringExtra("type");
        if (todoId == -1) return;

        // fetch todo details synchronously (Room allowed main thread in this demo)
        Todo todo = AppDatabase.getInstance().todoDao().findById(todoId);
        if (todo == null) return;

        String title = todo.title;
        String content = "";

        switch (type) {
            case "before":
                content = "Due in 30 minutes: " + title;
                break;
            case "ontime":
                content = "Due now: " + title;
                break;
            case "after":
                content = "Due 30 minutes ago: " + title;
                // Mark as frozen if not completed
                if (!todo.completed) {
                    todo.frozen = true;
                    AppDatabase.getInstance().todoDao().update(todo);
                    content += " (marked frozen)";
                }
                break;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, MyApp.CHANNEL_TODO)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Todo Reminder")
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify((int) (10000 + todoId + (type.hashCode() % 1000)), builder.build());
        }
    }
}