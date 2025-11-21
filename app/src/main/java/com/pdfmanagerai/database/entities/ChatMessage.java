package com.pdfmanagerai.database.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

/**
 * Entity representing a chat message in the conversation history.
 * Stores the conversation between the user and the AI for each document.
 */
@Entity(
    tableName = "chat_messages",
    foreignKeys = @ForeignKey(
        entity = Document.class,
        parentColumns = "id",
        childColumns = "document_id",
        onDelete = ForeignKey.CASCADE
    )
)
public class ChatMessage {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int document_id;

    @NonNull
    public String sender; // "USER" or "AI"

    @NonNull
    public String message;

    public long timestamp;

    // Constructor
    public ChatMessage(int document_id, @NonNull String sender, @NonNull String message) {
        this.document_id = document_id;
        this.sender = sender;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDocumentId() {
        return document_id;
    }

    public void setDocumentId(int document_id) {
        this.document_id = document_id;
    }

    @NonNull
    public String getSender() {
        return sender;
    }

    public void setSender(@NonNull String sender) {
        this.sender = sender;
    }

    @NonNull
    public String getMessage() {
        return message;
    }

    public void setMessage(@NonNull String message) {
        this.message = message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
