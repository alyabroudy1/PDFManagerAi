package com.pdfmanagerai.services;

import android.content.Context;
import android.graphics.Bitmap;

import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.rendering.PDFRenderer;

import java.io.File;
import java.io.IOException;

/**
 * Service for generating thumbnails from PDF documents.
 * Creates preview images for display in the timeline.
 */
public class ThumbnailGenerator {

    private static final int THUMBNAIL_WIDTH = 200;
    private static final int THUMBNAIL_HEIGHT = 280;
    private static final float DPI = 150f;

    /**
     * Generate a thumbnail from the first page of a PDF.
     * @param pdfFilePath Path to the PDF file
     * @param context Application context
     * @return Bitmap thumbnail or null if generation fails
     */
    public static Bitmap generateThumbnail(String pdfFilePath, Context context) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return null;
            }

            PDDocument document = PDDocument.load(pdfFile);
            PDFRenderer renderer = new PDFRenderer(document);

            // Render the first page
            Bitmap bitmap = renderer.renderImage(0, DPI / 72f);
            document.close();

            // Resize to thumbnail size
            return Bitmap.createScaledBitmap(bitmap, THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT, true);

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate a thumbnail from a specific page of a PDF.
     * @param pdfFilePath Path to the PDF file
     * @param pageNumber Page number (0-indexed)
     * @param context Application context
     * @return Bitmap thumbnail or null if generation fails
     */
    public static Bitmap generateThumbnailFromPage(String pdfFilePath, int pageNumber, Context context) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return null;
            }

            PDDocument document = PDDocument.load(pdfFile);

            // Check if page exists
            if (pageNumber >= document.getNumberOfPages()) {
                document.close();
                return null;
            }

            PDFRenderer renderer = new PDFRenderer(document);
            Bitmap bitmap = renderer.renderImage(pageNumber, DPI / 72f);
            document.close();

            // Resize to thumbnail size
            return Bitmap.createScaledBitmap(bitmap, THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT, true);

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate multiple thumbnails for all pages of a PDF.
     * @param pdfFilePath Path to the PDF file
     * @param context Application context
     * @return Array of bitmaps or null if generation fails
     */
    public static Bitmap[] generateAllThumbnails(String pdfFilePath, Context context) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return null;
            }

            PDDocument document = PDDocument.load(pdfFile);
            int pageCount = document.getNumberOfPages();
            PDFRenderer renderer = new PDFRenderer(document);

            Bitmap[] thumbnails = new Bitmap[pageCount];

            for (int i = 0; i < pageCount; i++) {
                Bitmap bitmap = renderer.renderImage(i, DPI / 72f);
                thumbnails[i] = Bitmap.createScaledBitmap(bitmap, THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT, true);
            }

            document.close();
            return thumbnails;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Save a thumbnail to disk.
     * @param bitmap The thumbnail bitmap
     * @param outputPath Output file path
     * @return True if successful, false otherwise
     */
    public static boolean saveThumbnail(Bitmap bitmap, String outputPath) {
        try {
            File outputFile = new File(outputPath);
            java.io.FileOutputStream fos = new java.io.FileOutputStream(outputFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            fos.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Load a thumbnail from disk.
     * @param thumbnailPath Path to the thumbnail file
     * @return Bitmap or null if loading fails
     */
    public static Bitmap loadThumbnail(String thumbnailPath) {
        try {
            return android.graphics.BitmapFactory.decodeFile(thumbnailPath);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get the number of pages in a PDF.
     * @param pdfFilePath Path to the PDF file
     * @return Number of pages or -1 if error
     */
    public static int getPageCount(String pdfFilePath) {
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
            e.printStackTrace();
            return -1;
        }
    }
}
