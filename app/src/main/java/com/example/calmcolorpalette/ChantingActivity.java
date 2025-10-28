package com.example.calmcolorpalette;

// ⭐️ CRITICAL FIX: Changed from AppCompatActivity to BaseActivity
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import android.view.ViewGroup;
import java.util.concurrent.TimeUnit;
import java.util.Locale;

// ⭐️ FIX: Extending BaseActivity
public class ChantingActivity extends BaseActivity {

    private MediaPlayer mediaPlayer;
    private Button btnToggleChanting;
    private RadioGroup rgDuration;
    private TextView tvChantingTimer;
    private View vChantingColorFill;
    private CountDownTimer countDownTimer;
    private boolean isPlaying = false;
    private int selectedDurationMinutes = 15;
    private long totalDurationMillis = TimeUnit.MINUTES.toMillis(15);
    private long timeRemainingMillis = totalDurationMillis;

    // Resource IDs for audio (Assuming R.raw has these files)
    private final int RES_15_MIN = R.raw.om_chanting_15min;
    private final int RES_30_MIN = R.raw.om_chanting_30min;
    private int selectedAudioResourceId = RES_15_MIN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chanting);

        btnToggleChanting = findViewById(R.id.btnToggleChanting);
        rgDuration = findViewById(R.id.rgChantingDuration);

        tvChantingTimer = findViewById(R.id.tvChantingTimer);
        vChantingColorFill = findViewById(R.id.vChantingColorFill);

        // Initialize duration listener
        rgDuration.setOnCheckedChangeListener((group, checkedId) -> {
            stopChantingSession(); // Stop current session

            if (checkedId == R.id.rb15min) {
                selectedDurationMinutes = 15;
                selectedAudioResourceId = RES_15_MIN;
            } else if (checkedId == R.id.rb30min) {
                selectedDurationMinutes = 30;
                selectedAudioResourceId = RES_30_MIN;
            }

            // Reset time and UI
            totalDurationMillis = TimeUnit.MINUTES.toMillis(selectedDurationMinutes);
            timeRemainingMillis = totalDurationMillis;

            initializeMediaPlayer(selectedAudioResourceId);
            updateProgressUI(totalDurationMillis, totalDurationMillis);
            // ⭐️ FIX: Localizing button text
            btnToggleChanting.setText(getString(R.string.start_chanting_button));
        });

        // Set initial state
        initializeMediaPlayer(selectedAudioResourceId);
        updateProgressUI(totalDurationMillis, totalDurationMillis);
        btnToggleChanting.setOnClickListener(v -> toggleChanting());
    }

    // Timer Implementation
    private void startTimer(long durationMillis) {
        if (countDownTimer != null) countDownTimer.cancel();

        // Timer runs every 100 milliseconds for smoother progress update
        countDownTimer = new CountDownTimer(durationMillis, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemainingMillis = millisUntilFinished;
                updateProgressUI(millisUntilFinished, totalDurationMillis);
            }

            @Override
            public void onFinish() {
                stopChantingSession();
                // ⭐️ FIX: Localizing button text
                btnToggleChanting.setText(getString(R.string.start_chanting_button));
                // ⭐️ FIX: Localizing Toast message
                Toast.makeText(ChantingActivity.this, getString(R.string.chanting_completed_toast), Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    /**
     * Updates the TextView and the visual color fill effect based on time remaining.
     */
    private void updateProgressUI(long remainingMillis, long totalDuration) {
        // 1. Update Timer Text (Only update every second for clarity)
        if (remainingMillis % 1000 < 100) {
            String hms = String.format(Locale.getDefault(), "%02d:%02d:%02d",
                    TimeUnit.MILLISECONDS.toHours(remainingMillis),
                    TimeUnit.MILLISECONDS.toMinutes(remainingMillis) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remainingMillis)),
                    TimeUnit.MILLISECONDS.toSeconds(remainingMillis) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(remainingMillis)));
            // ⭐️ FIX: Localizing "Time Remaining: " text
            tvChantingTimer.setText(getString(R.string.time_remaining_label) + " " + hms);
        }

        // 2. Update Color Fill Effect (Filling the View from bottom to top)
        // Percentage of time ELAPSED (0.0 to 1.0)
        double progressRatio = 1.0 - ((double) remainingMillis / totalDuration);

        // Get the total height of the parent FrameLayout (the 120dp area)
        // We ensure the View is laid out before calculating height.
        if (vChantingColorFill.getParent() != null) {
            View parent = (View) vChantingColorFill.getParent();
            int parentHeight = parent.getHeight();

            // Calculate new height for the fill view
            int newHeight = (int) (parentHeight * progressRatio);

            // Apply the new height
            ViewGroup.LayoutParams params = vChantingColorFill.getLayoutParams();
            params.height = newHeight;
            vChantingColorFill.setLayoutParams(params);
        }
    }

    private void stopChantingSession() {
        if (countDownTimer != null) countDownTimer.cancel();
        stopAndReleaseMedia();
        isPlaying = false;
        // Reset color fill visually when session stops
        updateProgressUI(totalDurationMillis, totalDurationMillis);
    }

    private void initializeMediaPlayer(int resourceId) {
        stopAndReleaseMedia();
        try {
            mediaPlayer = MediaPlayer.create(this, resourceId);
            mediaPlayer.setLooping(false);
        } catch (Exception e) {
            // ⭐️ FIX: Localizing Toast message
            Toast.makeText(this, getString(R.string.chanting_audio_error), Toast.LENGTH_LONG).show();
            btnToggleChanting.setEnabled(false);
        }
    }

    private void toggleChanting() {
        if (mediaPlayer == null) {
            initializeMediaPlayer(selectedAudioResourceId);
            if (mediaPlayer == null) return;
        }

        if (isPlaying) {
            // Pause playback and Timer
            mediaPlayer.pause();
            if (countDownTimer != null) countDownTimer.cancel();
            // ⭐️ FIX: Localizing button text
            btnToggleChanting.setText(getString(R.string.resume_chanting_button));
            // ⭐️ FIX: Localizing Toast message
            Toast.makeText(this, getString(R.string.chanting_paused_toast), Toast.LENGTH_SHORT).show();
        } else {
            // Start playback and Timer

            // Check if audio finished or if we are starting fresh
            if (mediaPlayer.getCurrentPosition() >= mediaPlayer.getDuration() - 1000) {
                mediaPlayer.seekTo(0);
                // If starting fresh, reset timer to full duration
                timeRemainingMillis = totalDurationMillis;
            }

            mediaPlayer.start();
            startTimer(timeRemainingMillis);
            // ⭐️ FIX: Localizing button text
            btnToggleChanting.setText(getString(R.string.pause_chanting_button));
            // ⭐️ FIX: Localizing Toast message
            Toast.makeText(this, getString(R.string.chanting_started_toast), Toast.LENGTH_LONG).show();
        }
        isPlaying = !isPlaying;
    }

    private void stopAndReleaseMedia() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        isPlaying = false;
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopChantingSession();
        // Reset time for next session's start
        timeRemainingMillis = totalDurationMillis;
    }
}