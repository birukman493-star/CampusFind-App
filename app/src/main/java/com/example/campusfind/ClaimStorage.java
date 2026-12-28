package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

public class ClaimStorage {

    private static final String PREF_NAME = "CampusFindClaims";
    private static final String CLAIMS_KEY = "claims";

    // Save a claim using the older method signature.
    public static boolean saveClaim(
            Context context,
            String itemName,
            String itemCategory,
            String itemStatus,
            String itemLocation,
            String itemDate,
            String description,
            String uniqueDetails,
            String imageUri) {

        return saveClaim(
                context,
                "",
                itemName,
                itemCategory,
                itemStatus,
                itemLocation,
                itemDate,
                "",
                description,
                uniqueDetails,
                imageUri
        );
    }

    // Save a claim with a report ID.
    public static boolean saveClaim(
            Context context,
            String reportId,
            String itemName,
            String itemCategory,
            String itemStatus,
            String itemLocation,
            String itemDate,
            String description,
            String uniqueDetails,
            String imageUri) {

        return saveClaim(
                context,
                reportId,
                itemName,
                itemCategory,
                itemStatus,
                itemLocation,
                itemDate,
                "",
                description,
                uniqueDetails,
                imageUri
        );
    }

    // Save a claim with report ID and item photo path.
    public static boolean saveClaim(
            Context context,
            String reportId,
            String itemName,
            String itemCategory,
            String itemStatus,
            String itemLocation,
            String itemDate,
            String itemPhotoPath,
            String description,
            String uniqueDetails,
            String imageUri) {

        try {
            if (context == null ||
                    description == null ||
                    description.trim().isEmpty()) {
                return false;
            }

            JSONObject currentUser =
                    UserStorage.getCurrentUser(context);

            if (currentUser == null) {
                return false;
            }

            String claimantId =
                    currentUser.optString("userId", "");

            if (claimantId.isEmpty()) {
                return false;
            }

            JSONArray claims = getClaims(context);

            JSONObject claim = new JSONObject();

            claim.put("claimId", UUID.randomUUID().toString());

            claim.put(
                    "reportId",
                    reportId == null ? "" : reportId
            );

            claim.put("claimantId", claimantId);

            claim.put(
                    "claimantName",
                    currentUser.optString("fullName", "")
            );

            claim.put(
                    "claimantEmail",
                    currentUser.optString("email", "")
            );

            claim.put("itemName", itemName);
            claim.put("itemCategory", itemCategory);
            claim.put("itemStatus", itemStatus);
            claim.put("itemLocation", itemLocation);
            claim.put("itemDate", itemDate);

            claim.put(
                    "itemPhotoPath",
                    itemPhotoPath == null ? "" : itemPhotoPath
            );

            claim.put("description", description);
            claim.put("uniqueDetails", uniqueDetails);
            claim.put("imageUri", imageUri);

            claim.put("claimStatus", "Pending");
            claim.put("submittedAt", System.currentTimeMillis());

            claims.put(claim);

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            return preferences.edit()
                    .putString(CLAIMS_KEY, claims.toString())
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all claims.
    public static JSONArray getClaims(Context context) {

        JSONArray claims = new JSONArray();

        if (context == null) {
            return claims;
        }

        try {
            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            String json = preferences.getString(
                    CLAIMS_KEY,
                    "[]"
            );

            claims = new JSONArray(json);

            // Repair missing claim IDs.
            boolean changed = false;

            for (int i = 0; i < claims.length(); i++) {

                JSONObject claim = claims.optJSONObject(i);

                if (claim == null) {
                    continue;
                }

                String claimId =
                        claim.optString("claimId", "");

                if (claimId.isEmpty()) {

                    claim.put(
                            "claimId",
                            UUID.randomUUID().toString()
                    );

                    changed = true;
                }
            }

            if (changed) {
                preferences.edit()
                        .putString(CLAIMS_KEY, claims.toString())
                        .apply();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return claims;
    }

    // Get claims belonging to a particular user.
    public static JSONArray getClaimsForUserId(
            Context context,
            String userId) {

        JSONArray userClaims = new JSONArray();

        if (userId == null || userId.trim().isEmpty()) {
            return userClaims;
        }

        JSONArray claims = getClaims(context);

        for (int i = 0; i < claims.length(); i++) {

            JSONObject claim = claims.optJSONObject(i);

            if (claim == null) {
                continue;
            }

            if (userId.equals(
                    claim.optString("claimantId", ""))) {

                userClaims.put(claim);
            }
        }

        return userClaims;
    }

    // Get claims submitted by the currently logged-in user.
    public static JSONArray getClaimsForCurrentUser(
            Context context) {

        JSONObject currentUser =
                UserStorage.getCurrentUser(context);

        if (currentUser == null) {
            return new JSONArray();
        }

        String userId =
                currentUser.optString("userId", "");

        return getClaimsForUserId(context, userId);
    }

    // Get claims submitted for a particular report.
    public static JSONArray getClaimsForReport(
            Context context,
            String reportId) {

        JSONArray reportClaims = new JSONArray();

        if (reportId == null || reportId.trim().isEmpty()) {
            return reportClaims;
        }

        JSONArray claims = getClaims(context);

        for (int i = 0; i < claims.length(); i++) {

            JSONObject claim = claims.optJSONObject(i);

            if (claim == null) {
                continue;
            }

            if (reportId.equals(
                    claim.optString("reportId", ""))) {

                reportClaims.put(claim);
            }
        }

        return reportClaims;
    }

    // Update claim status.
    public static boolean updateClaimStatus(
            Context context,
            String claimId,
            String newStatus) {

        try {
            if (context == null ||
                    claimId == null ||
                    claimId.trim().isEmpty() ||
                    newStatus == null) {
                return false;
            }

            String status = newStatus.trim();

            if (!status.equalsIgnoreCase("Accepted") &&
                    !status.equalsIgnoreCase("Rejected")) {
                return false;
            }

            // Require a logged-in user.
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

            JSONArray claims = getClaims(context);

            boolean found = false;

            for (int i = 0; i < claims.length(); i++) {

                JSONObject claim = claims.optJSONObject(i);

                if (claim == null) {
                    continue;
                }

                if (!claimId.equals(
                        claim.optString("claimId", ""))) {
                    continue;
                }

                String currentStatus =
                        claim.optString("claimStatus", "");

                // Only pending claims can be reviewed.
                if (!"Pending".equalsIgnoreCase(currentStatus)) {
                    return false;
                }

                String reportId =
                        claim.optString("reportId", "");

                if (reportId.isEmpty()) {
                    return false;
                }

                // Verify that the current user owns the
                // Found report associated with this claim.
                JSONObject report =
                        ReportStorage.getReportById(
                                context,
                                reportId
                        );

                if (report == null) {
                    return false;
                }

                if (!"Found".equalsIgnoreCase(
                        report.optString("reportType", ""))) {
                    return false;
                }

                if (!currentUserId.equals(
                        report.optString("userId", ""))) {
                    return false;
                }

                if (!"APPROVED".equalsIgnoreCase(
                        report.optString("reportStatus", ""))) {
                    return false;
                }

                claim.put("claimStatus", status);
                claim.put("reviewedAt", System.currentTimeMillis());

                found = true;
                break;
            }

            if (!found) {
                return false;
            }

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            return preferences.edit()
                    .putString(CLAIMS_KEY, claims.toString())
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
