package com.pdfmanagerai.viewmodels;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pdfmanagerai.models.AIModel;
import com.pdfmanagerai.repositories.ModelRepository;
import com.pdfmanagerai.services.ModelManager;

import java.util.List;

/**
 * ViewModel for Model Gallery Activity.
 * Manages the state and operations for the model gallery UI.
 */
public class ModelGalleryViewModel extends AndroidViewModel {
    private static final String TAG = "ModelGalleryViewModel";

    private ModelManager modelManager;
    private ModelRepository modelRepository;

    private MutableLiveData<List<AIModel>> availableModelsLiveData;
    private MutableLiveData<List<AIModel>> installedModelsLiveData;
    private MutableLiveData<Integer> downloadProgressLiveData;
    private MutableLiveData<ModelManager.StorageInfo> storageInfoLiveData;
    private MutableLiveData<String> errorMessageLiveData;
    private MutableLiveData<String> successMessageLiveData;
    private MutableLiveData<Boolean> isLoadingLiveData;
    private MutableLiveData<String> currentDownloadingModelIdLiveData;

    public ModelGalleryViewModel(@NonNull Application application, ModelManager modelManager,
                                ModelRepository modelRepository) {
        super(application);
        this.modelManager = modelManager;
        this.modelRepository = modelRepository;

        // Initialize LiveData
        this.availableModelsLiveData = new MutableLiveData<>();
        this.installedModelsLiveData = new MutableLiveData<>();
        this.downloadProgressLiveData = new MutableLiveData<>(0);
        this.storageInfoLiveData = new MutableLiveData<>();
        this.errorMessageLiveData = new MutableLiveData<>();
        this.successMessageLiveData = new MutableLiveData<>();
        this.isLoadingLiveData = new MutableLiveData<>(false);
        this.currentDownloadingModelIdLiveData = new MutableLiveData<>();

        // Load initial data
        loadAvailableModels();
        loadInstalledModels();
        refreshStorageInfo();
    }

    /**
     * Load available models from repository
     */
    public void loadAvailableModels() {
        isLoadingLiveData.setValue(true);
        modelManager.getAvailableModels(new ModelManager.OnModelsLoadedCallback() {
            @Override
            public void onModelsLoaded(List<AIModel> models) {
                Log.d(TAG, "Available models loaded: " + (models != null ? models.size() : 0));
                availableModelsLiveData.setValue(models);
                isLoadingLiveData.setValue(false);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error loading available models: " + error);
                errorMessageLiveData.setValue(error);
                isLoadingLiveData.setValue(false);
            }
        });
    }

    /**
     * Load installed models from repository
     */
    public void loadInstalledModels() {
        modelManager.getInstalledModels(new ModelManager.OnModelsLoadedCallback() {
            @Override
            public void onModelsLoaded(List<AIModel> models) {
                Log.d(TAG, "Installed models loaded: " + (models != null ? models.size() : 0));
                installedModelsLiveData.setValue(models);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error loading installed models: " + error);
                errorMessageLiveData.setValue(error);
            }
        });
    }

    /**
     * Download a model
     */
    public void downloadModel(AIModel model) {
        Log.d(TAG, "Starting download for model: " + model.id);
        currentDownloadingModelIdLiveData.setValue(model.id);

        modelManager.downloadModel(model, new ModelManager.OnDownloadProgressCallback() {
            @Override
            public void onProgress(int progress) {
                downloadProgressLiveData.setValue(progress);
            }

            @Override
            public void onSuccess(AIModel downloadedModel) {
                Log.d(TAG, "Model downloaded successfully: " + downloadedModel.id);
                successMessageLiveData.setValue("Model '" + downloadedModel.name + "' installed successfully");
                currentDownloadingModelIdLiveData.setValue(null);
                downloadProgressLiveData.setValue(0);
                loadAvailableModels();
                loadInstalledModels();
                refreshStorageInfo();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error downloading model: " + error);
                errorMessageLiveData.setValue("Failed to download model: " + error);
                currentDownloadingModelIdLiveData.setValue(null);
                downloadProgressLiveData.setValue(0);
                loadAvailableModels();
            }
        });
    }

    /**
     * Delete a model
     */
    public void deleteModel(AIModel model) {
        Log.d(TAG, "Deleting model: " + model.id);

        modelManager.deleteModel(model, new ModelManager.OnModelDeletedCallback() {
            @Override
            public void onModelDeleted() {
                Log.d(TAG, "Model deleted successfully: " + model.id);
                successMessageLiveData.setValue("Model '" + model.name + "' deleted successfully");
                loadAvailableModels();
                loadInstalledModels();
                refreshStorageInfo();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error deleting model: " + error);
                errorMessageLiveData.setValue("Failed to delete model: " + error);
            }
        });
    }

    /**
     * Refresh storage information
     */
    public void refreshStorageInfo() {
        modelManager.getStorageInfo(new ModelManager.OnStorageInfoCallback() {
            @Override
            public void onStorageInfo(ModelManager.StorageInfo info) {
                Log.d(TAG, "Storage info updated: " + info);
                storageInfoLiveData.setValue(info);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error getting storage info: " + error);
                errorMessageLiveData.setValue(error);
            }
        });
    }

    /**
     * Initialize available models in database
     */
    public void initializeModels() {
        isLoadingLiveData.setValue(true);
        modelManager.initializeAvailableModels(new ModelManager.OnModelsInitializedCallback() {
            @Override
            public void onModelsInitialized(List<AIModel> models) {
                Log.d(TAG, "Models initialized: " + models.size());
                loadAvailableModels();
                isLoadingLiveData.setValue(false);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error initializing models: " + error);
                errorMessageLiveData.setValue(error);
                isLoadingLiveData.setValue(false);
            }
        });
    }

    /**
     * Clear error message
     */
    public void clearErrorMessage() {
        errorMessageLiveData.setValue(null);
    }

    /**
     * Clear success message
     */
    public void clearSuccessMessage() {
        successMessageLiveData.setValue(null);
    }

    // ==================== LiveData Getters ====================

    public LiveData<List<AIModel>> getAvailableModels() {
        return availableModelsLiveData;
    }

    public LiveData<List<AIModel>> getInstalledModels() {
        return installedModelsLiveData;
    }

    public LiveData<Integer> getDownloadProgress() {
        return downloadProgressLiveData;
    }

    public LiveData<ModelManager.StorageInfo> getStorageInfo() {
        return storageInfoLiveData;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessageLiveData;
    }

    public LiveData<String> getSuccessMessage() {
        return successMessageLiveData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoadingLiveData;
    }

    public LiveData<String> getCurrentDownloadingModelId() {
        return currentDownloadingModelIdLiveData;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (modelManager != null) {
            modelManager.shutdown();
        }
        if (modelRepository != null) {
            modelRepository.shutdown();
        }
    }
}
