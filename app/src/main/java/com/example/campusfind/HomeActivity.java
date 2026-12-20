package com.example.campusfind;

import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class HomeActivity extends AppCompatActivity {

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

    private void initializeViews() {

        etHomeSearch = findViewById(R.id.et_home_search);

        btnReportLost = findViewById(R.id.btn_report_lost);
        btnReportFound = findViewById(R.id.btn_report_found);

        tvViewAll = findViewById(R.id.tv_view_all);

        bottomNavigation = findViewById(R.id.bottom_navigation);
    }

    private void setupClickListeners() {

        btnReportLost.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HomeActivity.this,
                    ReportItemActivity.class
            );

            intent.putExtra("report_type", "Lost");
            startActivity(intent);
        });

        btnReportFound.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HomeActivity.this,
                    ReportItemActivity.class
            );

            intent.putExtra("report_type", "Found");
            startActivity(intent);
        });

        tvViewAll.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HomeActivity.this,
                    BrowseActivity.class
            );

            startActivity(intent);
        });
    }

    private void setupBottomNavigation() {

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                return true;

            } else if (itemId == R.id.nav_browse) {
                startActivity(new Intent(
                        HomeActivity.this,
                        BrowseActivity.class
                ));
                return true;

            } else if (itemId == R.id.nav_my_reports) {
                startActivity(new Intent(
                        HomeActivity.this,
                        MyReportsActivity.class
                ));
                return true;

            } else if (itemId == R.id.nav_profile) {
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
}
