package com.pdfmanagerai.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pdfmanagerai.R;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for displaying captured frame thumbnails during scanning.
 */
public class ScanFrameAdapter extends RecyclerView.Adapter<ScanFrameAdapter.FrameViewHolder> {

    private final Context context;
    private final List<Bitmap> frames;
    private final OnFrameClickListener clickListener;

    public interface OnFrameClickListener {
        void onFrameClick(int position);
    }

    public ScanFrameAdapter(Context context, OnFrameClickListener clickListener) {
        this.context = context;
        this.frames = new ArrayList<>();
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public FrameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_scan_frame, parent, false);
        return new FrameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FrameViewHolder holder, int position) {
        Bitmap frame = frames.get(position);
        holder.bind(frame, position);
    }

    @Override
    public int getItemCount() {
        return frames.size();
    }

    /**
     * Set the list of frames.
     */
    public void setFrames(List<Bitmap> newFrames) {
        this.frames.clear();
        if (newFrames != null) {
            this.frames.addAll(newFrames);
        }
        notifyDataSetChanged();
    }

    /**
     * Add a frame to the list.
     */
    public void addFrame(Bitmap frame) {
        this.frames.add(frame);
        notifyItemInserted(frames.size() - 1);
    }

    /**
     * Remove a frame from the list.
     */
    public void removeFrame(int position) {
        if (position >= 0 && position < frames.size()) {
            this.frames.remove(position);
            notifyItemRemoved(position);
        }
    }

    /**
     * ViewHolder for frame thumbnail items.
     */
    public class FrameViewHolder extends RecyclerView.ViewHolder {
        private final ImageView thumbnailImageView;
        private final TextView pageNumberTextView;
        private final ImageButton deleteButton;

        public FrameViewHolder(@NonNull View itemView) {
            super(itemView);
            this.thumbnailImageView = itemView.findViewById(R.id.frame_thumbnail);
            this.pageNumberTextView = itemView.findViewById(R.id.page_number);
            this.deleteButton = itemView.findViewById(R.id.delete_button);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onFrameClick(position);
                }
            });

            deleteButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    removeFrame(position);
                }
            });
        }

        public void bind(Bitmap frame, int position) {
            thumbnailImageView.setImageBitmap(frame);
            pageNumberTextView.setText(String.valueOf(position + 1));
        }
    }
}
