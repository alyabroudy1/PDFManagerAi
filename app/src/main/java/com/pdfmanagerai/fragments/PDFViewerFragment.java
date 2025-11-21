package com.pdfmanagerai.fragments;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.pdfmanagerai.R;
import com.pdfmanagerai.services.ThumbnailGenerator;
import com.pdfmanagerai.viewmodels.DocumentDetailViewModel;

/**
 * Fragment for displaying PDF documents with page navigation and zoom functionality.
 */
public class PDFViewerFragment extends Fragment {

    private DocumentDetailViewModel viewModel;
    private ImageView pdfPageImageView;
    private ProgressBar loadingProgressBar;
    private TextView pageCounterTextView;
    private Button previousPageButton;
    private Button nextPageButton;
    private Button zoomInButton;
    private Button zoomOutButton;

    private int currentPage = 1;
    private int totalPages = 1;
    private float zoomLevel = 1.0f;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pdf_viewer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(requireActivity()).get(DocumentDetailViewModel.class);

        // Initialize UI elements
        pdfPageImageView = view.findViewById(R.id.pdf_page_image);
        loadingProgressBar = view.findViewById(R.id.loading_progress);
        pageCounterTextView = view.findViewById(R.id.page_counter);
        previousPageButton = view.findViewById(R.id.previous_page_button);
        nextPageButton = view.findViewById(R.id.next_page_button);
        zoomInButton = view.findViewById(R.id.zoom_in_button);
        zoomOutButton = view.findViewById(R.id.zoom_out_button);

        // Setup button listeners
        previousPageButton.setOnClickListener(v -> previousPage());
        nextPageButton.setOnClickListener(v -> nextPage());
        zoomInButton.setOnClickListener(v -> zoomIn());
        zoomOutButton.setOnClickListener(v -> zoomOut());

        // Observe document
        viewModel.getDocument().observe(getViewLifecycleOwner(), document -> {
            if (document != null) {
                loadPDFDocument(document.getFilePath());
            }
        });
    }

    /**
     * Load PDF document and display first page.
     */
    private void loadPDFDocument(String pdfFilePath) {
        loadingProgressBar.setVisibility(View.VISIBLE);

        // Get total pages
        totalPages = ThumbnailGenerator.getPageCount(pdfFilePath);
        if (totalPages <= 0) {
            Toast.makeText(getContext(), "Error loading PDF", Toast.LENGTH_SHORT).show();
            loadingProgressBar.setVisibility(View.GONE);
            return;
        }

        // Load first page
        currentPage = 1;
        displayPage(pdfFilePath, currentPage);
    }

    /**
     * Display a specific page of the PDF.
     */
    private void displayPage(String pdfFilePath, int pageNumber) {
        loadingProgressBar.setVisibility(View.VISIBLE);

        // Load page thumbnail
        Bitmap pageBitmap = ThumbnailGenerator.generateThumbnailFromPage(pdfFilePath, pageNumber - 1, getContext());

        if (pageBitmap != null) {
            pdfPageImageView.setImageBitmap(pageBitmap);
            updatePageCounter();
        } else {
            Toast.makeText(getContext(), "Error loading page", Toast.LENGTH_SHORT).show();
        }

        loadingProgressBar.setVisibility(View.GONE);
    }

    /**
     * Navigate to previous page.
     */
    private void previousPage() {
        if (currentPage > 1) {
            currentPage--;
            String pdfPath = viewModel.getDocument().getValue().getFilePath();
            displayPage(pdfPath, currentPage);
        }
    }

    /**
     * Navigate to next page.
     */
    private void nextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            String pdfPath = viewModel.getDocument().getValue().getFilePath();
            displayPage(pdfPath, currentPage);
        }
    }

    /**
     * Zoom in on the PDF page.
     */
    private void zoomIn() {
        if (zoomLevel < 3.0f) {
            zoomLevel += 0.25f;
            applyZoom();
        }
    }

    /**
     * Zoom out from the PDF page.
     */
    private void zoomOut() {
        if (zoomLevel > 0.5f) {
            zoomLevel -= 0.25f;
            applyZoom();
        }
    }

    /**
     * Apply zoom level to the image view.
     */
    private void applyZoom() {
        pdfPageImageView.setScaleX(zoomLevel);
        pdfPageImageView.setScaleY(zoomLevel);
    }

    /**
     * Update page counter display.
     */
    private void updatePageCounter() {
        pageCounterTextView.setText(String.format("Page %d of %d", currentPage, totalPages));
        previousPageButton.setEnabled(currentPage > 1);
        nextPageButton.setEnabled(currentPage < totalPages);
    }
}
