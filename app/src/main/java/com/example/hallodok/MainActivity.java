package com.example.hallodok;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupFeatureClickListeners();
        setupDoctorButtons();

        // Hapus setupHeaderButtons() karena sudah ada di setupFeatureClickListeners()
    }

    private void setupFeatureClickListeners() {
        // ===== FITUR UTAMA =====

        // 1. Cari Dokter - Navigasi ke SearchDoctorActivity
        findViewById(R.id.btn_search_doctor).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SearchDoctorActivity.class);
                startActivity(intent);
            }
        });

        // 2. Antrean - PERBAIKAN DI SINI!
        findViewById(R.id.btn_queue).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ganti Toast dengan Intent ke QueueActivity
                Intent intent = new Intent(MainActivity.this, QueueActivity.class);
                startActivity(intent);
                // Hapus: Toast.makeText(MainActivity.this, "Fitur Antrean", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. Rumah Sakit
        findViewById(R.id.btn_hospital).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SearchHospitalActivity.class);
                startActivity(intent);
            }
        });

        // 4. Konsultasi
        findViewById(R.id.btn_consultation).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Fitur Konsultasi", Toast.LENGTH_SHORT).show();
            }
        });

        // 5. Pendaftaran
        findViewById(R.id.btn_registration).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RegistrationActivity.class);
                startActivity(intent);
            }
        });

        // 6. Menu Lainnya
        findViewById(R.id.btn_more).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Menu Lainnya", Toast.LENGTH_SHORT).show();
            }
        });

        // ===== HEADER BUTTONS =====
        findViewById(R.id.btn_login_header).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Masuk", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btn_register_header).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Daftar", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupDoctorButtons() {
        // Dokter 1 - Chat button
        findViewById(R.id.btn_chat_doctor_1).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Chat dengan Dr. Brandon Benediktus", Toast.LENGTH_SHORT).show();
            }
        });

        // Dokter 2 - Chat button
        findViewById(R.id.btn_chat_doctor_2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Chat dengan Dr. M. Farizh Anugrah", Toast.LENGTH_SHORT).show();
            }
        });

        // Dokter 3 - Chat button
        findViewById(R.id.btn_chat_doctor_3).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Chat dengan Dr. Calvin Damanik Gabriel", Toast.LENGTH_SHORT).show();
            }
        });

        // Dokter 1 - Whole card click
        findViewById(R.id.doctor_1).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Detail Dr. Brandon Benediktus", Toast.LENGTH_SHORT).show();
            }
        });

        // Dokter 2 - Whole card click
        findViewById(R.id.doctor_2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Detail Dr. M. Farizh Anugrah", Toast.LENGTH_SHORT).show();
            }
        });

        // Dokter 3 - Whole card click
        findViewById(R.id.doctor_3).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Detail Dr. Calvin Damanik Gabriel", Toast.LENGTH_SHORT).show();
            }
        });
    }
}