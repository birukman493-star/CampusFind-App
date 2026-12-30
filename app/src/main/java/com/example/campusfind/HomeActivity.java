package com.example.campusfind;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private TextInputEditText etHomeSearch;

    private TextView tvViewAll;

    private TextView tvHomeTotalReports;
    private TextView tvHomeActiveLost;
    private TextView tvHomeApprovedFound;

    private MaterialCardView tvHomeEmpty;

    private LinearLayout layoutRecentReports;

    private BottomNavigationView bottomNavigation;
    private FloatingActionButton btnNavReport;

    private final ArrayList<JSONObject> visibleReports =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initializeViews();
        setupClickListeners();
        setupBottomNavigation();
        setupReportButton();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateWelcomeHeader();
        loadHomeReports();
    }

    private void updateWelcomeHeader() {
        JSONObject user = UserStorage.getCurrentUser(this);
        String fullName = user != null ? user.optString("fullName", "").trim() : "";
        String resolvedUserId = user != null ? user.optString("userId", "") : "";
        if (resolvedUserId.isEmpty()) {
            android.content.SharedPreferences prefs = getSharedPreferences("CampusFindSession", android.content.Context.MODE_PRIVATE);
            resolvedUserId = prefs.getString("currentUserId", "");
        }
        if (!fullName.isEmpty()) {
            TextView tvWelcome = findViewById(R.id.tv_home_welcome_name);
            if (tvWelcome != null) {
                tvWelcome.setText("Welcome Back,\n" + fullName + "!");
            }
        }

        TextView tvBadge = findViewById(R.id.tv_notification_badge);
        if (tvBadge != null) {
            int unreadCount = NotificationStorage.getUnreadCount(this, resolvedUserId);
            if (unreadCount > 0) {
                tvBadge.setText(String.valueOf(unreadCount));
                tvBadge.setVisibility(View.VISIBLE);
            } else {
                tvBadge.setVisibility(View.GONE);
            }
        }
    }

    // INITIALIZE VIEWS

    private void initializeViews() {

        etHomeSearch = findViewById(R.id.et_home_search);

        tvViewAll = findViewById(R.id.tv_view_all);

        layoutRecentReports =
                findViewById(R.id.layout_recent_reports);

        tvHomeEmpty = findViewById(R.id.tv_home_empty);

        tvHomeTotalReports =
                findViewById(R.id.tv_home_total_reports);

        tvHomeActiveLost =
                findViewById(R.id.tv_home_active_lost);

        tvHomeApprovedFound =
                findViewById(R.id.tv_home_approved_found);

        bottomNavigation =
                findViewById(R.id.bottom_navigation);

        btnNavReport =
                findViewById(R.id.btn_nav_report);
    }

    // CLICK LISTENERS

    private void setupClickListeners() {

        View cardLost = findViewById(R.id.card_report_lost);
        if (cardLost != null) {
            cardLost.setOnClickListener(v -> openReport("Lost"));
        }

        View cardFound = findViewById(R.id.card_report_found);
        if (cardFound != null) {
            cardFound.setOnClickListener(v -> openReport("Found"));
        }

        View cardBrowse = findViewById(R.id.card_browse_items);
        if (cardBrowse != null) {
            cardBrowse.setOnClickListener(v -> openBrowse());
        }

        View cardMyReports = findViewById(R.id.card_my_reports);
        if (cardMyReports != null) {
            cardMyReports.setOnClickListener(v -> {
                startActivity(new Intent(HomeActivity.this, MyReportsActivity.class));
                overridePendingTransition(0, 0);
            });
        }

        tvViewAll.setOnClickListener(v ->
                openBrowse()
        );

        etHomeSearch.setOnClickListener(v ->
                openBrowse()
        );

        View notifIcon = findViewById(R.id.layout_home_notifications);
        if (notifIcon != null) {
            notifIcon.setOnClickListener(v -> {
                startActivity(new Intent(HomeActivity.this, NotificationsActivity.class));
                overridePendingTransition(0, 0);
            });
        }

        View msgCard = findViewById(R.id.card_home_messages);
        if (msgCard != null) {
            msgCard.setOnClickListener(v -> {
                startActivity(new Intent(HomeActivity.this, MessagesActivity.class));
                overridePendingTransition(0, 0);
            });
        }
    }

    // BOTTOM NAVIGATION

    private void setupBottomNavigation() {

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_placeholder) {
                return false;
            }

            if (itemId == R.id.nav_home) {

                return true;

            } else if (itemId == R.id.nav_browse) {

                openBrowse();
                return true;

            } else if (itemId == R.id.nav_my_reports) {

                startActivity(new Intent(
                        HomeActivity.this,
                        MyReportsActivity.class
                ));
                overridePendingTransition(0, 0);

                return true;

            } else if (itemId == R.id.nav_profile) {

                startActivity(new Intent(
                        HomeActivity.this,
                        ProfileActivity.class
                ));
                overridePendingTransition(0, 0);

                return true;
            }

            return false;
        });

        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }

    private void openBrowse() {

        startActivity(new Intent(
                HomeActivity.this,
                BrowseActivity.class
        ));
        overridePendingTransition(0, 0);
    }

    // REPORT BUTTON

    private void setupReportButton() {

        btnNavReport.setOnClickListener(v ->
                showReportOptions()
        );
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

        btnCancel.setOnClickListener(v ->
                dialog.dismiss()
        );

        dialog.show();

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            int width = (int) (
                    getResources().getDisplayMetrics().widthPixels
                            * 0.90
            );

            dialog.getWindow().setLayout(
                    width,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    private void openReport(String reportType) {

        Intent intent = new Intent(
                HomeActivity.this,
                ReportItemActivity.class
        );

        intent.putExtra("report_type", reportType);

        startActivity(intent);
    }

    // LOAD APPROVED REPORTS FROM STORAGE

    private void loadHomeReports() {

        JSONArray reports = ReportStorage.getReports(this);

        visibleReports.clear();

        if (reports == null) {
            reports = new JSONArray();
        }

        int totalReports = 0;
        int approvedLostCount = 0;
        int approvedFoundCount = 0;

        for (int i = 0; i < reports.length(); i++) {

            JSONObject report = reports.optJSONObject(i);

            if (report == null) {
                continue;
            }

            String reportType = report.optString(
                    "reportType", ""
            ).trim();

            String status = report.optString(
                    "reportStatus", ""
            ).trim();

            // NEVER DISPLAY CLAIMED OR RESOLVED REPORTS ON HOME.

            if ("CLAIMED".equalsIgnoreCase(status)
                    || "RESOLVED".equalsIgnoreCase(status)) {
                continue;
            }

            // COUNT REPORTS THAT ARE NOT CLAIMED.

            totalReports++;

            boolean isApproved =
                    "APPROVED".equalsIgnoreCase(status);

            boolean isLost =
                    "Lost".equalsIgnoreCase(reportType);

            boolean isFound =
                    "Found".equalsIgnoreCase(reportType);

            // ONLY DISPLAY APPROVED REPORTS.

            if (!isApproved) {
                continue;
            }

            if (isLost) {

                approvedLostCount++;
                visibleReports.add(report);

            } else if (isFound) {

                approvedFoundCount++;
                visibleReports.add(report);
            }
        }

        // NEWEST APPROVED REPORTS FIRST.

        Collections.sort(
                visibleReports,
                (first, second) -> Long.compare(
                        second.optLong("submittedAt", 0),
                        first.optLong("submittedAt", 0)
                )
        );

        // UPDATE HOME STATISTICS.

        if (tvHomeTotalReports != null) {
            tvHomeTotalReports.setText(
                    String.valueOf(totalReports)
            );
        }

        if (tvHomeActiveLost != null) {
            tvHomeActiveLost.setText(
                    String.valueOf(approvedLostCount)
            );
        }

        if (tvHomeApprovedFound != null) {
            tvHomeApprovedFound.setText(
                    String.valueOf(approvedFoundCount)
            );
        }

        displayRecentReports();
    }

    // DISPLAY RECENT REPORTS

    private void displayRecentReports() {

        layoutRecentReports.removeAllViews();

        if (visibleReports.isEmpty()) {

            tvHomeEmpty.setVisibility(View.VISIBLE);
            return;
        }

        tvHomeEmpty.setVisibility(View.GONE);

        int displayCount = Math.min(
                3,
                visibleReports.size()
        );

        for (int i = 0; i < displayCount; i++) {

            JSONObject report = visibleReports.get(i);

            layoutRecentReports.addView(
                    createReportCard(report)
            );
        }
    }

    // CREATE REPORT CARD

    private MaterialCardView createReportCard(JSONObject report) {

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(104)
                );

        cardParams.setMargins(
                dp(20),
                dp(4),
                dp(20),
                dp(8)
        );

        card.setLayoutParams(cardParams);
        card.setRadius(dp(16));
        card.setCardElevation(dp(2));
        card.setCardBackgroundColor(Color.WHITE);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(Color.rgb(226, 232, 240));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout content = new LinearLayout(this);

        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.setPadding(dp(12), dp(10), dp(12), dp(10));

        // ITEM IMAGE (78dp x 78dp, 12dp radius)

        ImageView image = new ImageView(this);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        dp(78),
                        dp(78)
                );

        image.setLayoutParams(imageParams);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);

        image.setBackground(
                createRoundedBackground(
                        Color.rgb(238, 243, 251),
                        dp(12)
                )
        );

        image.setClipToOutline(true);

        loadReportImage(
                image,
                report.optString("photoPath", "")
        );

        content.addView(image);

        // ITEM DETAILS

        LinearLayout details = new LinearLayout(this);

        details.setOrientation(LinearLayout.VERTICAL);
        details.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1
                );

        detailsParams.setMargins(dp(12), 0, 0, 0);

        details.setLayoutParams(detailsParams);

        String itemName = report.optString(
                "itemName", "Unnamed item"
        );

        String location = report.optString(
                "itemLocation", "Location not provided"
        );

        String type = report.optString(
                "reportType", ""
        );

        // STATUS PILL BADGE

        TextView typeText = new TextView(this);
        typeText.setText(type.toUpperCase(Locale.ROOT));
        typeText.setTextSize(11);
        typeText.setTypeface(null, Typeface.BOLD);
        typeText.setTextColor(Color.WHITE);
        typeText.setGravity(Gravity.CENTER);
        typeText.setPadding(dp(10), dp(2), dp(10), dp(2));

        int badgeColor = "Found".equalsIgnoreCase(type)
                ? Color.rgb(15, 138, 95)  // Emerald Green
                : Color.rgb(29, 99, 220); // Royal Blue

        typeText.setBackground(createRoundedBackground(badgeColor, dp(12)));

        LinearLayout.LayoutParams typeParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(22)
                );
        typeParams.bottomMargin = dp(4);
        details.addView(typeText, typeParams);

        // ITEM NAME

        TextView name = new TextView(this);

        name.setText(itemName);
        name.setTextColor(Color.rgb(15, 23, 42));
        name.setTextSize(15);
        name.setTypeface(null, Typeface.BOLD);
        name.setMaxLines(1);
        name.setEllipsize(
                android.text.TextUtils.TruncateAt.END
        );

        details.addView(name);

        // LOCATION

        TextView locationText = new TextView(this);

        locationText.setText("📍  " + location);
        locationText.setTextColor(Color.rgb(100, 116, 139));
        locationText.setTextSize(12);
        locationText.setMaxLines(1);
        locationText.setEllipsize(
                android.text.TextUtils.TruncateAt.END
        );

        LinearLayout.LayoutParams locationParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        locationParams.topMargin = dp(4);

        details.addView(locationText, locationParams);

        content.addView(details);

        card.addView(content);

        card.setOnClickListener(v ->
                openItemDetails(report)
        );

        return card;
    }

    // LOAD REPORT PHOTO

    private void loadReportImage(
            ImageView image,
            String photoPath
    ) {

        image.setImageResource(
                R.drawable.ic_item_placeholder
        );

        if (photoPath == null || photoPath.trim().isEmpty()) {
            return;
        }

        try {

            File file = new File(photoPath);

            if (file.exists()) {

                Bitmap bitmap = BitmapFactory.decodeFile(
                        file.getAbsolutePath()
                );

                if (bitmap != null) {
                    image.setImageBitmap(bitmap);
                }
            }

        } catch (Exception e) {

            image.setImageResource(
                    R.drawable.ic_item_placeholder
            );
        }
    }

    // OPEN ITEM DETAILS

    private void openItemDetails(JSONObject report) {

        Intent intent = new Intent(
                HomeActivity.this,
                ItemDetailsActivity.class
        );

        intent.putExtra(
                "item_name",
                report.optString("itemName", "")
        );

        intent.putExtra(
                "item_category",
                report.optString("itemCategory", "")
        );

        intent.putExtra(
                "item_status",
                report.optString("reportType", "")
        );

        intent.putExtra(
                "report_status",
                report.optString("reportStatus", "")
        );

        intent.putExtra(
                "item_location",
                report.optString("itemLocation", "")
        );

        intent.putExtra(
                "item_date",
                report.optString("itemDate", "")
        );

        intent.putExtra(
                "item_description",
                report.optString(
                        "description",
                        report.optString("itemDescription", "")
                )
        );

        intent.putExtra(
                "report_id",
                report.optString("reportId", "")
        );

        intent.putExtra(
                "photo_path",
                report.optString("photoPath", "")
        );

        startActivity(intent);
    }

    // HELPER METHODS

    private GradientDrawable createRoundedBackground(
            int color,
            int radius
    ) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(radius);

        return drawable;
    }

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }
}
