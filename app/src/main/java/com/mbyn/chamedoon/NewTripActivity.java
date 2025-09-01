package com.mbyn.chamedoon;

import android.app.AlertDialog;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import com.google.android.gms.maps.model.LatLng;

import android.widget.RadioGroup;



public class NewTripActivity extends AppCompatActivity implements TravelerAdapter.OnItemRemoveListener {
    private static final String TAG = "NewTripActivity";
    private RadioGroup categoryRadioGroup;
    private String selectedCategory = "تفریحی";

    public static final String EXTRA_EDIT_TRIP_ID = "com.mbyn.chamedoon.EDIT_TRIP_ID";
    private String editingTripId = null;


    private TextInputEditText tripNameInput, destinationInput, travelerNameInput;
    private LatLng selectedDestinationLatLng = null;
    private TextView startDateText, endDateText, alarmDateText;
    private MaterialButton saveTripBtn, addTravelerBtn;
    private ProgressBar progressBar;
    private RecyclerView travelersRecyclerView;


    private TravelerAdapter travelerAdapter;
    private List<String> travelerList;


    private Calendar startCalendar, endCalendar;
    private long alarmTimestamp = 0;


    private FirebaseAuth mAuth;


    private MaterialDatePicker<Long> startDatePicker;
    private MaterialDatePicker<Long> endDatePicker;
    private MaterialDatePicker<Long> alarmDatePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_trip);

        if (getIntent().hasExtra(EXTRA_EDIT_TRIP_ID)) {
            editingTripId = getIntent().getStringExtra(EXTRA_EDIT_TRIP_ID);
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditMode() ? "ویرایش سفر" : "ثبت سفر جدید");
        }

        initializeViews();
        initializeFirebase();
        initializeCalendars();
        setupDatePickers();
        setupAlarmDatePicker();
        setupListeners();
        updateAlarmLabel();

        if (isEditMode()) {
            loadTripDataForEditing();
        }
    }

    private boolean isEditMode() {
        return editingTripId != null && !editingTripId.isEmpty();
    }

    private void initializeViews() {
        tripNameInput = findViewById(R.id.tripNameInput);
        destinationInput = findViewById(R.id.destinationInput);
        travelerNameInput = findViewById(R.id.travelerNameInput);
        startDateText = findViewById(R.id.startDateText);
        endDateText = findViewById(R.id.endDateText);
        alarmDateText = findViewById(R.id.alarmDateText);
        saveTripBtn = findViewById(R.id.saveTripBtn);
        addTravelerBtn = findViewById(R.id.addTravelerBtn);
        travelersRecyclerView = findViewById(R.id.travelersRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        categoryRadioGroup = findViewById(R.id.categoryRadioGroup);
        travelerList = new ArrayList<>();
        travelerAdapter = new TravelerAdapter(travelerList, this);
        travelersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        travelersRecyclerView.setAdapter(travelerAdapter);
        travelersRecyclerView.setNestedScrollingEnabled(false);
    }

    private void initializeFirebase() {
        mAuth = FirebaseAuth.getInstance();
    }

    private void initializeCalendars() {
        startCalendar = Calendar.getInstance();
        endCalendar = Calendar.getInstance();
        startCalendar.setTimeInMillis(0);
        endCalendar.setTimeInMillis(0);
    }



    private void setupListeners() {

        startDateText.setOnClickListener(v -> startDatePicker.show(getSupportFragmentManager(), "START_DATE_PICKER"));
        endDateText.setOnClickListener(v -> endDatePicker.show(getSupportFragmentManager(), "END_DATE_PICKER"));
        alarmDateText.setOnClickListener(v -> {
            if (startCalendar.getTimeInMillis() <= 0) {
                Toast.makeText(this, "لطفا ابتدا تاریخ شروع سفر را انتخاب کنید.", Toast.LENGTH_SHORT).show();
                return;
            }
            alarmDatePicker.show(getSupportFragmentManager(), "ALARM_DATE_PICKER");
        });
        addTravelerBtn.setOnClickListener(v -> addTraveler());
        saveTripBtn.setOnClickListener(v -> saveTrip());



        com.google.android.material.textfield.TextInputLayout destinationLayout = findViewById(R.id.destinationLayout);


        destinationLayout.setEndIconOnClickListener(v -> {

            showSelectLocationDialog();
        });
        categoryRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioRecreational) {
                selectedCategory = "تفریحی";
            } else if (checkedId == R.id.radioWork) {
                selectedCategory = "کاری";
            } else if (checkedId == R.id.radioPilgrimage) {
                selectedCategory = "زیارتی";
            }
        });
    }
    private void showSelectLocationDialog() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "لطفا ابتدا وارد شوید.", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference locationsRef = FirebaseDatabase.getInstance().getReference("users")
                .child(currentUser.getUid()).child("saved_locations");

        locationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!dataSnapshot.exists()) {
                    Toast.makeText(NewTripActivity.this, "هیچ مکانی ذخیره نشده است.", Toast.LENGTH_SHORT).show();
                    return;
                }

                List<SavedLocation> savedLocations = new ArrayList<>();
                List<String> locationNames = new ArrayList<>();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    SavedLocation location = snapshot.getValue(SavedLocation.class);
                    if (location != null) {
                        savedLocations.add(location);
                        locationNames.add(location.getName());
                    }
                }

                CharSequence[] items = locationNames.toArray(new CharSequence[0]);

                AlertDialog.Builder builder = new AlertDialog.Builder(NewTripActivity.this);
                builder.setTitle("انتخاب مکان ذخیره شده");
                builder.setItems(items, (dialog, which) -> {
                    SavedLocation selectedLocation = savedLocations.get(which);

                    TextInputEditText destinationInput = findViewById(R.id.destinationInput);
                    destinationInput.setText(selectedLocation.getName());

                    selectedDestinationLatLng = new LatLng(selectedLocation.getLatitude(), selectedLocation.getLongitude());
                });
                builder.show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(NewTripActivity.this, "خطا در خواندن مکان‌ها.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Failed to read saved locations.", databaseError.toException());
            }
        });
    }
    private void setupDatePickers() {
        MaterialDatePicker.Builder<Long> startDateBuilder = MaterialDatePicker.Builder.datePicker()
                .setTitleText("تاریخ شروع سفر")
                .setSelection(startCalendar.getTimeInMillis() > 0 ? startCalendar.getTimeInMillis() : MaterialDatePicker.todayInUtcMilliseconds());
        setTheme(R.style.MyDatePickerTheme);
        CalendarConstraints.Builder startConstraintsBuilder = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointForward.now());

        startDatePicker = startDateBuilder
                .setCalendarConstraints(startConstraintsBuilder.build())
                .build();

        startDatePicker.addOnPositiveButtonClickListener(selection -> {
            startCalendar.setTimeInMillis(selection);
            if (endCalendar.getTimeInMillis() > 0 && endCalendar.getTimeInMillis() < startCalendar.getTimeInMillis()) {
                endCalendar.setTimeInMillis(0);
                updateLabel(endCalendar, endDateText);
                Toast.makeText(this, "تاریخ پایان بازنشانی شد.", Toast.LENGTH_SHORT).show();
            }
            if (alarmTimestamp > 0 && alarmTimestamp >= startCalendar.getTimeInMillis()) {
                alarmTimestamp = 0;
                updateAlarmLabel();
                Toast.makeText(this, "تاریخ یادآور بازنشانی شد.", Toast.LENGTH_SHORT).show();
            }
            updateLabel(startCalendar, startDateText);
        });

        MaterialDatePicker.Builder<Long> endDateBuilder = MaterialDatePicker.Builder.datePicker()
                .setTitleText("تاریخ پایان سفر")
                .setSelection(endCalendar.getTimeInMillis() > 0 ? endCalendar.getTimeInMillis() : MaterialDatePicker.todayInUtcMilliseconds());
        setTheme(R.style.MyDatePickerTheme);
        CalendarConstraints.Builder endConstraintsBuilder = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointForward.now());
        endDatePicker = endDateBuilder
                .setCalendarConstraints(endConstraintsBuilder.build())
                .build();
        endDatePicker.addOnPositiveButtonClickListener(selection -> {
            endCalendar.setTimeInMillis(selection);
            if (startCalendar.getTimeInMillis() > 0 && endCalendar.getTimeInMillis() <= startCalendar.getTimeInMillis()) {
                Toast.makeText(this, "تاریخ پایان باید بعد از تاریخ شروع باشد", Toast.LENGTH_LONG).show();
                endCalendar.setTimeInMillis(0);
                updateLabel(endCalendar, endDateText);
                return;
            }
            updateLabel(endCalendar, endDateText);
        });
    }

    private void setupAlarmDatePicker() {
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker()
                .setTitleText("تاریخ یادآور");
        setTheme(R.style.MyDatePickerTheme);
        CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder();
        constraintsBuilder.setValidator(DateValidatorPointForward.now());
        long startDateMillis = startCalendar.getTimeInMillis();
        if (startDateMillis > 0) {
            long endBoundMillis = startDateMillis - 1;
            long todayStartMillis = MaterialDatePicker.todayInUtcMilliseconds();
            if (endBoundMillis >= todayStartMillis) {
                constraintsBuilder.setEnd(endBoundMillis);
            }
        }
        long initialSelectionMillis = MaterialDatePicker.todayInUtcMilliseconds();
        if (alarmTimestamp > 0) {
            initialSelectionMillis = alarmTimestamp;
        }
        builder.setSelection(initialSelectionMillis);
        builder.setCalendarConstraints(constraintsBuilder.build());
        alarmDatePicker = builder.build();
        alarmDatePicker.addOnPositiveButtonClickListener(selection -> {
            if (startCalendar.getTimeInMillis() > 0 && selection >= startCalendar.getTimeInMillis()) {
                Toast.makeText(this, "تاریخ یادآور باید قبل از تاریخ شروع سفر باشد.", Toast.LENGTH_LONG).show();
                alarmTimestamp = 0;
            } else {
                alarmTimestamp = selection;
            }
            updateAlarmLabel();
        });
    }

    private void scheduleAlarm(long alarmTimeMillis, String tripId, String tripName) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra(AlarmReceiver.EXTRA_TRIP_ID, tripId);
        intent.putExtra(AlarmReceiver.EXTRA_TRIP_NAME, tripName);


        int requestCode = tripId.hashCode();
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, requestCode, intent, flags);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {

                Toast.makeText(this, "برای تنظیم یادآور دقیق، نیاز به دسترسی است.", Toast.LENGTH_LONG).show();



                return;
            }
        }

        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent);
        Log.d(TAG, "Alarm scheduled for trip: " + tripName + " at " + new java.util.Date(alarmTimeMillis));
    }

    private void loadTripDataForEditing() {
        setLoading(true);
        DatabaseReference tripToEditRef = FirebaseDatabase.getInstance().getReference("trips").child(editingTripId);
        tripToEditRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                setLoading(false);
                if (snapshot.exists()) {
                    Trip trip = snapshot.getValue(Trip.class);
                    if (trip != null) {
                        populateUiWithData(trip);
                    }
                } else {
                    Toast.makeText(NewTripActivity.this, "اطلاعات سفر برای ویرایش یافت نشد.", Toast.LENGTH_LONG).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                setLoading(false);
                Toast.makeText(NewTripActivity.this, "خطا در بارگذاری اطلاعات: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateUiWithData(Trip trip) {
        tripNameInput.setText(trip.getName());
        destinationInput.setText(trip.getDestination());

        if (trip.getStartDate() > 0) {
            startCalendar.setTimeInMillis(trip.getStartDate());
            updateLabel(startCalendar, startDateText);
        }
        if (trip.getEndDate() > 0) {
            endCalendar.setTimeInMillis(trip.getEndDate());
            updateLabel(endCalendar, endDateText);
        }
        if (trip.getAlarmDate() > 0) {
            alarmTimestamp = trip.getAlarmDate();
            updateAlarmLabel();
        }

        if (trip.getTravelers() != null && !trip.getTravelers().isEmpty()) {
            travelerList.clear();
            travelerList.addAll(trip.getTravelers());
            travelerAdapter.notifyDataSetChanged();
        }
        String category = trip.getCategory();
        if (category != null) {
            selectedCategory = category;
            if (category.equals("کاری")) {
                categoryRadioGroup.check(R.id.radioWork);
            } else if (category.equals("زیارتی")) {
                categoryRadioGroup.check(R.id.radioPilgrimage);
            } else {

                categoryRadioGroup.check(R.id.radioRecreational);
            }
        }
    }

    private void updateLabel(Calendar calendar, TextView textView) {
        if (calendar.getTimeInMillis() <= 0) {
            textView.setText("");
            return;
        }
        String myFormat = "yyyy/MM/dd";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        sdf.setTimeZone(TimeZone.getDefault());
        textView.setText(sdf.format(calendar.getTime()));
        textView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
    }

    private void updateAlarmLabel() {
        if (alarmTimestamp > 0) {
            Calendar displayCalendar = Calendar.getInstance();
            displayCalendar.setTimeInMillis(alarmTimestamp);
            String myFormat = "yyyy/MM/dd";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
            sdf.setTimeZone(TimeZone.getDefault());
            alarmDateText.setText(sdf.format(displayCalendar.getTime()));
            alarmDateText.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        } else {
            alarmDateText.setText("فعال کردن یادآور");
            alarmDateText.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
        }
    }

    private void addTraveler() {
        String travelerName = travelerNameInput.getText().toString().trim();
        if (TextUtils.isEmpty(travelerName)) {
            travelerNameInput.setError("لطفا نام همراه را وارد کنید.");
            return;
        }
        travelerList.add(travelerName);
        travelerAdapter.notifyItemInserted(travelerList.size() - 1);
        travelersRecyclerView.scrollToPosition(travelerList.size() - 1);
        travelerNameInput.setText("");
        travelerNameInput.setError(null);
    }

    @Override
    public void onRemoveClick(int position) {
        if (position >= 0 && position < travelerList.size()) {
            travelerList.remove(position);
            travelerAdapter.notifyItemRemoved(position);
        }
    }



    private void saveTrip() {
        Log.d(TAG, "saveTrip button clicked. Edit mode: " + isEditMode());

        String name = tripNameInput.getText().toString().trim();
        String destination = destinationInput.getText().toString().trim();
        long startDateMillis = startCalendar.getTimeInMillis();
        long endDateMillis = endCalendar.getTimeInMillis();


        if (TextUtils.isEmpty(name)) {
            tripNameInput.setError("لطفا نام سفر را وارد کنید");
            return;
        }
        if (TextUtils.isEmpty(destination)) {
            destinationInput.setError("لطفا مقصد را وارد کنید");
            return;
        }
        if (startDateMillis <= 0 || endDateMillis <= 0) {
            Toast.makeText(this, "لطفا تاریخ شروع و پایان را انتخاب کنید", Toast.LENGTH_SHORT).show();
            return;
        }
        if (startDateMillis >= endDateMillis) {
            Toast.makeText(this, "تاریخ پایان باید بعد از تاریخ شروع باشد", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "لطفا ابتدا وارد حساب کاربری خود شوید", Toast.LENGTH_LONG).show();
            return;
        }
        String userId = currentUser.getUid();
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();

        final String tripIdToSave;
        if (isEditMode()) {
            tripIdToSave = editingTripId;
        } else {
            tripIdToSave = rootRef.child("trips").push().getKey();
        }

        if (tripIdToSave == null) {
            Toast.makeText(this, "خطا در پردازش شناسه سفر.", Toast.LENGTH_LONG).show();
            return;
        }




        Trip trip = new Trip(tripIdToSave, name, destination, startDateMillis, endDateMillis, userId);
        trip.setCategory(selectedCategory);


        if (selectedDestinationLatLng != null) {

            trip.setDestinationLatitude(selectedDestinationLatLng.latitude);
            trip.setDestinationLongitude(selectedDestinationLatLng.longitude);
            Log.d(TAG, "Saving trip with selected coordinates: " + selectedDestinationLatLng.latitude + ", " + selectedDestinationLatLng.longitude);
        }


        if (travelerList != null && !travelerList.isEmpty()) {
            trip.setTravelers(new ArrayList<>(travelerList));
        }
        if (alarmTimestamp > 0) {
            trip.setAlarmDate(alarmTimestamp);
        }

        setLoading(true);


        if (alarmTimestamp > 0) {
            scheduleAlarm(alarmTimestamp, tripIdToSave, name);
        }

        Map<String, Object> childUpdates = new HashMap<>();
        childUpdates.put("/trips/" + tripIdToSave, trip);
        childUpdates.put("/user-trips/" + userId + "/" + tripIdToSave, true);

        rootRef.updateChildren(childUpdates).addOnSuccessListener(aVoid -> {
            Log.d(TAG, "Trip data saved successfully. tripId: " + tripIdToSave);
            setLoading(false);
            String message = isEditMode() ? "سفر با موفقیت ویرایش شد" : "سفر با موفقیت ذخیره شد";
            Toast.makeText(NewTripActivity.this, message, Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to save trip.", e);
            setLoading(false);
            Toast.makeText(NewTripActivity.this, "خطا در ذخیره سفر: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }
    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        saveTripBtn.setEnabled(!isLoading);
        addTravelerBtn.setEnabled(!isLoading);
        startDateText.setEnabled(!isLoading);
        endDateText.setEnabled(!isLoading);
        alarmDateText.setEnabled(!isLoading);
        tripNameInput.setEnabled(!isLoading);
        destinationInput.setEnabled(!isLoading);
        travelerNameInput.setEnabled(!isLoading);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
    }