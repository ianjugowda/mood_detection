package com.mooddetection.journal.data.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * User entity used for simple authentication.
 * Passwords are stored as hashed strings.
 */
@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String username;
    public String passwordHash; // store hashed password

    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }
}