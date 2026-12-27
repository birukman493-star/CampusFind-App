package com.example.campusfind;

import android.net.Uri;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

public class ReportItemActivity extends AppCompatActivity {

    private EditText etItemName;
    private EditText etDescription;
    private EditText etLocation;
    private EditText etDate;

    private RadioGroup rgReportType;
    private Spinner spCategory;

    private Button btnSubmitReport;
    private Button btnUploadPhoto;

    private TextView tvReportInstruction;
    private TextView tvPhotoStatus;
    private TextView tvReportTitle;

    private ImageView ivPhotoPreview;

    private String photoPath = "";
    private String reportId = "";

    private boolean isEditMode = false;

    private ActivityResultLauncher<String> photoPicker;

    private final String[] categories = {
            "Select Category",
            "Electronics",
            "Books",
            "Documents",
            "Accessories",
            "Clothing",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_item);

        initializeViews();

        setupCategories();
        setupPhotoPicker();

        isEditMode = getIntent().getBooleanExtra("edit_mode", false);

        if (isEditMode) {
            loadExistingReport();
        } else {
            setupInitialReportType();
        }

        setupReportTypeListener();
        setupSubmitButton();
        updateFormText();
    }

    private void initializeViews() {

        etItemName = findViewById(R.id.et_item_name);
        etDescription = findViewById(R.id.et_item_description);
        etLocation = findViewById(R.id.et_item_location);
        etDate = findViewById(R.id.et_report_date);

        rgReportType = findViewById(R.id.rg_report_type);
        spCategory = findViewById(R.id.sp_category);

        btnSubmitReport = findViewById(R.id.btn_submit_report);
        btnUploadPhoto = findViewById(R.id.btn_upload_item_photo);

        tvReportInstruction = findViewById(R.id.tv_report_instruction);
        tvPhotoStatus = findViewById(R.id.tv_item_photo_status);

        ivPhotoPreview = findViewById(R.id.iv_item_photo_preview);

        // Add this ID to the title TextView in activity_report_item.xml.
        tvReportTitle = findViewById(R.id.tv_report_title);
    }

    private void setupCategories() {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategory.setAdapter(adapter);
    }

    private void setupPhotoPicker() {

        photoPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {

                    if (uri == null) {
                        return;
                    }

                    String savedPath = savePhotoToInternalStorage(uri);

                    if (savedPath != null) {

                        photoPath = savedPath;

                        displaySelectedPhoto();

                        tvPhotoStatus.setText("Photo uploaded successfully");

                        Toast.makeText(
                                this,
                                "Photo selected successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to save the selected photo.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        btnUploadPhoto.setOnClickListener(v ->
                photoPicker.launch("image/*")
        );
    }

    private String savePhotoToInternalStorage(Uri uri) {

        FileOutputStream outputStream = null;
        InputStream inputStream = null;

        try {

            File photoDirectory = new File(
                    getFilesDir(),
                    "item_photos"
            );

            if (!photoDirectory.exists()
                    && !photoDirectory.mkdirs()) {
                return null;
            }

            File destination = new File(
                    photoDirectory,
                    UUID.randomUUID().toString() + ".jpg"
            );

            inputStream = getContentResolver().openInputStream(uri);

            if (inputStream == null) {
                return null;
            }

            outputStream = new FileOutputStream(destination);

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            outputStream.flush();

            return destination.getAbsolutePath();

        } catch (Exception e) {

            e.printStackTrace();
            return null;

        } finally {

            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void setupInitialReportType() {

        String reportType =
                getIntent().getStringExtra("report_type");

        if ("Found".equalsIgnoreCase(reportType)) {

            rgReportType.check(R.id.rb_found);

        } else {

            rgReportType.check(R.id.rb_lost);
        }
    }

    private void setupReportTypeListener() {

        rgReportType.setOnCheckedChangeListener(
                (group, checkedId) -> updateFormText()
        );
    }

    private void loadExistingReport() {

        reportId = getIntent().getStringExtra("edit_report_id");

        if (reportId == null || reportId.trim().isEmpty()) {

            showErrorAndClose("Report ID is missing.");
            return;
        }

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser == null) {

            showErrorAndClose("Please log in first.");
            return;
        }

        String currentUserId =
                currentUser.optString("userId", "");

        JSONObject report =
                ReportStorage.getReportById(this, reportId);

        if (report == null) {

            showErrorAndClose("The report could not be found.");
            return;
        }

        String ownerId = report.optString("userId", "");

        if (currentUserId.trim().isEmpty()
                || !currentUserId.equals(ownerId)) {

            showErrorAndClose(
                    "You are not authorized to edit this report."
            );

            return;
        }

        // Load existing item information.
        etItemName.setText(
                report.optString("itemName", "")
        );

        etDescription.setText(
                report.optString("description", "")
        );

        etLocation.setText(
                report.optString("itemLocation", "")
        );

        etDate.setText(
                report.optString("itemDate", "")
        );

        // Restore category selection.
        String savedCategory =
                report.optString("itemCategory", "");

        setCategorySelection(savedCategory);

        // Preserve the original Lost/Found type.
        String savedType =
                report.optString("reportType", "Lost");

        if ("Found".equalsIgnoreCase(savedType)) {

            rgReportType.check(R.id.rb_found);

        } else {

            rgReportType.check(R.id.rb_lost);
        }

        // Keep the report type unchanged during editing.
        rgReportType.setEnabled(false);

        for (int i = 0; i < rgReportType.getChildCount(); i++) {
            rgReportType.getChildAt(i).setEnabled(false);
        }

        // Keep the existing photo unless a replacement is selected.
        photoPath = report.optString("photoPath", "");

        if (photoPath != null && !photoPath.trim().isEmpty()) {

            displaySelectedPhoto();

            tvPhotoStatus.setText("Current item photo");

        } else {

            ivPhotoPreview.setVisibility(View.GONE);
            tvPhotoStatus.setText("No photo selected");
        }
    }

    private void setCategorySelection(String category) {

        if (category == null) {
            return;
        }

        for (int i = 0; i < categories.length; i++) {

            if (categories[i].equalsIgnoreCase(category.trim())) {

                spCategory.setSelection(i);
                return;
            }
        }

        spCategory.setSelection(0);
    }

    private void displaySelectedPhoto() {

        Bitmap bitmap = decodePhoto(photoPath);

        if (bitmap != null) {

            ivPhotoPreview.setImageBitmap(bitmap);
            ivPhotoPreview.setVisibility(View.VISIBLE);
            ivPhotoPreview.setScaleType(
                    ImageView.ScaleType.CENTER_CROP
            );
        }
    }

    private Bitmap decodePhoto(String path) {

        if (path == null || path.trim().isEmpty()) {
            return null;
        }

        try {

            File file = new File(path);

            if (!file.exists() || !file.isFile()) {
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

    private void updateFormText() {

        if (isEditMode) {

            if (tvReportTitle != null) {
                tvReportTitle.setText("Edit Report");
            }

            tvReportInstruction.setText(
                    "Update the information about your reported item."
            );

            btnSubmitReport.setText("Update Report");

            return;
        }

        if (tvReportTitle != null) {
            tvReportTitle.setText("Create Report");
        }

        int selectedId = rgReportType.getCheckedRadioButtonId();

        if (selectedId == R.id.rb_found) {

            tvReportInstruction.setText(
                    "Provide accurate information about the item you found."
            );

            etLocation.setHint("Where did you find the item?");
            btnSubmitReport.setText("Submit Found Report");

        } else {

            tvReportInstruction.setText(
                    "Provide accurate information about the item you lost."
            );

            etLocation.setHint("Where did you lose the item?");
            btnSubmitReport.setText("Submit Lost Report");
        }
    }

    private void setupSubmitButton() {

        btnSubmitReport.setOnClickListener(v -> submitReport());
    }

    private void submitReport() {

        String name = etItemName.getText().toString().trim();

        String category = spCategory.getSelectedItem() == null
                ? ""
                : spCategory.getSelectedItem().toString();

        String description =
                etDescription.getText().toString().trim();

        String location =
                etLocation.getText().toString().trim();

        String date =
                etDate.getText().toString().trim();

        int selectedId = rgReportType.getCheckedRadioButtonId();

        String type = selectedId == R.id.rb_found
                ? "Found"
                : "Lost";

        // Validate item name.
        if (name.isEmpty()) {
            etItemName.setError("Enter the item name.");
            etItemName.requestFocus();
            return;
        }

        // Validate category.
        if (category.isEmpty()
                || "Select Category".equalsIgnoreCase(category)) {

            Toast.makeText(
                    this,
                    "Please select an item category.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validate description.
        if (description.isEmpty()) {
            etDescription.setError("Enter the item description.");
            etDescription.requestFocus();
            return;
        }

        // Validate location.
        if (location.isEmpty()) {
            etLocation.setError("Enter the item location.");
            etLocation.requestFocus();
            return;
        }

        // Validate date.
        if (date.isEmpty()) {
            etDate.setError("Enter the date.");
            etDate.requestFocus();
            return;
        }

        boolean success;

        if (isEditMode) {

            // Verify ownership again before updating.
            JSONObject currentUser = UserStorage.getCurrentUser(this);

            JSONObject existingReport =
                    ReportStorage.getReportById(this, reportId);

            if (currentUser == null || existingReport == null) {

                Toast.makeText(
                        this,
                        "Unable to update this report.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            String currentUserId =
                    currentUser.optString("userId", "");

            String ownerId =
                    existingReport.optString("userId", "");

            if (currentUserId.isEmpty()
                    || !currentUserId.equals(ownerId)) {

                Toast.makeText(
                        this,
                        "You cannot edit another student's report.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            success = ReportStorage.updateReport(
                    this,
                    reportId,
                    name,
                    category,
                    location,
                    date,
                    description,
                    photoPath
            );

            if (success) {

                Toast.makeText(
                        this,
                        "Report updated successfully.",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            }

        } else {

            // Create a new report.
            success = ReportStorage.saveReport(
                    this,
                    name,
                    category,
                    type,
                    location,
                    date,
                    description,
                    photoPath
            );

            if (success) {

                Toast.makeText(
                        this,
                        "Report submitted successfully.",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            }
        }

        if (!success) {

            Toast.makeText(
                    this,
                    isEditMode
                            ? "Failed to update report."
                            : "Failed to submit report.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void showErrorAndClose(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();

        finish();
    }
}
