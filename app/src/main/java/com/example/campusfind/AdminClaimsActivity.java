package com.example.campusfind;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminClaimsActivity extends AppCompatActivity {

    private TextView tvAdminClaimsCount;
    private LinearLayout layoutAdminClaimsEmpty;
    private LinearLayout layoutAdminClaimsContainer;
    private ImageView btnBackAdminClaims;

    // Bottom navigation
    private LinearLayout navDashboard;
    private LinearLayout navReports;
    private LinearLayout navStudents;
    private LinearLayout navProfile;

    private final int navy = Color.rgb(25, 45, 90);
    private final int backgroundColor = Color.rgb(241, 245, 255);
    private final int textColor = Color.rgb(45, 55, 75);
    private final int secondaryColor = Color.rgb(110, 120, 140);
    private final int green = Color.rgb(35, 145, 95);
    private final int red = Color.rgb(205, 65, 65);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_claims);

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser == null ||
                !"ADMIN".equalsIgnoreCase(
                        currentUser.optString("role", ""))) {

            Toast.makeText(
                    this,
                    "Admin access required.",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(
                    AdminClaimsActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }

        initializeViews();
        setupNavigation();

        btnBackAdminClaims.setOnClickListener(v -> finish());

        loadPendingClaims();
    }

    // INITIALIZE VIEWS

    private void initializeViews() {

        tvAdminClaimsCount =
                findViewById(R.id.tv_admin_claims_count);

        layoutAdminClaimsEmpty =
                findViewById(R.id.layout_admin_claims_empty);

        layoutAdminClaimsContainer =
                findViewById(R.id.layout_admin_claims_container);

        btnBackAdminClaims =
                findViewById(R.id.btn_back_admin_claims);

        navDashboard = findViewById(R.id.nav_admin_dashboard);
        navReports = findViewById(R.id.nav_admin_reports);
        navStudents = findViewById(R.id.nav_admin_students);
        navProfile = findViewById(R.id.nav_admin_profile);
    }

    // BOTTOM NAVIGATION

    private void setupNavigation() {

        navDashboard.setOnClickListener(v ->
                openAdminPage(AdminDashboardActivity.class));

        navReports.setOnClickListener(v ->
                openAdminPage(AdminReportsActivity.class));

        navStudents.setOnClickListener(v ->
                openAdminPage(AdminManageStudentsActivity.class));

        navProfile.setOnClickListener(v ->
                openAdminPage(AdminProfileActivity.class));
    }

    private void openAdminPage(Class<?> destination) {

        Intent intent = new Intent(
                AdminClaimsActivity.this,
                destination
        );

        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (layoutAdminClaimsContainer != null) {
            loadPendingClaims();
        }
    }

    // LOAD PENDING CLAIMS

    private void loadPendingClaims() {

        layoutAdminClaimsContainer.removeAllViews();

        JSONArray pendingClaims =
                ClaimStorage.getClaimsPendingAdminReview(this);

        int count = pendingClaims.length();

        tvAdminClaimsCount.setText(
                count + (count == 1
                        ? " pending claim"
                        : " pending claims")
        );

        if (count == 0) {
            layoutAdminClaimsEmpty.setVisibility(View.VISIBLE);
            return;
        }

        layoutAdminClaimsEmpty.setVisibility(View.GONE);

        for (int i = 0; i < count; i++) {

            JSONObject claim = pendingClaims.optJSONObject(i);

            if (claim == null) {
                continue;
            }

            addClaimCard(claim);
        }
    }

    // CREATE CLAIM CARD

    private void addClaimCard(JSONObject claim) {

        String claimId = claim.optString("claimId", "");

        String itemName = claim.optString(
                "itemName", "Unknown item"
        );

        String category = claim.optString(
                "itemCategory", "Not provided"
        );

        String location = claim.optString(
                "itemLocation", "Not provided"
        );

        String itemDate = claim.optString(
                "itemDate", "Not provided"
        );

        String claimantName = claim.optString(
                "claimantName", "Unknown claimant"
        );

        String claimantEmail = claim.optString(
                "claimantEmail", "Not provided"
        );

        String description = claim.optString(
                "description", "Not provided"
        );

        String uniqueDetails = claim.optString(
                "uniqueDetails", "Not provided"
        );

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                dp(16), dp(8), dp(16), dp(12)
        );

        card.setLayoutParams(cardParams);
        card.setRadius(dp(14));
        card.setCardElevation(dp(3));
        card.setCardBackgroundColor(Color.WHITE);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(Color.rgb(225, 230, 240));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(16));

        card.addView(content);

        // Claim status

        TextView status = new TextView(this);
        status.setText("WAITING FOR FINAL ADMIN REVIEW");
        status.setTextColor(navy);
        status.setTextSize(11);
        status.setTypeface(null, Typeface.BOLD);
        status.setPadding(dp(10), dp(7), dp(10), dp(7));

        GradientDrawable statusBackground =
                new GradientDrawable();

        statusBackground.setColor(
                Color.rgb(235, 240, 255)
        );

        statusBackground.setCornerRadius(dp(20));
        status.setBackground(statusBackground);

        status.setGravity(Gravity.CENTER);
        status.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        content.addView(status);

        // Load associated Found report
        JSONObject foundReport = ReportStorage.getReportById(this, claim.optString("reportId"));
        String finderName = foundReport != null ? foundReport.optString("userName", "Not provided") : "Not provided";
        String finderEmail = foundReport != null ? foundReport.optString("userEmail", "Not provided") : "Not provided";
        String finderPhone = "Not provided";
        if (foundReport != null) {
            JSONObject publicFinder = UserStorage.getPublicUserById(this, foundReport.optString("userId"));
            if (publicFinder != null) {
                finderPhone = publicFinder.optString("phone", "Not provided");
            }
        }

        String claimantPhone = claim.optString("claimantPhone", "");
        if (claimantPhone.isEmpty()) {
            JSONObject publicClaimant = UserStorage.getPublicUserById(this, claim.optString("claimantId"));
            if (publicClaimant != null) {
                claimantPhone = publicClaimant.optString("phone", "Not provided");
            }
        }

        // Item information (Essential - always visible)

        addSectionTitle(content, "Item Information");

        addInfoRow(content, "Item name", itemName);
        addInfoRow(content, "Category", category);
        addInfoRow(content, "Location", location);
        addInfoRow(content, "Date", itemDate);

        // TOGGLE BUTTON

        MaterialButton btnToggle = new MaterialButton(this);
        btnToggle.setText("Show Details ▼");
        btnToggle.setTransformationMethod(null);
        btnToggle.setTextSize(13);
        btnToggle.setTextColor(navy);
        btnToggle.setBackgroundTintList(ColorStateList.valueOf(Color.rgb(235, 243, 255)));
        btnToggle.setCornerRadius(dp(8));

        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(40)
        );
        toggleParams.topMargin = dp(12);
        btnToggle.setLayoutParams(toggleParams);
        content.addView(btnToggle);

        // DETAILS CONTAINER (Hidden by default)

        LinearLayout detailsContainer = new LinearLayout(this);
        detailsContainer.setOrientation(LinearLayout.VERTICAL);
        detailsContainer.setVisibility(View.GONE);

        addDivider(detailsContainer);

        // Finder information

        addSectionTitle(detailsContainer, "Finder Information");

        addInfoRow(detailsContainer, "Finder name", finderName);
        addInfoRow(detailsContainer, "Email", finderEmail);
        addInfoRow(detailsContainer, "Phone number", finderPhone);

        addDivider(detailsContainer);

        // Claimant information

        addSectionTitle(detailsContainer, "Claimant Information");

        addInfoRow(detailsContainer, "Claimant name", claimantName);
        addInfoRow(detailsContainer, "Email", claimantEmail);
        addInfoRow(detailsContainer, "Phone number", claimantPhone);

        addDivider(detailsContainer);

        // Claim evidence

        addSectionTitle(detailsContainer, "Claim Details");

        addInfoRow(detailsContainer, "Description", description);
        addInfoRow(detailsContainer, "Unique details", uniqueDetails);

        addDivider(detailsContainer);

        TextView confirmationInfo = new TextView(this);
        confirmationInfo.setText(
                "Finder decision: Accepted\n" +
                        "Claimant confirmation: Confirmed"
        );
        confirmationInfo.setTextColor(green);
        confirmationInfo.setTextSize(13);
        confirmationInfo.setTypeface(null, Typeface.BOLD);
        confirmationInfo.setLineSpacing(dp(4), 1f);

        detailsContainer.addView(confirmationInfo);

        // Decision buttons

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER);
        buttons.setPadding(0, dp(18), 0, 0);

        MaterialButton rejectButton = new MaterialButton(this);
        rejectButton.setText("Reject");
        rejectButton.setTextColor(Color.WHITE);
        rejectButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(red)
        );
        rejectButton.setCornerRadius(dp(9));

        MaterialButton approveButton = new MaterialButton(this);
        approveButton.setText("Approve");
        approveButton.setTextColor(Color.WHITE);
        approveButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(green)
        );
        approveButton.setCornerRadius(dp(9));

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        0,
                        dp(48),
                        1
                );

        buttonParams.setMargins(dp(4), 0, dp(4), 0);

        buttons.addView(rejectButton, buttonParams);
        buttons.addView(approveButton, buttonParams);

        detailsContainer.addView(buttons);

        rejectButton.setOnClickListener(v ->
                showDecisionConfirmation(
                        claimId,
                        "Rejected"
                )
        );

        approveButton.setOnClickListener(v ->
                showDecisionConfirmation(
                        claimId,
                        "Approved"
                )
        );

        content.addView(detailsContainer);

        btnToggle.setOnClickListener(v -> {
            boolean isVisible = detailsContainer.getVisibility() == View.VISIBLE;
            detailsContainer.setVisibility(isVisible ? View.GONE : View.VISIBLE);
            btnToggle.setText(isVisible ? "Show Details ▼" : "Hide Details ▲");
        });

        layoutAdminClaimsContainer.addView(card);
    }

    // SECTION TITLE

    private void addSectionTitle(
            LinearLayout parent,
            String title
    ) {

        TextView textView = new TextView(this);

        textView.setText(title);
        textView.setTextColor(navy);
        textView.setTextSize(15);
        textView.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dp(12);
        params.bottomMargin = dp(8);

        textView.setLayoutParams(params);

        parent.addView(textView);
    }

    // INFORMATION ROW

    private void addInfoRow(
            LinearLayout parent,
            String label,
            String value
    ) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(5), 0, dp(5));

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(secondaryColor);
        labelView.setTextSize(12);

        TextView valueView = new TextView(this);
        valueView.setText(
                value == null || value.trim().isEmpty()
                        ? "Not provided"
                        : value
        );
        valueView.setTextColor(textColor);
        valueView.setTextSize(14);
        valueView.setTypeface(null, Typeface.BOLD);

        row.addView(labelView);
        row.addView(valueView);

        parent.addView(row);
    }

    // DIVIDER

    private void addDivider(LinearLayout parent) {

        View divider = new View(this);

        divider.setBackgroundColor(
                Color.rgb(230, 234, 242)
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        params.topMargin = dp(10);
        params.bottomMargin = dp(5);

        divider.setLayoutParams(params);

        parent.addView(divider);
    }

    // CONFIRM ADMIN DECISION

    private void showDecisionConfirmation(
            String claimId,
            String decision
    ) {

        String message;

        if ("Approved".equals(decision)) {
            message =
                    "Are you sure you want to approve this claim?\n\n" +
                            "The Found report will be marked as CLAIMED and " +
                            "removed from Home and Browse.";
        } else {
            message =
                    "Are you sure you want to reject this claim?\n\n" +
                            "The Found report will remain available.";
        }

        new AlertDialog.Builder(this)
                .setTitle(decision + " Claim")
                .setMessage(message)
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss()
                )
                .setPositiveButton(
                        decision,
                        (dialog, which) ->
                                makeAdminDecision(claimId, decision)
                )
                .show();
    }

    // SAVE ADMIN DECISION

    private void makeAdminDecision(
            String claimId,
            String decision
    ) {

        boolean success =
                ClaimStorage.updateAdminDecision(
                        this,
                        claimId,
                        decision
                );

        if (success) {

            Toast.makeText(
                    this,
                    "Claim " + decision.toLowerCase() + " successfully.",
                    Toast.LENGTH_LONG
            ).show();

            loadPendingClaims();

        } else {

            Toast.makeText(
                    this,
                    "Could not update the claim. Please refresh and try again.",
                    Toast.LENGTH_LONG
            ).show();

            loadPendingClaims();
        }
    }

    // DP CONVERSION

    private int dp(float value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}
