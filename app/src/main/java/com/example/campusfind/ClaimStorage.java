package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

public class ClaimStorage {

    private static final String PREF_NAME = "CampusFindClaims";
    private static final String CLAIMS_KEY = "claims";

    // Preserve the old method signature.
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
                itemName,
                itemCategory,
                itemStatus,
                itemLocation,
                itemDate,
                description,
                uniqueDetails,
                imageUri,
                ""
        );
    }

    // Preserve the existing method with report ID.
    public static boolean saveClaim(
            Context context,
            String itemName,
            String itemCategory,
            String itemStatus,
            String itemLocation,
            String itemDate,
            String description,
            String uniqueDetails,
            String imageUri,
            String reportId
    ) {
        return saveClaim(
                context,
                itemName,
                itemCategory,
                itemStatus,
                itemLocation,
                itemDate,
                description,
                uniqueDetails,
                imageUri,
                reportId,
                ""
        );
    }

    // Save claim with original item photo and claimant account information.
    public static boolean saveClaim(
            Context context,
            String itemName,
            String itemCategory,
            String itemStatus,
            String itemLocation,
            String itemDate,
            String description,
            String uniqueDetails,
            String imageUri,
            String reportId,
            String itemPhotoPath
    ) {

        if (context == null) {
            return false;
        }

        if (description == null || description.trim().isEmpty()) {
            return false;
        }

        try {

            // Get the currently logged-in user.
            JSONObject currentUser = UserStorage.getCurrentUser(context);

            if (currentUser == null) {
                return false;
            }

            String userId = currentUser.optString("userId", "").trim();

            if (userId.isEmpty()) {
                return false;
            }

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            JSONArray claims = getClaims(context);

            JSONObject claim = new JSONObject();

            // Unique claim ID.
            claim.put(
                    "claimId",
                    UUID.randomUUID().toString()
            );

            // Link claim to its original report.
            claim.put("reportId", safeValue(reportId));

            // Claimant account information.
            claim.put("claimantId", userId);
            claim.put(
                    "claimantName",
                    currentUser.optString("fullName", "")
            );
            claim.put(
                    "claimantEmail",
                    currentUser.optString("email", "")
            );

            // Original item information.
            claim.put("itemName", safeValue(itemName));
            claim.put("itemCategory", safeValue(itemCategory));
            claim.put("itemStatus", safeValue(itemStatus));
            claim.put("itemLocation", safeValue(itemLocation));
            claim.put("itemDate", safeValue(itemDate));

            // Original item's photo.
            claim.put(
                    "itemPhotoPath",
                    safeValue(itemPhotoPath)
            );

            // Ownership information.
            claim.put("description", description.trim());
            claim.put(
                    "uniqueDetails",
                    safeValue(uniqueDetails)
            );

            // Claimant's evidence photo.
            claim.put(
                    "imageUri",
                    safeValue(imageUri)
            );

            // Initial claim status.
            claim.put("claimStatus", "Pending");

            claim.put(
                    "submittedAt",
                    System.currentTimeMillis()
            );

            claims.put(claim);

            return preferences.edit()
                    .putString(CLAIMS_KEY, claims.toString())
                    .commit();

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all saved claims and repair missing IDs.
    public static JSONArray getClaims(Context context) {

        if (context == null) {
            return new JSONArray();
        }

        try {

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            String savedClaims =
                    preferences.getString(CLAIMS_KEY, "[]");

            JSONArray claims;

            try {
                claims = new JSONArray(savedClaims);
            } catch (Exception e) {
                e.printStackTrace();
                return new JSONArray();
            }

            boolean changed = false;

            for (int i = 0; i < claims.length(); i++) {

                JSONObject claim = claims.optJSONObject(i);

                if (claim == null) {
                    continue;
                }

                String claimId =
                        claim.optString("claimId", "").trim();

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
                        .commit();
            }

            return claims;

        } catch (Exception e) {

            e.printStackTrace();
            return new JSONArray();
        }
    }

    // Retrieve claims belonging to one user.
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

            String claimantId =
                    claim.optString("claimantId", "");

            if (userId.equals(claimantId)) {
                userClaims.put(claim);
            }
        }

        return userClaims;
    }

    // Retrieve claims belonging to the currently logged-in user.
    public static JSONArray getClaimsForCurrentUser(Context context) {

        if (context == null) {
            return new JSONArray();
        }

        JSONObject currentUser = UserStorage.getCurrentUser(context);

        if (currentUser == null) {
            return new JSONArray();
        }

        String userId = currentUser.optString("userId", "");

        return getClaimsForUserId(context, userId);
    }

    // Retrieve claims submitted for one Found report.
    // This includes claims from different users because the report
    // owner needs to see all incoming ownership claims.
    public static JSONArray getClaimsForReport(
            Context context,
            String reportId
    ) {

        JSONArray allClaims = getClaims(context);
        JSONArray matchingClaims = new JSONArray();

        if (reportId == null || reportId.trim().isEmpty()) {
            return matchingClaims;
        }

        for (int i = 0; i < allClaims.length(); i++) {

            try {

                JSONObject claim = allClaims.getJSONObject(i);

                String savedReportId =
                        claim.optString("reportId", "");

                if (reportId.equals(savedReportId)) {
                    matchingClaims.put(claim);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return matchingClaims;
    }

    // Update a claim's status.
    public static boolean updateClaimStatus(
            Context context,
            String claimId,
            String newStatus
    ) {

        if (context == null
                || claimId == null
                || claimId.trim().isEmpty()
                || newStatus == null
                || (!newStatus.equalsIgnoreCase("Accepted")
                && !newStatus.equalsIgnoreCase("Rejected"))) {

            return false;
        }

        try {

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            JSONArray claims = getClaims(context);

            boolean found = false;

            for (int i = 0; i < claims.length(); i++) {

                JSONObject claim = claims.optJSONObject(i);

                if (claim != null
                        && claimId.equals(
                        claim.optString("claimId", ""))) {

                    claim.put(
                            "claimStatus",
                            newStatus.equalsIgnoreCase("Accepted")
                                    ? "Accepted"
                                    : "Rejected"
                    );

                    found = true;
                    break;
                }
            }

            if (!found) {
                return false;
            }

            return preferences.edit()
                    .putString(CLAIMS_KEY, claims.toString())
                    .commit();

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }

    private static String safeValue(String value) {
        return value == null ? "" : value.trim();
    }
}
