package com.pdfmanagerai.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Represents an AI model available for download and use.
 * Stores metadata about Gemma models and other AI services.
 */
@Entity(tableName = "ai_models")
public class AIModel {
    @NonNull
    @PrimaryKey
    public String id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "version")
    public String version;

    @ColumnInfo(name = "size_bytes")
    public long sizeBytes;

    @ColumnInfo(name = "download_url")
    public String downloadUrl;

    @ColumnInfo(name = "checksum")
    public String checksum;

    @ColumnInfo(name = "min_ram_mb")
    public int minRamMB;

    @ColumnInfo(name = "min_storage_mb")
    public int minStorageMB;

    @ColumnInfo(name = "avg_response_time_ms")
    public float avgResponseTimeMs;

    @ColumnInfo(name = "quality_score")
    public float qualityScore;

    @ColumnInfo(name = "is_installed")
    public boolean isInstalled;

    @ColumnInfo(name = "installed_at")
    public long installedAt;

    @ColumnInfo(name = "model_path")
    public String modelPath;

    @ColumnInfo(name = "type")
    public ModelType type;

    @ColumnInfo(name = "status")
    public ModelStatus status;

    // Constructor
    public AIModel() {
    }

    public AIModel(String id, String name, String description, String version,
                   long sizeBytes, String downloadUrl, String checksum,
                   int minRamMB, int minStorageMB, ModelType type) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.version = version;
        this.sizeBytes = sizeBytes;
        this.downloadUrl = downloadUrl;
        this.checksum = checksum;
        this.minRamMB = minRamMB;
        this.minStorageMB = minStorageMB;
        this.type = type;
        this.status = ModelStatus.AVAILABLE;
        this.isInstalled = false;
    }

    /**
     * Model types supported by the application
     */
    public enum ModelType {
        GEMMA_2B("Gemma 2B", 2000, 75),
        GEMMA_7B("Gemma 7B", 4000, 95),
        GEMMA_1_1_2B("Gemma 1.1 2B", 2000, 78),
        GEMMA_1_1_7B("Gemma 1.1 7B", 4000, 97);

        public final String displayName;
        public final int avgResponseTimeMs;
        public final float qualityScore;

        ModelType(String displayName, int avgResponseTimeMs, float qualityScore) {
            this.displayName = displayName;
            this.avgResponseTimeMs = avgResponseTimeMs;
            this.qualityScore = qualityScore;
        }
    }

    /**
     * Current status of the model
     */
    public enum ModelStatus {
        AVAILABLE("Available"),
        DOWNLOADING("Downloading"),
        INSTALLED("Installed"),
        UPDATING("Updating"),
        ERROR("Error");

        public final String displayName;

        ModelStatus(String displayName) {
            this.displayName = displayName;
        }
    }

    @Override
    public String toString() {
        return "AIModel{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", status=" + status +
                ", isInstalled=" + isInstalled +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        AIModel aiModel = (AIModel) o;

        if (sizeBytes != aiModel.sizeBytes) return false;
        if (minRamMB != aiModel.minRamMB) return false;
        if (minStorageMB != aiModel.minStorageMB) return false;
        if (Float.compare(aiModel.avgResponseTimeMs, avgResponseTimeMs) != 0) return false;
        if (Float.compare(aiModel.qualityScore, qualityScore) != 0) return false;
        if (isInstalled != aiModel.isInstalled) return false;
        if (installedAt != aiModel.installedAt) return false;
        if (!id.equals(aiModel.id)) return false;
        if (!name.equals(aiModel.name)) return false;
        if (description != null ? !description.equals(aiModel.description) : aiModel.description != null)
            return false;
        if (!version.equals(aiModel.version)) return false;
        if (!downloadUrl.equals(aiModel.downloadUrl)) return false;
        if (!checksum.equals(aiModel.checksum)) return false;
        if (modelPath != null ? !modelPath.equals(aiModel.modelPath) : aiModel.modelPath != null)
            return false;
        if (type != aiModel.type) return false;
        return status == aiModel.status;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
