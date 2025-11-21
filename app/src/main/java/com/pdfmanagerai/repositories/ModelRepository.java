package com.pdfmanagerai.repositories;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pdfmanagerai.database.daos.AIModelDAO;
import com.pdfmanagerai.models.AIModel;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository for managing AI model data.
 * Provides a single source of truth for model data operations.
 */
public class ModelRepository {
    private static final String TAG = "ModelRepository";
    private AIModelDAO modelDAO;
    private ExecutorService executorService;
    private MutableLiveData<List<AIModel>> allModelsLiveData;
    private MutableLiveData<List<AIModel>> installedModelsLiveData;

    public ModelRepository(AIModelDAO modelDAO) {
        this.modelDAO = modelDAO;
        this.executorService = Executors.newFixedThreadPool(2);
        this.allModelsLiveData = new MutableLiveData<>();
        this.installedModelsLiveData = new MutableLiveData<>();
    }

    /**
     * Insert a single model
     */
    public void insertModel(AIModel model, OnCompleteCallback callback) {
        executorService.execute(() -> {
            try {
                modelDAO.insertModel(model);
                Log.d(TAG, "Model inserted: " + model.id);
                if (callback != null) {
                    callback.onComplete();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error inserting model", e);
                if (callback != null) {
                    callback.onError(e.getMessage());
                }
            }
        });
    }

    /**
     * Insert multiple models
     */
    public void insertModels(List<AIModel> models, OnCompleteCallback callback) {
        executorService.execute(() -> {
            try {
                modelDAO.insertModels(models);
                Log.d(TAG, "Inserted " + models.size() + " models");
                loadAllModels();
                if (callback != null) {
                    callback.onComplete();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error inserting models", e);
                if (callback != null) {
                    callback.onError(e.getMessage());
                }
            }
        });
    }

    /**
     * Update an existing model
     */
    public void updateModel(AIModel model) {
        executorService.execute(() -> {
            try {
                modelDAO.updateModel(model);
                Log.d(TAG, "Model updated: " + model.id);
                loadAllModels();
                loadInstalledModels();
            } catch (Exception e) {
                Log.e(TAG, "Error updating model", e);
            }
        });
    }

    /**
     * Update model status
     */
    public void updateModelStatus(String modelId, AIModel.ModelStatus status) {
        executorService.execute(() -> {
            try {
                modelDAO.updateModelStatus(modelId, status.name());
                Log.d(TAG, "Model status updated: " + modelId + " -> " + status);
                loadAllModels();
            } catch (Exception e) {
                Log.e(TAG, "Error updating model status", e);
            }
        });
    }

    /**
     * Delete a model
     */
    public void deleteModel(AIModel model) {
        executorService.execute(() -> {
            try {
                modelDAO.deleteModel(model);
                Log.d(TAG, "Model deleted: " + model.id);
                loadAllModels();
                loadInstalledModels();
            } catch (Exception e) {
                Log.e(TAG, "Error deleting model", e);
            }
        });
    }

    /**
     * Get a model by ID synchronously
     */
    public AIModel getModelById(String id) {
        try {
            return modelDAO.getModelById(id);
        } catch (Exception e) {
            Log.e(TAG, "Error getting model by ID", e);
            return null;
        }
    }

    /**
     * Get all installed models synchronously
     */
    public List<AIModel> getInstalledModels() {
        try {
            return modelDAO.getInstalledModels();
        } catch (Exception e) {
            Log.e(TAG, "Error getting installed models", e);
            return null;
        }
    }

    /**
     * Get all models synchronously
     */
    public List<AIModel> getAllModels() {
        try {
            return modelDAO.getAllModels();
        } catch (Exception e) {
            Log.e(TAG, "Error getting all models", e);
            return null;
        }
    }

    /**
     * Get the last installed model
     */
    public AIModel getLastInstalledModel() {
        try {
            return modelDAO.getLastInstalledModel();
        } catch (Exception e) {
            Log.e(TAG, "Error getting last installed model", e);
            return null;
        }
    }

    /**
     * Get all models as LiveData
     */
    public LiveData<List<AIModel>> getAllModelsLiveData() {
        loadAllModels();
        return allModelsLiveData;
    }

    /**
     * Get installed models as LiveData
     */
    public LiveData<List<AIModel>> getInstalledModelsLiveData() {
        loadInstalledModels();
        return installedModelsLiveData;
    }

    /**
     * Load all models asynchronously
     */
    private void loadAllModels() {
        executorService.execute(() -> {
            try {
                List<AIModel> models = modelDAO.getAllModels();
                allModelsLiveData.postValue(models);
                Log.d(TAG, "Loaded " + models.size() + " models");
            } catch (Exception e) {
                Log.e(TAG, "Error loading all models", e);
            }
        });
    }

    /**
     * Load installed models asynchronously
     */
    private void loadInstalledModels() {
        executorService.execute(() -> {
            try {
                List<AIModel> models = modelDAO.getInstalledModels();
                installedModelsLiveData.postValue(models);
                Log.d(TAG, "Loaded " + models.size() + " installed models");
            } catch (Exception e) {
                Log.e(TAG, "Error loading installed models", e);
            }
        });
    }

    /**
     * Get count of installed models
     */
    public int getInstalledModelCount() {
        try {
            return modelDAO.getInstalledModelCount();
        } catch (Exception e) {
            Log.e(TAG, "Error getting installed model count", e);
            return 0;
        }
    }

    /**
     * Get total storage used
     */
    public long getTotalStorageUsed() {
        try {
            return modelDAO.getTotalStorageUsed();
        } catch (Exception e) {
            Log.e(TAG, "Error getting total storage used", e);
            return 0;
        }
    }

    /**
     * Shutdown the repository
     */
    public void shutdown() {
        executorService.shutdown();
    }

    /**
     * Callback interface for async operations
     */
    public interface OnCompleteCallback {
        void onComplete();
        void onError(String error);
    }
}
