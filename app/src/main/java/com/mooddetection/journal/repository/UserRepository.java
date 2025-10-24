package com.mooddetection.journal.repository;


import com.mooddetection.journal.data.AppDatabase;
import com.mooddetection.journal.data.dao.UserDao;
import com.mooddetection.journal.data.entities.User;

/**
 * Repository for user auth operations.
 */
public class UserRepository {
    private final UserDao userDao;

    public UserRepository() {
        userDao = AppDatabase.getInstance().userDao();
    }

    public long register(String username, String passwordHash) {
        User existing = userDao.findByUsername(username);
        if (existing != null) return -1;
        return userDao.insert(new User(username, passwordHash));
    }

    public User login(String username, String passwordHash) {
        User u = userDao.findByUsername(username);
        if (u != null && u.passwordHash.equals(passwordHash)) {
            return u;
        }
        return null;
    }
}