package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

public class ReportStorage {

    private static final String PREF_NAME = "CampusFindReports";
    private static final String REPORTS_KEY = "reports";

    // Existing method retained for compatibility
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

    // Save report including photo path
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
            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            JSONArray reports = getReports(context);

            JSONObject report = new JSONObject();

            String reportId = UUID.randomUUID().toString();

            report.put("reportId", reportId);
            report.put("itemName", itemName);
            report.put("itemCategory", itemCategory);
            report.put("reportType", reportType);
            report.put("itemLocation", itemLocation);
            report.put("itemDate", itemDate);
            report.put("description", description);
            report.put("photoPath", photoPath == null ? "" : photoPath);

            String status =
                    "Found".equalsIgnoreCase(reportType)
                            ? "PENDING"
                            : "ACTIVE";

            report.put("reportStatus", status);
            report.put("submittedAt", System.currentTimeMillis());

            reports.put(report);

            return preferences.edit()
                    .putString(REPORTS_KEY, reports.toString())
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all reports and repair missing IDs
    public static JSONArray getReports(Context context) {

        try {
            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            String savedReports =
                    preferences.getString(REPORTS_KEY, "[]");

            JSONArray reports;

            try {
                reports = new JSONArray(savedReports);
            } catch (Exception e) {
                e.printStackTrace();
                return new JSONArray();
            }

            boolean changed = false;

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.optJSONObject(i);

                if (report == null) {
                    continue;
                }

                String reportId =
                        report.optString("reportId", "").trim();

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
                        .commit();
            }

            return reports;

        } catch (Exception e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }

    // Retrieve one report using its ID
    public static JSONObject getReportById(
            Context context,
            String reportId) {

        if (reportId == null || reportId.trim().isEmpty()) {
            return null;
        }

        JSONArray reports = getReports(context);

        for (int i = 0; i < reports.length(); i++) {

            JSONObject report = reports.optJSONObject(i);

            if (report != null &&
                    reportId.equals(report.optString("reportId"))) {

                return report;
            }
        }

        return null;
    }

    // Update report approval status
    public static boolean updateReportStatus(
            Context context,
            String reportId,
            String newStatus) {

        try {
            if (reportId == null || reportId.trim().isEmpty()
                    || newStatus == null || newStatus.trim().isEmpty()) {
                return false;
            }

            JSONArray reports = getReports(context);

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.optJSONObject(i);

                if (report != null &&
                        reportId.equals(report.optString("reportId"))) {

                    report.put("reportStatus", newStatus);

                    SharedPreferences preferences =
                            context.getSharedPreferences(
                                    PREF_NAME,
                                    Context.MODE_PRIVATE
                            );

                    return preferences.edit()
                            .putString(REPORTS_KEY, reports.toString())
                            .commit();
                }
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}