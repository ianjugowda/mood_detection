package com.mooddetection.journal.ui.main.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.mooddetection.journal.R;
import com.mooddetection.journal.data.entities.JournalEntry;
import com.mooddetection.journal.repository.JournalRepository;

import java.util.Date;

/**
 * Allows writing a journal entry, detecting mood and showing suggestions.
 */
public class JournalFragment extends Fragment {

    private static final String ARG_USER = "userId";
    private long userId;
    private JournalRepository repo;

    public static JournalFragment newInstance(long userId) {
        JournalFragment f = new JournalFragment();
        Bundle b = new Bundle();
        b.putLong(ARG_USER, userId);
        f.setArguments(b);
        return f;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_journal, container, false);
        if (getArguments() != null) userId = getArguments().getLong(ARG_USER, -1);

        repo = new JournalRepository();
        EditText etText = v.findViewById(R.id.et_entry);
        v.findViewById(R.id.btn_save).setOnClickListener(view -> {
            String text = etText.getText().toString().trim();
            if (TextUtils.isEmpty(text)) {
                Toast.makeText(getContext(), "Enter entry text", Toast.LENGTH_SHORT).show();
                return;
            }
            String mood = detectMood(text);
            JournalEntry entry = new JournalEntry(userId, text, new Date().getTime(), mood);
            repo.insert(entry);
            Toast.makeText(getContext(), "Saved. Detected mood: " + mood, Toast.LENGTH_LONG).show();
            showSuggestion(mood);
            etText.setText("");
        });

        return v;
    }

    // Very simple keyword-based sentiment detection
    private String detectMood(String text) {
        String t = text.toLowerCase();
        if (t.contains("happy") || t.contains("great") || t.contains("good") || t.contains("joy") || t.contains("excited"))
            return "happy";
        if (t.contains("sad") || t.contains("depressed") || t.contains("unhappy") || t.contains("down"))
            return "sad";
        if (t.contains("angry") || t.contains("mad") || t.contains("frustrat") || t.contains("annoy"))
            return "angry";
        if (t.contains("anx") || t.contains("nerv") || t.contains("worri"))
            return "anxious";
        return "neutral";
    }

    private void showSuggestion(String mood) {
        String suggestion;
        switch (mood) {
            case "happy":
                suggestion = "Keep it up! Consider noting what made you happy.";
                break;
            case "sad":
                suggestion = "Consider reaching out to a friend or noting things you're grateful for.";
                break;
            case "angry":
                suggestion = "Try breathing exercises or a short walk to calm down.";
                break;
            case "anxious":
                suggestion = "Take a few deep breaths, and write down your worries to process them.";
                break;
            default:
                suggestion = "Keep journaling regularly to track trends in your mood.";
        }
        Toast.makeText(getContext(), suggestion, Toast.LENGTH_LONG).show();
    }
}