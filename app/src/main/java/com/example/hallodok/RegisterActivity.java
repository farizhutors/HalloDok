package com.example.hallodok;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    // Deklarasi sesuai dengan ID di XML
    private EditText etFullName, etEmail, etPhone, etPassword, etConfirmPassword;
    private CheckBox cbTerms;
    private Button btnRegister;
    private TextView tvLoginLink, tvLogin;
    private LinearLayout btnGoogleRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inisialisasi semua view dengan ID yang ADA di XML
        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        // EditText
        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        // CheckBox
        cbTerms = findViewById(R.id.cb_terms);

        // Button
        btnRegister = findViewById(R.id.btn_register);

        // TextView
        tvLoginLink = findViewById(R.id.tv_login_link);  // "Masuk" di header
        tvLogin = findViewById(R.id.tv_login);  // "Masuk" di footer

        // LinearLayout untuk Google
        btnGoogleRegister = findViewById(R.id.btn_google_register);
    }

    private void setupClickListeners() {
        // Tombol Daftar
        btnRegister.setOnClickListener(v -> registerUser());

        // Text "Masuk" di header
        tvLoginLink.setOnClickListener(v -> goToLogin());

        // Text "Masuk" di footer
        tvLogin.setOnClickListener(v -> goToLogin());

        // Google Register
        btnGoogleRegister.setOnClickListener(v -> registerWithGoogle());

        // Validasi real-time password
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                validatePassword(s.toString());
            }
        });

        etConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                checkPasswordMatch();
            }
        });
    }

    private void registerUser() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validasi
        if (fullName.isEmpty()) {
            etFullName.setError("Nama lengkap harus diisi");
            etFullName.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError("Email harus diisi");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            etEmail.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Nomor telepon harus diisi");
            etPhone.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password harus diisi");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password minimal 6 karakter");
            etPassword.requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Konfirmasi password harus diisi");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Password tidak cocok");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Anda harus menyetujui Syarat dan Ketentuan", Toast.LENGTH_SHORT).show();
            return;
        }

        // Registrasi berhasil
        Toast.makeText(this, "Registrasi berhasil!", Toast.LENGTH_SHORT).show();

        // Simpan data user (nanti bisa diganti dengan API/database)
        // Untuk sementara langsung login

        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void validatePassword(String password) {
        if (password.length() < 6) {
            etPassword.setError("Password minimal 6 karakter");
        } else {
            etPassword.setError(null);
        }
    }

    private void checkPasswordMatch() {
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (!confirmPassword.isEmpty() && !password.equals(confirmPassword)) {
            etConfirmPassword.setError("Password tidak cocok");
        } else {
            etConfirmPassword.setError(null);
        }
    }

    private void registerWithGoogle() {
        Toast.makeText(this, "Registrasi dengan Google", Toast.LENGTH_SHORT).show();
        // Implementasi Google Sign-In bisa ditambahkan di sini
    }

    private void goToLogin() {
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}