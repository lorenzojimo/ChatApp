package com.example.chatapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.ImageView;

import com.google.firebase.firestore.SetOptions;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Displays a private conversation with a selected chat partner.
 */
public class ChatActivity extends AppCompatActivity {

    private ListenerRegistration messageListener;
    private TextView tvChatPartnerName;
    private ImageView ivChatPartnerImage;
    private RecyclerView rvMessages;
    private EditText etMessage;
    private Button btnSend;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private List<Message> messageList;
    private MessageAdapter messageAdapter;
    private String currentUserId;
    private String partnerId;
    private String conversationId;

    /**
     * Initializes the chat screen and displays the selected partner.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        currentUserId = mAuth.getCurrentUser().getUid();
        partnerId = getIntent().getStringExtra("partnerId");
        conversationId = getConversationId(currentUserId, partnerId);

        tvChatPartnerName = findViewById(R.id.tvChatPartnerName);
        ivChatPartnerImage = findViewById(R.id.ivChatPartnerImage);
        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String partnerName = getIntent().getStringExtra("partnerName");
        tvChatPartnerName.setText(partnerName);
        loadPartnerProfileImage();

        messageList = new ArrayList<>();

        messageAdapter = new MessageAdapter(messageList, currentUserId);

        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        rvMessages.setAdapter(messageAdapter);
        initializeConversation();

        btnSend.setOnClickListener(v -> sendMessage());
    }
    /**
     * Loads the chat partner's selected avatar from their Firestore profile.
     * Falls back to a locally saved profile picture if no cloud avatar exists.
     */
    private void loadPartnerProfileImage() {

        // Display a default avatar while loading.
        ivChatPartnerImage.setImageResource(R.drawable.avatar_male_1);

        if (partnerId == null) {
            return;
        }

        db.collection("users")
                .document(partnerId)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        String avatarName = document.getString("avatar");

                        if (avatarName != null) {

                            int avatarResource = getResources().getIdentifier(
                                    avatarName,
                                    "drawable",
                                    getPackageName()
                            );

                            if (avatarResource != 0) {
                                ivChatPartnerImage.setImageResource(avatarResource);
                                return;
                            }
                        }
                    }

                    // Use the local image if no cloud avatar is available.
                    loadLocalPartnerProfileImage();
                })
                .addOnFailureListener(e -> loadLocalPartnerProfileImage());
    }

    /**
     * Loads the partner's locally saved avatar or custom profile picture.
     */
    private void loadLocalPartnerProfileImage() {

        SharedPreferences preferences =
                getSharedPreferences("ChatAppPrefs", MODE_PRIVATE);

        int selectedAvatar = preferences.getInt(
                "selected_avatar_" + partnerId, 0
        );

        if (selectedAvatar != 0) {
            ivChatPartnerImage.setImageResource(selectedAvatar);
            return;
        }

        String imageUriString = preferences.getString(
                "profile_image_" + partnerId,
                null
        );

        if (imageUriString != null) {
            try {
                Uri imageUri = Uri.parse(imageUriString);
                ivChatPartnerImage.setImageURI(imageUri);
            } catch (SecurityException e) {
                ivChatPartnerImage.setImageResource(R.drawable.avatar_male_1);
            }
        }
    }

    /**
     * Generates a consistent conversation ID for two users.
     */
    private String getConversationId(String userId1, String userId2) {

        if (userId1.compareTo(userId2) < 0) {
            return userId1 + "_" + userId2;
        } else {
            return userId2 + "_" + userId1;
        }
    }
    /**
     * Saves a message to the shared Firestore conversation.
     */
    private void sendMessage() {

        String messageText = etMessage.getText().toString().trim();

        if (messageText.isEmpty()) {
            Toast.makeText(this, "Enter a message first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        long timestamp = System.currentTimeMillis();

        Message message = new Message(
                currentUserId,
                partnerId,
                messageText,
                timestamp
        );
        Map<String, Object> conversationData = new HashMap<>();
        conversationData.put("participants",
                Arrays.asList(currentUserId, partnerId));
        conversationData.put("lastMessage", messageText);
        conversationData.put("lastMessageTime", timestamp);

        db.collection("conversations")
                .document(conversationId)
                .set(conversationData, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(unused -> {

                    db.collection("conversations")
                            .document(conversationId)
                            .collection("messages")
                            .add(message)
                            .addOnSuccessListener(documentReference -> {
                                etMessage.setText("");
                                Toast.makeText(this, "Message sent!",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to send message: "
                                        + e.getMessage(), Toast.LENGTH_LONG).show();
                            });

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to create conversation: "
                            + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
    /**
     * Listens for messages in the conversation and updates the chat screen.
     */
    private void loadMessages() {

        messageListener = db.collection("conversations")
                .document(conversationId)
                .collection("messages")
                .orderBy("timestamp")
                .addSnapshotListener((snapshots, error) -> {

                    if (error != null) {
                        Toast.makeText(this, "Error loading messages: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (snapshots != null) {
                        messageList.clear();

                        for (com.google.firebase.firestore.DocumentSnapshot document
                                : snapshots.getDocuments()) {

                            Message message = document.toObject(Message.class);

                            if (message != null) {
                                messageList.add(message);
                            }
                        }

                        messageAdapter.notifyDataSetChanged();

                        if (!messageList.isEmpty()) {
                            rvMessages.post(() ->
                                    rvMessages.scrollToPosition(messageList.size() - 1)
                            );
                        }
                    }
                });
    }
    private void initializeConversation() {
        Map<String, Object> conversationData = new HashMap<>();

        conversationData.put("participants",
                Arrays.asList(currentUserId, partnerId));

        db.collection(Constants.CONVERSATIONS_COLLECTION)
                .document(conversationId)
                .set(conversationData, SetOptions.merge())
                .addOnSuccessListener(unused -> loadMessages())
                .addOnFailureListener(e ->
                        Toast.makeText(ChatActivity.this,
                                "Could not initialize conversation: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    /**
     * Removes the Firestore message listener when the activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (messageListener != null) {
            messageListener.remove();
            messageListener = null;
        }
    }

}