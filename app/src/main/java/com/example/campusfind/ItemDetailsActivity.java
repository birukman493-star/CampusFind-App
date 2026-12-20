package com.example.campusfind;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.io.File;

public class ItemDetailsActivity extends AppCompatActivity {

    private String reportId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);

        // CONNECT VIEWS

        ImageView ivPhoto = findViewById(R.id.iv_detail_photo);

        TextView tvName = findViewById(R.id.tv_detail_name);
        TextView tvStatus = findViewById(R.id.tv_detail_status);
        TextView tvCategory = findViewById(R.id.tv_detail_category);
        TextView tvLocation = findViewById(R.id.tv_detail_location);
        TextView tvDate = findViewById(R.id.tv_detail_date);
        TextView tvDescription = findViewById(R.id.tv_detail_description);

        MaterialButton btnClaim = findViewById(R.id.btn_claim_item);

        // GET ITEM INFORMATION

        String name = getIntent().getStringExtra("item_name");
        String status = getIntent().getStringExtra("item_status");
        String category = getIntent().getStringExtra("item_category");
        String location = getIntent().getStringExtra("item_location");
        String date = getIntent().getStringExtra("item_date");
        String description = getIntent().getStringExtra("item_description");
        String photoPath = getIntent().getStringExtra("photo_path");

        reportId = getIntent().getStringExtra("report_id");

        // DISPLAY ITEM INFORMATION

        tvName.setText(
                name == null || name.trim().isEmpty()
                        ? "Unnamed Item" : name
        );

        tvStatus.setText(
                status == null ? "ITEM" : status.toUpperCase() + " ITEM"
        );

        tvCategory.setText("Category: " + safeText(category));
        tvLocation.setText("Location: " + safeText(location));
        tvDate.setText("Date reported: " + safeText(date));
        tvDescription.setText(safeText(description));

        // DISPLAY ITEM PHOTO

        Bitmap bitmap = decodeItemPhoto(photoPath);

        if (bitmap != null) {

            ivPhoto.setImageBitmap(bitmap);
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivPhoto.setPadding(0, 0, 0, 0);

        } else {

            ivPhoto.setImageResource(R.drawable.ic_item_placeholder);
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivPhoto.setPadding(dp(70), dp(70), dp(70), dp(70));
        }

        ivPhoto.setContentDescription(
                "Photo of " + (name == null ? "reported item" : name)
        );

        // STYLE STATUS

        boolean isLost = "Lost".equalsIgnoreCase(status);
        boolean isFound = "Found".equalsIgnoreCase(status);

        GradientDrawable statusBackground = new GradientDrawable();
        statusBackground.setCornerRadius(dp(20));

        if (isLost) {

            statusBackground.setColor(0xFFEAF1F8);
            tvStatus.setTextColor(0xFF173B63);

        } else if (isFound) {

            statusBackground.setColor(0xFFE3F3EB);
            tvStatus.setTextColor(0xFF1B6B48);

        } else {

            statusBackground.setColor(0xFFE2E8F0);
            tvStatus.setTextColor(0xFF5A6A80);
        }

        tvStatus.setBackground(statusBackground);

        // CONFIGURE ACTION BUTTON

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
        }
    }

    // ACTION BUTTON

    private void setupActionButton(
            MaterialButton button,
            boolean isLost
    ) {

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

                        // VALIDATE REPORT ID

                        if (reportId == null || reportId.trim().isEmpty()) {

                            Toast.makeText(
                                    ItemDetailsActivity.this,
                                    "Original item report ID is missing. Please open a valid reported item.",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        if (isLost) {

                            // OPEN FOUND RESPONSE SCREEN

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

                            // OPEN SUBMIT CLAIM SCREEN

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

            BitmapFactory.Options options =
                    new BitmapFactory.Options();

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
