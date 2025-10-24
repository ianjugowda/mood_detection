package com.mooddetection.journal.repository;

import androidx.lifecycle.LiveData;

import com.mooddetection.journal.data.AppDatabase;
import com.mooddetection.journal.data.dao.JournalDao;
import com.mooddetection.journal.data.entities.JournalEntry;

import java.util.List;

public class JournalRepository {
    private final JournalDao journalDao;

    public JournalRepository() {
        journalDao = AppDatabase.getInstance().journalDao();
    }

    public long insert(JournalEntry entry) {
        return journalDao.insert(entry);
    }

    public LiveData<List<JournalEntry>> getForUser(long userId) {
        return journalDao.getForUser(userId);
    }

    public List<JournalEntry> getAllSync(long userId) {
        return journalDao.getAllSync(userId);
    }
}