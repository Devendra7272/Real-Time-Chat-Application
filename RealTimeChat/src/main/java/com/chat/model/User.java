package com.chat.model;

import java.time.LocalDateTime;

/**
 * POJO representing a row in the users table.
 */
public class User {

    private int id;
    private String fullName;
    private String email;
    private String password; // BCrypt hash, never plain text
    private String profileImage;
    private String status; // ONLINE / OFFLINE
    private LocalDateTime createdAt;

    public User() {
    }

    public User(int id, String fullName, String email, String profileImage, String status) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.profileImage = profileImage;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isOnline() {
        return "ONLINE".equalsIgnoreCase(status);
    }
}
