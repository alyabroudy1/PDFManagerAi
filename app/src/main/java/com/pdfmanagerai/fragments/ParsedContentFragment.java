package com.pdfmanagerai.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.pdfmanagerai.R;
import com.pdfmanagerai.viewmodels.DocumentDetailViewModel;

/**
 * Fragment for displaying and editing parsed text content from a document.
 */
public class ParsedContentFragment extends Fragment {

    private DocumentDetailViewModel viewModel;
    private EditText contentEditText;
    private ProgressBar loadingProgressBar;
    private TextView statusTextView;
    private Button editButton;
    private Button saveButton;
    private Button copyButton;

    private boolean isEditing = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_parsed_content, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(requireActivity()).get(DocumentDetailViewModel.class);

        // Initialize UI elements
        contentEditText = view.findViewById(R.id.content_edit_text);
        loadingProgressBar = view.findViewById(R.id.loading_progress);
        statusTextView = view.findViewById(R.id.status_text);
        editButton = view.findViewById(R.id.edit_button);
        saveButton = view.findViewById(R.id.save_button);
        copyButton = view.findViewById(R.id.copy_button);

        // Setup button listeners
        editButton.setOnClickListener(v -> toggleEditMode());
        saveButton.setOnClickListener(v -> saveContent());
        copyButton.setOnClickListener(v -> copyToClipboard());

        // Observe parsed content
        viewModel.getParsedContent().observe(getViewLifecycleOwner(), parsedContent -> {
            if (parsedContent != null) {
                contentEditText.setText(parsedContent.getContent());
                statusTextView.setText("Status: " + parsedContent.getStatus());
                loadingProgressBar.setVisibility(View.GONE);

                // Disable editing if not completed
                if (!parsedContent.getStatus().equals("COMPLETED")) {
                    contentEditText.setEnabled(false);
                    editButton.setEnabled(false);
                }
            }
        });
    }

    /**
     * Toggle between view and edit mode.
     */
    private void toggleEditMode() {
        isEditing = !isEditing;

        if (isEditing) {
            contentEditText.setEnabled(true);
            contentEditText.requestFocus();
            editButton.setText("Cancel");
            saveButton.setVisibility(View.VISIBLE);
        } else {
            contentEditText.setEnabled(false);
            editButton.setText("Edit");
            saveButton.setVisibility(View.GONE);
        }
    }

    /**
     * Save edited content to database.
     */
    private void saveContent() {
        String content = contentEditText.getText().toString();
        viewModel.updateParsedContent(content, "COMPLETED");

        Toast.makeText(getContext(), "Content saved", Toast.LENGTH_SHORT).show();

        toggleEditMode();
    }

    /**
     * Copy content to clipboard.
     */
    private void copyToClipboard() {
        String content = contentEditText.getText().toString();

        android.content.ClipboardManager clipboard =
                (android.content.ClipboardManager) requireContext().getSystemService(
                        android.content.Context.CLIPBOARD_SERVICE);

        android.content.ClipData clip = android.content.ClipData.newPlainText("Parsed Content", content);
        clipboard.setPrimaryClip(clip);

        Toast.makeText(getContext(), "Content copied to clipboard", Toast.LENGTH_SHORT).show();
    }
}
