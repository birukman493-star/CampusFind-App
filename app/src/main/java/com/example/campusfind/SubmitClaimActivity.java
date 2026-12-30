
package com.example.campusfind;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.InputStream;

public class SubmitClaimActivity extends AppCompatActivity {

    private EditText etOwnershipDescription;
    private EditText etUniqueDetails;

    private Button btnUploadEvidence;
    private Button btnSubmitClaim;
    private Button btnRemoveEvidence;

    private TextView tvEvidenceFile;
    private TextView tvClaimItemInfo;

    private ImageView ivEvidencePreview;
    private ImageView ivClaimItemPhoto;

    private Uri selectedImageUri;

    private String reportId;
    private String itemPhotoPath = "";

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_claim);

        reportId = getIntent().getStringExtra("report_id");

        initializeViews();

        // Prevent submission until the original report is validated.
        btnSubmitClaim.setEnabled(false);

        displayClaimedItem();
        setupImagePicker();
        setupRemovePhotoButton();
        setupSubmitButton();

        validateOriginalReport();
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

        ivClaimItemPhoto =
                findViewById(R.id.iv_claim_item_photo);
    }

    private void displayClaimedItem() {

        String name = safeText(
                getIntent().getStringExtra("item_name")
        );

        String category = safeText(
                getIntent().getStringExtra("item_category")
        );

        String status = safeText(
                getIntent().getStringExtra("item_status")
        );

        String location = safeText(
                getIntent().getStringExtra("item_location")
        );

        String date = safeText(
                getIntent().getStringExtra("item_date")
        );

        itemPhotoPath = safePath(
                getIntent().getStringExtra("photo_path")
        );

        String itemInfo =
                "Item: " + name +
                        "\nCategory: " + category +
                        "\nStatus: " + status +
                        "\nLocation: " + location +
                        "\nDate reported: " + date;

        tvClaimItemInfo.setText(itemInfo);

        displayOriginalItemPhoto();
    }

    private void displayOriginalItemPhoto() {

        if (itemPhotoPath.isEmpty()) {
            ivClaimItemPhoto.setImageResource(
                    R.drawable.ic_item_placeholder
            );
            return;
        }

        try {

            Bitmap bitmap = null;

            Uri photoUri = Uri.parse(itemPhotoPath);

            if ("content".equals(photoUri.getScheme())
                    || "file".equals(photoUri.getScheme())) {

                try (InputStream inputStream =
                             getContentResolver().openInputStream(photoUri)) {

                    if (inputStream != null) {
                        bitmap = BitmapFactory.decodeStream(inputStream);
                    }
                }

            } else {
                bitmap = BitmapFactory.decodeFile(itemPhotoPath);
            }

            if (bitmap != null) {
                ivClaimItemPhoto.setImageBitmap(bitmap);
            } else {
                ivClaimItemPhoto.setImageResource(
                        R.drawable.ic_item_placeholder
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            ivClaimItemPhoto.setImageResource(
                    R.drawable.ic_item_placeholder
            );
        }
    }

    private void validateOriginalReport() {

        if (reportId == null || reportId.trim().isEmpty()) {

            disableSubmission(
                    "Report ID was not received. Please reopen the item from Browse."
            );

            return;
        }

        reportId = reportId.trim();

        JSONObject originalReport =
                ReportStorage.getReportById(this, reportId);

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser != null) {
            String currentUserId = currentUser.optString("userId", "");
            String ownerId = originalReport.optString("userId", "");

            if (!currentUserId.isEmpty() && currentUserId.equals(ownerId)) {
                disableSubmission(
                        "You cannot submit a claim for an item you reported."
                );
                return;
            }
        }

        if (!isEligibleFoundReport(originalReport)) {
            disableSubmission(
                    "This item is not available for claiming. Only approved Found reports can be claimed."
            );
            return;
        }

        // Use the original report as the trusted source.
        itemPhotoPath = safePath(
                originalReport.optString("photoPath", "")
        );

        displayOriginalItemPhoto();

        btnSubmitClaim.setEnabled(true);
    }

    private boolean isEligibleFoundReport(JSONObject report) {

        if (report == null) {
            return false;
        }

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser != null) {
            String currentUserId = currentUser.optString("userId", "");
            String ownerId = report.optString("userId", "");

            if (!currentUserId.isEmpty() && currentUserId.equals(ownerId)) {
                return false;
            }
        }

        String reportType =
                report.optString("reportType", "");

        String reportStatus =
                report.optString("reportStatus", "");

        return reportType.equalsIgnoreCase("Found")
                && reportStatus.equalsIgnoreCase("APPROVED");
    }

    private void disableSubmission(String message) {

        btnSubmitClaim.setEnabled(false);

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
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
                                        "Evidence photo selected successfully"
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

            ivEvidencePreview.setImageDrawable(null);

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

            if (reportId == null || reportId.trim().isEmpty()) {

                Toast.makeText(
                        this,
                        "Missing original report ID.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            // Recheck the report before showing confirmation.
            JSONObject originalReport =
                    ReportStorage.getReportById(this, reportId);

            if (!isEligibleFoundReport(originalReport)) {

                disableSubmission(
                        "This item is no longer available for claiming."
                );

                return;
            }

            showSubmitConfirmation(
                    description,
                    uniqueDetails
            );
        });
    }

    private void showSubmitConfirmation(
            String description,
            String uniqueDetails) {

        new AlertDialog.Builder(this)
                .setTitle("Confirm Your Claim")
                .setMessage(
                        "Are you sure you want to submit this claim?\n\n" +
                                "Please make sure your ownership information is correct. " +
                                "The finder will be able to review your claim."
                )
                .setNegativeButton("Review Again", (dialog, which) ->
                        dialog.dismiss()
                )
                .setPositiveButton("Submit Claim", (dialog, which) -> {

                    btnSubmitClaim.setEnabled(false);

                    saveClaim(
                            description,
                            uniqueDetails
                    );
                })
                .setCancelable(true)
                .show();
    }

    private void saveClaim(
            String description,
            String uniqueDetails) {

        // Final check immediately before saving.
        JSONObject originalReport =
                ReportStorage.getReportById(this, reportId);

        if (!isEligibleFoundReport(originalReport)) {

            disableSubmission(
                    "This item is no longer available for claiming."
            );

            return;
        }

        String itemName =
                originalReport.optString("itemName", "");

        String itemCategory =
                originalReport.optString("itemCategory", "");

        String itemStatus =
                originalReport.optString("reportType", "Found");

        String itemLocation =
                originalReport.optString("itemLocation", "");

        String itemDate =
                originalReport.optString("itemDate", "");

        itemPhotoPath = safePath(
                originalReport.optString("photoPath", "")
        );

        String evidenceImageUri = selectedImageUri == null
                ? ""
                : selectedImageUri.toString();

        // CORRECTED ARGUMENT ORDER:
        // reportId, item details, photo path, description,
        // unique details, evidence image URI.
        boolean saved = ClaimStorage.saveClaim(
                this,
                reportId,
                itemName,
                itemCategory,
                itemStatus,
                itemLocation,
                itemDate,
                itemPhotoPath,
                description,
                uniqueDetails,
                evidenceImageUri
        );

        if (saved) {

            Toast.makeText(
                    this,
                    "Your claim has been submitted successfully!",
                    Toast.LENGTH_LONG
            ).show();

            finish();

        } else {

            btnSubmitClaim.setEnabled(true);

            Toast.makeText(
                    this,
                    "Unable to save your claim. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private String safeText(String value) {
        return value == null || value.trim().isEmpty()
                ? "Not provided"
                : value.trim();
    }

    private String safePath(String value) {
        return value == null
                ? ""
                : value.trim();
    }
}
