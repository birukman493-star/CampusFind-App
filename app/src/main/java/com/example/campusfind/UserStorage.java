package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserStorage {

    private static final String USER_PREFS = "CampusFindUsers";
    private static final String USERS_KEY = "users";

    private static final String SESSION_PREFS = "CampusFindSession";
    private static final String SESSION_KEY = "current_user_email";

    private static final String ADMIN_REPAIR_PREFS = "CampusFindAdminRepair";
    private static final String ADMIN_REPAIR_KEY = "credentials_repaired";

    private static final int ITERATIONS = 100000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;


    // Create the initial administrator if it does not exist.
    public static boolean createInitialAdmin(Context context) {

        if (context == null) {
            return false;
        }

        try {
            JSONArray users = getUsers(context);

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                if ("admin@gmail.com".equalsIgnoreCase(
                        user.optString("email", "").trim())) {

                    return "ADMIN".equalsIgnoreCase(
                            user.optString("role", "")
                    );
                }
            }

            // Do not create a second administrator.
            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user != null &&
                        "ADMIN".equalsIgnoreCase(
                                user.optString("role", ""))) {
                    return true;
                }
            }

            String salt = generateSalt();
            String hashedPassword = hashPassword("admin123", salt);

            JSONObject admin = new JSONObject();

            admin.put("userId", UUID.randomUUID().toString());
            admin.put("fullName", "CampusFind Administrator");
            admin.put("email", "admin@gmail.com");
            admin.put("phone", "");
            admin.put("password", hashedPassword);
            admin.put("salt", salt);
            admin.put("role", "ADMIN");

            users.put(admin);

            return saveUsers(context, users);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // Repair the initial administrator credentials once.
    // Development recovery method.
    public static boolean repairInitialAdminCredentialsOnce(Context context) {

        if (context == null) {
            return false;
        }

        SharedPreferences repairPreferences =
                context.getSharedPreferences(
                        ADMIN_REPAIR_PREFS,
                        Context.MODE_PRIVATE
                );

        if (repairPreferences.getBoolean(ADMIN_REPAIR_KEY, false)) {
            return true;
        }

        try {
            JSONArray users = getUsers(context);

            JSONObject admin = null;

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user != null &&
                        "admin@gmail.com".equalsIgnoreCase(
                                user.optString("email", "").trim())) {

                    admin = user;
                    break;
                }
            }

            if (admin == null) {

                admin = new JSONObject();

                admin.put(
                        "userId",
                        UUID.randomUUID().toString()
                );

                admin.put(
                        "fullName",
                        "CampusFind Administrator"
                );

                admin.put("email", "admin@gmail.com");
                admin.put("phone", "");

                users.put(admin);
            }

            String salt = generateSalt();
            String hashedPassword = hashPassword("admin123", salt);

            admin.put("password", hashedPassword);
            admin.put("salt", salt);
            admin.put("role", "ADMIN");

            if (admin.optString("userId", "").trim().isEmpty()) {
                admin.put("userId", UUID.randomUUID().toString());
            }

            boolean saved = saveUsers(context, users);

            if (!saved) {
                return false;
            }

            return repairPreferences.edit()
                    .putBoolean(ADMIN_REPAIR_KEY, true)
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // Register a new student account.
    public static boolean registerUser(
            Context context,
            String fullName,
            String email,
            String phone,
            String password) {

        if (context == null ||
                fullName == null ||
                email == null ||
                phone == null ||
                password == null) {
            return false;
        }

        try {
            fullName = fullName.trim();
            email = email.trim().toLowerCase(Locale.ROOT);
            phone = phone.trim();

            if (fullName.isEmpty() ||
                    email.isEmpty() ||
                    password.isEmpty()) {
                return false;
            }

            JSONArray users = getUsers(context);

            // Prevent duplicate email registration.
            for (int i = 0; i < users.length(); i++) {

                JSONObject existingUser = users.optJSONObject(i);

                if (existingUser == null) {
                    continue;
                }

                if (email.equalsIgnoreCase(
                        existingUser.optString("email", "").trim())) {
                    return false;
                }
            }

            String salt = generateSalt();
            String hashedPassword = hashPassword(password, salt);

            JSONObject user = new JSONObject();

            user.put("userId", UUID.randomUUID().toString());
            user.put("fullName", fullName);
            user.put("email", email);
            user.put("phone", phone);
            user.put("password", hashedPassword);
            user.put("salt", salt);
            user.put("role", "USER");

            // New student accounts are active by default.
            user.put("isActive", true);

            users.put(user);

            return saveUsers(context, users);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // Login using email and password.
    public static boolean loginUser(
            Context context,
            String email,
            String password) {

        if (context == null ||
                email == null ||
                password == null) {
            return false;
        }

        try {
            email = email.trim().toLowerCase(Locale.ROOT);

            JSONArray users = getUsers(context);

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                String savedEmail =
                        user.optString("email", "").trim();

                if (!email.equalsIgnoreCase(savedEmail)) {
                    continue;
                }

                String savedSalt = user.optString("salt", "");
                String savedPassword = user.optString("password", "");

                // Skip invalid records and continue checking.
                if (savedSalt.isEmpty() || savedPassword.isEmpty()) {
                    continue;
                }

                try {
                    String enteredPassword =
                            hashPassword(password, savedSalt);

                    if (constantTimeEquals(
                            enteredPassword,
                            savedPassword)) {

                        // Existing accounts without this field remain active.
                        boolean isActive =
                                user.optBoolean("isActive", true);

                        // Block deactivated student accounts.
                        if ("USER".equalsIgnoreCase(
                                user.optString("role", "")) &&
                                !isActive) {
                            return false;
                        }

                        SharedPreferences session =
                                context.getSharedPreferences(
                                        SESSION_PREFS,
                                        Context.MODE_PRIVATE
                                );

                        return session.edit()
                                .putString(SESSION_KEY, savedEmail)
                                .commit();
                    }

                } catch (Exception passwordError) {
                    passwordError.printStackTrace();
                }

                // Continue checking other matching records.
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    // Get the currently logged-in user.
    public static JSONObject getCurrentUser(Context context) {

        if (context == null) {
            return null;
        }

        try {
            SharedPreferences session =
                    context.getSharedPreferences(
                            SESSION_PREFS,
                            Context.MODE_PRIVATE
                    );

            String currentEmail =
                    session.getString(SESSION_KEY, "");

            if (currentEmail == null ||
                    currentEmail.trim().isEmpty()) {
                return null;
            }

            JSONArray users = getUsers(context);

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                if (currentEmail.equalsIgnoreCase(
                        user.optString("email", "").trim())) {
                    return user;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }


    // Check whether a report belongs to an existing registered user.
    public static boolean userExistsById(
            Context context,
            String userId) {

        if (context == null ||
                userId == null ||
                userId.trim().isEmpty()) {
            return false;
        }

        try {
            JSONArray users = getUsers(context);

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                String savedUserId =
                        user.optString("userId", "").trim();

                if (userId.trim().equals(savedUserId)) {
                    return true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    // Update the currently logged-in user's profile.
    public static boolean updateCurrentUser(
            Context context,
            String fullName,
            String email,
            String phone) {

        if (context == null ||
                fullName == null ||
                email == null ||
                phone == null) {
            return false;
        }

        try {
            JSONObject currentUser = getCurrentUser(context);

            if (currentUser == null) {
                return false;
            }

            fullName = fullName.trim();
            email = email.trim().toLowerCase(Locale.ROOT);
            phone = phone.trim();

            if (fullName.isEmpty() || email.isEmpty()) {
                return false;
            }

            String currentUserId =
                    currentUser.optString("userId", "");

            if (currentUserId.isEmpty()) {
                return false;
            }

            JSONArray users = getUsers(context);

            // Prevent another account from using this email.
            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                String savedUserId = user.optString("userId", "");
                String savedEmail = user.optString("email", "");

                if (!currentUserId.equals(savedUserId) &&
                        email.equalsIgnoreCase(savedEmail)) {
                    return false;
                }
            }

            // Find and update the current account.
            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                if (currentUserId.equals(
                        user.optString("userId", ""))) {

                    user.put("fullName", fullName);
                    user.put("email", email);
                    user.put("phone", phone);

                    boolean saved = saveUsers(context, users);

                    if (!saved) {
                        return false;
                    }

                    SharedPreferences session =
                            context.getSharedPreferences(
                                    SESSION_PREFS,
                                    Context.MODE_PRIVATE
                            );

                    return session.edit()
                            .putString(SESSION_KEY, email)
                            .commit();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    // Get all student accounts using safe public information.
    public static JSONArray getAllStudents(Context context) {

        JSONArray students = new JSONArray();

        if (context == null) {
            return students;
        }

        try {
            JSONArray users = getUsers(context);

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null ||
                        !"USER".equalsIgnoreCase(
                                user.optString("role", ""))) {
                    continue;
                }

                JSONObject student = new JSONObject();

                student.put("userId", user.optString("userId", ""));
                student.put("fullName", user.optString("fullName", ""));
                student.put("email", user.optString("email", ""));
                student.put("phone", user.optString("phone", ""));
                student.put("role", "USER");
                student.put("isActive", user.optBoolean("isActive", true));

                students.put(student);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return students;
    }


    // Get one student by their stable user ID.
    public static JSONObject getStudentById(
            Context context,
            String studentId) {

        if (context == null ||
                studentId == null ||
                studentId.trim().isEmpty()) {
            return null;
        }

        try {
            JSONArray users = getUsers(context);

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null ||
                        !"USER".equalsIgnoreCase(
                                user.optString("role", ""))) {
                    continue;
                }

                if (studentId.trim().equals(
                        user.optString("userId", "").trim())) {

                    JSONObject student = new JSONObject();

                    student.put("userId", user.optString("userId", ""));
                    student.put("fullName", user.optString("fullName", ""));
                    student.put("email", user.optString("email", ""));
                    student.put("phone", user.optString("phone", ""));
                    student.put("role", "USER");
                    student.put("isActive", user.optBoolean("isActive", true));

                    return student;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }


    // Update a student's editable profile information.
    public static boolean updateStudentById(
            Context context,
            String studentId,
            String fullName,
            String email,
            String phone) {

        if (context == null ||
                studentId == null ||
                fullName == null ||
                email == null ||
                phone == null) {
            return false;
        }

        try {
            studentId = studentId.trim();
            fullName = fullName.trim();
            email = email.trim().toLowerCase(Locale.ROOT);
            phone = phone.trim();

            if (studentId.isEmpty() ||
                    fullName.isEmpty() ||
                    email.isEmpty()) {
                return false;
            }

            JSONArray users = getUsers(context);

            JSONObject targetStudent = null;

            // Confirm the target student exists.
            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                if (studentId.equals(
                        user.optString("userId", "").trim()) &&
                        "USER".equalsIgnoreCase(
                                user.optString("role", ""))) {

                    targetStudent = user;
                    break;
                }
            }

            if (targetStudent == null) {
                return false;
            }

            // Prevent duplicate email addresses.
            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                String savedId = user.optString("userId", "");
                String savedEmail = user.optString("email", "");

                if (!studentId.equals(savedId) &&
                        email.equalsIgnoreCase(savedEmail.trim())) {
                    return false;
                }
            }

            // Change only the three permitted fields.
            targetStudent.put("fullName", fullName);
            targetStudent.put("email", email);
            targetStudent.put("phone", phone);

            return saveUsers(context, users);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    // Activate or deactivate a student account.
    public static boolean setStudentActive(
            Context context,
            String studentId,
            boolean isActive) {

        if (context == null ||
                studentId == null ||
                studentId.trim().isEmpty()) {
            return false;
        }

        try {
            JSONArray users = getUsers(context);

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null ||
                        !"USER".equalsIgnoreCase(
                                user.optString("role", ""))) {
                    continue;
                }

                if (studentId.trim().equals(
                        user.optString("userId", "").trim())) {

                    user.put("isActive", isActive);

                    return saveUsers(context, users);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    // Logout the current user.
    public static void logout(Context context) {

        if (context == null) {
            return;
        }

        SharedPreferences session =
                context.getSharedPreferences(
                        SESSION_PREFS,
                        Context.MODE_PRIVATE
                );

        session.edit().clear().apply();
    }


    // Get all registered users.
    private static JSONArray getUsers(Context context) {

        try {
            SharedPreferences preferences =
                    context.getSharedPreferences(
                            USER_PREFS,
                            Context.MODE_PRIVATE
                    );

            String json = preferences.getString(USERS_KEY, "[]");

            return new JSONArray(json);

        } catch (Exception e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }


    // Save users to SharedPreferences.
    private static boolean saveUsers(
            Context context,
            JSONArray users) {

        if (context == null || users == null) {
            return false;
        }

        SharedPreferences preferences =
                context.getSharedPreferences(
                        USER_PREFS,
                        Context.MODE_PRIVATE
                );

        return preferences.edit()
                .putString(USERS_KEY, users.toString())
                .commit();
    }


    // Generate a random password salt.
    private static String generateSalt() {

        byte[] salt = new byte[SALT_LENGTH];

        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }


    // Hash password using PBKDF2WithHmacSHA256.
    private static String hashPassword(
            String password,
            String saltString) throws Exception {

        byte[] salt = Base64.getDecoder().decode(saltString);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash =
                    factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }


    // Get safe public information for a user using their stable user ID.
    // Password hashes and salts are deliberately excluded.
    public static JSONObject getPublicUserById(
            Context context,
            String userId) {

        if (context == null ||
                userId == null ||
                userId.trim().isEmpty()) {
            return null;
        }

        try {
            JSONArray users = getUsers(context);

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.optJSONObject(i);

                if (user == null) {
                    continue;
                }

                if (userId.trim().equals(
                        user.optString("userId", "").trim())) {

                    JSONObject publicUser = new JSONObject();

                    publicUser.put(
                            "userId",
                            user.optString("userId", "")
                    );

                    publicUser.put(
                            "fullName",
                            user.optString("fullName", "")
                    );

                    publicUser.put(
                            "email",
                            user.optString("email", "")
                    );

                    publicUser.put(
                            "phone",
                            user.optString("phone", "")
                    );

                    publicUser.put(
                            "role",
                            user.optString("role", "")
                    );

                    publicUser.put(
                            "isActive",
                            user.optBoolean("isActive", true)
                    );

                    return publicUser;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }


    // Compare password hashes without early exit.
    private static boolean constantTimeEquals(
            String first,
            String second) {

        if (first == null || second == null) {
            return false;
        }

        return MessageDigest.isEqual(
                first.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                second.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }
}
