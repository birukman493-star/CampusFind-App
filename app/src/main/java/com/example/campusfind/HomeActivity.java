package com.example.campusfind;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class HomeActivity extends AppCompatActivity {

    private ImageButton btnNotifications;
    private TextInputEditText etHomeSearch;

    private MaterialButton btnReportLost;
    private MaterialButton btnReportFound;

    private TextView tvViewAll;

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initializeViews();
        setupClickListeners();
        setupBottomNavigation();
    }

    // Initialize Views
    private void initializeViews() {

        btnNotifications = findViewById(R.id.btn_notifications);
        etHomeSearch = findViewById(R.id.et_home_search);

        btnReportLost = findViewById(R.id.btn_report_lost);
        btnReportFound = findViewById(R.id.btn_report_found);

        tvViewAll = findViewById(R.id.tv_view_all);

        bottomNavigation = findViewById(R.id.bottom_navigation);
    }

    // Button Click Listeners
    private void setupClickListeners() {

        // Notifications
        btnNotifications.setOnClickListener(v ->
                showMessage("Notifications coming next.")
        );

        // Open Report Item screen for LOST items
        btnReportLost.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    ReportItemActivity.class
            );

            intent.putExtra("report_type", "Lost");

            startActivity(intent);
        });

        // Open Report Item screen for FOUND items
        btnReportFound.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    ReportItemActivity.class
            );

            intent.putExtra("report_type", "Found");

            startActivity(intent);
        });

        // View all reported items
        tvViewAll.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    BrowseActivity.class
            );

            startActivity(intent);
        });
    }

    // Bottom Navigation
    private void setupBottomNavigation() {

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {

                return true;

            } else if (itemId == R.id.nav_browse) {

                Intent intent = new Intent(
                        HomeActivity.this,
                        BrowseActivity.class
                );

                startActivity(intent);
                return true;

            } else if (itemId == R.id.nav_my_reports) {

                Intent intent = new Intent(
                        HomeActivity.this,
                        MyReportsActivity.class
                );

                startActivity(intent);
                return true;

            } else if (itemId == R.id.nav_profile) {

                Intent intent = new Intent(
                        HomeActivity.this,
                        ProfileActivity.class
                );

                startActivity(intent);
                return true;
            }

            return false;
        });

        // Set Home as the default selected item
        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }

    // Display Messages
    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
