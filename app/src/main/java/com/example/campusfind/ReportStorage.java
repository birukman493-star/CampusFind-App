package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

public class ReportStorage {

    private static final String PREF_NAME = "CampusFindReports";
    private static final String REPORTS_KEY = "reports";

    // Save a new report without a photo
    public static boolean saveReport(
            Context context,
            String itemName,
            String itemCategory,
            String reportType,
            String itemLocation,
            String itemDate,
            String description) {

        return saveReport(
                context,
                itemName,
                itemCategory,
                reportType,
                itemLocation,
                itemDate,
                description,
                ""
        );
    }

    // Save a new report with a photo
    public static boolean saveReport(
            Context context,
            String itemName,
            String itemCategory,
            String reportType,
            String itemLocation,
            String itemDate,
            String description,
            String photoPath) {

        try {
            JSONObject currentUser =
                    UserStorage.getCurrentUser(context);

            if (currentUser == null) {
                return false;
            }

            String userId = currentUser.optString("userId", "");

            if (userId.isEmpty()) {
                return false;
            }

            JSONArray reports = getReports(context);

            JSONObject report = new JSONObject();

            report.put("reportId", UUID.randomUUID().toString());

            report.put("userId", userId);
            report.put(
                    "userName",
                    currentUser.optString("fullName", "")
            );
            report.put(
                    "userEmail",
                    currentUser.optString("email", "")
            );

            report.put("itemName", itemName);
            report.put("itemCategory", itemCategory);
            report.put("reportType", reportType);
            report.put("itemLocation", itemLocation);
            report.put("itemDate", itemDate);
            report.put("description", description);
            report.put(
                    "photoPath",
                    photoPath == null ? "" : photoPath
            );

            report.put(
                    "reportStatus",
                    "Found".equalsIgnoreCase(reportType)
                            ? "PENDING"
                            : "ACTIVE"
            );

            report.put("submittedAt", System.currentTimeMillis());

            reports.put(report);

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            return preferences.edit()
                    .putString(REPORTS_KEY, reports.toString())
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all reports
    public static JSONArray getReports(Context context) {

        JSONArray reports = new JSONArray();

        try {
            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            String json = preferences.getString(
                    REPORTS_KEY,
                    "[]"
            );

            reports = new JSONArray(json);

            // Repair missing report IDs
            boolean changed = false;

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.optJSONObject(i);

                if (report == null) {
                    continue;
                }

                String reportId =
                        report.optString("reportId", "");

                if (reportId.isEmpty()) {
                    report.put(
                            "reportId",
                            UUID.randomUUID().toString()
                    );

                    changed = true;
                }
            }

            if (changed) {
                preferences.edit()
                        .putString(REPORTS_KEY, reports.toString())
                        .apply();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return reports;
    }

    // Get reports belonging to a particular user
    public static JSONArray getReportsByUserId(
            Context context,
            String userId) {

        JSONArray userReports = new JSONArray();

        if (userId == null || userId.trim().isEmpty()) {
            return userReports;
        }

        JSONArray reports = getReports(context);

        for (int i = 0; i < reports.length(); i++) {

            JSONObject report = reports.optJSONObject(i);

            if (report == null) {
                continue;
            }

            if (userId.equals(report.optString("userId", ""))) {
                userReports.put(report);
            }
        }

        return userReports;
    }

    // Get reports belonging to the currently logged-in user
    public static JSONArray getReportsForCurrentUser(
            Context context) {

        JSONObject currentUser =
                UserStorage.getCurrentUser(context);

        if (currentUser == null) {
            return new JSONArray();
        }

        String userId = currentUser.optString("userId", "");

        return getReportsByUserId(context, userId);
    }

    // Get one report using its unique report ID
    public static JSONObject getReportById(
            Context context,
            String reportId) {

        if (reportId == null || reportId.trim().isEmpty()) {
            return null;
        }

        JSONArray reports = getReports(context);

        for (int i = 0; i < reports.length(); i++) {

            JSONObject report = reports.optJSONObject(i);

            if (report == null) {
                continue;
            }

            if (reportId.equals(
                    report.optString("reportId", ""))) {

                return report;
            }
        }

        return null;
    }

    // Update an existing report
    public static boolean updateReport(
            Context context,
            String reportId,
            String itemName,
            String itemCategory,
            String itemLocation,
            String itemDate,
            String description,
            String photoPath) {

        try {
            if (reportId == null || reportId.trim().isEmpty()) {
                return false;
            }

            JSONObject currentUser =
                    UserStorage.getCurrentUser(context);

            if (currentUser == null) {
                return false;
            }

            String currentUserId =
                    currentUser.optString("userId", "");

            if (currentUserId.isEmpty()) {
                return false;
            }

            JSONArray reports = getReports(context);

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.optJSONObject(i);

                if (report == null) {
                    continue;
                }

                if (!reportId.equals(
                        report.optString("reportId", ""))) {
                    continue;
                }

                // Only the report owner can edit the report
                if (!currentUserId.equals(
                        report.optString("userId", ""))) {
                    return false;
                }

                report.put("itemName", itemName);
                report.put("itemCategory", itemCategory);
                report.put("itemLocation", itemLocation);
                report.put("itemDate", itemDate);
                report.put("description", description);

                // Preserve existing photo if no new photo is selected
                if (photoPath != null
                        && !photoPath.trim().isEmpty()) {

                    report.put("photoPath", photoPath);
                }

                SharedPreferences preferences =
                        context.getSharedPreferences(
                                PREF_NAME,
                                Context.MODE_PRIVATE
                        );

                return preferences.edit()
                        .putString(REPORTS_KEY, reports.toString())
                        .commit();
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update a pending Found report status
    public static boolean updateReportStatus(
            Context context,
            String reportId,
            String newStatus) {

        try {
            if (context == null ||
                    reportId == null ||
                    reportId.trim().isEmpty() ||
                    newStatus == null) {
                return false;
            }

            String status = newStatus.trim().toUpperCase();

            if (!status.equals("APPROVED") &&
                    !status.equals("REJECTED")) {
                return false;
            }

            JSONArray reports = getReports(context);

            boolean reportFound = false;

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.optJSONObject(i);

                if (report == null) {
                    continue;
                }

                String savedReportId =
                        report.optString("reportId", "").trim();

                if (!reportId.trim().equals(savedReportId)) {
                    continue;
                }

                // Only Found reports can be approved or rejected
                String reportType =
                        report.optString("reportType", "").trim();

                if (!"Found".equalsIgnoreCase(reportType)) {
                    return false;
                }

                // Only pending reports can be reviewed
                String currentStatus =
                        report.optString("reportStatus", "").trim();

                if (!"PENDING".equalsIgnoreCase(currentStatus)) {
                    return false;
                }

                report.put("reportStatus", status);

                reportFound = true;
                break;
            }

            if (!reportFound) {
                return false;
            }

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            // Save synchronously
            boolean saved = preferences.edit()
                    .putString(REPORTS_KEY, reports.toString())
                    .commit();

            if (!saved) {
                return false;
            }

            // Verify saved status
            JSONArray savedReports = getReports(context);

            for (int i = 0; i < savedReports.length(); i++) {

                JSONObject savedReport =
                        savedReports.optJSONObject(i);

                if (savedReport == null) {
                    continue;
                }

                if (reportId.trim().equals(
                        savedReport.optString("reportId", "").trim())) {

                    return status.equalsIgnoreCase(
                            savedReport.optString("reportStatus", "")
                    );
                }
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
