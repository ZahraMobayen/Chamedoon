
package com.mbyn.chamedoon;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.google.android.material.button.MaterialButton;

import java.util.List;

public class TravelerAdapter extends RecyclerView.Adapter<TravelerAdapter.TravelerViewHolder> {

    public interface OnItemRemoveListener {
        void onRemoveClick(int position);
    }

    private List<String> travelerList;
    private OnItemRemoveListener removeItemListener;

    public TravelerAdapter(List<String> travelerList, OnItemRemoveListener removeItemListener) {
        this.travelerList = travelerList;
        this.removeItemListener = removeItemListener;
    }

    @NonNull
    @Override
    public TravelerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.traveler_item, parent, false);
        return new TravelerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TravelerViewHolder holder, int position) {
        String travelerName = travelerList.get(position);
        holder.travelerNameTextView.setText(travelerName);
    }

    @Override
    public int getItemCount() {
        return travelerList.size();
    }

    class TravelerViewHolder extends RecyclerView.ViewHolder {
        TextView travelerNameTextView;
        MaterialButton removeTravelerBtn;

        public TravelerViewHolder(@NonNull View itemView) {
            super(itemView);
            travelerNameTextView = itemView.findViewById(R.id.travelerNameTextView);
            removeTravelerBtn = itemView.findViewById(R.id.removeTravelerBtn);


            removeTravelerBtn.setOnClickListener(v -> {
                int currentPosition = getAdapterPosition();
                if (currentPosition != RecyclerView.NO_POSITION && removeItemListener != null) {
                    removeItemListener.onRemoveClick(currentPosition);
                }
            });
        }
    }
}