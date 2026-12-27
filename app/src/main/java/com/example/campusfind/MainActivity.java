package com.example.campusfind;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private MaterialButton btnGetStarted;
    private MaterialButton btnSignIn;

    private static final String ADMIN_EMAIL = "admin@gmail.com";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String ADMIN_NAME = "CampusFind Administrator";
    private static final String ADMIN_PHONE = "0000000000";

    private static final String USER_PREFS = "CampusFindUsers";
    private static final String USERS_KEY = "users";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle system bar spacing
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Create the initial admin account if it does not exist
        createInitialAdminAccount();

        // Connect XML buttons
        btnGetStarted = findViewById(R.id.btn_get_started);
        btnSignIn = findViewById(R.id.btn_sign_in);

        // Navigate to registration
        btnGetStarted.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    RegistrationActivity.class
            );
            startActivity(intent);
        });

        // Navigate to login
        btnSignIn.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
        });
    }

    /**
     * Creates the initial admin account once.
     *
     * Uses registerUser() so the password is stored
     * using the existing PBKDF2 password hashing.
     */
    private void createInitialAdminAccount() {

        SharedPreferences prefs = getSharedPreferences(
                USER_PREFS,
                MODE_PRIVATE
        );

        try {
            JSONArray users = new JSONArray(
                    prefs.getString(USERS_KEY, "[]")
            );

            // Check whether the admin email already exists
            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.getJSONObject(i);

                if (ADMIN_EMAIL.equalsIgnoreCase(
                        user.optString("email")
                )) {

                    // Do not promote an existing student account.
                    // Do not overwrite an existing admin account.
                    return;
                }
            }

            // Register the initial admin using existing secure storage
            boolean registered = UserStorage.registerUser(
                    this,
                    ADMIN_NAME,
                    ADMIN_EMAIL,
                    ADMIN_PHONE,
                    ADMIN_PASSWORD
            );

            if (!registered) {
                showMessage("Admin account could not be created.");
                return;
            }

            // Change the newly created account's role to ADMIN
            users = new JSONArray(
                    prefs.getString(USERS_KEY, "[]")
            );

            boolean roleUpdated = false;

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.getJSONObject(i);

                if (ADMIN_EMAIL.equalsIgnoreCase(
                        user.optString("email")
                )) {

                    user.put("role", "ADMIN");
                    roleUpdated = true;
                    break;
                }
            }

            if (roleUpdated) {

                boolean saved = prefs.edit()
                        .putString(USERS_KEY, users.toString())
                        .commit();

                if (saved) {
                    showMessage("Initial admin account created.");
                } else {
                    showMessage("Could not save admin account role.");
                }

            } else {
                showMessage("Admin account was not found.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error creating admin account.");
        }
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
