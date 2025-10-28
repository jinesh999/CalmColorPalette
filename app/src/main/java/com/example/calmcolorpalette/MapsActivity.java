package com.example.calmcolorpalette;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MapsActivity extends BaseActivity {

    private EditText etSearchTerm;
    private Button btnSearchMap;
    private Button btnSearchTemple, btnSearchMeditation, btnSearchNature;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        etSearchTerm = findViewById(R.id.etSearchTerm);
        btnSearchMap = findViewById(R.id.btnSearchMap);

        btnSearchTemple = findViewById(R.id.btnSearchTemple);
        btnSearchMeditation = findViewById(R.id.btnSearchMeditation);
        btnSearchNature = findViewById(R.id.btnSearchNature);

        btnSearchMap.setOnClickListener(v -> searchMaps(etSearchTerm.getText().toString().trim()));

        // Listeners correctly use localized strings as the search term
        btnSearchTemple.setOnClickListener(v -> searchMaps(getString(R.string.search_temple)));
        btnSearchMeditation.setOnClickListener(v -> searchMaps(getString(R.string.search_meditation)));
        btnSearchNature.setOnClickListener(v -> searchMaps(getString(R.string.search_nature_spots)));
    }

    /**
     * Prepares the search query and launches an external Intent to open Google Maps or a map app.
     */
    private void searchMaps(String searchTerm) {
        if (searchTerm.isEmpty()) {
            // ⭐️ FIX: Localize Toast message
            Toast.makeText(this, getString(R.string.map_search_empty_toast), Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Ensure search term is URL encoded for safety
            String encodedSearchTerm = URLEncoder.encode(searchTerm, StandardCharsets.UTF_8.toString());
            // Standard Geo URI for location search
            String uri = "geo:0,0?q=" + encodedSearchTerm;

            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));

            // Set package to explicitly target Google Maps for a better UX, but this is optional.
            // mapIntent.setPackage("com.google.android.apps.maps");

            // Check if any app can handle this Intent
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                // ⭐️ FIX: Localize Toast message
                Toast.makeText(this, getString(R.string.map_app_not_found_toast), Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            // Catch encoding or general Intent launch failures
            Toast.makeText(this, getString(R.string.map_search_error_toast), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}