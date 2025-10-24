package com.mooddetection.journal.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.mooddetection.journal.data.entities.Todo;

import java.util.List;

@Dao
public interface TodoDao {
    @Insert
    long insert(Todo todo);

    @Update
    void update(Todo todo);

    @Query("SELECT * FROM todos WHERE userId = :userId ORDER BY dueTimestamp ASC")
    LiveData<List<Todo>> getForUser(long userId);

    @Query("SELECT * FROM todos WHERE id = :id LIMIT 1")
    Todo findById(long id);

    @Query("SELECT * FROM todos WHERE userId = :userId")
    List<Todo> getAllSync(long userId);
}