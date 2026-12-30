package com.example.campusfind;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private boolean isLoginMode = true;

    private RelativeLayout layoutRegisterTopBar;
    private RelativeLayout layoutLoginTopHeader;
    private ImageView btnBackAuth;

    private TextView tvAuthTitle;
    private TextView tvAuthSubtitle;

    private TextInputLayout tilFullName;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPhone;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirmPassword;

    private TextInputEditText etFullName;
    private TextInputEditText etEmail;
    private TextInputEditText etPhone;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmPassword;

    private LinearLayout layoutLoginOptions;
    private MaterialButton btnAuthSubmit;
    private MaterialButton btnContinueGoogle;
    private TextView tvSwitchAuthMode;
    private TextView tvForgotPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Repair administrator account once
        UserStorage.repairInitialAdminCredentialsOnce(this);

        if (getIntent() != null && "register".equalsIgnoreCase(getIntent().getStringExtra("mode"))) {
            isLoginMode = false;
        }

        initializeViews();
        updateAuthModeUi();

        btnAuthSubmit.setOnClickListener(v -> {
            if (isLoginMode) {
                validateLogin();
            } else {
                validateRegistration();
            }
        });

        tvSwitchAuthMode.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;
            updateAuthModeUi();
        });

        if (btnBackAuth != null) {
            btnBackAuth.setOnClickListener(v -> {
                if (!isLoginMode) {
                    isLoginMode = true;
                    updateAuthModeUi();
                } else {
                    finish();
                }
            });
        }

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, "Password recovery coming next.", Toast.LENGTH_SHORT).show()
        );

        btnContinueGoogle.setOnClickListener(v ->
                Toast.makeText(this, "Google sign-in integration ready.", Toast.LENGTH_SHORT).show()
        );
    }

    private void initializeViews() {
        layoutRegisterTopBar = findViewById(R.id.layout_register_top_bar);
        layoutLoginTopHeader = findViewById(R.id.layout_login_top_header);
        btnBackAuth = findViewById(R.id.btn_back_auth);

        tvAuthTitle = findViewById(R.id.tv_auth_title);
        tvAuthSubtitle = findViewById(R.id.tv_auth_subtitle);

        tilFullName = findViewById(R.id.til_full_name);
        tilEmail = findViewById(R.id.til_login_email);
        tilPhone = findViewById(R.id.til_phone);
        tilPassword = findViewById(R.id.til_login_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);

        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_login_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_login_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        layoutLoginOptions = findViewById(R.id.layout_login_options);
        btnAuthSubmit = findViewById(R.id.btn_auth_submit);
        btnContinueGoogle = findViewById(R.id.btn_continue_google);
        tvSwitchAuthMode = findViewById(R.id.tv_switch_auth_mode);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
    }

    private void updateAuthModeUi() {
        // Clear errors
        tilFullName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        if (isLoginMode) {
            if (layoutRegisterTopBar != null) layoutRegisterTopBar.setVisibility(View.GONE);
            if (layoutLoginTopHeader != null) layoutLoginTopHeader.setVisibility(View.VISIBLE);

            tvAuthTitle.setText("Welcome Back");
            tvAuthSubtitle.setText("Sign in to your account");

            tilFullName.setVisibility(View.GONE);
            tilPhone.setVisibility(View.GONE);
            tilConfirmPassword.setVisibility(View.GONE);
            layoutLoginOptions.setVisibility(View.VISIBLE);

            tilEmail.setHint("Email or Phone Number");
            btnAuthSubmit.setText("Login");
            
            setSwitchText("Don't have an account? ", "Register");
        } else {
            if (layoutRegisterTopBar != null) layoutRegisterTopBar.setVisibility(View.VISIBLE);
            if (layoutLoginTopHeader != null) layoutLoginTopHeader.setVisibility(View.GONE);

            tvAuthTitle.setText("Create Your Account");
            tvAuthSubtitle.setText("Join our campus community");

            tilFullName.setVisibility(View.VISIBLE);
            tilPhone.setVisibility(View.VISIBLE);
            tilConfirmPassword.setVisibility(View.VISIBLE);
            layoutLoginOptions.setVisibility(View.GONE);

            tilEmail.setHint("Email Address");
            btnAuthSubmit.setText("Register");

            setSwitchText("Already have an account? ", "Login");
        }
    }

    private void setSwitchText(String prefix, String actionWord) {
        String fullText = prefix + actionWord;
        android.text.SpannableString spannable = new android.text.SpannableString(fullText);
        int start = prefix.length();
        int end = fullText.length();
        spannable.setSpan(new android.text.style.ForegroundColorSpan(android.graphics.Color.parseColor("#1557B8")), start, end, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), start, end, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvSwitchAuthMode.setText(spannable);
    }

    private void validateLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = getText(etEmail);
        String password = getText(etPassword);

        boolean isValid = true;

        if (email.isEmpty()) {
            tilEmail.setError("Email or phone is required.");
            isValid = false;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Password is required.");
            isValid = false;
        }

        if (!isValid) return;

        boolean loginSuccessful = UserStorage.loginUser(this, email, password);

        if (!loginSuccessful) {
            Toast.makeText(this, "Invalid email or password.", Toast.LENGTH_LONG).show();
            return;
        }

        JSONObject currentUser = UserStorage.getCurrentUser(this);
        if (currentUser == null) {
            UserStorage.logout(this);
            Toast.makeText(this, "Unable to load your account. Please try again.", Toast.LENGTH_LONG).show();
            return;
        }

        String role = currentUser.optString("role", "USER");
        Intent intent;
        if ("ADMIN".equalsIgnoreCase(role)) {
            intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, HomeActivity.class);
        }

        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void validateRegistration() {
        tilFullName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        String fullName = getText(etFullName);
        String email = getText(etEmail);
        String phone = getText(etPhone);
        String password = getText(etPassword);
        String confirmPassword = getText(etConfirmPassword);

        boolean isValid = true;

        if (fullName.isEmpty()) {
            tilFullName.setError("Full name is required.");
            isValid = false;
        }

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
        } else if (password.length() < 8) {
            tilPassword.setError("Password must contain at least 8 characters.");
            isValid = false;
        }

        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.setError("Please confirm your password.");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match.");
            isValid = false;
        }

        if (!isValid) return;

        boolean registered = UserStorage.registerUser(this, fullName, email, phone, password);

        if (registered) {
            Toast.makeText(this, "Registration successful. Please log in.", Toast.LENGTH_LONG).show();
            isLoginMode = true;
            updateAuthModeUi();
            etEmail.setText(email);
            etPassword.setText("");
        } else {
            Toast.makeText(this, "Registration failed. This email may already exist.", Toast.LENGTH_LONG).show();
        }
    }

    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) return "";
        return editText.getText().toString().trim();
    }
}
