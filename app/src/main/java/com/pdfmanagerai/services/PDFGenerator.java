package com.pdfmanagerai.services;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.pdfmanagerai.utils.FileUtils;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.pdmodel.PDPage;
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream;
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle;
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory;
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Service for generating PDF documents from captured image frames.
 * Converts multiple bitmaps or image byte arrays into a single PDF file.
 */
public class PDFGenerator {

    /**
     * Generate a PDF from a list of raw, lossless image byte arrays (e.g., PNGs).
     * This method preserves the original image quality.
     * @param context Application context
     * @param imageBytesList List of byte arrays, each representing a full-quality image
     * @param outputPath Output file path for the PDF
     * @return True if successful, false otherwise
     */
    public static boolean generatePDFFromImageBytes(Context context, List<byte[]> imageBytesList, String outputPath) {
        if (imageBytesList == null || imageBytesList.isEmpty()) {
            return false;
        }

        try (PDDocument document = new PDDocument()) {
            for (byte[] imageBytes : imageBytesList) {
                // Create a bitmap to get dimensions without quality loss
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length, options);

                // Create a page with the same dimensions as the image
                PDPage page = new PDPage(new PDRectangle(options.outWidth, options.outHeight));
                document.addPage(page);

                // Create an image object directly from the lossless byte stream
                PDImageXObject pdImage = PDImageXObject.createFromByteArray(document, imageBytes, "image");

                // Draw the image onto the page
                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    contentStream.drawImage(pdImage, 0, 0, options.outWidth, options.outHeight);
                }
            }

            // Save the document
            document.save(outputPath);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
