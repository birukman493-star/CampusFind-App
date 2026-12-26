package com.example.campusfind;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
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

    private static final int NAVY = Color.rgb(18, 63, 122);
    private static final int TEXT_PRIMARY = Color.rgb(23, 43, 77);
    private static final int TEXT_SECONDARY = Color.rgb(102, 117, 138);
    private static final int LIGHT_BACKGROUND = Color.rgb(245, 248, 254);
    private static final int BORDER = Color.rgb(226, 232, 240);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        initializeViews();
        setupBottomNavigation();
        setupReportButton();
        loadMyReports();
    }

    private void initializeViews() {
        tvTotalReports = findViewById(R.id.tv_total_reports);
        tvActiveReports = findViewById(R.id.tv_active_reports);
        tvNoReports = findViewById(R.id.tv_no_reports);
        llMyReports = findViewById(R.id.ll_my_reports);

        bottomNavigation = findViewById(R.id.bottom_navigation);
        btnNavReport = findViewById(R.id.btn_nav_report);

        styleSummaryCard(tvTotalReports);
        styleSummaryCard(tvActiveReports);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (llMyReports != null) {
            loadMyReports();
        }
    }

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

    private void setupReportButton() {
        btnNavReport.setOnClickListener(v -> showReportOptions());
    }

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

    private void loadMyReports() {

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

        /*
         * Keep the empty-state TextView attached.
         * removeAllViews() would otherwise remove it permanently.
         */
        llMyReports.removeAllViews();
        llMyReports.addView(tvNoReports);

        // SECTION 1: MY LOST AND FOUND REPORTS

        if (reports.length() > 0) {
            addSectionTitle("My Lost & Found Reports");
        }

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

                addReportCard(
                        itemName,
                        category,
                        type,
                        location,
                        date,
                        status,
                        photoPath
                );

                // SECTION 2: FOUND RESPONSES RECEIVED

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

                if ("Found".equalsIgnoreCase(type)) {

                    JSONArray incomingClaims =
                            ClaimStorage.getClaimsForReport(this, reportId);

                    if (incomingClaims.length() > 0) {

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

                                if ("Pending".equalsIgnoreCase(claimStatus)) {
                                    activeReports++;
                                }

                                addIncomingClaimCard(
                                        itemName,
                                        claimId,
                                        description,
                                        uniqueDetails,
                                        imageUri,
                                        claimStatus,
                                        submittedAt
                                );

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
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
        }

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

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // UPDATE SUMMARY

        tvTotalReports.setText(
                "Total Reports\n" + totalReports
        );

        tvActiveReports.setText(
                "Active Reports\n" + activeReports
        );

        tvNoReports.setVisibility(
                totalReports == 0 ? View.VISIBLE : View.GONE
        );
    }

    // SUMMARY CARD STYLE

    private void styleSummaryCard(TextView textView) {

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(16));
        background.setStroke(dp(1), BORDER);

        textView.setBackground(background);
        textView.setTextColor(NAVY);
        textView.setTextSize(17);
        textView.setTypeface(null, Typeface.BOLD);
        textView.setElevation(dp(2));
    }

    // SECTION HEADING

    private void addSectionTitle(String title) {

        TextView heading = new TextView(this);

        heading.setText(title);
        heading.setTextSize(17);
        heading.setTextColor(NAVY);
        heading.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, dp(18), 0, dp(10));

        heading.setLayoutParams(params);

        llMyReports.addView(heading);
    }

    // INFORMATION MESSAGE

    private void addInfoText(String message) {

        TextView textView = createText(
                message,
                13,
                false
        );

        textView.setTextColor(TEXT_SECONDARY);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(12));
        textView.setLayoutParams(params);

        llMyReports.addView(textView);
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

        if (photoPath != null && !photoPath.isEmpty()) {

            File photoFile = new File(photoPath);

            if (photoFile.exists()) {

                Bitmap bitmap = BitmapFactory.decodeFile(photoPath);

                if (bitmap != null) {

                    ImageView imageView = new ImageView(this);

                    imageView.setImageBitmap(bitmap);
                    imageView.setScaleType(
                            ImageView.ScaleType.CENTER_CROP
                    );

                    LinearLayout.LayoutParams imageParams =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    dp(180)
                            );

                    imageParams.setMargins(0, 0, 0, dp(12));

                    imageView.setLayoutParams(imageParams);
                    imageView.setContentDescription(itemName + " photo");

                    content.addView(imageView);
                }
            }
        }

        content.addView(createText(itemName, 18, true));
        content.addView(createText("Report type: " + type, 14, true));
        content.addView(createText("Category: " + category, 14, false));
        content.addView(createText("Location: " + location, 14, false));
        content.addView(createText("Date: " + date, 13, false));
        content.addView(createStatusText("Status: " + status, status));

        card.addView(content);
        llMyReports.addView(card);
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
                "Finder response: " + itemName, 16, true));

        content.addView(createText(
                "Found location: " + location, 14, false));

        content.addView(createText(
                "Found date: " + date, 14, false));

        content.addView(createText(
                "Additional details: " + description, 14, false));

        content.addView(createStatusText(
                "Response status: " + status, status));

        content.addView(createText(
                "Submitted: " + formatDate(submittedAt), 12, false));

        card.addView(content);
        llMyReports.addView(card);
    }

    // INCOMING CLAIM CARD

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
                "Ownership claim: " + itemName, 17, true));

        content.addView(createText(
                "Ownership explanation: " + description, 14, false));

        content.addView(createText(
                "Unique identifying details: " +
                        (uniqueDetails.isEmpty()
                                ? "Not provided"
                                : uniqueDetails),
                14,
                false
        ));

        // Display claimant's evidence photo

        if (imageUri != null && !imageUri.isEmpty()) {

            try {

                ImageView evidenceImage = new ImageView(this);

                evidenceImage.setImageURI(Uri.parse(imageUri));

                evidenceImage.setScaleType(
                        ImageView.ScaleType.CENTER_CROP
                );

                LinearLayout.LayoutParams imageParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                dp(170)
                        );

                imageParams.setMargins(0, dp(8), 0, dp(12));

                evidenceImage.setLayoutParams(imageParams);
                evidenceImage.setContentDescription(
                        "Claimant ownership evidence"
                );

                content.addView(evidenceImage);

            } catch (Exception e) {
                e.printStackTrace();

                content.addView(createText(
                        "Evidence photo could not be displayed.",
                        13,
                        false
                ));
            }
        }

        content.addView(createStatusText("Claim status: " + status, status));

        content.addView(createText(
                "Submitted: " + formatDate(submittedAt), 12, false));

        // Finder can review pending claims.

        if ("Pending".equalsIgnoreCase(status)) {

            Button btnAccept = createActionButton("Accept Claim", true);
            Button btnReject = createActionButton("Reject Claim", false);

            content.addView(btnAccept);
            content.addView(btnReject);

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

    // CONFIRM ACCEPT OR REJECT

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

        content.addView(createText(itemName, 18, true));

        content.addView(createText(
                "Category: " + category, 14, false));

        content.addView(createText(
                "Location: " + location, 14, false));

        content.addView(createText(
                "Your evidence: " + description, 14, false));

        content.addView(createStatusText("Claim status: " + status, status));

        content.addView(createText(
                "Submitted: " + formatDate(submittedAt), 12, false));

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

        cardParams.setMargins(0, 0, 0, dp(14));

        card.setLayoutParams(cardParams);
        card.setRadius(dp(16));
        card.setCardElevation(dp(2));
        card.setCardBackgroundColor(Color.WHITE);
        card.setUseCompatPadding(false);

        return card;
    }

    // CREATE CARD CONTENT

    private LinearLayout createCardContent() {

        LinearLayout content = new LinearLayout(this);

        content.setOrientation(LinearLayout.VERTICAL);

        content.setPadding(
                dp(16),
                dp(16),
                dp(16),
                dp(12)
        );

        return content;
    }

    // CREATE TEXTVIEW

    private TextView createText(
            String value,
            int size,
            boolean bold
    ) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(TEXT_PRIMARY);

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        textView.setPadding(0, 0, 0, dp(8));

        return textView;
    }

    // STATUS TEXT

    private TextView createStatusText(String value, String status) {

        TextView textView = createText(value, 14, true);

        if ("ACTIVE".equalsIgnoreCase(status)
                || "Accepted".equalsIgnoreCase(status)
                || "Approved".equalsIgnoreCase(status)) {

            textView.setTextColor(Color.rgb(35, 134, 91));

        } else if ("Rejected".equalsIgnoreCase(status)) {

            textView.setTextColor(Color.rgb(214, 69, 69));

        } else {

            textView.setTextColor(Color.rgb(217, 149, 37));
        }

        return textView;
    }

    // ACTION BUTTON

    private Button createActionButton(String title, boolean primary) {

        Button button = new Button(this);

        button.setText(title);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTypeface(null, Typeface.BOLD);

        button.setTextColor(
                primary ? Color.WHITE : NAVY
        );

        GradientDrawable background = new GradientDrawable();

        background.setCornerRadius(dp(12));

        if (primary) {
            background.setColor(NAVY);
        } else {
            background.setColor(Color.WHITE);
            background.setStroke(dp(1), NAVY);
        }

        button.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(48)
                );

        params.setMargins(0, dp(6), 0, dp(4));

        button.setLayoutParams(params);

        return button;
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

    // CONVERT DP TO PIXELS

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}