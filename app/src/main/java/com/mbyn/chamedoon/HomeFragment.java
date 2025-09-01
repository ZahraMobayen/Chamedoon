package com.mbyn.chamedoon;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView tripRecyclerView;
    private TripAdapter tripAdapter;
    private List<Trip> tripList;
    private TextView emptyView;

    private DatabaseReference databaseTrips;
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tripRecyclerView = view.findViewById(R.id.tripRecyclerView);
        emptyView = view.findViewById(R.id.emptyView);
        tripRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        tripList = new ArrayList<>();
        tripAdapter = new TripAdapter(tripList);
        tripRecyclerView.setAdapter(tripAdapter);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            String userId = currentUser.getUid();
            databaseTrips = FirebaseDatabase.getInstance().getReference("trips");
            fetchTrips(userId);
        }

        return view;
    }

    private void fetchTrips(String userId) {

        DatabaseReference userTripsRef = FirebaseDatabase.getInstance().getReference("user-trips").child(userId);

        userTripsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                tripList.clear();
                if (!dataSnapshot.exists()) {

                    updateEmptyView();
                    return;
                }

                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    String tripId = postSnapshot.getKey();

                    fetchTripDetails(tripId);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "خطا در خواندن لیست سفرها: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void fetchTripDetails(String tripId) {
        DatabaseReference tripRef = FirebaseDatabase.getInstance().getReference("trips").child(tripId);
        tripRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Trip trip = dataSnapshot.getValue(Trip.class);
                    tripList.add(trip);
                    tripAdapter.notifyDataSetChanged();
                }
                updateEmptyView();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }

    private void updateEmptyView() {
        if (tripList.isEmpty()) {
            tripRecyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            tripRecyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }}