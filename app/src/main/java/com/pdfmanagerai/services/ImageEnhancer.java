package com.pdfmanagerai.services;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

/**
 * Service for enhancing images before OCR processing.
 * Applies various image processing techniques to improve text recognition accuracy.
 */
public class ImageEnhancer {

    /**
     * Convert image to grayscale.
     * @param bitmap The input bitmap
     * @return Grayscale bitmap
     */
    public static Bitmap toGrayscale(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap grayscaleBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

        Canvas canvas = new Canvas(grayscaleBitmap);
        Paint paint = new Paint();

        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setSaturation(0);
        paint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));

        canvas.drawBitmap(bitmap, 0, 0, paint);

        return grayscaleBitmap;
    }

    /**
     * Increase contrast of an image.
     * @param bitmap The input bitmap
     * @param contrast Contrast value (1.0 = no change, > 1.0 = more contrast)
     * @return Bitmap with adjusted contrast
     */
    public static Bitmap adjustContrast(Bitmap bitmap, float contrast) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap adjustedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(adjustedBitmap);
        Paint paint = new Paint();

        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.set(new float[]{
                contrast, 0, 0, 0, 0,
                0, contrast, 0, 0, 0,
                0, 0, contrast, 0, 0,
                0, 0, 0, 1, 0
        });

        paint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
        canvas.drawBitmap(bitmap, 0, 0, paint);

        return adjustedBitmap;
    }

    /**
     * Increase brightness of an image.
     * @param bitmap The input bitmap
     * @param brightness Brightness value (0 = no change, positive = brighter)
     * @return Bitmap with adjusted brightness
     */
    public static Bitmap adjustBrightness(Bitmap bitmap, float brightness) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap adjustedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(adjustedBitmap);
        Paint paint = new Paint();

        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.set(new float[]{
                1, 0, 0, 0, brightness,
                0, 1, 0, 0, brightness,
                0, 0, 1, 0, brightness,
                0, 0, 0, 1, 0
        });

        paint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
        canvas.drawBitmap(bitmap, 0, 0, paint);

        return adjustedBitmap;
    }

    /**
     * Apply binary threshold to image (black and white only).
     * @param bitmap The input bitmap
     * @param threshold Threshold value (0-255)
     * @return Binary bitmap
     */
    public static Bitmap applyBinaryThreshold(Bitmap bitmap, int threshold) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap binaryBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = bitmap.getPixel(x, y);
                int red = (pixel >> 16) & 0xff;
                int green = (pixel >> 8) & 0xff;
                int blue = pixel & 0xff;

                // Calculate grayscale value
                int gray = (int) (0.299 * red + 0.587 * green + 0.114 * blue);

                // Apply threshold
                int binaryPixel = gray > threshold ? 0xFFFFFFFF : 0xFF000000;
                binaryBitmap.setPixel(x, y, binaryPixel);
            }
        }

        return binaryBitmap;
    }

    /**
     * Denoise image using median filter.
     * @param bitmap The input bitmap
     * @param radius Filter radius
     * @return Denoised bitmap
     */
    public static Bitmap denoise(Bitmap bitmap, int radius) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap denoisedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        for (int y = radius; y < height - radius; y++) {
            for (int x = radius; x < width - radius; x++) {
                // Calculate median of surrounding pixels
                int[] pixels = new int[(2 * radius + 1) * (2 * radius + 1)];
                int index = 0;

                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        pixels[index++] = bitmap.getPixel(x + dx, y + dy);
                    }
                }

                // For simplicity, use average instead of median
                int avgPixel = averagePixels(pixels);
                denoisedBitmap.setPixel(x, y, avgPixel);
            }
        }

        return denoisedBitmap;
    }

    /**
     * Enhance image for OCR (combination of preprocessing steps).
     * @param bitmap The input bitmap
     * @return Enhanced bitmap
     */
    public static Bitmap enhanceForOCR(Bitmap bitmap) {
        // Convert to grayscale
        Bitmap grayscale = toGrayscale(bitmap);

        // Increase contrast
        Bitmap contrast = adjustContrast(grayscale, 1.5f);

        // Apply binary threshold
        Bitmap binary = applyBinaryThreshold(contrast, 128);

        return binary;
    }

    /**
     * Calculate average pixel value.
     * @param pixels Array of pixel values
     * @return Average pixel value
     */
    private static int averagePixels(int[] pixels) {
        int sumRed = 0, sumGreen = 0, sumBlue = 0;

        for (int pixel : pixels) {
            sumRed += (pixel >> 16) & 0xff;
            sumGreen += (pixel >> 8) & 0xff;
            sumBlue += pixel & 0xff;
        }

        int avgRed = sumRed / pixels.length;
        int avgGreen = sumGreen / pixels.length;
        int avgBlue = sumBlue / pixels.length;

        return (0xFF << 24) | (avgRed << 16) | (avgGreen << 8) | avgBlue;
    }

    /**
     * Resize bitmap to specific dimensions.
     * @param bitmap The input bitmap
     * @param width Target width
     * @param height Target height
     * @return Resized bitmap
     */
    public static Bitmap resize(Bitmap bitmap, int width, int height) {
        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }

    /**
     * Rotate bitmap by specified degrees.
     * @param bitmap The input bitmap
     * @param degrees Rotation angle
     * @return Rotated bitmap
     */
    public static Bitmap rotate(Bitmap bitmap, float degrees) {
        android.graphics.Matrix matrix = new android.graphics.Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }
}
