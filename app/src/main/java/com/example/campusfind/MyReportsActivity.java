package com.example.campusfind;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MyReportsActivity extends AppCompatActivity {

    private TextView tvTotalReports;
    private TextView tvActiveReports;
    private TextView tvClaimsCount;
    private TextView tvNoReports;

    private LinearLayout llMyReports;

    private BottomNavigationView bottomNavigation;
    private FloatingActionButton btnNavReport;

    private ChipGroup chipGroupReportFilter;
    private Chip chipFilterAll;
    private Chip chipFilterLost;
    private Chip chipFilterFound;

    private String reportFilter = "All";

    // CAMPUSFIND COLORS

    private static final int NAVY = Color.rgb(18, 63, 122);
    private static final int NAVY_DARK = Color.rgb(16, 42, 70);
    private static final int BLUE = Color.rgb(21, 87, 184);
    private static final int LIGHT_BLUE = Color.rgb(234, 241, 255);
    private static final int BACKGROUND = Color.rgb(241, 245, 255);
    private static final int TEXT_PRIMARY = Color.rgb(23, 43, 77);
    private static final int TEXT_SECONDARY = Color.rgb(102, 117, 138);
    private static final int BORDER = Color.rgb(226, 232, 240);
    private static final int GREEN = Color.rgb(35, 134, 91);
    private static final int ORANGE = Color.rgb(217, 149, 37);
    private static final int RED = Color.rgb(214, 69, 69);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        initializeViews();
        setupFilters();
        setupBottomNavigation();
        setupReportButton();
        loadMyReports();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (llMyReports != null) {
            loadMyReports();
        }
    }

    // INITIALIZE VIEWS

    private void initializeViews() {

        tvTotalReports = findViewById(R.id.tv_total_reports);
        tvActiveReports = findViewById(R.id.tv_active_reports);
        tvClaimsCount = findViewById(R.id.tv_claims_count);
        tvNoReports = findViewById(R.id.tv_no_reports);

        llMyReports = findViewById(R.id.ll_my_reports);

        bottomNavigation = findViewById(R.id.bottom_navigation);
        btnNavReport = findViewById(R.id.btn_nav_report);

        chipGroupReportFilter =
                findViewById(R.id.chip_group_report_filter);

        chipFilterAll = findViewById(R.id.chip_filter_all);
        chipFilterLost = findViewById(R.id.chip_filter_lost);
        chipFilterFound = findViewById(R.id.chip_filter_found);

        styleSummaryCard(tvTotalReports, NAVY);
        styleSummaryCard(tvActiveReports, GREEN);
        styleSummaryCard(tvClaimsCount, NAVY);

        setupChipColors();
    }

    // SUMMARY NUMBERS

    private void styleSummaryCard(TextView textView, int color) {

        textView.setTextColor(color);
        textView.setTextSize(32);
        textView.setTypeface(null, Typeface.BOLD);
        textView.setGravity(Gravity.CENTER);
    }

    // FILTER CHIP COLORS AND SIZE

    private void setupChipColors() {

        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };

        int[] backgroundColors = new int[]{
                NAVY,
                Color.WHITE
        };

        int[] textColors = new int[]{
                Color.WHITE,
                NAVY
        };

        android.content.res.ColorStateList chipBackground =
                new android.content.res.ColorStateList(
                        states, backgroundColors
                );

        android.content.res.ColorStateList chipText =
                new android.content.res.ColorStateList(
                        states, textColors
                );

        Chip[] chips = {
                chipFilterAll,
                chipFilterLost,
                chipFilterFound
        };

        for (Chip chip : chips) {

            chip.setChipBackgroundColor(chipBackground);
            chip.setTextColor(chipText);

            chip.setChipStrokeWidth(dp(1));
            chip.setChipStrokeColor(
                    android.content.res.ColorStateList.valueOf(BORDER)
            );

            chip.setCheckedIconVisible(false);
            chip.setTextSize(12);
            chip.setTypeface(null, Typeface.BOLD);
            chip.setMinHeight(dp(44));
            chip.setEnsureMinTouchTargetSize(false);
        }

        chipFilterAll.setChecked(true);
    }

    // FILTERS

    private void setupFilters() {

        chipFilterAll.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                reportFilter = "All";
                loadMyReports();
            }
        });

        chipFilterLost.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                reportFilter = "Lost";
                loadMyReports();
            }
        });

        chipFilterFound.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                reportFilter = "Found";
                loadMyReports();
            }
        });
    }

    // BOTTOM NAVIGATION

    private void setupBottomNavigation() {

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_placeholder) {
                return false;
            }

            if (itemId == R.id.nav_home) {

                startActivity(new Intent(
                        MyReportsActivity.this,
                        HomeActivity.class
                ));
                overridePendingTransition(0, 0);

                finish();
                return true;

            } else if (itemId == R.id.nav_browse) {

                startActivity(new Intent(
                        MyReportsActivity.this,
                        BrowseActivity.class
                ));
                overridePendingTransition(0, 0);

                finish();
                return true;

            } else if (itemId == R.id.nav_my_reports) {

                return true;

            } else if (itemId == R.id.nav_profile) {

                startActivity(new Intent(
                        MyReportsActivity.this,
                        ProfileActivity.class
                ));
                overridePendingTransition(0, 0);

                finish();
                return true;
            }

            return false;
        });

        bottomNavigation.setSelectedItemId(R.id.nav_my_reports);
    }

    // CREATE REPORT BUTTON

    private void setupReportButton() {
        btnNavReport.setOnClickListener(v -> showReportOptions());
    }

    // REPORT OPTIONS DIALOG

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
                MyReportsActivity.this,
                ReportItemActivity.class
        );

        intent.putExtra("report_type", reportType);
        startActivity(intent);
    }

    // LOAD ONLY THE CURRENT USER'S DATA

    private void loadMyReports() {

        if (llMyReports == null) return;

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser == null) {

            llMyReports.removeAllViews();

            tvTotalReports.setText("0");
            tvActiveReports.setText("0");
            tvClaimsCount.setText("0");

            tvNoReports.setText(
                    "Please log in to view your reports."
            );

            tvNoReports.setVisibility(View.VISIBLE);
            llMyReports.addView(tvNoReports);

            return;
        }

        String currentUserId =
                currentUser.optString("userId", "").trim();

        if (currentUserId.isEmpty()) {

            llMyReports.removeAllViews();

            tvTotalReports.setText("0");
            tvActiveReports.setText("0");
            tvClaimsCount.setText("0");

            tvNoReports.setText(
                    "Unable to identify your account. Please log in again."
            );

            tvNoReports.setVisibility(View.VISIBLE);
            llMyReports.addView(tvNoReports);

            return;
        }

        JSONArray reports =
                ReportStorage.getReportsForCurrentUser(this);

        JSONArray claims =
                ClaimStorage.getClaimsForCurrentUser(this);

        // LOAD FOUND RESPONSES

        SharedPreferences preferences =
                getSharedPreferences(
                        "CampusFindResponses",
                        MODE_PRIVATE
                );

        String savedResponses =
                preferences.getString("responses", "[]");

        JSONArray responses;

        try {
            responses = new JSONArray(savedResponses);
        } catch (Exception e) {
            e.printStackTrace();
            responses = new JSONArray();
        }

        int totalReports = reports.length();
        int activeReports = 0;
        int displayedItems = 0;

        llMyReports.removeAllViews();
        llMyReports.addView(tvNoReports);

        boolean hasVisibleReports = false;

        // MY LOST AND FOUND REPORTS

        for (int i = 0; i < reports.length(); i++) {

            try {

                JSONObject report = reports.getJSONObject(i);

                String reportOwnerId =
                        report.optString("userId", "").trim();

                if (!currentUserId.equals(reportOwnerId)) {
                    continue;
                }

                String reportId = report.optString("reportId", "").trim();
                String itemName = report.optString("itemName");
                String category = report.optString("itemCategory");
                String type = report.optString("reportType");
                String location = report.optString("itemLocation");
                String date = report.optString("itemDate");

                String description =
                        report.optString("description", "");

                String photoPath =
                        report.optString("photoPath", "");

                String status = report.optString(
                        "reportStatus",
                        "PENDING"
                ).trim();

                if ("ACTIVE".equalsIgnoreCase(status)
                        || "PENDING".equalsIgnoreCase(status)) {
                    activeReports++;
                }

                // INCOMING CLAIMS FOR THIS USER'S FOUND REPORT

                JSONArray incomingClaims =
                        ClaimStorage.getClaimsForReport(this, reportId);

                if ("Found".equalsIgnoreCase(type)) {

                    for (int j = 0; j < incomingClaims.length(); j++) {

                        JSONObject incoming =
                                incomingClaims.optJSONObject(j);

                        if (incoming == null) {
                            continue;
                        }

                        String finderStatus =
                                incoming.optString("claimStatus", "Pending");

                        String claimantConfirmation =
                                incoming.optString(
                                        "claimantConfirmation",
                                        "Pending"
                                );

                        String adminDecision =
                                incoming.optString(
                                        "adminDecision",
                                        "Pending"
                                );

                        boolean finderPending =
                                "Pending".equalsIgnoreCase(finderStatus)
                                        || "PENDING_FINDER_REVIEW".equalsIgnoreCase(finderStatus);

                        boolean claimantPending =
                                ("Accepted".equalsIgnoreCase(finderStatus)
                                        || "ACCEPTED_BY_FINDER".equalsIgnoreCase(finderStatus))
                                        && "Pending".equalsIgnoreCase(
                                        claimantConfirmation
                                );

                        boolean adminPending =
                                ("Accepted".equalsIgnoreCase(finderStatus)
                                        || "ACCEPTED_BY_FINDER".equalsIgnoreCase(finderStatus))
                                        && "Confirmed".equalsIgnoreCase(
                                        claimantConfirmation
                                )
                                        && "Pending".equalsIgnoreCase(
                                        adminDecision
                                );

                        if (finderPending || claimantPending || adminPending) {
                            activeReports++;
                        }
                    }
                }

                boolean matchesFilter =
                        "All".equalsIgnoreCase(reportFilter)
                                || reportFilter.equalsIgnoreCase(type);

                if (!matchesFilter) continue;

                if (!hasVisibleReports) {
                    addSectionTitle("My Lost & Found Reports");
                    hasVisibleReports = true;
                }

                addReportCard(
                        reportId,
                        itemName,
                        category,
                        type,
                        location,
                        date,
                        status,
                        description,
                        photoPath
                );

                displayedItems++;

                // FOUND RESPONSES FOR THIS USER'S LOST REPORTS

                if ("Lost".equalsIgnoreCase(type)) {

                    int matchingResponses = 0;

                    for (int j = 0; j < responses.length(); j++) {

                        try {

                            JSONObject response =
                                    responses.getJSONObject(j);

                            // HIDE DELETED RESPONSES FROM STUDENTS.
                            // They remain stored for the admin Deleted filter.

                            if (response.optBoolean("isDeleted", false)) {
                                continue;
                            }

                            String responseReportId =
                                    response.optString("reportId", "").trim();

                            String responseOwnerId =
                                    response.optString("reportOwnerId", "").trim();

                            if (reportId.equals(responseReportId)
                                    && currentUserId.equals(responseOwnerId)) {

                                if (matchingResponses == 0) {
                                    addSectionTitle(
                                            "Found Responses for " + itemName
                                    );
                                }

                                String responseId =
                                        response.optString("responseId", "").trim();

                                String finderName =
                                        response.optString(
                                                "finderName",
                                                "Unknown finder"
                                        );

                                String finderEmail =
                                        response.optString(
                                                "finderEmail",
                                                ""
                                        );

                                String finderPhone =
                                        response.optString(
                                                "finderPhone",
                                                ""
                                        ).trim();

                                String finderId =
                                        response.optString(
                                                "finderId",
                                                ""
                                        ).trim();

                                if (finderPhone.isEmpty()
                                        && !finderId.isEmpty()) {

                                    finderPhone =
                                            getFinderPhoneFromUserStorage(
                                                    finderId
                                            );
                                }

                                String foundLocation =
                                        response.optString("foundLocation");

                                String foundDate =
                                        response.optString("foundDate");

                                String responseDescription =
                                        response.optString("description");

                                String responseStatus =
                                        response.optString(
                                                "status",
                                                "PENDING"
                                        ).trim();

                                long submittedAt =
                                        response.optLong("submittedAt");

                                addResponseCard(
                                        responseId,
                                        finderName,
                                        finderEmail,
                                        finderPhone,
                                        itemName,
                                        foundLocation,
                                        foundDate,
                                        responseDescription,
                                        responseStatus,
                                        submittedAt
                                );

                                matchingResponses++;
                                displayedItems++;
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    if (matchingResponses == 0) {
                        addInfoText(
                                "No one has reported finding this item yet."
                        );
                    }
                }

                // INCOMING OWNERSHIP CLAIMS FOR FOUND REPORTS

                if ("Found".equalsIgnoreCase(type)
                        && incomingClaims.length() > 0) {

                    int matchingClaims = 0;

                    for (int j = 0; j < incomingClaims.length(); j++) {

                        try {

                            JSONObject claim =
                                    incomingClaims.getJSONObject(j);

                            String claimReportId =
                                    claim.optString("reportId", "").trim();

                            if (!reportId.equals(claimReportId)) {
                                continue;
                            }

                            if (matchingClaims == 0) {
                                addSectionTitle(
                                        "Incoming Claims for " + itemName
                                );
                            }

                            String claimId =
                                    claim.optString("claimId", "").trim();

                            String claimDescription =
                                    claim.optString("description");

                            String uniqueDetails =
                                    claim.optString("uniqueDetails");

                            String imageUri =
                                    claim.optString("imageUri");

                            String claimStatus =
                                    claim.optString(
                                            "claimStatus",
                                            "Pending"
                                    ).trim();

                            String claimantConfirmation =
                                    claim.optString(
                                            "claimantConfirmation",
                                            "Pending"
                                    );

                            String adminDecision =
                                    claim.optString(
                                            "adminDecision",
                                            "Pending"
                                    );

                            long submittedAt =
                                    claim.optLong("submittedAt");

                            addIncomingClaimCard(
                                    itemName,
                                    claimId,
                                    claimDescription,
                                    uniqueDetails,
                                    imageUri,
                                    claimStatus,
                                    claimantConfirmation,
                                    adminDecision,
                                    submittedAt,
                                    claim
                            );

                            matchingClaims++;
                            displayedItems++;

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // MY OWNERSHIP CLAIMS

        if (claims.length() > 0
                && ("All".equalsIgnoreCase(reportFilter)
                || "Found".equalsIgnoreCase(reportFilter))) {

            boolean hasMyClaims = false;

            for (int i = 0; i < claims.length(); i++) {

                try {

                    JSONObject claim = claims.getJSONObject(i);

                    String claimantId =
                            claim.optString("claimantId", "").trim();

                    if (!currentUserId.equals(claimantId)) {
                        continue;
                    }

                    if (!hasMyClaims) {
                        addSectionTitle("My Ownership Claims");
                        hasMyClaims = true;
                    }

                    String claimId =
                            claim.optString("claimId", "").trim();

                    String itemName = claim.optString("itemName");
                    String category = claim.optString("itemCategory");
                    String location = claim.optString("itemLocation");

                    String claimDescription =
                            claim.optString("description");

                    String status = claim.optString(
                            "claimStatus",
                            "Pending"
                    ).trim();

                    String claimantConfirmation =
                            claim.optString(
                                    "claimantConfirmation",
                                    "Pending"
                            );

                    String adminDecision =
                            claim.optString(
                                    "adminDecision",
                                    "Pending"
                            );

                    long submittedAt = claim.optLong("submittedAt");

                    boolean finderPending =
                            "Pending".equalsIgnoreCase(status)
                                    || "PENDING_FINDER_REVIEW".equalsIgnoreCase(status);

                    boolean confirmationPending =
                            ("Accepted".equalsIgnoreCase(status)
                                    || "ACCEPTED_BY_FINDER".equalsIgnoreCase(status))
                                    && "Pending".equalsIgnoreCase(
                                    claimantConfirmation
                            );

                    boolean adminReviewPending =
                            ("Accepted".equalsIgnoreCase(status)
                                    || "ACCEPTED_BY_FINDER".equalsIgnoreCase(status))
                                    && "Confirmed".equalsIgnoreCase(
                                    claimantConfirmation
                            )
                                    && "Pending".equalsIgnoreCase(adminDecision);

                    if (finderPending
                            || confirmationPending
                            || adminReviewPending) {
                        activeReports++;
                    }

                    addClaimCard(
                            claimId,
                            itemName,
                            category,
                            location,
                            claimDescription,
                            status,
                            claimantConfirmation,
                            adminDecision,
                            submittedAt,
                            claim
                    );

                    displayedItems++;

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        // SUMMARY COUNTS

        tvTotalReports.setText(String.valueOf(totalReports));
        tvActiveReports.setText(String.valueOf(activeReports));
        tvClaimsCount.setText(String.valueOf(claims.length()));

        tvNoReports.setVisibility(
                displayedItems == 0 ? View.VISIBLE : View.GONE
        );

        if (displayedItems == 0 && totalReports > 0) {

            tvNoReports.setText(
                    "No " + reportFilter.toLowerCase(Locale.getDefault())
                            + " reports to display."
            );

        } else if (displayedItems == 0) {

            tvNoReports.setText(
                    "You haven't submitted any reports yet."
            );
        }
    }

    // GET FINDER PHONE FROM SAVED USER PROFILE

    private String getFinderPhoneFromUserStorage(String finderId) {

        if (finderId == null || finderId.trim().isEmpty()) {
            return "";
        }

        try {

            JSONObject finder =
                    UserStorage.getPublicUserById(this, finderId);

            if (finder != null) {
                return finder.optString("phone", "").trim();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }

    // SECTION TITLE

    private void addSectionTitle(String title) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.setMargins(0, dp(20), 0, dp(12));
        row.setLayoutParams(rowParams);

        View indicator = new View(this);
        indicator.setBackground(createRoundedBackground(
                BLUE, BLUE, 5
        ));

        LinearLayout.LayoutParams indicatorParams =
                new LinearLayout.LayoutParams(dp(5), dp(32));

        indicator.setLayoutParams(indicatorParams);
        row.addView(indicator);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(23);
        heading.setTextColor(NAVY);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(dp(12), 0, 0, 0);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setIncludeFontPadding(false);

        row.addView(heading);
        llMyReports.addView(row);
    }

    // INFORMATION MESSAGE

    private void addInfoText(String message) {

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.HORIZONTAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setPadding(dp(15), dp(14), dp(15), dp(14));

        panel.setBackground(createRoundedBackground(
                LIGHT_BLUE, BORDER, 16
        ));

        TextView icon = new TextView(this);
        icon.setText("i");
        icon.setTextSize(18);
        icon.setTypeface(null, Typeface.BOLD);
        icon.setTextColor(NAVY);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(createRoundedBackground(
                Color.WHITE, BORDER, 20
        ));

        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(34), dp(34));

        iconParams.setMargins(0, 0, dp(12), 0);
        icon.setLayoutParams(iconParams);

        panel.addView(icon);

        TextView text = createText(message, 14, false);
        text.setTextColor(TEXT_SECONDARY);
        text.setPadding(0, 0, 0, 0);

        panel.addView(text, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(15));
        panel.setLayoutParams(params);

        llMyReports.addView(panel);
    }

    // REPORT CARD

    private void addReportCard(
            String reportId,
            String itemName,
            String category,
            String type,
            String location,
            String date,
            String status,
            String description,
            String photoPath
    ) {

        CardView card = createCard();

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);

        content.setPadding(
                dp(13),
                dp(15),
                dp(13),
                dp(15)
        );

        ImageView imageView = new ImageView(this);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(dp(100), dp(100));

        imageParams.setMargins(0, 0, dp(12), 0);

        imageView.setLayoutParams(imageParams);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setBackground(createRoundedBackground(
                LIGHT_BLUE, LIGHT_BLUE, 12
        ));
        imageView.setClipToOutline(true);

        boolean imageLoaded = false;

        if (photoPath != null && !photoPath.isEmpty()) {

            try {

                File photoFile = new File(photoPath);

                if (photoFile.exists()) {

                    Bitmap bitmap = BitmapFactory.decodeFile(photoPath);

                    if (bitmap != null) {
                        imageView.setImageBitmap(bitmap);
                        imageLoaded = true;
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (!imageLoaded) {
            imageView.setImageResource(R.drawable.ic_item_placeholder);
            imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            imageView.setPadding(dp(20), dp(20), dp(20), dp(20));
        }

        imageView.setContentDescription(itemName + " photo");
        content.addView(imageView);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        details.setLayoutParams(detailsParams);

        TextView name = createText(itemName, 17, true);
        name.setTextColor(NAVY);
        name.setMaxLines(2);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        name.setTypeface(null, Typeface.BOLD);
        name.setPadding(0, 0, 0, dp(6));

        details.addView(name);

        details.addView(createCompactMetadataRow(
                R.drawable.ic_detail_location,
                location
        ));

        details.addView(createCompactMetadataRow(
                R.drawable.ic_detail_calendar,
                date
        ));

        details.addView(createCompactMetadataRow(
                R.drawable.ic_detail_category,
                category
        ));

        content.addView(details);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        actions.setGravity(Gravity.CENTER_HORIZONTAL);

        LinearLayout.LayoutParams actionsParams =
                new LinearLayout.LayoutParams(
                        dp(96),
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        actionsParams.setMargins(dp(8), 0, 0, 0);
        actions.setLayoutParams(actionsParams);

        TextView typeBadge = createTypeBadge(type);

        LinearLayout.LayoutParams typeParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(28)
                );

        typeBadge.setLayoutParams(typeParams);
        actions.addView(typeBadge);

        TextView statusBadge = createCompactStatusBadge(status);

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(26)
                );

        statusParams.setMargins(0, dp(7), 0, dp(9));
        statusBadge.setLayoutParams(statusParams);
        actions.addView(statusBadge);

        Button btnViewDetails = createSmallOutlineButton("View Details");

        LinearLayout.LayoutParams viewParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(44)
                );

        btnViewDetails.setLayoutParams(viewParams);
        actions.addView(btnViewDetails);

        content.addView(actions);

        btnViewDetails.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MyReportsActivity.this,
                    ItemDetailsActivity.class
            );

            intent.putExtra("item_name", itemName);
            intent.putExtra("item_category", category);
            intent.putExtra("item_status", type);
            intent.putExtra("report_status", status);
            intent.putExtra("item_location", location);
            intent.putExtra("item_date", date);
            intent.putExtra("item_description", description);
            intent.putExtra("report_id", reportId);
            intent.putExtra("photo_path", photoPath);

            startActivity(intent);
        });

        card.addView(content);
        llMyReports.addView(card);
    }

    // TYPE BADGE

    private TextView createTypeBadge(String type) {

        TextView badge;

        if ("Lost".equalsIgnoreCase(type)) {

            badge = createBadge(
                    "Lost",
                    Color.rgb(255, 232, 232),
                    RED
            );

        } else {

            badge = createBadge(
                    "Found",
                    Color.rgb(220, 246, 231),
                    GREEN
            );
        }

        badge.setTextSize(12);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setPadding(dp(4), 0, dp(4), 0);

        return badge;
    }

    // COMPACT STATUS BADGE

    private TextView createCompactStatusBadge(String status) {

        String displayStatus =
                status == null || status.trim().isEmpty()
                        ? "PENDING"
                        : status.trim().replace("_", " ")
                        .toUpperCase(Locale.getDefault());

        TextView badge = createBadge(
                displayStatus,
                getStatusBackground(status),
                getStatusColor(status)
        );

        badge.setTextSize(11);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setPadding(dp(3), 0, dp(3), 0);
        badge.setMaxLines(1);
        badge.setEllipsize(android.text.TextUtils.TruncateAt.END);

        return badge;
    }

    // COMPACT METADATA ROW

    private LinearLayout createCompactMetadataRow(
            int iconResource,
            String value
    ) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(23)
                );

        rowParams.setMargins(0, dp(2), 0, dp(2));
        row.setLayoutParams(rowParams);

        ImageView icon = new ImageView(this);
        icon.setImageResource(iconResource);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setColorFilter(TEXT_SECONDARY);

        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(16), dp(16));

        iconParams.setMargins(0, 0, dp(6), 0);
        icon.setLayoutParams(iconParams);

        row.addView(icon);

        TextView text = createText(
                value == null || value.trim().isEmpty()
                        ? "Not provided"
                        : value,
                12,
                false
        );

        text.setTextColor(TEXT_SECONDARY);
        text.setMaxLines(1);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        text.setPadding(0, 0, 0, 0);

        row.addView(text, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        return row;
    }

    // METADATA ROW

    private LinearLayout createMetadataRow(int iconResource, String value) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.setMargins(0, dp(3), 0, dp(3));
        row.setLayoutParams(rowParams);

        ImageView icon = new ImageView(this);
        icon.setImageResource(iconResource);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setColorFilter(TEXT_SECONDARY);

        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(17), dp(17));

        iconParams.setMargins(0, 0, dp(8), 0);
        icon.setLayoutParams(iconParams);

        row.addView(icon);

        TextView text = createText(
                value == null || value.trim().isEmpty()
                        ? "Not provided"
                        : value,
                13,
                false
        );

        text.setTextColor(TEXT_SECONDARY);
        text.setMaxLines(2);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        text.setPadding(0, 0, 0, 0);

        row.addView(text, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        return row;
    }

    // FOUND RESPONSE CARD WITH ACCEPT AND REJECT BUTTONS

    private void addResponseCard(
            String responseId,
            String finderName,
            String finderEmail,
            String finderPhone,
            String itemName,
            String location,
            String date,
            String description,
            String status,
            long submittedAt
    ) {

        CardView card = createCard();
        LinearLayout content = createCardContent();

        content.addView(createText(
                "Found Response",
                18,
                true
        ));

        content.addView(createSmallText(
                "A student has reported finding: " + itemName
        ));

        content.addView(createText(
                "Finder: " + finderName,
                15,
                true
        ));

        if (finderEmail != null && !finderEmail.trim().isEmpty()) {
            content.addView(createSmallText(
                    "Email: " + finderEmail
            ));
        }

        content.addView(createSmallText(
                "Phone: " +
                        (finderPhone == null || finderPhone.trim().isEmpty()
                                ? "Not provided"
                                : finderPhone.trim())
        ));

        content.addView(createMetadataRow(
                R.drawable.ic_detail_location,
                "Found location: " + location
        ));

        content.addView(createMetadataRow(
                R.drawable.ic_detail_calendar,
                "Found date: " + date
        ));

        addDescriptionBlock(
                content,
                "Additional details",
                description
        );

        String normalizedStatus = normalizeStatus(status);

        TextView statusBadge = createBadge(
                "RESPONSE: " + normalizedStatus,
                getStatusBackground(normalizedStatus),
                getStatusColor(normalizedStatus)
        );

        statusBadge.setGravity(Gravity.CENTER);
        content.addView(statusBadge);

        content.addView(createSmallText(
                "Submitted: " + formatDate(submittedAt)
        ));

        // ONLY THE ORIGINAL REPORT OWNER CAN REVIEW THIS RESPONSE.

        if (("PENDING".equalsIgnoreCase(normalizedStatus) || "PENDING_OWNER_REVIEW".equalsIgnoreCase(normalizedStatus))
                && responseId != null
                && !responseId.trim().isEmpty()) {

            LinearLayout buttonRow = new LinearLayout(this);
            buttonRow.setOrientation(LinearLayout.HORIZONTAL);
            buttonRow.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            rowParams.setMargins(0, dp(14), 0, 0);
            buttonRow.setLayoutParams(rowParams);

            Button btnAccept = createActionButton(
                    "✓  Accept",
                    true
            );

            Button btnReject = createActionButton(
                    "✕  Reject",
                    false
            );

            LinearLayout.LayoutParams acceptParams =
                    new LinearLayout.LayoutParams(0, dp(48), 1);

            acceptParams.setMargins(0, 0, dp(7), 0);
            btnAccept.setLayoutParams(acceptParams);

            LinearLayout.LayoutParams rejectParams =
                    new LinearLayout.LayoutParams(0, dp(48), 1);

            rejectParams.setMargins(dp(7), 0, 0, 0);
            btnReject.setLayoutParams(rejectParams);

            buttonRow.addView(btnAccept);
            buttonRow.addView(btnReject);

            content.addView(buttonRow);

            btnAccept.setOnClickListener(v ->
                    confirmResponseDecision(responseId.trim(), "APPROVED_BY_OWNER")
            );

            btnReject.setOnClickListener(v ->
                    confirmResponseDecision(responseId.trim(), "REJECTED_BY_OWNER")
            );
        }

        card.addView(content);
        llMyReports.addView(card);
    }

    // CONFIRM FOUND RESPONSE DECISION

    private void confirmResponseDecision(
            String responseId,
            String decision
    ) {

        boolean isApprove = "APPROVED_BY_OWNER".equalsIgnoreCase(decision) || "ACCEPTED".equalsIgnoreCase(decision);

        String message = isApprove
                ? "Do you want to accept this found-item response? The Lost report will be marked as resolved and removed from Home and Browse."
                : "Do you want to reject this found-item response?";

        new AlertDialog.Builder(this)
                .setTitle("Review Found Response")
                .setMessage(message)
                .setPositiveButton("Confirm", (dialog, which) -> {

                    boolean updated = updateFoundResponseStatus(
                            responseId,
                            isApprove ? "APPROVED_BY_OWNER" : "REJECTED_BY_OWNER"
                    );

                    if (updated) {

                        Toast.makeText(
                                this,
                                "Response " +
                                        (isApprove ? "approved" : "rejected") +
                                        " successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadMyReports();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to update response. Make sure the Lost report is approved and the response is still pending.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }

    // UPDATE FOUND RESPONSE STATUS

    private boolean updateFoundResponseStatus(
            String responseId,
            String newStatus
    ) {

        try {

            if (responseId == null || responseId.trim().isEmpty()
                    || newStatus == null) {
                return false;
            }

            String decision = newStatus.trim().toUpperCase(Locale.ROOT);

            boolean isApprove = "APPROVED_BY_OWNER".equals(decision) || "ACCEPTED".equals(decision);
            boolean isReject = "REJECTED_BY_OWNER".equals(decision) || "REJECTED".equals(decision);

            if (!isApprove && !isReject) {
                return false;
            }

            String targetStatus = isApprove ? "APPROVED_BY_OWNER" : "REJECTED_BY_OWNER";

            JSONObject currentUser =
                    UserStorage.getCurrentUser(this);

            if (currentUser == null) {
                return false;
            }

            String currentUserId =
                    currentUser.optString("userId", "").trim();

            if (currentUserId.isEmpty()) {
                return false;
            }

            SharedPreferences preferences =
                    getSharedPreferences(
                            "CampusFindResponses",
                            MODE_PRIVATE
                    );

            JSONArray responses = new JSONArray(
                    preferences.getString("responses", "[]")
            );

            for (int i = 0; i < responses.length(); i++) {

                JSONObject response =
                        responses.optJSONObject(i);

                if (response == null) {
                    continue;
                }

                // DELETED RESPONSES CANNOT BE ACCEPTED OR REJECTED.

                if (response.optBoolean("isDeleted", false)) {
                    continue;
                }

                String savedResponseId =
                        response.optString("responseId", "").trim();

                if (!responseId.trim().equals(savedResponseId)) {
                    continue;
                }

                String reportOwnerId =
                        response.optString("reportOwnerId", "").trim();

                if (!currentUserId.equals(reportOwnerId)) {
                    return false;
                }

                String reportId =
                        response.optString("reportId", "").trim();

                if (reportId.isEmpty()) {
                    return false;
                }

                JSONObject ownedReport =
                        ReportStorage.getReportById(this, reportId);

                if (ownedReport == null) {
                    return false;
                }

                String actualOwnerId =
                        ownedReport.optString("userId", "").trim();

                String actualType =
                        ownedReport.optString("reportType", "").trim();

                if (!currentUserId.equals(actualOwnerId)
                        || !"Lost".equalsIgnoreCase(actualType)) {
                    return false;
                }

                String currentStatus = normalizeStatus(
                        response.optString("status", "PENDING")
                );

                if (!"PENDING".equalsIgnoreCase(currentStatus)
                        && !"PENDING_OWNER_REVIEW".equalsIgnoreCase(currentStatus)) {
                    return false;
                }

                if (isApprove) {

                    boolean reportClaimed =
                            ReportStorage.markLostReportClaimed(
                                    this,
                                    reportId
                            );

                    if (!reportClaimed) {
                        return false;
                    }
                }

                response.put("status", targetStatus);
                response.put("responseStatus", targetStatus);
                response.put("reviewedAt", System.currentTimeMillis());

                return preferences.edit()
                        .putString("responses", responses.toString())
                        .commit();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // INCOMING OWNERSHIP CLAIM CARD

    private void addIncomingClaimCard(
            String itemName,
            String claimId,
            String description,
            String uniqueDetails,
            String imageUri,
            String status,
            String claimantConfirmation,
            String adminDecision,
            long submittedAt,
            JSONObject claim
    ) {

        CardView card = createCard();
        LinearLayout content = createCardContent();

        content.addView(createText(
                "Ownership claim",
                19,
                true
        ));

        content.addView(createSmallText(
                "For your found item: " + itemName
        ));

        addSectionTitle("Claimant Information");
        String claimantName = claim != null ? claim.optString("claimantName", "Not provided") : "Not provided";
        String claimantEmail = claim != null ? claim.optString("claimantEmail", "Not provided") : "Not provided";
        String claimantPhone = claim != null ? claim.optString("claimantPhone", "") : "";
        if (claimantPhone.isEmpty() && claim != null) {
            JSONObject publicUser = UserStorage.getPublicUserById(this, claim.optString("claimantId"));
            claimantPhone = publicUser != null ? publicUser.optString("phone", "Not provided") : "Not provided";
        }
        content.addView(createText("Name: " + claimantName, 15, true));
        content.addView(createSmallText("Email: " + claimantEmail));
        content.addView(createSmallText("Phone: " + (claimantPhone.isEmpty() ? "Not provided" : claimantPhone)));

        addDescriptionBlock(
                content,
                "Ownership explanation",
                description
        );

        addDescriptionBlock(
                content,
                "Unique identifying details",
                uniqueDetails == null || uniqueDetails.isEmpty()
                        ? "Not provided"
                        : uniqueDetails
        );

        if (imageUri != null && !imageUri.trim().isEmpty()) {

            try {

                ImageView evidenceImage = new ImageView(this);

                evidenceImage.setImageURI(Uri.parse(imageUri));
                evidenceImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                evidenceImage.setBackground(createRoundedBackground(
                        LIGHT_BLUE, BORDER, 14
                ));
                evidenceImage.setClipToOutline(true);

                LinearLayout.LayoutParams imageParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                dp(210)
                        );

                imageParams.setMargins(0, dp(13), 0, dp(15));

                evidenceImage.setLayoutParams(imageParams);
                evidenceImage.setContentDescription(
                        "Claimant ownership evidence"
                );

                content.addView(evidenceImage);

            } catch (Exception e) {
                e.printStackTrace();

                content.addView(createSmallText(
                        "Evidence photo could not be displayed."
                ));
            }
        }

        String normalizedStatus = normalizeStatus(status);
        String normalizedConfirmation = normalizeStatus(claimantConfirmation);
        String normalizedAdminDecision = normalizeStatus(adminDecision);

        TextView statusBadge = createBadge(
                "CLAIM: " + normalizedStatus,
                getStatusBackground(normalizedStatus),
                getStatusColor(normalizedStatus)
        );

        statusBadge.setGravity(Gravity.CENTER);
        statusBadge.setTextSize(14);
        statusBadge.setPadding(dp(14), dp(11), dp(14), dp(11));

        content.addView(statusBadge);

        content.addView(createSmallText(
                "Submitted: " + formatDate(submittedAt)
        ));

        // FINDER DECISION: ONLY PENDING CLAIMS.

        if (("PENDING".equals(normalizedStatus) || "PENDING_FINDER_REVIEW".equals(normalizedStatus))
                && claimId != null
                && !claimId.trim().isEmpty()) {

            content.addView(createSmallText(
                    "Review this ownership claim. If you accept, the claimant must confirm before admin review."
            ));

            LinearLayout buttonRow = createDecisionButtonRow();

            Button btnAccept = createActionButton(
                    "✓  Accept",
                    true
            );

            Button btnReject = createActionButton(
                    "✕  Reject",
                    false
            );

            addDecisionButtons(buttonRow, btnAccept, btnReject);
            content.addView(buttonRow);

            btnAccept.setOnClickListener(v ->
                    confirmClaimDecision(claimId.trim(), "Accepted")
            );

            btnReject.setOnClickListener(v ->
                    confirmClaimDecision(claimId.trim(), "Rejected")
            );
        }

        // FINDER HAS ACCEPTED: WAIT FOR CLAIMANT.

        else if (("ACCEPTED".equals(normalizedStatus) || "ACCEPTED_BY_FINDER".equals(normalizedStatus))
                && "PENDING".equals(normalizedConfirmation)) {

            content.addView(createInfoTextView(
                    "You accepted this claim. Waiting for the claimant to confirm ownership."
            ));

            content.addView(createBadge(
                    "WAITING FOR CLAIMANT",
                    Color.rgb(255, 246, 226),
                    ORANGE
            ));
        }

        // CLAIMANT CONFIRMED: WAIT FOR ADMIN.

        else if (("ACCEPTED".equals(normalizedStatus) || "ACCEPTED_BY_FINDER".equals(normalizedStatus))
                && "CONFIRMED".equals(normalizedConfirmation)
                && "PENDING".equals(normalizedAdminDecision)) {

            content.addView(createInfoTextView(
                    "The claimant confirmed ownership. This claim is waiting for the administrator's final review."
            ));

            content.addView(createBadge(
                    "WAITING FOR ADMIN",
                    LIGHT_BLUE,
                    NAVY
            ));
        }

        // CLAIMANT DECLINED.

        else if (("ACCEPTED".equals(normalizedStatus) || "ACCEPTED_BY_FINDER".equals(normalizedStatus))
                && "DECLINED".equals(normalizedConfirmation)) {

            content.addView(createBadge(
                    "CLAIMANT DECLINED",
                    Color.rgb(255, 239, 237),
                    RED
            ));
        }

        // ADMIN FINAL DECISION.

        else if ("APPROVED".equals(normalizedAdminDecision)) {

            content.addView(createInfoTextView(
                    "The administrator approved this claim. Your Found report has been marked as claimed."
            ));

            content.addView(createBadge(
                    "ADMIN APPROVED",
                    Color.rgb(230, 246, 238),
                    GREEN
            ));
        }

        else if ("REJECTED".equals(normalizedAdminDecision)) {

            content.addView(createInfoTextView(
                    "The administrator rejected this ownership claim."
            ));

            content.addView(createBadge(
                    "ADMIN REJECTED",
                    Color.rgb(255, 239, 237),
                    RED
            ));
        }

        card.addView(content);
        llMyReports.addView(card);
    }

    // CONFIRM CLAIM DECISION

    private void confirmClaimDecision(
            String claimId,
            String decision
    ) {

        String message = decision.equalsIgnoreCase("Accepted")
                ? "Do you want to accept this ownership claim? The claimant will then need to confirm ownership. Your Found report will remain visible until the administrator gives final approval."
                : "Do you want to reject this ownership claim? The claim will end without further approval.";

        new AlertDialog.Builder(this)
                .setTitle(decision + " Claim")
                .setMessage(message)
                .setPositiveButton("Confirm", (dialog, which) -> {

                    boolean updated =
                            updateIncomingClaimStatus(claimId, decision);

                    if (updated) {

                        Toast.makeText(
                                this,
                                decision.equalsIgnoreCase("Accepted")
                                        ? "Claim accepted. Waiting for claimant confirmation."
                                        : "Claim rejected successfully.",
                                Toast.LENGTH_LONG
                        ).show();

                        loadMyReports();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to update claim. Check that you own the approved Found report and the claim is still pending.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }

    // UPDATE INCOMING CLAIM STATUS

    private boolean updateIncomingClaimStatus(
            String claimId,
            String newStatus
    ) {

        if (claimId == null || claimId.trim().isEmpty()
                || newStatus == null) {
            return false;
        }

        return ClaimStorage.updateClaimStatus(
                this,
                claimId.trim(),
                newStatus.trim()
        );
    }

    // MY OWNERSHIP CLAIM CARD

    private void addClaimCard(
            String claimId,
            String itemName,
            String category,
            String location,
            String description,
            String status,
            String claimantConfirmation,
            String adminDecision,
            long submittedAt,
            JSONObject claim
    ) {

        CardView card = createCard();
        LinearLayout content = createCardContent();

        content.addView(createText(itemName, 19, true));

        if ("ACCEPTED".equals(normalizeStatus(status)) || "ACCEPTED_BY_FINDER".equals(normalizeStatus(status)) || "APPROVED".equals(normalizeStatus(adminDecision))) {
            String reportId = claim != null ? claim.optString("reportId", "") : "";
            if (!reportId.isEmpty()) {
                JSONObject report = ReportStorage.getReportById(this, reportId);
                if (report != null) {
                    String finderName = report.optString("userName", "Not provided");
                    String finderEmail = report.optString("userEmail", "Not provided");
                    JSONObject publicFinder = UserStorage.getPublicUserById(this, report.optString("userId"));
                    String finderPhone = publicFinder != null ? publicFinder.optString("phone", "Not provided") : "Not provided";

                    addSectionTitle("Finder Information");
                    content.addView(createText("Name: " + finderName, 15, true));
                    content.addView(createSmallText("Email: " + finderEmail));
                    content.addView(createSmallText("Phone: " + finderPhone));
                }
            }
        }

        content.addView(createMetadataRow(
                R.drawable.ic_detail_category,
                category
        ));

        content.addView(createMetadataRow(
                R.drawable.ic_detail_location,
                location
        ));

        addDescriptionBlock(
                content,
                "Your ownership evidence",
                description
        );

        String normalizedStatus = normalizeStatus(status);
        String normalizedConfirmation = normalizeStatus(claimantConfirmation);
        String normalizedAdminDecision = normalizeStatus(adminDecision);

        content.addView(createBadge(
                "CLAIM: " + normalizedStatus,
                getStatusBackground(normalizedStatus),
                getStatusColor(normalizedStatus)
        ));

        content.addView(createSmallText(
                "Submitted: " + formatDate(submittedAt)
        ));

        // FINDER HAS NOT DECIDED.

        if ("PENDING".equals(normalizedStatus) || "PENDING_FINDER_REVIEW".equals(normalizedStatus)) {

            content.addView(createInfoTextView(
                    "Your ownership claim is waiting for the finder to review it."
            ));
        }

        // FINDER REJECTED.

        else if ("REJECTED".equals(normalizedStatus) || "REJECTED_BY_FINDER".equals(normalizedStatus)) {

            content.addView(createBadge(
                    "CLAIM REJECTED BY FINDER",
                    Color.rgb(255, 239, 237),
                    RED
            ));
        }

        // FINDER ACCEPTED: CLAIMANT MUST CONFIRM.

        else if (("ACCEPTED".equals(normalizedStatus) || "ACCEPTED_BY_FINDER".equals(normalizedStatus))
                && "PENDING".equals(normalizedConfirmation)) {

            content.addView(createInfoTextView(
                    "The finder accepted your claim. Please confirm whether you still want to proceed with this ownership claim."
            ));

            LinearLayout buttonRow = createDecisionButtonRow();

            Button btnConfirm = createActionButton(
                    "✓  Confirm Ownership",
                    true
            );

            Button btnDecline = createActionButton(
                    "✕  Decline",
                    false
            );

            addDecisionButtons(buttonRow, btnConfirm, btnDecline);
            content.addView(buttonRow);

            btnConfirm.setOnClickListener(v ->
                    confirmClaimantDecision(claimId, "Confirmed")
            );

            btnDecline.setOnClickListener(v ->
                    confirmClaimantDecision(claimId, "Declined")
            );
        }

        // CLAIMANT DECLINED.

        else if (("ACCEPTED".equals(normalizedStatus) || "ACCEPTED_BY_FINDER".equals(normalizedStatus))
                && "DECLINED".equals(normalizedConfirmation)) {

            content.addView(createBadge(
                    "YOU DECLINED THIS CLAIM",
                    Color.rgb(255, 239, 237),
                    RED
            ));

            content.addView(createInfoTextView(
                    "You declined to continue. This claim will not be sent for admin approval."
            ));
        }

        // CLAIMANT CONFIRMED: WAITING FOR ADMIN.

        else if (("ACCEPTED".equals(normalizedStatus) || "ACCEPTED_BY_FINDER".equals(normalizedStatus))
                && "CONFIRMED".equals(normalizedConfirmation)
                && "PENDING".equals(normalizedAdminDecision)) {

            content.addView(createBadge(
                    "WAITING FOR ADMIN",
                    LIGHT_BLUE,
                    NAVY
            ));

            content.addView(createInfoTextView(
                    "You confirmed ownership. Your claim is now waiting for the administrator's final decision."
            ));
        }

        // ADMIN APPROVED.

        else if ("APPROVED".equals(normalizedAdminDecision)) {

            content.addView(createBadge(
                    "ADMIN APPROVED",
                    Color.rgb(230, 246, 238),
                    GREEN
            ));

            content.addView(createInfoTextView(
                    "Your ownership claim has been approved. The Found report is now marked as claimed."
            ));
        }

        // ADMIN REJECTED.

        else if ("REJECTED".equals(normalizedAdminDecision)) {

            content.addView(createBadge(
                    "ADMIN REJECTED",
                    Color.rgb(255, 239, 237),
                    RED
            ));

            content.addView(createInfoTextView(
                    "The administrator rejected this ownership claim."
            ));
        }

        card.addView(content);
        llMyReports.addView(card);
    }

    // CLAIMANT CONFIRMATION DIALOG

    private void confirmClaimantDecision(
            String claimId,
            String confirmation
    ) {

        boolean confirming =
                "Confirmed".equalsIgnoreCase(confirmation);

        String message = confirming
                ? "Do you confirm that this item belongs to you and want to continue with the ownership claim? The claim will be sent to the administrator for final review."
                : "Are you sure you want to decline this ownership claim? It will not proceed to admin approval.";

        new AlertDialog.Builder(this)
                .setTitle(
                        confirming
                                ? "Confirm Ownership"
                                : "Decline Ownership Claim"
                )
                .setMessage(message)
                .setPositiveButton("Confirm", (dialog, which) -> {

                    boolean updated =
                            ClaimStorage.updateClaimantConfirmation(
                                    this,
                                    claimId,
                                    confirmation
                            );

                    if (updated) {

                        Toast.makeText(
                                this,
                                confirming
                                        ? "Ownership confirmed. Waiting for admin review."
                                        : "You declined the ownership claim.",
                                Toast.LENGTH_LONG
                        ).show();

                        loadMyReports();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to update confirmation. Make sure the finder accepted this claim and it is still waiting for your response.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }

    // DESCRIPTION BLOCK

    private void addDescriptionBlock(
            LinearLayout parent,
            String heading,
            String description
    ) {

        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(dp(15), dp(14), dp(15), dp(14));

        block.setBackground(createRoundedBackground(
                BACKGROUND, BORDER, 15
        ));

        TextView title = createText(heading, 15, true);
        title.setTextColor(NAVY);
        block.addView(title);

        TextView value = createText(
                description == null || description.trim().isEmpty()
                        ? "Not provided"
                        : description,
                14,
                false
        );

        value.setTextColor(TEXT_SECONDARY);
        value.setPadding(0, dp(5), 0, 0);
        block.addView(value);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, dp(10), 0, dp(8));
        block.setLayoutParams(params);

        parent.addView(block);
    }

    // SMALL INFORMATION TEXT VIEW

    private TextView createInfoTextView(String message) {

        TextView text = createText(message, 13, false);
        text.setTextColor(TEXT_SECONDARY);
        text.setPadding(0, dp(10), 0, dp(10));

        return text;
    }

    // DECISION BUTTON ROW

    private LinearLayout createDecisionButtonRow() {

        LinearLayout buttonRow = new LinearLayout(this);
        buttonRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.setMargins(0, dp(14), 0, 0);
        buttonRow.setLayoutParams(rowParams);

        return buttonRow;
    }

    // ADD TWO DECISION BUTTONS

    private void addDecisionButtons(
            LinearLayout buttonRow,
            Button firstButton,
            Button secondButton
    ) {

        LinearLayout.LayoutParams firstParams =
                new LinearLayout.LayoutParams(0, dp(48), 1);

        firstParams.setMargins(0, 0, dp(7), 0);
        firstButton.setLayoutParams(firstParams);

        LinearLayout.LayoutParams secondParams =
                new LinearLayout.LayoutParams(0, dp(48), 1);

        secondParams.setMargins(dp(7), 0, 0, 0);
        secondButton.setLayoutParams(secondParams);

        buttonRow.addView(firstButton);
        buttonRow.addView(secondButton);
    }

    // CREATE CARD

    private CardView createCard() {

        CardView card = new CardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(15));

        card.setLayoutParams(cardParams);
        card.setRadius(dp(20));
        card.setCardElevation(dp(3));
        card.setCardBackgroundColor(Color.WHITE);
        card.setUseCompatPadding(false);

        return card;
    }

    // CARD CONTENT

    private LinearLayout createCardContent() {

        LinearLayout content = new LinearLayout(this);

        content.setOrientation(LinearLayout.VERTICAL);

        content.setPadding(
                dp(15),
                dp(15),
                dp(15),
                dp(15)
        );

        return content;
    }

    // TEXT VIEW

    private TextView createText(
            String value,
            int size,
            boolean bold
    ) {

        TextView textView = new TextView(this);

        textView.setText(value == null ? "" : value);
        textView.setTextSize(size + 1);
        textView.setTextColor(TEXT_PRIMARY);
        textView.setIncludeFontPadding(false);
        textView.setLineSpacing(dp(2), 1.0f);

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        textView.setPadding(0, 0, 0, dp(5));

        return textView;
    }

    private TextView createSmallText(String value) {

        TextView textView = createText(value, 13, false);
        textView.setTextColor(TEXT_SECONDARY);
        textView.setMaxLines(3);

        return textView;
    }

    // STATUS BADGE

    private TextView createBadge(
            String value,
            int backgroundColor,
            int textColor
    ) {

        TextView badge = new TextView(this);

        badge.setText(value);
        badge.setTextSize(13);
        badge.setTextColor(textColor);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setIncludeFontPadding(false);
        badge.setPadding(dp(10), dp(7), dp(10), dp(7));

        badge.setBackground(createRoundedBackground(
                backgroundColor,
                backgroundColor,
                22
        ));

        return badge;
    }

    // NORMALIZE STATUS TEXT

    private String normalizeStatus(String status) {

        if (status == null || status.trim().isEmpty()) {
            return "PENDING";
        }

        return status.trim().toUpperCase(Locale.ROOT);
    }

    // STATUS COLORS

    private int getStatusColor(String status) {

        String normalized = normalizeStatus(status);

        if ("ACTIVE".equals(normalized)
                || "APPROVED".equals(normalized)
                || "ACCEPTED".equals(normalized)
                || "CONFIRMED".equals(normalized)) {
            return GREEN;
        }

        if ("REJECTED".equals(normalized)
                || "DECLINED".equals(normalized)) {
            return RED;
        }

        if ("PENDING".equals(normalized)) {
            return ORANGE;
        }

        return NAVY;
    }

    private int getStatusBackground(String status) {

        String normalized = normalizeStatus(status);

        if ("ACTIVE".equals(normalized)
                || "APPROVED".equals(normalized)
                || "ACCEPTED".equals(normalized)
                || "CONFIRMED".equals(normalized)) {
            return Color.rgb(230, 246, 238);
        }

        if ("REJECTED".equals(normalized)
                || "DECLINED".equals(normalized)) {
            return Color.rgb(255, 239, 237);
        }

        if ("PENDING".equals(normalized)) {
            return Color.rgb(255, 246, 226);
        }

        return LIGHT_BLUE;
    }

    // OUTLINED BLUE BUTTON

    private Button createSmallOutlineButton(String title) {

        Button button = new Button(this);

        button.setText(title);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(3), 0, dp(3), 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setStateListAnimator(null);
        button.setIncludeFontPadding(false);
        button.setElevation(0);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(16));
        background.setStroke(dp(1), BLUE);

        button.setTextColor(BLUE);
        button.setBackground(background);

        return button;
    }

    // ACTION BUTTONS FOR CLAIMS AND RESPONSES

    private Button createActionButton(
            String title,
            boolean primary
    ) {

        Button button = new Button(this);

        button.setText(title);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(8), 0, dp(8), 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setStateListAnimator(null);
        button.setIncludeFontPadding(false);
        button.setElevation(0);

        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(12));

        if (primary) {
            button.setTextColor(Color.WHITE);
            background.setColor(NAVY);
            background.setStroke(dp(1), NAVY);
        } else {
            button.setTextColor(RED);
            background.setColor(Color.WHITE);
            background.setStroke(dp(1), RED);
        }

        button.setBackground(background);

        return button;
    }

    // ROUNDED BACKGROUND

    private GradientDrawable createRoundedBackground(
            int backgroundColor,
            int strokeColor,
            int radius
    ) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), strokeColor);

        return drawable;
    }

    // FORMAT TIMESTAMP

    private String formatDate(long submittedAt) {

        return submittedAt > 0
                ? new SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
        ).format(new Date(submittedAt))
                : "Unknown";
    }

    // DP TO PIXELS

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}
