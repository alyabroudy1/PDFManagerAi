# Model Gallery & ModelManager Implementation Guide

## Overview

This document provides a complete guide to the Model Gallery Activity and ModelManager Service implementation for the PDF Manager AI application. These components handle the lifecycle of AI models, including discovery, download, installation, and management.

## Architecture

### Component Hierarchy

```
ModelGalleryActivity
    ├── ModelGalleryViewModel
    │   ├── ModelManager (Service)
    │   │   ├── ModelRepository
    │   │   └── OkHttpClient (Downloads)
    │   └── ModelRepository
    │       └── AIModelDAO
    ├── ModelGalleryAdapter
    │   └── ModelViewHolder
    └── UI Components
        ├── RecyclerView
        ├── ProgressBar
        ├── TextView
        └── Button
```

## Components

### 1. AIModel Entity

**File**: `app/src/main/java/com/pdfmanagerai/models/AIModel.java`

Represents an AI model with metadata:

```java
@Entity(tableName = "ai_models")
public class AIModel {
    @PrimaryKey public String id;
    public String name;
    public String description;
    public String version;
    public long sizeBytes;
    public String downloadUrl;
    public String checksum;
    public int minRamMB;
    public int minStorageMB;
    public float avgResponseTimeMs;
    public float qualityScore;
    public boolean isInstalled;
    public long installedAt;
    public String modelPath;
    public ModelType type;
    public ModelStatus status;
}
```

**Model Types**:
- `GEMMA_2B` - 2GB, fast, good quality
- `GEMMA_7B` - 7GB, balanced, excellent quality
- `GEMMA_1_1_2B` - Improved 2B model
- `GEMMA_1_1_7B` - Improved 7B model

**Model Status**:
- `AVAILABLE` - Available for download
- `DOWNLOADING` - Currently downloading
- `INSTALLED` - Successfully installed
- `UPDATING` - Being updated
- `ERROR` - Download failed

### 2. AIModelDAO

**File**: `app/src/main/java/com/pdfmanagerai/database/daos/AIModelDAO.java`

Provides database access operations:

```java
@Dao
public interface AIModelDAO {
    @Insert void insertModel(AIModel model);
    @Insert void insertModels(List<AIModel> models);
    @Update void updateModel(AIModel model);
    @Delete void deleteModel(AIModel model);
    @Query("SELECT * FROM ai_models WHERE id = :id") AIModel getModelById(String id);
    @Query("SELECT * FROM ai_models WHERE is_installed = 1") List<AIModel> getInstalledModels();
    @Query("SELECT * FROM ai_models") List<AIModel> getAllModels();
    // ... more queries
}
```

### 3. ModelRepository

**File**: `app/src/main/java/com/pdfmanagerai/repositories/ModelRepository.java`

Single source of truth for model data:

```java
public class ModelRepository {
    private AIModelDAO modelDAO;
    private ExecutorService executorService;
    
    public void insertModels(List<AIModel> models, OnCompleteCallback callback);
    public void updateModel(AIModel model);
    public void deleteModel(AIModel model);
    public List<AIModel> getInstalledModels();
    public List<AIModel> getAllModels();
    public LiveData<List<AIModel>> getAllModelsLiveData();
    public LiveData<List<AIModel>> getInstalledModelsLiveData();
}
```

### 4. ModelManager Service

**File**: `app/src/main/java/com/pdfmanagerai/services/ModelManager.java`

Manages complete model lifecycle:

#### Key Methods

**Initialize Models**
```java
public void initializeAvailableModels(OnModelsInitializedCallback callback)
```
Initializes 4 Gemma models in the database on first run.

**Download Model**
```java
public void downloadModel(AIModel model, OnDownloadProgressCallback callback)
```
- Downloads model from URL
- Tracks download progress
- Verifies checksum
- Updates database
- Handles errors

**Delete Model**
```java
public void deleteModel(AIModel model, OnModelDeletedCallback callback)
```
- Removes model file from storage
- Updates database
- Frees up storage space

**Get Models**
```java
public void getInstalledModels(OnModelsLoadedCallback callback)
public void getAvailableModels(OnModelsLoadedCallback callback)
```
Retrieves model lists from database.

