package com.example.calmcolorpalette;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

// Inherit from BaseActivity so localization logic is applied
public class SettingsActivity extends BaseActivity {

    private Button btnEnglish;
    private Button btnHindi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure you have R.layout.activity_settings created (as provided in the previous step)
        setContentView(R.layout.activity_settings);

        // 1. Initialize Buttons
        btnEnglish = findViewById(R.id.btn_english);
        btnHindi = findViewById(R.id.btn_hindi);

        // 2. Set Click Listener for English
        btnEnglish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Set Locale to 'en' (English)
                setLocale("en");
            }
        });

        // 3. Set Click Listener for Hindi
        btnHindi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Set Locale to 'hi' (Hindi)
                setLocale("hi");
            }
        });
    }

    /**
     * Uses LocalizationHelper to change the language, saves it to SharedPreferences,
     * and restarts the app's main screen (MainActivity) to apply the change immediately.
     */
    private void setLocale(String lang) {
        // Save the new language ('en' or 'hi') and update the app's configuration
        LocalizationHelper.setLocale(this, lang);

        // Restart MainActivity using a clean Intent to force the app to reload
        // all UI elements with the new language.
        Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        // Finish the current SettingsActivity
        finish();
    }
}