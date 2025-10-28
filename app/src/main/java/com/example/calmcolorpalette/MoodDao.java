package com.example.calmcolorpalette;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MoodDao {
    @Insert
    void insert(MoodEntry moodEntry);

    // Get all moods, newest first, ordered by timestamp
    @Query("SELECT * FROM mood_table ORDER BY timestamp DESC") // ⭐️ CHANGED to order by timestamp
    List<MoodEntry> getAllMoods();

    // Get moods from the last 7 days (for weekly report/chart), ordered by timestamp
    @Query("SELECT * FROM mood_table WHERE date >= :sevenDaysAgo ORDER BY timestamp DESC") // ⭐️ CHANGED to order by timestamp
    List<MoodEntry> getLastSevenDaysMoods(String sevenDaysAgo);

    // Fetches ALL moods for a specific date, ordered by time.
    @Query("SELECT * FROM mood_table WHERE date = :date ORDER BY timestamp DESC") // ⭐️ CHANGED to order by timestamp
    List<MoodEntry> getMoodsByDate(String date);

    // ⭐️ REMOVED: getMoodsCountByDate() is no longer needed since we allow multiple entries.
    // Ensure you remove this method from your actual MoodDao.java file.
}