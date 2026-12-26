package com.example.campusfind;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvProfilePhone;
    private TextView tvProfileRole;
    private TextView tvProfileAvatar;

    private TextView tvEmailDetail;
    private TextView tvPhoneDetail;

    private TextView tvTotalReports;
    private TextView tvActiveReports;
    private TextView tvTotalClaims;

    private MaterialButton btnMyReports;
    private MaterialButton btnEditProfile;
    private MaterialButton btnLogout;

    private BottomNavigationView bottomNavigation;
    private FloatingActionButton btnNavReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initializeViews();
        setupClickListeners();
        setupBottomNavigation();
        setupReportButton();
    }

    private void initializeViews() {

        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileEmail = findViewById(R.id.tv_profile_email);
        tvProfilePhone = findViewById(R.id.tv_profile_phone);
        tvProfileRole = findViewById(R.id.tv_profile_role);
        tvProfileAvatar = findViewById(R.id.tv_profile_avatar);

        tvEmailDetail = findViewById(R.id.tv_profile_email_detail);
        tvPhoneDetail = findViewById(R.id.tv_profile_phone_detail);

        tvTotalReports = findViewById(R.id.tv_total_reports);
        tvActiveReports = findViewById(R.id.tv_active_reports);
        tvTotalClaims = findViewById(R.id.tv_total_claims);

        btnMyReports = findViewById(R.id.btn_profile_my_reports);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        btnLogout = findViewById(R.id.btn_logout);

        bottomNavigation = findViewById(R.id.bottom_navigation);
        btnNavReport = findViewById(R.id.btn_nav_report);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfile();
        loadProfileStatistics();
    }

    private void loadUserProfile() {

        JSONObject user = UserStorage.getCurrentUser(this);

        if (user == null) {

            Toast.makeText(
                    this,
                    "Please log in again.",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(this, LoginActivity.class);

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }

        String fullName = user.optString("fullName", "User").trim();

        if (fullName.isEmpty()) {
            fullName = "User";
        }

        String email = user.optString("email", "Not provided");
        String phone = user.optString("phone", "").trim();
        String role = user.optString("role", "USER");

        // Profile banner information
        tvProfileName.setText(fullName);
        tvProfileEmail.setText(email);

        tvProfilePhone.setText(
                phone.isEmpty() ? "Not provided" : phone
        );

        tvProfileRole.setText(role.toUpperCase());
        tvProfileAvatar.setText(getInitials(fullName));

        // Personal Information card
        tvEmailDetail.setText(email);

        tvPhoneDetail.setText(
                phone.isEmpty() ? "Not provided" : phone
        );
    }

    private String getInitials(String fullName) {

        if (fullName == null || fullName.trim().isEmpty()) {
            return "U";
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

    private void loadProfileStatistics() {

        JSONArray reports = ReportStorage.getReports(this);
        JSONArray claims = ClaimStorage.getClaims(this);

        int totalReports = reports.length();
        int activeReports = 0;

        for (int i = 0; i < reports.length(); i++) {

            JSONObject report = reports.optJSONObject(i);

            if (report == null) {
                continue;
            }

            String status = report.optString(
                    "reportStatus",
                    ""
            );

            if (status.equalsIgnoreCase("ACTIVE") ||
                    status.equalsIgnoreCase("PENDING")) {

                activeReports++;
            }
        }

        tvTotalReports.setText(String.valueOf(totalReports));
        tvActiveReports.setText(String.valueOf(activeReports));
        tvTotalClaims.setText(String.valueOf(claims.length()));
    }

    private void setupClickListeners() {

        btnMyReports.setOnClickListener(v -> {

            startActivity(new Intent(
                    ProfileActivity.this,
                    MyReportsActivity.class
            ));
        });

        btnEditProfile.setOnClickListener(v -> {

            startActivity(new Intent(
                    ProfileActivity.this,
                    EditProfileActivity.class
            ));
        });

        btnLogout.setOnClickListener(v -> {

            UserStorage.logout(this);

            Toast.makeText(
                    this,
                    "Logged out successfully.",
                    Toast.LENGTH_SHORT
            ).show();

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

    private void setupBottomNavigation() {

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_placeholder) {
                return false;
            }

            if (itemId == R.id.nav_home) {
                openPage(HomeActivity.class);
                return true;

            } else if (itemId == R.id.nav_browse) {
                openPage(BrowseActivity.class);
                return true;

            } else if (itemId == R.id.nav_my_reports) {
                openPage(MyReportsActivity.class);
                return true;

            } else if (itemId == R.id.nav_profile) {
                return true;
            }

            return false;
        });

        bottomNavigation.setSelectedItemId(R.id.nav_profile);
    }

    private void openPage(Class<?> activityClass) {

        Intent intent = new Intent(this, activityClass);
        startActivity(intent);
        finish();
    }

    private void setupReportButton() {

        btnNavReport.setOnClickListener(v -> showReportOptions());
    }

    private void showReportOptions() {

        Dialog dialog = new Dialog(this);

        dialog.setContentView(R.layout.dialog_create_report);
        dialog.setCancelable(true);

        LinearLayout btnLost =
                dialog.findViewById(R.id.option_lost);

        LinearLayout btnFound =
                dialog.findViewById(R.id.option_found);

        TextView btnCancel =
                dialog.findViewById(R.id.btn_cancel_report);

        btnLost.setOnClickListener(v -> {
            dialog.dismiss();
            openReport("Lost");
        });

        btnFound.setOnClickListener(v -> {
            dialog.dismiss();
            openReport("Found");
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            int width = (int) (
                    getResources().getDisplayMetrics().widthPixels * 0.90
            );

            dialog.getWindow().setLayout(
                    width,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    private void openReport(String reportType) {

        Intent intent = new Intent(
                ProfileActivity.this,
                ReportItemActivity.class
        );

        intent.putExtra("report_type", reportType);
        startActivity(intent);
    }
}
