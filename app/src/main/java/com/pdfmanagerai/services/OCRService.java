package com.pdfmanagerai.services;

import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Binder;
import android.os.IBinder;
import androidx.annotation.Nullable;

import com.googlecode.tesseract.android.TessBaseAPI;

/**
 * Service for handling Optical Character Recognition (OCR) operations.
 * Extracts text from images and scanned document pages.
 */
public class OCRService extends Service {

    private final IBinder binder = new LocalBinder();
    private TessBaseAPI tessBaseAPI;

    public class LocalBinder extends Binder {
        OCRService getService() {
            return OCRService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize Tesseract OCR engine
        // Note: This requires language data files to be present in the app
        tessBaseAPI = new TessBaseAPI();
        // Initialize with language (e.g., "eng" for English, "deu" for German)
        // tessBaseAPI.init(getFilesDir().getAbsolutePath() + "/tessdata", "eng");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    /**
     * Perform OCR on a bitmap image.
     * @param bitmap The image to process
     * @param language Language code (e.g., "eng", "deu", "ara")
     * @return Extracted text
     */
    public String recognizeText(Bitmap bitmap, String language) {
        try {
            if (tessBaseAPI == null) {
                return "Error: OCR engine not initialized";
            }

            // Reinitialize with the specified language if needed
            // tessBaseAPI.init(getFilesDir().getAbsolutePath() + "/tessdata", language);

            tessBaseAPI.setImage(bitmap);
            String recognizedText = tessBaseAPI.getUTF8Text();

            return recognizedText != null ? recognizedText : "No text recognized";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Perform OCR on a bitmap with default language (English).
     * @param bitmap The image to process
     * @return Extracted text
     */
    public String recognizeText(Bitmap bitmap) {
        return recognizeText(bitmap, "eng");
    }

    /**
     * Stop the OCR engine and release resources.
     */
    public void stopOCR() {
        if (tessBaseAPI != null) {
            tessBaseAPI.stop();
            tessBaseAPI.end();
            tessBaseAPI = null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopOCR();
    }

    /**
     * Callback interface for asynchronous OCR operations.
     */
    public interface OnOCRListener {
        void onSuccess(String recognizedText);
        void onError(String errorMessage);
    }
}
