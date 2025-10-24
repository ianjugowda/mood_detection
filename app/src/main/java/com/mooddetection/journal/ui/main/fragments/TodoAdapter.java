package com.mooddetection.journal.ui.main.fragments;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.mooddetection.journal.R;
import com.mooddetection.journal.data.entities.Todo;

import java.text.DateFormat;
import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.VH> {
    private List<Todo> items;
    private final OnToggleListener listener;

    public interface OnToggleListener { void onToggle(Todo todo); }

    public TodoAdapter(List<Todo> items, OnToggleListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void setItems(List<Todo> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_todo, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Todo t = items.get(position);
        holder.title.setText(t.title + (t.frozen ? " (frozen)" : ""));
        holder.desc.setText(t.description);
        holder.due.setText(DateFormat.getDateTimeInstance().format(t.dueTimestamp));
        holder.cb.setChecked(t.completed);
        holder.cb.setOnClickListener(v -> listener.onToggle(t));
    }

    @Override
    public int getItemCount() { return items == null ? 0 : items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, desc, due;
        CheckBox cb;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.todo_title);
            desc = itemView.findViewById(R.id.todo_desc);
            due = itemView.findViewById(R.id.todo_due);
            cb = itemView.findViewById(R.id.todo_cb);
        }
    }
}