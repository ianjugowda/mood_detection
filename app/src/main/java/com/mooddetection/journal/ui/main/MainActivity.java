package com.mooddetection.journal.ui.main;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.mooddetection.journal.R;
import com.mooddetection.journal.ui.main.fragments.JournalFragment;
import com.mooddetection.journal.ui.main.fragments.MoodFragment;
import com.mooddetection.journal.ui.main.fragments.TodoFragment;

/**
 * MainActivity containing bottom navigation with three tabs.
 */
public class MainActivity extends AppCompatActivity {
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userId = getIntent().getLongExtra("userId", -1);
        // Pass userId to fragments via fragment arguments (simple approach)
        BottomNavigationView bottom = findViewById(R.id.bottom_nav);
        bottom.setOnItemSelectedListener(item -> {
            Fragment frag;

            int itemId = item.getItemId();

            if (itemId == R.id.nav_mood) {
                frag = MoodFragment.newInstance(userId);
            } else if (itemId == R.id.nav_todo) {
                frag = TodoFragment.newInstance(userId);
            } else {
                frag = JournalFragment.newInstance(userId);
            }

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.main_container, frag)
                    .commit();
            return true;
        });

        // Default
        bottom.setSelectedItemId(R.id.nav_journal);
    }
}