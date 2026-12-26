package com.example.campusfind;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BrowseActivity extends AppCompatActivity {

    private TextInputEditText etBrowseSearch;
    private ChipGroup chipGroupStatus;
    private ChipGroup chipGroupCategories;
    private LinearLayout llBrowseItems;
    private TextView tvBrowseEmpty;
    private BottomNavigationView bottomNavigation;
    private FloatingActionButton btnNavReport;

    private final List<Item> allItems = new ArrayList<>();

    // CAMPUSFIND COLORS
    private final int navy = 0xFF123F7A;
    private final int lightBlue = 0xFFEAF1F8;
    private final int textPrimary = 0xFF172B4D;
    private final int textSecondary = 0xFF718096;
    private final int borderColor = 0xFFE2E8F0;
    private final int successGreen = 0xFF23865B;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse);

        initializeViews();
        setupSearch();
        setupFilters();
        setupBottomNavigation();
        setupReportButton();
        refreshItems();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (llBrowseItems != null) {
            refreshItems();
        }
    }

    private void initializeViews() {
        etBrowseSearch = findViewById(R.id.et_browse_search);
        chipGroupStatus = findViewById(R.id.chip_group_status);
        chipGroupCategories = findViewById(R.id.chip_group_categories);
        llBrowseItems = findViewById(R.id.ll_browse_items);
        tvBrowseEmpty = findViewById(R.id.tv_browse_empty);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        btnNavReport = findViewById(R.id.btn_nav_report);
    }

    // LOAD SAVED REPORTS

    private void refreshItems() {
        allItems.clear();
        loadSavedReports();
        filterItems();
    }

    private void loadSavedReports() {
        JSONArray reports = ReportStorage.getReports(this);

        for (int i = 0; i < reports.length(); i++) {
            try {
                JSONObject report = reports.getJSONObject(i);

                String name = report.optString("itemName", "");
                String category = report.optString("itemCategory", "");
                String type = report.optString("reportType", "");
                String location = report.optString("itemLocation", "");
                String date = report.optString("itemDate", "");

                String description = report.optString(
                        "itemDescription",
                        report.optString(
                                "description",
                                report.optString("item_description", "")
                        )
                );

                String reportStatus =
                        report.optString("reportStatus", "").trim();

                String reportId =
                        report.optString("reportId", "").trim();

                String photoPath =
                        report.optString("photoPath", "");

                boolean isLost =
                        type.equalsIgnoreCase("Lost")
                                && reportStatus.equalsIgnoreCase("ACTIVE");

                boolean isApprovedFound =
                        type.equalsIgnoreCase("Found")
                                && reportStatus.equalsIgnoreCase("APPROVED");

                if (reportId.isEmpty()) {
                    continue;
                }

                if (isLost || isApprovedFound) {
                    allItems.add(new Item(
                            name,
                            category,
                            type,
                            location,
                            date,
                            description,
                            reportId,
                            photoPath
                    ));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // SEARCH

    private void setupSearch() {
        etBrowseSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                filterItems();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // FILTERS

    private void setupFilters() {
        chipGroupStatus.setOnCheckedStateChangeListener(
                (group, checkedIds) -> filterItems()
        );

        chipGroupCategories.setOnCheckedStateChangeListener(
                (group, checkedIds) -> filterItems()
        );
    }

    private void filterItems() {
        List<Item> filteredItems = new ArrayList<>();

        String searchText = etBrowseSearch.getText() == null
                ? ""
                : etBrowseSearch.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        int selectedStatus = chipGroupStatus.getCheckedChipId();
        int selectedCategory = chipGroupCategories.getCheckedChipId();

        String statusFilter = "";

        if (selectedStatus == R.id.chip_lost) {
            statusFilter = "Lost";
        } else if (selectedStatus == R.id.chip_found) {
            statusFilter = "Found";
        }

        String categoryFilter = "";

        if (selectedCategory == R.id.chip_electronics) {
            categoryFilter = "Electronics";
        } else if (selectedCategory == R.id.chip_books) {
            categoryFilter = "Books";
        } else if (selectedCategory == R.id.chip_documents) {
            categoryFilter = "Documents";
        } else if (selectedCategory == R.id.chip_accessories) {
            categoryFilter = "Accessories";
        }

        for (Item item : allItems) {

            boolean matchesSearch =
                    item.name.toLowerCase(Locale.ROOT).contains(searchText)
                            || item.location.toLowerCase(Locale.ROOT)
                            .contains(searchText)
                            || item.category.toLowerCase(Locale.ROOT)
                            .contains(searchText);

            boolean matchesStatus =
                    statusFilter.isEmpty()
                            || item.status.equalsIgnoreCase(statusFilter);

            boolean matchesCategory =
                    categoryFilter.isEmpty()
                            || item.category.equalsIgnoreCase(categoryFilter);

            if (matchesSearch && matchesStatus && matchesCategory) {
                filteredItems.add(item);
            }
        }

        displayItems(filteredItems);
    }

    // DISPLAY ITEMS

    private void displayItems(List<Item> items) {
        llBrowseItems.removeAllViews();

        if (items.isEmpty()) {
            tvBrowseEmpty.setVisibility(View.VISIBLE);
            tvBrowseEmpty.setText("No matching items found.");
            tvBrowseEmpty.setTextSize(15);
            tvBrowseEmpty.setTextColor(textSecondary);
            tvBrowseEmpty.setGravity(Gravity.CENTER);
            tvBrowseEmpty.setTypeface(
                    Typeface.create("sans-serif-medium", Typeface.NORMAL)
            );
            tvBrowseEmpty.setPadding(
                    dp(24), dp(32), dp(24), dp(32)
            );
            tvBrowseEmpty.setBackground(
                    createRoundedBackground(0xFFFFFFFF, 18)
            );

            llBrowseItems.addView(tvBrowseEmpty);
            return;
        }

        tvBrowseEmpty.setVisibility(View.GONE);

        for (Item item : items) {
            llBrowseItems.addView(createItemCard(item));
        }
    }

    // ITEM CARD DESIGN

    private MaterialCardView createItemCard(Item item) {
        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(14);

        card.setLayoutParams(cardParams);
        card.setRadius(dp(18));
        card.setCardElevation(dp(2));
        card.setCardBackgroundColor(0xFFFFFFFF);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(borderColor);
        card.setClickable(true);
        card.setFocusable(true);

        // MAIN ROW

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(13), dp(14), dp(13), dp(14));

        // PHOTO CONTAINER

        MaterialCardView photoCard = new MaterialCardView(this);

        LinearLayout.LayoutParams photoCardParams =
                new LinearLayout.LayoutParams(dp(88), dp(88));

        photoCardParams.rightMargin = dp(14);

        photoCard.setLayoutParams(photoCardParams);
        photoCard.setRadius(dp(14));
        photoCard.setCardElevation(0);
        photoCard.setCardBackgroundColor(lightBlue);
        photoCard.setStrokeWidth(0);

        ImageView photo = new ImageView(this);

        photo.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));

        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);

        Bitmap bitmap = decodeItemPhoto(item.photoPath);

        if (bitmap != null) {
            photo.setImageBitmap(bitmap);
        } else {
            photo.setImageResource(R.drawable.ic_item_placeholder);
            photo.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            photo.setPadding(dp(22), dp(22), dp(22), dp(22));
        }

        photo.setContentDescription(item.name + " photo");

        photoCard.addView(photo);
        row.addView(photoCard);

        // DETAILS

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        details.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        // ITEM NAME AND STATUS

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = createText(
                item.name.isEmpty() ? "Unnamed Item" : item.name,
                17,
                textPrimary,
                true
        );

        name.setMaxLines(2);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);

        LinearLayout.LayoutParams nameParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        nameParams.rightMargin = dp(6);
        name.setLayoutParams(nameParams);

        titleRow.addView(name);

        // STATUS BADGE

        boolean lost = item.status.equalsIgnoreCase("Lost");

        TextView status = createText(
                lost ? "LOST" : "FOUND",
                10,
                lost ? navy : successGreen,
                true
        );

        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(9), dp(6), dp(9), dp(6));

        status.setBackground(
                createRoundedBackground(
                        lost ? lightBlue : 0xFFE5F4EB,
                        30
                )
        );

        titleRow.addView(status);
        details.addView(titleRow);

        // CATEGORY

        TextView category = createText(
                item.category.isEmpty()
                        ? "Uncategorized"
                        : item.category,
                13,
                0xFF1557B8,
                true
        );

        LinearLayout.LayoutParams categoryParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        categoryParams.topMargin = dp(5);
        category.setLayoutParams(categoryParams);

        details.addView(category);

        // LOCATION

        String location = item.location.isEmpty()
                ? "Location not specified"
                : item.location;

        TextView locationText = createText(
                "⌖  " + location,
                13,
                textSecondary,
                false
        );

        locationText.setSingleLine(true);
        locationText.setEllipsize(
                android.text.TextUtils.TruncateAt.END
        );

        LinearLayout.LayoutParams locationParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        locationParams.topMargin = dp(7);
        locationText.setLayoutParams(locationParams);

        details.addView(locationText);

        // DATE

        if (item.date != null && !item.date.trim().isEmpty()) {

            TextView dateText = createText(
                    "Date: " + item.date,
                    12,
                    0xFF8290A2,
                    false
            );

            LinearLayout.LayoutParams dateParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            dateParams.topMargin = dp(4);
            dateText.setLayoutParams(dateParams);

            details.addView(dateText);
        }

        row.addView(details);
        card.addView(row);

        // OPEN ITEM DETAILS

        card.setOnClickListener(v -> {

            if (item.reportId == null || item.reportId.trim().isEmpty()) {

                Toast.makeText(
                        BrowseActivity.this,
                        "Report ID is missing. Please submit the report again.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Intent intent = new Intent(
                    BrowseActivity.this,
                    ItemDetailsActivity.class
            );

            intent.putExtra("item_name", item.name);
            intent.putExtra("item_category", item.category);
            intent.putExtra("item_status", item.status);
            intent.putExtra("item_location", item.location);
            intent.putExtra("item_date", item.date);
            intent.putExtra("item_description", item.description);
            intent.putExtra("report_id", item.reportId);
            intent.putExtra("photo_path", item.photoPath);

            startActivity(intent);
        });

        return card;
    }

    // ROUNDED BACKGROUND

    private GradientDrawable createRoundedBackground(
            int color,
            int radius
    ) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));

        return background;
    }

    // DECODE SAVED ITEM PHOTO

    private Bitmap decodeItemPhoto(String photoPath) {

        if (photoPath == null || photoPath.trim().isEmpty()) {
            return null;
        }

        try {
            File photoFile = new File(photoPath);

            if (!photoFile.exists() || !photoFile.isFile()) {
                return null;
            }

            BitmapFactory.Options options =
                    new BitmapFactory.Options();

            options.inJustDecodeBounds = true;

            BitmapFactory.decodeFile(photoPath, options);

            if (options.outWidth <= 0 || options.outHeight <= 0) {
                return null;
            }

            options.inSampleSize = 1;

            while (options.outWidth / options.inSampleSize > 1200
                    || options.outHeight / options.inSampleSize > 1200) {

                options.inSampleSize *= 2;
            }

            options.inJustDecodeBounds = false;

            return BitmapFactory.decodeFile(photoPath, options);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // CREATE TEXT

    private TextView createText(
            String value,
            int size,
            int color,
            boolean bold
    ) {
        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);

        if (bold) {
            textView.setTypeface(
                    Typeface.create("sans-serif", Typeface.BOLD)
            );
        } else {
            textView.setTypeface(
                    Typeface.create("sans-serif", Typeface.NORMAL)
            );
        }

        return textView;
    }

    // BOTTOM NAVIGATION

    private void setupBottomNavigation() {

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_placeholder) {
                return false;
            }

            if (itemId == R.id.nav_home) {

                startActivity(new Intent(
                        BrowseActivity.this,
                        HomeActivity.class
                ));

                finish();
                return true;

            } else if (itemId == R.id.nav_browse) {

                return true;

            } else if (itemId == R.id.nav_my_reports) {

                startActivity(new Intent(
                        BrowseActivity.this,
                        MyReportsActivity.class
                ));

                finish();
                return true;

            } else if (itemId == R.id.nav_profile) {

                startActivity(new Intent(
                        BrowseActivity.this,
                        ProfileActivity.class
                ));

                finish();
                return true;
            }

            return false;
        });

        bottomNavigation.setSelectedItemId(R.id.nav_browse);
    }

    // PLUS BUTTON — SAME CUSTOM DIALOG AS HOME

    private void setupReportButton() {
        btnNavReport.setOnClickListener(v -> showReportOptions());
    }

    private void showReportOptions() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_create_report);
        dialog.setCancelable(true);

        LinearLayout btnLost = dialog.findViewById(R.id.option_lost);
        LinearLayout btnFound = dialog.findViewById(R.id.option_found);
        TextView btnCancel = dialog.findViewById(R.id.btn_cancel_report);

        btnLost.setOnClickListener(v -> {
            dialog.dismiss();
            openReport("Lost");
        });

        btnFound.setOnClickListener(v -> {
            dialog.dismiss();
            openReport("Found");
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        dialog.show();

        if (dialog.getWindow() != null) {
            int width = (int) (
                    getResources().getDisplayMetrics().widthPixels * 0.90
            );

            dialog.getWindow().setLayout(
                    width,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    private void openReport(String reportType) {
        Intent intent = new Intent(
                BrowseActivity.this,
                ReportItemActivity.class
        );

        intent.putExtra("report_type", reportType);
        startActivity(intent);
    }

    // DP CONVERSION

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    // ITEM MODEL

    private static class Item {

        String name;
        String category;
        String status;
        String location;
        String date;
        String description;
        String reportId;
        String photoPath;

        Item(
                String name,
                String category,
                String status,
                String location,
                String date,
                String description,
                String reportId,
                String photoPath
        ) {
            this.name = name == null ? "" : name;
            this.category = category == null ? "" : category;
            this.status = status == null ? "" : status;
            this.location = location == null ? "" : location;
            this.date = date == null ? "" : date;
            this.description = description == null ? "" : description;
            this.reportId = reportId == null ? "" : reportId;
            this.photoPath = photoPath == null ? "" : photoPath;
        }
    }
}
