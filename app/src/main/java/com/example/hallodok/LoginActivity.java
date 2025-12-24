package com.example.hallodok;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvForgotPassword, tvRegisterLink, btnTogglePassword;
    private View btnGoogleLogin;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        // EditText
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);

        // Button
        btnLogin = findViewById(R.id.btn_login);

        // TextView
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        tvRegisterLink = findViewById(R.id.tv_register_link);
        btnTogglePassword = findViewById(R.id.btn_toggle_password);

        // View untuk Google Login
        btnGoogleLogin = findViewById(R.id.btn_google_login);
    }

    private void setupClickListeners() {
        // Toggle password visibility
        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        // Login button
        btnLogin.setOnClickListener(v -> attemptLogin());

        // Forgot password
        tvForgotPassword.setOnClickListener(v -> {
            Toast.makeText(this, "Fitur Lupa Password akan segera tersedia",
                    Toast.LENGTH_SHORT).show();
        });

        // Register link
        tvRegisterLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Google login
        btnGoogleLogin.setOnClickListener(v -> {
            Toast.makeText(this, "Login dengan Google", Toast.LENGTH_SHORT).show();
        });
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            // Hide password
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT |
                    InputType.TYPE_TEXT_VARIATION_PASSWORD);
            btnTogglePassword.setText("👁️");
            isPasswordVisible = false;
        } else {
            // Show password
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT |
                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            btnTogglePassword.setText("👁️‍🗨️");
            isPasswordVisible = true;
        }

        // Move cursor to the end
        etPassword.setSelection(etPassword.getText().length());
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (validateInput(email, password)) {
            performLogin(email, password);
        }
    }

    private boolean validateInput(String email, String password) {
        boolean isValid = true;

        // Validate email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email tidak boleh kosong");
            etEmail.requestFocus();
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            etEmail.requestFocus();
            isValid = false;
        } else {
            etEmail.setError(null);
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password tidak boleh kosong");
            etPassword.requestFocus();
            isValid = false;
        } else if (password.length() < 6) {
            etPassword.setError("Password minimal 6 karakter");
            etPassword.requestFocus();
            isValid = false;
        } else {
            etPassword.setError(null);
        }

        return isValid;
    }

    private void performLogin(String email, String password) {
        // Show loading state
        btnLogin.setText("MENGECEK...");
        btnLogin.setEnabled(false);

        // Disable other buttons
        tvForgotPassword.setEnabled(false);
        tvRegisterLink.setEnabled(false);
        btnGoogleLogin.setEnabled(false);

        // Simulate API call
        new android.os.Handler().postDelayed(() -> {
            // Reset button state
            btnLogin.setText("MASUK");
            btnLogin.setEnabled(true);

            // Enable other buttons
            tvForgotPassword.setEnabled(true);
            tvRegisterLink.setEnabled(true);
            btnGoogleLogin.setEnabled(true);

            // Simple login logic (for demo)
            if (isValidLogin(email, password)) {
                Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show();

                // Navigate to MainActivity
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Close LoginActivity
            } else {
                Toast.makeText(this, "Email atau password salah",
                        Toast.LENGTH_SHORT).show();
            }
        }, 2000);
    }

    private boolean isValidLogin(String email, String password) {
        // Demo accounts for testing
        if (email.equals("demo@hallodok.com") && password.equals("123456")) {
            return true;
        }
        if (email.equals("test@email.com") && password.equals("test123")) {
            return true;
        }
        if (email.equals("farizh@dokter.com") && password.equals("farizh123")) {
            return true;
        }

        // For testing, accept any valid email with password >= 6 chars
        return password.length() >= 6 && email.contains("@");
    }
}