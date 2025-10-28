package com.example.calmcolorpalette;

import android.os.Bundle;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// ⭐️ FIX: Extend BaseActivity for Localization
public class AddMoodActivity extends BaseActivity {

    Spinner moodSpinner;
    Button btnSave;
    MoodDatabase db;

    // ⭐️ FIX: Get mood names from strings.xml for Localization
    private String[] getMoodsArray() {
        return new String[]{
                getString(R.string.mood_happy),
                getString(R.string.mood_calm),
                getString(R.string.mood_stressed),
                getString(R.string.mood_low),
                getString(R.string.mood_energized),
                getString(R.string.mood_romantic), // ⭐️ NEW MOOD
                getString(R.string.mood_motivated), // ⭐️ NEW MOOD
                getString(R.string.mood_anxious) // ⭐️ NEW MOOD
        };
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_mood);

        db = MoodDatabase.getInstance(this);
        moodSpinner = findViewById(R.id.moodSpinner);
        btnSave = findViewById(R.id.btnSave);

        // ⭐️ FIX: Use localized moods array
        String[] moods = getMoodsArray();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, moods);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        moodSpinner.setAdapter(adapter);

        btnSave.setOnClickListener(v -> {
            String selectedMood = moodSpinner.getSelectedItem().toString();
            String colorCode = getColorForMood(selectedMood);

            // Get current date and timestamp
            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            long currentTimestamp = System.currentTimeMillis();

            MoodEntry moodEntry = new MoodEntry(date, currentTimestamp, selectedMood, colorCode);

            // DB operation (Keep in mind: should be async)
            db.moodDao().insert(moodEntry);

            // Format time for the confirmation toast
            String time = new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date(currentTimestamp));

            // ⭐️ FIX: Localize Toast Message
            Toast.makeText(this,
                    getString(R.string.mood_logged_toast, selectedMood, time),
                    Toast.LENGTH_LONG).show();

            finish(); // Close the activity after saving
        });
    }

    /**
     * Helper method to assign calming color codes based on the selected mood.
     * ⭐️ UPDATED: Added new mood colors.
     */
    private String getColorForMood(String mood) {
        // Use localized strings for comparison
        if (mood.equals(getString(R.string.mood_happy))) {
            return "#FFF176"; // Soft Yellow (e.g., Amber)
        } else if (mood.equals(getString(R.string.mood_calm))) {
            return "#81D4FA"; // Light Blue (e.g., Light Cyan)
        } else if (mood.equals(getString(R.string.mood_stressed))) {
            return "#E57373"; // Soft Red (e.g., Light Coral)
        } else if (mood.equals(getString(R.string.mood_low))) {
            return "#B0BEC5"; // Gray (e.g., Blue-Gray)
        } else if (mood.equals(getString(R.string.mood_energized))) {
            return "#A5D6A7"; // Green (e.g., Light Green)
        } else if (mood.equals(getString(R.string.mood_romantic))) {
            return "#F06292"; // Soft Pink (e.g., Rose) ⭐️ NEW COLOR
        } else if (mood.equals(getString(R.string.mood_motivated))) {
            return "#FFB74D"; // Orange (e.g., Light Orange) ⭐️ NEW COLOR
        } else if (mood.equals(getString(R.string.mood_anxious))) {
            return "#C0CA33"; // Yellow-Green (e.g., Lime-Green) ⭐️ NEW COLOR
        } else {
            return "#FFFFFF"; // White
        }
    }
}