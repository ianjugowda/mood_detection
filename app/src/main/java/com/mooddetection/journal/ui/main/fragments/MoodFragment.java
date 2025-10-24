package com.mooddetection.journal.ui.main.fragments;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.mooddetection.journal.R;
import com.mooddetection.journal.data.entities.JournalEntry;
import com.mooddetection.journal.repository.JournalRepository;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

/**
 * Shows mood statistics as bar charts for weekly and monthly views.
 */
public class MoodFragment extends Fragment {
    private static final String ARG_USER = "userId";
    private long userId;
    private JournalRepository repo;
    private BarChart chart;
    private Spinner spinner;

    public static MoodFragment newInstance(long userId) {
        MoodFragment f = new MoodFragment();
        Bundle b = new Bundle();
        b.putLong(ARG_USER, userId);
        f.setArguments(b);
        return f;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_mood, container, false);
        if (getArguments() != null) userId = getArguments().getLong(ARG_USER, -1);
        repo = new JournalRepository();
        chart = v.findViewById(R.id.barChart);
        spinner = v.findViewById(R.id.sp_view);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item,
                new String[]{"Weekly", "Monthly"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> adapterView, View view, int i, long l) {
                updateChart(i == 0 ? Period.WEEK : Period.MONTH);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> adapterView) { }
        });

        // initial
        updateChart(Period.WEEK);
        return v;
    }

    enum Period { WEEK, MONTH }

    private void updateChart(Period period) {
        List<JournalEntry> entries = repo.getAllSync(userId);
        if (entries == null) {
            Toast.makeText(getContext(), "No entries yet", Toast.LENGTH_SHORT).show();
            return;
        }

        // Aggregate counts per mood by day/week/month
        HashMap<String, Integer> counts = new HashMap<>();
        counts.put("happy", 0);
        counts.put("sad", 0);
        counts.put("angry", 0);
        counts.put("anxious", 0);
        counts.put("neutral", 0);

        long now = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();

        for (JournalEntry e : entries) {
            long ts = e.timestamp;
            boolean include = false;
            if (period == Period.WEEK) {
                long sevenDaysAgo = now - 7L * 24 * 60 * 60 * 1000;
                include = ts >= sevenDaysAgo;
            } else {
                long thirtyDaysAgo = now - 30L * 24 * 60 * 60 * 1000;
                include = ts >= thirtyDaysAgo;
            }
            if (include) {
                String m = e.mood == null ? "neutral" : e.mood;
                if (!counts.containsKey(m)) counts.put(m, 0);
                counts.put(m, counts.get(m) + 1);
            }
        }

        ArrayList<BarEntry> entriesList = new ArrayList<>();
        String[] labels = new String[]{"happy", "sad", "angry", "anxious", "neutral"};
        for (int i = 0; i < labels.length; i++) {
            entriesList.add(new BarEntry(i, counts.get(labels[i])));
        }

        BarDataSet set = new BarDataSet(entriesList, "Mood counts (" + (period==Period.WEEK?"7d":"30d") + ")");
        set.setColors(new int[]{0xFF4CAF50,0xFF2196F3,0xFFF44336,0xFFFFC107,0xFF9E9E9E});
        BarData data = new BarData(set);
        data.setBarWidth(0.9f);
        chart.setData(data);
        chart.getDescription().setEnabled(false);
        XAxis x = chart.getXAxis();
        x.setGranularity(1f);
        x.setValueFormatter(new ValueFormatter() {
            @Override
            public String getAxisLabel(float value, AxisBase axis) {
                int idx = (int) value;
                if (idx >= 0 && idx < labels.length) {
                    return labels[idx];
                }
                return "";
            }
        });
        chart.invalidate(); // refresh
    }
}