package com.mbyn.chamedoon;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


import java.util.HashMap;
import java.util.Map;

public class MapFragment extends Fragment implements OnMapReadyCallback, GoogleMap.OnMapLongClickListener, GoogleMap.OnMarkerClickListener {

    private static final String TAG = "MapFragment";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private String currentUserId;

    private Map<String, Marker> firebaseMarkers = new HashMap<>();



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
        } else {
            Log.e(TAG, "User is not logged in in MapFragment.");
            if (getContext() != null) {
                Toast.makeText(getContext(), "لطفا ابتدا وارد حساب کاربری خود شوید.", Toast.LENGTH_SHORT).show();
            }
        }

        if (getContext() != null) {
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(getContext());
        }



        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map_fragment_itself);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Log.e(TAG, "SupportMapFragment not found in the layout!");
        }


        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        Log.d(TAG, "Google Map is ready.");

        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);

        googleMap.setOnMapLongClickListener(this);
        googleMap.setOnMarkerClickListener(this);


        checkLocationPermissionAndEnableFeatures();

        loadSavedLocations();


    }


    private void checkLocationPermissionAndEnableFeatures() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "Location permission granted. Enabling features.");
            enableMyLocation();
            zoomToUserLocation();
        } else {
            Log.d(TAG, "Location permission not granted. Requesting permission.");
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void enableMyLocation() {
        if (googleMap != null && (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)) {
            googleMap.setMyLocationEnabled(true);
            googleMap.getUiSettings().setMyLocationButtonEnabled(true);
            Log.d(TAG, "My Location layer enabled.");
        } else {
            Log.w(TAG, "Cannot enable My Location layer: Permission not granted or map not ready.");
        }
    }

    private void zoomToUserLocation() {
        if (fusedLocationClient != null && googleMap != null && (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)) {

            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(requireActivity(), location -> {
                        if (location != null) {
                            LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 12));
                            Log.d(TAG, "Zoomed to user location: " + userLatLng);
                        } else {
                            Log.w(TAG, "Last known location is null.");
                            LatLng defaultLatLng = new LatLng(35.6892, 51.3890);
                            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(defaultLatLng, 10));
                        }
                    })
                    .addOnFailureListener(requireActivity(), e -> {
                        Log.e(TAG, "Error getting last known location", e);
                        Toast.makeText(getContext(), "خطا در دریافت موقعیت فعلی.", Toast.LENGTH_SHORT).show();
                        LatLng defaultLatLng = new LatLng(35.6892, 51.3890);
                        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(defaultLatLng, 10));
                    });
        } else {
            Log.w(TAG, "Cannot zoom to user location: FusedLocationClient or map not ready, or permission not granted.");
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Location permission granted by user.");
                enableMyLocation();
                zoomToUserLocation();
            } else {
                Log.w(TAG, "Location permission denied by user.");
                if (getContext() != null) {
                    Toast.makeText(getContext(), "برای نمایش موقعیت شما روی نقشه، به دسترسی موقعیت مکانی نیاز است.", Toast.LENGTH_LONG).show();
                }
                if (googleMap != null) {
                    LatLng defaultLatLng = new LatLng(35.6892, 51.3890);
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(defaultLatLng, 10));
                }
            }
        }
    }


    private void loadSavedLocations() {
        if (currentUserId == null || databaseRef == null) {
            Log.w(TAG, "Cannot load saved locations: User not logged in or database reference is null.");
            return;
        }

        DatabaseReference userLocationsRef = databaseRef.child("users").child(currentUserId).child("saved_locations");

        userLocationsRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                SavedLocation location = snapshot.getValue(SavedLocation.class);
                if (location != null) {
                    location.setLocationId(snapshot.getKey());

                    LatLng latLng = location.getLatLng();
                    Marker marker = googleMap.addMarker(new MarkerOptions()
                            .position(latLng)
                            .title(location.getName()));
                    if (marker != null) {
                        firebaseMarkers.put(location.getLocationId(), marker);
                        Log.d(TAG, "Marker added for location: " + location.getName() + " with ID: " + location.getLocationId());
                    }
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                SavedLocation location = snapshot.getValue(SavedLocation.class);
                if (location != null) {
                    location.setLocationId(snapshot.getKey());

                    Marker existingMarker = firebaseMarkers.get(location.getLocationId());
                    if (existingMarker != null) {
                        existingMarker.setTitle(location.getName());
                        Log.d(TAG, "Marker updated for location: " + location.getName() + " with ID: " + location.getLocationId());
                    }
                }
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                String locationId = snapshot.getKey();
                Marker removedMarker = firebaseMarkers.remove(locationId);

                if (removedMarker != null) {
                    removedMarker.remove();
                    Log.d(TAG, "Marker removed for location ID: " + locationId);
                }
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error loading saved locations from Firebase", error.toException());
                if (getContext() != null) {
                    Toast.makeText(getContext(), "خطا در خواندن مکان‌های ذخیره شده.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }


    private void saveLocation(LatLng latLng, String name) {
        if (currentUserId == null || databaseRef == null) {
            Log.w(TAG, "Cannot save location: User not logged in or database reference is null.");
            if (getContext() != null) {
                Toast.makeText(getContext(), "ابتدا وارد حساب کاربری خود شوید.", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        DatabaseReference userLocationsRef = databaseRef.child("users").child(currentUserId).child("saved_locations");
        String locationId = userLocationsRef.push().getKey();

        if (locationId != null) {

            SavedLocation newLocation = new SavedLocation(locationId, currentUserId, name, latLng.latitude, latLng.longitude);


            userLocationsRef.child(locationId).setValue(newLocation)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Location saved successfully: " + name);
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "مکان ذخیره شد: " + name, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error saving location", e);
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "خطا در ذخیره مکان: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        } else {
            Log.e(TAG, "Failed to generate Firebase push key for location.");
            if (getContext() != null) {
                Toast.makeText(getContext(), "خطا در ایجاد شناسه مکان.", Toast.LENGTH_SHORT).show();
            }
        }
    }


    @Override
    public void onMapLongClick(@NonNull LatLng latLng) {
        Log.d(TAG, "Map Long Clicked at: " + latLng.latitude + ", " + latLng.longitude);
        showSaveLocationDialog(latLng);
    }



    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        Log.d(TAG, "Marker clicked: " + marker.getTitle());


        String clickedLocationId = null;
        for (Map.Entry<String, Marker> entry : firebaseMarkers.entrySet()) {
            if (marker.equals(entry.getValue())) {
                clickedLocationId = entry.getKey();
                break;
            }
        }


        if (clickedLocationId != null) {
            showDeleteLocationDialog(clickedLocationId, marker.getTitle());
            return true;
        }

        return false;
    }


    private void showSaveLocationDialog(final LatLng latLng) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("ذخیره مکان");

        final EditText input = new EditText(requireContext());
        input.setHint("نام یا توضیحات مکان");
        builder.setView(input);

        builder.setPositiveButton("ذخیره", (dialog, which) -> {
            String locationName = input.getText().toString().trim();
            if (!locationName.isEmpty()) {
                saveLocation(latLng, locationName);
            } else {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "نام مکان نمی‌تواند خالی باشد.", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("لغو", (dialog, which) -> dialog.cancel());

        builder.show();
    }




    private void deleteLocationFromFirebase(final String locationId) {
        if (currentUserId == null || locationId == null || locationId.isEmpty()) {
            Log.e(TAG, "Cannot delete location: userId or locationId is null.");
            return;
        }


        DatabaseReference locationToDeleteRef = databaseRef.child("users")
                .child(currentUserId)
                .child("saved_locations")
                .child(locationId);


        locationToDeleteRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Location with ID " + locationId + " deleted successfully.");
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "مکان با موفقیت حذف شد.", Toast.LENGTH_SHORT).show();
                    }


                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to delete location with ID " + locationId, e);
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "خطا در حذف مکان: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void showDeleteLocationDialog(final String locationId, final String locationName) {
        if (getContext() == null) return;

        new AlertDialog.Builder(getContext())
                .setTitle("حذف مکان")
                .setMessage("آیا از حذف '" + locationName + "' اطمینان دارید؟")
                .setPositiveButton("حذف", (dialog, which) -> {

                    deleteLocationFromFirebase(locationId);
                })
                .setNegativeButton("لغو", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        googleMap = null;
        Log.d(TAG, "MapFragment onDestroyView");

        if (googleMap != null) {
            googleMap.clear();
        }
        firebaseMarkers.clear();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
    }
}