package com.example.calmcolorpalette;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import android.content.ActivityNotFoundException;

// ⭐️ FIX: Inherit from BaseActivity for Localization
public class MusicActivity extends BaseActivity {

    private static final String TAG = "MusicActivity";

    // ⭐️ NEW: Constant for the default search query (used as a fallback)
    private static final String DEFAULT_MOOD_KEY = "Calm";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music);

        // ⭐️ TEMPORARY MOOD RETRIEVAL (To be replaced by DB/ViewModel for BEST experience)
        // For the current setup, we default to "Calm" if MOOD is not passed.
        String moodFromIntent = getIntent().getStringExtra("MOOD");
        final String currentMoodKey = (moodFromIntent == null || moodFromIntent.isEmpty()) ? DEFAULT_MOOD_KEY : moodFromIntent;
        // ⭐️ END TEMPORARY MOOD RETRIEVAL

        Button btnYoutube = findViewById(R.id.btnPlayYoutube);
        Button btnSpotify = findViewById(R.id.btnPlaySpotify);

        // ⭐️ NEW: Determine the localized search query based on the mood KEY
        final String dynamicQuery = getMusicSearchQuery(currentMoodKey);

        // Set click listeners to launch the respective intents
        btnYoutube.setOnClickListener(v -> playMusicIntent("YouTube", dynamicQuery));
        btnSpotify.setOnClickListener(v -> playMusicIntent("Spotify", dynamicQuery));

        // Display the mood suggestion to the user
        String toastMessage = getString(R.string.music_suggestion_for_mood) + dynamicQuery;
        Toast.makeText(this, toastMessage, Toast.LENGTH_LONG).show();
    }

    /**
     * Determines the search query based on the internal English mood key.
     * It uses the localized version of the final query for better results.
     */
    private String getMusicSearchQuery(String userMoodKey) {
        String finalSearchTerm; // The English key for the music type we want

        // 1. Determine the desired type of music based on the user's mood key
        switch (userMoodKey) {
            case "Stressed":
            case "Anxious":
                // For negative moods, suggest deep calming music
                finalSearchTerm = getString(R.string.music_query_calm_therapy); // NEW STRING RESOURCE
                break;

            case "Low":
                // For low mood, suggest uplifting/motivated music
                finalSearchTerm = getString(R.string.mood_motivated); // Use motivated query
                break;

            case "Happy":
            case "Energized":
                // For high energy, suggest upbeat music
                finalSearchTerm = getString(R.string.music_query_upbeat_bollywood); // NEW STRING RESOURCE
                break;

            case "Calm":
            case "Romantic":
            case "Motivated":
            default:
                // For neutral/calm moods, use the default calm query
                finalSearchTerm = getString(R.string.music_query_calm_ambient); // NEW STRING RESOURCE
                break;
        }

        // 2. Combine with "Bollywood songs" and encode for URL
        String baseQuery = LocalizationHelper.getLocalizedMoodName(this, finalSearchTerm) + " Bollywood songs";
        return Uri.encode(baseQuery);
    }


    /**
     * Attempts to launch an external music app or browser based on the service and query.
     */
    private void playMusicIntent(String service, String encodedQuery) {
        if (encodedQuery.isEmpty()) return;

        if (service.equals("YouTube")) {
            // YouTube search URL
            // Using "results?search_query=" for a general search in browser/app
            String youtubeUrl = "https://www.youtube.com/results?search_query=" + encodedQuery;
            launchWebIntent(youtubeUrl, "YouTube");

        } else if (service.equals("Spotify")) {
            // Spotify App Intent (Using spotify URI scheme: spotify:search:query)
            String spotifyUri = "spotify:search:" + encodedQuery;

            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(spotifyUri));

                // Spotify uses its own package name, but it's best not to hardcode it.
                // We rely on the URI scheme to launch the app directly.
                startActivity(intent);

            } catch (ActivityNotFoundException e) {
                // If Spotify app is not installed or deep link fails, use the web link as a fallback
                String spotifyWebUrl = "https://open.spotify.com/search/" + encodedQuery;
                launchWebIntent(spotifyWebUrl, "Spotify Web");
            }
        }
    }

    /**
     * Launches a URL in the default web browser.
     */
    private void launchWebIntent(String url, String serviceName) {
        try {
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(webIntent);
        } catch (ActivityNotFoundException e) {
            // ⭐️ FIX: Localize the fallback toast message
            Toast.makeText(this, getString(R.string.error_no_browser_found) + " " + serviceName, Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Failed to open " + serviceName + " in browser.", e);
        }
    }

    // ⭐️ The launchAppIntent method is no longer needed since we handle the Spotify
    // deep link logic directly in playMusicIntent.
}