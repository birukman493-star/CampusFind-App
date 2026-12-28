package com.example.campusfind;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;

    private MaterialButton btnLogin;
    private TextView tvForgotPassword;
    private TextView btnCreateAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Repair the initial administrator account once.
        boolean adminReady =
                UserStorage.repairInitialAdminCredentialsOnce(this);

        if (!adminReady) {
            Toast.makeText(
                    this,
                    "Unable to initialize administrator account.",
                    Toast.LENGTH_LONG
            ).show();
        }

        initializeViews();

        btnLogin.setOnClickListener(v -> validateLogin());

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(
                        this,
                        "Password recovery coming next.",
                        Toast.LENGTH_SHORT
                ).show()
        );

        btnCreateAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegistrationActivity.class
            );

            startActivity(intent);
        });
    }

    private void initializeViews() {

        tilEmail = findViewById(R.id.til_login_email);
        tilPassword = findViewById(R.id.til_login_password);

        etEmail = findViewById(R.id.et_login_email);
        etPassword = findViewById(R.id.et_login_password);

        btnLogin = findViewById(R.id.btn_login);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        btnCreateAccount = findViewById(R.id.btn_create_account);
    }

    private void validateLogin() {

        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = getText(etEmail);
        String password = getText(etPassword);

        boolean isValid = true;

        if (email.isEmpty()) {
            tilEmail.setError("Email address is required.");
            isValid = false;

        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address.");
            isValid = false;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Password is required.");
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        boolean loginSuccessful = UserStorage.loginUser(
                LoginActivity.this,
                email,
                password
        );

        if (!loginSuccessful) {
            Toast.makeText(
                    this,
                    "Invalid email or password.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // Retrieve the authenticated user's account.
        JSONObject currentUser = UserStorage.getCurrentUser(this);

        if (currentUser == null) {

            UserStorage.logout(this);

            Toast.makeText(
                    this,
                    "Unable to load your account. Please try again.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String role = currentUser.optString("role", "USER");

        Intent intent;

        if ("ADMIN".equalsIgnoreCase(role)) {

            intent = new Intent(
                    LoginActivity.this,
                    AdminDashboardActivity.class
            );

        } else {

            intent = new Intent(
                    LoginActivity.this,
                    HomeActivity.class
            );
        }

        Toast.makeText(
                this,
                "Login successful!",
                Toast.LENGTH_SHORT
        ).show();

        // Prevent returning to login with the Back button.
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private String getText(TextInputEditText editText) {

        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}
