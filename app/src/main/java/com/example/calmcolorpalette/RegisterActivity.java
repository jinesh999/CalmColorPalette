package com.example.calmcolorpalette;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";
    private EditText etFullName, etAddress, etRegEmail, etRegPassword;
    private Button btnCompleteRegistration;
    private TextView tvAlreadyRegistered;

    private FirebaseAuth mAuth;
    private FirebaseFirestore dbFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        dbFirestore = FirebaseFirestore.getInstance();

        // Initialize Views
        etFullName = findViewById(R.id.etFullName);
        etAddress = findViewById(R.id.etAddress);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        btnCompleteRegistration = findViewById(R.id.btnCompleteRegistration);
        tvAlreadyRegistered = findViewById(R.id.tvAlreadyRegistered);

        // Set Click Listeners
        btnCompleteRegistration.setOnClickListener(v -> attemptRegistration());

        tvAlreadyRegistered.setOnClickListener(v -> {
            // Go back to Login screen
            finish();
        });
    }

    private void attemptRegistration() {
        String fullName = etFullName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String email = etRegEmail.getText().toString().trim();
        String password = etRegPassword.getText().toString().trim();

        if (fullName.isEmpty() || address.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all details.", Toast.LENGTH_LONG).show();
            return;
        }

        if (password.length() < 6) {
            etRegPassword.setError("Password must be at least 6 characters.");
            etRegPassword.requestFocus();
            return;
        }

        Toast.makeText(this, "Registering user...", Toast.LENGTH_SHORT).show();

        // 1. Create user with Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "createUserWithEmail:success");
                        // 2. Save additional data to Firestore
                        saveUserData(fullName, address, email);

                        // 3. Navigate to main activity
                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                        finish();
                    } else {
                        // Registration failed
                        Log.w(TAG, "createUserWithEmail:failure", task.getException());
                        Toast.makeText(RegisterActivity.this,
                                "Registration failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Function to save Name and Address to Firestore
    private void saveUserData(String fullName, String address, String email) {
        String userId = mAuth.getCurrentUser().getUid();
        Map<String, Object> userData = new HashMap<>();
        userData.put("email", email);
        userData.put("fullName", fullName);
        userData.put("address", address); // ⭐️ Important for Maps feature
        userData.put("creationDate", new Date());

        dbFirestore.collection("users").document(userId)
                .set(userData)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "User data saved to Firestore"))
                .addOnFailureListener(e -> Log.w(TAG, "Error saving user data", e));
    }
}