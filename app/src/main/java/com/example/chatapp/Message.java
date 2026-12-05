package com.example.chatapp;

/**
 * Represents a message sent between two chat users.
 */
public class Message {

    private String senderId;
    private String receiverId;
    private String messageText;
    private long timestamp;

    /**
     * Creates an empty message for Firestore.
     */
    public Message() {
    }

    /**
     * Creates a message with sender, receiver, text, and timestamp.
     */
    public Message(String senderId, String receiverId,
                   String messageText, long timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.messageText = messageText;
        this.timestamp = timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getMessageText() {
        return messageText;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
