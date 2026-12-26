package com.example.campusfind;

import android.net.Uri;
import android.os.Bundle;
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

    private ImageView ivPhotoPreview;

    private String photoPath = "";

    private ActivityResultLauncher<String> photoPicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_item);

        initializeViews();
        setupCategories();
        setupPhotoPicker();
        setupInitialReportType();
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
    }

    private void setupCategories() {

        String[] categories = {
                "Select Category",
                "Electronics",
                "Books",
                "Documents",
                "Accessories",
                "Clothing",
                "Other"
        };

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

    private void setupInitialReportType() {

        String reportType = getIntent().getStringExtra("report_type");

        if ("Found".equalsIgnoreCase(reportType)) {
            rgReportType.check(R.id.rb_found);
        } else {
            rgReportType.check(R.id.rb_lost);
        }
    }

    private void setupPhotoPicker() {

        photoPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        saveSelectedPhoto(uri);
                    }
                }
        );

        btnUploadPhoto.setOnClickListener(v ->
                photoPicker.launch("image/*")
        );
    }

    private void saveSelectedPhoto(Uri uri) {

        File photoFile = null;

        try {

            File photoDirectory = new File(
                    getFilesDir(),
                    "item_photos"
            );

            if (!photoDirectory.exists() && !photoDirectory.mkdirs()) {
                throw new Exception("Could not create photo folder");
            }

            photoFile = new File(
                    photoDirectory,
                    UUID.randomUUID() + ".jpg"
            );

            try (
                    InputStream input =
                            getContentResolver().openInputStream(uri);

                    FileOutputStream output =
                            new FileOutputStream(photoFile)
            ) {

                if (input == null) {
                    throw new Exception("Cannot read selected photo");
                }

                byte[] buffer = new byte[8192];
                int length;

                while ((length = input.read(buffer)) != -1) {
                    output.write(buffer, 0, length);
                }
            }

            photoPath = photoFile.getAbsolutePath();

            ivPhotoPreview.setImageBitmap(
                    BitmapFactory.decodeFile(photoPath)
            );

            ivPhotoPreview.setVisibility(View.VISIBLE);

            tvPhotoStatus.setText("Photo selected successfully");

        } catch (Exception e) {

            e.printStackTrace();

            if (photoFile != null && photoFile.exists()) {
                photoFile.delete();
            }

            photoPath = "";

            ivPhotoPreview.setImageDrawable(null);
            ivPhotoPreview.setVisibility(View.GONE);

            tvPhotoStatus.setText("No photo selected");

            Toast.makeText(
                    this,
                    "Unable to load photo. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void setupReportTypeListener() {

        rgReportType.setOnCheckedChangeListener(
                (group, checkedId) -> updateFormText()
        );
    }

    private void updateFormText() {

        int selectedType = rgReportType.getCheckedRadioButtonId();

        if (selectedType == R.id.rb_found) {

            tvReportInstruction.setText(
                    "Provide details about the item you found."
            );

            etDescription.setHint(
                    "Describe the found item and its visible features"
            );

            etLocation.setHint(
                    "Where did you find the item? (e.g. Main Library)"
            );

            etDate.setHint(
                    "When did you find it? (e.g. 17 December 2026)"
            );

            btnSubmitReport.setText("Submit Found Item");

        } else {

            tvReportInstruction.setText(
                    "Provide details about the item you lost."
            );

            etDescription.setHint(
                    "Describe the lost item and its unique features"
            );

            etLocation.setHint(
                    "Where did you lose the item? (e.g. Main Library)"
            );

            etDate.setHint(
                    "When did you lose it? (e.g. 17 December 2026)"
            );

            btnSubmitReport.setText("Submit Lost Item");
        }
    }

    private void setupSubmitButton() {

        btnSubmitReport.setOnClickListener(v -> {

            String name = etItemName.getText().toString().trim();

            String description =
                    etDescription.getText().toString().trim();

            String location = etLocation.getText().toString().trim();

            String date = etDate.getText().toString().trim();

            String category = spCategory.getSelectedItem().toString();

            int selectedType = rgReportType.getCheckedRadioButtonId();

            if (name.isEmpty()) {
                etItemName.setError("Enter item name");
                etItemName.requestFocus();
                return;
            }

            if (spCategory.getSelectedItemPosition() == 0) {
                Toast.makeText(
                        this,
                        "Please select a category",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if (description.isEmpty()) {
                etDescription.setError("Enter item description");
                etDescription.requestFocus();
                return;
            }

            if (location.isEmpty()) {
                etLocation.setError("Enter location");
                etLocation.requestFocus();
                return;
            }

            if (date.isEmpty()) {
                etDate.setError("Enter date");
                etDate.requestFocus();
                return;
            }

            if (selectedType == -1) {
                Toast.makeText(
                        this,
                        "Please select Lost or Found",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String type = selectedType == R.id.rb_lost
                    ? "Lost"
                    : "Found";

            boolean saved = ReportStorage.saveReport(
                    this,
                    name,
                    category,
                    type,
                    location,
                    date,
                    description,
                    photoPath
            );

            if (saved) {

                String message = type.equals("Found")
                        ? "Found report submitted! Awaiting admin approval."
                        : "Lost report submitted successfully!";

                Toast.makeText(
                        this,
                        message,
                        Toast.LENGTH_LONG
                ).show();

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Unable to save report. Please try again.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}
