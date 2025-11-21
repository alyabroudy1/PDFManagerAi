package com.pdfmanagerai.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pdfmanagerai.R;
import com.pdfmanagerai.adapters.ChatMessageAdapter;
import com.pdfmanagerai.viewmodels.DocumentDetailViewModel;

/**
 * Fragment for AI-powered chat interaction with document content.
 */
public class ChatFragment extends Fragment {

    private DocumentDetailViewModel viewModel;
    private RecyclerView messagesRecyclerView;
    private EditText messageInputEditText;
    private Button sendButton;
    private ProgressBar loadingProgressBar;
    private ChatMessageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(requireActivity()).get(DocumentDetailViewModel.class);

        // Initialize UI elements
        messagesRecyclerView = view.findViewById(R.id.messages_recycler_view);
        messageInputEditText = view.findViewById(R.id.message_input);
        sendButton = view.findViewById(R.id.send_button);
        loadingProgressBar = view.findViewById(R.id.loading_progress);

        // Setup RecyclerView
        adapter = new ChatMessageAdapter(getContext());
        messagesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        messagesRecyclerView.setAdapter(adapter);

        // Setup send button
        sendButton.setOnClickListener(v -> sendMessage());

        // Observe chat messages
        viewModel.getChatMessages().observe(getViewLifecycleOwner(), messages -> {
            if (messages != null) {
                adapter.setMessages(messages);
                messagesRecyclerView.scrollToPosition(messages.size() - 1);
            }
        });

        // Observe loading state
        viewModel.getIsProcessing().observe(getViewLifecycleOwner(), isProcessing -> {
            loadingProgressBar.setVisibility(isProcessing ? View.VISIBLE : View.GONE);
            sendButton.setEnabled(!isProcessing);
            messageInputEditText.setEnabled(!isProcessing);
        });
    }

    /**
     * Send a message to the AI.
     */
    private void sendMessage() {
        String message = messageInputEditText.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }

        // Send message through ViewModel
        viewModel.sendChatMessage(message);

        // Clear input
        messageInputEditText.setText("");
    }
}
