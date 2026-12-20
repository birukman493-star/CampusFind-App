package com.example.campusfind;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvProfilePhone;
    private TextView tvProfileRole;

    private MaterialButton btnMyReports;
    private MaterialButton btnEditProfile;
    private MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileEmail = findViewById(R.id.tv_profile_email);
        tvProfilePhone = findViewById(R.id.tv_profile_phone);
        tvProfileRole = findViewById(R.id.tv_profile_role);

        btnMyReports = findViewById(R.id.btn_profile_my_reports);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        btnLogout = findViewById(R.id.btn_logout);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void loadUserProfile() {

        JSONObject user = UserStorage.getCurrentUser(this);

        if (user == null) {
            Toast.makeText(this,
                    "Please log in again.",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }

        tvProfileName.setText(user.optString("fullName", "User"));
        tvProfileEmail.setText(user.optString("email", "Not provided"));
        tvProfilePhone.setText(
                user.optString("phone", "Not provided").isEmpty()
                        ? "Not provided"
                        : user.optString("phone")
        );
        tvProfileRole.setText(user.optString("role", "USER"));
    }

    private void setupClickListeners() {

        // Open My Reports
        btnMyReports.setOnClickListener(v -> {
            startActivity(new Intent(
                    ProfileActivity.this,
                    MyReportsActivity.class
            ));
        });

        // Open Edit Profile
        btnEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(
                    ProfileActivity.this,
                    EditProfileActivity.class
            ));
        });

        // Logout
        btnLogout.setOnClickListener(v -> {

            UserStorage.logout(this);

            Toast.makeText(this,
                    "Logged out successfully.",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(
                    ProfileActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }
}
