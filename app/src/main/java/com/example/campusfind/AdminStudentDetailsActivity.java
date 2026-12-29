package com.example.campusfind;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

import java.util.Locale;

public class AdminStudentDetailsActivity extends AppCompatActivity {

    private static final int NAVY = Color.rgb(16, 56, 121);
    private static final int GREEN = Color.rgb(21, 155, 104);
    private static final int RED = Color.rgb(220, 53, 69);

    private TextView tvStudentAvatar;
    private TextView tvStudentName;
    private TextView tvStudentRole;
    private TextView tvStudentStatus;

    private TextView tvDetailName;
    private TextView tvDetailEmail;
    private TextView tvDetailPhone;
    private TextView tvDetailStatus;

    private MaterialButton btnEditStudent;
    private MaterialButton btnToggleStudentStatus;

    private String studentId;

    private JSONObject student;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_student_details);

        // ADMIN ACCESS PROTECTION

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

        studentId = getIntent().getStringExtra("student_id");

        if (studentId == null || studentId.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Student ID is missing.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        initializeViews();
        setupListeners();
        loadStudentDetails();
    }

    // INITIALIZE VIEWS

    private void initializeViews() {

        tvStudentAvatar = findViewById(R.id.tv_student_avatar);
        tvStudentName = findViewById(R.id.tv_student_name);
        tvStudentRole = findViewById(R.id.tv_student_role);
        tvStudentStatus = findViewById(R.id.tv_student_status);

        tvDetailName = findViewById(R.id.tv_detail_name);
        tvDetailEmail = findViewById(R.id.tv_detail_email);
        tvDetailPhone = findViewById(R.id.tv_detail_phone);
        tvDetailStatus = findViewById(R.id.tv_detail_status);

        btnEditStudent = findViewById(R.id.btn_edit_student);
        btnToggleStudentStatus =
                findViewById(R.id.btn_toggle_student_status);
    }

    // BUTTON LISTENERS

    private void setupListeners() {

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        btnEditStudent.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminStudentDetailsActivity.this,
                    AdminEditStudentActivity.class
            );

            intent.putExtra("student_id", studentId);

            startActivity(intent);
        });

        btnToggleStudentStatus.setOnClickListener(v ->
                showStatusConfirmation()
        );
    }

    // LOAD STUDENT DETAILS

    private void loadStudentDetails() {

        student = UserStorage.getStudentById(
                this,
                studentId
        );

        if (student == null) {

            Toast.makeText(
                    this,
                    "Student account not found.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        String name = student.optString(
                "fullName",
                "Unknown Student"
        );

        String email = student.optString("email", "");
        String phone = student.optString("phone", "Not provided");

        boolean isActive = student.optBoolean("isActive", true);

        tvStudentAvatar.setText(getInitials(name));

        tvStudentName.setText(name);
        tvStudentRole.setText("STUDENT");

        tvDetailName.setText(name);
        tvDetailEmail.setText(email);

        if (phone.trim().isEmpty()) {
            phone = "Not provided";
        }

        tvDetailPhone.setText(phone);

        String status = isActive ? "Active" : "Deactivated";

        tvStudentStatus.setText(status);
        tvDetailStatus.setText(status);

        int statusColor = isActive ? GREEN : RED;

        tvStudentStatus.setTextColor(statusColor);
        tvDetailStatus.setTextColor(statusColor);

        if (isActive) {

            btnToggleStudentStatus.setText("Deactivate Account");

            btnToggleStudentStatus.setTextColor(RED);

            btnToggleStudentStatus.setStrokeColor(
                    ColorStateList.valueOf(RED)
            );

        } else {

            btnToggleStudentStatus.setText("Activate Account");

            btnToggleStudentStatus.setTextColor(GREEN);

            btnToggleStudentStatus.setStrokeColor(
                    ColorStateList.valueOf(GREEN)
            );
        }
    }

    // CONFIRM ACTIVATE / DEACTIVATE

    private void showStatusConfirmation() {

        if (student == null) {
            return;
        }

        boolean currentlyActive =
                student.optBoolean("isActive", true);

        boolean newStatus = !currentlyActive;

        String action = newStatus
                ? "activate"
                : "deactivate";

        String message = newStatus
                ? "Are you sure you want to activate this student account?"
                : "Are you sure you want to deactivate this student account?";

        new AlertDialog.Builder(this)
                .setTitle(
                        newStatus
                                ? "Activate Student"
                                : "Deactivate Student"
                )
                .setMessage(message)
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss()
                )
                .setPositiveButton(
                        newStatus ? "Activate" : "Deactivate",
                        (dialog, which) -> updateStudentStatus(newStatus)
                )
                .show();
    }

    // UPDATE ACCOUNT STATUS

    private void updateStudentStatus(boolean isActive) {

        boolean updated = UserStorage.setStudentActive(
                this,
                studentId,
                isActive
        );

        if (updated) {

            Toast.makeText(
                    this,
                    isActive
                            ? "Student account activated."
                            : "Student account deactivated.",
                    Toast.LENGTH_SHORT
            ).show();

            loadStudentDetails();

        } else {

            Toast.makeText(
                    this,
                    "Unable to update student account.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // GET INITIALS

    private String getInitials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "S";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0]
                    .substring(0, 1)
                    .toUpperCase(Locale.ROOT);
        }

        return (
                parts[0].substring(0, 1) +
                        parts[parts.length - 1].substring(0, 1)
        ).toUpperCase(Locale.ROOT);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (studentId != null &&
                tvStudentName != null) {

            loadStudentDetails();
        }
    }
}
