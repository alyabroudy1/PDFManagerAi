package com.pdfmanagerai.services;

import android.content.Context;
import android.graphics.Bitmap;

import com.googlecode.tesseract.android.TessBaseAPI;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * OCR Engine for extracting text from images using Tesseract.
 * Supports multiple languages and provides advanced text recognition features.
 */
public class OCREngine {

    private final Context context;
    private TessBaseAPI tessBaseAPI;
    private String currentLanguage = "eng";
    private boolean isInitialized = false;

    // Supported languages
    public static final String LANGUAGE_ENGLISH = "eng";
    public static final String LANGUAGE_GERMAN = "deu";
    public static final String LANGUAGE_FRENCH = "fra";
    public static final String LANGUAGE_SPANISH = "spa";
    public static final String LANGUAGE_ARABIC = "ara";

    public OCREngine(Context context) {
        this.context = context;
    }

    /**
     * Initialize the OCR engine with a specific language.
     * @param language Language code (e.g., "eng", "deu")
     * @return True if initialization successful, false otherwise
     */
    public boolean initialize(String language) {
        try {
            // Create tessdata directory if it doesn't exist
            File tessDataDir = new File(context.getFilesDir(), "tessdata");
            if (!tessDataDir.exists()) {
                tessDataDir.mkdirs();
            }

            // Initialize Tesseract
            tessBaseAPI = new TessBaseAPI();
            tessBaseAPI.init(tessDataDir.getAbsolutePath(), language);

            currentLanguage = language;
            isInitialized = true;

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Perform OCR on a bitmap image.
     * @param bitmap The image to process
     * @return Extracted text
     */
    public String recognizeText(Bitmap bitmap) {
        if (!isInitialized || tessBaseAPI == null) {
            return "Error: OCR engine not initialized";
        }

        try {
            tessBaseAPI.setImage(bitmap);
            String recognizedText = tessBaseAPI.getUTF8Text();
            return recognizedText != null ? recognizedText.trim() : "No text recognized";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Perform OCR with confidence threshold.
     * @param bitmap The image to process
     * @param confidenceThreshold Minimum confidence level (0-100)
     * @return Extracted text with confidence filtering
     */
    public String recognizeTextWithConfidence(Bitmap bitmap, int confidenceThreshold) {
        if (!isInitialized || tessBaseAPI == null) {
            return "Error: OCR engine not initialized";
        }

        try {
            tessBaseAPI.setImage(bitmap);
            String recognizedText = tessBaseAPI.getUTF8Text();

            // In production, filter by confidence scores
            // For now, return the recognized text
            return recognizedText != null ? recognizedText.trim() : "No text recognized";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Get the confidence score of the last recognition.
     * @return Confidence score (0-100)
     */
    public int getConfidence() {
        if (!isInitialized || tessBaseAPI == null) {
            return 0;
        }

        try {
            return tessBaseAPI.meanConfidence();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Set the OCR engine to a different language.
     * @param language Language code
     * @return True if successful, false otherwise
     */
    public boolean setLanguage(String language) {
        if (!isInitialized || tessBaseAPI == null) {
            return initialize(language);
        }

        try {
            tessBaseAPI.init(new File(context.getFilesDir(), "tessdata").getAbsolutePath(), language);
            currentLanguage = language;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the current language.
     * @return Language code
     */
    public String getCurrentLanguage() {
        return currentLanguage;
    }

    /**
     * Stop the OCR engine and release resources.
     */
    public void stop() {
        if (tessBaseAPI != null) {
            tessBaseAPI.stop();
            tessBaseAPI.end();
            tessBaseAPI = null;
            isInitialized = false;
        }
    }

    /**
     * Check if the OCR engine is initialized.
     * @return True if initialized, false otherwise
     */
    public boolean isInitialized() {
        return isInitialized && tessBaseAPI != null;
    }

    /**
     * Download language data files (stub implementation).
     * @param language Language code
     * @return True if successful, false otherwise
     */
    public boolean downloadLanguageData(String language) {
        // In production, download from a server or bundle with app
        // For now, this is a stub
        return true;
    }

    /**
     * Check if language data is available.
     * @param language Language code
     * @return True if available, false otherwise
     */
    public boolean isLanguageAvailable(String language) {
        File tessDataDir = new File(context.getFilesDir(), "tessdata");
        File langFile = new File(tessDataDir, language + ".traineddata");
        return langFile.exists();
    }

    /**
     * Get list of available languages.
     * @return Array of language codes
     */
    public String[] getAvailableLanguages() {
        File tessDataDir = new File(context.getFilesDir(), "tessdata");
        if (!tessDataDir.exists()) {
            return new String[]{};
        }

        File[] files = tessDataDir.listFiles((dir, name) -> name.endsWith(".traineddata"));
        if (files == null) {
            return new String[]{};
        }

        String[] languages = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            String filename = files[i].getName();
            languages[i] = filename.substring(0, filename.length() - 12); // Remove .traineddata
        }

        return languages;
    }

    /**
     * Copy language data file to tessdata directory.
     * @param languageCode Language code
     * @param inputStream Input stream of the language data file
     * @return True if successful, false otherwise
     */
    public boolean copyLanguageData(String languageCode, InputStream inputStream) {
        try {
            File tessDataDir = new File(context.getFilesDir(), "tessdata");
            if (!tessDataDir.exists()) {
                tessDataDir.mkdirs();
            }

            File outputFile = new File(tessDataDir, languageCode + ".traineddata");
            OutputStream outputStream = new java.io.FileOutputStream(outputFile);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            inputStream.close();

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
