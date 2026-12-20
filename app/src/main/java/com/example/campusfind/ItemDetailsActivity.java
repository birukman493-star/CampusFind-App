package com.example.campusfind;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

public class ItemDetailsActivity extends AppCompatActivity {

    private String reportId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);

        TextView tvName = findViewById(R.id.tv_detail_name);
        TextView tvStatus = findViewById(R.id.tv_detail_status);
        TextView tvCategory = findViewById(R.id.tv_detail_category);
        TextView tvLocation = findViewById(R.id.tv_detail_location);
        TextView tvDate = findViewById(R.id.tv_detail_date);

        Button btnClaim = findViewById(R.id.btn_claim_item);

        String name = getIntent().getStringExtra("item_name");
        String status = getIntent().getStringExtra("item_status");
        String category = getIntent().getStringExtra("item_category");
        String location = getIntent().getStringExtra("item_location");
        String date = getIntent().getStringExtra("item_date");

        reportId = getIntent().getStringExtra("report_id");

        tvName.setText(name);
        tvStatus.setText(status + " ITEM");
        tvCategory.setText("Category: " + category);
        tvLocation.setText("Location: " + location);
        tvDate.setText("Date reported: " + date);

        if ("Lost".equalsIgnoreCase(status)) {

            btnClaim.setText("I Found This Item");
            setupActionButton(btnClaim, true);

        } else if ("Found".equalsIgnoreCase(status)) {

            btnClaim.setText("Claim This Item");
            setupActionButton(btnClaim, false);

        } else {

            btnClaim.setEnabled(false);
        }
    }

    private void setupActionButton(Button button, boolean isLost) {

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

                        // Validate report ID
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

                            intent.putExtra("report_id", reportId);

                            startActivity(intent);
                        }
                    })
                    .setNegativeButton("Cancel", (dialog, which) ->
                            dialog.dismiss())
                    .show();
        });
    }
}