**Storage Info**
```java
public void getStorageInfo(OnStorageInfoCallback callback)
```
Returns storage usage information.

#### Helper Methods

**Download File**
```java
private void downloadFile(String url, File destination, OnProgressCallback callback)
```
- Uses OkHttpClient
- Streams file to disk
- Tracks progress
- Handles errors

**Verify Checksum**
```java
private boolean verifyChecksum(File file, String expectedChecksum)
```
- Calculates SHA-256 hash
- Compares with expected value
- Ensures file integrity

**Format Bytes**
```java
public static String formatBytes(long bytes)
```
Converts bytes to human-readable format (B, KB, MB, GB, TB).

### 5. ModelGalleryViewModel

**File**: `app/src/main/java/com/pdfmanagerai/viewmodels/ModelGalleryViewModel.java`

Manages UI state and operations:

```java
public class ModelGalleryViewModel extends AndroidViewModel {
    private MutableLiveData<List<AIModel>> availableModelsLiveData;
    private MutableLiveData<List<AIModel>> installedModelsLiveData;
    private MutableLiveData<Integer> downloadProgressLiveData;
    private MutableLiveData<ModelManager.StorageInfo> storageInfoLiveData;
    private MutableLiveData<String> errorMessageLiveData;
    private MutableLiveData<String> successMessageLiveData;
    private MutableLiveData<Boolean> isLoadingLiveData;
    
    public void loadAvailableModels();
    public void loadInstalledModels();
    public void downloadModel(AIModel model);
    public void deleteModel(AIModel model);
    public void refreshStorageInfo();
    public void initializeModels();
}
```

### 6. ModelGalleryAdapter

**File**: `app/src/main/java/com/pdfmanagerai/adapters/ModelGalleryAdapter.java`

Displays models in RecyclerView:

```java
public class ModelGalleryAdapter extends ListAdapter<AIModel, ModelGalleryAdapter.ModelViewHolder> {
    public void bind(AIModel model, OnModelActionListener listener, String currentDownloadingModelId)
}
```

Shows:
- Model name and version
- Description
- Size, quality, speed, RAM requirements
- Download/delete button based on status
- Progress bar during download
- Status indicator

### 7. ModelGalleryActivity

**File**: `app/src/main/java/com/pdfmanagerai/activities/ModelGalleryActivity.java`

Main UI for model management:

#### Lifecycle

1. **onCreate**
   - Initialize UI components
   - Create ViewModel
   - Setup observers
   - Check model initialization

2. **setupObservers**
   - Observe available models
   - Observe download progress
   - Observe storage info
   - Observe error/success messages

3. **onModelAction**
   - Handle download/delete/select actions
   - Show confirmation dialogs
   - Call ViewModel methods

#### Features

- Browse available models
- Download models with progress tracking
- Delete installed models
- View storage usage
- Show error/success messages
- Handle loading states

## Usage

### 1. Add to AndroidManifest.xml

```xml
<activity
    android:name=".activities.ModelGalleryActivity"
    android:label="AI Models"
    android:theme="@style/Theme.PDFManagerAI" />
```

### 2. Launch from TimelineActivity

```java
Intent intent = new Intent(this, ModelGalleryActivity.class);
startActivity(intent);
```

### 3. Add to Navigation Menu

```xml
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@+id/action_models"
        android:title="AI Models"
        android:icon="@drawable/ic_download" />
</menu>
```

## Data Flow

### Download Flow

```
User clicks Download
    ↓
ModelGalleryActivity.onModelAction(DOWNLOAD)
    ↓
showDownloadConfirmation()
    ↓
User confirms
    ↓
ModelGalleryViewModel.downloadModel()
    ↓
ModelManager.downloadModel()
    ↓
Update status to DOWNLOADING
    ↓
Download file with progress tracking
    ↓
Verify checksum
    ↓
Update status to INSTALLED
    ↓
Update database
    ↓
Post success callback
    ↓
ViewModel updates LiveData
    ↓
Activity observes and updates UI
    ↓
Show success message
```

### Delete Flow

