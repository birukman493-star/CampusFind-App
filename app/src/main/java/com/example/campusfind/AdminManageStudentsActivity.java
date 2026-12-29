package com.example.campusfind;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

public class AdminManageStudentsActivity extends AppCompatActivity {

    private static final int NAVY = Color.rgb(16, 56, 121);
    private static final int LIGHT_BG = Color.rgb(241, 245, 255);
    private static final int TEXT_GRAY = Color.rgb(82, 101, 130);
    private static final int GREEN = Color.rgb(21, 155, 104);
    private static final int RED = Color.rgb(220, 53, 69);

    private TextInputEditText etStudentSearch;

    private TextView tvStudentCount;

    private MaterialButton btnFilterAll;
    private MaterialButton btnFilterActive;
    private MaterialButton btnFilterDeactivated;

    private LinearLayout studentsContainer;

    // Admin bottom navigation
    private LinearLayout navDashboard;
    private LinearLayout navReports;
    private LinearLayout navStudents;
    private LinearLayout navProfile;

    private final ArrayList<JSONObject> students = new ArrayList<>();

    private String selectedFilter = "ALL";
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_students);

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

        initializeViews();
        setupListeners();
        loadStudents();
    }

    // INITIALIZE VIEWS

    private void initializeViews() {

        etStudentSearch = findViewById(R.id.et_student_search);

        tvStudentCount = findViewById(R.id.tv_student_count);

        btnFilterAll = findViewById(R.id.btn_filter_all);
        btnFilterActive = findViewById(R.id.btn_filter_active);
        btnFilterDeactivated = findViewById(R.id.btn_filter_deactivated);

        studentsContainer = findViewById(R.id.students_container);

        // Bottom navigation views
        navDashboard = findViewById(R.id.nav_admin_dashboard);
        navReports = findViewById(R.id.nav_admin_reports);
        navStudents = findViewById(R.id.nav_admin_students);
        navProfile = findViewById(R.id.nav_admin_profile);
    }

    // LISTENERS

    private void setupListeners() {

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Bottom navigation
        navDashboard.setOnClickListener(v ->
                openAdminPage(AdminDashboardActivity.class));

        navReports.setOnClickListener(v ->
                openAdminPage(AdminReportsActivity.class));

        // Students is the current page
        navStudents.setOnClickListener(v -> {
            // No action needed
        });

        navProfile.setOnClickListener(v ->
                openAdminPage(AdminProfileActivity.class));

        btnFilterAll.setOnClickListener(v -> {
            selectedFilter = "ALL";
            updateFilterButtons();
            displayStudents();
        });

        btnFilterActive.setOnClickListener(v -> {
            selectedFilter = "ACTIVE";
            updateFilterButtons();
            displayStudents();
        });

        btnFilterDeactivated.setOnClickListener(v -> {
            selectedFilter = "DEACTIVATED";
            updateFilterButtons();
            displayStudents();
        });

        etStudentSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                searchQuery = s.toString()
                        .trim()
                        .toLowerCase(Locale.ROOT);

                displayStudents();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        updateFilterButtons();
    }

    // OPEN ADMIN PAGE

    private void openAdminPage(Class<?> destination) {

        Intent intent = new Intent(
                AdminManageStudentsActivity.this,
                destination
        );

        startActivity(intent);
        finish();
    }

    // LOAD STUDENTS

    private void loadStudents() {

        students.clear();

        JSONArray studentArray = UserStorage.getAllStudents(this);

        for (int i = 0; i < studentArray.length(); i++) {

            JSONObject student = studentArray.optJSONObject(i);

            if (student != null) {
                students.add(student);
            }
        }

        displayStudents();
    }

    // DISPLAY FILTERED STUDENTS

    private void displayStudents() {

        studentsContainer.removeAllViews();

        int displayedCount = 0;

        for (JSONObject student : students) {

            String name = student.optString("fullName", "Unknown Student");
            String email = student.optString("email", "");
            boolean isActive = student.optBoolean("isActive", true);

            // Apply active/deactivated filter.

            if ("ACTIVE".equals(selectedFilter) && !isActive) {
                continue;
            }

            if ("DEACTIVATED".equals(selectedFilter) && isActive) {
                continue;
            }

            // Apply search filter.

            String searchableText =
                    (name + " " + email).toLowerCase(Locale.ROOT);

            if (!searchQuery.isEmpty() &&
                    !searchableText.contains(searchQuery)) {
                continue;
            }

            createStudentCard(student);
            displayedCount++;
        }

        tvStudentCount.setText(
                "Registered Students (" + displayedCount + ")"
        );

        if (displayedCount == 0) {

            TextView emptyMessage = createText(
                    "No students found.",
                    15,
                    TEXT_GRAY,
                    false
            );

            emptyMessage.setGravity(Gravity.CENTER);
            emptyMessage.setPadding(12, 40, 12, 40);

            studentsContainer.addView(emptyMessage);
        }
    }

    // CREATE STUDENT CARD

    private void createStudentCard(JSONObject student) {

        String studentId = student.optString("userId", "");
        String name = student.optString("fullName", "Unknown Student");
        String email = student.optString("email", "");
        String phone = student.optString("phone", "Not provided");

        boolean isActive = student.optBoolean("isActive", true);

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);

        card.setLayoutParams(cardParams);
        card.setRadius(dp(14));
        card.setCardElevation(dp(2));
        card.setCardBackgroundColor(Color.WHITE);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(Color.rgb(225, 232, 244));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout content = new LinearLayout(this);

        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.setPadding(dp(14), dp(16), dp(12), dp(16));

        // DEFAULT AVATAR

        TextView avatar = createText(
                getInitials(name),
                16,
                Color.WHITE,
                true
        );

        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(createRoundedBackground(
                NAVY,
                50
        ));

        LinearLayout.LayoutParams avatarParams =
                new LinearLayout.LayoutParams(
                        dp(48),
                        dp(48)
                );

        avatarParams.setMarginEnd(dp(12));

        content.addView(avatar, avatarParams);

        // STUDENT INFORMATION

        LinearLayout information = new LinearLayout(this);

        information.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams informationParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        TextView tvName = createText(
                name,
                15,
                NAVY,
                true
        );

        TextView tvEmail = createText(
                email,
                12,
                TEXT_GRAY,
                false
        );

        TextView tvPhone = createText(
                "Phone: " + phone,
                12,
                TEXT_GRAY,
                false
        );

        information.addView(tvName);

        addSpacing(information, 4);

        information.addView(tvEmail);

        addSpacing(information, 4);

        information.addView(tvPhone);

        content.addView(information, informationParams);

        // STATUS

        TextView status = createText(
                isActive ? "Active" : "Deactivated",
                10,
                isActive ? GREEN : RED,
                true
        );

        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(9), dp(6), dp(9), dp(6));

        status.setBackground(createRoundedBackground(
                isActive
                        ? Color.rgb(225, 246, 237)
                        : Color.rgb(255, 232, 234),
                30
        ));

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        statusParams.setMarginStart(dp(6));

        content.addView(status, statusParams);

        card.addView(content);

        card.setOnClickListener(v -> {

            if (studentId.trim().isEmpty()) {

                Toast.makeText(
                        this,
                        "Student ID is missing.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Intent intent = new Intent(
                    AdminManageStudentsActivity.this,
                    AdminStudentDetailsActivity.class
            );

            intent.putExtra("student_id", studentId);

            startActivity(intent);
        });

        studentsContainer.addView(card);
    }

    // UPDATE FILTER BUTTON COLORS

    private void updateFilterButtons() {

        setFilterStyle(btnFilterAll, "ALL".equals(selectedFilter));
        setFilterStyle(btnFilterActive, "ACTIVE".equals(selectedFilter));

        setFilterStyle(
                btnFilterDeactivated,
                "DEACTIVATED".equals(selectedFilter)
        );
    }

    private void setFilterStyle(
            MaterialButton button,
            boolean selected) {

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        selected ? NAVY : Color.rgb(232, 238, 250)
                )
        );

        button.setTextColor(
                selected ? Color.WHITE : NAVY
        );
    }

    // TEXT VIEW HELPER

    private TextView createText(
            String text,
            int size,
            int color,
            boolean bold) {

        TextView view = new TextView(this);

        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(null, Typeface.BOLD);
        }

        return view;
    }

    // ROUNDED BACKGROUND

    private GradientDrawable createRoundedBackground(
            int color,
            int radius) {

        GradientDrawable background = new GradientDrawable();

        background.setColor(color);
        background.setCornerRadius(dp(radius));

        return background;
    }

    // INITIALS

    private String getInitials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "S";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        }

        return (
                parts[0].substring(0, 1) +
                        parts[parts.length - 1].substring(0, 1)
        ).toUpperCase(Locale.ROOT);
    }

    // SPACING

    private void addSpacing(LinearLayout layout, int heightDp) {

        View space = new View(this);

        layout.addView(
                space,
                new LinearLayout.LayoutParams(
                        1,
                        dp(heightDp)
                )
        );
    }

    // DP CONVERSION

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (studentsContainer != null) {
            loadStudents();
        }
    }
}
