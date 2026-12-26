package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

public class ClaimStorage {

    private static final String PREF_NAME = "CampusFindClaims";
    private static final String CLAIMS_KEY = "claims";

    // Save a new claim using the old method signature.
    // This preserves compatibility with existing code.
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

    // Save a new claim with its original Found report ID.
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

        try {

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            PREF_NAME,
                            Context.MODE_PRIVATE
                    );

            JSONArray claims = getClaims(context);

            JSONObject claim = new JSONObject();

            claim.put("claimId", UUID.randomUUID().toString());

            // Original Found report identifier
            claim.put("reportId", reportId == null ? "" : reportId);

            // Item information
            claim.put("itemName", itemName);
            claim.put("itemCategory", itemCategory);
            claim.put("itemStatus", itemStatus);
            claim.put("itemLocation", itemLocation);
            claim.put("itemDate", itemDate);

            // Ownership evidence
            claim.put("description", description);
            claim.put("uniqueDetails", uniqueDetails);
            claim.put("imageUri", imageUri);

            // Initial claim status
            claim.put("claimStatus", "Pending");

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

    // Retrieve all saved claims and repair missing IDs.
    public static JSONArray getClaims(Context context) {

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

    // Retrieve claims belonging to one Found report.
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

        if (claimId == null || claimId.trim().isEmpty()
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

                if (claim != null &&
                        claimId.equals(claim.optString("claimId", ""))) {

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
}