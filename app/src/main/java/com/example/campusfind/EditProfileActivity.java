package com.example.campusfind;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etFullName;
    private TextInputEditText etEmail;
    private TextInputEditText etPhone;

    private MaterialButton btnSaveProfile;
    private MaterialButton btnCancelEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        initializeViews();
        loadUserInformation();
        setupClickListeners();
    }

    private void initializeViews() {
        etFullName = findViewById(R.id.et_edit_full_name);
        etEmail = findViewById(R.id.et_edit_email);
        etPhone = findViewById(R.id.et_edit_phone);

        btnSaveProfile = findViewById(R.id.btn_save_profile);
        btnCancelEdit = findViewById(R.id.btn_cancel_edit);
    }

    private void loadUserInformation() {
        JSONObject user = UserStorage.getCurrentUser(this);

        if (user == null) {
            Toast.makeText(this,
                    "Unable to load profile information.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etFullName.setText(user.optString("fullName", ""));
        etEmail.setText(user.optString("email", ""));
        etPhone.setText(user.optString("phone", ""));
    }

    private void setupClickListeners() {

        btnSaveProfile.setOnClickListener(v -> saveProfile());

        btnCancelEdit.setOnClickListener(v -> finish());
    }

    private void saveProfile() {

        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (fullName.isEmpty()) {
            etFullName.setError("Enter your full name");
            etFullName.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError("Enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        boolean updated = UserStorage.updateCurrentUser(
                this, fullName, email, phone
        );

        if (updated) {
            Toast.makeText(this,
                    "Profile updated successfully!",
                    Toast.LENGTH_SHORT).show();

            setResult(RESULT_OK);
            finish();

        } else {
            Toast.makeText(this,
                    "Update failed. The email may already be registered.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
