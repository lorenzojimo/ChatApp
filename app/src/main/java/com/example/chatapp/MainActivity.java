package com.example.chatapp;

import android.os.Bundle;
import android.util.Log;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnSignIn;
    private TextView tvGoToSignUp;
    private FirebaseAuth mAuth;

    /**
     * Initializes the login screen and Firebase Authentication.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        mAuth = FirebaseAuth.getInstance();

        // Connect XML elements to Java
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvGoToSignUp = findViewById(R.id.tvGoToSignUp);

        // Handle Sign In button
        btnSignIn.setOnClickListener(v -> signInUser());

        // Open the registration screen
        tvGoToSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,
                    SignUpActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Signs in an existing user using Firebase Authentication.
     */
    private void signInUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Please enter your email and password.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this,
                                "Sign in successful!",
                                Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this,
                                ChatHomeActivity.class);
                        startActivity(intent);
                        finish();

                        Log.d("FirebaseAuth",
                                "User signed in successfully.");
                    } else {
                        Toast.makeText(this,
                                "Sign in failed: "
                                        + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();

                        Log.e("FirebaseAuth",
                                "Sign in failed.", task.getException());
                    }
                });
    }
}