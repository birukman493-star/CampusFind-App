package com.example.campusfind;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class FoundResponseActivity extends AppCompatActivity {

    private EditText etLocation, etDate, etDescription;
    private TextView tvItemName, tvEvidencePhotoStatus;
    private ImageView ivItemPhoto, ivEvidencePhoto;

    private String itemName;
    private String itemCategory;
    private String itemStatus;
    private String itemLocation;
    private String itemDate;
    private String photoPath;
    private String reportId;

    // Separate photo belonging to the found-item response.
    private String evidencePhotoPath = "";
    private String pendingCameraPhotoPath = "";

    private JSONObject currentUser;
    private JSONObject originalReport;

    private ActivityResultLauncher<String> galleryLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_found_response);

        tvItemName = findViewById(R.id.tv_found_item_name);
        ivItemPhoto = findViewById(R.id.iv_found_item_photo);

        etLocation = findViewById(R.id.et_found_location);
        etDate = findViewById(R.id.et_found_date);
        etDescription = findViewById(R.id.et_found_description);

        ivEvidencePhoto = findViewById(R.id.iv_found_evidence_photo);
        tvEvidencePhotoStatus = findViewById(R.id.tv_evidence_photo_status);

        itemName = getIntent().getStringExtra("item_name");
        itemCategory = getIntent().getStringExtra("item_category");
        itemStatus = getIntent().getStringExtra("item_status");
        itemLocation = getIntent().getStringExtra("item_location");
        itemDate = getIntent().getStringExtra("item_date");
        photoPath = getIntent().getStringExtra("photo_path");
        reportId = getIntent().getStringExtra("report_id");

        currentUser = UserStorage.getCurrentUser(this);

        if (savedInstanceState != null) {
            evidencePhotoPath = savedInstanceState.getString(
                    "evidence_photo_path", ""
            );
            pendingCameraPhotoPath = savedInstanceState.getString(
                    "pending_camera_photo_path", ""
            );
        }

        setupPhotoLaunchers();

        loadOriginalReport();

        displayItemInformation();
        displayItemPhoto();
        displayEvidencePhoto();
        setupDatePicker();

        findViewById(R.id.btn_choose_evidence_gallery)
                .setOnClickListener(v -> openGallery());

        findViewById(R.id.btn_choose_evidence_camera)
                .setOnClickListener(v -> openCamera());

        findViewById(R.id.btn_submit_found_response)
                .setOnClickListener(v -> submitResponse());
    }

    private void setupPhotoLaunchers() {

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        copyGalleryPhoto(uri);
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && !pendingCameraPhotoPath.isEmpty()) {

                        File photoFile = new File(pendingCameraPhotoPath);

                        if (photoFile.exists() && photoFile.length() > 0) {
                            evidencePhotoPath = pendingCameraPhotoPath;
                            displayEvidencePhoto();

                            Toast.makeText(
                                    this,
                                    "Evidence photo captured successfully.",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {
                            evidencePhotoPath = "";
                            Toast.makeText(
                                    this,
                                    "The captured photo could not be found.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } else {
                        if (!pendingCameraPhotoPath.isEmpty()) {
                            new File(pendingCameraPhotoPath).delete();
                        }

                        Toast.makeText(
                                this,
                                "Camera capture cancelled.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    pendingCameraPhotoPath = "";
                }
        );
    }

    private void openGallery() {
        galleryLauncher.launch("image/*");
    }

    private void openCamera() {

        try {
            File photoFile = createEvidencePhotoFile();

            pendingCameraPhotoPath = photoFile.getAbsolutePath();

            Uri photoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    photoFile
            );

            // Opens the phone's default camera application.
            cameraLauncher.launch(photoUri);

        } catch (Exception e) {
            e.printStackTrace();

            Toast.makeText(
                    this,
                    "Unable to open the camera. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private File createEvidencePhotoFile() throws Exception {

        File directory = new File(
                getFilesDir(),
                "evidence_photos"
        );

        if (!directory.exists() && !directory.mkdirs()) {
            throw new Exception("Unable to create photo directory.");
        }

        File photoFile = new File(
                directory,
                "evidence_" + UUID.randomUUID() + ".jpg"
        );

        if (!photoFile.createNewFile()) {
            throw new Exception("Unable to create photo file.");
        }

        return photoFile;
    }

    private void copyGalleryPhoto(Uri sourceUri) {

        File destinationFile = null;

        try {
            destinationFile = createEvidencePhotoFile();

            try (InputStream inputStream =
                         getContentResolver().openInputStream(sourceUri);
                 FileOutputStream outputStream =
                         new FileOutputStream(destinationFile)) {

                if (inputStream == null) {
                    throw new Exception("Unable to read selected photo.");
                }

                byte[] buffer = new byte[8192];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                outputStream.flush();
            }

            if (destinationFile.length() <= 0) {
                throw new Exception("Selected photo is empty.");
            }

            evidencePhotoPath = destinationFile.getAbsolutePath();

            displayEvidencePhoto();

            Toast.makeText(
                    this,
                    "Evidence photo selected successfully.",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            e.printStackTrace();

            if (destinationFile != null) {
                destinationFile.delete();
            }

            Toast.makeText(
                    this,
                    "Unable to select this photo. Please try another one.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void displayEvidencePhoto() {

        Bitmap bitmap = decodeItemPhoto(evidencePhotoPath);

        if (bitmap != null) {
            ivEvidencePhoto.setImageBitmap(bitmap);
            ivEvidencePhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivEvidencePhoto.setPadding(0, 0, 0, 0);

            tvEvidencePhotoStatus.setText(
                    "Evidence photo selected. You can change it before submitting."
            );

        } else {
            ivEvidencePhoto.setImageResource(
                    R.drawable.ic_item_placeholder
            );
            ivEvidencePhoto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivEvidencePhoto.setPadding(dp(12), dp(12), dp(12), dp(12));

            tvEvidencePhotoStatus.setText(
                    "No evidence photo selected. Please add a photo."
            );
        }
    }

    private void loadOriginalReport() {

        if (reportId == null || reportId.trim().isEmpty()) {
            return;
        }

        originalReport = ReportStorage.getReportById(this, reportId);

        if (originalReport == null) {
            return;
        }

        itemName = originalReport.optString("itemName", itemName);
        itemCategory = originalReport.optString(
                "itemCategory",
                itemCategory
        );
        itemStatus = originalReport.optString("reportType", itemStatus);
        itemLocation = originalReport.optString(
                "itemLocation",
                itemLocation
        );
        itemDate = originalReport.optString("itemDate", itemDate);
        photoPath = originalReport.optString("photoPath", photoPath);
    }

    private void displayItemInformation() {

        String itemInfo =
                "Item name: " + safeText(itemName) +
                        "\nCategory: " + safeText(itemCategory) +
                        "\nReport type: " + safeText(itemStatus) +
                        "\nOriginal location: " + safeText(itemLocation) +
                        "\nDate reported: " + safeText(itemDate);

        tvItemName.setText(itemInfo);
    }

    private void displayItemPhoto() {

        Bitmap bitmap = decodeItemPhoto(photoPath);

        if (bitmap != null) {
            ivItemPhoto.setImageBitmap(bitmap);
            ivItemPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivItemPhoto.setPadding(0, 0, 0, 0);
        } else {
            ivItemPhoto.setImageResource(R.drawable.ic_item_placeholder);
            ivItemPhoto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivItemPhoto.setPadding(dp(8), dp(8), dp(8), dp(8));
        }

        ivItemPhoto.setContentDescription(
                "Photo of " + safeText(itemName, "reported item")
        );
    }

    private void setupDatePicker() {

        etDate.setFocusable(false);
        etDate.setClickable(true);
        etDate.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);

                    SimpleDateFormat format =
                            new SimpleDateFormat(
                                    "dd/MM/yyyy",
                                    Locale.getDefault()
                            );

                    etDate.setText(
                            format.format(selectedDate.getTime())
                    );

                    etDate.setError(null);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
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

            while (options.outWidth / options.inSampleSize > 1000
                    || options.outHeight / options.inSampleSize > 1000) {
                options.inSampleSize *= 2;
            }

            options.inJustDecodeBounds = false;

            return BitmapFactory.decodeFile(path, options);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean validateResponse() {

        if (reportId == null || reportId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "The original report could not be identified. Please reopen the item.",
                    Toast.LENGTH_LONG
            ).show();
            return false;
        }

        originalReport = ReportStorage.getReportById(this, reportId);

        if (originalReport == null) {
            Toast.makeText(
                    this,
                    "The original report could not be found.",
                    Toast.LENGTH_LONG
            ).show();
            return false;
        }

        String reportType =
                originalReport.optString("reportType", "");

        if (!"Lost".equalsIgnoreCase(reportType)) {
            Toast.makeText(
                    this,
                    "You can submit a found response only for a Lost item.",
                    Toast.LENGTH_LONG
            ).show();
            return false;
        }

        if (currentUser == null) {
            currentUser = UserStorage.getCurrentUser(this);
        }

        if (currentUser == null) {
            Toast.makeText(
                    this,
                    "Please log in before submitting a response.",
                    Toast.LENGTH_LONG
            ).show();
            return false;
        }

        String userId = currentUser.optString("userId", "");
        String ownerId = originalReport.optString("userId", "");

        if (userId.trim().isEmpty() || ownerId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "The account or report owner could not be identified.",
                    Toast.LENGTH_LONG
            ).show();
            return false;
        }

        if (userId.equals(ownerId)) {
            Toast.makeText(
                    this,
                    "You cannot submit a found response to your own report.",
                    Toast.LENGTH_LONG
            ).show();
            return false;
        }

        return true;
    }

    private void submitResponse() {

        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (location.isEmpty()) {
            etLocation.setError("Please enter where you found the item.");
            etLocation.requestFocus();
            return;
        }

        if (date.isEmpty()) {
            etDate.setError("Please select when you found the item.");
            etDate.requestFocus();
            return;
        }

        // Evidence photo is mandatory for new responses.
        if (evidencePhotoPath.isEmpty()
                || !new File(evidencePhotoPath).exists()) {

            Toast.makeText(
                    this,
                    "Please select or capture an evidence photo before submitting.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (!validateResponse()) {
            return;
        }

        if (alreadySubmitted()) {
            Toast.makeText(
                    this,
                    "You have already submitted a response for this item.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String ownerName =
                originalReport.optString("userName", "the report owner");

        String confirmationMessage =
                "You are submitting a found-item response for:\n\n" +
                        safeText(itemName) +
                        "\n\nFound location: " + location +
                        "\nFound date: " + date +
                        "\nEvidence photo: Attached" +
                        "\n\nYour response will be made available to " +
                        ownerName + " so they can review your information.\n\n" +
                        "Do you want to submit this response?";

        new AlertDialog.Builder(this)
                .setTitle("Confirm Found Item Response")
                .setMessage(confirmationMessage)
                .setPositiveButton("Yes, Submit", (dialog, which) ->
                        saveResponse(location, date, description))
                .setNegativeButton("Review Again", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }

    private boolean alreadySubmitted() {

        try {
            SharedPreferences preferences = getSharedPreferences(
                    "CampusFindResponses",
                    MODE_PRIVATE
            );

            JSONArray responses = new JSONArray(
                    preferences.getString("responses", "[]")
            );

            String userId = currentUser.optString("userId", "");

            for (int i = 0; i < responses.length(); i++) {

                JSONObject existing = responses.optJSONObject(i);

                if (existing == null) {
                    continue;
                }

                String existingReportId =
                        existing.optString("reportId", "");

                String existingUserId =
                        existing.optString("finderId", "");

                // Deliberately includes deleted responses.
                // This preserves the existing duplicate-submission restriction.
                if (reportId.equals(existingReportId)
                        && userId.equals(existingUserId)) {
                    return true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private void saveResponse(
            String location,
            String date,
            String description
    ) {

        try {
            // Recheck ownership before saving.
            if (!validateResponse()) {
                return;
            }

            if (alreadySubmitted()) {
                Toast.makeText(
                        this,
                        "You have already submitted a response for this item.",
                        Toast.LENGTH_LONG
                ).show();
                return;
            }

            if (evidencePhotoPath.isEmpty()
                    || !new File(evidencePhotoPath).exists()) {

                Toast.makeText(
                        this,
                        "The evidence photo is missing. Please select it again.",
                        Toast.LENGTH_LONG
                ).show();
                return;
            }

            SharedPreferences preferences = getSharedPreferences(
                    "CampusFindResponses",
                    MODE_PRIVATE
            );

            JSONArray responses = new JSONArray(
                    preferences.getString("responses", "[]")
            );

            String userId = currentUser.optString("userId", "");
            String fullName = currentUser.optString("fullName", "");
            String email = currentUser.optString("email", "");
            String phone = currentUser.optString("phone", "");

            String ownerId =
                    originalReport.optString("userId", "");

            String ownerName =
                    originalReport.optString("userName", "");

            String ownerEmail =
                    originalReport.optString("userEmail", "");

            JSONObject response = new JSONObject();

            response.put("responseId", UUID.randomUUID().toString());
            response.put("reportId", reportId);

            // Student who found the item.
            response.put("finderId", userId);
            response.put("finderName", fullName);
            response.put("finderEmail", email);
            response.put("finderPhone", phone);

            // Student who originally reported the item as Lost.
            response.put("reportOwnerId", ownerId);
            response.put("reportOwnerName", ownerName);
            response.put("reportOwnerEmail", ownerEmail);

            // Original item details.
            response.put("itemName", itemName);
            response.put("itemCategory", itemCategory);
            response.put("itemStatus", "Lost");
            response.put("itemLocation", itemLocation);
            response.put("itemDate", itemDate);

            // Original Lost item photo remains unchanged.
            response.put("photoPath", photoPath);

            // Separate evidence photo supplied by the finder.
            response.put("evidencePhotoPath", evidencePhotoPath);

            // Information provided by the finder.
            response.put("foundLocation", location);
            response.put("foundDate", date);
            response.put("description", description);

            response.put("status", "PENDING_OWNER_REVIEW");
            response.put("responseStatus", "PENDING_OWNER_REVIEW");
            response.put("submittedAt", System.currentTimeMillis());

            responses.put(response);

            boolean success = preferences.edit()
                    .putString("responses", responses.toString())
                    .commit();

            if (success) {

                String ownerDisplayName = ownerName.trim().isEmpty()
                        ? "the student who reported this item"
                        : ownerName;

                new AlertDialog.Builder(this)
                        .setTitle("Found Response Submitted!")
                        .setMessage(
                                "Your response for \"" +
                                        safeText(itemName) +
                                        "\" has been saved successfully.\n\n" +
                                        "The response is associated with " +
                                        ownerDisplayName +
                                        "'s Lost report. The report owner can " +
                                        "review your found location, details, " +
                                        "and evidence photo in My Reports."
                        )
                        .setPositiveButton("Done", (dialog, which) ->
                                finish())
                        .setCancelable(false)
                        .show();

            } else {
                Toast.makeText(
                        this,
                        "Unable to save your response. Please try again.",
                        Toast.LENGTH_LONG
                ).show();
            }

        } catch (Exception e) {
            e.printStackTrace();

            Toast.makeText(
                    this,
                    "An error occurred while submitting your response.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putString("evidence_photo_path", evidencePhotoPath);
        outState.putString(
                "pending_camera_photo_path",
                pendingCameraPhotoPath
        );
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
