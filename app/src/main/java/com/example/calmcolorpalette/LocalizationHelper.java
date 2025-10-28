package com.example.calmcolorpalette;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import java.util.Locale;

public class LocalizationHelper {

    private static final String SELECTED_LANGUAGE = "Locale.Helper.Selected.Language";
    private static final String PREF_NAME = "LanguagePrefs";

    // 1. Persist the language preference
    public static void setLocale(Context context, String language) {
        persistLanguage(context, language);
        // When setting locale, we rely on the Activity restart (in SettingsActivity) to apply the new context.
    }

    // 2. Load the preferred language when the app starts
    public static Context onAttach(Context context) {
        String language = getPersistedLanguage(context);
        return updateResources(context, language);
    }

    // 3. Get the currently active language code
    public static String getLanguage(Context context) {
        return getPersistedLanguage(context);
    }

    private static String getPersistedLanguage(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        // Default to English ("en") if no preference is found
        return preferences.getString(SELECTED_LANGUAGE, "en");
    }

    private static void persistLanguage(Context context, String language) {
        SharedPreferences preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(SELECTED_LANGUAGE, language);
        editor.apply();
    }

    /**
     * Ensures correct context wrapping for modern Android versions.
     */
    private static Context updateResources(Context context, String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);

        // Get the current configuration
        Configuration configuration = context.getResources().getConfiguration();

        // Use the modern API to set the locale and return the new context wrapper
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(locale);
            // This is critical when called from attachBaseContext
            return context.createConfigurationContext(configuration);
        } else {
            // Deprecated approach for older APIs
            configuration.locale = locale;
            Resources resources = context.getResources();
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            return context;
        }
    }

    /**
     * Translates the mood name (used internally, e.g., "Happy") into the user's selected language.
     * This is essential for features like PDF generation and Calendar view.
     */
    public static String getLocalizedMoodName(Context context, String englishMood) {
        int resourceId = 0;
        switch (englishMood) {
            case "Happy":
                resourceId = R.string.mood_happy;
                break;
            case "Calm":
                resourceId = R.string.mood_calm;
                break;
            case "Stressed":
                resourceId = R.string.mood_stressed;
                break;
            case "Low":
                resourceId = R.string.mood_low;
                break;
            case "Energized":
                resourceId = R.string.mood_energized;
                break;
            case "Romantic":
                resourceId = R.string.mood_romantic;
                break;
            case "Motivated":
                resourceId = R.string.mood_motivated;
                break;
            case "Anxious":
                resourceId = R.string.mood_anxious;
                break;
            default:
                return englishMood; // Return original if not found
        }

        try {
            // Get the localized string from the resources based on the context's current locale
            return context.getString(resourceId);
        } catch (Exception e) {
            // Log error if resource is missing, but fallback to English mood name
            return englishMood;
        }
    }
}
