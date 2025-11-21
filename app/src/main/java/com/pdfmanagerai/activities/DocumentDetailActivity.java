package com.pdfmanagerai.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.pdfmanagerai.R;
import com.pdfmanagerai.adapters.DocumentDetailPagerAdapter;
import com.pdfmanagerai.viewmodels.DocumentDetailViewModel;

/**
 * Activity for viewing and interacting with a single document.
 * Displays tabs for original PDF, parsed content, and AI chat.
 */
public class DocumentDetailActivity extends AppCompatActivity {

    private DocumentDetailViewModel viewModel;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private int documentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_detail);

        // Get document ID from intent
        documentId = getIntent().getIntExtra("documentId", -1);
        if (documentId == -1) {
            Toast.makeText(this, "Error: Document not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Setup toolbar
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(DocumentDetailViewModel.class);
        viewModel.loadDocument(documentId);

        // Initialize UI elements
        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tab_layout);

        // Setup ViewPager2 with adapter
        DocumentDetailPagerAdapter adapter = new DocumentDetailPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Connect TabLayout with ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("PDF");
                    break;
                case 1:
                    tab.setText("Text");
                    break;
                case 2:
                    tab.setText("Chat");
                    break;
            }
        }).attach();

        // Observe document
        viewModel.getDocument().observe(this, document -> {
            if (document != null) {
                setTitle(document.getTitle());
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
