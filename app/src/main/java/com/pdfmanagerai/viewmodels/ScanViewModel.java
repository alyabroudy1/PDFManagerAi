package com.pdfmanagerai.viewmodels;

import android.app.Application;
import android.graphics.Bitmap;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.pdfmanagerai.repositories.DocumentRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the Scan screen.
 * Manages the state of captured frames and document creation.
 */
public class ScanViewModel extends AndroidViewModel {

    private final DocumentRepository repository;
    // For displaying thumbnails in the UI
    private final MutableLiveData<List<Bitmap>> capturedThumbnails = new MutableLiveData<>(new ArrayList<>());
    // For generating the high-quality PDF
    private final List<byte[]> capturedImageBytes = new ArrayList<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isProcessing = new MutableLiveData<>(false);

    public ScanViewModel(Application application) {
        super(application);
        this.repository = new DocumentRepository(application);
    }

    /**
     * Add a captured frame to the list.
     */
    public void addCapturedFrame(byte[] imageBytes, Bitmap thumbnail) {
        List<Bitmap> thumbnails = capturedThumbnails.getValue();
        if (thumbnails == null) {
            thumbnails = new ArrayList<>();
        }
        thumbnails.add(thumbnail);
        capturedImageBytes.add(imageBytes);
        capturedThumbnails.setValue(thumbnails);
    }

    /**
     * Remove a captured frame by index.
     */
    public void removeFrame(int index) {
        List<Bitmap> thumbnails = capturedThumbnails.getValue();
        if (thumbnails != null && index >= 0 && index < thumbnails.size()) {
            thumbnails.remove(index);
            capturedImageBytes.remove(index);
            capturedThumbnails.setValue(thumbnails);
        }
    }

    /**
     * Get the list of captured frame thumbnails.
     */
    public MutableLiveData<List<Bitmap>> getCapturedThumbnails() {
        return capturedThumbnails;
    }

    /**
     * Get the list of captured image byte arrays.
     */
    public List<byte[]> getCapturedImageBytes() {
        return capturedImageBytes;
    }


    /**
     * Clear all captured frames.
     */
    public void clearFrames() {
        capturedThumbnails.setValue(new ArrayList<>());
        capturedImageBytes.clear();
    }

    /**
     * Get the count of captured frames.
     */
    public int getFrameCount() {
        List<Bitmap> frames = capturedThumbnails.getValue();
        return frames != null ? frames.size() : 0;
    }

    /**
     * Save captured frames as a PDF document.
     */
    public void saveCapturedFramesAsPDF(String documentTitle, OnSaveCallback callback) {
        isProcessing.setValue(true);
        // This will be implemented in Phase 4 (Document Scanning and File Management)
        isProcessing.setValue(false);
        if (callback != null) {
            callback.onSuccess("Document saved successfully");
        }
    }

    /**
     * Get error messages.
     */
    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Set error message.
     */
    public void setErrorMessage(String message) {
        errorMessage.setValue(message);
    }

    /**
     * Get processing state.
     */
    public MutableLiveData<Boolean> getIsProcessing() {
        return isProcessing;
    }

    // ==================== Callback Interface ====================

    public interface OnSaveCallback {
        void onSuccess(String message);
        void onError(Exception e);
    }
}
