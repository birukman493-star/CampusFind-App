package com.example.campusfind;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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

    private final List<Item> allItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse);

        initializeViews();
        setupSearch();
        setupFilters();
        refreshItems();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshItems();
    }

    // LOAD ONLY REAL SAVED REPORTS
    private void refreshItems() {

        allItems.clear();

        loadSavedReports();

        filterItems();
    }

    private void initializeViews() {

        etBrowseSearch = findViewById(R.id.et_browse_search);
        chipGroupStatus = findViewById(R.id.chip_group_status);
        chipGroupCategories = findViewById(R.id.chip_group_categories);
        llBrowseItems = findViewById(R.id.ll_browse_items);
        tvBrowseEmpty = findViewById(R.id.tv_browse_empty);
    }

    // LOAD REPORTS FROM REPORT STORAGE
    private void loadSavedReports() {

        JSONArray reports = ReportStorage.getReports(this);

        for (int i = 0; i < reports.length(); i++) {

            try {

                JSONObject report = reports.getJSONObject(i);

                String name = report.optString("itemName");
                String category = report.optString("itemCategory");
                String type = report.optString("reportType");
                String location = report.optString("itemLocation");
                String date = report.optString("itemDate");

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

                // Do not display reports without an ID.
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
                    item.name.toLowerCase(Locale.ROOT).contains(searchText);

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

    // CREATE ITEM CARD
    private MaterialCardView createItemCard(Item item) {

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(14);

        card.setLayoutParams(cardParams);
        card.setRadius(dp(14));
        card.setCardElevation(dp(2));
        card.setCardBackgroundColor(getColor(R.color.white));
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(getColor(R.color.primary_light));

        LinearLayout content = new LinearLayout(this);

        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(16));

        // ITEM PHOTO
        if (item.photoPath != null && !item.photoPath.trim().isEmpty()) {

            File photoFile = new File(item.photoPath);

            if (photoFile.exists() && photoFile.isFile()) {

                Bitmap bitmap = decodeItemPhoto(item.photoPath);

                if (bitmap != null) {

                    ImageView photo = new ImageView(this);

                    LinearLayout.LayoutParams photoParams =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    dp(160)
                            );

                    photoParams.bottomMargin = dp(12);

                    photo.setLayoutParams(photoParams);
                    photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    photo.setImageBitmap(bitmap);
                    photo.setContentDescription(item.name + " photo");

                    content.addView(photo);
                }
            }
        }

        // ITEM NAME
        content.addView(createText(
                item.name,
                18,
                R.color.text_primary,
                true
        ));

        // CATEGORY
        TextView category = createText(
                item.category,
                13,
                R.color.text_secondary,
                false
        );

        LinearLayout.LayoutParams categoryParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        categoryParams.topMargin = dp(6);

        category.setLayoutParams(categoryParams);

        content.addView(category);

        // STATUS
        TextView status = createText(
                item.status.equalsIgnoreCase("Lost")
                        ? "LOST ITEM" : "FOUND ITEM",
                12,
                R.color.primary,
                true
        );

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        statusParams.topMargin = dp(12);

        status.setLayoutParams(statusParams);

        content.addView(status);

        // LOCATION
        TextView location = createText(
                "Location: " + item.location,
                13,
                R.color.text_secondary,
                false
        );

        LinearLayout.LayoutParams locationParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        locationParams.topMargin = dp(10);

        location.setLayoutParams(locationParams);

        content.addView(location);

        // DATE
        TextView date = createText(
                "Date: " + item.date,
                12,
                R.color.text_secondary,
                false
        );

        LinearLayout.LayoutParams dateParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        dateParams.topMargin = dp(5);

        date.setLayoutParams(dateParams);

        content.addView(date);

        card.addView(content);

        // OPEN ITEM DETAILS
        card.setClickable(true);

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
            intent.putExtra("report_id", item.reportId);
            intent.putExtra("photo_path", item.photoPath);

            startActivity(intent);
        });

        return card;
    }

    // DECODE ITEM PHOTO
    private Bitmap decodeItemPhoto(String photoPath) {

        try {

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
            boolean bold) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(getColor(color));

        if (bold) {

            textView.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
            );
        }

        return textView;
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
        String reportId;
        String photoPath;

        Item(
                String name,
                String category,
                String status,
                String location,
                String date,
                String reportId,
                String photoPath) {

            this.name = name;
            this.category = category;
            this.status = status;
            this.location = location;
            this.date = date;
            this.reportId = reportId;
            this.photoPath = photoPath;
        }
    }
}
