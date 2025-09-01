package com.mbyn.chamedoon;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    private List<Trip> tripList;

    public TripAdapter(List<Trip> tripList) {
        this.tripList = tripList;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.trip_item, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = tripList.get(position);
        holder.bind(trip);
    }

    @Override
    public int getItemCount() {
        return tripList.size();
    }


    private String formatDate(long timestamp) {
        if (timestamp <= 0) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
        return sdf.format(new Date(timestamp));
    }

    class TripViewHolder extends RecyclerView.ViewHolder {
        TextView tripNameTextView, destinationTextView, dateRangeTextView;
        ShapeableImageView tripItemImageView;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            tripNameTextView = itemView.findViewById(R.id.tripNameTextView);
            destinationTextView = itemView.findViewById(R.id.destinationTextView);
            dateRangeTextView = itemView.findViewById(R.id.dateRangeTextView);
            tripItemImageView = itemView.findViewById(R.id.tripItemImageView);
        }

        public void bind(final Trip trip) {
            tripNameTextView.setText(trip.getName());
            destinationTextView.setText(trip.getDestination());


            if (trip.getStartDate() > 0 && trip.getEndDate() > 0) {
                String startDate = formatDate(trip.getStartDate());
                String endDate = formatDate(trip.getEndDate());
                String dateRange = startDate + " - " + endDate;
                dateRangeTextView.setText(dateRange);
            } else {
                dateRangeTextView.setText("تاریخ نامشخص");
            }



            String imageUrl = trip.getImageUrl();


            if (imageUrl != null && !imageUrl.isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .placeholder(R.drawable.default_trip_image)
                        .error(R.drawable.default_trip_image)
                        .centerCrop()
                        .into(tripItemImageView);
            } else {

                String category = trip.getCategory();
                int coverImageResource = R.drawable.cover_recreational;

                if (category != null) {
                    if (category.equals("کاری")) {
                        coverImageResource = R.drawable.cover_work;
                    } else if (category.equals("زیارتی")) {
                        coverImageResource = R.drawable.cover_pilgrimage;
                    }
                }

                Glide.with(itemView.getContext())
                        .load(coverImageResource)
                        .centerCrop()
                        .into(tripItemImageView);
            }



            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), TripDetailActivity.class);
                intent.putExtra(TripDetailActivity.EXTRA_TRIP_ID, trip.getTripId());
                itemView.getContext().startActivity(intent);
            });
        }
    }
}