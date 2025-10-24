package com.mooddetection.journal.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.mooddetection.journal.data.dao.JournalDao;
import com.mooddetection.journal.data.dao.TodoDao;
import com.mooddetection.journal.data.dao.UserDao;
import com.mooddetection.journal.data.entities.JournalEntry;
import com.mooddetection.journal.data.entities.Todo;
import com.mooddetection.journal.data.entities.User;


/**
 * Room database singleton.
 */
@Database(entities = {User.class, JournalEntry.class, Todo.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract JournalDao journalDao();
    public abstract TodoDao todoDao();

    public static void init(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "moodapp.db")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // For simplicity in this demo. In production use background threads.
                    .build();
        }
    }

    public static AppDatabase getInstance() {
        if (instance == null) throw new IllegalStateException("AppDatabase not initialized. Call init() first.");
        return instance;
    }
}