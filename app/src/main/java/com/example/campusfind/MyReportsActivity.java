package com.example.campusfind;

import android.app.Dialog;
import android.content.Intent;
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

    // INITIALIZE VIEWS

    private void initializeViews() {

        tvTotalReports = findViewById(R.id.tv_total_reports);
        tvActiveReports = findViewById(R.id.tv_active_reports);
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

        setupChipColors();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (llMyReports != null) {
            loadMyReports();
        }
    }

    // SUMMARY NUMBERS

    private void styleSummaryCard(TextView textView, int color) {

        textView.setTextColor(color);
        textView.setTextSize(31);
        textView.setTypeface(null, Typeface.BOLD);
        textView.setGravity(Gravity.CENTER);
    }

    // FILTER CHIP COLORS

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
            chip.setTextSize(14);
            chip.setTypeface(null, Typeface.BOLD);
            chip.setMinHeight(dp(44));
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

                finish();
                return true;

            } else if (itemId == R.id.nav_browse) {

                startActivity(new Intent(
                        MyReportsActivity.this,
                        BrowseActivity.class
                ));

                finish();
                return true;

            } else if (itemId == R.id.nav_my_reports) {

                return true;

            } else if (itemId == R.id.nav_profile) {

                startActivity(new Intent(
                        MyReportsActivity.this,
                        ProfileActivity.class
                ));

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

    // LOAD REPORTS

    private void loadMyReports() {

        if (llMyReports == null) return;

        JSONArray reports = ReportStorage.getReports(this);
        JSONArray claims = ClaimStorage.getClaims(this);

        android.content.SharedPreferences preferences =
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

        int totalReports = reports.length() + claims.length();
        int activeReports = 0;
        int displayedItems = 0;

        llMyReports.removeAllViews();
        llMyReports.addView(tvNoReports);

        boolean hasVisibleReports = false;

        // SECTION 1: MY LOST AND FOUND REPORTS

        for (int i = 0; i < reports.length(); i++) {

            try {

                JSONObject report = reports.getJSONObject(i);

                String reportId = report.optString("reportId");
                String itemName = report.optString("itemName");
                String category = report.optString("itemCategory");
                String type = report.optString("reportType");
                String location = report.optString("itemLocation");
                String date = report.optString("itemDate");
                String photoPath = report.optString("photoPath", "");

                String status = report.optString(
                        "reportStatus",
                        "PENDING"
                );

                if ("ACTIVE".equalsIgnoreCase(status)
                        || "PENDING".equalsIgnoreCase(status)) {
                    activeReports++;
                }

                JSONArray incomingClaims =
                        ClaimStorage.getClaimsForReport(this, reportId);

                if ("Found".equalsIgnoreCase(type)) {

                    for (int j = 0; j < incomingClaims.length(); j++) {

                        JSONObject incoming =
                                incomingClaims.optJSONObject(j);

                        if (incoming != null
                                && "Pending".equalsIgnoreCase(
                                incoming.optString(
                                        "claimStatus",
                                        "Pending"
                                ))) {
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
                        itemName,
                        category,
                        type,
                        location,
                        date,
                        status,
                        photoPath
                );

                displayedItems++;

                // SECTION 2: FOUND RESPONSES

                if ("Lost".equalsIgnoreCase(type)) {

                    int matchingResponses = 0;

                    for (int j = 0; j < responses.length(); j++) {

                        try {

                            JSONObject response =
                                    responses.getJSONObject(j);

                            String responseReportId =
                                    response.optString("reportId");

                            if (reportId.equals(responseReportId)) {

                                if (matchingResponses == 0) {
                                    addSectionTitle(
                                            "Found Responses for " + itemName
                                    );
                                }

                                String foundLocation =
                                        response.optString("foundLocation");

                                String foundDate =
                                        response.optString("foundDate");

                                String description =
                                        response.optString("description");

                                String responseStatus =
                                        response.optString("status", "PENDING");

                                long submittedAt =
                                        response.optLong("submittedAt");

                                addResponseCard(
                                        itemName,
                                        foundLocation,
                                        foundDate,
                                        description,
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

                // SECTION 3: INCOMING OWNERSHIP CLAIMS

                if ("Found".equalsIgnoreCase(type)
                        && incomingClaims.length() > 0) {

                    addSectionTitle(
                            "Incoming Claims for " + itemName
                    );

                    for (int j = 0; j < incomingClaims.length(); j++) {

                        try {

                            JSONObject claim =
                                    incomingClaims.getJSONObject(j);

                            String claimId =
                                    claim.optString("claimId");

                            String description =
                                    claim.optString("description");

                            String uniqueDetails =
                                    claim.optString("uniqueDetails");

                            String imageUri =
                                    claim.optString("imageUri");

                            String claimStatus =
                                    claim.optString(
                                            "claimStatus",
                                            "Pending"
                                    );

                            long submittedAt =
                                    claim.optLong("submittedAt");

                            addIncomingClaimCard(
                                    itemName,
                                    claimId,
                                    description,
                                    uniqueDetails,
                                    imageUri,
                                    claimStatus,
                                    submittedAt
                            );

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

        // SECTION 4: MY OWNERSHIP CLAIMS

        if (claims.length() > 0) {

            addSectionTitle("My Ownership Claims");

            for (int i = 0; i < claims.length(); i++) {

                try {

                    JSONObject claim = claims.getJSONObject(i);

                    String itemName = claim.optString("itemName");
                    String category = claim.optString("itemCategory");
                    String location = claim.optString("itemLocation");
                    String description = claim.optString("description");

                    String status = claim.optString(
                            "claimStatus",
                            "Pending"
                    );

                    long submittedAt = claim.optLong("submittedAt");

                    if ("Pending".equalsIgnoreCase(status)) {
                        activeReports++;
                    }

                    addClaimCard(
                            itemName,
                            category,
                            location,
                            description,
                            status,
                            submittedAt
                    );

                    displayedItems++;

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        tvTotalReports.setText(String.valueOf(totalReports));
        tvActiveReports.setText(String.valueOf(activeReports));

        tvNoReports.setVisibility(
                displayedItems == 0 ? View.VISIBLE : View.GONE
        );

        if (displayedItems == 0 && totalReports > 0) {
            tvNoReports.setText(
                    "No " + reportFilter.toLowerCase(Locale.getDefault())
                            + " reports to display."
            );
        } else {
            tvNoReports.setText(
                    "You haven't submitted any reports yet."
            );
        }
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

        rowParams.setMargins(0, dp(22), 0, dp(13));
        row.setLayoutParams(rowParams);

        View indicator = new View(this);
        indicator.setBackground(createRoundedBackground(
                BLUE, BLUE, 5
        ));

        LinearLayout.LayoutParams indicatorParams =
                new LinearLayout.LayoutParams(dp(5), dp(28));

        indicator.setLayoutParams(indicatorParams);
        row.addView(indicator);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(19);
        heading.setTextColor(NAVY);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(dp(11), 0, 0, 0);
        heading.setGravity(Gravity.CENTER_VERTICAL);

        row.addView(heading);
        llMyReports.addView(row);
    }

    // INFORMATION MESSAGE

    private void addInfoText(String message) {

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.HORIZONTAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setPadding(dp(15), dp(15), dp(15), dp(15));

        panel.setBackground(createRoundedBackground(
                LIGHT_BLUE, BORDER, 14
        ));

        TextView icon = new TextView(this);
        icon.setText("i");
        icon.setTextSize(16);
        icon.setTypeface(null, Typeface.BOLD);
        icon.setTextColor(NAVY);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(createRoundedBackground(
                Color.WHITE, BORDER, 20
        ));

        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(30), dp(30));

        iconParams.setMargins(0, 0, dp(11), 0);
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

        params.setMargins(0, 0, 0, dp(14));
        panel.setLayoutParams(params);

        llMyReports.addView(panel);
    }

    // MY REPORT CARD

    private void addReportCard(
            String itemName,
            String category,
            String type,
            String location,
            String date,
            String status,
            String photoPath
    ) {

        CardView card = createCard();
        LinearLayout content = createCardContent();

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        // ITEM PHOTO

        ImageView imageView = new ImageView(this);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(dp(120), dp(120));

        imageParams.setMargins(0, 0, dp(14), 0);

        imageView.setLayoutParams(imageParams);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setBackground(createRoundedBackground(
                LIGHT_BLUE, LIGHT_BLUE, 15
        ));
        imageView.setClipToOutline(true);

        boolean imageLoaded = false;

        if (photoPath != null && !photoPath.isEmpty()) {

            File photoFile = new File(photoPath);

            if (photoFile.exists()) {

                Bitmap bitmap = BitmapFactory.decodeFile(photoPath);

                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    imageLoaded = true;
                }
            }
        }

        if (!imageLoaded) {
            imageView.setImageResource(R.drawable.ic_item_placeholder);
            imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            imageView.setPadding(dp(25), dp(25), dp(25), dp(25));
        }

        imageView.setContentDescription(itemName + " photo");
        topRow.addView(imageView);

        // ITEM DETAILS

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        details.setLayoutParams(detailsParams);

        TextView name = createText(itemName, 18, true);
        name.setTextColor(NAVY);
        name.setMaxLines(2);
        details.addView(name);

        TextView typeBadge = createBadge(
                type,
                "Lost".equalsIgnoreCase(type)
                        ? Color.rgb(218, 235, 255)
                        : Color.rgb(220, 246, 231),
                "Lost".equalsIgnoreCase(type) ? NAVY : GREEN
        );

        LinearLayout.LayoutParams badgeParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        dp(29)
                );

        badgeParams.setMargins(0, dp(5), 0, dp(7));
        typeBadge.setLayoutParams(badgeParams);

        details.addView(typeBadge);

        details.addView(createMetadataRow(
                R.drawable.ic_detail_category,
                category
        ));

        details.addView(createMetadataRow(
                R.drawable.ic_detail_location,
                location
        ));

        details.addView(createMetadataRow(
                R.drawable.ic_detail_calendar,
                date
        ));

        topRow.addView(details);
        content.addView(topRow);

        // STATUS BADGE

        TextView statusBadge = createBadge(
                status.replace("_", " ").toUpperCase(Locale.getDefault()),
                getStatusBackground(status),
                getStatusColor(status)
        );

        statusBadge.setGravity(Gravity.CENTER);
        statusBadge.setTextSize(13);
        statusBadge.setPadding(dp(12), dp(10), dp(12), dp(10));

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(43)
                );

        statusParams.setMargins(0, dp(14), 0, 0);
        statusBadge.setLayoutParams(statusParams);

        content.addView(statusBadge);

        card.addView(content);
        llMyReports.addView(card);
    }

    // METADATA ROW WITH ICON

    private LinearLayout createMetadataRow(int iconResource, String value) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.setMargins(0, dp(4), 0, dp(4));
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

    // FOUND RESPONSE CARD

    private void addResponseCard(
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
                "Finder response",
                18,
                true
        ));

        content.addView(createSmallText(
                "A person has reported finding: " + itemName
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

        content.addView(createBadge(
                "RESPONSE: " + status.toUpperCase(Locale.getDefault()),
                getStatusBackground(status),
                getStatusColor(status)
        ));

        content.addView(createSmallText(
                "Submitted: " + formatDate(submittedAt)
        ));

        card.addView(content);
        llMyReports.addView(card);
    }

    // INCOMING OWNERSHIP CLAIM CARD

    private void addIncomingClaimCard(
            String itemName,
            String claimId,
            String description,
            String uniqueDetails,
            String imageUri,
            String status,
            long submittedAt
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

        // CLAIMANT EVIDENCE PHOTO

        if (imageUri != null && !imageUri.isEmpty()) {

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
                                dp(190)
                        );

                imageParams.setMargins(0, dp(11), 0, dp(13));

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

        TextView statusBadge = createBadge(
                "CLAIM: " + status.toUpperCase(Locale.getDefault()),
                getStatusBackground(status),
                getStatusColor(status)
        );

        statusBadge.setGravity(Gravity.CENTER);
        statusBadge.setTextSize(13);
        statusBadge.setPadding(dp(12), dp(10), dp(12), dp(10));

        content.addView(statusBadge);

        content.addView(createSmallText(
                "Submitted: " + formatDate(submittedAt)
        ));

        // ACCEPT AND REJECT BUTTONS

        if ("Pending".equalsIgnoreCase(status)) {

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
                    new LinearLayout.LayoutParams(
                            0,
                            dp(54),
                            1
                    );

            acceptParams.setMargins(0, 0, dp(7), 0);
            btnAccept.setLayoutParams(acceptParams);

            LinearLayout.LayoutParams rejectParams =
                    new LinearLayout.LayoutParams(
                            0,
                            dp(54),
                            1
                    );

            rejectParams.setMargins(dp(7), 0, 0, 0);
            btnReject.setLayoutParams(rejectParams);

            buttonRow.addView(btnAccept);
            buttonRow.addView(btnReject);

            content.addView(buttonRow);

            btnAccept.setOnClickListener(v ->
                    confirmClaimDecision(claimId, "Accepted")
            );

            btnReject.setOnClickListener(v ->
                    confirmClaimDecision(claimId, "Rejected")
            );
        }

        card.addView(content);
        llMyReports.addView(card);
    }

    // DESCRIPTION BLOCK

    private void addDescriptionBlock(
            LinearLayout parent,
            String heading,
            String description
    ) {

        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(dp(13), dp(12), dp(13), dp(12));

        block.setBackground(createRoundedBackground(
                BACKGROUND, BORDER, 13
        ));

        TextView title = createText(heading, 14, true);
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
        value.setPadding(0, dp(4), 0, 0);
        block.addView(value);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, dp(8), 0, dp(6));
        block.setLayoutParams(params);

        parent.addView(block);
    }

    // CONFIRM CLAIM DECISION

    private void confirmClaimDecision(
            String claimId,
            String decision
    ) {

        String message = decision.equals("Accepted")
                ? "Are you sure you want to accept this ownership claim?"
                : "Are you sure you want to reject this ownership claim?";

        new AlertDialog.Builder(this)
                .setTitle(decision + " Claim")
                .setMessage(message)
                .setPositiveButton("Confirm", (dialog, which) -> {

                    boolean updated =
                            ClaimStorage.updateClaimStatus(
                                    this,
                                    claimId,
                                    decision
                            );

                    if (updated) {

                        Toast.makeText(
                                this,
                                "Claim " + decision.toLowerCase() +
                                        " successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadMyReports();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to update claim status.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }

    // MY OWNERSHIP CLAIM CARD

    private void addClaimCard(
            String itemName,
            String category,
            String location,
            String description,
            String status,
            long submittedAt
    ) {

        CardView card = createCard();
        LinearLayout content = createCardContent();

        content.addView(createText(itemName, 19, true));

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

        content.addView(createBadge(
                "CLAIM: " + status.toUpperCase(Locale.getDefault()),
                getStatusBackground(status),
                getStatusColor(status)
        ));

        content.addView(createSmallText(
                "Submitted: " + formatDate(submittedAt)
        ));

        card.addView(content);
        llMyReports.addView(card);
    }

    // CREATE CARD

    private CardView createCard() {

        CardView card = new CardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(17));

        card.setLayoutParams(cardParams);
        card.setRadius(dp(21));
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
                dp(16),
                dp(16),
                dp(16),
                dp(16)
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
        textView.setTextSize(size);
        textView.setTextColor(TEXT_PRIMARY);
        textView.setIncludeFontPadding(false);
        textView.setLineSpacing(dp(3), 1.0f);

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        textView.setPadding(0, 0, 0, dp(7));

        return textView;
    }

    private TextView createSmallText(String value) {

        TextView textView = createText(value, 14, false);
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
        badge.setPadding(dp(13), dp(9), dp(13), dp(9));

        badge.setBackground(createRoundedBackground(
                backgroundColor,
                backgroundColor,
                22
        ));

        return badge;
    }

    // STATUS COLORS

    private int getStatusColor(String status) {

        if ("ACTIVE".equalsIgnoreCase(status)
                || "Accepted".equalsIgnoreCase(status)
                || "Approved".equalsIgnoreCase(status)
                || "Verified".equalsIgnoreCase(status)) {
            return GREEN;
        }

        if ("Rejected".equalsIgnoreCase(status)) {
            return RED;
        }

        return ORANGE;
    }

    private int getStatusBackground(String status) {

        if ("ACTIVE".equalsIgnoreCase(status)
                || "Accepted".equalsIgnoreCase(status)
                || "Approved".equalsIgnoreCase(status)
                || "Verified".equalsIgnoreCase(status)) {
            return Color.rgb(230, 246, 238);
        }

        if ("Rejected".equalsIgnoreCase(status)) {
            return Color.rgb(255, 239, 237);
        }

        return Color.rgb(255, 247, 229);
    }

    // ACCEPT / REJECT BUTTONS

    private Button createActionButton(
            String title,
            boolean primary
    ) {

        Button button = new Button(this);

        button.setText(title);
        button.setTextSize(15);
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
        background.setCornerRadius(dp(15));

        if (primary) {
            button.setTextColor(Color.WHITE);
            background.setColor(GREEN);
            background.setStroke(dp(1), GREEN);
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