```
User clicks Delete
    ↓
ModelGalleryActivity.onModelAction(DELETE)
    ↓
showDeleteConfirmation()
    ↓
User confirms
    ↓
ModelGalleryViewModel.deleteModel()
    ↓
ModelManager.deleteModel()
    ↓
Delete file from storage
    ↓
Update status to AVAILABLE
    ↓
Update database
    ↓
Post success callback
    ↓
ViewModel updates LiveData
    ↓
Activity observes and updates UI
    ↓
Show success message
```

## Database Schema

```sql
CREATE TABLE ai_models (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    description TEXT,
    version TEXT,
    size_bytes INTEGER,
    download_url TEXT,
    checksum TEXT,
    min_ram_mb INTEGER,
    min_storage_mb INTEGER,
    avg_response_time_ms REAL,
    quality_score REAL,
    is_installed INTEGER,
    installed_at INTEGER,
    model_path TEXT,
    type TEXT,
    status TEXT
);
```

## Integration with AppDatabase

Update `AppDatabase.java`:

```java
@Database(
    entities = {
        Document.class,
        ParsedContent.class,
        ChatMessage.class,
        AIModel.class  // Add this
    },
    version = 2
)
public abstract class AppDatabase extends RoomDatabase {
    public abstract AIModelDAO aiModelDAO();  // Add this
}
```

## Error Handling

### Download Errors

- Network errors: Shown in error message
- Checksum mismatch: File deleted, status set to ERROR
- File write errors: Handled and reported

### Storage Errors

- Insufficient space: Checked before download
- Permission errors: Handled gracefully

### Database Errors

- Insert/update failures: Logged and reported
- Query failures: Handled with null checks

## Performance Considerations

1. **Asynchronous Operations**
   - All I/O on background threads
   - UI updates on main thread
   - No blocking operations

2. **Memory Management**
   - Streaming downloads (not loading into memory)
   - Proper resource cleanup
   - ViewModel lifecycle aware

3. **Storage Optimization**
   - Checksum verification prevents re-downloads
   - Efficient file deletion
   - Storage info caching

4. **Network Optimization**
   - OkHttpClient connection pooling
   - Configurable timeouts
   - Retry logic for failures

## Testing

### Unit Tests

```java
// Test ModelManager
@Test public void testDownloadModel() { }
@Test public void testVerifyChecksum() { }
@Test public void testDeleteModel() { }

// Test ModelRepository
@Test public void testInsertModel() { }
@Test public void testGetInstalledModels() { }

// Test ViewModel
@Test public void testDownloadModelFlow() { }
@Test public void testErrorHandling() { }
```

### Integration Tests

```java
// Test complete download flow
@Test public void testCompleteDownloadFlow() { }

// Test storage info updates
@Test public void testStorageInfoUpdates() { }
```

## Future Enhancements

1. **Model Caching**
   - Cache model list to reduce API calls
   - Offline model availability info

2. **Resume Downloads**
   - Resume interrupted downloads
   - Partial file handling

3. **Model Comparison**
   - Side-by-side model comparison
   - Performance benchmarks

4. **Auto-Update**
   - Check for model updates
   - Automatic update option

5. **Model Ratings**
   - User ratings and reviews
   - Community feedback

6. **Custom Models**
   - Upload custom models
   - Fine-tuned model support

## Files Created

1. `AIModel.java` - Entity class
2. `AIModelDAO.java` - Database access
3. `ModelRepository.java` - Data repository
4. `ModelManager.java` - Service
5. `ModelGalleryViewModel.java` - ViewModel
6. `ModelGalleryViewModelFactory.java` - Factory
7. `ModelGalleryAdapter.java` - RecyclerView adapter
8. `ModelGalleryActivity.java` - Main activity
9. `activity_model_gallery.xml` - Activity layout
10. `item_model_gallery.xml` - Item layout
11. `colors.xml` - Color resources (updated)

## Summary

The Model Gallery system provides a complete, production-ready solution for managing AI models in the PDF Manager AI application. It handles:

✅ Model discovery and browsing
✅ Download with progress tracking
✅ Checksum verification
✅ Storage management
✅ Error handling
✅ User-friendly UI
✅ Offline capability
✅ Extensibility for future services

The architecture is clean, testable, and follows Android best practices.
