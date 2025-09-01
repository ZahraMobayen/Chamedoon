package com.mbyn.chamedoon;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText emailInput, passwordInput, passwordConfirmInput;
    private TextInputLayout emailInputLayout, passwordInputLayout, passwordConfirmInputLayout;
    private Button registerBtn;
    private TextView goToLogin;
    private FirebaseAuth mAuth;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        passwordConfirmInput = findViewById(R.id.passwordConfirmInput);
        emailInputLayout = findViewById(R.id.emailInputLayout);
        passwordInputLayout = findViewById(R.id.passwordInputLayout);
        passwordConfirmInputLayout = findViewById(R.id.passwordConfirmInputLayout);
        registerBtn = findViewById(R.id.registerBtn);
        goToLogin = findViewById(R.id.goToLogin);


        registerBtn.setOnClickListener(v -> registerUser());
        goToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String passwordConfirm = passwordConfirmInput.getText().toString().trim();

        emailInputLayout.setError(null);
        passwordInputLayout.setError(null);
        passwordConfirmInputLayout.setError(null);

        if (email.isEmpty()) {
            emailInputLayout.setError("ایمیل نمی‌تواند خالی باشد");
            emailInput.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.setError("فرمت ایمیل نامعتبر است");
            emailInput.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            passwordInputLayout.setError("رمز عبور نمی‌تواند خالی باشد");
            passwordInput.requestFocus();
            return;
        }

        if (password.length() < 6) {
            passwordInputLayout.setError("رمز عبور باید حداقل ۶ کاراکتر باشد");
            passwordInput.requestFocus();
            return;
        }

        if (!password.equals(passwordConfirm)) {
            passwordConfirmInputLayout.setError("رمز عبورها مطابقت ندارند");
            passwordConfirmInput.requestFocus();
            return;
        }

        registerBtn.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    registerBtn.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(RegisterActivity.this, "ثبت نام با موفقیت انجام شد. لطفاً وارد شوید.", Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, "ثبت نام ناموفق: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}