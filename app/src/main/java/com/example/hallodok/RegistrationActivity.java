package com.example.hallodok;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class RegistrationActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPhone, etBirthDate, etAddress;
    private RadioGroup rgGender;
    private Button btnRegister;
    private TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etBirthDate = findViewById(R.id.et_birth_date);
        etAddress = findViewById(R.id.et_address);
        rgGender = findViewById(R.id.rg_gender);
        btnRegister = findViewById(R.id.btn_register_submit);
        tvLogin = findViewById(R.id.tv_login);
    }

    private void setupClickListeners() {
        // Date picker untuk tanggal lahir
        etBirthDate.setOnClickListener(v -> showDatePicker());

        // Tombol daftar
        btnRegister.setOnClickListener(v -> processRegistration());

        // Link ke login
        tvLogin.setOnClickListener(v -> {
            // Kembali ke MainActivity atau ke LoginActivity
            finish();
        });
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Format tanggal: DD/MM/YYYY
                    String formattedDate = String.format("%02d/%02d/%04d",
                            selectedDay, selectedMonth + 1, selectedYear);
                    etBirthDate.setText(formattedDate);
                },
                year, month, day
        );

        // Set maksimal tanggal hari ini (tidak boleh memilih tanggal di masa depan)
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void processRegistration() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String birthDate = etBirthDate.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        // Validasi input
        if (validateInput(fullName, email, phone, birthDate, address)) {
            // Dapatkan jenis kelamin
            String gender = "";
            int selectedId = rgGender.getCheckedRadioButtonId();
            if (selectedId == R.id.rb_male) {
                gender = "Laki-laki";
            } else if (selectedId == R.id.rb_female) {
                gender = "Perempuan";
            }

            // Proses pendaftaran
            registerUser(fullName, email, phone, birthDate, gender, address);
        }
    }

    private boolean validateInput(String fullName, String email, String phone,
                                  String birthDate, String address) {

        // Validasi nama lengkap
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Nama lengkap harus diisi");
            etFullName.requestFocus();
            return false;
        }

        if (fullName.length() < 3) {
            etFullName.setError("Nama minimal 3 karakter");
            etFullName.requestFocus();
            return false;
        }

        // Validasi email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email harus diisi");
            etEmail.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            etEmail.requestFocus();
            return false;
        }

        // Validasi nomor telepon
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Nomor telepon harus diisi");
            etPhone.requestFocus();
            return false;
        }

        if (phone.length() < 10 || phone.length() > 13) {
            etPhone.setError("Nomor telepon harus 10-13 digit");
            etPhone.requestFocus();
            return false;
        }

        // Validasi tanggal lahir
        if (TextUtils.isEmpty(birthDate)) {
            etBirthDate.setError("Tanggal lahir harus diisi");
            etBirthDate.requestFocus();
            return false;
        }

        // Validasi alamat
        if (TextUtils.isEmpty(address)) {
            etAddress.setError("Alamat harus diisi");
            etAddress.requestFocus();
            return false;
        }

        // Validasi jenis kelamin
        if (rgGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Pilih jenis kelamin", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void registerUser(String fullName, String email, String phone,
                              String birthDate, String gender, String address) {

        // Tampilkan loading
        btnRegister.setText("MENDAPATKAN...");
        btnRegister.setEnabled(false);

        // Simulasi proses pendaftaran (ganti dengan API call sebenarnya)
        new android.os.Handler().postDelayed(() -> {
            // Reset tombol
            btnRegister.setText("DAFTAR SEKARANG");
            btnRegister.setEnabled(true);

            // Tampilkan hasil
            Toast.makeText(RegistrationActivity.this,
                    "Pendaftaran berhasil!\nData Anda telah direkam.",
                    Toast.LENGTH_LONG).show();

            // Simpan data pengguna (dalam implementasi nyata, kirim ke server)
            saveUserData(fullName, email, phone, birthDate, gender, address);

            // Kembali ke MainActivity
            finish();

        }, 2000);
    }

    private void saveUserData(String fullName, String email, String phone,
                              String birthDate, String gender, String address) {

        // Simpan ke SharedPreferences (untuk sementara)
        // Dalam implementasi nyata, kirim data ke server API
        getSharedPreferences("UserData", MODE_PRIVATE)
                .edit()
                .putString("full_name", fullName)
                .putString("email", email)
                .putString("phone", phone)
                .putString("birth_date", birthDate)
                .putString("gender", gender)
                .putString("address", address)
                .putBoolean("is_registered", true)
                .apply();
    }
}