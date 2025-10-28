package com.example.calmcolorpalette;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

// FIX: Extend BaseActivity for Localization
public class ForgotPasswordActivity extends BaseActivity {

    private EditText etResetEmail;
    private Button btnSendResetLink;
    private TextView tvBackToLogin;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        mAuth = FirebaseAuth.getInstance();

        etResetEmail = findViewById(R.id.etResetEmail);
        btnSendResetLink = findViewById(R.id.btnSendResetLink);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnSendResetLink.setOnClickListener(v -> sendPasswordReset());

        // Assuming R.string.back_to_login exists
        // FIX: Use localized string for back to login text
        tvBackToLogin.setText(getString(R.string.back_to_login));
        tvBackToLogin.setOnClickListener(v -> {
            finish(); // Close this activity and return to LoginActivity
        });
    }

    private void sendPasswordReset() {
        String email = etResetEmail.getText().toString().trim();

        if (email.isEmpty()) {
            // FIX: Localize the error message
            etResetEmail.setError(getString(R.string.error_email_required));
            etResetEmail.requestFocus();
            return;
        }

        // FIX: Localize the sending message
        String sendingMessage = getString(R.string.toast_sending_reset_link) + email + "...";
        Toast.makeText(this, sendingMessage, Toast.LENGTH_SHORT).show();

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // FIX: Localize the success message
                        Toast.makeText(ForgotPasswordActivity.this,
                                getString(R.string.toast_reset_link_sent),
                                Toast.LENGTH_LONG).show();
                        // Navigate back to login after successful sending
                        finish();
                    } else {
                        // IMPROVED ERROR HANDLING and LOCALIZATION
                        String localizedError;
                        if (task.getException() instanceof FirebaseAuthInvalidUserException) {
                            // The user's email is not found in Firebase (localize this specific error)
                            localizedError = getString(R.string.error_user_not_found);
                        } else {
                            // General Firebase error (localize a general failure message)
                            localizedError = getString(R.string.error_failed_to_send_reset_email);
                            // Optionally, log the actual Firebase error for debugging
                            // Log.e("ForgotPwd", "Firebase Error: " + task.getException().getMessage());
                        }

                        Toast.makeText(ForgotPasswordActivity.this,
                                localizedError,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}