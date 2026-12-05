package com.example.chatapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

/**
 * Allows users to search for another registered ChatApp user.
 */
public class AddChatPartnerActivity extends AppCompatActivity {

    private EditText etPartnerEmail;
    private Button btnFindPartner;
    private Button btnCancelAddPartner;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    /**
     * Initializes the Add Chat Partner screen.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_chat_partner);

        // Connect XML elements to Java
        etPartnerEmail = findViewById(R.id.etPartnerEmail);
        btnFindPartner = findViewById(R.id.btnFindPartner);
        btnCancelAddPartner = findViewById(R.id.btnCancelAddPartner);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Search for a chat partner
        btnFindPartner.setOnClickListener(v -> findPartner());

        // Return to the previous screen
        btnCancelAddPartner.setOnClickListener(v -> finish());
    }
    /**
     * Searches for a registered user and saves them as a chat partner.
     */
    private void findPartner() {
        String partnerEmail = etPartnerEmail.getText()
                .toString()
                .trim()
                .toLowerCase(java.util.Locale.ROOT);

        if (partnerEmail.isEmpty()) {
            Toast.makeText(this, "Please enter an email address.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Please sign in first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String currentUserId =
                FirebaseAuth.getInstance().getCurrentUser().getUid();

        String lookupId = EmailLookupHelper.hashEmail(partnerEmail);

        db.collection(Constants.EMAIL_LOOKUP_COLLECTION)
                .document(lookupId)
                .get()
                .addOnSuccessListener(lookupDocument -> {

                    if (!lookupDocument.exists()) {
                        Toast.makeText(this, "No user found with that email.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String partnerId = lookupDocument.getString("userId");

                    if (partnerId == null || partnerId.isEmpty()) {
                        Toast.makeText(this, "Unable to find that user.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (partnerId.equals(currentUserId)) {
                        Toast.makeText(this, "You cannot add yourself.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    db.collection(Constants.USERS_COLLECTION)
                            .document(partnerId)
                            .get()
                            .addOnSuccessListener(profileDocument -> {

                                if (!profileDocument.exists()) {
                                    Toast.makeText(this,
                                            "User profile is unavailable.",
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                String firstName =
                                        profileDocument.getString("firstName");
                                String lastName =
                                        profileDocument.getString("lastName");
                                String email =
                                        profileDocument.getString("email");

                                if (email == null ||
                                        !email.trim().toLowerCase(
                                                java.util.Locale.ROOT
                                        ).equals(partnerEmail)) {
                                    Toast.makeText(this,
                                            "No user found with that email.",
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                Map<String, Object> contact =
                                        new HashMap<>();

                                contact.put("userId", partnerId);
                                contact.put("firstName",
                                        firstName == null ? "" : firstName);
                                contact.put("lastName",
                                        lastName == null ? "" : lastName);
                                contact.put("email", email);
                                contact.put("addedAt",
                                        FieldValue.serverTimestamp());

                                db.collection(Constants.USERS_COLLECTION)
                                        .document(currentUserId)
                                        .collection(Constants.CONTACTS_COLLECTION)
                                        .document(partnerId)
                                        .get()
                                        .addOnSuccessListener(contactDocument -> {

                                            if (contactDocument.exists()) {
                                                Toast.makeText(this,
                                                        "This user is already in your contacts.",
                                                        Toast.LENGTH_SHORT).show();
                                                return;
                                            }

                                            db.collection(Constants.USERS_COLLECTION)
                                                    .document(currentUserId)
                                                    .collection(Constants.CONTACTS_COLLECTION)
                                                    .document(partnerId)
                                                    .set(contact)
                                                    .addOnSuccessListener(unused ->
                                                            Toast.makeText(this,
                                                                    "Contact added successfully!",
                                                                    Toast.LENGTH_SHORT).show())
                                                    .addOnFailureListener(e ->
                                                            Toast.makeText(this,
                                                                    "Failed to add contact: "
                                                                            + e.getMessage(),
                                                                    Toast.LENGTH_LONG).show());
                                        })
                                        .addOnFailureListener(e ->
                                                Toast.makeText(this,
                                                        "Could not check contacts: "
                                                                + e.getMessage(),
                                                        Toast.LENGTH_LONG).show());
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Could not load user profile: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "User search failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}
