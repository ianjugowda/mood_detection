package com.mooddetection.journal.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.mooddetection.journal.data.entities.JournalEntry;

import java.util.List;

@Dao
public interface JournalDao {
    @Insert
    long insert(JournalEntry entry);

    @Query("SELECT * FROM journal_entries WHERE userId = :userId ORDER BY timestamp DESC")
    LiveData<List<JournalEntry>> getForUser(long userId);

    @Query("SELECT * FROM journal_entries WHERE userId = :userId")
    List<JournalEntry> getAllSync(long userId);
}