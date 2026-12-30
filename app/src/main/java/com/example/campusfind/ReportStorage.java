package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class ReportStorage {

    private static final String PREF_NAME = "CampusFindReports";
    private static final String REPORTS_KEY = "reports";

    // Save a new report without a photo.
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

    // Save a new report with a photo.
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
            if (context == null) {
                return false;
            }

            JSONObject currentUser = UserStorage.getCurrentUser(context);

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
            report.put("userName", currentUser.optString("fullName", ""));
            report.put("userEmail", currentUser.optString("email", ""));

            report.put("itemName", itemName);
            report.put("itemCategory", itemCategory);
            report.put("reportType", reportType);
            report.put("itemLocation", itemLocation);
            report.put("itemDate", itemDate);
            report.put("description", description);
            report.put("photoPath", photoPath == null ? "" : photoPath);

            // Both Lost and Found reports require admin approval.
            report.put("reportStatus", "PENDING");
            report.put("submittedAt", System.currentTimeMillis());

            reports.put(report);

            SharedPreferences preferences = context.getSharedPreferences(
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

    // Get all reports and repair missing IDs / migrate old Lost statuses.
    public static JSONArray getReports(Context context) {

        JSONArray reports = new JSONArray();

        if (context == null) {
            return reports;
        }

        try {
            SharedPreferences preferences = context.getSharedPreferences(
                    PREF_NAME,
                    Context.MODE_PRIVATE
            );

            String json = preferences.getString(REPORTS_KEY, "[]");
            reports = new JSONArray(json);

            boolean changed = false;

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.optJSONObject(i);

                if (report == null) {
                    continue;
                }

                String reportId = report.optString("reportId", "");

                if (reportId.trim().isEmpty()) {
                    report.put("reportId", UUID.randomUUID().toString());
                    changed = true;
                }

                String reportType =
                        report.optString("reportType", "").trim();

                String reportStatus =
                        report.optString("reportStatus", "").trim();

                // Preserve the existing migration rule.
                // Do not change CLAIMED reports.
                if ("Lost".equalsIgnoreCase(reportType)
                        && "ACTIVE".equalsIgnoreCase(reportStatus)) {

                    report.put("reportStatus", "PENDING");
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

    // Delete reports matching specific item names.
    // Matching is case-insensitive and ignores surrounding spaces.
    public static boolean deleteReportsByItemNames(
            Context context,
            String... itemNames) {

        if (context == null || itemNames == null || itemNames.length == 0) {
            return false;
        }

        try {
            Set<String> namesToDelete = new HashSet<>();

            for (String name : itemNames) {
                if (name != null && !name.trim().isEmpty()) {
                    namesToDelete.add(
                            name.trim().toLowerCase(Locale.ROOT)
                    );
                }
            }

            if (namesToDelete.isEmpty()) {
                return false;
            }

            JSONArray existingReports = getReports(context);
            JSONArray remainingReports = new JSONArray();

            boolean deletedAny = false;

            for (int i = 0; i < existingReports.length(); i++) {

                JSONObject report = existingReports.optJSONObject(i);

                if (report == null) {
                    remainingReports.put(existingReports.opt(i));
                    continue;
                }

                String itemName = report.optString(
                        "itemName", ""
                ).trim().toLowerCase(Locale.ROOT);

                if (namesToDelete.contains(itemName)) {
                    deletedAny = true;
                } else {
                    remainingReports.put(report);
                }
            }

            if (!deletedAny) {
                return true;
            }

            SharedPreferences preferences = context.getSharedPreferences(
                    PREF_NAME,
                    Context.MODE_PRIVATE
            );

            return preferences.edit()
                    .putString(REPORTS_KEY, remainingReports.toString())
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a report by its unique ID (Admin action).
    public static boolean deleteReportById(Context context, String reportId) {
        if (context == null || reportId == null || reportId.trim().isEmpty()) {
            return false;
        }

        try {
            JSONArray existingReports = getReports(context);
            JSONArray remainingReports = new JSONArray();
            boolean deleted = false;

            for (int i = 0; i < existingReports.length(); i++) {
                JSONObject report = existingReports.optJSONObject(i);
                if (report == null) {
                    continue;
                }

                String id = report.optString("reportId", "").trim();
                if (reportId.trim().equalsIgnoreCase(id)) {
                    deleted = true;
                } else {
                    remainingReports.put(report);
                }
            }

            if (!deleted) {
                return true;
            }

            // Clean up related claims and responses safely
            ClaimStorage.deleteClaimsForReport(context, reportId);

            try {
                SharedPreferences respPrefs = context.getSharedPreferences(
                        "CampusFindResponses",
                        Context.MODE_PRIVATE
                );
                JSONArray responses = new JSONArray(
                        respPrefs.getString("responses", "[]")
                );
                JSONArray remainingResponses = new JSONArray();
                for (int i = 0; i < responses.length(); i++) {
                    JSONObject resp = responses.optJSONObject(i);
                    if (resp != null && !reportId.trim().equalsIgnoreCase(
                            resp.optString("reportId", "").trim())) {
                        remainingResponses.put(resp);
                    }
                }
                respPrefs.edit()
                        .putString("responses", remainingResponses.toString())
                        .commit();
            } catch (Exception e) {
                e.printStackTrace();
            }

            SharedPreferences preferences = context.getSharedPreferences(
                    PREF_NAME,
                    Context.MODE_PRIVATE
            );

            return preferences.edit()
                    .putString(REPORTS_KEY, remainingReports.toString())
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get reports belonging to a particular user.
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

    // Get reports belonging to the currently logged-in user.
    public static JSONArray getReportsForCurrentUser(Context context) {

        JSONObject currentUser = UserStorage.getCurrentUser(context);

        if (currentUser == null) {
            return new JSONArray();
        }

        String userId = currentUser.optString("userId", "");

        return getReportsByUserId(context, userId);
    }

    // Get one report using its unique report ID.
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

            if (reportId.equals(report.optString("reportId", ""))) {
                return report;
            }
        }

        return null;
    }

    // Update an existing report.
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
            if (context == null
                    || reportId == null
                    || reportId.trim().isEmpty()) {
                return false;
            }

            JSONObject currentUser = UserStorage.getCurrentUser(context);

            if (currentUser == null) {
                return false;
            }

            String currentUserId = currentUser.optString("userId", "");

            if (currentUserId.isEmpty()) {
                return false;
            }

            JSONArray reports = getReports(context);

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.optJSONObject(i);

                if (report == null) {
                    continue;
                }

                if (!reportId.equals(report.optString("reportId", ""))) {
                    continue;
                }

                // Only the report owner can edit the report.
                if (!currentUserId.equals(report.optString("userId", ""))) {
                    return false;
                }

                report.put("itemName", itemName);
                report.put("itemCategory", itemCategory);
                report.put("itemLocation", itemLocation);
                report.put("itemDate", itemDate);
                report.put("description", description);

                // Preserve existing photo if no new photo is selected.
                if (photoPath != null && !photoPath.trim().isEmpty()) {
                    report.put("photoPath", photoPath);
                }

                SharedPreferences preferences = context.getSharedPreferences(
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

    // Update a pending Lost or Found report status.
    // Only an authenticated administrator can approve or reject.
    public static boolean updateReportStatus(
            Context context,
            String reportId,
            String newStatus) {

        try {
            if (context == null
                    || reportId == null
                    || reportId.trim().isEmpty()
                    || newStatus == null) {
                return false;
            }

            JSONObject currentUser = UserStorage.getCurrentUser(context);

            if (currentUser == null
                    || !"ADMIN".equalsIgnoreCase(
                    currentUser.optString("role", ""))) {
                return false;
            }

            String status = newStatus.trim().toUpperCase(Locale.ROOT);

            if (!status.equals("APPROVED")
                    && !status.equals("REJECTED")) {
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

                String reportType =
                        report.optString("reportType", "").trim();

                if (!"Lost".equalsIgnoreCase(reportType)
                        && !"Found".equalsIgnoreCase(reportType)) {
                    return false;
                }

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

            SharedPreferences preferences = context.getSharedPreferences(
                    PREF_NAME,
                    Context.MODE_PRIVATE
            );

            boolean saved = preferences.edit()
                    .putString(REPORTS_KEY, reports.toString())
                    .commit();

            if (!saved) {
                return false;
            }

            JSONObject savedReport = getReportById(context, reportId.trim());

            return savedReport != null
                    && status.equalsIgnoreCase(
                    savedReport.optString("reportStatus", "")
            );

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Mark an approved Lost report as CLAIMED after its owner accepts
    // a finder's response. Only the owner of that Lost report can do this.
    public static boolean markLostReportClaimed(
            Context context,
            String reportId) {

        return markReportClaimedByOwner(context, reportId, "Lost");
    }

    // Mark an approved Found report as CLAIMED after the admin's
    // final approval of a confirmed ownership claim.
    // Only an authenticated administrator can do this.
    public static boolean markFoundReportClaimed(
            Context context,
            String reportId) {

        return markFoundReportClaimedByAdmin(context, reportId);
    }

    // Explicit admin-only method for final Found claim approval.
    public static boolean markFoundReportClaimedByAdmin(
            Context context,
            String reportId) {

        try {
            if (context == null
                    || reportId == null
                    || reportId.trim().isEmpty()) {
                return false;
            }

            JSONObject currentUser = UserStorage.getCurrentUser(context);

            // Require administrator role.
            if (currentUser == null
                    || !"ADMIN".equalsIgnoreCase(
                    currentUser.optString("role", ""))) {
                return false;
            }

            JSONArray reports = getReports(context);

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.optJSONObject(i);

                if (report == null) {
                    continue;
                }

                if (!reportId.trim().equals(
                        report.optString("reportId", "").trim())) {
                    continue;
                }

                // Only Found reports can be completed through this method.
                if (!"Found".equalsIgnoreCase(
                        report.optString("reportType", "").trim())) {
                    return false;
                }

                // Only approved reports can be claimed.
                if (!"APPROVED".equalsIgnoreCase(
                        report.optString("reportStatus", "").trim())) {
                    return false;
                }

                report.put("reportStatus", "CLAIMED");
                report.put("claimedAt", System.currentTimeMillis());
                report.put(
                        "claimedByAdminId",
                        currentUser.optString("userId", "")
                );

                SharedPreferences preferences = context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

                boolean saved = preferences.edit()
                        .putString(REPORTS_KEY, reports.toString())
                        .commit();

                if (!saved) {
                    return false;
                }

                JSONObject savedReport = getReportById(
                        context,
                        reportId.trim()
                );

                return savedReport != null
                        && "CLAIMED".equalsIgnoreCase(
                        savedReport.optString("reportStatus", "")
                );
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Shared implementation for marking an approved Lost report as CLAIMED.
    // Only the owner of the report can do this.
    private static boolean markReportClaimedByOwner(
            Context context,
            String reportId,
            String expectedType) {

        try {
            if (context == null
                    || reportId == null
                    || reportId.trim().isEmpty()
                    || expectedType == null) {
                return false;
            }

            // This owner-authorized method is intentionally restricted to Lost.
            if (!"Lost".equalsIgnoreCase(expectedType)) {
                return false;
            }

            JSONObject currentUser = UserStorage.getCurrentUser(context);

            if (currentUser == null) {
                return false;
            }

            String currentUserId =
                    currentUser.optString("userId", "").trim();

            if (currentUserId.isEmpty()) {
                return false;
            }

            JSONArray reports = getReports(context);

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.optJSONObject(i);

                if (report == null) {
                    continue;
                }

                if (!reportId.trim().equals(
                        report.optString("reportId", "").trim())) {
                    continue;
                }

                // Only the owner can mark their own Lost report as CLAIMED.
                String reportOwnerId =
                        report.optString("userId", "").trim();

                if (!currentUserId.equals(reportOwnerId)) {
                    return false;
                }

                String reportType =
                        report.optString("reportType", "").trim();

                if (!"Lost".equalsIgnoreCase(reportType)) {
                    return false;
                }

                // Only an approved report can be marked as claimed.
                String currentStatus =
                        report.optString("reportStatus", "").trim();

                if (!"APPROVED".equalsIgnoreCase(currentStatus)) {
                    return false;
                }

                report.put("reportStatus", "RESOLVED");
                report.put("resolvedAt", System.currentTimeMillis());
                report.put("claimedAt", System.currentTimeMillis());

                SharedPreferences preferences =
                        context.getSharedPreferences(
                                PREF_NAME,
                                Context.MODE_PRIVATE
                        );

                boolean saved = preferences.edit()
                        .putString(REPORTS_KEY, reports.toString())
                        .commit();

                if (!saved) {
                    return false;
                }

                JSONObject savedReport =
                        getReportById(context, reportId.trim());

                if (savedReport == null) {
                    return false;
                }

                String savedStatus = savedReport.optString("reportStatus", "");

                return "RESOLVED".equalsIgnoreCase(savedStatus)
                        || "CLAIMED".equalsIgnoreCase(savedStatus);
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
