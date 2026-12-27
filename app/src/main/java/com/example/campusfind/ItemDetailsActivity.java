package com.example.campusfind;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.io.File;

public class ItemDetailsActivity extends AppCompatActivity {

    private String reportId;

    private static final int NAVY = Color.rgb(18, 63, 122);
    private static final int BLUE = Color.rgb(21, 87, 184);
    private static final int TEXT_PRIMARY = Color.rgb(23, 43, 77);
    private static final int TEXT_SECONDARY = Color.rgb(102, 117, 138);
    private static final int BORDER = Color.rgb(226, 232, 240);
    private static final int BACKGROUND = Color.rgb(243, 246, 255);
    private static final int GREEN = Color.rgb(35, 134, 91);
    private static final int RED = Color.rgb(214, 69, 69);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);

        ImageView ivPhoto = findViewById(R.id.iv_detail_photo);

        TextView tvName = findViewById(R.id.tv_detail_name);
        TextView tvStatus = findViewById(R.id.tv_detail_status);
        TextView tvCategory = findViewById(R.id.tv_detail_category);
        TextView tvLocation = findViewById(R.id.tv_detail_location);
        TextView tvDate = findViewById(R.id.tv_detail_date);
        TextView tvDescription = findViewById(R.id.tv_detail_description);
        TextView tvReportStatus = findViewById(R.id.tv_detail_report_status);

        MaterialButton btnClaim = findViewById(R.id.btn_claim_item);

        Intent source = getIntent();

        String name = source.getStringExtra("item_name");
        String category = source.getStringExtra("item_category");
        String location = source.getStringExtra("item_location");
        String date = source.getStringExtra("item_date");
        String description = source.getStringExtra("item_description");
        String photoPath = source.getStringExtra("photo_path");

        // Correctly identify Lost or Found.
        String type = source.getStringExtra("item_type");

        // Fallback for screens that still pass item_status as Lost/Found.
        if (type == null || type.trim().isEmpty()) {
            String oldValue = source.getStringExtra("item_status");

            if ("Lost".equalsIgnoreCase(oldValue)
                    || "Found".equalsIgnoreCase(oldValue)) {
                type = oldValue;
            }
        }

        // Actual database report status.
        String reportStatus = source.getStringExtra("item_status");

        reportId = source.getStringExtra("report_id");

        boolean isLost = "Lost".equalsIgnoreCase(type);
        boolean isFound = "Found".equalsIgnoreCase(type);

        // ITEM NAME
        tvName.setText(
                name == null || name.trim().isEmpty()
                        ? "Unnamed Item" : name
        );

        // ITEM TYPE BADGE
        if (isLost) {
            tvStatus.setText("LOST ITEM");
            styleStatusBadge(tvStatus, Color.rgb(255, 235, 235), RED);

        } else if (isFound) {
            tvStatus.setText("FOUND ITEM");
            styleStatusBadge(tvStatus, Color.rgb(226, 245, 235), GREEN);

        } else {
            tvStatus.setText("ITEM");
            styleStatusBadge(tvStatus, Color.rgb(232, 238, 247), NAVY);
        }

        // ITEM INFORMATION
        tvCategory.setText(safeText(category));
        tvLocation.setText(safeText(location));
        tvDate.setText(safeText(date));
        tvDescription.setText(safeText(description));

        // DATABASE STATUS
        tvReportStatus.setText(
                "Report status: " + safeText(reportStatus)
                        .replace("_", " ")
        );

        // ITEM PHOTO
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
                "Photo of " + (name == null ? "reported item" : name)
        );

        // ACTION BUTTON
        if (isLost) {
            btnClaim.setText("I Found This Item");
            btnClaim.setIconResource(R.drawable.ic_detail_action);
            setupActionButton(btnClaim, true);

        } else if (isFound) {
            btnClaim.setText("Claim This Item");
            btnClaim.setIconResource(R.drawable.ic_detail_action);
            setupActionButton(btnClaim, false);

        } else {
            btnClaim.setEnabled(false);
            btnClaim.setText("Action Unavailable");
            btnClaim.setAlpha(0.65f);
        }
    }

    // STATUS BADGE DESIGN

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

    // ACTION BUTTON

    private void setupActionButton(
            MaterialButton button,
            boolean isLost
    ) {
        button.setEnabled(true);
        button.setAlpha(1f);
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(NAVY)
        );
        button.setCornerRadius(dp(14));
        button.setTextColor(Color.WHITE);
        button.setIconTint(
                android.content.res.ColorStateList.valueOf(Color.WHITE)
        );

        String title = isLost
                ? "I Found This Item"
                : "Claim This Item";

        String message = isLost
                ? "Have you found this item? Submit a response to inform its owner."
                : "Are you sure you want to claim this item? You will need to provide ownership evidence.";

        String positiveText = isLost
                ? "Yes, I Found It"
                : "Yes, Claim";

        button.setOnClickListener(v -> {

            new AlertDialog.Builder(ItemDetailsActivity.this)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(positiveText, (dialog, which) -> {

                        if (reportId == null || reportId.trim().isEmpty()) {
                            Toast.makeText(
                                    ItemDetailsActivity.this,
                                    "Original item report ID is missing. Please open a valid reported item.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        if (isLost) {

                            Intent intent = new Intent(
                                    ItemDetailsActivity.this,
                                    FoundResponseActivity.class
                            );

                            intent.putExtra(
                                    "item_name",
                                    getIntent().getStringExtra("item_name")
                            );

                            intent.putExtra("report_id", reportId);

                            startActivity(intent);

                        } else {

                            Intent intent = new Intent(
                                    ItemDetailsActivity.this,
                                    SubmitClaimActivity.class
                            );

                            intent.putExtra(
                                    "item_name",
                                    getIntent().getStringExtra("item_name")
                            );

                            intent.putExtra(
                                    "item_category",
                                    getIntent().getStringExtra("item_category")
                            );

                            intent.putExtra(
                                    "item_status",
                                    getIntent().getStringExtra("item_status")
                            );

                            intent.putExtra(
                                    "item_location",
                                    getIntent().getStringExtra("item_location")
                            );

                            intent.putExtra(
                                    "item_date",
                                    getIntent().getStringExtra("item_date")
                            );

                            intent.putExtra(
                                    "item_description",
                                    getIntent().getStringExtra("item_description")
                            );

                            intent.putExtra("report_id", reportId);

                            startActivity(intent);
                        }
                    })
                    .setNegativeButton("Cancel", (dialog, which) ->
                            dialog.dismiss())
                    .show();
        });
    }

    // LOAD ITEM PHOTO

    private Bitmap decodeItemPhoto(String photoPath) {

        if (photoPath == null || photoPath.trim().isEmpty()) {
            return null;
        }

        try {
            File photoFile = new File(photoPath);

            if (!photoFile.exists() || !photoFile.isFile()) {
                return null;
            }

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;

            BitmapFactory.decodeFile(photoPath, options);

            if (options.outWidth <= 0 || options.outHeight <= 0) {
                return null;
            }

            options.inSampleSize = 1;

            while (options.outWidth / options.inSampleSize > 1200
                    || options.outHeight / options.inSampleSize > 1200) {
                options.inSampleSize *= 2;
            }

            options.inJustDecodeBounds = false;

            return BitmapFactory.decodeFile(photoPath, options);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // SAFE TEXT

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "Not provided";
        }

        return value;
    }

    // DP CONVERSION

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}