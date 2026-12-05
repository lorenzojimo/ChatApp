package com.example.chatapp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Generates a SHA-256 document ID for email lookups.
 */
public final class EmailLookupHelper {

    private EmailLookupHelper() {
        // Prevent creating instances.
    }

    public static String hashEmail(String email) {
        try {
            String normalizedEmail = email.trim().toLowerCase();

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    normalizedEmail.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b & 0xff));
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable.", e
            );
        }
    }
}
