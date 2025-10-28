package com.example.calmcolorpalette;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Collections;
import java.util.Locale;
import java.util.List;

public class CalendarActivity extends BaseActivity { // ⭐️ FIX: Inherit from BaseActivity for Localization

    CalendarView calendarView;
    RecyclerView rvDailyMoods;
    MoodDatabase db;
    DailyMoodAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        db = MoodDatabase.getInstance(this); // Initialize DB first

        calendarView = findViewById(R.id.calendarView);
        rvDailyMoods = findViewById(R.id.rvDailyMoods);


        // Initialize RecyclerView with an empty list
        // ⭐️ FIX: Pass 'this' (the Context) to the adapter for localization
        adapter = new DailyMoodAdapter(this, Collections.emptyList());
        rvDailyMoods.setLayoutManager(new LinearLayoutManager(this));
        rvDailyMoods.setAdapter(adapter);

        // 1. Set listener for date selection on the Calendar
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, dayOfMonth);

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String selectedDate = dateFormat.format(calendar.getTime());

            // Load moods for the selected date
            loadDailyMoods(selectedDate);
        });

        // 2. Load moods for today by default when the activity starts
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = dateFormat.format(new Date());
        loadDailyMoods(today);
    }

    /**
     * Fetches and displays moods for a given date.
     */
    private void loadDailyMoods(String date) {
        // Run database query on a background thread (AsyncTask, Coroutine, or Executor)
        // for best practice, but maintaining current synchronous style for this fix.
        List<MoodEntry> dailyMoods = db.moodDao().getMoodsByDate(date);

        if (dailyMoods.isEmpty()) {
            // ⭐️ IMPROVEMENT: Use a string resource for this Toast message if available
            Toast.makeText(this, getString(R.string.no_mood_recorded_on) + " " + date, Toast.LENGTH_SHORT).show();
            // NOTE: You must add <string name="no_mood_recorded_on">No mood recorded on</string> to your strings.xml
        }

        // Update the RecyclerView adapter with the new list
        adapter.updateList(dailyMoods);
    }
}