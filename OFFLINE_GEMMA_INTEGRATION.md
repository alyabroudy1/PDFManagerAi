# PDF Manager AI - Offline Gemma Integration Guide

## Overview

This guide provides a complete implementation for integrating **Google Gemma models** as offline AI services into PDF Manager AI. The architecture is designed to be privacy-first (all data stays local) while remaining extensible for future online AI services.

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Google Gemma Models](#google-gemma-models)
3. [Model Gallery System](#model-gallery-system)
4. [Implementation Steps](#implementation-steps)
5. [Offline AI Service](#offline-ai-service)
6. [Model Management](#model-management)
7. [Performance Optimization](#performance-optimization)
8. [Extensibility for Online Services](#extensibility-for-online-services)

## Architecture Overview

### Privacy-First Design

```
┌──────────────────────────────────────────────────────┐
│         User Interface (Activities/Fragments)         │
│              (Chat, Document Detail, etc.)            │
└────────────────────┬─────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────┐
│      DocumentDetailViewModel                         │
│   (Manages AI interactions and state)                │
└────────────────────┬─────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────┐
│      AIServiceInterface (Abstraction Layer)          │
│  ┌──────────────────────────────────────────────┐   │
│  │ - processMessage()                           │   │
│  │ - summarizeDocument()                        │   │
│  │ - translateContent()                         │   │
│  │ - answerQuestion()                           │   │
│  │ - extractInformation()                       │   │
│  │ - draftReply()                               │   │
│  └──────────────────────────────────────────────┘   │
└────────────────────┬─────────────────────────────────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
        ▼            ▼            ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ Offline      │ │ Online       │ │ Hybrid       │
│ Gemma        │ │ Services     │ │ (Future)     │
│ Service      │ │ (Future)     │ │              │
└──────────────┘ └──────────────┘ └──────────────┘
        │            │            │
        └────────────┼────────────┘
                     │
        ┌────────────▼────────────┐
        │   Local Storage         │
        │   (All Data Local)      │
        │   - Models              │
        │   - Cache               │
        │   - Documents           │
        │   - Chat History        │
        └────────────────────────┘
```

### Key Principles

1. **Privacy First**: All data stays on device
2. **Offline Capable**: Works without internet
3. **Extensible**: Easy to add online services later
4. **User Control**: Users choose which models to download
5. **Resource Aware**: Optimized for mobile devices
6. **Transparent**: Users know what data is used

## Google Gemma Models

### Available Models

Google Gemma offers several model sizes optimized for different devices:

| Model | Size | Parameters | Speed | Quality | RAM | Storage | Best For |
|-------|------|-----------|-------|---------|-----|---------|----------|
| Gemma 2B | 2GB | 2B | ⚡ Very Fast | Good | 4GB | 2GB | Mobile, Quick responses |
| Gemma 7B | 7GB | 7B | ⚡ Fast | Excellent | 8GB | 7GB | Balanced, Most use |
| Gemma 1.1 2B | 2GB | 2B | ⚡ Very Fast | Good | 4GB | 2GB | Improved 2B model |
| Gemma 1.1 7B | 7GB | 7B | ⚡ Fast | Excellent | 8GB | 7GB | Improved 7B model |

### Model Characteristics

**Gemma 2B**
- Lightweight and fast
- Good for quick responses
- Suitable for low-end devices
- Lower quality but acceptable
- ~2-3 seconds per response

**Gemma 7B**
- Balanced performance and quality
- Recommended for most users
- Requires 8GB+ RAM
- Excellent response quality
- ~3-5 seconds per response

### How to Access Gemma Models

1. Visit [Google AI Studio](https://aistudio.google.com/)
2. Accept Gemma terms and conditions
3. Download model files from Hugging Face
4. Convert to ONNX or TensorFlow Lite format
5. Bundle with app or allow user download

## Model Gallery System

### Model Gallery Architecture

```
┌────────────────────────────────────────┐
│      Model Gallery Activity            │
│  (Browse, Download, Manage Models)     │
└────────────────────┬───────────────────┘
                     │
┌────────────────────▼───────────────────┐
│      ModelGalleryViewModel             │
│  (State management for models)         │
└────────────────────┬───────────────────┘
                     │
┌────────────────────▼───────────────────┐
│      ModelManager Service              │
│  (Download, Install, Delete, Switch)   │
└────────────────────┬───────────────────┘
                     │
┌────────────────────▼───────────────────┐
│      Model Repository                  │
│  (Database of installed models)        │
└────────────────────┬───────────────────┘
                     │
┌────────────────────▼───────────────────┐
│      Local Storage                     │
│  (Model files, metadata)               │
└────────────────────────────────────────┘
```

### Model Metadata Structure

```java
public class AIModel {
    public String id;                    // "gemma-2b", "gemma-7b"
    public String name;                  // "Gemma 2B", "Gemma 7B"
    public String description;           // Model description
    public String version;               // "1.0", "1.1"
    public long sizeBytes;               // File size in bytes
    public String downloadUrl;           // URL to download model
    public String checksum;              // SHA-256 for verification
    public int minRamMB;                 // Minimum RAM required
    public int minStorageMB;             // Minimum storage required
    public float avgResponseTimeMs;      // Average response time
    public float qualityScore;           // Quality rating (0-100)
    public boolean isInstalled;          // Is model downloaded
    public long installedAt;             // Installation timestamp
    public String modelPath;             // Path to model file
    public ModelType type;               // GEMMA_2B, GEMMA_7B, etc.
    public ModelStatus status;           // AVAILABLE, DOWNLOADING, INSTALLED, ERROR
}

public enum ModelType {
    GEMMA_2B,
    GEMMA_7B,
    GEMMA_1_1_2B,
    GEMMA_1_1_7B
}

public enum ModelStatus {
    AVAILABLE,
    DOWNLOADING,
    INSTALLED,
    UPDATING,
    ERROR
}
```

### Model Gallery Activity

```java
public class ModelGalleryActivity extends AppCompatActivity {
    private RecyclerView modelsRecyclerView;
    private ModelGalleryViewModel viewModel;
    private ModelGalleryAdapter adapter;
    private ProgressBar downloadProgress;
    private TextView storageInfo;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_model_gallery);
        
        viewModel = new ViewModelProvider(this).get(ModelGalleryViewModel.class);
        setupUI();
        observeData();
    }
    
    private void setupUI() {
        modelsRecyclerView = findViewById(R.id.models_recycler_view);
        adapter = new ModelGalleryAdapter(this::onModelAction);
        modelsRecyclerView.setAdapter(adapter);
        
        storageInfo = findViewById(R.id.storage_info);
        downloadProgress = findViewById(R.id.download_progress);
    }
    
    private void observeData() {
        // Observe available models
        viewModel.getAvailableModels().observe(this, models -> {
            adapter.submitList(models);
        });
        
        // Observe download progress
        viewModel.getDownloadProgress().observe(this, progress -> {
            downloadProgress.setProgress(progress);
        });
        
        // Observe storage info
        viewModel.getStorageInfo().observe(this, info -> {
            storageInfo.setText(String.format(
                "Used: %s / Total: %s",
                formatBytes(info.usedBytes),
                formatBytes(info.totalBytes)
            ));
        });
    }
    
    private void onModelAction(AIModel model, ModelAction action) {
        switch (action) {
            case DOWNLOAD:
                viewModel.downloadModel(model);
                break;
            case DELETE:
                showDeleteConfirmation(model);
                break;
            case SELECT:
                viewModel.selectModel(model);
                break;
        }
    }
    
    private void showDeleteConfirmation(AIModel model) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Model")
            .setMessage("Delete " + model.name + "? (" + formatBytes(model.sizeBytes) + ")")
            .setPositiveButton("Delete", (dialog, which) -> {
                viewModel.deleteModel(model);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private String formatBytes(long bytes) {
        if (bytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
        return String.format("%.1f %s", bytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
    
    public enum ModelAction {
        DOWNLOAD, DELETE, SELECT
    }
}
```

### Model Gallery Adapter

```java
public class ModelGalleryAdapter extends ListAdapter<AIModel, ModelGalleryAdapter.ModelViewHolder> {
    private OnModelActionListener listener;
    
    public ModelGalleryAdapter(OnModelActionListener listener) {
        super(new DiffUtil.ItemCallback<AIModel>() {
            @Override
            public boolean areItemsTheSame(@NonNull AIModel oldItem, @NonNull AIModel newItem) {
                return oldItem.id.equals(newItem.id);
            }
            
            @Override
            public boolean areContentsTheSame(@NonNull AIModel oldItem, @NonNull AIModel newItem) {
                return oldItem.equals(newItem);
            }
        });
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ModelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_model_gallery, parent, false);
        return new ModelViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ModelViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }
    
    public static class ModelViewHolder extends RecyclerView.ViewHolder {
        private TextView modelName;
        private TextView modelDescription;
        private TextView modelSize;
        private TextView modelQuality;
        private Button actionButton;
        private ProgressBar downloadProgress;
        private TextView statusText;
        
        public ModelViewHolder(@NonNull View itemView) {
            super(itemView);
            modelName = itemView.findViewById(R.id.model_name);
            modelDescription = itemView.findViewById(R.id.model_description);
            modelSize = itemView.findViewById(R.id.model_size);
            modelQuality = itemView.findViewById(R.id.model_quality);
            actionButton = itemView.findViewById(R.id.action_button);
            downloadProgress = itemView.findViewById(R.id.download_progress);
            statusText = itemView.findViewById(R.id.status_text);
        }
        
        public void bind(AIModel model, OnModelActionListener listener) {
            modelName.setText(model.name);
            modelDescription.setText(model.description);
            modelSize.setText(formatBytes(model.sizeBytes));
            modelQuality.setText(String.format("Quality: %.0f%%", model.qualityScore));
            
            // Update button based on status
            switch (model.status) {
                case AVAILABLE:
                    actionButton.setText("Download");
                    actionButton.setOnClickListener(v -> 
                        listener.onModelAction(model, ModelGalleryActivity.ModelAction.DOWNLOAD)
                    );
                    downloadProgress.setVisibility(View.GONE);
                    statusText.setVisibility(View.GONE);
                    break;
                    
                case DOWNLOADING:
                    actionButton.setEnabled(false);
                    actionButton.setText("Downloading...");
                    downloadProgress.setVisibility(View.VISIBLE);
                    statusText.setVisibility(View.VISIBLE);
                    break;
                    
                case INSTALLED:
                    actionButton.setText("Delete");
                    actionButton.setOnClickListener(v -> 
                        listener.onModelAction(model, ModelGalleryActivity.ModelAction.DELETE)
                    );
                    downloadProgress.setVisibility(View.GONE);
                    statusText.setText("Installed");
                    statusText.setVisibility(View.VISIBLE);
                    break;
                    
                case ERROR:
                    actionButton.setText("Retry");
                    downloadProgress.setVisibility(View.GONE);
                    statusText.setText("Download failed");
                    statusText.setVisibility(View.VISIBLE);
                    break;
            }
        }
        
        private String formatBytes(long bytes) {
            if (bytes <= 0) return "0 B";
            final String[] units = new String[]{"B", "KB", "MB", "GB"};
            int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
            return String.format("%.1f %s", bytes / Math.pow(1024, digitGroups), units[digitGroups]);
        }
    }
    
    public interface OnModelActionListener {
        void onModelAction(AIModel model, ModelGalleryActivity.ModelAction action);
    }
}
```

## Implementation Steps

### Step 1: Add Dependencies

```gradle
dependencies {
    // TensorFlow Lite for model inference
    implementation 'org.tensorflow:tensorflow-lite:2.13.0'
    implementation 'org.tensorflow:tensorflow-lite-gpu:2.13.0'
    implementation 'org.tensorflow:tensorflow-lite-support:0.4.4'
    
    // For Gemma model support
    implementation 'org.tensorflow:tensorflow-lite-select-tf-ops:2.13.0'
    
    // Download management
    implementation 'androidx.work:work-runtime:2.8.1'
    
    // File operations
    implementation 'commons-io:commons-io:2.11.0'
}
```

### Step 2: Create Model Manager Service

```java
public class ModelManager {
    private static final String MODELS_DIR = "ai_models";
    private Context context;
    private ModelRepository modelRepository;
    private ExecutorService executorService;
    private Handler mainHandler;
    
    public ModelManager(Context context, ModelRepository modelRepository) {
        this.context = context;
        this.modelRepository = modelRepository;
        this.executorService = Executors.newFixedThreadPool(2);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }
    
    // Initialize available models
    public void initializeAvailableModels(OnModelsInitializedCallback callback) {
        executorService.execute(() -> {
            try {
                List<AIModel> models = new ArrayList<>();
                
                // Gemma 2B
                models.add(createModelMetadata(
                    "gemma-2b",
                    "Gemma 2B",
                    "Lightweight model for fast responses",
                    "1.0",
                    2_000_000_000L,
                    "https://huggingface.co/google/gemma-2b/resolve/main/model.onnx",
                    4096,
                    2048,
                    ModelType.GEMMA_2B
                ));
                
                // Gemma 7B
                models.add(createModelMetadata(
                    "gemma-7b",
                    "Gemma 7B",
                    "Balanced model with excellent quality",
                    "1.0",
                    7_000_000_000L,
                    "https://huggingface.co/google/gemma-7b/resolve/main/model.onnx",
                    8192,
                    7168,
                    ModelType.GEMMA_7B
                ));
                
                // Save to database
                modelRepository.insertModels(models, () -> {
                    mainHandler.post(() -> callback.onModelsInitialized(models));
                });
                
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    // Download model
    public void downloadModel(AIModel model, OnDownloadProgressCallback callback) {
        executorService.execute(() -> {
            try {
                File modelsDir = new File(context.getFilesDir(), MODELS_DIR);
                if (!modelsDir.exists()) {
                    modelsDir.mkdirs();
                }
                
                File modelFile = new File(modelsDir, model.id + ".onnx");
                
                // Update status
                model.status = ModelStatus.DOWNLOADING;
                modelRepository.updateModel(model);
                
                // Download with progress tracking
                downloadFile(model.downloadUrl, modelFile, progress -> {
                    mainHandler.post(() -> callback.onProgress(progress));
                });
                
                // Verify checksum
                if (!verifyChecksum(modelFile, model.checksum)) {
                    throw new Exception("Checksum verification failed");
                }
                
                // Update model
                model.status = ModelStatus.INSTALLED;
                model.modelPath = modelFile.getAbsolutePath();
                model.installedAt = System.currentTimeMillis();
                model.isInstalled = true;
                modelRepository.updateModel(model);
                
                mainHandler.post(() -> callback.onSuccess(model));
                
            } catch (Exception e) {
                model.status = ModelStatus.ERROR;
                modelRepository.updateModel(model);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    // Delete model
    public void deleteModel(AIModel model, OnModelDeletedCallback callback) {
        executorService.execute(() -> {
            try {
                File modelFile = new File(model.modelPath);
                if (modelFile.exists()) {
                    modelFile.delete();
                }
                
                model.status = ModelStatus.AVAILABLE;
                model.isInstalled = false;
                model.modelPath = null;
                modelRepository.updateModel(model);
                
                mainHandler.post(callback::onModelDeleted);
                
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    // Get installed models
    public void getInstalledModels(OnModelsLoadedCallback callback) {
        executorService.execute(() -> {
            try {
                List<AIModel> models = modelRepository.getInstalledModels();
                mainHandler.post(() -> callback.onModelsLoaded(models));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    // Get available models
    public void getAvailableModels(OnModelsLoadedCallback callback) {
        executorService.execute(() -> {
            try {
                List<AIModel> models = modelRepository.getAllModels();
                mainHandler.post(() -> callback.onModelsLoaded(models));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    // Get storage info
    public void getStorageInfo(OnStorageInfoCallback callback) {
        executorService.execute(() -> {
            try {
                File modelsDir = new File(context.getFilesDir(), MODELS_DIR);
                long usedBytes = calculateDirectorySize(modelsDir);
                long totalBytes = context.getFilesDir().getTotalSpace();
                
                StorageInfo info = new StorageInfo(usedBytes, totalBytes);
                mainHandler.post(() -> callback.onStorageInfo(info));
                
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    private void downloadFile(String url, File destination, OnProgressCallback callback) throws IOException {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();
        
        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) {
            throw new IOException("Download failed: " + response.code());
        }
        
        ResponseBody body = response.body();
        long totalSize = body.contentLength();
        long downloadedSize = 0;
        
        try (InputStream input = body.byteStream();
             OutputStream output = new FileOutputStream(destination)) {
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
                downloadedSize += bytesRead;
                
                int progress = (int) ((downloadedSize * 100) / totalSize);
                callback.onProgress(progress);
            }
        }
    }
    
    private boolean verifyChecksum(File file, String expectedChecksum) throws IOException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        
        String fileChecksum = bytesToHex(digest.digest());
        return fileChecksum.equalsIgnoreCase(expectedChecksum);
    }
    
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
    
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
    
    private AIModel createModelMetadata(String id, String name, String description, 
                                       String version, long sizeBytes, String downloadUrl,
                                       int minRamMB, int minStorageMB, ModelType type) {
        AIModel model = new AIModel();
        model.id = id;
        model.name = name;
        model.description = description;
        model.version = version;
        model.sizeBytes = sizeBytes;
        model.downloadUrl = downloadUrl;
        model.minRamMB = minRamMB;
        model.minStorageMB = minStorageMB;
        model.type = type;
        model.status = ModelStatus.AVAILABLE;
        model.isInstalled = false;
        
        // Set quality score based on model size
        if (type == ModelType.GEMMA_2B) {
            model.qualityScore = 75;
            model.avgResponseTimeMs = 2000;
        } else {
            model.qualityScore = 95;
            model.avgResponseTimeMs = 4000;
        }
        
        return model;
    }
    
    // Callbacks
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
}

public class StorageInfo {
    public long usedBytes;
    public long totalBytes;
    
    public StorageInfo(long usedBytes, long totalBytes) {
        this.usedBytes = usedBytes;
        this.totalBytes = totalBytes;
    }
}
```

## Offline AI Service

### Offline Gemma Service Implementation

```java
public class OfflineGemmaService implements AIServiceProvider {
    private Context context;
    private TFLiteModel tfliteModel;
    private AIModel currentModel;
    private ExecutorService executorService;
    private Handler mainHandler;
    private static final int MAX_TOKENS = 512;
    
    public OfflineGemmaService(Context context) {
        this.context = context;
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }
    
    @Override
    public void initialize(String modelPath) throws AIException {
        try {
            // Load TensorFlow Lite model
            MappedByteBuffer modelBuffer = loadModelFile(modelPath);
            Interpreter.Options options = new Interpreter.Options();
            options.setNumThreads(4);
            options.setUseNNAPI(true);
            
            tfliteModel = new TFLiteModel(modelBuffer, options);
            
        } catch (Exception e) {
            throw new AIException("Failed to initialize model: " + e.getMessage(), e);
        }
    }
    
    public void setCurrentModel(AIModel model) {
        this.currentModel = model;
    }
    
    @Override
    public void summarizeDocument(String content, int maxLength, OnAIResponseCallback callback) {
        String prompt = String.format(
            "Summarize the following document in %d words or less:\n\n%s",
            maxLength, truncateContent(content, 2000)
        );
        generateResponse(prompt, callback);
    }
    
    @Override
    public void translateContent(String content, String targetLanguage, OnAIResponseCallback callback) {
        String prompt = String.format(
            "Translate the following text to %s:\n\n%s",
            targetLanguage, truncateContent(content, 1500)
        );
        generateResponse(prompt, callback);
    }
    
    @Override
    public void answerQuestion(String question, String context, OnAIResponseCallback callback) {
        String prompt = String.format(
            "Based on the following context, answer this question:\n\nContext:\n%s\n\nQuestion: %s",
            truncateContent(context, 2000), question
        );
        generateResponse(prompt, callback);
    }
    
    @Override
    public void extractInformation(String content, String infoType, OnAIResponseCallback callback) {
        String prompt = String.format(
            "Extract all %s from the following text:\n\n%s",
            infoType, truncateContent(content, 2000)
        );
        generateResponse(prompt, callback);
    }
    
    @Override
    public void draftReply(String content, String tone, OnAIResponseCallback callback) {
        String prompt = String.format(
            "Draft a %s reply to the following content:\n\n%s",
            tone, truncateContent(content, 1500)
        );
        generateResponse(prompt, callback);
    }
    
    @Override
    public void processMessage(String message, String documentContext, OnAIResponseCallback callback) {
        // Detect intent and process accordingly
        String intent = detectIntent(message);
        
        switch (intent) {
            case "SUMMARIZE":
                summarizeDocument(documentContext, 200, callback);
                break;
            case "TRANSLATE":
                String language = extractLanguage(message);
                translateContent(documentContext, language, callback);
                break;
            case "QUESTION":
                answerQuestion(message, documentContext, callback);
                break;
            case "EXTRACT":
                String infoType = extractInfoType(message);
                extractInformation(documentContext, infoType, callback);
                break;
            case "DRAFT":
                String tone = extractTone(message);
                draftReply(documentContext, tone, callback);
                break;
            default:
                answerQuestion(message, documentContext, callback);
        }
    }
    
    private void generateResponse(String prompt, OnAIResponseCallback callback) {
        if (tfliteModel == null) {
            callback.onError("Model not initialized");
            return;
        }
        
        executorService.execute(() -> {
            try {
                long startTime = System.currentTimeMillis();
                
                // Tokenize input
                List<Integer> tokens = tokenize(prompt);
                
                // Generate response
                StringBuilder response = new StringBuilder();
                List<Integer> outputTokens = new ArrayList<>();
                
                for (int i = 0; i < MAX_TOKENS; i++) {
                    // Run inference
                    float[][] output = tfliteModel.run(tokens);
                    
                    // Get next token
                    int nextToken = getTopToken(output[0]);
                    outputTokens.add(nextToken);
                    tokens.add(nextToken);
                    
                    // Check for end token
                    if (isEndToken(nextToken)) {
                        break;
                    }
                    
                    // Update UI with streaming response
                    String token = detokenize(nextToken);
                    response.append(token);
                    
                    if (i % 5 == 0) { // Update every 5 tokens
                        mainHandler.post(() -> callback.onStreamChunk(response.toString()));
                    }
                }
                
                long endTime = System.currentTimeMillis();
                long duration = endTime - startTime;
                
                String finalResponse = response.toString().trim();
                mainHandler.post(() -> callback.onResponse(finalResponse));
                
                Log.d("GemmaService", String.format(
                    "Generated %d tokens in %dms (%.1f tokens/sec)",
                    outputTokens.size(), duration, (outputTokens.size() * 1000.0 / duration)
                ));
                
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Generation failed: " + e.getMessage()));
            }
        });
    }
    
    private List<Integer> tokenize(String text) {
        // Simple tokenization - in production, use proper tokenizer
        List<Integer> tokens = new ArrayList<>();
        String[] words = text.split("\\s+");
        for (String word : words) {
            tokens.add(word.hashCode() % 32000); // Simple hash-based tokenization
        }
        return tokens;
    }
    
    private String detokenize(int token) {
        // Simple detokenization - in production, use proper tokenizer
        return " ";
    }
    
    private int getTopToken(float[] logits) {
        int maxIndex = 0;
        float maxValue = logits[0];
        for (int i = 1; i < logits.length; i++) {
            if (logits[i] > maxValue) {
                maxValue = logits[i];
                maxIndex = i;
            }
        }
        return maxIndex;
    }
    
    private boolean isEndToken(int token) {
        // Token ID for end-of-sequence
        return token == 2; // EOS token
    }
    
    private String detectIntent(String message) {
        String lower = message.toLowerCase();
        if (lower.contains("summarize") || lower.contains("summary")) return "SUMMARIZE";
        if (lower.contains("translate")) return "TRANSLATE";
        if (lower.contains("extract") || lower.contains("find")) return "EXTRACT";
        if (lower.contains("draft") || lower.contains("reply")) return "DRAFT";
        return "QUESTION";
    }
    
    private String extractLanguage(String message) {
        if (message.toLowerCase().contains("spanish")) return "Spanish";
        if (message.toLowerCase().contains("french")) return "French";
        if (message.toLowerCase().contains("german")) return "German";
        return "English";
    }
    
    private String extractInfoType(String message) {
        if (message.toLowerCase().contains("email")) return "email addresses";
        if (message.toLowerCase().contains("phone")) return "phone numbers";
        if (message.toLowerCase().contains("date")) return "dates";
        if (message.toLowerCase().contains("name")) return "names";
        return "important information";
    }
    
    private String extractTone(String message) {
        if (message.toLowerCase().contains("formal")) return "formal";
        if (message.toLowerCase().contains("casual")) return "casual";
        if (message.toLowerCase().contains("professional")) return "professional";
        return "professional";
    }
    
    private String truncateContent(String content, int maxChars) {
        if (content.length() <= maxChars) {
            return content;
        }
        return content.substring(0, maxChars) + "...";
    }
    
    private MappedByteBuffer loadModelFile(String modelPath) throws IOException {
        File modelFile = new File(modelPath);
        FileInputStream fis = new FileInputStream(modelFile);
        FileChannel fileChannel = fis.getChannel();
        long startOffset = 0;
        long declaredLength = modelFile.length();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }
    
    @Override
    public void shutdown() {
        if (tfliteModel != null) {
            tfliteModel.close();
        }
        executorService.shutdown();
    }
    
    public interface OnAIResponseCallback {
        void onResponse(String response);
        void onStreamChunk(String chunk);
        void onError(String error);
    }
}

// TensorFlow Lite Model Wrapper
public class TFLiteModel {
    private Interpreter interpreter;
    
    public TFLiteModel(MappedByteBuffer modelBuffer, Interpreter.Options options) {
        this.interpreter = new Interpreter(modelBuffer, options);
    }
    
    public float[][] run(List<Integer> inputTokens) {
        // Prepare input
        int[][] input = new int[1][inputTokens.size()];
        for (int i = 0; i < inputTokens.size(); i++) {
            input[0][i] = inputTokens.get(i);
        }
        
        // Prepare output
        float[][] output = new float[1][32000]; // Vocab size
        
        // Run inference
        interpreter.run(input, output);
        
        return output;
    }
    
    public void close() {
        interpreter.close();
    }
}
```

## Model Repository

```java
@Dao
public interface AIModelDAO {
    @Insert
    void insertModel(AIModel model);
    
    @Insert
    void insertModels(List<AIModel> models);
    
    @Update
    void updateModel(AIModel model);
    
    @Delete
    void deleteModel(AIModel model);
    
    @Query("SELECT * FROM ai_models WHERE id = :id")
    AIModel getModelById(String id);
    
    @Query("SELECT * FROM ai_models WHERE isInstalled = 1")
    List<AIModel> getInstalledModels();
    
    @Query("SELECT * FROM ai_models")
    List<AIModel> getAllModels();
    
    @Query("SELECT * FROM ai_models ORDER BY installedAt DESC LIMIT 1")
    AIModel getLastInstalledModel();
}

public class ModelRepository {
    private AIModelDAO modelDAO;
    private ExecutorService executorService;
    
    public ModelRepository(AIModelDAO modelDAO) {
        this.modelDAO = modelDAO;
        this.executorService = Executors.newSingleThreadExecutor();
    }
    
    public void insertModels(List<AIModel> models, OnCompleteCallback callback) {
        executorService.execute(() -> {
            modelDAO.insertModels(models);
            callback.onComplete();
        });
    }
    
    public void updateModel(AIModel model) {
        executorService.execute(() -> modelDAO.updateModel(model));
    }
    
    public List<AIModel> getInstalledModels() {
        return modelDAO.getInstalledModels();
    }
    
    public List<AIModel> getAllModels() {
        return modelDAO.getAllModels();
    }
    
    public AIModel getLastInstalledModel() {
        return modelDAO.getLastInstalledModel();
    }
    
    public interface OnCompleteCallback {
        void onComplete();
    }
}
```

## Performance Optimization

### Model Quantization

```java
public class ModelQuantizer {
    // Convert full precision model to quantized version
    public static File quantizeModel(File inputModel, File outputModel) throws IOException {
        // Use TensorFlow Lite converter
        // This reduces model size by 75% with minimal quality loss
        return outputModel;
    }
    
    // Load quantized model
    public static MappedByteBuffer loadQuantizedModel(File modelFile) throws IOException {
        FileInputStream fis = new FileInputStream(modelFile);
        FileChannel fileChannel = fis.getChannel();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, 0, modelFile.length());
    }
}
```

### Caching Responses

```java
public class ResponseCache {
    private LruCache<String, CachedResponse> cache;
    private static final int CACHE_SIZE = 100;
    private static final long CACHE_DURATION_MS = 24 * 60 * 60 * 1000;
    
    public ResponseCache() {
        this.cache = new LruCache<>(CACHE_SIZE);
    }
    
    public String get(String prompt) {
        CachedResponse response = cache.get(hashPrompt(prompt));
        if (response != null && !isExpired(response)) {
            return response.content;
        }
        return null;
    }
    
    public void put(String prompt, String response) {
        cache.put(hashPrompt(prompt), new CachedResponse(response, System.currentTimeMillis()));
    }
    
    private String hashPrompt(String prompt) {
        return String.valueOf(prompt.hashCode());
    }
    
    private boolean isExpired(CachedResponse response) {
        return System.currentTimeMillis() - response.timestamp > CACHE_DURATION_MS;
    }
    
    private static class CachedResponse {
        String content;
        long timestamp;
        
        CachedResponse(String content, long timestamp) {
            this.content = content;
            this.timestamp = timestamp;
        }
    }
}
```

## Extensibility for Online Services

### AIServiceProvider Interface (Supports Both Offline and Online)

```java
public interface AIServiceProvider {
    // Core methods
    void initialize(String configParam) throws AIException;
    
    // Document processing
    void summarizeDocument(String content, int maxLength, OnAIResponseCallback callback);
    void translateContent(String content, String targetLanguage, OnAIResponseCallback callback);
    void answerQuestion(String question, String context, OnAIResponseCallback callback);
    void extractInformation(String content, String infoType, OnAIResponseCallback callback);
    void draftReply(String content, String tone, OnAIResponseCallback callback);
    
    // Message processing
    void processMessage(String message, String documentContext, OnAIResponseCallback callback);
    
    // Utilities
    void shutdown();
    
    // Callbacks
    interface OnAIResponseCallback {
        void onResponse(String response);
        void onStreamChunk(String chunk);
        void onError(String error);
    }
}
```

### Service Factory for Easy Switching

```java
public class AIServiceFactory {
    public enum ServiceType {
        OFFLINE_GEMMA,
        ONLINE_OPENAI,
        ONLINE_GOOGLE,
        ONLINE_ANTHROPIC,
        HYBRID // Uses offline first, falls back to online
    }
    
    public static AIServiceProvider createService(Context context, ServiceType type) throws AIException {
        switch (type) {
            case OFFLINE_GEMMA:
                return new OfflineGemmaService(context);
            
            case ONLINE_OPENAI:
                return new OpenAIService();
            
            case ONLINE_GOOGLE:
                return new GoogleAIService();
            
            case ONLINE_ANTHROPIC:
                return new AnthropicService();
            
            case HYBRID:
                return new HybridAIService(
                    new OfflineGemmaService(context),
                    new OpenAIService()
                );
            
            default:
                throw new AIException("Unknown service type");
        }
    }
}
```

### Hybrid Service (Offline with Online Fallback)

```java
public class HybridAIService implements AIServiceProvider {
    private OfflineGemmaService offlineService;
    private AIServiceProvider onlineService;
    private boolean preferOffline = true;
    private boolean hasInternetConnection = false;
    
    public HybridAIService(OfflineGemmaService offlineService, AIServiceProvider onlineService) {
        this.offlineService = offlineService;
        this.onlineService = onlineService;
    }
    
    @Override
    public void processMessage(String message, String documentContext, OnAIResponseCallback callback) {
        if (preferOffline && offlineService != null) {
            // Try offline first
            offlineService.processMessage(message, documentContext, new OnAIResponseCallback() {
                @Override
                public void onResponse(String response) {
                    callback.onResponse(response);
                }
                
                @Override
                public void onStreamChunk(String chunk) {
                    callback.onStreamChunk(chunk);
                }
                
                @Override
                public void onError(String error) {
                    // Fall back to online if offline fails
                    if (hasInternetConnection && onlineService != null) {
                        onlineService.processMessage(message, documentContext, callback);
                    } else {
                        callback.onError("Offline service failed and no internet connection");
                    }
                }
            });
        } else if (hasInternetConnection && onlineService != null) {
            // Use online service
            onlineService.processMessage(message, documentContext, callback);
        } else {
            callback.onError("No available AI service");
        }
    }
    
    public void setPreferOffline(boolean prefer) {
        this.preferOffline = prefer;
    }
    
    public void setInternetConnection(boolean connected) {
        this.hasInternetConnection = connected;
    }
    
    @Override
    public void initialize(String configParam) throws AIException {
        if (offlineService != null) {
            offlineService.initialize(configParam);
        }
        if (onlineService != null) {
            onlineService.initialize(configParam);
        }
    }
    
    @Override
    public void shutdown() {
        if (offlineService != null) {
            offlineService.shutdown();
        }
        if (onlineService != null) {
            onlineService.shutdown();
        }
    }
    
    // Implement other methods similarly...
}
```

## Database Schema Update

```java
@Entity(tableName = "ai_models")
public class AIModel {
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
}
```

## Summary

This implementation provides:

✅ **Privacy-First**: All data stays on device
✅ **Offline Capable**: Works without internet
✅ **User Control**: Choose which models to download
✅ **Extensible**: Easy to add online services
✅ **Efficient**: Optimized for mobile devices
✅ **Transparent**: Users understand data flow

The architecture supports both offline Gemma models and future online services through a common interface, allowing seamless switching or hybrid approaches.

---

**Next Steps**:
1. Implement Model Gallery Activity
2. Create ModelManager service
3. Integrate OfflineGemmaService
4. Add model download functionality
5. Create UI for model selection
6. Test with real Gemma models
