package com.pdfmanagerai.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.AspectRatio;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.common.util.concurrent.ListenableFuture;
import com.pdfmanagerai.R;
import com.pdfmanagerai.adapters.ScanFrameAdapter;
import com.pdfmanagerai.repositories.DocumentRepository;
import com.pdfmanagerai.services.DocumentScanner;
import com.pdfmanagerai.viewmodels.ScanViewModel;

import java.nio.ByteBuffer;
import java.util.concurrent.ExecutionException;

/**
 * Activity for scanning document pages using the device camera.
 * Captures multiple pages and allows the user to save them as a PDF document.
 */
public class ScanActivity extends AppCompatActivity {

    private ScanViewModel viewModel;
    private DocumentScanner documentScanner;
    private PreviewView previewView;
    private ImageCapture imageCapture;
    private RecyclerView framesRecyclerView;
    private ScanFrameAdapter frameAdapter;
    private TextView pageCounterTextView;
    private ProgressBar processingProgressBar;
    private Button captureButton;
    private Button saveButton;

    private static final String TAG = "ScanActivity";
    private static final int CAMERA_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        viewModel = new ViewModelProvider(this).get(ScanViewModel.class);
        DocumentRepository repository = new DocumentRepository(this);
        documentScanner = new DocumentScanner(this, repository);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        previewView = findViewById(R.id.preview_view);
        pageCounterTextView = findViewById(R.id.page_counter);
        processingProgressBar = findViewById(R.id.processing_progress);
        captureButton = findViewById(R.id.capture_button);
        saveButton = findViewById(R.id.save_button);

        framesRecyclerView = findViewById(R.id.thumbnails_recycler_view);
        framesRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        frameAdapter = new ScanFrameAdapter(this, position -> {});
        framesRecyclerView.setAdapter(frameAdapter);

        captureButton.setOnClickListener(v -> onCaptureButtonClicked());
        saveButton.setOnClickListener(v -> onSaveButtonClicked());

        viewModel.getCapturedThumbnails().observe(this, thumbnails -> {
            frameAdapter.setFrames(thumbnails);
            updatePageCounter();
        });

        viewModel.getIsProcessing().observe(this, isProcessing -> {
            processingProgressBar.setVisibility(isProcessing ? android.view.View.VISIBLE : android.view.View.GONE);
            captureButton.setEnabled(!isProcessing);
            saveButton.setEnabled(!isProcessing);
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                        .setTargetAspectRatio(AspectRatio.RATIO_4_3)
                        .setJpegQuality(100)
                        .build();

                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                        .build();

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture);
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Error starting camera: " + e.getMessage(), e);
                Toast.makeText(this, "Error starting camera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @SuppressLint("UnsafeOptInUsageError")
    private void onCaptureButtonClicked() {
        if (imageCapture == null) return;

        imageCapture.takePicture(ContextCompat.getMainExecutor(this), new ImageCapture.OnImageCapturedCallback() {
            @Override
            public void onCaptureSuccess(@NonNull ImageProxy image) {
                // --- DIAGNOSTIC LOGGING ---
                Log.d("ImageQualityCheck", "Captured image resolution: " + image.getWidth() + "x" + image.getHeight());
                // --------------------------

                byte[] jpegBytes = imageProxyToJpegBytes(image);

                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 8;
                Bitmap thumbnail = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.length, options);

                Matrix matrix = new Matrix();
                matrix.postRotate(image.getImageInfo().getRotationDegrees());
                Bitmap rotatedThumbnail = Bitmap.createBitmap(thumbnail, 0, 0, thumbnail.getWidth(), thumbnail.getHeight(), matrix, true);

                viewModel.addCapturedFrame(jpegBytes, rotatedThumbnail);
                Toast.makeText(ScanActivity.this, "Frame captured", Toast.LENGTH_SHORT).show();
                image.close();
            }

            @Override
            public void onError(@NonNull ImageCaptureException exception) {
                Log.e(TAG, "Capture failed: " + exception.getMessage(), exception);
                Toast.makeText(ScanActivity.this, "Capture failed: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private byte[] imageProxyToJpegBytes(ImageProxy image) {
        ImageProxy.PlaneProxy planeProxy = image.getPlanes()[0];
        ByteBuffer buffer = planeProxy.getBuffer();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        return bytes;
    }

    private void onSaveButtonClicked() {
        if (viewModel.getFrameCount() == 0) {
            Toast.makeText(this, "Please capture at least one frame", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Save Document");
        builder.setMessage("Enter a title for this document:");

        final EditText input = new EditText(this);
        input.setHint("Document Title");
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String title = input.getText().toString().trim();
            if (title.isEmpty()) {
                title = "Scanned Document - " + System.currentTimeMillis();
            }

            documentScanner.saveScanAsPDF(viewModel.getCapturedImageBytes(), viewModel.getCapturedThumbnails().getValue(), title,
                    new DocumentScanner.OnScanCompleteCallback() {
                        @Override
                        public void onSuccess(int documentId) {
                            runOnUiThread(() -> {
                                Toast.makeText(ScanActivity.this, "Document saved successfully", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                        }

                        @Override
                        public void onError(Exception e) {
                            runOnUiThread(() -> Toast.makeText(ScanActivity.this, "Error saving document: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show());
                        }
                    });
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void updatePageCounter() {
        int count = viewModel.getFrameCount();
        pageCounterTextView.setText(String.format("Captured: %d page%s", count, count == 1 ? "" : "s"));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        documentScanner.shutdown();
    }
}
