package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.UUID;

public class ClaimStorage {

    private static final String PREF_NAME = "CampusFindClaims";
    private static final String CLAIMS_KEY = "claims";

    // ---------------------------------------------------------
    // SAVE CLAIM - ORIGINAL COMPATIBILITY OVERLOADS
    // ---------------------------------------------------------

    public static boolean saveClaim(
            Context context,
            String itemName,
            String itemCategory,
            String itemStatus,
            String itemLocation,
            String itemDate,
            String description,
            String uniqueDetails,
            String imageUri
    ) {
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
            String imageUri
    ) {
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

    // Full overload used by SubmitClaimActivity.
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
            String imageUri
    ) {

        try {
            if (context == null) {
                return false;
            }

            JSONObject currentUser = UserStorage.getCurrentUser(context);

            if (currentUser == null) {
                return false;
            }

            String claimantId = currentUser.optString("userId", "");

            if (claimantId.isEmpty()) {
                return false;
            }

            if (description == null || description.trim().isEmpty()) {
                return false;
            }

            SharedPreferences preferences =
                    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

            JSONArray claims = getClaims(context);

            JSONObject claim = new JSONObject();

            String claimId = UUID.randomUUID().toString();

            claim.put("claimId", claimId);
            claim.put("reportId", reportId == null ? "" : reportId);

            claim.put("claimantId", claimantId);
            claim.put("claimantName",
                    currentUser.optString("fullName", ""));
            claim.put("claimantEmail",
                    currentUser.optString("email", ""));

            claim.put("itemName", itemName);
            claim.put("itemCategory", itemCategory);
            claim.put("itemStatus", itemStatus);
            claim.put("itemLocation", itemLocation);
            claim.put("itemDate", itemDate);

            claim.put("itemPhotoPath",
                    itemPhotoPath == null ? "" : itemPhotoPath);

            claim.put("description", description);
            claim.put("uniqueDetails", uniqueDetails);
            claim.put("imageUri", imageUri);

            // Finder's decision.
            claim.put("claimStatus", "Pending");

            // Claimant's confirmation.
            claim.put("claimantConfirmation", "Pending");

            // Admin's final decision.
            claim.put("adminDecision", "Pending");

            claim.put("submittedAt", System.currentTimeMillis());

            claims.put(claim);

            return preferences.edit()
                    .putString(CLAIMS_KEY, claims.toString())
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------------------------------------------------
    // GET ALL CLAIMS
    // ---------------------------------------------------------

    public static JSONArray getClaims(Context context) {

        if (context == null) {
            return new JSONArray();
        }

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String savedClaims = preferences.getString(CLAIMS_KEY, "[]");

        try {
            JSONArray claims = new JSONArray(savedClaims);
            boolean changed = false;

            for (int i = 0; i < claims.length(); i++) {

                JSONObject claim = claims.optJSONObject(i);

                if (claim == null) {
                    continue;
                }

                // Repair missing IDs without changing existing IDs.
                if (claim.optString("claimId", "").isEmpty()) {
                    claim.put("claimId", UUID.randomUUID().toString());
                    changed = true;
                }

                // Add new workflow fields to older claims.
                if (!claim.has("claimantConfirmation")) {
                    claim.put("claimantConfirmation", "Pending");
                    changed = true;
                }

                if (!claim.has("adminDecision")) {
                    claim.put("adminDecision", "Pending");
                    changed = true;
                }
            }

            if (changed) {
                preferences.edit()
                        .putString(CLAIMS_KEY, claims.toString())
                        .apply();
            }

            return claims;

        } catch (JSONException e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }

    // ---------------------------------------------------------
    // GET CLAIMS BY CLAIMANT
    // ---------------------------------------------------------

    public static JSONArray getClaimsForUserId(
            Context context,
            String userId
    ) {

        JSONArray allClaims = getClaims(context);
        JSONArray userClaims = new JSONArray();

        if (userId == null || userId.trim().isEmpty()) {
            return userClaims;
        }

        for (int i = 0; i < allClaims.length(); i++) {

            JSONObject claim = allClaims.optJSONObject(i);

            if (claim == null) {
                continue;
            }

            if (userId.equals(claim.optString("claimantId", ""))) {
                userClaims.put(claim);
            }
        }

        return userClaims;
    }

    public static JSONArray getClaimsForCurrentUser(Context context) {

        JSONObject currentUser = UserStorage.getCurrentUser(context);

        if (currentUser == null) {
            return new JSONArray();
        }

        return getClaimsForUserId(
                context,
                currentUser.optString("userId", "")
        );
    }

    // ---------------------------------------------------------
    // GET CLAIMS FOR A SPECIFIC FOUND REPORT
    // ---------------------------------------------------------

    public static JSONArray getClaimsForReport(
            Context context,
            String reportId
    ) {

        JSONArray allClaims = getClaims(context);
        JSONArray reportClaims = new JSONArray();

        if (reportId == null || reportId.trim().isEmpty()) {
            return reportClaims;
        }

        for (int i = 0; i < allClaims.length(); i++) {

            JSONObject claim = allClaims.optJSONObject(i);

            if (claim == null) {
                continue;
            }

            if (reportId.equals(claim.optString("reportId", ""))) {
                reportClaims.put(claim);
            }
        }

        return reportClaims;
    }

    // ---------------------------------------------------------
    // FINDER ACCEPTS OR REJECTS A CLAIM
    // ---------------------------------------------------------

    public static boolean updateClaimStatus(
            Context context,
            String claimId,
            String newStatus
    ) {

        if (context == null
                || claimId == null
                || (!"Accepted".equalsIgnoreCase(newStatus)
                && !"Rejected".equalsIgnoreCase(newStatus))) {
            return false;
        }

        JSONObject currentUser = UserStorage.getCurrentUser(context);

        if (currentUser == null) {
            return false;
        }

        String currentUserId = currentUser.optString("userId", "");

        JSONArray claims = getClaims(context);

        for (int i = 0; i < claims.length(); i++) {

            JSONObject claim = claims.optJSONObject(i);

            if (claim == null
                    || !claimId.equals(claim.optString("claimId", ""))) {
                continue;
            }

            String currentStatus = claim.optString("claimStatus", "Pending");

            if (!"Pending".equalsIgnoreCase(currentStatus)) {
                return false;
            }

            String reportId = claim.optString("reportId", "");

            JSONObject report =
                    ReportStorage.getReportById(context, reportId);

            if (report == null) {
                return false;
            }

            // Only the finder who owns the report can decide.
            String reportOwnerId = report.optString("userId", "");

            if (!currentUserId.equals(reportOwnerId)) {
                return false;
            }

            // Only approved Found reports can receive claims.
            if (!"Found".equalsIgnoreCase(
                    report.optString("reportType", ""))) {
                return false;
            }

            if (!"APPROVED".equalsIgnoreCase(
                    report.optString("reportStatus", ""))) {
                return false;
            }

            try {
                claim.put("claimStatus", newStatus);
                claim.put("reviewedAt", System.currentTimeMillis());

                // If accepted, claimant confirmation is required.
                if ("Accepted".equalsIgnoreCase(newStatus)) {
                    claim.put("claimantConfirmation", "Pending");
                }

                return saveClaims(context, claims);

            } catch (JSONException e) {
                e.printStackTrace();
                return false;
            }
        }

        return false;
    }

    // ---------------------------------------------------------
    // CLAIMANT CONFIRMS OR DECLINES AN ACCEPTED CLAIM
    // ---------------------------------------------------------

    public static boolean updateClaimantConfirmation(
            Context context,
            String claimId,
            String confirmation
    ) {

        if (context == null
                || claimId == null
                || (!"Confirmed".equalsIgnoreCase(confirmation)
                && !"Declined".equalsIgnoreCase(confirmation))) {
            return false;
        }

        JSONObject currentUser = UserStorage.getCurrentUser(context);

        if (currentUser == null) {
            return false;
        }

        String currentUserId = currentUser.optString("userId", "");

        JSONArray claims = getClaims(context);

        for (int i = 0; i < claims.length(); i++) {

            JSONObject claim = claims.optJSONObject(i);

            if (claim == null
                    || !claimId.equals(claim.optString("claimId", ""))) {
                continue;
            }

            // Only the claimant can confirm.
            if (!currentUserId.equals(
                    claim.optString("claimantId", ""))) {
                return false;
            }

            // Finder must have accepted first.
            if (!"Accepted".equalsIgnoreCase(
                    claim.optString("claimStatus", ""))) {
                return false;
            }

            if (!"Pending".equalsIgnoreCase(
                    claim.optString("claimantConfirmation", "Pending"))) {
                return false;
            }

            try {
                claim.put("claimantConfirmation", confirmation);
                claim.put("claimantConfirmedAt", System.currentTimeMillis());

                return saveClaims(context, claims);

            } catch (JSONException e) {
                e.printStackTrace();
                return false;
            }
        }

        return false;
    }

    // ---------------------------------------------------------
    // GET CLAIMS WAITING FOR ADMIN FINAL REVIEW
    // ---------------------------------------------------------

    public static JSONArray getClaimsPendingAdminReview(Context context) {

        JSONArray allClaims = getClaims(context);
        JSONArray pendingClaims = new JSONArray();

        for (int i = 0; i < allClaims.length(); i++) {

            JSONObject claim = allClaims.optJSONObject(i);

            if (claim == null) {
                continue;
            }

            boolean finderAccepted =
                    "Accepted".equalsIgnoreCase(
                            claim.optString("claimStatus", ""));

            boolean claimantConfirmed =
                    "Confirmed".equalsIgnoreCase(
                            claim.optString("claimantConfirmation", ""));

            boolean adminPending =
                    "Pending".equalsIgnoreCase(
                            claim.optString("adminDecision", "Pending"));

            if (finderAccepted && claimantConfirmed && adminPending) {
                pendingClaims.put(claim);
            }
        }

        return pendingClaims;
    }

    // ---------------------------------------------------------
    // ADMIN MAKES THE FINAL DECISION
    // ---------------------------------------------------------

    public static boolean updateAdminDecision(
            Context context,
            String claimId,
            String decision
    ) {

        if (context == null
                || claimId == null
                || claimId.trim().isEmpty()
                || (!"Approved".equalsIgnoreCase(decision)
                && !"Rejected".equalsIgnoreCase(decision))) {
            return false;
        }

        JSONObject currentUser = UserStorage.getCurrentUser(context);

        if (currentUser == null
                || !"ADMIN".equalsIgnoreCase(
                currentUser.optString("role", ""))) {
            return false;
        }

        JSONArray claims = getClaims(context);

        for (int i = 0; i < claims.length(); i++) {

            JSONObject claim = claims.optJSONObject(i);

            if (claim == null
                    || !claimId.equals(claim.optString("claimId", ""))) {
                continue;
            }

            if (!"Accepted".equalsIgnoreCase(
                    claim.optString("claimStatus", ""))) {
                return false;
            }

            if (!"Confirmed".equalsIgnoreCase(
                    claim.optString("claimantConfirmation", ""))) {
                return false;
            }

            if (!"Pending".equalsIgnoreCase(
                    claim.optString("adminDecision", "Pending"))) {
                return false;
            }

            String reportId = claim.optString("reportId", "").trim();

            // Verify the associated Found report before changing the claim.
            if ("Approved".equalsIgnoreCase(decision)) {

                JSONObject report = ReportStorage.getReportById(
                        context,
                        reportId
                );

                if (report == null
                        || !"Found".equalsIgnoreCase(
                        report.optString("reportType", ""))
                        || !"APPROVED".equalsIgnoreCase(
                        report.optString("reportStatus", ""))) {
                    return false;
                }
            }

            try {

                // Save the admin decision first.
                claim.put("adminDecision", decision);
                claim.put("adminReviewedAt", System.currentTimeMillis());
                claim.put("adminReviewerId",
                        currentUser.optString("userId", ""));

                boolean claimSaved = saveClaims(context, claims);

                if (!claimSaved) {
                    return false;
                }

                // Only final admin approval marks the Found report CLAIMED.
                if ("Approved".equalsIgnoreCase(decision)) {

                    boolean reportUpdated =
                            ReportStorage.markFoundReportClaimedByAdmin(
                                    context,
                                    reportId
                            );

                    if (!reportUpdated) {

                        // Restore the claim to Pending if report update fails.
                        claim.put("adminDecision", "Pending");
                        claim.remove("adminReviewedAt");
                        claim.remove("adminReviewerId");

                        boolean rollbackSaved = saveClaims(context, claims);

                        if (!rollbackSaved) {
                            android.util.Log.e(
                                    "ClaimStorage",
                                    "Could not restore claim decision after report update failed. Claim ID: "
                                            + claimId
                            );
                        }

                        return false;
                    }
                }

                return true;

            } catch (JSONException e) {
                e.printStackTrace();
                return false;
            }
        }

        return false;
    }

    // ---------------------------------------------------------
    // SAVE CLAIM ARRAY
    // ---------------------------------------------------------

    private static boolean saveClaims(
            Context context,
            JSONArray claims
    ) {

        if (context == null || claims == null) {
            return false;
        }

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        return preferences.edit()
                .putString(CLAIMS_KEY, claims.toString())
                .commit();
    }
}
