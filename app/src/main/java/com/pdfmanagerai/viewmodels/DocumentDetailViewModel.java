package com.pdfmanagerai.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.pdfmanagerai.database.entities.ChatMessage;
import com.pdfmanagerai.database.entities.Document;
import com.pdfmanagerai.database.entities.ParsedContent;
import com.pdfmanagerai.repositories.DocumentRepository;
import com.pdfmanagerai.services.AIService;

import java.util.List;

/**
 * ViewModel for managing document detail screen state.
 * Handles document data, parsed content, and chat interactions with AI.
 */
public class DocumentDetailViewModel extends AndroidViewModel {

    private final DocumentRepository repository;
    private final AIService aiService;
    private final MutableLiveData<Integer> documentIdTrigger = new MutableLiveData<>();

    private final LiveData<Document> document;
    private final LiveData<ParsedContent> parsedContent;
    private final LiveData<List<ChatMessage>> chatMessages;

    private final MutableLiveData<Boolean> isProcessing = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private int currentDocumentId = -1;

    public DocumentDetailViewModel(@NonNull Application application) {
        super(application);
        this.repository = new DocumentRepository(application);
        this.aiService = new AIService();

        document = Transformations.switchMap(documentIdTrigger, repository::getDocumentById);

        parsedContent = Transformations.map(
            Transformations.switchMap(documentIdTrigger, id -> repository.getParsedContent(id)),
            parsed -> {
                if (parsed != null) {
                    aiService.setDocumentContext(parsed.getContent(), "en");
                }
                return parsed;
            }
        );

        chatMessages = Transformations.switchMap(documentIdTrigger, repository::getChatMessages);
    }

    /**
     * Load a document by ID.
     * @param documentId The document ID
     */
    public void loadDocument(int documentId) {
        this.currentDocumentId = documentId;
        this.documentIdTrigger.setValue(documentId);
    }

    /**
     * Send a chat message and get AI response.
     * @param messageText The user's message
     */
    public void sendChatMessage(String messageText) {
        if (currentDocumentId == -1) {
            errorMessage.postValue("No document loaded");
            return;
        }

        isProcessing.postValue(true);

        // Create and save user message
        ChatMessage userMessage = new ChatMessage(
                currentDocumentId,
                "user",
                messageText
        );
        repository.insertChatMessage(userMessage);

        // Get AI response
        aiService.processMessage(messageText, new AIService.OnAIResponseCallback() {
            @Override
            public void onSuccess(ChatMessage aiResponse) {
                if (aiResponse != null) {
                    aiResponse.setDocumentId(currentDocumentId);
                    repository.insertChatMessage(aiResponse);
                }
                isProcessing.postValue(false);
            }

            @Override
            public void onError(Exception e) {
                errorMessage.postValue("Error: " + e.getMessage());
                isProcessing.postValue(false);
            }
        });
    }


    /**
     * Update parsed content.
     * @param content The new content
     * @param status The parsing status
     */
    public void updateParsedContent(String content, String status) {
        if (currentDocumentId == -1) {
            return;
        }
        repository.updateParsedContent(currentDocumentId, content, status);
    }

    /**
     * Get document classification.
     * @return Classification type
     */
    public String getDocumentClassification() {
        return aiService.classifyDocument();
    }

    /**
     * Get document sentiment.
     * @return Sentiment (Positive, Negative, Neutral)
     */
    public String getDocumentSentiment() {
        return aiService.analyzeSentiment();
    }

    /**
     * Get document live data.
     */
    public LiveData<Document> getDocument() {
        return document;
    }

    /**
     * Get parsed content live data.
     */
    public LiveData<ParsedContent> getParsedContent() {
        return parsedContent;
    }

    /**
     * Get chat messages live data.
     */
    public LiveData<List<ChatMessage>> getChatMessages() {
        return chatMessages;
    }

    /**
     * Get processing state live data.
     */
    public LiveData<Boolean> getIsProcessing() {
        return isProcessing;
    }

    /**
     * Get error message live data.
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        aiService.shutdown();
    }
}
