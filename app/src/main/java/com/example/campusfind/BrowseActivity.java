package com.example.campusfind;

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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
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

    private final List<Item> allItems = new ArrayList<>();

    private final int navy = 0xFF173B63;
    private final int lightBlue = 0xFFEAF1F8;
    private final int surface = 0xFFF7F9FC;
    private final int textPrimary = 0xFF172B4D;
    private final int textSecondary = 0xFF5A6A80;
    private final int borderColor = 0xFFE2E8F0;
    private final int successGreen = 0xFF1B6B48;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse);

        initializeViews();
        setupSearch();
        setupFilters();
        setupBottomNavigation();
        refreshItems();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshItems();
    }

    private void initializeViews() {
        etBrowseSearch = findViewById(R.id.et_browse_search);
        chipGroupStatus = findViewById(R.id.chip_group_status);
        chipGroupCategories = findViewById(R.id.chip_group_categories);
        llBrowseItems = findViewById(R.id.ll_browse_items);
        tvBrowseEmpty = findViewById(R.id.tv_browse_empty);
        bottomNavigation = findViewById(R.id.bottom_navigation);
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

                // Read saved item description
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
            llBrowseItems.addView(tvBrowseEmpty);
            return;
        }

        tvBrowseEmpty.setVisibility(View.GONE);

        for (Item item : items) {
            llBrowseItems.addView(createItemCard(item));
        }
    }

    // HORIZONTAL ITEM CARD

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
        card.setCardElevation(0);
        card.setCardBackgroundColor(surface);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(borderColor);
        card.setClickable(true);
        card.setFocusable(true);

        // Horizontal card content

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(16), dp(16), dp(16));

        // Item image

        ImageView photo = new ImageView(this);

        LinearLayout.LayoutParams photoParams =
                new LinearLayout.LayoutParams(dp(76), dp(76));

        photoParams.rightMargin = dp(16);

        photo.setLayoutParams(photoParams);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        photo.setBackground(createRoundedBackground(lightBlue, 14));

        Bitmap bitmap = decodeItemPhoto(item.photoPath);

        if (bitmap != null) {
            photo.setImageBitmap(bitmap);
        } else {
            photo.setImageResource(R.drawable.ic_item_placeholder);
            photo.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            photo.setPadding(dp(18), dp(18), dp(18), dp(18));
        }

        photo.setContentDescription(item.name + " photo");
        row.addView(photo);

        // Item information

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        details.setLayoutParams(detailsParams);

        // Item name and status

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = createText(
                item.name,
                16,
                textPrimary,
                true
        );

        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);

        LinearLayout.LayoutParams nameParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        nameParams.rightMargin = dp(8);
        name.setLayoutParams(nameParams);

        titleRow.addView(name);

        // Status badge

        boolean lost = item.status.equalsIgnoreCase("Lost");

        TextView status = createText(
                lost ? "Lost" : "Found",
                12,
                lost ? navy : successGreen,
                true
        );

        status.setPadding(dp(10), dp(6), dp(10), dp(6));

        status.setBackground(
                createRoundedBackground(
                        lost ? lightBlue : 0xFFE3F3EB,
                        20
                )
        );

        titleRow.addView(status);
        details.addView(titleRow);

        // Location and date

        String locationDate = item.location + " · " + item.date;

        TextView metadata = createText(
                locationDate,
                14,
                textSecondary,
                false
        );

        metadata.setSingleLine(true);
        metadata.setEllipsize(android.text.TextUtils.TruncateAt.END);

        LinearLayout.LayoutParams metadataParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        metadataParams.topMargin = dp(8);
        metadata.setLayoutParams(metadataParams);

        details.addView(metadata);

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

            // Pass description to ItemDetailsActivity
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

    // CREATE TEXT VIEW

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
            textView.setTypeface(null, Typeface.BOLD);
        }

        return textView;
    }

    // BOTTOM NAVIGATION

    private void setupBottomNavigation() {

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {

                startActivity(new Intent(
                        BrowseActivity.this,
                        HomeActivity.class
                ));

                finish();
                return true;

            } else if (itemId == R.id.nav_browse) {

                return true;

            } else if (itemId == R.id.nav_report) {

                startActivity(new Intent(
                        BrowseActivity.this,
                        ReportItemActivity.class
                ));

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

            this.name = name;
            this.category = category;
            this.status = status;
            this.location = location;
            this.date = date;
            this.description = description;
            this.reportId = reportId;
            this.photoPath = photoPath;
        }
    }
}
