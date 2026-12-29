package com.example.campusfind;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvAdminName;

    private TextView tvTotalStudents;
    private TextView tvTotalReports;
    private TextView tvPendingReports;
    private TextView tvPendingClaims;
    private TextView tvFoundResponses;

    private MaterialButton btnManageReports;
    private MaterialButton btnManageClaims;
    private MaterialButton btnFoundResponses;
    private MaterialButton btnManageStudents;
    private MaterialButton btnLogout;

    // Bottom navigation
    private LinearLayout navDashboard;
    private LinearLayout navReports;
    private LinearLayout navStudents;
    private LinearLayout navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser == null ||
                !"ADMIN".equalsIgnoreCase(
                        currentUser.optString("role", "USER"))) {
            redirectToLogin();
            return;
        }

        initializeViews();

        tvAdminName.setText(
                "Welcome back,\n" +
                        currentUser.optString(
                                "fullName", "Administrator"
                        ) + "!"
        );

        loadDashboardStatistics();
        setupClickListeners();
        setupAdminNavigation();
    }

    // INITIALIZE VIEWS

    private void initializeViews() {

        tvAdminName = findViewById(R.id.tv_admin_name);

        tvTotalStudents = findViewById(R.id.tv_total_students);
        tvTotalReports = findViewById(R.id.tv_total_reports);
        tvPendingReports = findViewById(R.id.tv_pending_reports);
        tvPendingClaims = findViewById(R.id.tv_pending_claims);
        tvFoundResponses = findViewById(R.id.tv_found_responses);

        btnManageReports = findViewById(R.id.btn_manage_reports);
        btnManageClaims = findViewById(R.id.btn_manage_claims);
        btnFoundResponses = findViewById(R.id.btn_found_responses);
        btnManageStudents = findViewById(R.id.btn_manage_students);
        btnLogout = findViewById(R.id.btn_admin_logout);

        // Navigation views
        navDashboard = findViewById(R.id.nav_admin_dashboard);
        navReports = findViewById(R.id.nav_admin_reports);
        navStudents = findViewById(R.id.nav_admin_students);
        navProfile = findViewById(R.id.nav_admin_profile);
    }

    // LOAD DASHBOARD STATISTICS

    private void loadDashboardStatistics() {

        SharedPreferences userPrefs =
                getSharedPreferences(
                        "CampusFindUsers",
                        MODE_PRIVATE
                );

        int totalStudents = 0;

        try {

            JSONArray users = new JSONArray(
                    userPrefs.getString("users", "[]")
            );

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user != null &&
                        "USER".equalsIgnoreCase(
                                user.optString("role", "USER"))) {
                    totalStudents++;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        JSONArray reports = ReportStorage.getReports(this);

        int totalReports = reports.length();
        int pendingReports = 0;

        for (int i = 0; i < reports.length(); i++) {

            JSONObject report = reports.optJSONObject(i);

            if (report != null &&
                    "PENDING".equalsIgnoreCase(
                            report.optString("reportStatus", ""))) {
                pendingReports++;
            }
        }

        JSONArray pendingAdminClaims =
                ClaimStorage.getClaimsPendingAdminReview(this);

        int pendingClaims = pendingAdminClaims.length();

        SharedPreferences responsePrefs =
                getSharedPreferences(
                        "CampusFindResponses",
                        MODE_PRIVATE
                );

        int totalResponses = 0;

        try {

            JSONArray responses = new JSONArray(
                    responsePrefs.getString("responses", "[]")
            );

            totalResponses = responses.length();

        } catch (Exception e) {
            e.printStackTrace();
        }

        tvTotalStudents.setText(String.valueOf(totalStudents));
        tvTotalReports.setText(String.valueOf(totalReports));
        tvPendingReports.setText(String.valueOf(pendingReports));
        tvPendingClaims.setText(String.valueOf(pendingClaims));
        tvFoundResponses.setText(String.valueOf(totalResponses));
    }

    // MANAGEMENT BUTTON LISTENERS

    private void setupClickListeners() {

        btnManageReports.setOnClickListener(v ->
                openPage(AdminReportsActivity.class)
        );

        btnManageClaims.setOnClickListener(v ->
                openPage(AdminClaimsActivity.class)
        );

        btnFoundResponses.setOnClickListener(v ->
                openPage(AdminFoundResponsesActivity.class)
        );

        btnManageStudents.setOnClickListener(v ->
                openPage(AdminManageStudentsActivity.class)
        );

        btnLogout.setOnClickListener(v -> logout());
    }

    // BOTTOM NAVIGATION

    private void setupAdminNavigation() {

        // Dashboard
        if (navDashboard != null) {
            navDashboard.setOnClickListener(v -> {
                // Already on Dashboard.
            });
        }

        // Reports
        if (navReports != null) {
            navReports.setOnClickListener(v ->
                    openPage(AdminReportsActivity.class)
            );
        }

        // Students
        if (navStudents != null) {
            navStudents.setOnClickListener(v ->
                    openPage(AdminManageStudentsActivity.class)
            );
        }

        // Profile
        if (navProfile != null) {
            navProfile.setOnClickListener(v ->
                    openPage(AdminProfileActivity.class)
            );
        }
    }

    // OPEN PAGE

    private void openPage(Class<?> activityClass) {

        if (activityClass == AdminDashboardActivity.class) {
            return;
        }

        Intent intent = new Intent(this, activityClass);
        startActivity(intent);
        finish();
    }

    // LOGOUT

    private void logout() {

        UserStorage.logout(this);

        Intent intent = new Intent(
                AdminDashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    // REDIRECT TO LOGIN

    private void redirectToLogin() {

        UserStorage.logout(this);

        Toast.makeText(
                this,
                "Administrator access required.",
                Toast.LENGTH_LONG
        ).show();

        Intent intent = new Intent(
                AdminDashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (tvTotalReports != null) {
            loadDashboardStatistics();
        }
    }
}
