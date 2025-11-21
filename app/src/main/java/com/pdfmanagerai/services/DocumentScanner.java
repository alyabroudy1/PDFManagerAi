package com.pdfmanagerai.services;

import android.content.Context;
import android.graphics.Bitmap;

import com.pdfmanagerai.database.entities.Document;
import com.pdfmanagerai.repositories.DocumentRepository;
import com.pdfmanagerai.utils.FileUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service for managing the complete document scanning workflow.
 * Handles frame capture, PDF generation, and document storage.
 */
public class DocumentScanner {

    private final Context context;
    private final DocumentRepository repository;
    private final ExecutorService executorService;

    public DocumentScanner(Context context, DocumentRepository repository) {
        this.context = context;
        this.repository = repository;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Save captured frames as a PDF document.
     * @param imageBytesList List of captured image byte arrays
     * @param thumbnails List of captured thumbnail bitmaps
     * @param documentTitle Title for the document
     * @param callback Callback for operation result
     */
    public void saveScanAsPDF(List<byte[]> imageBytesList, List<Bitmap> thumbnails, String documentTitle, OnScanCompleteCallback callback) {
        executorService.execute(() -> {
            try {
                // Generate unique filename
                String filename = FileUtils.generateUniqueFilename("scan", "pdf");
                String filePath = FileUtils.getDocumentsDirectory(context).getAbsolutePath() + "/" + filename;

                // Generate PDF from frames
                boolean success = PDFGenerator.generatePDFFromImageBytes(context, imageBytesList, filePath);

                if (!success) {
                    if (callback != null) {
                        callback.onError(new Exception("Failed to generate PDF"));
                    }
                    return;
                }

                // Create document entity
                Document document = new Document(documentTitle, filePath, System.currentTimeMillis());
                document.setLanguage("en");

                // Generate thumbnail
                if (!thumbnails.isEmpty()) {
                    Bitmap thumbnail = thumbnails.get(0);
                    String thumbnailFilename = FileUtils.generateUniqueFilename("thumb", "jpg");
                    String thumbnailPath = FileUtils.getThumbnailsDirectory(context).getAbsolutePath() + "/" + thumbnailFilename;
                    FileUtils.saveThumbnail(context, thumbnail, thumbnailFilename);
                    document.setThumbnailPath(thumbnailPath);
                }

                // Save document to database
                repository.insertDocument(document, new DocumentRepository.OnRepositoryCallback<Long>() {
                    @Override
                    public void onSuccess(Long documentId) {
                        if (callback != null) {
                            callback.onSuccess(documentId.intValue());
                        }
                    }

                    @Override
                    public void onError(Exception e) {
                        if (callback != null) {
                            callback.onError(e);
                        }
                    }
                });

            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Upload an existing PDF file.
     * @param pdfFilePath Path to the PDF file
     * @param documentTitle Title for the document
     * @param callback Callback for operation result
     */
    public void uploadPDF(String pdfFilePath, String documentTitle, OnScanCompleteCallback callback) {
        executorService.execute(() -> {
            try {
                // Copy file to app's documents directory
                String filename = FileUtils.generateUniqueFilename("upload", "pdf");
                String destinationPath = FileUtils.getDocumentsDirectory(context).getAbsolutePath() + "/" + filename;

                // Copy file
                copyFile(pdfFilePath, destinationPath);

                // Create document entity
                Document document = new Document(documentTitle, destinationPath, System.currentTimeMillis());
                document.setLanguage("en");

                // Save document to database
                repository.insertDocument(document, new DocumentRepository.OnRepositoryCallback<Long>() {
                    @Override
                    public void onSuccess(Long documentId) {
                        if (callback != null) {
                            callback.onSuccess(documentId.intValue());
                        }
                    }

                    @Override
                    public void onError(Exception e) {
                        if (callback != null) {
                            callback.onError(e);
                        }
                    }
                });

            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Copy a file from source to destination.
     * @param source Source file path
     * @param destination Destination file path
     * @throws Exception If copy fails
     */
    private void copyFile(String source, String destination) throws Exception {
        byte[] buffer = new byte[1024];
        int length;
        try (java.io.FileInputStream fis = new java.io.FileInputStream(source);
             java.io.FileOutputStream fos = new java.io.FileOutputStream(destination)) {
            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
        }
    }

    /**
     * Delete a scanned document.
     * @param documentId ID of the document to delete
     */
    public void deleteDocument(int documentId) {
        repository.deleteDocument(documentId);
    }

    /**
     * Get storage space information.
     * @return StorageInfo object with available and total space
     */
    public StorageInfo getStorageInfo() {
        java.io.File documentsDir = FileUtils.getDocumentsDirectory(context);
        long availableSpace = documentsDir.getFreeSpace();
        long totalSpace = documentsDir.getTotalSpace();
        long usedSpace = totalSpace - availableSpace;

        return new StorageInfo(usedSpace, availableSpace, totalSpace);
    }

    /**
     * Shutdown the executor service.
     */
    public void shutdown() {
        executorService.shutdown();
    }

    /**
     * Callback interface for scan operations.
     */
    public interface OnScanCompleteCallback {
        void onSuccess(int documentId);
        void onError(Exception e);
    }

    /**
     * Class representing storage information.
     */
    public static class StorageInfo {
        public long usedSpace;
        public long availableSpace;
        public long totalSpace;

        public StorageInfo(long usedSpace, long availableSpace, long totalSpace) {
            this.usedSpace = usedSpace;
            this.availableSpace = availableSpace;
            this.totalSpace = totalSpace;
        }

        public double getUsagePercentage() {
            if (totalSpace == 0) return 0;
            return (usedSpace / (double) totalSpace) * 100;
        }
    }
}
