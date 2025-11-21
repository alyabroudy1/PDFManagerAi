package com.pdfmanagerai.services;

import com.pdfmanagerai.database.entities.ChatMessage;
import com.pdfmanagerai.utils.AIHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service for AI-powered chat interactions with documents.
 * Provides document summarization, translation, Q&A, and other AI features.
 */
public class AIService {

    private final ExecutorService executorService;
    private String currentDocumentContent = "";
    private String currentLanguage = "en";

    public AIService() {
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Set the document context for AI interactions.
     * @param documentContent The extracted text from the document
     * @param language The language of the document
     */
    public void setDocumentContext(String documentContent, String language) {
        this.currentDocumentContent = documentContent;
        this.currentLanguage = language;
    }

    /**
     * Process a user message and generate an AI response.
     * @param userMessage The user's message
     * @param callback Callback for the AI response
     */
    public void processMessage(String userMessage, OnAIResponseCallback callback) {
        executorService.execute(() -> {
            try {
                // Detect intent from user message
                String intent = detectIntent(userMessage);

                String aiResponse = "";

                // Generate response based on intent
                switch (intent) {
                    case "SUMMARIZE":
                        aiResponse = generateSummary();
                        break;
                    case "TRANSLATE":
                        aiResponse = generateTranslation(userMessage);
                        break;
                    case "QUESTION":
                        aiResponse = answerQuestion(userMessage);
                        break;
                    case "EXTRACT":
                        aiResponse = extractKeyInformation(userMessage);
                        break;
                    case "DRAFT":
                        aiResponse = draftReply(userMessage);
                        break;
                    default:
                        aiResponse = generateGeneralResponse(userMessage);
                        break;
                }

                // Create AI message
                ChatMessage aiMessage = new ChatMessage(
                        0, // Will be set by database
                        "ai",
                        aiResponse
                );

                if (callback != null) {
                    callback.onSuccess(aiMessage);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Detect the intent of the user message.
     * @param userMessage The user's message
     * @return Intent type (SUMMARIZE, TRANSLATE, QUESTION, EXTRACT, DRAFT, etc.)
     */
    private String detectIntent(String userMessage) {
        String lowerMessage = userMessage.toLowerCase();

        if (lowerMessage.contains("summarize") || lowerMessage.contains("summary")) {
            return "SUMMARIZE";
        } else if (lowerMessage.contains("translate") || lowerMessage.contains("translation")) {
            return "TRANSLATE";
        } else if (lowerMessage.contains("extract") || lowerMessage.contains("key information")) {
            return "EXTRACT";
        } else if (lowerMessage.contains("draft") || lowerMessage.contains("write")) {
            return "DRAFT";
        } else if (lowerMessage.contains("?")) {
            return "QUESTION";
        }

        return "GENERAL";
    }

    /**
     * Generate a summary of the document.
     * @return Summary text
     */
    private String generateSummary() {
        if (currentDocumentContent.isEmpty()) {
            return "No document content available to summarize.";
        }

        // Stub implementation - in production, use real AI
        String[] sentences = currentDocumentContent.split("[.!?]");
        StringBuilder summary = new StringBuilder();

        // Take first 3 sentences as summary
        int count = 0;
        for (String sentence : sentences) {
            if (count >= 3) break;
            if (!sentence.trim().isEmpty()) {
                summary.append(sentence.trim()).append(". ");
                count++;
            }
        }

        return summary.toString().isEmpty() ? "Unable to generate summary." : summary.toString();
    }

    /**
     * Generate a translation of the document.
     * @param userMessage The user's message containing target language
     * @return Translated text
     */
    private String generateTranslation(String userMessage) {
        if (currentDocumentContent.isEmpty()) {
            return "No document content available to translate.";
        }

        // Stub implementation - in production, use translation API
        String targetLanguage = extractLanguageFromMessage(userMessage);

        return "Translation to " + targetLanguage + ":\n\n[Translation would be performed here using a real translation service]";
    }

    /**
     * Answer a question about the document.
     * @param userMessage The user's question
     * @return Answer text
     */
    private String answerQuestion(String userMessage) {
        if (currentDocumentContent.isEmpty()) {
            return "No document content available to answer questions.";
        }

        // Stub implementation - in production, use semantic search
        String question = userMessage.replace("?", "").trim();

        // Simple keyword matching
        if (currentDocumentContent.toLowerCase().contains(question.toLowerCase())) {
            return "Based on the document, I found relevant information about \"" + question + "\". " +
                    "The document contains content related to your query.";
        }

        return "I couldn't find specific information about \"" + question + "\" in the document. " +
                "Could you rephrase your question?";
    }

    /**
     * Extract key information from the document.
     * @param userMessage The user's message specifying what to extract
     * @return Extracted information
     */
    private String extractKeyInformation(String userMessage) {
        if (currentDocumentContent.isEmpty()) {
            return "No document content available.";
        }

        // Stub implementation - in production, use NER (Named Entity Recognition)
        StringBuilder keyInfo = new StringBuilder();
        keyInfo.append("Key Information Extracted:\n\n");

        // Extract first few lines as key points
        String[] lines = currentDocumentContent.split("\n");
        int count = 0;
        for (String line : lines) {
            if (count >= 5) break;
            if (!line.trim().isEmpty() && line.trim().length() > 10) {
                keyInfo.append("• ").append(line.trim()).append("\n");
                count++;
            }
        }

        return keyInfo.toString().isEmpty() ? "No key information could be extracted." : keyInfo.toString();
    }

    /**
     * Draft a reply based on document content.
     * @param userMessage The user's request for a draft
     * @return Drafted text
     */
    private String draftReply(String userMessage) {
        if (currentDocumentContent.isEmpty()) {
            return "No document content available to draft a reply.";
        }

        // Stub implementation - in production, use text generation
        return "Based on the document content, here's a draft response:\n\n" +
                "[Draft would be generated here based on document context]";
    }

    /**
     * Generate a general response to the user message.
     * @param userMessage The user's message
     * @return Response text
     */
    private String generateGeneralResponse(String userMessage) {
        // Stub implementation - in production, use conversational AI
        return "I'm here to help you interact with your documents. I can:\n" +
                "• Summarize documents\n" +
                "• Translate content\n" +
                "• Answer questions about the document\n" +
                "• Extract key information\n" +
                "• Draft replies\n\n" +
                "What would you like me to do?";
    }

    /**
     * Extract language from user message.
     * @param userMessage The user's message
     * @return Language name
     */
    private String extractLanguageFromMessage(String userMessage) {
        String lowerMessage = userMessage.toLowerCase();

        if (lowerMessage.contains("spanish")) return "Spanish";
        if (lowerMessage.contains("french")) return "French";
        if (lowerMessage.contains("german")) return "German";
        if (lowerMessage.contains("arabic")) return "Arabic";
        if (lowerMessage.contains("chinese")) return "Chinese";
        if (lowerMessage.contains("japanese")) return "Japanese";
        return "English";
    }

    /**
     * Callback interface for AI responses.
     */
    public interface OnAIResponseCallback {
        void onSuccess(ChatMessage aiMessage);
        void onError(Exception e);
    }

    /**
     * Shuts down the executor service.
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    public String classifyDocument() {
        return AIHelper.classifyDocument(currentDocumentContent);
    }

    public String analyzeSentiment() {
        return AIHelper.analyzeSentiment(currentDocumentContent);
    }
}
