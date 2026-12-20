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

        // Verify credentials and save the login session
        boolean loginSuccessful = UserStorage.loginUser(
                LoginActivity.this,
                email,
                password
        );

        if (loginSuccessful) {

            Toast.makeText(
                    LoginActivity.this,
                    "Login successful!",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(
                    LoginActivity.this,
                    HomeActivity.class
            );

            startActivity(intent);
            finish();

        } else {

            Toast.makeText(
                    LoginActivity.this,
                    "Invalid email or password.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private String getText(TextInputEditText editText) {

        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}
