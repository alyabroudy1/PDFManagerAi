package com.pdfmanagerai.services;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import androidx.camera.core.ImageProxy;

/**
 * Processor for handling camera frames captured during document scanning.
 * Converts camera frames to bitmaps and applies processing.
 */
public class CameraFrameProcessor {

    /**
     * Convert ImageProxy to Bitmap.
     * @param image The ImageProxy from camera
     * @return Bitmap representation of the image
     */
    public static Bitmap imageProxyToBitmap(ImageProxy image) {
        byte[] data = new byte[image.getPlanes()[0].getBuffer().remaining()];
        image.getPlanes()[0].getBuffer().get(data);

        // For now, return a placeholder bitmap
        // In production, use proper YUV to RGB conversion
        return Bitmap.createBitmap(image.getWidth(), image.getHeight(), Bitmap.Config.ARGB_8888);
    }

    /**
     * Rotate a bitmap to correct orientation.
     * @param bitmap The bitmap to rotate
     * @param rotationDegrees Rotation angle in degrees
     * @return Rotated bitmap
     */
    public static Bitmap rotateBitmap(Bitmap bitmap, int rotationDegrees) {
        if (rotationDegrees == 0) {
            return bitmap;
        }

        Matrix matrix = new Matrix();
        matrix.postRotate(rotationDegrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    /**
     * Detect document boundaries in the frame.
     * @param bitmap The frame bitmap
     * @return Detected document rectangle (or full frame if not detected)
     */
    public static DocumentBoundary detectDocumentBoundary(Bitmap bitmap) {
        // Stub implementation - in production, use OpenCV for edge detection
        return new DocumentBoundary(0, 0, bitmap.getWidth(), bitmap.getHeight());
    }

    /**
     * Crop bitmap to detected document area.
     * @param bitmap The frame bitmap
     * @param boundary The detected document boundary
     * @return Cropped bitmap
     */
    public static Bitmap cropToDocument(Bitmap bitmap, DocumentBoundary boundary) {
        int x = Math.max(0, boundary.left);
        int y = Math.max(0, boundary.top);
        int width = Math.min(boundary.right - boundary.left, bitmap.getWidth() - x);
        int height = Math.min(boundary.bottom - boundary.top, bitmap.getHeight() - y);

        if (width <= 0 || height <= 0) {
            return bitmap;
        }

        return Bitmap.createBitmap(bitmap, x, y, width, height);
    }

    /**
     * Apply perspective correction to document.
     * @param bitmap The frame bitmap
     * @param boundary The document boundary
     * @return Perspective-corrected bitmap
     */
    public static Bitmap applyPerspectiveCorrection(Bitmap bitmap, DocumentBoundary boundary) {
        // Stub implementation - in production, use OpenCV for perspective transform
        return cropToDocument(bitmap, boundary);
    }

    /**
     * Enhance document image for better OCR.
     * @param bitmap The document bitmap
     * @return Enhanced bitmap
     */
    public static Bitmap enhanceForOCR(Bitmap bitmap) {
        // Convert to grayscale
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap grayscaleBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = bitmap.getPixel(x, y);
                int red = (pixel >> 16) & 0xff;
                int green = (pixel >> 8) & 0xff;
                int blue = pixel & 0xff;

                // Calculate grayscale value
                int gray = (int) (0.299 * red + 0.587 * green + 0.114 * blue);
                int grayscalePixel = (gray << 16) | (gray << 8) | gray;

                grayscaleBitmap.setPixel(x, y, grayscalePixel);
            }
        }

        return grayscaleBitmap;
    }

    /**
     * Class representing detected document boundaries.
     */
    public static class DocumentBoundary {
        public int left;
        public int top;
        public int right;
        public int bottom;

        public DocumentBoundary(int left, int top, int right, int bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        public int getWidth() {
            return right - left;
        }

        public int getHeight() {
            return bottom - top;
        }
    }
}
