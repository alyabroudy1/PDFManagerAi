package com.pdfmanagerai.services;

import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.pdmodel.PDPage;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for extracting text from PDF documents.
 * Provides comprehensive text extraction with support for multiple pages and formatting.
 */
public class PDFTextExtractor {

    /**
     * Extract all text from a PDF file.
     * @param pdfFilePath Path to the PDF file
     * @return Extracted text content
     */
    public static String extractFullText(String pdfFilePath) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return "Error: PDF file not found";
            }

            PDDocument document = PDDocument.load(pdfFile);
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            document.close();

            return text != null ? text.trim() : "";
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
    public static String extractTextFromPage(String pdfFilePath, int pageNumber) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return "Error: PDF file not found";
            }

            PDDocument document = PDDocument.load(pdfFile);

            // Check if page exists
            if (pageNumber < 1 || pageNumber > document.getNumberOfPages()) {
                document.close();
                return "Error: Page number out of range";
            }

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(pageNumber);
            stripper.setEndPage(pageNumber);
            String text = stripper.getText(document);
            document.close();

            return text != null ? text.trim() : "";
        } catch (IOException e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Extract text from a range of pages.
     * @param pdfFilePath Path to the PDF file
     * @param startPage Start page number (1-indexed)
     * @param endPage End page number (1-indexed)
     * @return Extracted text from the specified range
     */
    public static String extractTextFromRange(String pdfFilePath, int startPage, int endPage) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return "Error: PDF file not found";
            }

            PDDocument document = PDDocument.load(pdfFile);

            // Validate page range
            int pageCount = document.getNumberOfPages();
            if (startPage < 1 || endPage > pageCount || startPage > endPage) {
                document.close();
                return "Error: Invalid page range";
            }

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(startPage);
            stripper.setEndPage(endPage);
            String text = stripper.getText(document);
            document.close();

            return text != null ? text.trim() : "";
        } catch (IOException e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Extract text from all pages as separate strings.
     * @param pdfFilePath Path to the PDF file
     * @return List of strings, one for each page
     */
    public static List<String> extractTextByPage(String pdfFilePath) {
        List<String> pageTexts = new ArrayList<>();

        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                pageTexts.add("Error: PDF file not found");
                return pageTexts;
            }

            PDDocument document = PDDocument.load(pdfFile);
            int pageCount = document.getNumberOfPages();

            for (int i = 1; i <= pageCount; i++) {
                PDFTextStripper stripper = new PDFTextStripper();
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                String text = stripper.getText(document);
                pageTexts.add(text != null ? text.trim() : "");
            }

            document.close();
        } catch (IOException e) {
            pageTexts.add("Error: " + e.getMessage());
        }

        return pageTexts;
    }

    /**
     * Get the number of pages in a PDF.
     * @param pdfFilePath Path to the PDF file
     * @return Number of pages, or -1 if error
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
            return -1;
        }
    }

    /**
     * Get metadata about a PDF.
     * @param pdfFilePath Path to the PDF file
     * @return PDFMetadata object with document information
     */
    public static PDFMetadata getMetadata(String pdfFilePath) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return new PDFMetadata(-1, -1, false);
            }

            PDDocument document = PDDocument.load(pdfFile);
            int pageCount = document.getNumberOfPages();
            boolean isEncrypted = document.isEncrypted();
            long fileSize = pdfFile.length();

            document.close();

            return new PDFMetadata(pageCount, fileSize, isEncrypted);
        } catch (IOException e) {
            return new PDFMetadata(-1, -1, false);
        }
    }

    /**
     * Check if a PDF is valid and readable.
     * @param pdfFilePath Path to the PDF file
     * @return True if valid, false otherwise
     */
    public static boolean isValidPDF(String pdfFilePath) {
        try {
            File pdfFile = new File(pdfFilePath);
            if (!pdfFile.exists()) {
                return false;
            }

            PDDocument document = PDDocument.load(pdfFile);
            int pageCount = document.getNumberOfPages();
            document.close();

            return pageCount > 0;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Class representing PDF metadata.
     */
    public static class PDFMetadata {
        public int pageCount;
        public long fileSize;
        public boolean isEncrypted;

        public PDFMetadata(int pageCount, long fileSize, boolean isEncrypted) {
            this.pageCount = pageCount;
            this.fileSize = fileSize;
            this.isEncrypted = isEncrypted;
        }

        public String getFileSizeString() {
            if (fileSize <= 0) return "Unknown";
            final String[] units = new String[]{"B", "KB", "MB", "GB"};
            int digitGroups = (int) (Math.log10(fileSize) / Math.log10(1024));
            return String.format("%.2f %s", fileSize / Math.pow(1024, digitGroups), units[digitGroups]);
        }
    }
}
