package com.example.chatapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;
import android.content.Intent;
import android.widget.ImageView;
import android.content.SharedPreferences;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    private ImageView ivProfileImage;
    private Button btnAddImage;
    private Uri selectedImageUri;
    private ActivityResultLauncher<String[]> imagePickerLauncher;
    private EditText etSignUpEmail, etSignUpPassword;
    private EditText etConfirmPassword;
    private EditText etName;
    private Button btnSignUp;
    private TextView tvGoToSignIn;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    /**
     * Initializes the registration screen and Firebase services.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        // Connect profile image views
        ivProfileImage = findViewById(R.id.ivProfileImage);
        btnAddImage = findViewById(R.id.btnAddImage);

// Initialize Android image picker
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;

                        getContentResolver().takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );

                        ivProfileImage.setImageURI(uri);
                    }
                }
        );

// Open image picker when Add Image is clicked
        btnAddImage.setOnClickListener(v ->
                imagePickerLauncher.launch(new String[]{"image/*"})
        );

        // Initialize Firebase services
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Connect XML elements to Java
        etName = findViewById(R.id.etName);
        etSignUpEmail = findViewById(R.id.etSignUpEmail);
        etSignUpPassword = findViewById(R.id.etSignUpPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnSignUp = findViewById(R.id.btnSignUp);
        tvGoToSignIn = findViewById(R.id.tvGoToSignIn);

        // Register button
        btnSignUp.setOnClickListener(v -> registerUser());

        // Return to Sign In screen
        tvGoToSignIn.setOnClickListener(v -> finish());
    }

    /**
     * Validates the registration information and creates a Firebase account.
     */
    private void registerUser() {

        String fullName = etName.getText().toString().trim();

        String[] nameParts = fullName.split("\\s+", 2);

        String firstName = nameParts[0];
        String lastName = nameParts.length > 1 ? nameParts[1] : "";
        String email = etSignUpEmail.getText()
                .toString().trim().toLowerCase();
        String password = etSignUpPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // Check for empty fields
        if (fullName.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {

            Toast.makeText(this, "Please complete all fields.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Check password length
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Check password confirmation
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Create Firebase Authentication account
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        String userId = mAuth.getCurrentUser().getUid();

                        // Prepare user profile information
                        Map<String, Object> user = new HashMap<>();
                        user.put("userId", userId);
                        user.put("firstName", firstName);
                        user.put("lastName", lastName);
                        user.put("email", email);
                        user.put("createdAt", FieldValue.serverTimestamp());
                        // Prepare the email lookup document
                        Map<String, Object> emailLookup = new HashMap<>();
                        emailLookup.put("userId", userId);

// Save profile and email lookup together
                        WriteBatch batch = db.batch();

                        batch.set(
                                db.collection(Constants.USERS_COLLECTION)
                                        .document(userId),
                                user
                        );

                        batch.set(
                                db.collection(Constants.EMAIL_LOOKUP_COLLECTION)
                                        .document(EmailLookupHelper.hashEmail(email)),
                                emailLookup
                        );

                        batch.commit()
                                .addOnSuccessListener(unused -> {

                                    // Save the selected profile image URI locally.
                                    if (selectedImageUri != null) {

                                        SharedPreferences preferences =
                                                getSharedPreferences("ChatAppPrefs", MODE_PRIVATE);

                                        preferences.edit()
                                                .putString("profile_image_" + userId,
                                                        selectedImageUri.toString())
                                                .apply();
                                    }

                                    Toast.makeText(this,
                                            "Account created successfully!",
                                            Toast.LENGTH_SHORT).show();

                                    finish();
                                })
                                .addOnFailureListener(e -> {

                                    Toast.makeText(this,
                                            "Account created, but profile saving failed: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });



                    } else {
                        Toast.makeText(this,
                                "Registration failed: "
                                        + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}