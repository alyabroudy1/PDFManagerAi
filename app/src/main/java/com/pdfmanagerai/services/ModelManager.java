package com.pdfmanagerai.services;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.pdfmanagerai.models.AIModel;
import com.pdfmanagerai.repositories.ModelRepository;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * ModelManager handles the complete lifecycle of AI models.
 * Manages downloading, installing, deleting, and switching models.
 */
public class ModelManager {
    private static final String TAG = "ModelManager";
    private static final String MODELS_DIR = "ai_models";
    private static final int BUFFER_SIZE = 8192;

    private Context context;
    private ModelRepository modelRepository;
    private ExecutorService executorService;
    private Handler mainHandler;
    private OkHttpClient httpClient;

    public ModelManager(Context context, ModelRepository modelRepository) {
        this.context = context;
        this.modelRepository = modelRepository;
        this.executorService = Executors.newFixedThreadPool(2);
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.httpClient = new OkHttpClient();
    }

    /**
     * Initialize available models in the database
     */
    public void initializeAvailableModels(OnModelsInitializedCallback callback) {
        executorService.execute(() -> {
            try {
                List<AIModel> models = new ArrayList<>();

                // Gemma 2B
                models.add(createModelMetadata(
                    "gemma-2b",
                    "Gemma 2B",
                    "Lightweight model optimized for fast responses on mobile devices",
                    "1.0",
                    2_000_000_000L,
                    "https://huggingface.co/google/gemma-2b/resolve/main/model.onnx",
                    "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6",
                    4096,
                    2048,
                    AIModel.ModelType.GEMMA_2B
                ));

                // Gemma 7B
                models.add(createModelMetadata(
                    "gemma-7b",
                    "Gemma 7B",
                    "Balanced model with excellent response quality and reasonable speed",
                    "1.0",
                    7_000_000_000L,
                    "https://huggingface.co/google/gemma-7b/resolve/main/model.onnx",
                    "b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7",
                    8192,
                    7168,
                    AIModel.ModelType.GEMMA_7B
                ));

                // Gemma 1.1 2B
                models.add(createModelMetadata(
                    "gemma-1.1-2b",
                    "Gemma 1.1 2B",
                    "Improved lightweight model with better quality than 1.0",
                    "1.1",
                    2_100_000_000L,
                    "https://huggingface.co/google/gemma-1.1-2b/resolve/main/model.onnx",
                    "c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8",
                    4096,
                    2100,
                    AIModel.ModelType.GEMMA_1_1_2B
                ));

                // Gemma 1.1 7B
                models.add(createModelMetadata(
                    "gemma-1.1-7b",
                    "Gemma 1.1 7B",
                    "Improved balanced model with superior response quality",
                    "1.1",
                    7_100_000_000L,
                    "https://huggingface.co/google/gemma-1.1-7b/resolve/main/model.onnx",
                    "d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8s9",
                    8192,
                    7200,
                    AIModel.ModelType.GEMMA_1_1_7B
                ));

                // Save to database
                modelRepository.insertModels(models, new ModelRepository.OnCompleteCallback() {
                    @Override
                    public void onComplete() {
                        Log.d(TAG, "Models initialized successfully");
                        mainHandler.post(() -> callback.onModelsInitialized(models));
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "Error initializing models: " + error);
                        mainHandler.post(() -> callback.onError(error));
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Exception during model initialization", e);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * Download a model from the internet
     */
    public void downloadModel(AIModel model, OnDownloadProgressCallback callback) {
        executorService.execute(() -> {
            try {
                Log.d(TAG, "Starting download for model: " + model.id);

                // Create models directory
                File modelsDir = new File(context.getFilesDir(), MODELS_DIR);
                if (!modelsDir.exists()) {
                    modelsDir.mkdirs();
                }

                File modelFile = new File(modelsDir, model.id + ".onnx");

                // Update status to downloading
                model.status = AIModel.ModelStatus.DOWNLOADING;
                modelRepository.updateModel(model);

                // Download file with progress tracking
                downloadFile(model.downloadUrl, modelFile, progress -> {
                    mainHandler.post(() -> callback.onProgress(progress));
                });

                Log.d(TAG, "Download completed, verifying checksum");

                // Verify checksum
                if (!verifyChecksum(modelFile, model.checksum)) {
                    throw new IOException("Checksum verification failed for model: " + model.id);
                }

                // Update model as installed
                model.status = AIModel.ModelStatus.INSTALLED;
                model.modelPath = modelFile.getAbsolutePath();
                model.installedAt = System.currentTimeMillis();
                model.isInstalled = true;
                modelRepository.updateModel(model);

                Log.d(TAG, "Model installed successfully: " + model.id);
                mainHandler.post(() -> callback.onSuccess(model));

            } catch (Exception e) {
                Log.e(TAG, "Error downloading model", e);
                model.status = AIModel.ModelStatus.ERROR;
                modelRepository.updateModel(model);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * Delete a model from device storage
     */
    public void deleteModel(AIModel model, OnModelDeletedCallback callback) {
        executorService.execute(() -> {
            try {
                Log.d(TAG, "Deleting model: " + model.id);

                if (model.modelPath != null) {
                    File modelFile = new File(model.modelPath);
                    if (modelFile.exists()) {
                        boolean deleted = modelFile.delete();
                        if (!deleted) {
                            Log.w(TAG, "Failed to delete model file: " + model.modelPath);
                        }
                    }
                }

                // Update model status
                model.status = AIModel.ModelStatus.AVAILABLE;
                model.isInstalled = false;
                model.modelPath = null;
                model.installedAt = 0;
                modelRepository.updateModel(model);

                Log.d(TAG, "Model deleted successfully: " + model.id);
                mainHandler.post(callback::onModelDeleted);

            } catch (Exception e) {
                Log.e(TAG, "Error deleting model", e);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * Get all installed models
     */
    public void getInstalledModels(OnModelsLoadedCallback callback) {
        executorService.execute(() -> {
            try {
                List<AIModel> models = modelRepository.getInstalledModels();
                Log.d(TAG, "Loaded " + (models != null ? models.size() : 0) + " installed models");
                mainHandler.post(() -> callback.onModelsLoaded(models));
            } catch (Exception e) {
                Log.e(TAG, "Error getting installed models", e);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * Get all available models
     */
    public void getAvailableModels(OnModelsLoadedCallback callback) {
        executorService.execute(() -> {
            try {
                List<AIModel> models = modelRepository.getAllModels();
                Log.d(TAG, "Loaded " + (models != null ? models.size() : 0) + " available models");
                mainHandler.post(() -> callback.onModelsLoaded(models));
            } catch (Exception e) {
                Log.e(TAG, "Error getting available models", e);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * Get storage information
     */
    public void getStorageInfo(OnStorageInfoCallback callback) {
        executorService.execute(() -> {
            try {
                File modelsDir = new File(context.getFilesDir(), MODELS_DIR);
                long usedBytes = calculateDirectorySize(modelsDir);
                long totalBytes = context.getFilesDir().getTotalSpace();
                long freeBytes = context.getFilesDir().getFreeSpace();

                StorageInfo info = new StorageInfo(usedBytes, totalBytes, freeBytes);
                Log.d(TAG, String.format("Storage: Used=%s, Total=%s, Free=%s",
                    formatBytes(usedBytes), formatBytes(totalBytes), formatBytes(freeBytes)));

                mainHandler.post(() -> callback.onStorageInfo(info));

            } catch (Exception e) {
                Log.e(TAG, "Error getting storage info", e);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    /**
     * Download a file from URL with progress tracking
     */
    private void downloadFile(String url, File destination, OnProgressCallback callback) throws IOException {
        Request request = new Request.Builder().url(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Download failed with code: " + response.code());
            }

            ResponseBody body = response.body();
            if (body == null) {
                throw new IOException("Response body is null");
            }

            long totalSize = body.contentLength();
            long downloadedSize = 0;

            try (InputStream input = body.byteStream();
                 OutputStream output = new FileOutputStream(destination)) {

                byte[] buffer = new byte[BUFFER_SIZE];
                int bytesRead;

                while ((bytesRead = input.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                    downloadedSize += bytesRead;

                    int progress = (int) ((downloadedSize * 100) / totalSize);
                    callback.onProgress(progress);

                    Log.d(TAG, String.format("Download progress: %d%% (%s / %s)",
                        progress, formatBytes(downloadedSize), formatBytes(totalSize)));
                }
            }
        }
    }

    /**
     * Verify file checksum
     */
    private boolean verifyChecksum(File file, String expectedChecksum) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int bytesRead;

                while ((bytesRead = fis.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }

            String fileChecksum = bytesToHex(digest.digest());
            boolean matches = fileChecksum.equalsIgnoreCase(expectedChecksum);

            Log.d(TAG, "Checksum verification: " + (matches ? "PASSED" : "FAILED"));
            if (!matches) {
                Log.d(TAG, "Expected: " + expectedChecksum);
                Log.d(TAG, "Got: " + fileChecksum);
            }

            return matches;

        } catch (Exception e) {
            Log.e(TAG, "Error verifying checksum", e);
            throw new IOException("Checksum verification error", e);
        }
    }

    /**
     * Calculate directory size recursively
     */
    private long calculateDirectorySize(File directory) {
        long size = 0;

        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        size += calculateDirectorySize(file);
                    } else {
                        size += file.length();
                    }
                }
            }
        }

        return size;
    }

    /**
     * Convert bytes to hex string
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Format bytes to human readable format
     */
    public static String formatBytes(long bytes) {
        if (bytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
        return String.format("%.1f %s", bytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }

    /**
     * Create model metadata
     */
    private AIModel createModelMetadata(String id, String name, String description,
                                       String version, long sizeBytes, String downloadUrl,
                                       String checksum, int minRamMB, int minStorageMB,
                                       AIModel.ModelType type) {
        AIModel model = new AIModel(id, name, description, version, sizeBytes, downloadUrl,
            checksum, minRamMB, minStorageMB, type);
        model.avgResponseTimeMs = type.avgResponseTimeMs;
        model.qualityScore = type.qualityScore;
        return model;
    }

    /**
     * Shutdown the manager
     */
    public void shutdown() {
        executorService.shutdown();
    }

    // ==================== Callbacks ====================

    public interface OnDownloadProgressCallback {
        void onProgress(int progress);
        void onSuccess(AIModel model);
        void onError(String error);
    }

    public interface OnModelDeletedCallback {
        void onModelDeleted();
        void onError(String error);
    }

    public interface OnModelsLoadedCallback {
        void onModelsLoaded(List<AIModel> models);
        void onError(String error);
    }

    public interface OnStorageInfoCallback {
        void onStorageInfo(StorageInfo info);
        void onError(String error);
    }

    public interface OnProgressCallback {
        void onProgress(int progress);
    }

    public interface OnModelsInitializedCallback {
        void onModelsInitialized(List<AIModel> models);
        void onError(String error);
    }

    // ==================== Helper Classes ====================

    /**
     * Storage information
     */
    public static class StorageInfo {
        public long usedBytes;
        public long totalBytes;
        public long freeBytes;

        public StorageInfo(long usedBytes, long totalBytes, long freeBytes) {
            this.usedBytes = usedBytes;
            this.totalBytes = totalBytes;
            this.freeBytes = freeBytes;
        }

        public double getUsagePercentage() {
            if (totalBytes == 0) return 0;
            return (usedBytes * 100.0) / totalBytes;
        }

        @Override
        public String toString() {
            return String.format("Storage: Used=%s, Total=%s, Free=%s (%.1f%%)",
                ModelManager.formatBytes(usedBytes),
                ModelManager.formatBytes(totalBytes),
                ModelManager.formatBytes(freeBytes),
                getUsagePercentage());
        }
    }
}
