package com.example.campusfind;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

public class AdminProfileActivity extends AppCompatActivity {

    private TextView tvAdminName;
    private TextView tvAdminEmail;
    private TextView tvAdminPhone;
    private TextView tvAdminAvatar;
    private TextView tvAdminEmailDetail;
    private TextView tvAdminPhoneDetail;

    private MaterialButton btnEditProfile;
    private MaterialButton btnAbout;
    private MaterialButton btnLogout;

    private LinearLayout navDashboard;
    private LinearLayout navReports;
    private LinearLayout navStudents;
    private LinearLayout navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        initializeViews();

        if (!checkAdminAccess()) {
            return;
        }

        setupClickListeners();
        setupAdminNavigation();
    }

    private void initializeViews() {

        tvAdminName = findViewById(R.id.tv_admin_profile_name);
        tvAdminEmail = findViewById(R.id.tv_admin_profile_email);
        tvAdminPhone = findViewById(R.id.tv_admin_profile_phone);
        tvAdminAvatar = findViewById(R.id.tv_admin_profile_avatar);

        tvAdminEmailDetail = findViewById(R.id.tv_admin_email_detail);
        tvAdminPhoneDetail = findViewById(R.id.tv_admin_phone_detail);

        btnEditProfile = findViewById(R.id.btn_admin_edit_profile);
        btnAbout = findViewById(R.id.btn_admin_about);
        btnLogout = findViewById(R.id.btn_admin_profile_logout);

        navDashboard = findViewById(R.id.nav_admin_dashboard);
        navReports = findViewById(R.id.nav_admin_reports);
        navStudents = findViewById(R.id.nav_admin_students);
        navProfile = findViewById(R.id.nav_admin_profile);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (tvAdminName != null && checkAdminAccess()) {
            loadAdminProfile();
        }
    }

    private boolean checkAdminAccess() {

        JSONObject user = UserStorage.getCurrentUser(this);

        if (user == null ||
                !user.optString("role", "").equalsIgnoreCase("ADMIN")) {

            Toast.makeText(
                    this,
                    "Administrator access required.",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return false;
        }

        return true;
    }

    private void loadAdminProfile() {

        JSONObject user = UserStorage.getCurrentUser(this);

        if (user == null) {
            return;
        }

        String fullName = user.optString("fullName", "Administrator").trim();

        if (fullName.isEmpty()) {
            fullName = "Administrator";
        }

        String email = user.optString("email", "Not provided");
        String phone = user.optString("phone", "").trim();

        tvAdminName.setText(fullName);
        tvAdminEmail.setText(email);

        String displayPhone = phone.isEmpty()
                ? "Not provided"
                : phone;

        tvAdminPhone.setText(displayPhone);
        tvAdminEmailDetail.setText(email);
        tvAdminPhoneDetail.setText(displayPhone);
        tvAdminAvatar.setText(getInitials(fullName));
    }

    private String getInitials(String fullName) {

        if (fullName == null || fullName.trim().isEmpty()) {
            return "AD";
        }

        String[] parts = fullName.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        return (
                parts[0].substring(0, 1) +
                        parts[parts.length - 1].substring(0, 1)
        ).toUpperCase();
    }

    private void setupClickListeners() {

        btnEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(
                    AdminProfileActivity.this,
                    EditProfileActivity.class
            ));
        });

        btnAbout.setOnClickListener(v -> showAboutDialog());

        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void showAboutDialog() {

        new AlertDialog.Builder(this)
                .setTitle("About CampusFind")
                .setMessage(
                        "CampusFind helps students report lost and found " +
                                "items and reconnect owners with their belongings."
                )
                .setPositiveButton("OK", null)
                .show();
    }

    private void confirmLogout() {

        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Logout", (dialog, which) -> logout())
                .show();
    }

    private void logout() {

        UserStorage.logout(this);

        Toast.makeText(
                this,
                "Logged out successfully.",
                Toast.LENGTH_SHORT
        ).show();

        Intent intent = new Intent(this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void setupAdminNavigation() {

        navDashboard.setOnClickListener(v ->
                openPage(AdminDashboardActivity.class)
        );

        navReports.setOnClickListener(v ->
                openPage(AdminReportsActivity.class)
        );

        navStudents.setOnClickListener(v ->
                openPage(AdminManageStudentsActivity.class)
        );

        navProfile.setOnClickListener(v -> {
            // Already on Admin Profile.
        });
    }

    private void openPage(Class<?> activityClass) {

        if (activityClass == AdminProfileActivity.class) {
            return;
        }

        Intent intent = new Intent(this, activityClass);
        startActivity(intent);
        finish();
    }
}
