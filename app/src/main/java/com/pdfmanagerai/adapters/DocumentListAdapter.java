package com.pdfmanagerai.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pdfmanagerai.R;
import com.pdfmanagerai.database.entities.Document;
import com.pdfmanagerai.services.ThumbnailGenerator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for displaying a list of documents in the timeline.
 */
public class DocumentListAdapter extends RecyclerView.Adapter<DocumentListAdapter.DocumentViewHolder> {

    private final Context context;
    private final List<Document> documents;
    private final OnDocumentClickListener clickListener;

    public interface OnDocumentClickListener {
        void onDocumentClick(int documentId);
        void onDocumentLongClick(int documentId);
    }

    public DocumentListAdapter(Context context, OnDocumentClickListener clickListener) {
        this.context = context;
        this.documents = new ArrayList<>();
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public DocumentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_document, parent, false);
        return new DocumentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DocumentViewHolder holder, int position) {
        Document document = documents.get(position);
        holder.bind(document);
    }

    @Override
    public int getItemCount() {
        return documents.size();
    }

    /**
     * Update the list of documents.
     */
    public void setDocuments(List<Document> newDocuments) {
        this.documents.clear();
        if (newDocuments != null) {
            this.documents.addAll(newDocuments);
        }
        notifyDataSetChanged();
    }

    /**
     * Add a document to the list.
     */
    public void addDocument(Document document) {
        this.documents.add(0, document);
        notifyItemInserted(0);
    }

    /**
     * Remove a document from the list.
     */
    public void removeDocument(int position) {
        if (position >= 0 && position < documents.size()) {
            this.documents.remove(position);
            notifyItemRemoved(position);
        }
    }

    /**
     * ViewHolder for document list items.
     */
    public class DocumentViewHolder extends RecyclerView.ViewHolder {
        private final ImageView thumbnailImageView;
        private final TextView titleTextView;
        private final TextView dateTextView;
        private final TextView tagsTextView;

        public DocumentViewHolder(@NonNull View itemView) {
            super(itemView);
            this.thumbnailImageView = itemView.findViewById(R.id.thumbnail_image);
            this.titleTextView = itemView.findViewById(R.id.document_title);
            this.dateTextView = itemView.findViewById(R.id.document_date);
            this.tagsTextView = itemView.findViewById(R.id.document_tags);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onDocumentClick(documents.get(position).getId());
                }
            });

            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onDocumentLongClick(documents.get(position).getId());
                }
                return true;
            });
        }

        public void bind(Document document) {
            // Set title
            titleTextView.setText(document.getTitle());

            // Set date
            String dateString = formatDate(document.getCreatedAt());
            dateTextView.setText(dateString);

            // Set tags (placeholder)
            tagsTextView.setText("Tags: [document]");

            // Load and set thumbnail
            loadThumbnail(document);
        }

        private void loadThumbnail(Document document) {
            // Try to load from thumbnail path
            if (document.getThumbnailPath() != null && !document.getThumbnailPath().isEmpty()) {
                Bitmap thumbnail = ThumbnailGenerator.loadThumbnail(document.getThumbnailPath());
                if (thumbnail != null) {
                    thumbnailImageView.setImageBitmap(thumbnail);
                    return;
                }
            }

            // Generate thumbnail from PDF
            Bitmap thumbnail = ThumbnailGenerator.generateThumbnail(document.getFilePath(), context);
            if (thumbnail != null) {
                thumbnailImageView.setImageBitmap(thumbnail);
            } else {
                // Set placeholder
                thumbnailImageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }

        private String formatDate(long timestamp) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
            return sdf.format(new Date(timestamp));
        }
    }
}
