package com.example.calmcolorpalette;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import java.util.*;

public class WeeklyPaletteActivity extends BaseActivity { // ⭐️ Inherit from BaseActivity for localization

    LinearLayout layout;
    MoodDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_palette);

        layout = findViewById(R.id.layoutWeekly);
        db = MoodDatabase.getInstance(this);

        // Fetch all moods
        List<MoodEntry> moods = db.moodDao().getAllMoods();
        Map<String, Integer> count = new HashMap<>();

        // Tally mood counts using the English key
        for (MoodEntry m : moods) {
            count.put(m.getMood(), count.getOrDefault(m.getMood(), 0) + 1);
        }

        // Iterate through the English keys and display the localized name
        for (String moodKey : count.keySet()) {
            TextView tv = new TextView(this);

            // ⭐️ FIX: Get the localized name for display
            String localizedMoodName = getLocalizedMoodName(moodKey);

            tv.setText(localizedMoodName + " → " + count.get(moodKey) + " times");

            // The color mapping still uses the original English key
            tv.setBackgroundColor(Color.parseColor(getColorForMood(moodKey)));
            tv.setPadding(20, 20, 20, 20);
            layout.addView(tv);
        }
    }

    /**
     * Helper method to map the English mood key (stored in DB) to its localized R.string ID.
     */
    private int getStringResIdForMood(String moodKey) {
        switch (moodKey) {
            case "Happy": return R.string.mood_happy;
            case "Calm": return R.string.mood_calm;
            case "Stressed": return R.string.mood_stressed;
            case "Low": return R.string.mood_low;
            case "Energized": return R.string.mood_energized;
            case "Romantic": return R.string.mood_romantic;
            case "Motivated": return R.string.mood_motivated;
            case "Anxious": return R.string.mood_anxious;
            default: return 0;
        }
    }

    /**
     * Gets the localized mood name for display.
     */
    private String getLocalizedMoodName(String moodKey) {
        int resId = getStringResIdForMood(moodKey);
        if (resId != 0) {
            return getString(resId);
        }
        return moodKey; // Fallback to English key if localization fails
    }


    private String getColorForMood(String mood) {
        switch (mood) {
            case "Happy": return "#FFF176";
            case "Calm": return "#81D4FA";
            case "Stressed": return "#E57373";
            case "Low": return "#B0BEC5";
            case "Energized": return "#A5D6A7";
            // Add other mood colors if they exist in your app
            case "Romantic": return "#FFCDD2";
            case "Motivated": return "#C5E1A5";
            case "Anxious": return "#F06292";
            default: return "#FFFFFF";
        }
    }
}
