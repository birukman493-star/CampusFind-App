package com.example.campusfind;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

public class AdminEditStudentActivity extends AppCompatActivity {

    private TextInputEditText etStudentName;
    private TextInputEditText etStudentEmail;
    private TextInputEditText etStudentPhone;

    private MaterialButton btnSaveStudent;
    private MaterialButton btnCancelEdit;

    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_edit_student);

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
        loadStudentInformation();
    }

    // INITIALIZE VIEWS

    private void initializeViews() {

        etStudentName = findViewById(R.id.et_edit_student_name);
        etStudentEmail = findViewById(R.id.et_edit_student_email);
        etStudentPhone = findViewById(R.id.et_edit_student_phone);

        btnSaveStudent = findViewById(R.id.btn_save_student);
        btnCancelEdit = findViewById(R.id.btn_cancel_edit);
    }

    // LISTENERS

    private void setupListeners() {

        findViewById(R.id.btn_back).setOnClickListener(v ->
                finish()
        );

        btnCancelEdit.setOnClickListener(v ->
                finish()
        );

        btnSaveStudent.setOnClickListener(v ->
                saveStudentInformation()
        );
    }

    // LOAD STUDENT INFORMATION

    private void loadStudentInformation() {

        JSONObject student = UserStorage.getStudentById(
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

        etStudentName.setText(
                student.optString("fullName", "")
        );

        etStudentEmail.setText(
                student.optString("email", "")
        );

        etStudentPhone.setText(
                student.optString("phone", "")
        );
    }

    // SAVE STUDENT INFORMATION

    private void saveStudentInformation() {

        String fullName = etStudentName.getText() == null
                ? ""
                : etStudentName.getText().toString().trim();

        String email = etStudentEmail.getText() == null
                ? ""
                : etStudentEmail.getText().toString().trim();

        String phone = etStudentPhone.getText() == null
                ? ""
                : etStudentPhone.getText().toString().trim();

        // VALIDATE NAME

        if (fullName.isEmpty()) {

            etStudentName.setError("Full name is required.");
            etStudentName.requestFocus();
            return;
        }

        // VALIDATE EMAIL

        if (email.isEmpty()) {

            etStudentEmail.setError("Email address is required.");
            etStudentEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            etStudentEmail.setError("Enter a valid email address.");
            etStudentEmail.requestFocus();
            return;
        }

        // SAVE USING EXISTING USER STORAGE

        boolean updated = UserStorage.updateStudentById(
                this,
                studentId,
                fullName,
                email,
                phone
        );

        if (updated) {

            Toast.makeText(
                    this,
                    "Student information updated successfully.",
                    Toast.LENGTH_SHORT
            ).show();

            setResult(RESULT_OK);
            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to update student. The email may already be in use.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
