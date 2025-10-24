package com.mooddetection.journal.ui.main.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mooddetection.journal.R;
import com.mooddetection.journal.data.entities.Todo;
import com.mooddetection.journal.repository.TodoRepository;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * Simple todo list with scheduling and notification support.
 */
public class TodoFragment extends Fragment {
    private static final String ARG_USER = "userId";
    private long userId;
    private TodoRepository repo;
    private RecyclerView rv;
    private TodoAdapter adapter;

    public static TodoFragment newInstance(long userId) {
        TodoFragment f = new TodoFragment();
        Bundle b = new Bundle();
        b.putLong(ARG_USER, userId);
        f.setArguments(b);
        return f;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_todo, container, false);
        if (getArguments() != null) userId = getArguments().getLong(ARG_USER, -1);
        repo = new TodoRepository();
        rv = v.findViewById(R.id.rv_todos);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TodoAdapter(new ArrayList<>(), todo -> {
            // on item toggle complete
            todo.completed = !todo.completed;
            repo.update(todo);
            adapter.notifyDataSetChanged();
        });
        rv.setAdapter(adapter);

        // Add simple add UI
        EditText etTitle = v.findViewById(R.id.et_title);
        EditText etDesc = v.findViewById(R.id.et_desc);
        EditText etDue = v.findViewById(R.id.et_due);
        v.findViewById(R.id.btn_pick_due).setOnClickListener(view -> pickDateTime(etDue));
        v.findViewById(R.id.btn_add).setOnClickListener(view -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            String dueStr = etDue.getText().toString().trim();
            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(dueStr)) {
                Toast.makeText(getContext(), "Title and due required", Toast.LENGTH_SHORT).show();
                return;
            }
            long dueTs;
            try {
                dueTs = Long.parseLong(dueStr);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Invalid due timestamp", Toast.LENGTH_SHORT).show();
                return;
            }
            Todo t = new Todo(userId, title, desc, dueTs);
            repo.insert(t);
            Toast.makeText(getContext(), "Todo added", Toast.LENGTH_SHORT).show();
            etTitle.setText("");
            etDesc.setText("");
            etDue.setText("");
        });

        repo.getForUser(userId).observe(getViewLifecycleOwner(), todos -> {
            adapter.setItems(todos);
        });

        return v;
    }

    private void pickDateTime(EditText etDue) {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog dp = new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
            c.set(Calendar.YEAR, year);
            c.set(Calendar.MONTH, month);
            c.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            TimePickerDialog tp = new TimePickerDialog(getContext(), (timeView, hourOfDay, minute) -> {
                c.set(Calendar.HOUR_OF_DAY, hourOfDay);
                c.set(Calendar.MINUTE, minute);
                c.set(Calendar.SECOND, 0);
                etDue.setText(String.valueOf(c.getTimeInMillis()));
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
            tp.show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }
}