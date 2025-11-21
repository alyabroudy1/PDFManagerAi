package com.pdfmanagerai.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;

import com.pdfmanagerai.database.AppDatabase;
import com.pdfmanagerai.database.daos.ChatMessageDAO;
import com.pdfmanagerai.database.daos.DocumentDAO;
import com.pdfmanagerai.database.daos.ParsedContentDAO;
import com.pdfmanagerai.database.entities.ChatMessage;
import com.pdfmanagerai.database.entities.Document;
import com.pdfmanagerai.database.entities.ParsedContent;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository class that serves as the single source of truth for all document-related data.
 * Abstracts the data sources (Room Database, File System) and provides a clean API to ViewModels.
 */
public class DocumentRepository {

    private final DocumentDAO documentDAO;
    private final ParsedContentDAO parsedContentDAO;
    private final ChatMessageDAO chatMessageDAO;
    private final ExecutorService executorService;

    public DocumentRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        this.documentDAO = database.documentDAO();
        this.parsedContentDAO = database.parsedContentDAO();
        this.chatMessageDAO = database.chatMessageDAO();
        this.executorService = Executors.newFixedThreadPool(2);
    }

    // ==================== Document Operations ====================

    /**
     * Insert a new document into the database.
     */
    public void insertDocument(Document document, OnRepositoryCallback<Long> callback) {
        executorService.execute(() -> {
            try {
                long documentId = documentDAO.insert(document);
                // Create associated ParsedContent entry
                ParsedContent parsedContent = new ParsedContent((int) documentId);
                parsedContentDAO.insert(parsedContent);
                if (callback != null) {
                    callback.onSuccess(documentId);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }


    /**
     * Update an existing document.
     */
    public void updateDocument(Document document) {
        executorService.execute(() -> documentDAO.update(document));
    }

    /**
     * Delete a document by ID.
     */
    public void deleteDocument(int documentId) {
        executorService.execute(() -> {
            Document document = new Document("", "", 0);
            document.id = documentId;
            documentDAO.delete(document);
        });
    }

    /**
     * Get all documents as LiveData (observable).
     */
    public LiveData<List<Document>> getAllDocuments() {
        return documentDAO.getAllDocuments();
    }

    /**
     * Get a specific document by ID.
     */
    public LiveData<Document> getDocumentById(int documentId) {
        return documentDAO.getDocumentById(documentId);
    }

    /**
     * Get documents by group ID.
     */
    public LiveData<List<Document>> getDocumentsByGroup(int groupId) {
        return documentDAO.getDocumentsByGroup(groupId);
    }

    /**
     * Get the total count of documents.
     */
    public LiveData<Integer> getDocumentCount() {
        return documentDAO.getDocumentCount();
    }

    // ==================== Parsed Content Operations ====================

    /**
     * Get parsed content for a document.
     */
    public LiveData<ParsedContent> getParsedContent(int documentId) {
        return parsedContentDAO.getContentByDocumentId(documentId);
    }

    /**
     * Update parsed content (text and status).
     */
    public void updateParsedContent(int documentId, String content, String status) {
        executorService.execute(() ->
            parsedContentDAO.updateContent(documentId, content, status)
        );
    }

    /**
     * Get parsed content synchronously (for background operations).
     */
    public ParsedContent getParsedContentSync(int documentId) {
        try {
            return parsedContentDAO.getContentByDocumentIdSync(documentId);
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== Chat Message Operations ====================

    /**
     * Insert a new chat message.
     */
    public void insertChatMessage(ChatMessage message) {
        executorService.execute(() -> chatMessageDAO.insert(message));
    }

    /**
     * Get all chat messages for a document.
     */
    public LiveData<List<ChatMessage>> getChatMessages(int documentId) {
        return chatMessageDAO.getMessagesByDocumentId(documentId);
    }

    /**
     * Get chat messages synchronously (for background operations).
     */
    public List<ChatMessage> getChatMessagesSync(int documentId) {
        try {
            return chatMessageDAO.getMessagesByDocumentIdSync(documentId);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Delete all chat messages for a document.
     */
    public void deleteChatMessages(int documentId) {
        executorService.execute(() -> chatMessageDAO.deleteByDocumentId(documentId));
    }

    /**
     * Get the count of chat messages for a document.
     */
    public LiveData<Integer> getChatMessageCount(int documentId) {
        return chatMessageDAO.getMessageCount(documentId);
    }

    // ==================== Callback Interface ====================

    /**
     * Generic callback interface for async operations.
     */
    public interface OnRepositoryCallback<T> {
        void onSuccess(T result);
        void onError(Exception e);
    }
}
