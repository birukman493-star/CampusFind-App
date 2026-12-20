package com.example.campusfind;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class SubmitClaimActivity extends AppCompatActivity {

    private EditText etOwnershipDescription;
    private EditText etUniqueDetails;

    private Button btnUploadEvidence;
    private Button btnSubmitClaim;
    private Button btnRemoveEvidence;

    private TextView tvEvidenceFile;
    private TextView tvClaimItemInfo;

    private ImageView ivEvidencePreview;

    private Uri selectedImageUri;

    private String reportId;

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_claim);

        // Receive the original report ID
        reportId = getIntent().getStringExtra("report_id");

        initializeViews();

        displayClaimedItem();

        setupImagePicker();
        setupRemovePhotoButton();
        setupSubmitButton();

        if (reportId == null || reportId.trim().isEmpty()) {

            btnSubmitClaim.setEnabled(false);

            Toast.makeText(
                    this,
                    "Report ID was not received. Please reopen the item from Browse.",
                    Toast.LENGTH_LONG
            ).show();

        } else {

            reportId = reportId.trim();

            JSONObject originalReport =
                    ReportStorage.getReportById(this, reportId);

            if (originalReport == null) {

                btnSubmitClaim.setEnabled(false);

                Toast.makeText(
                        this,
                        "The original report could not be found.",
                        Toast.LENGTH_LONG
                ).show();

            } else if (!originalReport.optString("reportType")
                    .equalsIgnoreCase("Found")) {

                btnSubmitClaim.setEnabled(false);

                Toast.makeText(
                        this,
                        "You can only claim a Found item.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void initializeViews() {

        etOwnershipDescription =
                findViewById(R.id.et_ownership_description);

        etUniqueDetails =
                findViewById(R.id.et_unique_details);

        btnUploadEvidence =
                findViewById(R.id.btn_upload_evidence);

        btnSubmitClaim =
                findViewById(R.id.btn_submit_claim);

        btnRemoveEvidence =
                findViewById(R.id.btn_remove_evidence);

        tvEvidenceFile =
                findViewById(R.id.tv_evidence_file);

        ivEvidencePreview =
                findViewById(R.id.iv_evidence_preview);

        tvClaimItemInfo =
                findViewById(R.id.tv_claim_item_info);
    }

    private void displayClaimedItem() {

        String name = getIntent().getStringExtra("item_name");
        String category = getIntent().getStringExtra("item_category");
        String status = getIntent().getStringExtra("item_status");
        String location = getIntent().getStringExtra("item_location");
        String date = getIntent().getStringExtra("item_date");

        String itemInfo =
                "Claiming: " + name +
                        "\nCategory: " + category +
                        "\nStatus: " + status +
                        "\nLocation: " + location +
                        "\nDate reported: " + date;

        tvClaimItemInfo.setText(itemInfo);
    }

    private void setupImagePicker() {

        imagePickerLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.GetContent(),
                        uri -> {

                            if (uri != null) {

                                selectedImageUri = uri;

                                ivEvidencePreview.setImageURI(uri);

                                ivEvidencePreview.setVisibility(
                                        ImageView.VISIBLE
                                );

                                btnRemoveEvidence.setVisibility(
                                        Button.VISIBLE
                                );

                                tvEvidenceFile.setText(
                                        "Photo selected successfully"
                                );
                            }
                        }
                );

        btnUploadEvidence.setOnClickListener(v ->
                imagePickerLauncher.launch("image/*")
        );
    }

    private void setupRemovePhotoButton() {

        btnRemoveEvidence.setOnClickListener(v -> {

            selectedImageUri = null;

            ivEvidencePreview.setImageURI(null);

            ivEvidencePreview.setVisibility(ImageView.GONE);

            btnRemoveEvidence.setVisibility(Button.GONE);

            tvEvidenceFile.setText("No photo selected");
        });
    }

    private void setupSubmitButton() {

        btnSubmitClaim.setOnClickListener(v -> {

            String description =
                    etOwnershipDescription.getText()
                            .toString().trim();

            String uniqueDetails =
                    etUniqueDetails.getText()
                            .toString().trim();

            if (description.isEmpty()) {

                etOwnershipDescription.setError(
                        "Please explain how you identify this item"
                );

                etOwnershipDescription.requestFocus();
                return;
            }

            // Validate the original report ID
            if (reportId == null || reportId.trim().isEmpty()) {

                Toast.makeText(
                        this,
                        "Missing original report ID. Reopen the item from Browse.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            // Verify the original report still exists
            JSONObject originalReport =
                    ReportStorage.getReportById(this, reportId);

            if (originalReport == null ||
                    !originalReport.optString("reportType")
                            .equalsIgnoreCase("Found")) {

                Toast.makeText(
                        this,
                        "Original Found report not found. Cannot submit claim.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            String itemName =
                    getIntent().getStringExtra("item_name");

            String itemCategory =
                    getIntent().getStringExtra("item_category");

            String itemStatus =
                    getIntent().getStringExtra("item_status");

            String itemLocation =
                    getIntent().getStringExtra("item_location");

            String itemDate =
                    getIntent().getStringExtra("item_date");

            String imageUri = selectedImageUri == null
                    ? ""
                    : selectedImageUri.toString();

            boolean saved = ClaimStorage.saveClaim(
                    this,
                    itemName,
                    itemCategory,
                    itemStatus,
                    itemLocation,
                    itemDate,
                    description,
                    uniqueDetails,
                    imageUri,
                    reportId
            );

            if (saved) {

                Toast.makeText(
                        this,
                        "Your claim has been saved successfully!",
                        Toast.LENGTH_LONG
                ).show();

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Unable to save your claim. Please try again.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}
