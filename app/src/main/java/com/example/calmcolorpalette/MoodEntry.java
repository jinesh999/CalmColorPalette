package com.example.calmcolorpalette;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mood_table")
public class MoodEntry {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String date; // Stores only the date (e.g., "2025-10-18")
    private long timestamp; // ⭐️ NEW: Stores the exact time (milliseconds)
    private String mood;
    private String colorCode;

    // ⭐️ UPDATED Constructor to include the timestamp
    public MoodEntry(String date, long timestamp, String mood, String colorCode) {
        this.date = date;
        this.timestamp = timestamp;
        this.mood = mood;
        this.colorCode = colorCode;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDate() { return date; }
    public long getTimestamp() { return timestamp; } // ⭐️ NEW Getter
    public String getMood() { return mood; }
    public String getColorCode() { return colorCode; }

    // NOTE: You will need to bump the database version number for these changes to take effect!
}