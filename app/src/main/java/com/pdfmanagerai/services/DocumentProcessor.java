package com.pdfmanagerai.services;

import android.content.Context;
import android.graphics.Bitmap;

import com.pdfmanagerai.database.entities.ParsedContent;
import com.pdfmanagerai.repositories.DocumentRepository;
import com.pdfmanagerai.utils.AIHelper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service for orchestrating the complete document processing workflow.
 * Handles PDF text extraction, OCR, and content parsing.
 */
public class DocumentProcessor {

    private final Context context;
    private final DocumentRepository repository;
    private final OCREngine ocrEngine;
    private final ExecutorService executorService;

    public DocumentProcessor(Context context, DocumentRepository repository) {
        this.context = context;
        this.repository = repository;
        this.ocrEngine = new OCREngine(context);
        this.executorService = Executors.newFixedThreadPool(2);
    }

    /**
     * Process a PDF document (extract text and detect language).
     * @param documentId Document ID
     * @param pdfFilePath Path to the PDF file
     * @param callback Callback for operation result
     */
    public void processPDFDocument(int documentId, String pdfFilePath, OnProcessingCallback callback) {
        executorService.execute(() -> {
            try {
                // Extract text from PDF
                String extractedText = PDFTextExtractor.extractFullText(pdfFilePath);

                if (extractedText.startsWith("Error")) {
                    if (callback != null) {
                        callback.onError(new Exception(extractedText));
                    }
                    return;
                }

                // Detect language
                String language = AIHelper.detectLanguage(extractedText);

                // Update parsed content in database
                repository.updateParsedContent(documentId, extractedText, "COMPLETED");

                if (callback != null) {
                    callback.onSuccess(extractedText, language);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Process scanned document pages with OCR.
     * @param documentId Document ID
     * @param pageImages List of page images
     * @param language Language for OCR
     * @param callback Callback for operation result
     */
    public void processScannedPages(int documentId, List<Bitmap> pageImages, String language, OnProcessingCallback callback) {
        executorService.execute(() -> {
            try {
                // Initialize OCR engine
                if (!ocrEngine.initialize(language)) {
                    if (callback != null) {
                        callback.onError(new Exception("Failed to initialize OCR engine"));
                    }
                    return;
                }

                StringBuilder fullText = new StringBuilder();
                int totalPages = pageImages.size();
                int processedPages = 0;

                // Process each page
                for (Bitmap pageImage : pageImages) {
                    String pageText = ocrEngine.recognizeText(pageImage);
                    fullText.append(pageText).append("\n\n");
                    processedPages++;

                    // Notify progress
                    if (callback != null) {
                        callback.onProgress(processedPages, totalPages);
                    }
                }

                // Update parsed content in database
                repository.updateParsedContent(documentId, fullText.toString(), "COMPLETED");

                if (callback != null) {
                    callback.onSuccess(fullText.toString(), language);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Process a single image with OCR.
     * @param image The image to process
     * @param language Language for OCR
     * @return Extracted text
     */
    public String processImage(Bitmap image, String language) {
        if (!ocrEngine.isInitialized()) {
            ocrEngine.initialize(language);
        }

        if (!ocrEngine.getCurrentLanguage().equals(language)) {
            ocrEngine.setLanguage(language);
        }

        return ocrEngine.recognizeText(image);
    }

    /**
     * Extract text from a specific page of a PDF.
     * @param pdfFilePath Path to the PDF file
     * @param pageNumber Page number (1-indexed)
     * @return Extracted text
     */
    public String extractPageText(String pdfFilePath, int pageNumber) {
        return PDFTextExtractor.extractTextFromPage(pdfFilePath, pageNumber);
    }

    /**
     * Get the page count of a PDF.
     * @param pdfFilePath Path to the PDF file
     * @return Number of pages
     */
    public int getPDFPageCount(String pdfFilePath) {
        return PDFTextExtractor.getPageCount(pdfFilePath);
    }

    /**
     * Get PDF metadata.
     * @param pdfFilePath Path to the PDF file
     * @return PDF metadata
     */
    public PDFTextExtractor.PDFMetadata getPDFMetadata(String pdfFilePath) {
        return PDFTextExtractor.getMetadata(pdfFilePath);
    }

    /**
     * Check if a PDF is valid.
     * @param pdfFilePath Path to the PDF file
     * @return True if valid, false otherwise
     */
    public boolean isValidPDF(String pdfFilePath) {
        return PDFTextExtractor.isValidPDF(pdfFilePath);
    }

    /**
     * Set OCR language.
     * @param language Language code
     * @return True if successful, false otherwise
     */
    public boolean setOCRLanguage(String language) {
        return ocrEngine.setLanguage(language);
    }

    /**
     * Get available OCR languages.
     * @return Array of language codes
     */
    public String[] getAvailableLanguages() {
        return ocrEngine.getAvailableLanguages();
    }

    /**
     * Shutdown the processor and release resources.
     */
    public void shutdown() {
        ocrEngine.stop();
        executorService.shutdown();
    }

    /**
     * Callback interface for document processing.
     */
    public interface OnProcessingCallback {
        void onSuccess(String extractedText, String language);
        void onProgress(int processed, int total);
        void onError(Exception e);
    }
}
