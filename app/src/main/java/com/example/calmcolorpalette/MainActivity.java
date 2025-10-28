package com.example.calmcolorpalette;

import androidx.core.content.FileProvider;
import android.content.Intent;
import android.os.Bundle;
import android.view.View; // Needed for View.OnClickListener
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri; // Needed for FileProvider URI

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.io.File;

// ⭐️ CRITICAL FIX: Ensures localization applies to this Activity
public class MainActivity extends BaseActivity {

    Button btnAddMood, btnCalendar, btnWeekly, btnSendReport, btnMusic, btnLogout, btnOmChanting, btnMaps, btnSettings;
    TextView tvUserDetails;
    MoodDatabase db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        // Ensure user is logged in
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        db = MoodDatabase.getInstance(this);

        // Find Views
        // Note: Make sure R.id.btnSettings is present in activity_main.xml
        tvUserDetails = findViewById(R.id.tvUserDetails);
        btnAddMood = findViewById(R.id.btnAddMood);
        btnCalendar = findViewById(R.id.btnCalendar);
        btnWeekly = findViewById(R.id.btnWeekly);
        btnSendReport = findViewById(R.id.btnSendReport);
        btnMusic = findViewById(R.id.btnMusic);
        btnLogout = findViewById(R.id.btnLogout);
        btnOmChanting = findViewById(R.id.btnOmChanting);
        btnMaps = findViewById(R.id.btnMaps);
        btnSettings = findViewById(R.id.btnSettings);

        displayUserDetails(mAuth.getCurrentUser());

        // Set Click Listeners
        btnAddMood.setOnClickListener(v -> startActivity(new Intent(this, AddMoodActivity.class)));
        btnCalendar.setOnClickListener(v -> startActivity(new Intent(this, CalendarActivity.class)));
        btnWeekly.setOnClickListener(v -> startActivity(new Intent(this, WeeklyChartActivity.class)));

        // PDF Report and Email Share
        btnSendReport.setOnClickListener(v -> sendMoodReport());
        btnMusic.setOnClickListener(v -> startMusicActivity());

        btnLogout.setOnClickListener(v -> logoutUser());
        btnOmChanting.setOnClickListener(v -> startActivity(new Intent(this, ChantingActivity.class)));
        btnMaps.setOnClickListener(v -> startActivity(new Intent(this, MapsActivity.class)));

        // Settings Button Listener (Directly launching SettingsActivity)
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                startActivity(intent);
            });
        }
    }

    //----------------------------------------------------------------------------------
    // Report Sending Logic
    //----------------------------------------------------------------------------------

    /**
     * Handles the process of generating a PDF report for the last 7 days and launching the email Intent.
     */
    private void sendMoodReport() {
        long sevenDaysAgoMillis = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7);
        String sevenDaysAgo = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date(sevenDaysAgoMillis));
        List<MoodEntry> recentMoods = db.moodDao().getLastSevenDaysMoods(sevenDaysAgo);

        if (recentMoods.isEmpty()) {
            Toast.makeText(this, "No mood data found for the last 7 days to generate a report.", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Generating PDF Report...", Toast.LENGTH_SHORT).show();

        // 3. Generate the PDF Report
        File pdfFile = PdfGenerator.generatePdfReport(this, recentMoods);

        if (pdfFile != null) {
            // Launch Email Intent with PDF Attachment
            launchEmailIntent(pdfFile);
        } else {
            Toast.makeText(this, "Failed to generate PDF report. Check logs for details.", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Launches a share intent allowing the user to send the generated PDF via Gmail or other apps.
     * @param pdfFile The generated PDF File object.
     */
    private void launchEmailIntent(File pdfFile) {
        try {
            // Get the URI for the file using the FileProvider
            Uri pdfUri = FileProvider.getUriForFile(
                    this,
                    // IMPORTANT: This must match the 'android:authorities' in your AndroidManifest.xml
                    getPackageName() + ".fileprovider",
                    pdfFile);

            String recipient = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getEmail() : "";

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/pdf");

            // Set recipient if logged in
            if (!recipient.isEmpty()) {
                intent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipient});
            }

            intent.putExtra(Intent.EXTRA_SUBJECT, "Calm Color Palette: Weekly Mood Report (PDF Attached)");
            intent.putExtra(Intent.EXTRA_TEXT, "Dear User,\n\nPlease find attached your weekly mood report in PDF format.\n\nKeep tracking your moods!");

            // Add the PDF URI as an attachment
            intent.putExtra(Intent.EXTRA_STREAM, pdfUri);

            // Grant temporary read permission to the receiving app (CRITICAL for FileProvider)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(intent, "Send report via..."));

            Toast.makeText(this, "Email client opened with PDF attachment.", Toast.LENGTH_LONG).show();

        } catch (IllegalArgumentException e) {
            // This usually happens if FileProvider setup is missing or authority name is wrong.
            Toast.makeText(this, "File Provider Error: Cannot share file. Check FileProvider setup.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to open email client.", Toast.LENGTH_SHORT).show();
        }
    }

    //----------------------------------------------------------------------------------
    // Utility Methods
    //----------------------------------------------------------------------------------

    private void startMusicActivity() {
        // Here you might get the current/last logged mood, but for now, hardcode 'Calm'
        String currentMood = "Calm";
        Intent intent = new Intent(this, MusicActivity.class);
        intent.putExtra("MOOD", currentMood);
        startActivity(intent);
    }

    private void logoutUser() {
        mAuth.signOut();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
        Toast.makeText(this, "Logged out successfully.", Toast.LENGTH_SHORT).show();
    }

    private void displayUserDetails(FirebaseUser user) {
        if (user != null && tvUserDetails != null) {
            tvUserDetails.setText("Logged In as: " + user.getEmail());
        }
    }
}