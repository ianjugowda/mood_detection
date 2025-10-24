package com.mooddetection.journal.data.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "journal_entries")
public class JournalEntry {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId;
    public String text;
    public long timestamp; // epoch milliseconds
    public String mood; // "happy", "sad", "neutral", "angry", etc.

    public JournalEntry(long userId, String text, long timestamp, String mood) {
        this.userId = userId;
        this.text = text;
        this.timestamp = timestamp;
        this.mood = mood;
    }
}