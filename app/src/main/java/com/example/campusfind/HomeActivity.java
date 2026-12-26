package com.example.campusfind;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.app.Dialog;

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

    // Initialize Home screen views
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

        btnReportLost.setOnClickListener(v -> openReport("Lost"));

        btnReportFound.setOnClickListener(v -> openReport("Found"));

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

            if (itemId == R.id.nav_placeholder) {
                return false;
            }

            if (itemId == R.id.nav_home) {
                return true;
            }

            else if (itemId == R.id.nav_browse) {

                startActivity(new Intent(
                        HomeActivity.this,
                        BrowseActivity.class
                ));

                return true;
            }

            else if (itemId == R.id.nav_my_reports) {

                startActivity(new Intent(
                        HomeActivity.this,
                        MyReportsActivity.class
                ));

                return true;
            }

            else if (itemId == R.id.nav_profile) {

                startActivity(new Intent(
                        HomeActivity.this,
                        ProfileActivity.class
                ));

                return true;
            }

            return false;
        });

        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }

    // Center + button
    private void setupReportButton() {

        btnNavReport.setOnClickListener(v -> showReportOptions());
    }

    // Custom Create a Report popup
    private void showReportOptions() {

        Dialog dialog = new Dialog(this);

        dialog.setContentView(R.layout.dialog_create_report);
        dialog.setCancelable(true);

        LinearLayout btnLost = dialog.findViewById(R.id.option_lost);
        LinearLayout btnFound = dialog.findViewById(R.id.option_found);

        TextView btnCancel = dialog.findViewById(R.id.btn_cancel_report);

        btnLost.setOnClickListener(v -> {
            dialog.dismiss();
            openReport("Lost");
        });

        btnFound.setOnClickListener(v -> {
            dialog.dismiss();
            openReport("Found");
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        dialog.show();

        if (dialog.getWindow() != null) {

            int width = (int) (
                    getResources().getDisplayMetrics().widthPixels * 0.90
            );

            dialog.getWindow().setLayout(
                    width,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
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
