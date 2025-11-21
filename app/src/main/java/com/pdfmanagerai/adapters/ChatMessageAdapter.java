package com.pdfmanagerai.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pdfmanagerai.R;
import com.pdfmanagerai.database.entities.ChatMessage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for displaying chat messages.
 */
public class ChatMessageAdapter extends RecyclerView.Adapter<ChatMessageAdapter.MessageViewHolder> {

    private static final int VIEW_TYPE_USER = 0;
    private static final int VIEW_TYPE_AI = 1;

    private final Context context;
    private final List<ChatMessage> messages;

    public ChatMessageAdapter(Context context) {
        this.context = context;
        this.messages = new ArrayList<>();
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage message = messages.get(position);
        return message.getSender().equals("user") ? VIEW_TYPE_USER : VIEW_TYPE_AI;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = viewType == VIEW_TYPE_USER ? R.layout.item_message_user : R.layout.item_message_ai;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        holder.bind(message);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    /**
     * Set the list of messages.
     */
    public void setMessages(List<ChatMessage> newMessages) {
        this.messages.clear();
        if (newMessages != null) {
            this.messages.addAll(newMessages);
        }
        notifyDataSetChanged();
    }

    /**
     * Add a message to the list.
     */
    public void addMessage(ChatMessage message) {
        this.messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    /**
     * ViewHolder for chat messages.
     */
    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        private final TextView messageTextView;
        private final TextView timestampTextView;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            this.messageTextView = itemView.findViewById(R.id.message_text);
            this.timestampTextView = itemView.findViewById(R.id.message_timestamp);
        }

        public void bind(ChatMessage message) {
            messageTextView.setText(message.message);
            timestampTextView.setText(formatTimestamp(message.getTimestamp()));
        }

        private String formatTimestamp(long timestamp) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
            return sdf.format(new Date(timestamp));
        }
    }
}
