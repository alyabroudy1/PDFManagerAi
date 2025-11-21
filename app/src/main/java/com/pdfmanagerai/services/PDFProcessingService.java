package com.pdfmanagerai.services;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import androidx.annotation.Nullable;

import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;

/**
 * Service for handling PDF text extraction and parsing operations.
 * Runs on a background thread to avoid blocking the UI.
 */
public class PDFProcessingService extends Service {

    private final IBinder binder = new LocalBinder();

    public class LocalBinder extends Binder {
        PDFProcessingService getService() {
            return PDFProcessingService.this;
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    /**
     * Extract text from a PDF file.
     * @param pdfFilePath Path to the PDF file
     * @return Extracted text content
     */
    public String extractTextFromPDF(String pdfFilePath) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return "Error: PDF file not found";
            }

            PDDocument document = PDDocument.load(pdfFile);
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            document.close();

            return text;
        } catch (IOException e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Extract text from a specific page of a PDF.
     * @param pdfFilePath Path to the PDF file
     * @param pageNumber Page number (1-indexed)
     * @return Extracted text from the specified page
     */
    public String extractTextFromPage(String pdfFilePath, int pageNumber) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return "Error: PDF file not found";
            }

            PDDocument document = PDDocument.load(pdfFile);
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(pageNumber);
            stripper.setEndPage(pageNumber);
            String text = stripper.getText(document);
            document.close();

            return text;
        } catch (IOException e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Get the number of pages in a PDF.
     * @param pdfFilePath Path to the PDF file
     * @return Number of pages
     */
    public int getPageCount(String pdfFilePath) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return -1;
            }

            PDDocument document = PDDocument.load(pdfFile);
            int pageCount = document.getNumberOfPages();
            document.close();

            return pageCount;
        } catch (IOException e) {
            return -1;
        }
    }

    /**
     * Callback interface for asynchronous PDF processing.
     */
    public interface OnPDFProcessingListener {
        void onSuccess(String result);
        void onError(String errorMessage);
    }
}
