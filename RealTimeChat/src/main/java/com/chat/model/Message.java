package com.chat.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * POJO representing a row in the messages table.
 */
public class Message {
	
	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");
	
    private int id;
    private int senderId;
    private int receiverId;
    private String message;
    private String filePath;
    private boolean edited;
    private boolean deleted;
    private LocalDateTime createdAt;

    // Transient / joined display fields (not persisted directly)
    private String senderName;
    private String senderImage;

    public Message() {
    }

    public Message(int senderId, int receiverId, String message, String filePath) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.message = message;
        this.filePath = filePath;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public boolean isEdited() {
        return edited;
    }

    public void setEdited(boolean edited) {
        this.edited = edited;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /** Pre-formatted "hh:mm a" time string for JSP display (avoids EL/JSTL LocalDateTime coercion issues). */
    public String getFormattedTime() {
        return createdAt == null ? "" : createdAt.format(TIME_FORMATTER);
    }
    
    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderImage() {
        return senderImage;
    }

    public void setSenderImage(String senderImage) {
        this.senderImage = senderImage;
    }
}
