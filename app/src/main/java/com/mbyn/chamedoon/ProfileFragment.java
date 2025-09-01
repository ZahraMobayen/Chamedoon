package com.mbyn.chamedoon;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.button.MaterialButton;


public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";

    private ShapeableImageView profileImageView;
    private TextView nameTextView;
    private TextView emailTextView;
    private MaterialButton logoutBtn;

    private FirebaseAuth mAuth;
    private GoogleSignInClient googleSignInClient;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        profileImageView = view.findViewById(R.id.profileImageView);
        nameTextView = view.findViewById(R.id.nameTextView);
        emailTextView = view.findViewById(R.id.emailTextView);
        logoutBtn = view.findViewById(R.id.logoutBtn);

        mAuth = FirebaseAuth.getInstance();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestProfile()
                .build();
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);


        loadUserInfo();

        logoutBtn.setOnClickListener(v -> signOut());

        return view;
    }

    private void loadUserInfo() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            Log.d(TAG, "User loaded: " + user.getUid());

            String name = user.getDisplayName();
            if (name != null && !name.isEmpty()) {
                nameTextView.setText(name);
                nameTextView.setVisibility(View.VISIBLE);
                Log.d(TAG, "User name: " + name);
            } else {
                nameTextView.setVisibility(View.GONE);
                Log.d(TAG, "User name not available.");
            }

            String email = user.getEmail();
            if (email != null && !email.isEmpty()) {
                emailTextView.setText(email);
                emailTextView.setVisibility(View.VISIBLE);
                Log.d(TAG, "User email: " + email);
            } else {
                emailTextView.setVisibility(View.GONE);
                Log.d(TAG, "User email not available.");
            }


            Uri photoUrl = user.getPhotoUrl();
            if (photoUrl != null && getContext() != null) {
                Log.d(TAG, "User photo URL: " + photoUrl.toString());
                Glide.with(requireContext())
                        .load(photoUrl)
                        .placeholder(R.drawable.ic_profile_avatar)
                        .error(R.drawable.ic_profile_avatar)
                        .circleCrop()
                        .into(profileImageView);
            } else {
                profileImageView.setImageResource(R.drawable.ic_profile_avatar);
                Log.d(TAG, "User photo URL not available or context is null.");
            }
        } else {
            Log.e(TAG, "Firebase user is null in ProfileFragment.");
            emailTextView.setText("خطا در بارگذاری اطلاعات کاربر. لطفا دوباره وارد شوید.");
            nameTextView.setVisibility(View.GONE);
            profileImageView.setImageResource(R.drawable.ic_profile_avatar);
        }
    }

    private void signOut() {
        Log.d(TAG, "Signing out user.");
        logoutBtn.setEnabled(false);
        Toast.makeText(getContext(), "در حال خروج...", Toast.LENGTH_SHORT).show();

        mAuth.signOut();
        Log.d(TAG, "Firebase signOut completed.");

        googleSignInClient.signOut().addOnCompleteListener(requireActivity(), task -> {
            Log.d(TAG, "Google signOut completed.");

            if (getContext() != null) {
                Toast.makeText(getContext(), "با موفقیت خارج شدید", Toast.LENGTH_SHORT).show();
            }

            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                getActivity().finish();
            } else {
                Log.e(TAG, "Activity is null after sign out, cannot redirect.");
                logoutBtn.setEnabled(true);
            }
        });
    }}