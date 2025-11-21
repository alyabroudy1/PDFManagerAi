package com.pdfmanagerai.utils;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

/**
 * Utility class for image processing operations.
 * Handles bitmap transformations, cropping, and document detection.
 */
public class ImageProcessingUtils {

    /**
     * Rotate a bitmap by the specified degrees.
     */
    public static Bitmap rotateBitmap(Bitmap bitmap, float degrees) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    /**
     * Resize a bitmap to the specified width and height.
     */
    public static Bitmap resizeBitmap(Bitmap bitmap, int width, int height) {
        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }

    /**
     * Crop a bitmap to the specified rectangle.
     */
    public static Bitmap cropBitmap(Bitmap bitmap, Rect rect) {
        int x = Math.max(0, rect.left);
        int y = Math.max(0, rect.top);
        int width = Math.min(rect.width(), bitmap.getWidth() - x);
        int height = Math.min(rect.height(), bitmap.getHeight() - y);
        return Bitmap.createBitmap(bitmap, x, y, width, height);
    }

    /**
     * Convert a bitmap to grayscale.
     */
    public static Bitmap toGrayscale(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap grayscaleBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

        Canvas canvas = new Canvas(grayscaleBitmap);
        Paint paint = new Paint();
        paint.setColorFilter(new android.graphics.ColorMatrixColorFilter(new float[]{
                0.299f, 0.587f, 0.114f, 0, 0,
                0.299f, 0.587f, 0.114f, 0, 0,
                0.299f, 0.587f, 0.114f, 0, 0,
                0, 0, 0, 1, 0
        }));
        canvas.drawBitmap(bitmap, 0, 0, paint);

        return grayscaleBitmap;
    }

    /**
     * Adjust contrast of a bitmap.
     */
    public static Bitmap adjustContrast(Bitmap bitmap, float contrast) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap adjustedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(adjustedBitmap);
        Paint paint = new Paint();
        float scale = (259 * (contrast + 255)) / (255 * (259 - contrast));
        float translate = 128 * (1 - scale);

        paint.setColorFilter(new android.graphics.ColorMatrixColorFilter(new float[]{
                scale, 0, 0, 0, translate,
                0, scale, 0, 0, translate,
                0, 0, scale, 0, translate,
                0, 0, 0, 1, 0
        }));
        canvas.drawBitmap(bitmap, 0, 0, paint);

        return adjustedBitmap;
    }

    /**
     * Apply a Gaussian blur to a bitmap.
     */
    public static Bitmap applyBlur(Bitmap bitmap, float radius) {
        // Note: This requires RenderScript or a third-party library
        // For now, we'll return the original bitmap
        // In production, use RenderScript or a library like Picasso/Glide
        return bitmap;
    }

    /**
     * Detect edges in a bitmap using Canny edge detection.
     */
    public static Bitmap detectEdges(Bitmap bitmap) {
        // Note: This requires OpenCV or a similar library
        // For now, we'll return the original bitmap
        // In production, use OpenCV for document detection
        return bitmap;
    }

    /**
     * Create a thumbnail from a bitmap.
     */
    public static Bitmap createThumbnail(Bitmap bitmap, int maxWidth, int maxHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        float scaleWidth = (float) maxWidth / width;
        float scaleHeight = (float) maxHeight / height;
        float scale = Math.min(scaleWidth, scaleHeight);

        int newWidth = (int) (width * scale);
        int newHeight = (int) (height * scale);

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }

    /**
     * Check if a bitmap is mostly empty (white/light colored).
     */
    public static boolean isMostlyEmpty(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int emptyPixels = 0;
        int threshold = 200; // Pixel brightness threshold

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = bitmap.getPixel(x, y);
                int red = (pixel >> 16) & 0xff;
                int green = (pixel >> 8) & 0xff;
                int blue = pixel & 0xff;
                int brightness = (red + green + blue) / 3;

                if (brightness > threshold) {
                    emptyPixels++;
                }
            }
        }

        int totalPixels = width * height;
        return (emptyPixels / (float) totalPixels) > 0.8f;
    }
}
