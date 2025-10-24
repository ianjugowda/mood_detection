package com.mooddetection.journal.repository;

import androidx.lifecycle.LiveData;


import com.mooddetection.journal.data.AppDatabase;
import com.mooddetection.journal.data.dao.TodoDao;
import com.mooddetection.journal.data.entities.Todo;
import com.mooddetection.journal.notifications.NotificationScheduler;

import java.util.List;

/**
 * Repository for todos. Also schedules notifications when inserting todos.
 */
public class TodoRepository {
    private final TodoDao todoDao;
    private final NotificationScheduler scheduler;

    public TodoRepository() {
        todoDao = AppDatabase.getInstance().todoDao();
        scheduler = new NotificationScheduler();
    }

    public long insert(Todo todo) {
        long id = todoDao.insert(todo);
        // schedule notifications: 30min before, on-time, 30min after
        scheduler.scheduleTodoNotifications(todo, id);
        return id;
    }

    public void update(Todo todo) {
        todoDao.update(todo);
    }

    public LiveData<List<Todo>> getForUser(long userId) {
        return todoDao.getForUser(userId);
    }

    public List<Todo> getAllSync(long userId) {
        return todoDao.getAllSync(userId);
    }
}