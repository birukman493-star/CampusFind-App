package com.example.campusfind;

import android.content.Intent;
import android.os.Bundle;

import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

public class HomeActivity extends AppCompatActivity {

    private TextInputEditText etHomeSearch;

    private MaterialButton btnReportLost;
    private MaterialButton btnReportFound;

    private TextView tvViewAll;

    private BottomNavigationView bottomNavigation;
    private FloatingActionButton btnNavReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initializeViews();
        setupClickListeners();
        setupBottomNavigation();
        setupReportButton();
    }

    // Initialize all Home screen views
    private void initializeViews() {

        etHomeSearch = findViewById(R.id.et_home_search);

        btnReportLost = findViewById(R.id.btn_report_lost);
        btnReportFound = findViewById(R.id.btn_report_found);

        tvViewAll = findViewById(R.id.tv_view_all);

        bottomNavigation = findViewById(R.id.bottom_navigation);
        btnNavReport = findViewById(R.id.btn_nav_report);
    }

    // Home screen click listeners
    private void setupClickListeners() {

        // Report a lost item
        btnReportLost.setOnClickListener(v -> openReport("Lost"));

        // Report a found item
        btnReportFound.setOnClickListener(v -> openReport("Found"));

        // Open Browse screen
        tvViewAll.setOnClickListener(v -> {
            startActivity(new Intent(
                    HomeActivity.this,
                    BrowseActivity.class
            ));
        });
    }

    // Bottom navigation
    private void setupBottomNavigation() {

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            // Ignore the empty center navigation slot
            if (itemId == R.id.nav_placeholder) {
                return false;
            }

            // Home
            if (itemId == R.id.nav_home) {
                return true;
            }

            // Browse
            else if (itemId == R.id.nav_browse) {

                startActivity(new Intent(
                        HomeActivity.this,
                        BrowseActivity.class
                ));

                return true;
            }

            // My Reports
            else if (itemId == R.id.nav_my_reports) {

                startActivity(new Intent(
                        HomeActivity.this,
                        MyReportsActivity.class
                ));

                return true;
            }

            // Profile
            else if (itemId == R.id.nav_profile) {

                startActivity(new Intent(
                        HomeActivity.this,
                        ProfileActivity.class
                ));

                return true;
            }

            return false;
        });

        // Select Home by default
        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }

    // Center + button
    private void setupReportButton() {

        btnNavReport.setOnClickListener(v -> showReportOptions());
    }

    // Display Lost / Found options
    private void showReportOptions() {

        String[] options = {
                "I Lost an Item",
                "I Found an Item"
        };

        new AlertDialog.Builder(this)
                .setTitle("Create a Report")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        openReport("Lost");
                    } else if (which == 1) {
                        openReport("Found");
                    }

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Open Report Item screen
    private void openReport(String reportType) {

        Intent intent = new Intent(
                HomeActivity.this,
                ReportItemActivity.class
        );

        intent.putExtra("report_type", reportType);

        startActivity(intent);
    }
}
