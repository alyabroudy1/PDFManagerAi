package com.pdfmanagerai.utils;

import android.content.Context;
import android.graphics.Bitmap;

import java.io.ByteArrayOutputStream;
import java.io.File;

/**
 * Utility class for file operations.
 */
public class FileUtils {

    /**
     * Convert a bitmap to a byte array.
     */
    public static byte[] bitmapToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }

    /**
     * Generate a unique filename.
     */
    public static String generateUniqueFilename(String prefix, String extension) {
        return prefix + "_" + System.currentTimeMillis() + "." + extension;
    }

    /**
     * Get the documents directory.
     */
    public static File getDocumentsDirectory(Context context) {
        File dir = new File(context.getFilesDir(), "documents");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * Get the thumbnails directory.
     */
    public static File getThumbnailsDirectory(Context context) {
        File dir = new File(context.getFilesDir(), "thumbnails");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * Save a thumbnail to a file.
     */
    public static void saveThumbnail(Context context, Bitmap thumbnail, String filename) {
        try {
            File file = new File(getThumbnailsDirectory(context), filename);
            java.io.FileOutputStream fos = new java.io.FileOutputStream(file);
            thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }
}
