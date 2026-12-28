package com.example.campusfind;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Protect dashboard from non-admin accounts.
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
    }

    // LOAD DASHBOARD STATISTICS

    private void loadDashboardStatistics() {

        // Registered students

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

        // Reports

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

        // Claims

        SharedPreferences claimPrefs =
                getSharedPreferences(
                        "CampusFindClaims",
                        MODE_PRIVATE
                );

        int pendingClaims = 0;

        try {

            JSONArray claims = new JSONArray(
                    claimPrefs.getString("claims", "[]")
            );

            for (int i = 0; i < claims.length(); i++) {

                JSONObject claim = claims.optJSONObject(i);

                if (claim == null) {
                    continue;
                }

                String status = claim.optString(
                        "claimStatus",
                        claim.optString("status", "PENDING")
                );

                if ("PENDING".equalsIgnoreCase(status)) {
                    pendingClaims++;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Found responses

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

        // Display statistics

        tvTotalStudents.setText(String.valueOf(totalStudents));
        tvTotalReports.setText(String.valueOf(totalReports));
        tvPendingReports.setText(String.valueOf(pendingReports));
        tvPendingClaims.setText(String.valueOf(pendingClaims));
        tvFoundResponses.setText(String.valueOf(totalResponses));
    }

    // BUTTON LISTENERS

    private void setupClickListeners() {

        // MANAGE REPORTS

        btnManageReports.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    AdminReportsActivity.class
            );

            startActivity(intent);
        });

        // MANAGE CLAIMS - NEXT IMPLEMENTATION

        btnManageClaims.setOnClickListener(v ->
                showComingSoon("Manage Claims")
        );

        // FOUND RESPONSES - NEXT IMPLEMENTATION

        btnFoundResponses.setOnClickListener(v ->
                showComingSoon("Found Responses")
        );

        // MANAGE STUDENTS - NEXT IMPLEMENTATION

        btnManageStudents.setOnClickListener(v ->
                showComingSoon("Manage Students")
        );

        // LOGOUT

        btnLogout.setOnClickListener(v -> {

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
        });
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

    // TEMPORARY PLACEHOLDER FOR OTHER SECTIONS

    private void showComingSoon(String section) {

        Toast.makeText(
                this,
                section + " section will be implemented next.",
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (tvTotalReports != null) {
            loadDashboardStatistics();
        }
    }
}
