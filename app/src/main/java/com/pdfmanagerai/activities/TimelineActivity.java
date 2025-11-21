package com.pdfmanagerai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.pdfmanagerai.R;
import com.pdfmanagerai.adapters.DocumentListAdapter;
import com.pdfmanagerai.viewmodels.TimelineViewModel;

/**
 * Main activity displaying the timeline of scanned documents.
 * Provides document list, search, and navigation to document details.
 */
public class TimelineActivity extends AppCompatActivity {

    private TimelineViewModel viewModel;
    private DocumentListAdapter adapter;
    private RecyclerView documentsRecyclerView;
    private ProgressBar loadingProgressBar;
    private TextView emptyStateTextView;
    private FloatingActionButton scanFab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timeline);

        // Setup toolbar
        setSupportActionBar(findViewById(R.id.toolbar));

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(TimelineViewModel.class);

        // Initialize UI elements
        documentsRecyclerView = findViewById(R.id.documents_recycler_view);
        loadingProgressBar = findViewById(R.id.loading_progress);
        emptyStateTextView = findViewById(R.id.empty_state_text);
        scanFab = findViewById(R.id.scan_fab);

        // Setup RecyclerView
        adapter = new DocumentListAdapter(this, new DocumentListAdapter.OnDocumentClickListener() {
            @Override
            public void onDocumentClick(int documentId) {
                openDocumentDetail(documentId);
            }

            @Override
            public void onDocumentLongClick(int documentId) {
                showDeleteConfirmation(documentId);
            }
        });

        documentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        documentsRecyclerView.setAdapter(adapter);

        // Setup FAB
        scanFab.setOnClickListener(v -> startScanActivity());

        // Observe documents list
        viewModel.getDocuments().observe(this, documents -> {
            if (documents != null && !documents.isEmpty()) {
                adapter.setDocuments(documents);
                emptyStateTextView.setVisibility(android.view.View.GONE);
                documentsRecyclerView.setVisibility(android.view.View.VISIBLE);
            } else {
                emptyStateTextView.setVisibility(android.view.View.VISIBLE);
                documentsRecyclerView.setVisibility(android.view.View.GONE);
            }
        });

        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            loadingProgressBar.setVisibility(isLoading ? android.view.View.VISIBLE : android.view.View.GONE);
        });
    }

    /**
     * Open document detail activity.
     */
    private void openDocumentDetail(int documentId) {
        Intent intent = new Intent(this, DocumentDetailActivity.class);
        intent.putExtra("documentId", documentId);
        startActivity(intent);
    }

    /**
     * Start scan activity.
     */
    private void startScanActivity() {
        Intent intent = new Intent(this, ScanActivity.class);
        startActivity(intent);
    }

    /**
     * Show delete confirmation dialog.
     */
    private void showDeleteConfirmation(int documentId) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Document")
                .setMessage("Are you sure you want to delete this document?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteDocument(documentId);
                    Toast.makeText(this, "Document deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * Create options menu.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_timeline, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                viewModel.searchDocuments(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    viewModel.loadAllDocuments();
                } else {
                    viewModel.searchDocuments(newText);
                }
                return true;
            }
        });

        return true;
    }

    /**
     * Handle options menu item selection.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh documents list
        viewModel.loadAllDocuments();
    }
}
