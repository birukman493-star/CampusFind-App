package com.example.campusfind;

import android.os.Bundle;
import android.util.Patterns;
import android.content.Intent;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegistrationActivity extends AppCompatActivity {

    private TextInputLayout tilFullName;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirmPassword;

    private TextInputEditText etFullName;
    private TextInputEditText etEmail;
    private TextInputEditText etPhone;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmPassword;

    private MaterialButton btnRegister;
    private MaterialButton btnHaveAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        initializeViews();

        btnRegister.setOnClickListener(v -> validateRegistration());

        btnHaveAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    RegistrationActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
            finish();
        });
    }

    private void initializeViews() {

        tilFullName = findViewById(R.id.til_full_name);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);

        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        btnRegister = findViewById(R.id.btn_register);
        btnHaveAccount = findViewById(R.id.btn_have_account);
    }

    private void validateRegistration() {

        tilFullName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        String fullName = getText(etFullName);
        String email = getText(etEmail);
        String phone = getText(etPhone);
        String password = getText(etPassword);
        String confirmPassword = getText(etConfirmPassword);

        boolean isValid = true;

        if (fullName.isEmpty()) {
            tilFullName.setError("Full name is required.");
            isValid = false;
        }

        if (email.isEmpty()) {
            tilEmail.setError("Email address is required.");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address.");
            isValid = false;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Password is required.");
            isValid = false;
        } else if (password.length() < 8) {
            tilPassword.setError(
                    "Password must contain at least 8 characters."
            );
            isValid = false;
        }

        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.setError(
                    "Please confirm your password."
            );
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match.");
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        // Save the new user account
        boolean registered = UserStorage.registerUser(
                RegistrationActivity.this,
                fullName,
                email,
                phone,
                password
        );

        if (registered) {

            Toast.makeText(
                    RegistrationActivity.this,
                    "Registration successful. Please log in.",
                    Toast.LENGTH_LONG
            ).show();

            Intent intent = new Intent(
                    RegistrationActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();

        } else {

            Toast.makeText(
                    RegistrationActivity.this,
                    "Registration failed. This email may already exist.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private String getText(TextInputEditText editText) {

        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}
