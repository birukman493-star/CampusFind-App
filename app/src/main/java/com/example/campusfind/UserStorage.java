package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.security.SecureRandom;
import java.util.UUID;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserStorage {

    private static final String USER_PREFS = "CampusFindUsers";
    private static final String USERS_KEY = "users";

    private static final String SESSION_PREFS = "CampusFindSession";
    private static final String SESSION_EMAIL = "current_user_email";

    private static final int ITERATIONS = 100000;
    private static final int KEY_LENGTH = 256;

    // Create the initial administrator account once.
    public static boolean createInitialAdmin(Context context) {

        String adminEmail = "admin@gmail.com";
        String adminPassword = "admin123";

        try {
            SharedPreferences prefs = context.getSharedPreferences(
                    USER_PREFS, Context.MODE_PRIVATE);

            JSONArray users = new JSONArray(
                    prefs.getString(USERS_KEY, "[]"));

            // Check whether this admin account already exists.
            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);

                if (adminEmail.equalsIgnoreCase(
                        user.optString("email"))) {

                    // Never promote an existing student account.
                    return "ADMIN".equalsIgnoreCase(
                            user.optString("role", "USER"));
                }

                // Do not create another admin if one already exists.
                if ("ADMIN".equalsIgnoreCase(
                        user.optString("role", "USER"))) {
                    return false;
                }
            }

            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            byte[] passwordHash = hashPassword(adminPassword, salt);

            JSONObject admin = new JSONObject();

            admin.put("userId", UUID.randomUUID().toString());
            admin.put("fullName", "CampusFind Administrator");
            admin.put("email", adminEmail);
            admin.put("phone", "");
            admin.put("passwordSalt",
                    Base64.encodeToString(salt, Base64.NO_WRAP));
            admin.put("passwordHash",
                    Base64.encodeToString(passwordHash, Base64.NO_WRAP));
            admin.put("role", "ADMIN");

            users.put(admin);

            return prefs.edit()
                    .putString(USERS_KEY, users.toString())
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

        try {
            email = email.trim().toLowerCase();

            SharedPreferences prefs = context.getSharedPreferences(
                    USER_PREFS, Context.MODE_PRIVATE);

            JSONArray users = new JSONArray(
                    prefs.getString(USERS_KEY, "[]"));

            // Prevent duplicate email registration.
            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);

                if (email.equalsIgnoreCase(user.optString("email"))) {
                    return false;
                }
            }

            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            byte[] passwordHash = hashPassword(password, salt);

            JSONObject newUser = new JSONObject();

            newUser.put("userId", UUID.randomUUID().toString());
            newUser.put("fullName", fullName.trim());
            newUser.put("email", email);
            newUser.put("phone", phone.trim());

            newUser.put("passwordSalt",
                    Base64.encodeToString(salt, Base64.NO_WRAP));

            newUser.put("passwordHash",
                    Base64.encodeToString(passwordHash, Base64.NO_WRAP));

            // Public registration always creates a student account.
            newUser.put("role", "USER");

            users.put(newUser);

            return prefs.edit()
                    .putString(USERS_KEY, users.toString())
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Verify login credentials and save the session.
    public static boolean loginUser(
            Context context,
            String email,
            String password) {

        try {
            email = email.trim().toLowerCase();

            SharedPreferences prefs = context.getSharedPreferences(
                    USER_PREFS, Context.MODE_PRIVATE);

            JSONArray users = new JSONArray(
                    prefs.getString(USERS_KEY, "[]"));

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.getJSONObject(i);

                if (email.equalsIgnoreCase(user.optString("email"))) {

                    byte[] salt = Base64.decode(
                            user.getString("passwordSalt"),
                            Base64.NO_WRAP);

                    byte[] storedHash = Base64.decode(
                            user.getString("passwordHash"),
                            Base64.NO_WRAP);

                    byte[] enteredHash = hashPassword(password, salt);

                    if (java.security.MessageDigest.isEqual(
                            storedHash, enteredHash)) {

                        SharedPreferences session = context
                                .getSharedPreferences(
                                        SESSION_PREFS,
                                        Context.MODE_PRIVATE);

                        return session.edit()
                                .putString(SESSION_EMAIL, email)
                                .commit();
                    }

                    return false;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Get the currently logged-in user.
    public static JSONObject getCurrentUser(Context context) {

        try {
            SharedPreferences session = context.getSharedPreferences(
                    SESSION_PREFS, Context.MODE_PRIVATE);

            String email = session.getString(SESSION_EMAIL, null);

            if (email == null) {
                return null;
            }

            SharedPreferences prefs = context.getSharedPreferences(
                    USER_PREFS, Context.MODE_PRIVATE);

            JSONArray users = new JSONArray(
                    prefs.getString(USERS_KEY, "[]"));

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.getJSONObject(i);

                if (email.equalsIgnoreCase(user.optString("email"))) {
                    return user;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // Update the currently logged-in user's profile.
    public static boolean updateCurrentUser(
            Context context,
            String fullName,
            String email,
            String phone) {

        try {
            fullName = fullName.trim();
            email = email.trim().toLowerCase();
            phone = phone.trim();

            if (fullName.isEmpty() || email.isEmpty()) {
                return false;
            }

            SharedPreferences session = context.getSharedPreferences(
                    SESSION_PREFS, Context.MODE_PRIVATE);

            String currentEmail = session.getString(SESSION_EMAIL, null);

            if (currentEmail == null) {
                return false;
            }

            SharedPreferences prefs = context.getSharedPreferences(
                    USER_PREFS, Context.MODE_PRIVATE);

            JSONArray users = new JSONArray(
                    prefs.getString(USERS_KEY, "[]"));

            int currentUserIndex = -1;

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.getJSONObject(i);

                if (currentEmail.equalsIgnoreCase(
                        user.optString("email"))) {
                    currentUserIndex = i;
                }

                if (email.equalsIgnoreCase(user.optString("email"))
                        && !currentEmail.equalsIgnoreCase(
                        user.optString("email"))) {
                    return false;
                }
            }

            if (currentUserIndex == -1) {
                return false;
            }

            JSONObject currentUser =
                    users.getJSONObject(currentUserIndex);

            currentUser.put("fullName", fullName);
            currentUser.put("email", email);
            currentUser.put("phone", phone);

            boolean saved = prefs.edit()
                    .putString(USERS_KEY, users.toString())
                    .commit();

            if (!saved) {
                return false;
            }

            return session.edit()
                    .putString(SESSION_EMAIL, email)
                    .commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Log out the current user.
    public static void logout(Context context) {

        SharedPreferences session = context.getSharedPreferences(
                SESSION_PREFS, Context.MODE_PRIVATE);

        session.edit().clear().apply();
    }

    // Securely hash a password using PBKDF2.
    private static byte[] hashPassword(
            String password, byte[] salt) throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } finally {
            spec.clearPassword();
        }
    }
}
