package com.example.campusfind;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminFoundResponsesActivity extends AppCompatActivity {

    private static final String PREF_NAME = "CampusFindResponses";
    private static final String RESPONSES_KEY = "responses";

    private static final int NAVY = Color.rgb(16, 56, 121);
    private static final int BLUE = Color.rgb(18, 63, 122);
    private static final int GRAY = Color.rgb(82, 101, 130);
    private static final int LIGHT_GRAY = Color.rgb(229, 236, 246);
    private static final int RED = Color.rgb(190, 48, 48);

    private TextView tvResponsesCount;
    private EditText etSearch;

    private LinearLayout responsesContainer;
    private LinearLayout emptyLayout;

    private ScrollView scrollView;

    private MaterialButton filterAll;
    private MaterialButton filterPending;
    private MaterialButton filterAccepted;
    private MaterialButton filterRejected;
    private MaterialButton filterDeleted;

    private String selectedFilter = "ALL";
    private String searchQuery = "";

    private JSONArray allResponses = new JSONArray();

    private int savedScrollPosition = 0;

    private String currentAdminId = "";
    private String currentAdminName = "Administrator";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_found_responses);

        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser == null ||
                !"ADMIN".equalsIgnoreCase(
                        currentUser.optString("role", "USER"))) {

            redirectToLogin();
            return;
        }

        currentAdminId = currentUser.optString("userId", "");
        currentAdminName = currentUser.optString(
                "fullName", "Administrator"
        );

        initializeViews();
        setupListeners();

        if (savedInstanceState != null) {

            selectedFilter = savedInstanceState.getString(
                    "selected_filter", "ALL"
            );

            searchQuery = savedInstanceState.getString(
                    "search_query", ""
            );

            savedScrollPosition = savedInstanceState.getInt(
                    "scroll_position", 0
            );

            etSearch.setText(searchQuery);
        }

        updateFilterButtons();
        loadResponses();
    }

    private void initializeViews() {

        tvResponsesCount = findViewById(
                R.id.tv_admin_responses_count
        );

        etSearch = findViewById(
                R.id.et_admin_response_search
        );

        responsesContainer = findViewById(
                R.id.layout_admin_responses_container
        );

        emptyLayout = findViewById(
                R.id.layout_admin_responses_empty
        );

        scrollView = findViewById(
                R.id.scroll_admin_responses
        );

        filterAll = findViewById(
                R.id.filter_responses_all
        );

        filterPending = findViewById(
                R.id.filter_responses_pending
        );

        filterAccepted = findViewById(
                R.id.filter_responses_accepted
        );

        filterRejected = findViewById(
                R.id.filter_responses_rejected
        );

        filterDeleted = findViewById(
                R.id.filter_responses_deleted
        );
    }

    private void setupListeners() {

        findViewById(R.id.btn_back_admin_responses)
                .setOnClickListener(v -> finish());

        filterAll.setOnClickListener(v ->
                changeFilter("ALL")
        );

        filterPending.setOnClickListener(v ->
                changeFilter("PENDING")
        );

        filterAccepted.setOnClickListener(v ->
                changeFilter("ACCEPTED")
        );

        filterRejected.setOnClickListener(v ->
                changeFilter("REJECTED")
        );

        filterDeleted.setOnClickListener(v ->
                changeFilter("DELETED")
        );

        etSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                searchQuery = s.toString().trim();
                renderResponses();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void changeFilter(String filter) {

        selectedFilter = filter;

        updateFilterButtons();
        renderResponses();

        scrollView.post(() ->
                scrollView.scrollTo(0, 0)
        );
    }

    private void updateFilterButtons() {

        setFilterStyle(filterAll, "ALL");
        setFilterStyle(filterPending, "PENDING");
        setFilterStyle(filterAccepted, "ACCEPTED");
        setFilterStyle(filterRejected, "REJECTED");
        setFilterStyle(filterDeleted, "DELETED");
    }

    private void setFilterStyle(
            MaterialButton button,
            String filter) {

        boolean selected = selectedFilter.equals(filter);

        button.setBackgroundTintList(
                ColorStateList.valueOf(
                        selected ? BLUE : LIGHT_GRAY
                )
        );

        button.setTextColor(
                selected ? Color.WHITE : GRAY
        );
    }

    private void loadResponses() {

        try {

            String storedResponses = getSharedPreferences(
                    PREF_NAME,
                    MODE_PRIVATE
            ).getString(RESPONSES_KEY, "[]");

            allResponses = new JSONArray(storedResponses);

        } catch (Exception e) {

            allResponses = new JSONArray();

            Toast.makeText(
                    this,
                    "Unable to load Found Responses.",
                    Toast.LENGTH_SHORT
            ).show();
        }

        updateResponseCount();
        renderResponses();
    }

    private void updateResponseCount() {

        int activeCount = 0;

        for (int i = 0; i < allResponses.length(); i++) {

            JSONObject response = allResponses.optJSONObject(i);

            if (response != null &&
                    !response.optBoolean("isDeleted", false)) {

                activeCount++;
            }
        }

        tvResponsesCount.setText(
                activeCount + " responses"
        );
    }

    private void renderResponses() {

        responsesContainer.removeAllViews();

        int visibleCount = 0;

        for (int i = allResponses.length() - 1; i >= 0; i--) {

            JSONObject response = allResponses.optJSONObject(i);

            if (response == null) {
                continue;
            }

            if (!matchesFilter(response)) {
                continue;
            }

            if (!matchesSearch(response)) {
                continue;
            }

            addResponseCard(response);
            visibleCount++;
        }

        emptyLayout.setVisibility(
                visibleCount == 0 ? View.VISIBLE : View.GONE
        );

        responsesContainer.setVisibility(
                visibleCount == 0 ? View.GONE : View.VISIBLE
        );
    }

    private boolean matchesFilter(JSONObject response) {

        boolean deleted = response.optBoolean(
                "isDeleted", false
        );

        if (selectedFilter.equals("DELETED")) {
            return deleted;
        }

        if (deleted) {
            return false;
        }

        if (selectedFilter.equals("ALL")) {
            return true;
        }

        String status = response.optString(
                "status", "PENDING"
        ).toUpperCase(Locale.ROOT);

        return selectedFilter.equals(status);
    }

    private boolean matchesSearch(JSONObject response) {

        if (searchQuery.isEmpty()) {
            return true;
        }

        String itemName = response.optString(
                "itemName", ""
        );

        String finderName = response.optString(
                "finderName", ""
        );

        String query = searchQuery.toLowerCase(Locale.ROOT);

        return itemName.toLowerCase(Locale.ROOT).contains(query)
                || finderName.toLowerCase(Locale.ROOT).contains(query);
    }

    private void addResponseCard(JSONObject response) {

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);

        card.setLayoutParams(cardParams);
        card.setRadius(dp(17));
        card.setCardElevation(dp(2));
        card.setCardBackgroundColor(Color.WHITE);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(Color.rgb(223, 232, 247));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(15), dp(14), dp(15), dp(14));

        card.addView(content);

        String itemName = response.optString(
                "itemName", "Unknown Item"
        );

        String finderName = response.optString(
                "finderName", "Unknown Student"
        );

        String status = response.optString(
                "status", "PENDING"
        ).toUpperCase(Locale.ROOT);

        boolean deleted = response.optBoolean(
                "isDeleted", false
        );

        if (deleted) {
            status = "DELETED";
        }

        // ITEM NAME AND STATUS

        LinearLayout topRow = new LinearLayout(this);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        topRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView itemTitle = createText(
                itemName,
                17,
                NAVY,
                true
        );

        itemTitle.setMaxLines(2);

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                );

        topRow.addView(itemTitle, titleParams);

        TextView statusLabel = createText(
                status,
                10,
                getStatusColor(status),
                true
        );

        statusLabel.setPadding(
                dp(9), dp(6), dp(9), dp(6)
        );

        statusLabel.setBackgroundColor(
                getStatusBackground(status)
        );

        topRow.addView(statusLabel);
        content.addView(topRow);

        // FINDER NAME

        TextView student = createText(
                "Submitted by: " + finderName,
                13,
                GRAY,
                true
        );

        LinearLayout.LayoutParams studentParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        studentParams.topMargin = dp(9);

        content.addView(student, studentParams);

        // LOCATION

        addDetailText(
                content,
                "Found location: " +
                        response.optString(
                                "foundLocation", "Not provided"
                        )
        );

        // SUBMITTED DATE

        addDetailText(
                content,
                "Submitted: " +
                        formatDate(
                                response.optLong("submittedAt", 0)
                        )
        );

        // EXPAND BUTTON

        MaterialButton expandButton = new MaterialButton(this);

        expandButton.setText("View Details");
        expandButton.setAllCaps(false);
        expandButton.setTextSize(13);
        expandButton.setTextColor(BLUE);

        expandButton.setBackgroundTintList(
                ColorStateList.valueOf(
                        Color.rgb(230, 239, 253)
                )
        );

        expandButton.setCornerRadius(dp(12));
        expandButton.setInsetTop(0);
        expandButton.setInsetBottom(0);

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(42)
                );

        buttonParams.topMargin = dp(12);

        content.addView(expandButton, buttonParams);

        // HIDDEN DETAILS

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setVisibility(View.GONE);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        detailsParams.topMargin = dp(12);

        content.addView(details, detailsParams);

        addDetailText(
                details,
                "Finder: " + finderName
        );

        addDetailText(
                details,
                "Email: " +
                        response.optString(
                                "finderEmail", "Not provided"
                        )
        );

        addDetailText(
                details,
                "Phone: " +
                        response.optString(
                                "finderPhone", "Not provided"
                        )
        );

        addDetailText(
                details,
                "Found date: " +
                        response.optString(
                                "foundDate", "Not provided"
                        )
        );

        addDetailText(
                details,
                "Description: " +
                        response.optString(
                                "description", "Not provided"
                        )
        );

        addDetailText(
                details,
                "Response status: " + status
        );

        addDetailText(
                details,
                "Response ID: " +
                        response.optString(
                                "responseId", "Not available"
                        )
        );

        if (deleted) {

            addDetailText(
                    details,
                    "Deleted on: " +
                            formatDate(
                                    response.optLong("deletedAt", 0)
                            )
            );

            addDetailText(
                    details,
                    "Deleted by: " +
                            response.optString(
                                    "deletedByName", "Administrator"
                            )
            );
        }

        // ORIGINAL LOST ITEM PHOTO

        addPhotoSection(
                details,
                "Original Lost Item Photo",
                response.optString("photoPath", "")
        );

        // FOUND EVIDENCE PHOTO

        addPhotoSection(
                details,
                "Found Item Evidence Photo",
                response.optString("evidencePhotoPath", "")
        );

        // DELETE BUTTON - ONLY FOR ACTIVE RESPONSES

        if (!deleted) {

            MaterialButton deleteButton = new MaterialButton(this);

            deleteButton.setText("Delete Response");
            deleteButton.setAllCaps(false);
            deleteButton.setTextSize(14);
            deleteButton.setTextColor(Color.WHITE);
            deleteButton.setIconResource(
                    android.R.drawable.ic_menu_delete
            );
            deleteButton.setIconTint(
                    ColorStateList.valueOf(Color.WHITE)
            );
            deleteButton.setIconPadding(dp(8));

            deleteButton.setBackgroundTintList(
                    ColorStateList.valueOf(RED)
            );

            deleteButton.setCornerRadius(dp(12));
            deleteButton.setInsetTop(0);
            deleteButton.setInsetBottom(0);

            LinearLayout.LayoutParams deleteParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(46)
                    );

            deleteParams.topMargin = dp(18);

            details.addView(deleteButton, deleteParams);

            deleteButton.setOnClickListener(v ->
                    confirmDeleteResponse(response)
            );
        }

        // EXPAND / COLLAPSE

        expandButton.setOnClickListener(v -> {

            boolean expanded =
                    details.getVisibility() == View.VISIBLE;

            details.setVisibility(
                    expanded ? View.GONE : View.VISIBLE
            );

            expandButton.setText(
                    expanded ? "View Details" : "Hide Details"
            );
        });

        responsesContainer.addView(card);
    }

    // CONFIRM DELETION

    private void confirmDeleteResponse(JSONObject response) {

        if (response.optBoolean("isDeleted", false)) {
            Toast.makeText(
                    this,
                    "This response has already been deleted.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Found Response?")
                .setMessage(
                        "Are you sure you want to delete this response?\n\n" +
                                "The response will be moved to the Deleted section. " +
                                "It will not be permanently removed."
                )
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss()
                )
                .setPositiveButton("Delete", (dialog, which) ->
                        deleteResponse(response)
                )
                .show();
    }

    // SOFT DELETE

    private void deleteResponse(JSONObject targetResponse) {

        JSONObject admin = UserStorage.getCurrentUser(this);

        if (admin == null ||
                !"ADMIN".equalsIgnoreCase(
                        admin.optString("role", "USER"))) {

            Toast.makeText(
                    this,
                    "Administrator access required.",
                    Toast.LENGTH_SHORT
            ).show();

            redirectToLogin();
            return;
        }

        String adminId = admin.optString("userId", "");
        String adminName = admin.optString(
                "fullName", "Administrator"
        );

        if (adminId.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Unable to identify administrator.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        try {

            int targetIndex = -1;

            String targetId = targetResponse.optString(
                    "responseId", ""
            );

            for (int i = 0; i < allResponses.length(); i++) {

                JSONObject current = allResponses.optJSONObject(i);

                if (current == null) {
                    continue;
                }

                if (current == targetResponse) {
                    targetIndex = i;
                    break;
                }

                String currentId = current.optString(
                        "responseId", ""
                );

                if (!targetId.isEmpty() &&
                        targetId.equals(currentId)) {

                    targetIndex = i;
                    break;
                }
            }

            if (targetIndex == -1) {

                Toast.makeText(
                        this,
                        "Response could not be found.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            JSONObject response = allResponses.optJSONObject(targetIndex);

            if (response == null ||
                    response.optBoolean("isDeleted", false)) {

                Toast.makeText(
                        this,
                        "This response has already been deleted.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            long deletedAt = System.currentTimeMillis();

            response.put("isDeleted", true);
            response.put("deletedAt", deletedAt);
            response.put("deletedBy", adminId);
            response.put("deletedByName", adminName);

            boolean saved = getSharedPreferences(
                    PREF_NAME,
                    MODE_PRIVATE
            ).edit()
                    .putString(RESPONSES_KEY, allResponses.toString())
                    .commit();

            if (!saved) {

                response.put("isDeleted", false);
                response.remove("deletedAt");
                response.remove("deletedBy");
                response.remove("deletedByName");

                Toast.makeText(
                        this,
                        "Unable to save deletion. Please try again.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            currentAdminId = adminId;
            currentAdminName = adminName;

            updateResponseCount();

            renderResponses();

            Toast.makeText(
                    this,
                    "Found response deleted successfully.",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "An error occurred while deleting the response.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void addPhotoSection(
            LinearLayout parent,
            String title,
            String path) {

        TextView heading = createText(
                title,
                14,
                NAVY,
                true
        );

        LinearLayout.LayoutParams headingParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        headingParams.topMargin = dp(14);

        parent.addView(heading, headingParams);

        if (path == null || path.trim().isEmpty()) {

            addDetailText(
                    parent,
                    "No photo available."
            );

            return;
        }

        Bitmap bitmap = BitmapFactory.decodeFile(path);

        if (bitmap == null) {

            addDetailText(
                    parent,
                    "Photo unavailable."
            );

            return;
        }

        ImageView image = new ImageView(this);

        image.setImageBitmap(bitmap);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(190)
                );

        imageParams.topMargin = dp(8);

        parent.addView(image, imageParams);
    }

    private void addDetailText(
            LinearLayout parent,
            String value) {

        TextView text = createText(
                value,
                13,
                GRAY,
                false
        );

        text.setLineSpacing(dp(2), 1f);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dp(7);

        parent.addView(text, params);
    }

    private TextView createText(
            String value,
            int size,
            int color,
            boolean bold) {

        TextView text = new TextView(this);

        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        if (bold) {
            text.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
            );
        }

        return text;
    }

    private int getStatusColor(String status) {

        switch (status) {

            case "ACCEPTED":
                return Color.rgb(21, 150, 109);

            case "REJECTED":
                return Color.rgb(210, 60, 70);

            case "DELETED":
                return Color.rgb(110, 110, 110);

            default:
                return Color.rgb(190, 125, 20);
        }
    }

    private int getStatusBackground(String status) {

        switch (status) {

            case "ACCEPTED":
                return Color.rgb(225, 247, 238);

            case "REJECTED":
                return Color.rgb(255, 232, 234);

            case "DELETED":
                return Color.rgb(235, 235, 235);

            default:
                return Color.rgb(255, 244, 220);
        }
    }

    private String formatDate(long timestamp) {

        if (timestamp <= 0) {
            return "Not available";
        }

        return DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM,
                DateFormat.SHORT
        ).format(new Date(timestamp));
    }

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private void redirectToLogin() {

        UserStorage.logout(this);

        Toast.makeText(
                this,
                "Administrator access required.",
                Toast.LENGTH_LONG
        ).show();

        Intent intent = new Intent(
                this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (tvResponsesCount != null) {
            loadResponses();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString(
                "selected_filter",
                selectedFilter
        );

        outState.putString(
                "search_query",
                etSearch != null
                        ? etSearch.getText().toString()
                        : searchQuery
        );

        outState.putInt(
                "scroll_position",
                scrollView != null
                        ? scrollView.getScrollY()
                        : savedScrollPosition
        );

        super.onSaveInstanceState(outState);
    }
}
