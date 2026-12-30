package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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

import java.io.File;
import java.util.Locale;

public class AdminReportsActivity extends AppCompatActivity {

    private LinearLayout reportsContainer;

    private MaterialButton btnAll;
    private MaterialButton btnPending;
    private MaterialButton btnApproved;
    private MaterialButton btnRejected;

    // Admin bottom navigation
    private LinearLayout navDashboard;
    private LinearLayout navReports;
    private LinearLayout navStudents;
    private LinearLayout navProfile;

    private String selectedFilter = "ALL";

    private final int NAVY = Color.rgb(16, 56, 121);
    private final int LIGHT_BG = Color.rgb(241, 245, 255);
    private final int TEXT_GRAY = Color.rgb(82, 101, 130);
    private final int GREEN = Color.rgb(21, 155, 104);
    private final int RED = Color.rgb(220, 53, 69);
    private final int ORANGE = Color.rgb(230, 145, 30);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports);

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser == null ||
                !"ADMIN".equalsIgnoreCase(
                        currentUser.optString("role", "USER"))) {

            Toast.makeText(
                    this,
                    "Administrator access required.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        initializeViews();
        setupListeners();
        updateFilterButtons();
        loadReports();
    }

    private void initializeViews() {

        reportsContainer = findViewById(R.id.reports_container);

        btnAll = findViewById(R.id.btn_filter_all);
        btnPending = findViewById(R.id.btn_filter_pending);
        btnApproved = findViewById(R.id.btn_filter_approved);
        btnRejected = findViewById(R.id.btn_filter_rejected);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Bottom navigation views
        navDashboard = findViewById(R.id.nav_admin_dashboard);
        navReports = findViewById(R.id.nav_admin_reports);
        navStudents = findViewById(R.id.nav_admin_students);
        navProfile = findViewById(R.id.nav_admin_profile);
    }

    private void setupListeners() {

        btnAll.setOnClickListener(v -> changeFilter("ALL"));
        btnPending.setOnClickListener(v -> changeFilter("PENDING"));
        btnApproved.setOnClickListener(v -> changeFilter("APPROVED"));
        btnRejected.setOnClickListener(v -> changeFilter("REJECTED"));

        // Bottom navigation listeners
        navDashboard.setOnClickListener(v ->
                openAdminPage(AdminDashboardActivity.class)
        );

        // Reports is already the current screen.
        navReports.setOnClickListener(v -> {
            // No navigation needed.
        });

        navStudents.setOnClickListener(v ->
                openAdminPage(AdminManageStudentsActivity.class)
        );

        navProfile.setOnClickListener(v ->
                openAdminPage(AdminProfileActivity.class)
        );
    }

    // Open another admin screen and close the current one.
    private void openAdminPage(Class<?> destination) {

        if (destination == null) {
            return;
        }

        startActivity(
                new android.content.Intent(this, destination)
        );

        finish();
    }

    private void changeFilter(String filter) {

        selectedFilter = filter;

        updateFilterButtons();
        loadReports();
    }

    private void updateFilterButtons() {

        setFilterButton(btnAll, "ALL");
        setFilterButton(btnPending, "PENDING");
        setFilterButton(btnApproved, "APPROVED");
        setFilterButton(btnRejected, "REJECTED");
    }

    private void setFilterButton(
            MaterialButton button,
            String filter) {

        boolean selected = selectedFilter.equals(filter);

        button.setBackgroundTintList(
                ColorStateList.valueOf(
                        selected ? NAVY : Color.WHITE
                )
        );

        button.setTextColor(selected ? Color.WHITE : NAVY);
    }

    // LOAD BOTH LOST AND FOUND REPORTS

    private void loadReports() {

        reportsContainer.removeAllViews();

        JSONArray reports = ReportStorage.getReports(this);

        if (reports == null) {
            reports = new JSONArray();
        }

        int displayedCount = 0;

        for (int i = 0; i < reports.length(); i++) {

            JSONObject report = reports.optJSONObject(i);

            if (report == null) {
                continue;
            }

            String reportType = report.optString(
                    "reportType", ""
            ).trim();

            boolean validType =
                    "Lost".equalsIgnoreCase(reportType)
                            || "Found".equalsIgnoreCase(reportType);

            if (!validType) {
                continue;
            }

            String status = getEffectiveStatus(report);

            if (!"ALL".equals(selectedFilter)
                    && !selectedFilter.equals(status)) {
                continue;
            }

            addReportCard(report);
            displayedCount++;
        }

        if (displayedCount == 0) {

            TextView emptyMessage = createText(
                    getEmptyMessage(),
                    15,
                    TEXT_GRAY,
                    false
            );

            emptyMessage.setGravity(Gravity.CENTER);

            emptyMessage.setPadding(
                    dp(20), dp(45), dp(20), dp(45)
            );

            reportsContainer.addView(emptyMessage);
        }
    }

    // Treat older Lost reports with ACTIVE status as pending review.
    // They must be approved by admin before appearing in Browse.

    private String getEffectiveStatus(JSONObject report) {

        String status = report.optString(
                "reportStatus", "PENDING"
        ).trim().toUpperCase(Locale.ROOT);

        String type = report.optString(
                "reportType", ""
        ).trim();

        if ("Lost".equalsIgnoreCase(type)
                && "ACTIVE".equals(status)) {

            return "PENDING";
        }

        return status;
    }

    private String getEmptyMessage() {

        switch (selectedFilter) {

            case "PENDING":
                return "No pending Lost or Found reports.";

            case "APPROVED":
                return "No approved Lost or Found reports yet.";

            case "REJECTED":
                return "No rejected Lost or Found reports.";

            default:
                return "No Lost or Found submissions available.";
        }
    }

    // FIND STUDENT PHONE NUMBER

    private String getStudentPhone(String userId) {

        if (userId == null || userId.trim().isEmpty()) {
            return "Not available";
        }

        try {

            SharedPreferences prefs = getSharedPreferences(
                    "CampusFindUsers",
                    Context.MODE_PRIVATE
            );

            JSONArray users = new JSONArray(
                    prefs.getString("users", "[]")
            );

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                String savedUserId = user.optString(
                        "userId", ""
                );

                if (userId.equals(savedUserId)) {

                    String phone = user.optString(
                            "phone", ""
                    ).trim();

                    return phone.isEmpty()
                            ? "Not provided"
                            : phone;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Not available";
    }

    // CREATE REPORT CARD

    private void addReportCard(JSONObject report) {

        String reportId = report.optString(
                "reportId", ""
        );

        String reportType = report.optString(
                "reportType", "Unknown"
        );

        String itemName = report.optString(
                "itemName", "Unnamed item"
        );

        String category = report.optString(
                "itemCategory", "Not specified"
        );

        String location = report.optString(
                "itemLocation", "Not specified"
        );

        String date = report.optString(
                "itemDate", "Not specified"
        );

        String description = report.optString(
                "description", "No description provided."
        );

        String studentName = report.optString(
                "userName", "Unknown student"
        );

        String studentEmail = report.optString(
                "userEmail", "No email"
        );

        String userId = report.optString("userId", "");

        String studentPhone = getStudentPhone(userId);

        String photoPath = report.optString(
                "photoPath", ""
        );

        String status = getEffectiveStatus(report);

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
        card.setRadius(dp(18));
        card.setCardElevation(dp(3));
        card.setCardBackgroundColor(Color.WHITE);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(Color.rgb(220, 231, 245));

        LinearLayout content = new LinearLayout(this);

        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
                dp(15), dp(15), dp(15), dp(15)
        );

        card.addView(content);

        // REPORT TYPE AND ITEM NAME

        LinearLayout titleRow = new LinearLayout(this);

        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = createText(
                itemName, 19, NAVY, true
        );

        title.setLayoutParams(
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        titleRow.addView(title);

        TextView typeBadge = createText(
                reportType.toUpperCase(Locale.ROOT),
                10,
                Color.WHITE,
                true
        );

        typeBadge.setGravity(Gravity.CENTER);
        typeBadge.setPadding(
                dp(10), dp(7), dp(10), dp(7)
        );

        typeBadge.setBackground(
                roundedBackground(
                        "Lost".equalsIgnoreCase(reportType)
                                ? RED : GREEN,
                        20
                )
        );

        titleRow.addView(typeBadge);
        content.addView(titleRow);

        // REPORT STATUS

        TextView statusBadge = createText(
                getStatusLabel(status),
                11,
                Color.WHITE,
                true
        );

        statusBadge.setGravity(Gravity.CENTER);
        statusBadge.setPadding(
                dp(10), dp(6), dp(10), dp(6)
        );

        statusBadge.setBackground(
                roundedBackground(getStatusColor(status), 20)
        );

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        statusParams.topMargin = dp(8);
        statusBadge.setLayoutParams(statusParams);

        content.addView(statusBadge);

        // ITEM SUMMARY DETAILS (Always visible)

        addInfo(content, "Category", category);
        addInfo(content, "Location", location);
        addInfo(content, "Date", date);

        // EXPAND / COLLAPSE TOGGLE BUTTON

        MaterialButton btnToggle = new MaterialButton(this);
        btnToggle.setText("Show Details ▼");
        btnToggle.setTransformationMethod(null);
        btnToggle.setTextSize(13);
        btnToggle.setTextColor(NAVY);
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

        // ITEM PHOTO

        addItemImage(detailsContainer, photoPath);

        // DESCRIPTION

        addInfo(detailsContainer, "Description", description);

        // STATUS INFORMATION

        addStatusInformation(detailsContainer, status, reportType);

        // DIVIDER

        View divider = new View(this);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        dividerParams.setMargins(0, dp(12), 0, dp(10));

        divider.setLayoutParams(dividerParams);
        divider.setBackgroundColor(
                Color.rgb(225, 233, 244)
        );

        detailsContainer.addView(divider);

        // STUDENT INFORMATION

        TextView studentHeading = createText(
                "STUDENT INFORMATION",
                12,
                NAVY,
                true
        );

        detailsContainer.addView(studentHeading);

        addInfo(detailsContainer, "Submitted by", studentName);
        addInfo(detailsContainer, "Email", studentEmail);
        addInfo(detailsContainer, "Phone number", studentPhone);

        // APPROVE AND REJECT BUTTONS

        if ("PENDING".equals(status)) {

            LinearLayout actions = new LinearLayout(this);

            actions.setOrientation(LinearLayout.HORIZONTAL);

            LinearLayout.LayoutParams actionParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            dp(48)
                    );

            actionParams.setMargins(0, dp(16), 0, 0);
            actions.setLayoutParams(actionParams);

            MaterialButton approveButton =
                    new MaterialButton(this);

            approveButton.setText("Approve");
            approveButton.setTransformationMethod(null);
            approveButton.setTextColor(Color.WHITE);

            approveButton.setBackgroundTintList(
                    ColorStateList.valueOf(GREEN)
            );

            approveButton.setCornerRadius(dp(12));

            MaterialButton rejectButton =
                    new MaterialButton(this);

            rejectButton.setText("Reject");
            rejectButton.setTransformationMethod(null);
            rejectButton.setTextColor(Color.WHITE);

            rejectButton.setBackgroundTintList(
                    ColorStateList.valueOf(RED)
            );

            rejectButton.setCornerRadius(dp(12));

            LinearLayout.LayoutParams approveParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            1
                    );

            approveParams.setMargins(0, 0, dp(6), 0);
            approveButton.setLayoutParams(approveParams);

            LinearLayout.LayoutParams rejectParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            1
                    );

            rejectParams.setMargins(dp(6), 0, 0, 0);
            rejectButton.setLayoutParams(rejectParams);

            approveButton.setOnClickListener(v ->
                    confirmDecision(
                            reportId,
                            itemName,
                            reportType,
                            "APPROVED"
                    )
            );

            rejectButton.setOnClickListener(v ->
                    confirmDecision(
                            reportId,
                            itemName,
                            reportType,
                            "REJECTED"
                    )
            );

            actions.addView(approveButton);
            actions.addView(rejectButton);

            detailsContainer.addView(actions);
        }

        // DELETE REPORT BUTTON (FOR ALL ADMIN REPORTS)
        MaterialButton deleteReportButton = new MaterialButton(this);
        deleteReportButton.setText("Delete Report");
        deleteReportButton.setTransformationMethod(null);
        deleteReportButton.setTextColor(Color.WHITE);
        deleteReportButton.setBackgroundTintList(ColorStateList.valueOf(RED));
        deleteReportButton.setCornerRadius(dp(12));

        LinearLayout.LayoutParams deleteReportParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
        );
        deleteReportParams.topMargin = dp(12);
        deleteReportButton.setLayoutParams(deleteReportParams);

        deleteReportButton.setOnClickListener(v ->
                confirmDeleteReport(reportId, itemName)
        );
        detailsContainer.addView(deleteReportButton);

        content.addView(detailsContainer);

        btnToggle.setOnClickListener(v -> {
            boolean isVisible = detailsContainer.getVisibility() == View.VISIBLE;
            detailsContainer.setVisibility(isVisible ? View.GONE : View.VISIBLE);
            btnToggle.setText(isVisible ? "Show Details ▼" : "Hide Details ▲");
        });

        reportsContainer.addView(card);
    }

    private void confirmDeleteReport(String reportId, String itemName) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Report?")
                .setMessage("Are you sure you want to delete \"" + itemName + "\"?\n\nIt will permanently disappear from Home and Browse.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = ReportStorage.deleteReportById(this, reportId);
                    if (deleted) {
                        Toast.makeText(this, "Report deleted successfully.", Toast.LENGTH_SHORT).show();
                        loadReports();
                    } else {
                        Toast.makeText(this, "Failed to delete report.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // DISPLAY REPORT IMAGE

    private void addItemImage(
            LinearLayout container,
            String photoPath) {

        ImageView imageView = new ImageView(this);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(190)
                );

        imageParams.setMargins(0, dp(12), 0, dp(8));

        imageView.setLayoutParams(imageParams);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        imageView.setBackground(
                roundedBackground(LIGHT_BG, 12)
        );

        Bitmap bitmap = decodeReportPhoto(photoPath);

        if (bitmap != null) {

            imageView.setImageBitmap(bitmap);
            container.addView(imageView);

        } else {

            TextView noImage = createText(
                    "Item image is not available",
                    13,
                    TEXT_GRAY,
                    false
            );

            noImage.setGravity(Gravity.CENTER);

            noImage.setBackground(
                    roundedBackground(LIGHT_BG, 12)
            );

            LinearLayout.LayoutParams placeholderParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            dp(100)
                    );

            placeholderParams.setMargins(
                    0, dp(12), 0, dp(8)
            );

            noImage.setLayoutParams(placeholderParams);

            container.addView(noImage);
        }
    }

    // DECODE PHOTO

    private Bitmap decodeReportPhoto(String path) {

        if (path == null || path.trim().isEmpty()) {
            return null;
        }

        try {

            File photoFile = new File(path);

            if (!photoFile.exists() || !photoFile.isFile()) {
                return null;
            }

            BitmapFactory.Options options =
                    new BitmapFactory.Options();

            options.inJustDecodeBounds = true;

            BitmapFactory.decodeFile(path, options);

            if (options.outWidth <= 0 || options.outHeight <= 0) {
                return null;
            }

            options.inSampleSize = 1;

            while (options.outWidth / options.inSampleSize > 1200
                    || options.outHeight / options.inSampleSize > 1200) {

                options.inSampleSize *= 2;
            }

            options.inJustDecodeBounds = false;

            return BitmapFactory.decodeFile(path, options);

        } catch (Exception e) {

            e.printStackTrace();
            return null;
        }
    }

    // STATUS INFORMATION

    private void addStatusInformation(
            LinearLayout container,
            String status,
            String reportType) {

        int color = getStatusColor(status);

        String heading;
        String message;

        switch (status) {

            case "APPROVED":

                heading = "Report Approved";

                message = "This " + reportType
                        + " item submission has been accepted by the administrator. "
                        + "It is now eligible to appear in Browse for all students.";

                break;

            case "REJECTED":

                heading = "Report Rejected";

                message = "This " + reportType
                        + " item submission was not accepted by the administrator. "
                        + "It will not appear in Browse.";

                break;

            default:

                heading = "Awaiting Admin Review";

                message = "This " + reportType
                        + " item submission is waiting for administrator verification. "
                        + "Review the item details and student information before approving or rejecting it.";

                break;
        }

        LinearLayout statusBox = new LinearLayout(this);

        statusBox.setOrientation(LinearLayout.VERTICAL);

        statusBox.setPadding(
                dp(12), dp(12), dp(12), dp(12)
        );

        LinearLayout.LayoutParams boxParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        boxParams.setMargins(0, dp(14), 0, 0);
        statusBox.setLayoutParams(boxParams);

        statusBox.setBackground(
                roundedBackgroundWithStroke(
                        Color.rgb(248, 250, 253),
                        color,
                        12
                )
        );

        TextView headingText = createText(
                heading,
                14,
                color,
                true
        );

        TextView messageText = createText(
                message,
                12,
                TEXT_GRAY,
                false
        );

        messageText.setPadding(0, dp(6), 0, 0);

        statusBox.addView(headingText);
        statusBox.addView(messageText);

        container.addView(statusBox);
    }

    private String getStatusLabel(String status) {

        switch (status) {

            case "APPROVED":
                return "APPROVED";

            case "REJECTED":
                return "REJECTED";

            default:
                return "PENDING";
        }
    }

    // INFORMATION ROW

    private void addInfo(
            LinearLayout container,
            String label,
            String value) {

        TextView info = createText(
                label + ": " + value,
                13,
                TEXT_GRAY,
                false
        );

        info.setPadding(0, dp(7), 0, 0);

        container.addView(info);
    }

    // APPROVAL / REJECTION CONFIRMATION

    private void confirmDecision(
            String reportId,
            String itemName,
            String reportType,
            String decision) {

        boolean approving = "APPROVED".equals(decision);

        String title = approving
                ? "Approve " + reportType + " Report?"
                : "Reject " + reportType + " Report?";

        String message;

        if (approving) {

            message = "You are about to approve \""
                    + itemName + "\".\n\n"
                    + "After approval:\n"
                    + "• The submission will be marked APPROVED.\n"
                    + "• All students will be able to see it in Browse.\n"
                    + "• The item can receive ownership claims.";

        } else {

            message = "You are about to reject \""
                    + itemName + "\".\n\n"
                    + "After rejection:\n"
                    + "• The submission will be marked REJECTED.\n"
                    + "• It will not appear in Browse.\n"
                    + "• Students cannot submit claims for this report.";
        }

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss()
                )
                .setPositiveButton(
                        approving ? "Approve" : "Reject",
                        (dialog, which) -> {

                            boolean updated =
                                    ReportStorage.updateReportStatus(
                                            this,
                                            reportId,
                                            decision
                                    );

                            if (updated) {

                                Toast.makeText(
                                        this,
                                        approving
                                                ? reportType + " item approved successfully. It is now available in Browse."
                                                : reportType + " item rejected successfully. It will not appear in Browse.",
                                        Toast.LENGTH_LONG
                                ).show();

                            } else {

                                Toast.makeText(
                                        this,
                                        "Unable to update report. Please check ReportStorage approval rules.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                            loadReports();
                        }
                )
                .show();
    }

    // STATUS COLOR

    private int getStatusColor(String status) {

        switch (status) {

            case "APPROVED":
                return GREEN;

            case "REJECTED":
                return RED;

            default:
                return ORANGE;
        }
    }

    // CREATE TEXT

    private TextView createText(
            String value,
            int size,
            int color,
            boolean bold) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);

        if (bold) {

            textView.setTypeface(
                    Typeface.DEFAULT,
                    Typeface.BOLD
            );
        }

        return textView;
    }

    // ROUNDED BACKGROUND

    private GradientDrawable roundedBackground(
            int color,
            int radius) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private GradientDrawable roundedBackgroundWithStroke(
            int backgroundColor,
            int strokeColor,
            int radius) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), strokeColor);

        return drawable;
    }

    // DP CONVERSION

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (reportsContainer != null) {
            loadReports();
        }
    }
}
