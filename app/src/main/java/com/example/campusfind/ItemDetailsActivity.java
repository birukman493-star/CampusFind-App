package com.example.campusfind;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;

public class ItemDetailsActivity extends AppCompatActivity {

    private String reportId;

    private static final int NAVY = Color.rgb(18, 63, 122);
    private static final int GREEN = Color.rgb(35, 134, 91);
    private static final int RED = Color.rgb(214, 69, 69);

    private String name;
    private String category;
    private String location;
    private String date;
    private String description;
    private String photoPath;
    private String type;
    private String reportStatus;

    private ImageView ivPhoto;
    private TextView tvName;
    private TextView tvStatus;
    private TextView tvCategory;
    private TextView tvLocation;
    private TextView tvDate;
    private TextView tvDescription;
    private TextView tvReportStatus;
    private MaterialButton btnClaim;

    private String currentUserId = "";
    private boolean isOwner = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);

        ivPhoto = findViewById(R.id.iv_detail_photo);

        tvName = findViewById(R.id.tv_detail_name);
        tvStatus = findViewById(R.id.tv_detail_status);
        tvCategory = findViewById(R.id.tv_detail_category);
        tvLocation = findViewById(R.id.tv_detail_location);
        tvDate = findViewById(R.id.tv_detail_date);
        tvDescription = findViewById(R.id.tv_detail_description);
        tvReportStatus = findViewById(R.id.tv_detail_report_status);

        btnClaim = findViewById(R.id.btn_claim_item);

        Intent source = getIntent();

        reportId = source.getStringExtra("report_id");

        name = source.getStringExtra("item_name");
        category = source.getStringExtra("item_category");
        location = source.getStringExtra("item_location");
        date = source.getStringExtra("item_date");
        description = source.getStringExtra("item_description");
        photoPath = source.getStringExtra("photo_path");

        type = source.getStringExtra("item_type");
        reportStatus = source.getStringExtra("report_status");

        if (type == null || type.trim().isEmpty()) {
            type = source.getStringExtra("item_status");
        }

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser != null) {
            currentUserId = currentUser.optString("userId", "");
        }

        loadStoredReportDetails();
        displayReportDetails();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh the report and response state when returning
        // from the response or edit screen.
        if (btnClaim != null) {
            loadStoredReportDetails();
            displayReportDetails();
        }
    }

    private void loadStoredReportDetails() {

        if (reportId == null || reportId.trim().isEmpty()) {
            return;
        }

        JSONObject report = ReportStorage.getReportById(this, reportId);

        if (report == null) {
            return;
        }

        name = report.optString("itemName", name);
        category = report.optString("itemCategory", category);
        location = report.optString("itemLocation", location);
        date = report.optString("itemDate", date);
        description = report.optString("description", description);
        photoPath = report.optString("photoPath", photoPath);

        String storedType = report.optString("reportType", "");

        if (!storedType.trim().isEmpty()) {
            type = storedType;
        }

        reportStatus = report.optString("reportStatus", "");

        String ownerId = report.optString("userId", "");

        isOwner = !currentUserId.isEmpty()
                && currentUserId.equals(ownerId);
    }

    private void displayReportDetails() {

        tvName.setText(safeText(name, "Unnamed Item"));

        boolean isLost = "Lost".equalsIgnoreCase(type);
        boolean isFound = "Found".equalsIgnoreCase(type);

        if (isLost) {
            tvStatus.setText("LOST ITEM");
            styleStatusBadge(
                    tvStatus,
                    Color.rgb(255, 235, 235),
                    RED
            );

        } else if (isFound) {
            tvStatus.setText("FOUND ITEM");
            styleStatusBadge(
                    tvStatus,
                    Color.rgb(226, 245, 235),
                    GREEN
            );

        } else {
            tvStatus.setText("ITEM");
            styleStatusBadge(
                    tvStatus,
                    Color.rgb(232, 238, 247),
                    NAVY
            );
        }

        tvCategory.setText(safeText(category));
        tvLocation.setText(safeText(location));
        tvDate.setText(safeText(date));
        tvDescription.setText(safeText(description));

        tvReportStatus.setText(
                "Report status: " +
                        safeText(reportStatus).replace("_", " ")
        );

        Bitmap bitmap = decodeItemPhoto(photoPath);

        if (bitmap != null) {
            ivPhoto.setImageBitmap(bitmap);
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivPhoto.setPadding(0, 0, 0, 0);
        } else {
            ivPhoto.setImageResource(R.drawable.ic_item_placeholder);
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivPhoto.setPadding(dp(75), dp(75), dp(75), dp(75));
        }

        ivPhoto.setContentDescription(
                "Photo of " + safeText(name, "reported item")
        );

        // The original owner can edit their own report.
        if (isOwner) {
            btnClaim.setVisibility(View.VISIBLE);
            btnClaim.setText("Edit Report");
            btnClaim.setIconResource(R.drawable.ic_detail_action);
            setupButtonStyle();
            btnClaim.setOnClickListener(v -> openEditReport());

            return;
        }

        // Other students must be logged in and the report
        // must have a valid owner before interacting.
        if (currentUserId.isEmpty()) {
            btnClaim.setVisibility(View.VISIBLE);
            btnClaim.setText("Please Log In");
            btnClaim.setEnabled(false);
            btnClaim.setAlpha(0.65f);
            return;
        }

        if (isLost) {

            // Hide the action if this student already responded
            // to this particular Lost report.
            if (hasAlreadyResponded()) {
                btnClaim.setVisibility(View.GONE);
                return;
            }

            btnClaim.setVisibility(View.VISIBLE);
            btnClaim.setText("I Found This Item");
            btnClaim.setIconResource(R.drawable.ic_detail_action);
            setupButtonStyle();
            setupActionButton(true);

        } else if (isFound) {

            btnClaim.setVisibility(View.VISIBLE);
            btnClaim.setText("Claim This Item");
            btnClaim.setIconResource(R.drawable.ic_detail_action);
            setupButtonStyle();
            setupActionButton(false);

        } else {
            btnClaim.setVisibility(View.VISIBLE);
            btnClaim.setEnabled(false);
            btnClaim.setText("Action Unavailable");
            btnClaim.setAlpha(0.65f);
        }
    }

    private boolean hasAlreadyResponded() {

        if (reportId == null || currentUserId.isEmpty()) {
            return false;
        }

        SharedPreferences preferences =
                getSharedPreferences(
                        "CampusFindResponses",
                        MODE_PRIVATE
                );

        String savedResponses =
                preferences.getString("responses", "[]");

        try {
            JSONArray responses = new JSONArray(savedResponses);

            for (int i = 0; i < responses.length(); i++) {

                JSONObject response = responses.optJSONObject(i);

                if (response == null) {
                    continue;
                }

                String responseReportId =
                        response.optString("reportId", "");

                String finderId =
                        response.optString("finderId", "");

                if (reportId.equals(responseReportId)
                        && currentUserId.equals(finderId)) {
                    return true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean canInteractWithReport() {

        if (reportId == null || reportId.trim().isEmpty()) {
            showMessage("Report ID is missing. Please reopen the item.");
            return false;
        }

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser == null) {
            showMessage("Please log in first.");
            return false;
        }

        String userId = currentUser.optString("userId", "");

        if (userId.trim().isEmpty()) {
            showMessage("Unable to identify your account. Please log in again.");
            return false;
        }

        JSONObject report = ReportStorage.getReportById(this, reportId);

        if (report == null) {
            showMessage("This report could not be found.");
            return false;
        }

        String ownerId = report.optString("userId", "");

        if (ownerId.trim().isEmpty()) {
            showMessage("This report has no verified owner account.");
            return false;
        }

        if (userId.equals(ownerId)) {
            showMessage("You cannot respond to your own report.");
            return false;
        }

        return true;
    }

    private void openEditReport() {

        if (!isOwner) {
            showMessage("You can only edit your own reports.");
            return;
        }

        JSONObject report = ReportStorage.getReportById(this, reportId);

        if (report == null
                || !currentUserId.equals(report.optString("userId", ""))) {
            showMessage("You are not authorized to edit this report.");
            return;
        }

        Intent intent = new Intent(
                ItemDetailsActivity.this,
                ReportItemActivity.class
        );

        intent.putExtra("edit_mode", true);
        intent.putExtra("edit_report_id", reportId);

        startActivity(intent);
    }

    private void setupButtonStyle() {

        btnClaim.setEnabled(true);
        btnClaim.setAlpha(1f);

        btnClaim.setBackgroundTintList(
                ColorStateList.valueOf(NAVY)
        );

        btnClaim.setCornerRadius(dp(14));
        btnClaim.setTextColor(Color.WHITE);

        btnClaim.setIconTint(
                ColorStateList.valueOf(Color.WHITE)
        );
    }

    private void setupActionButton(boolean isLost) {

        btnClaim.setOnClickListener(v -> {

            if (!canInteractWithReport()) {
                return;
            }

            if (isLost && hasAlreadyResponded()) {
                btnClaim.setVisibility(View.GONE);
                return;
            }

            if (isLost) {

                new AlertDialog.Builder(ItemDetailsActivity.this)
                        .setTitle("Have You Found This Item?")
                        .setMessage(
                                "You are about to notify the student who " +
                                        "reported this item as LOST.\n\n" +
                                        "Please continue only if you have actually " +
                                        "found this item.\n\n" +
                                        "You will be asked to provide the location " +
                                        "and date where you found it."
                        )
                        .setPositiveButton("Continue", (dialog, which) -> {

                            if (!canInteractWithReport()
                                    || hasAlreadyResponded()) {
                                displayReportDetails();
                                return;
                            }

                            Intent intent = new Intent(
                                    ItemDetailsActivity.this,
                                    FoundResponseActivity.class
                            );

                            passItemInformation(intent);
                            intent.putExtra("report_id", reportId);

                            startActivity(intent);
                        })
                        .setNegativeButton("Cancel", (dialog, which) ->
                                dialog.dismiss())
                        .show();

            } else {

                new AlertDialog.Builder(ItemDetailsActivity.this)
                        .setTitle("Claim This Item")
                        .setMessage(
                                "Do you believe this FOUND item belongs " +
                                        "to you?\n\n" +
                                        "You will need to provide an ownership " +
                                        "description and unique identifying details " +
                                        "so the report owner can verify your claim."
                        )
                        .setPositiveButton("Continue", (dialog, which) -> {

                            if (!canInteractWithReport()) {
                                return;
                            }

                            Intent intent = new Intent(
                                    ItemDetailsActivity.this,
                                    SubmitClaimActivity.class
                            );

                            passItemInformation(intent);
                            intent.putExtra("item_description", description);
                            intent.putExtra("report_id", reportId);

                            startActivity(intent);
                        })
                        .setNegativeButton("Cancel", (dialog, which) ->
                                dialog.dismiss())
                        .show();
            }
        });
    }

    private void passItemInformation(Intent intent) {

        intent.putExtra("item_name", name);
        intent.putExtra("item_category", category);
        intent.putExtra("item_status", type);
        intent.putExtra("report_status", reportStatus);
        intent.putExtra("item_location", location);
        intent.putExtra("item_date", date);
        intent.putExtra("photo_path", photoPath);
    }

    private void styleStatusBadge(
            TextView textView,
            int backgroundColor,
            int textColor
    ) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(backgroundColor);
        background.setCornerRadius(dp(30));

        textView.setBackground(background);
        textView.setTextColor(textColor);
        textView.setTypeface(null, Typeface.BOLD);
    }

    private Bitmap decodeItemPhoto(String path) {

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

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    private String safeText(String value) {
        return safeText(value, "Not provided");
    }

    private String safeText(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }

        return value.trim();
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
