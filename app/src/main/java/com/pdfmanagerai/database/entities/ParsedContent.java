package com.pdfmanagerai.database.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

/**
 * Entity representing parsed text content extracted from a PDF document.
 * Stores the extracted and editable text from each document.
 */
@Entity(
    tableName = "parsed_content",
    foreignKeys = @ForeignKey(
        entity = Document.class,
        parentColumns = "id",
        childColumns = "document_id",
        onDelete = ForeignKey.CASCADE
    )
)
public class ParsedContent {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int document_id;

    public String content;

    @NonNull
    public String status; // PENDING, COMPLETED, FAILED

    // Constructor
    public ParsedContent(int document_id) {
        this.document_id = document_id;
        this.content = "";
        this.status = "PENDING";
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @NonNull
    public String getStatus() {
        return status;
    }

    public void setStatus(@NonNull String status) {
        this.status = status;
    }
}
