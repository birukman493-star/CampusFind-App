package com.example.campusfind;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class BrowseActivity extends AppCompatActivity {

    private TextInputEditText etBrowseSearch;
    private com.google.android.material.chip.ChipGroup chipGroupStatus;
    private com.google.android.material.chip.ChipGroup chipGroupCategories;
    private LinearLayout llBrowseItems;
    private TextView tvBrowseEmpty;
    private TextView tvBrowseResultsLabel;
    private BottomNavigationView bottomNavigation;
    private FloatingActionButton btnNavReport;
    private com.google.android.material.chip.Chip chipMore;

    private final List<Item> allItems = new ArrayList<>();

    private String selectedMoreCategory = "";
    private boolean moreDialogShowing = false;

    private final String[] moreCategories = {
            "Documents",
            "Accessories",
            "Clothing",
            "Other"
    };

    private final int navy = 0xFF073F91;
    private final int blue = 0xFF1260C5;
    private final int textPrimary = 0xFF092F70;
    private final int textSecondary = 0xFF66758B;
    private final int borderColor = 0xFFE2EAF5;
    private final int lostRed = 0xFFF32643;
    private final int successGreen = 0xFF08A875;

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

    // INITIALIZE VIEWS

    private void initializeViews() {

        etBrowseSearch = findViewById(R.id.et_browse_search);
        chipGroupStatus = findViewById(R.id.chip_group_status);
        chipGroupCategories = findViewById(R.id.chip_group_categories);
        llBrowseItems = findViewById(R.id.ll_browse_items);
        tvBrowseEmpty = findViewById(R.id.tv_browse_empty);
        tvBrowseResultsLabel = findViewById(R.id.tv_browse_results_label);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        btnNavReport = findViewById(R.id.btn_nav_report);
        chipMore = findViewById(R.id.chip_more);
    }

    // LOAD REPORTS

    private void refreshItems() {

        allItems.clear();
        loadSavedReports();
        filterItems();
    }

    private void loadSavedReports() {

        JSONArray reports = ReportStorage.getReports(this);

        if (reports == null) {
            return;
        }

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

                long submittedAt = report.optLong("submittedAt", 0L);

                // EXCLUDE CLAIMED AND RESOLVED REPORTS.

                if ("CLAIMED".equalsIgnoreCase(reportStatus)
                        || "RESOLVED".equalsIgnoreCase(reportStatus)) {
                    continue;
                }

                // ONLY APPROVED LOST AND FOUND REPORTS.

                boolean isApprovedReport =
                        (type.equalsIgnoreCase("Lost")
                                || type.equalsIgnoreCase("Found"))
                                && reportStatus.equalsIgnoreCase("APPROVED");

                if (!isApprovedReport || reportId.isEmpty()) {
                    continue;
                }

                allItems.add(new Item(
                        name,
                        category,
                        type,
                        location,
                        date,
                        description,
                        reportId,
                        photoPath,
                        submittedAt
                ));

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // NEWEST REPORTS FIRST.

        Collections.sort(
                allItems,
                (first, second) ->
                        Long.compare(second.submittedAt, first.submittedAt)
        );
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
                (group, checkedIds) -> {

                    int selectedCategory =
                            chipGroupCategories.getCheckedChipId();

                    if (selectedCategory == R.id.chip_more) {

                        if (!moreDialogShowing) {
                            showMoreCategories();
                        }

                    } else {

                        selectedMoreCategory = "";
                        filterItems();
                    }
                }
        );
    }

    // MORE CATEGORY DIALOG

    private void showMoreCategories() {

        if (moreDialogShowing || chipMore == null) {
            return;
        }

        moreDialogShowing = true;

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Select Category")
                .setItems(moreCategories, (dialogInterface, which) -> {

                    selectedMoreCategory = moreCategories[which];

                    filterItems();
                })
                .setOnCancelListener(dialogInterface -> {

                    selectedMoreCategory = "";

                    if (chipGroupCategories.getCheckedChipId()
                            == R.id.chip_more) {

                        chipGroupCategories.clearCheck();
                    }

                    filterItems();
                })
                .create();

        dialog.setOnDismissListener(dialogInterface ->
                moreDialogShowing = false
        );

        dialog.show();
    }

    // APPLY SEARCH AND FILTERS

    private void filterItems() {

        if (etBrowseSearch == null
                || chipGroupStatus == null
                || chipGroupCategories == null) {
            return;
        }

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

        if (selectedCategory == R.id.chip_bags) {

            categoryFilter = "Accessories";

        } else if (selectedCategory == R.id.chip_phones
                || selectedCategory == R.id.chip_laptops) {

            categoryFilter = "Electronics";

        } else if (selectedCategory == R.id.chip_books) {

            categoryFilter = "Books";

        } else if (selectedCategory == R.id.chip_more) {

            categoryFilter = selectedMoreCategory;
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

        if (tvBrowseResultsLabel != null) {

            int count = items.size();

            tvBrowseResultsLabel.setText(
                    count == 1
                            ? "1 item found"
                            : count + " items found"
            );
        }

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
                    dp(24), dp(38), dp(24), dp(38)
            );

            tvBrowseEmpty.setBackground(
                    createRoundedBackground(Color.WHITE, 20)
            );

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
                        dp(138)
                );

        cardParams.bottomMargin = dp(14);

        card.setLayoutParams(cardParams);
        card.setRadius(dp(20));
        card.setCardElevation(dp(3));
        card.setCardBackgroundColor(Color.WHITE);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(borderColor);
        card.setClickable(true);
        card.setFocusable(true);

        // MAIN ROW

        LinearLayout row = new LinearLayout(this);

        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));

        // ITEM PHOTO

        MaterialCardView photoCard = new MaterialCardView(this);

        LinearLayout.LayoutParams photoParams =
                new LinearLayout.LayoutParams(dp(108), dp(108));

        photoParams.rightMargin = dp(13);

        photoCard.setLayoutParams(photoParams);
        photoCard.setRadius(dp(15));
        photoCard.setCardElevation(0);
        photoCard.setCardBackgroundColor(0xFFF0F4FC);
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
            photo.setPadding(dp(24), dp(24), dp(24), dp(24));
        }

        photo.setContentDescription(item.name + " photo");

        photoCard.addView(photo);
        row.addView(photoCard);

        // DETAILS

        LinearLayout details = new LinearLayout(this);

        details.setOrientation(LinearLayout.VERTICAL);
        details.setGravity(Gravity.CENTER_VERTICAL);

        details.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1
        ));

        // LOST / FOUND BADGE

        boolean lost = item.status.equalsIgnoreCase("Lost");

        TextView status = createText(
                lost ? "⚠  Lost" : "✓  Found",
                12,
                Color.WHITE,
                true
        );

        status.setGravity(Gravity.CENTER);
        status.setIncludeFontPadding(false);
        status.setPadding(dp(11), dp(5), dp(11), dp(5));

        status.setBackground(
                createRoundedBackground(
                        lost ? lostRed : successGreen,
                        30
                )
        );

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(27)
                );

        statusParams.bottomMargin = dp(6);
        status.setLayoutParams(statusParams);

        details.addView(status);

        // ITEM NAME

        TextView name = createText(
                item.name.isEmpty() ? "Unnamed Item" : item.name,
                18,
                textPrimary,
                true
        );

        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);

        details.addView(name);

        // LOCATION ROW

        String location = item.location.isEmpty()
                ? "Location not specified"
                : item.location;

        LinearLayout locationRow = new LinearLayout(this);

        locationRow.setOrientation(LinearLayout.HORIZONTAL);
        locationRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams locationRowParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(23)
                );

        locationRowParams.topMargin = dp(5);
        locationRow.setLayoutParams(locationRowParams);

        ImageView locationIcon = new ImageView(this);

        locationIcon.setImageResource(R.drawable.ic_item_location);
        locationIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        locationIcon.setContentDescription("Location");

        LinearLayout.LayoutParams locationIconParams =
                new LinearLayout.LayoutParams(dp(18), dp(18));

        locationIconParams.gravity = Gravity.CENTER_VERTICAL;
        locationIcon.setLayoutParams(locationIconParams);

        locationRow.addView(locationIcon);

        TextView locationText = createText(
                location,
                14,
                textSecondary,
                false
        );

        locationText.setSingleLine(true);
        locationText.setGravity(Gravity.CENTER_VERTICAL);
        locationText.setEllipsize(TextUtils.TruncateAt.END);

        LinearLayout.LayoutParams locationTextParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1
                );

        locationTextParams.leftMargin = dp(7);
        locationText.setLayoutParams(locationTextParams);

        locationRow.addView(locationText);
        details.addView(locationRow);

        // DATE ROW

        if (item.date != null && !item.date.trim().isEmpty()) {

            LinearLayout dateRow = new LinearLayout(this);

            dateRow.setOrientation(LinearLayout.HORIZONTAL);
            dateRow.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout.LayoutParams dateRowParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(22)
                    );

            dateRowParams.topMargin = dp(2);
            dateRow.setLayoutParams(dateRowParams);

            ImageView dateIcon = new ImageView(this);

            dateIcon.setImageResource(R.drawable.ic_item_date);
            dateIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            dateIcon.setContentDescription("Date");

            LinearLayout.LayoutParams dateIconParams =
                    new LinearLayout.LayoutParams(dp(18), dp(18));

            dateIconParams.gravity = Gravity.CENTER_VERTICAL;
            dateIcon.setLayoutParams(dateIconParams);

            dateRow.addView(dateIcon);

            TextView dateText = createText(
                    item.date,
                    13,
                    textSecondary,
                    false
            );

            dateText.setSingleLine(true);
            dateText.setGravity(Gravity.CENTER_VERTICAL);
            dateText.setEllipsize(TextUtils.TruncateAt.END);

            LinearLayout.LayoutParams dateTextParams =
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            1
                    );

            dateTextParams.leftMargin = dp(7);
            dateText.setLayoutParams(dateTextParams);

            dateRow.addView(dateText);
            details.addView(dateRow);
        }

        row.addView(details);

        // RIGHT ARROW

        TextView arrow = createText(
                "›",
                32,
                blue,
                true
        );

        arrow.setGravity(Gravity.CENTER);

        arrow.setBackground(
                createRoundedBackground(0xFFE5F0FF, 50)
        );

        LinearLayout.LayoutParams arrowParams =
                new LinearLayout.LayoutParams(dp(40), dp(40));

        arrowParams.leftMargin = dp(7);
        arrow.setLayoutParams(arrowParams);

        row.addView(arrow);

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

    // DECODE PHOTO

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
        textView.setIncludeFontPadding(false);

        textView.setTypeface(
                Typeface.create(
                        "sans-serif",
                        bold ? Typeface.BOLD : Typeface.NORMAL
                )
        );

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
                overridePendingTransition(0, 0);

                finish();
                return true;

            } else if (itemId == R.id.nav_browse) {

                return true;

            } else if (itemId == R.id.nav_my_reports) {

                startActivity(new Intent(
                        BrowseActivity.this,
                        MyReportsActivity.class
                ));
                overridePendingTransition(0, 0);

                finish();
                return true;

            } else if (itemId == R.id.nav_profile) {

                startActivity(new Intent(
                        BrowseActivity.this,
                        ProfileActivity.class
                ));
                overridePendingTransition(0, 0);

                finish();
                return true;
            }

            return false;
        });

        bottomNavigation.setSelectedItemId(R.id.nav_browse);
    }

    // REPORT BUTTON

    private void setupReportButton() {

        if (btnNavReport != null) {
            btnNavReport.setOnClickListener(v -> showReportOptions());
        }
    }

    // CREATE REPORT DIALOG

    private void showReportOptions() {

        Dialog dialog = new Dialog(this);

        dialog.setContentView(R.layout.dialog_create_report);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout btnLost =
                dialog.findViewById(R.id.option_lost);

        LinearLayout btnFound =
                dialog.findViewById(R.id.option_found);

        TextView btnCancel =
                dialog.findViewById(R.id.btn_cancel_report);

        if (btnLost == null || btnFound == null || btnCancel == null) {

            Toast.makeText(
                    this,
                    "Unable to open report options.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        btnLost.setOnClickListener(v -> {
            dialog.dismiss();
            openReport("Lost");
        });

        btnFound.setOnClickListener(v -> {
            dialog.dismiss();
            openReport("Found");
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            dialog.getWindow().addFlags(
                    android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND
            );

            dialog.getWindow().setDimAmount(0.65f);

            int width = (int) (
                    getResources().getDisplayMetrics().widthPixels * 0.90
            );

            dialog.getWindow().setLayout(
                    width,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    // OPEN REPORT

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
                .getDisplayMetrics().density + 0.5f);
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
        long submittedAt;

        Item(
                String name,
                String category,
                String status,
                String location,
                String date,
                String description,
                String reportId,
                String photoPath,
                long submittedAt
        ) {

            this.name = name == null ? "" : name;
            this.category = category == null ? "" : category;
            this.status = status == null ? "" : status;
            this.location = location == null ? "" : location;
            this.date = date == null ? "" : date;
            this.description = description == null ? "" : description;
            this.reportId = reportId == null ? "" : reportId;
            this.photoPath = photoPath == null ? "" : photoPath;
            this.submittedAt = submittedAt;
        }
    }
}
