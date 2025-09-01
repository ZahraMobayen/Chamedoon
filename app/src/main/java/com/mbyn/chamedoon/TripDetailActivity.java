package com.mbyn.chamedoon;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.text.SimpleDateFormat;


public class TripDetailActivity extends AppCompatActivity {

    private static final String TAG = "TripDetailActivity";
    public static final String EXTRA_TRIP_ID = "com.mbyn.chamedoon.TRIP_ID";
    private static final int STORAGE_PERMISSION_CODE = 101;

    private String tripId;
    private DatabaseReference tripRef, todoRef;
    private StorageReference storageRef;

    private CollapsingToolbarLayout collapsingToolbar;
    private ImageView tripImageView;
    private TextView detailDestinationTextView, detailDateRangeTextView, detailTravelersTextView, detailAlarmDateTextView;
    private TextView travelersLabel, alarmLabel;
    private RecyclerView todoRecyclerView;
    private TextInputEditText todoItemInput;
    private MaterialButton addTodoItemBtn, editTripBtn, deleteTripBtn;

    private TodoAdapter todoAdapter;
    private List<TodoItem> todoList;

    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ValueEventListener tripDetailsListener, todoItemsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_detail);

        tripId = getIntent().getStringExtra(EXTRA_TRIP_ID);
        if (tripId == null || tripId.isEmpty()) {
            Toast.makeText(this, "خطا: شناسه سفر مشخص نیست.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeFirebase();
        initializeViews();
        setupListeners();
        setupImagePicker();
        loadTripDetails();
        loadTodoItems();
    }

    private void initializeViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        collapsingToolbar = findViewById(R.id.collapsingToolbar);
        tripImageView = findViewById(R.id.tripImageView);
        detailDestinationTextView = findViewById(R.id.detailDestinationTextView);
        detailDateRangeTextView = findViewById(R.id.detailDateRangeTextView);
        travelersLabel = findViewById(R.id.travelersLabel);
        detailTravelersTextView = findViewById(R.id.detailTravelersTextView);
        alarmLabel = findViewById(R.id.alarmLabel);
        detailAlarmDateTextView = findViewById(R.id.detailAlarmDateTextView);
        todoRecyclerView = findViewById(R.id.todoRecyclerView);
        todoItemInput = findViewById(R.id.todoItemInput);
        addTodoItemBtn = findViewById(R.id.addTodoItemBtn);
        editTripBtn = findViewById(R.id.editTripBtn);
        deleteTripBtn = findViewById(R.id.deleteTripBtn);

        todoList = new ArrayList<>();

        todoAdapter = new TodoAdapter(todoList, todoRef);
        todoRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        todoRecyclerView.setAdapter(todoAdapter);
        todoRecyclerView.setNestedScrollingEnabled(false);
    }

    private void initializeFirebase() {
        tripRef = FirebaseDatabase.getInstance().getReference("trips").child(tripId);
        todoRef = tripRef.child("todos");
        storageRef = FirebaseStorage.getInstance().getReference("trip_images");
    }

    private void setupListeners() {
        addTodoItemBtn.setOnClickListener(v -> addTodoItem());
        tripImageView.setOnClickListener(v -> checkPermissionAndPickImage());
        editTripBtn.setOnClickListener(v -> {
            Intent intent = new Intent(TripDetailActivity.this, NewTripActivity.class);
            intent.putExtra(NewTripActivity.EXTRA_EDIT_TRIP_ID, tripId);
            startActivity(intent);
        });
        deleteTripBtn.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void setupImagePicker() {
        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                        Uri imageUri = result.getData().getData();
                        uploadImageToFirebase(imageUri);
                    } else {
                        Toast.makeText(this, "انتخاب عکس لغو شد.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadTripDetails() {
        tripDetailsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(TripDetailActivity.this, "این سفر حذف شده است.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                Trip trip = snapshot.getValue(Trip.class);
                if (trip != null) {
                    updateUiWithTripData(trip);
                } else {
                    Toast.makeText(TripDetailActivity.this, "خطا در بارگذاری اطلاعات سفر.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TripDetailActivity.this, "خطا: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        tripRef.addValueEventListener(tripDetailsListener);
    }

    private void updateUiWithTripData(Trip trip) {
        collapsingToolbar.setTitle(trip.getName());
        detailDestinationTextView.setText("مقصد: " + trip.getDestination());

        if (trip.getStartDate() > 0 && trip.getEndDate() > 0) {
            String startDateStr = formatDate(trip.getStartDate());
            String endDateStr = formatDate(trip.getEndDate());
            detailDateRangeTextView.setText("تاریخ: " + startDateStr + " - " + endDateStr);
        }

        List<String> travelers = trip.getTravelers();
        if (travelers != null && !travelers.isEmpty()) {
            travelersLabel.setVisibility(View.VISIBLE);
            detailTravelersTextView.setVisibility(View.VISIBLE);
            detailTravelersTextView.setText(TextUtils.join("، ", travelers));
        } else {
            travelersLabel.setVisibility(View.GONE);
            detailTravelersTextView.setVisibility(View.GONE);
        }

        if (trip.getAlarmDate() > 0) {
            alarmLabel.setVisibility(View.VISIBLE);
            detailAlarmDateTextView.setVisibility(View.VISIBLE);
            detailAlarmDateTextView.setText("تاریخ یادآور: " + formatDate(trip.getAlarmDate()));
        } else {
            alarmLabel.setVisibility(View.GONE);
            detailAlarmDateTextView.setVisibility(View.GONE);
        }

        String imageUrl = trip.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.default_trip_image)
                    .error(R.drawable.default_trip_image)
                    .into(tripImageView);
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
            Glide.with(this).load(coverImageResource).into(tripImageView);
        }
    }

    private void loadTodoItems() {
        todoItemsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                todoList.clear();
                for (DataSnapshot itemSnapshot : dataSnapshot.getChildren()) {
                    TodoItem todoItem = itemSnapshot.getValue(TodoItem.class);
                    if (todoItem != null) {
                        todoItem.setItemId(itemSnapshot.getKey());
                        todoList.add(todoItem);
                    }
                }
                todoAdapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(TripDetailActivity.this, "خطا در خواندن لیست وسایل.", Toast.LENGTH_SHORT).show();
            }
        };
        todoRef.addValueEventListener(todoItemsListener);
    }

    private void addTodoItem() {
        String itemText = todoItemInput.getText().toString().trim();
        if (TextUtils.isEmpty(itemText)) {
            todoItemInput.setError("لطفا نام وسیله را وارد کنید.");
            return;
        }

        String itemId = todoRef.push().getKey();
        if (itemId == null) {
            Toast.makeText(this, "خطا در ایجاد شناسه آیتم.", Toast.LENGTH_SHORT).show();
            return;
        }

        TodoItem newItem = new TodoItem(itemId, itemText);
        todoRef.child(itemId).setValue(newItem)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(TripDetailActivity.this, "وسیله جدید اضافه شد.", Toast.LENGTH_SHORT).show();
                    todoItemInput.setText("");
                })
                .addOnFailureListener(e -> Toast.makeText(TripDetailActivity.this, "خطا: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void checkPermissionAndPickImage() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, STORAGE_PERMISSION_CODE);
        } else {
            pickImage();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickImage();
            } else {
                Toast.makeText(this, "برای انتخاب عکس، دسترسی لازم است.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        try {
            pickImageLauncher.launch(Intent.createChooser(intent, "انتخاب عکس سفر"));
        } catch (Exception e) {
            Toast.makeText(this, "برنامه‌ای برای انتخاب عکس پیدا نشد.", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadImageToFirebase(Uri imageUri) {
        Toast.makeText(this, "در حال آپلود عکس...", Toast.LENGTH_SHORT).show();
        final StorageReference fileRef = storageRef.child(tripId + ".jpg");

        fileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String downloadUrl = uri.toString();
                    tripRef.child("imageUrl").setValue(downloadUrl)
                            .addOnSuccessListener(aVoid -> Toast.makeText(TripDetailActivity.this, "عکس با موفقیت آپلود شد.", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(TripDetailActivity.this, "خطا در ذخیره URL عکس.", Toast.LENGTH_LONG).show());
                }).addOnFailureListener(e -> Toast.makeText(TripDetailActivity.this, "خطا در دریافت URL عکس.", Toast.LENGTH_LONG).show()))
                .addOnFailureListener(e -> Toast.makeText(TripDetailActivity.this, "خطا در آپلود عکس.", Toast.LENGTH_LONG).show());
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("حذف سفر")
                .setMessage("آیا از حذف این سفر اطمینان دارید؟")
                .setPositiveButton("حذف", (dialog, which) -> deleteTrip())
                .setNegativeButton("لغو", null)
                .show();
    }

    private void deleteTrip() {

        StorageReference imageFileRef = storageRef.child(tripId + ".jpg");
        imageFileRef.delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Trip image deleted successfully."))
                .addOnFailureListener(e -> Log.w(TAG, "Failed to delete trip image: " + e.getMessage()));


        tripRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "سفر با موفقیت حذف شد.", Toast.LENGTH_SHORT).show();




                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "خطا در حذف سفر.", Toast.LENGTH_SHORT).show());

        cancelAlarm(tripId);
    }

    private void cancelAlarm(String tripId) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent alarmIntent = new Intent(this, AlarmReceiver.class);
        int requestCode = tripId.hashCode();
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, requestCode, alarmIntent, flags);
        if (alarmManager != null && pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
        }
    }

    private String formatDate(long timestamp) {
        if (timestamp <= 0) return "تاریخ نامشخص";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
        return sdf.format(new Date(timestamp));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tripRef != null && tripDetailsListener != null) {
            tripRef.removeEventListener(tripDetailsListener);
        }
        if (todoRef != null && todoItemsListener != null) {
            todoRef.removeEventListener(todoItemsListener);
        }
    }
}