package com.pdfmanagerai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.pdfmanagerai.R;
import com.pdfmanagerai.models.AIModel;
import com.pdfmanagerai.services.ModelManager;

/**
 * Adapter for displaying AI models in RecyclerView.
 * Handles model display, actions, and status updates.
 */
public class ModelGalleryAdapter extends ListAdapter<AIModel, ModelGalleryAdapter.ModelViewHolder> {
    private OnModelActionListener listener;
    private String currentDownloadingModelId;

    public ModelGalleryAdapter(OnModelActionListener listener) {
        super(new DiffUtil.ItemCallback<AIModel>() {
            @Override
            public boolean areItemsTheSame(@NonNull AIModel oldItem, @NonNull AIModel newItem) {
                return oldItem.id.equals(newItem.id);
            }

            @Override
            public boolean areContentsTheSame(@NonNull AIModel oldItem, @NonNull AIModel newItem) {
                return oldItem.equals(newItem) && 
                       oldItem.status == newItem.status &&
                       oldItem.isInstalled == newItem.isInstalled;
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
        AIModel model = getItem(position);
        holder.bind(model, listener, currentDownloadingModelId);
    }

    /**
     * Update the currently downloading model ID
     */
    public void setCurrentDownloadingModelId(String modelId) {
        this.currentDownloadingModelId = modelId;
        notifyDataSetChanged();
    }

    // ==================== ViewHolder ====================

    public static class ModelViewHolder extends RecyclerView.ViewHolder {
        private TextView modelName;
        private TextView modelDescription;
        private TextView modelSize;
        private TextView modelQuality;
        private TextView modelSpeed;
        private TextView modelRam;
        private Button actionButton;
        private ProgressBar downloadProgress;
        private TextView statusText;
        private TextView versionText;

        public ModelViewHolder(@NonNull View itemView) {
            super(itemView);
            modelName = itemView.findViewById(R.id.model_name);
            modelDescription = itemView.findViewById(R.id.model_description);
            modelSize = itemView.findViewById(R.id.model_size);
            modelQuality = itemView.findViewById(R.id.model_quality);
            modelSpeed = itemView.findViewById(R.id.model_speed);
            modelRam = itemView.findViewById(R.id.model_ram);
            actionButton = itemView.findViewById(R.id.action_button);
            downloadProgress = itemView.findViewById(R.id.download_progress);
            statusText = itemView.findViewById(R.id.status_text);
            versionText = itemView.findViewById(R.id.version_text);
        }

        public void bind(AIModel model, OnModelActionListener listener, String currentDownloadingModelId) {
            // Set basic information
            modelName.setText(model.name);
            modelDescription.setText(model.description);
            modelSize.setText("Size: " + ModelManager.formatBytes(model.sizeBytes));
            modelQuality.setText(String.format("Quality: %.0f%%", model.qualityScore));
            modelSpeed.setText(String.format("Speed: ~%.0fms", model.avgResponseTimeMs));
            modelRam.setText("RAM: " + model.minRamMB + "MB");
            versionText.setText("v" + model.version);

            // Update button and status based on model status
            switch (model.status) {
                case AVAILABLE:
                    actionButton.setText("Download");
                    actionButton.setEnabled(true);
                    actionButton.setOnClickListener(v -> 
                        listener.onModelAction(model, ModelAction.DOWNLOAD)
                    );
                    downloadProgress.setVisibility(View.GONE);
                    statusText.setVisibility(View.GONE);
                    break;

                case DOWNLOADING:
                    actionButton.setEnabled(false);
                    actionButton.setText("Downloading...");
                    downloadProgress.setVisibility(View.VISIBLE);
                    statusText.setVisibility(View.VISIBLE);
                    statusText.setText("Downloading...");
                    
                    // Highlight current downloading model
                    if (model.id.equals(currentDownloadingModelId)) {
                        itemView.setBackgroundColor(itemView.getContext().getColor(R.color.highlight_background));
                    } else {
                        itemView.setBackgroundColor(0);
                    }
                    break;

                case INSTALLED:
                    actionButton.setText("Delete");
                    actionButton.setEnabled(true);
                    actionButton.setOnClickListener(v -> 
                        listener.onModelAction(model, ModelAction.DELETE)
                    );
                    downloadProgress.setVisibility(View.GONE);
                    statusText.setVisibility(View.VISIBLE);
                    statusText.setText("✓ Installed");
                    statusText.setTextColor(itemView.getContext().getColor(R.color.success_color));
                    itemView.setBackgroundColor(0);
                    break;

                case UPDATING:
                    actionButton.setEnabled(false);
                    actionButton.setText("Updating...");
                    downloadProgress.setVisibility(View.VISIBLE);
                    statusText.setVisibility(View.VISIBLE);
                    statusText.setText("Updating...");
                    itemView.setBackgroundColor(itemView.getContext().getColor(R.color.highlight_background));
                    break;

                case ERROR:
                    actionButton.setText("Retry");
                    actionButton.setEnabled(true);
                    actionButton.setOnClickListener(v -> 
                        listener.onModelAction(model, ModelAction.DOWNLOAD)
                    );
                    downloadProgress.setVisibility(View.GONE);
                    statusText.setVisibility(View.VISIBLE);
                    statusText.setText("✗ Download failed");
                    statusText.setTextColor(itemView.getContext().getColor(R.color.error_color));
                    itemView.setBackgroundColor(itemView.getContext().getColor(R.color.error_background));
                    break;
            }
        }
    }

    // ==================== Interfaces ====================

    public interface OnModelActionListener {
        void onModelAction(AIModel model, ModelAction action);
    }

    public enum ModelAction {
        DOWNLOAD,
        DELETE,
        SELECT
    }
}
