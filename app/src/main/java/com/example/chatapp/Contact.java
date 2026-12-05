package com.example.chatapp;

public class Contact {
    private String userId;
    private String firstName;
    private String lastName;
    private String email;

    /**
     * Creates an empty Contact object.
     */
    public Contact() {
    }

    /**
     * Creates a Contact with the supplied user information.
     */
    public Contact(String userId, String firstName,
                   String lastName, String email) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
