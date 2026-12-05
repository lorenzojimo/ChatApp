package com.example.chatapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays the home screen and the user's conversations.
 */
public class ChatHomeActivity extends AppCompatActivity {

    private ImageView ivHomeProfileImage;
    private TextView tvWelcomeUser;
    private Button btnAddChat;
    private Button btnSignOut;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private RecyclerView rvConversations;
    private List<Contact> contactList;
    private ContactAdapter contactAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_home);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        ivHomeProfileImage = findViewById(R.id.ivHomeProfileImage);
        btnAddChat = findViewById(R.id.btnAddChat);
        btnSignOut = findViewById(R.id.btnSignOut);
        rvConversations = findViewById(R.id.rvConversations);

        contactList = new ArrayList<>();
        contactAdapter = new ContactAdapter(contactList);

        rvConversations.setLayoutManager(
                new LinearLayoutManager(this)
        );
        rvConversations.setAdapter(contactAdapter);

        btnAddChat.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ChatHomeActivity.this,
                    AddChatPartnerActivity.class
            );
            startActivity(intent);
        });

        btnSignOut.setOnClickListener(v -> {
            mAuth.signOut();

            Intent intent = new Intent(
                    ChatHomeActivity.this,
                    MainActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        ivHomeProfileImage.setOnClickListener(
                v -> showAvatarPicker()
        );

        loadUserProfile();
        loadContacts();
        loadProfileImage();
    }

    /**
     * Retrieves the signed-in user's name from Cloud Firestore.
     */
    private void loadUserProfile() {

        if (mAuth.getCurrentUser() == null) {
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String firstName =
                                document.getString("firstName");

                        tvWelcomeUser.setText(
                                "Welcome, " + firstName + "!"
                        );
                    }
                });
    }

    /**
     * Loads the signed-in user's avatar from Firestore.
     */
    private void loadProfileImage() {

        if (mAuth.getCurrentUser() == null) {
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        int[] defaultAvatars = {
                R.drawable.avatar_male_1,
                R.drawable.avatar_male_2,
                R.drawable.avatar_male_3
        };

        int avatarIndex = Math.floorMod(
                userId.hashCode(),
                defaultAvatars.length
        );

        int defaultAvatar = defaultAvatars[avatarIndex];

        // Show a default avatar while Firestore loads.
        ivHomeProfileImage.setImageResource(defaultAvatar);

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        String avatarName =
                                document.getString("avatar");

                        if (avatarName != null) {

                            int avatarResource = getResources()
                                    .getIdentifier(
                                            avatarName,
                                            "drawable",
                                            getPackageName()
                                    );

                            if (avatarResource != 0) {
                                ivHomeProfileImage.setImageResource(
                                        avatarResource
                                );
                                return;
                            }
                        }
                    }

                    // Fall back to the locally saved avatar.
                    SharedPreferences preferences =
                            getSharedPreferences(
                                    "ChatAppPrefs",
                                    MODE_PRIVATE
                            );

                    int selectedAvatar = preferences.getInt(
                            "selected_avatar_" + userId,
                            0
                    );

                    if (selectedAvatar != 0) {
                        ivHomeProfileImage.setImageResource(
                                selectedAvatar
                        );
                    } else {
                        ivHomeProfileImage.setImageResource(
                                defaultAvatar
                        );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                ChatHomeActivity.this,
                                "Could not load avatar: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    /**
     * Loads the signed-in user's saved contacts from Firestore.
     */
    private void loadContacts() {

        if (mAuth.getCurrentUser() == null) {
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("contacts")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    contactList.clear();

                    for (com.google.firebase.firestore.DocumentSnapshot document
                            : querySnapshot.getDocuments()) {

                        Contact contact =
                                document.toObject(Contact.class);

                        if (contact != null) {
                            contactList.add(contact);
                        }
                    }

                    contactAdapter.notifyDataSetChanged();
                });
    }

    /**
     * Displays a dialog allowing the user to select a profile avatar.
     * The selected avatar is saved locally and in Firestore.
     */
    private void showAvatarPicker() {

        int[] avatars = {
                R.drawable.avatar_male_1,
                R.drawable.avatar_male_2,
                R.drawable.avatar_male_3,
                R.drawable.avatar_male_4,
                R.drawable.avatar_male_5,
                R.drawable.avatar_male_6,
                R.drawable.avatar_male_7,
                R.drawable.avatar_female_1,
                R.drawable.avatar_female_2
        };

        GridLayout gridLayout = new GridLayout(this);
        gridLayout.setColumnCount(3);
        gridLayout.setPadding(24, 24, 24, 24);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Choose Your Avatar")
                .setView(gridLayout)
                .setNegativeButton("Cancel", null)
                .create();

        for (int avatar : avatars) {

            ImageView imageView = new ImageView(this);

            GridLayout.LayoutParams params =
                    new GridLayout.LayoutParams();

            params.width = getResources()
                    .getDisplayMetrics().widthPixels / 4;

            params.height = params.width;
            params.setMargins(8, 8, 8, 8);

            imageView.setLayoutParams(params);
            imageView.setImageResource(avatar);
            imageView.setScaleType(
                    ImageView.ScaleType.CENTER_CROP
            );
            imageView.setPadding(8, 8, 8, 8);

            imageView.setOnClickListener(v -> {

                if (mAuth.getCurrentUser() == null) {
                    return;
                }

                String userId =
                        mAuth.getCurrentUser().getUid();

                SharedPreferences preferences =
                        getSharedPreferences(
                                "ChatAppPrefs",
                                MODE_PRIVATE
                        );

                // Save the selection locally.
                preferences.edit()
                        .remove("profile_image_" + userId)
                        .putInt("selected_avatar_" + userId, avatar)
                        .apply();

                // Convert the resource ID into a stable avatar name.
                String avatarName = getAvatarName(avatar);

                // Save the avatar name in Firestore.
                if (avatarName != null) {
                    db.collection("users")
                            .document(userId)
                            .update("avatar", avatarName)
                            .addOnFailureListener(e ->
                                    Toast.makeText(
                                            ChatHomeActivity.this,
                                            "Could not save avatar: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                }

                ivHomeProfileImage.setImageResource(avatar);
                dialog.dismiss();
            });

            gridLayout.addView(imageView);
        }

        dialog.show();
    }

    /**
     * Converts an avatar resource ID into its saved name.
     */
    private String getAvatarName(int avatar) {

        if (avatar == R.drawable.avatar_male_1)
            return "avatar_male_1";

        if (avatar == R.drawable.avatar_male_2)
            return "avatar_male_2";

        if (avatar == R.drawable.avatar_male_3)
            return "avatar_male_3";

        if (avatar == R.drawable.avatar_male_4)
            return "avatar_male_4";

        if (avatar == R.drawable.avatar_male_5)
            return "avatar_male_5";

        if (avatar == R.drawable.avatar_male_6)
            return "avatar_male_6";

        if (avatar == R.drawable.avatar_male_7)
            return "avatar_male_7";

        if (avatar == R.drawable.avatar_female_1)
            return "avatar_female_1";

        if (avatar == R.drawable.avatar_female_2)
            return "avatar_female_2";

        return null;
    }
}
