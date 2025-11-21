package com.pdfmanagerai.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.pdfmanagerai.R;
import com.pdfmanagerai.adapters.ModelGalleryAdapter;
import com.pdfmanagerai.database.AppDatabase;
import com.pdfmanagerai.models.AIModel;
import com.pdfmanagerai.repositories.ModelRepository;
import com.pdfmanagerai.services.ModelManager;
import com.pdfmanagerai.viewmodels.ModelGalleryViewModel;
import com.pdfmanagerai.viewmodels.ModelGalleryViewModelFactory;

/**
 * Activity for browsing, downloading, and managing AI models.
 * Displays available models and allows users to download and delete them.
 */
public class ModelGalleryActivity extends AppCompatActivity {
    private static final String TAG = "ModelGalleryActivity";

    // UI Components
    private RecyclerView modelsRecyclerView;
    private ProgressBar loadingProgressBar;
    private TextView emptyStateTextView;
    private Button initializeModelsButton;
    private TextView storageInfoTextView;
    private ProgressBar downloadProgressBar;
    private TextView downloadProgressTextView;
    private AppBarLayout appBarLayout;

    // Adapter and ViewModel
    private ModelGalleryAdapter adapter;
    private ModelGalleryViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_model_gallery);

        Log.d(TAG, "ModelGalleryActivity created");

        // Initialize UI components
        initializeUI();

        // Initialize ViewModel
        initializeViewModel();

        // Setup observers
        setupObservers();

        // Check if models are already initialized
        checkModelsInitialization();
    }

    /**
     * Initialize UI components
     */
    private void initializeUI() {
        // Toolbar
        appBarLayout = findViewById(R.id.app_bar);
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("AI Models");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // RecyclerView
        modelsRecyclerView = findViewById(R.id.models_recycler_view);
        modelsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Adapter
        adapter = new ModelGalleryAdapter(this::onModelAction);
        modelsRecyclerView.setAdapter(adapter);

        // Progress bars and text views
        loadingProgressBar = findViewById(R.id.loading_progress_bar);
        emptyStateTextView = findViewById(R.id.empty_state_text_view);
        initializeModelsButton = findViewById(R.id.initialize_models_button);
        storageInfoTextView = findViewById(R.id.storage_info_text_view);
        downloadProgressBar = findViewById(R.id.download_progress_bar);
        downloadProgressTextView = findViewById(R.id.download_progress_text_view);

        // Initialize button click listener
        initializeModelsButton.setOnClickListener(v -> {
            Log.d(TAG, "Initialize models button clicked");
            viewModel.initializeModels();
        });
    }

    /**
     * Initialize ViewModel
     */
    private void initializeViewModel() {
        try {
            // Get database and repositories
            AppDatabase database = AppDatabase.getInstance(this);
            ModelRepository modelRepository = new ModelRepository(database.aiModelDAO());
            ModelManager modelManager = new ModelManager(this, modelRepository);

            // Create ViewModel factory
            ModelGalleryViewModelFactory factory = new ModelGalleryViewModelFactory(
                getApplication(), modelManager, modelRepository
            );

            // Get ViewModel
            viewModel = new ViewModelProvider(this, factory).get(ModelGalleryViewModel.class);

            Log.d(TAG, "ViewModel initialized successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing ViewModel", e);
            showError("Failed to initialize: " + e.getMessage());
        }
    }

    /**
     * Setup LiveData observers
     */
    private void setupObservers() {
        // Observe available models
        viewModel.getAvailableModels().observe(this, models -> {
            Log.d(TAG, "Available models updated: " + (models != null ? models.size() : 0));
            if (models != null && !models.isEmpty()) {
                adapter.submitList(models);
                modelsRecyclerView.setVisibility(View.VISIBLE);
                emptyStateTextView.setVisibility(View.GONE);
                initializeModelsButton.setVisibility(View.GONE);
            } else {
                modelsRecyclerView.setVisibility(View.GONE);
                emptyStateTextView.setVisibility(View.VISIBLE);
                initializeModelsButton.setVisibility(View.VISIBLE);
            }
        });

        // Observe download progress
        viewModel.getDownloadProgress().observe(this, progress -> {
            Log.d(TAG, "Download progress: " + progress + "%");
            downloadProgressBar.setProgress(progress);
            downloadProgressTextView.setText(progress + "%");
        });

        // Observe storage info
        viewModel.getStorageInfo().observe(this, storageInfo -> {
            if (storageInfo != null) {
                String storageText = String.format(
                    "Storage: %s / %s (%.1f%% used)",
                    ModelManager.formatBytes(storageInfo.usedBytes),
                    ModelManager.formatBytes(storageInfo.totalBytes),
                    storageInfo.getUsagePercentage()
                );
                storageInfoTextView.setText(storageText);
                Log.d(TAG, storageText);
            }
        });

        // Observe error messages
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Log.e(TAG, "Error: " + error);
                showError(error);
                viewModel.clearErrorMessage();
            }
        });

        // Observe success messages
        viewModel.getSuccessMessage().observe(this, success -> {
            if (success != null && !success.isEmpty()) {
                Log.d(TAG, "Success: " + success);
                showSuccess(success);
                viewModel.clearSuccessMessage();
            }
        });

        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            loadingProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // Observe current downloading model
        viewModel.getCurrentDownloadingModelId().observe(this, modelId -> {
            if (modelId != null) {
                downloadProgressBar.setVisibility(View.VISIBLE);
                downloadProgressTextView.setVisibility(View.VISIBLE);
            } else {
                downloadProgressBar.setVisibility(View.GONE);
                downloadProgressTextView.setVisibility(View.GONE);
            }
            adapter.setCurrentDownloadingModelId(modelId);
        });
    }

    /**
     * Check if models are already initialized
     */
    private void checkModelsInitialization() {
        viewModel.loadAvailableModels();
        viewModel.refreshStorageInfo();
    }

    /**
     * Handle model actions (download, delete, select)
     */
    private void onModelAction(AIModel model, ModelGalleryAdapter.ModelAction action) {
        Log.d(TAG, "Model action: " + action + " for model: " + model.id);

        switch (action) {
            case DOWNLOAD:
                showDownloadConfirmation(model);
                break;

            case DELETE:
                showDeleteConfirmation(model);
                break;

            case SELECT:
                selectModel(model);
                break;
        }
    }

    /**
     * Show download confirmation dialog
     */
    private void showDownloadConfirmation(AIModel model) {
        new AlertDialog.Builder(this)
            .setTitle("Download Model")
            .setMessage(String.format(
                "Download %s?\n\nSize: %s\nRequired RAM: %dMB\nQuality: %.0f%%",
                model.name,
                ModelManager.formatBytes(model.sizeBytes),
                model.minRamMB,
                model.qualityScore
            ))
            .setPositiveButton("Download", (dialog, which) -> {
                Log.d(TAG, "User confirmed download for: " + model.id);
                viewModel.downloadModel(model);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Show delete confirmation dialog
     */
    private void showDeleteConfirmation(AIModel model) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Model")
            .setMessage(String.format(
                "Delete %s?\n\nThis will free up %s of storage.",
                model.name,
                ModelManager.formatBytes(model.sizeBytes)
            ))
            .setPositiveButton("Delete", (dialog, which) -> {
                Log.d(TAG, "User confirmed deletion for: " + model.id);
                viewModel.deleteModel(model);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Select a model as the active model
     */
    private void selectModel(AIModel model) {
        Log.d(TAG, "Model selected: " + model.id);
        showSuccess("Model '" + model.name + "' selected");
        // TODO: Save selected model to preferences and update AI service
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        Toast.makeText(this, "Error: " + message, Toast.LENGTH_LONG).show();
    }

    /**
     * Show success message
     */
    private void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ModelGalleryActivity destroyed");
    }
}
