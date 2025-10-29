package com.example.calmcolorpalette;

import android.os.Bundle;
import android.widget.*;
import java.io.File;
import java.util.*;

// FIX: Changed from AppCompatActivity to BaseActivity for Localization
public class SendReportActivity extends BaseActivity {

    EditText emailInput;
    Button sendButton;
    MoodDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_report);

        emailInput = findViewById(R.id.emailInput);
        sendButton = findViewById(R.id.btnSendEmail);
        // Assuming MoodDatabase.getInstance(this) works
        db = MoodDatabase.getInstance(this);

        // Set localized button text (assuming you have R.string.share_report_button)
        sendButton.setText(getString(R.string.share_report_button));

        sendButton.setOnClickListener(v -> {
            String toEmail = emailInput.getText().toString().trim();
            if (toEmail.isEmpty()) {
                // Localize error message
                Toast.makeText(this, getString(R.string.error_email_required), Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Get mood data (using getAllMoods() as per your original code)
            List<MoodEntry> moods = db.moodDao().getAllMoods();

            if (moods.isEmpty()) {
                Toast.makeText(this, getString(R.string.no_data_to_share_toast), Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. Generate PDF (PdfGenerator handles localization via localized context)
            File pdfFile = PdfGenerator.generatePdfReport(this, moods);

            if (pdfFile != null) {
                // 3. Send PDF via Email (Calls SharePdfHelper which is configured below to target ANY email app)
                SharePdfHelper.shareFile(this, pdfFile, toEmail, getString(R.string.report_share_subject));

            } else {
                // Localize error message
                // NOTE: Using a generic error message, please ensure R.string.pdf_error_saving is available.
                Toast.makeText(this, getString(R.string.pdf_error_saving), Toast.LENGTH_LONG).show();
            }
        });
    }
}