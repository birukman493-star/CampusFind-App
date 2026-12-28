package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class StudentDataReset {

    private static final String USERS_PREF = "CampusFindUsers";
    private static final String USERS_KEY = "users";

    private static final String SESSION_PREF = "CampusFindSession";
    private static final String SESSION_KEY = "current_user_email";

    private static final String REPORTS_PREF = "CampusFindReports";
    private static final String REPORTS_KEY = "reports";

    private static final String CLAIMS_PREF = "CampusFindClaims";
    private static final String CLAIMS_KEY = "claims";

    private static final String RESPONSES_PREF = "CampusFindResponses";
    private static final String RESPONSES_KEY = "responses";

    private StudentDataReset() {
        // Utility class
    }

    public static String resetAllStudentData(Context context) throws Exception {

        Context appContext = context.getApplicationContext();

        SharedPreferences usersPrefs =
                appContext.getSharedPreferences(USERS_PREF, Context.MODE_PRIVATE);

        SharedPreferences sessionPrefs =
                appContext.getSharedPreferences(SESSION_PREF, Context.MODE_PRIVATE);

        SharedPreferences reportsPrefs =
                appContext.getSharedPreferences(REPORTS_PREF, Context.MODE_PRIVATE);

        SharedPreferences claimsPrefs =
                appContext.getSharedPreferences(CLAIMS_PREF, Context.MODE_PRIVATE);

        SharedPreferences responsesPrefs =
                appContext.getSharedPreferences(RESPONSES_PREF, Context.MODE_PRIVATE);

        // Read and validate all data before changing anything.
        JSONArray users = readArray(usersPrefs, USERS_KEY);
        JSONArray reports = readArray(reportsPrefs, REPORTS_KEY);
        JSONArray claims = readArray(claimsPrefs, CLAIMS_KEY);
        JSONArray responses = readArray(responsesPrefs, RESPONSES_KEY);

        String loggedInEmail = sessionPrefs.getString(SESSION_KEY, "");

        Set<String> studentIds = new HashSet<>();
        Set<String> studentEmails = new HashSet<>();

        JSONArray remainingUsers = new JSONArray();

        int deletedUsers = 0;

        // Keep ADMIN accounts. Identify all other accounts as student accounts.
        boolean adminSession = false;

        for (int i = 0; i < users.length(); i++) {
            JSONObject user = users.getJSONObject(i);

            String role = user.optString("role", "").trim();
            String email = normalize(user.optString("email", ""));
            String userId = user.optString("userId", "").trim();

            if ("ADMIN".equalsIgnoreCase(role)) {
                remainingUsers.put(user);

                if (!email.isEmpty()
                        && email.equals(normalize(loggedInEmail))) {
                    adminSession = true;
                }

            } else {
                deletedUsers++;

                if (!userId.isEmpty()) {
                    studentIds.add(userId);
                }

                if (!email.isEmpty()) {
                    studentEmails.add(email);
                }
            }
        }

        // Do not proceed if the administrator account is missing.
        if (remainingUsers.length() == 0) {
            throw new IllegalStateException(
                    "No administrator account was found. No data was changed."
            );
        }

        // Only an authenticated administrator may run this reset.
        if (!adminSession) {
            throw new SecurityException(
                    "Please log in with the administrator account before resetting."
            );
        }

        // Remove reports belonging to deleted student accounts.
        JSONArray remainingReports = new JSONArray();
        Set<String> deletedReportIds = new HashSet<>();
        Set<String> photosToDelete = new HashSet<>();

        int deletedReports = 0;

        for (int i = 0; i < reports.length(); i++) {
            JSONObject report = reports.getJSONObject(i);

            boolean belongsToStudent = isStudentRecord(
                    report.optString("userId", ""),
                    report.optString("userEmail", ""),
                    studentIds,
                    studentEmails
            );

            if (belongsToStudent) {
                deletedReports++;

                String reportId = report.optString("reportId", "");
                if (!reportId.isEmpty()) {
                    deletedReportIds.add(reportId);
                }

                addPhotoPath(photosToDelete,
                        report.optString("photoPath", ""));

            } else {
                remainingReports.put(report);
            }
        }

        // Remove claims submitted by students or linked to deleted reports.
        JSONArray remainingClaims = new JSONArray();
        int deletedClaims = 0;

        for (int i = 0; i < claims.length(); i++) {
            JSONObject claim = claims.getJSONObject(i);

            boolean belongsToStudent = isStudentRecord(
                    claim.optString("claimantId", ""),
                    claim.optString("claimantEmail", ""),
                    studentIds,
                    studentEmails
            );

            boolean belongsToDeletedReport = deletedReportIds.contains(
                    claim.optString("reportId", "")
            );

            if (belongsToStudent || belongsToDeletedReport) {
                deletedClaims++;

                addPhotoPath(photosToDelete,
                        claim.optString("itemPhotoPath", ""));

                addPhotoPath(photosToDelete,
                        claim.optString("imageUri", ""));

            } else {
                remainingClaims.put(claim);
            }
        }

        // Remove found responses involving deleted students or reports.
        JSONArray remainingResponses = new JSONArray();
        int deletedResponses = 0;

        for (int i = 0; i < responses.length(); i++) {
            JSONObject response = responses.getJSONObject(i);

            boolean finderDeleted = isStudentRecord(
                    response.optString("finderId", ""),
                    response.optString("finderEmail", ""),
                    studentIds,
                    studentEmails
            );

            boolean ownerDeleted = isStudentRecord(
                    response.optString("reportOwnerId", ""),
                    response.optString("reportOwnerEmail", ""),
                    studentIds,
                    studentEmails
            );

            boolean reportDeleted = deletedReportIds.contains(
                    response.optString("reportId", "")
            );

            if (finderDeleted || ownerDeleted || reportDeleted) {
                deletedResponses++;

                addPhotoPath(photosToDelete,
                        response.optString("photoPath", ""));

            } else {
                remainingResponses.put(response);
            }
        }

        // Save the student-owned records first.
        if (!reportsPrefs.edit()
                .putString(REPORTS_KEY, remainingReports.toString())
                .commit()) {
            throw new IllegalStateException("Could not save the updated reports.");
        }

        if (!claimsPrefs.edit()
                .putString(CLAIMS_KEY, remainingClaims.toString())
                .commit()) {
            throw new IllegalStateException("Could not save the updated claims.");
        }

        if (!responsesPrefs.edit()
                .putString(RESPONSES_KEY, remainingResponses.toString())
                .commit()) {
            throw new IllegalStateException("Could not save the updated responses.");
        }

        // Save the remaining users last, preserving every ADMIN record unchanged.
        if (!usersPrefs.edit()
                .putString(USERS_KEY, remainingUsers.toString())
                .commit()) {
            throw new IllegalStateException("Could not save the updated user accounts.");
        }

        // Remove the session only if it belongs to a deleted student.
        if (!adminSession && studentEmails.contains(normalize(loggedInEmail))) {
            sessionPrefs.edit().remove(SESSION_KEY).commit();
        }

        // Delete only photo files inside the app's item_photos directory.
        int deletedPhotos = deleteSafePhotos(appContext, photosToDelete);

        return "Reset completed.\n"
                + "Student accounts deleted: " + deletedUsers + "\n"
                + "Reports deleted: " + deletedReports + "\n"
                + "Claims deleted: " + deletedClaims + "\n"
                + "Found responses deleted: " + deletedResponses + "\n"
                + "Student photos deleted: " + deletedPhotos;
    }

    private static JSONArray readArray(
            SharedPreferences preferences,
            String key
    ) throws Exception {

        String value = preferences.getString(key, "[]");

        if (value == null || value.trim().isEmpty()) {
            return new JSONArray();
        }

        return new JSONArray(value);
    }

    private static boolean isStudentRecord(
            String userId,
            String email,
            Set<String> studentIds,
            Set<String> studentEmails
    ) {
        String id = userId == null ? "" : userId.trim();
        String normalizedEmail = normalize(email);

        return (!id.isEmpty() && studentIds.contains(id))
                || (!normalizedEmail.isEmpty()
                && studentEmails.contains(normalizedEmail));
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private static void addPhotoPath(Set<String> paths, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }

        paths.add(value.trim());
    }

    private static int deleteSafePhotos(
            Context context,
            Set<String> paths
    ) {
        File photoDirectory = new File(context.getFilesDir(), "item_photos");
        int deleted = 0;

        try {
            String allowedDirectory =
                    photoDirectory.getCanonicalPath() + File.separator;

            for (String path : paths) {
                try {
                    String localPath = path;

                    if (localPath.startsWith("file://")) {
                        localPath = Uri.parse(localPath).getPath();
                    }

                    if (localPath == null || localPath.trim().isEmpty()) {
                        continue;
                    }

                    File file = new File(localPath);

                    if (!file.isAbsolute()) {
                        file = new File(photoDirectory, localPath);
                    }

                    String canonicalPath = file.getCanonicalPath();

                    // Never delete files outside the app's item_photos folder.
                    if (canonicalPath.startsWith(allowedDirectory)
                            && file.isFile()
                            && file.delete()) {
                        deleted++;
                    }

                } catch (Exception ignored) {
                    // Leave inaccessible or unrecognized files untouched.
                }
            }

        } catch (Exception ignored) {
            // Do not affect the data reset if photo cleanup fails.
        }

        return deleted;
    }
}