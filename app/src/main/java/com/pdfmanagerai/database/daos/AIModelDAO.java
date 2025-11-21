package com.pdfmanagerai.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.pdfmanagerai.models.AIModel;

import java.util.List;

/**
 * Data Access Object for AI Model operations.
 * Handles all database operations for AI models.
 */
@Dao
public interface AIModelDAO {

    /**
     * Insert a single model into the database
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertModel(AIModel model);

    /**
     * Insert multiple models into the database
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertModels(List<AIModel> models);

    /**
     * Update an existing model
     */
    @Update
    void updateModel(AIModel model);

    /**
     * Delete a model from the database
     */
    @Delete
    void deleteModel(AIModel model);

    /**
     * Get a model by its ID
     */
    @Query("SELECT * FROM ai_models WHERE id = :id")
    AIModel getModelById(String id);

    /**
     * Get all installed models
     */
    @Query("SELECT * FROM ai_models WHERE is_installed = 1 ORDER BY installed_at DESC")
    List<AIModel> getInstalledModels();

    /**
     * Get all available models
     */
    @Query("SELECT * FROM ai_models ORDER BY name ASC")
    List<AIModel> getAllModels();

    /**
     * Get the last installed model
     */
    @Query("SELECT * FROM ai_models WHERE is_installed = 1 ORDER BY installed_at DESC LIMIT 1")
    AIModel getLastInstalledModel();

    /**
     * Get all models of a specific type
     */
    @Query("SELECT * FROM ai_models WHERE type = :type ORDER BY name ASC")
    List<AIModel> getModelsByType(String type);

    /**
     * Check if a model is installed
     */
    @Query("SELECT is_installed FROM ai_models WHERE id = :id")
    boolean isModelInstalled(String id);

    /**
     * Get count of installed models
     */
    @Query("SELECT COUNT(*) FROM ai_models WHERE is_installed = 1")
    int getInstalledModelCount();

    /**
     * Get total storage used by all models
     */
    @Query("SELECT SUM(size_bytes) FROM ai_models WHERE is_installed = 1")
    long getTotalStorageUsed();

    /**
     * Delete all models
     */
    @Query("DELETE FROM ai_models")
    void deleteAllModels();

    /**
     * Get models with error status
     */
    @Query("SELECT * FROM ai_models WHERE status = 'ERROR'")
    List<AIModel> getModelsWithError();

    /**
     * Update model status
     */
    @Query("UPDATE ai_models SET status = :status WHERE id = :id")
    void updateModelStatus(String id, String status);
}
