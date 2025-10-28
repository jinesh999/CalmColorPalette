package com.example.calmcolorpalette;

import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;

/**
 * All Activities should inherit from BaseActivity to ensure the current language preference is applied.
 */
public class BaseActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {
        // Apply the saved language preference to the activity's context
        // This calls the fixed LocalizationHelper.onAttach
        super.attachBaseContext(LocalizationHelper.onAttach(newBase));
    }
}