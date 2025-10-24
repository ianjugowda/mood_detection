package com.mooddetection.journal.data.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "todos")
public class Todo {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId;
    public String title;
    public String description;
    public long dueTimestamp; // epoch millis
    public boolean completed;
    public boolean frozen; // frozen if not completed after expiry

    public Todo(long userId, String title, String description, long dueTimestamp) {
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.dueTimestamp = dueTimestamp;
        this.completed = false;
        this.frozen = false;
    }
}