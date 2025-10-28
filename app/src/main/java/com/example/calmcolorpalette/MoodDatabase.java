package com.example.calmcolorpalette;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

// ⭐️ CRITICAL FIX: Version must be incremented from 1 to 2
@Database(entities = {MoodEntry.class}, version = 2, exportSchema = false)
public abstract class MoodDatabase extends RoomDatabase {

    private static MoodDatabase instance;

    public abstract MoodDao moodDao();

    public static synchronized MoodDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            MoodDatabase.class, "mood_database")
                    // ⭐️ FIX: fallbackToDestructiveMigration will wipe old data
                    // and rebuild the database with the new 'timestamp' column.
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}