package com.example.hallodok;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatRatingBar;
import java.util.Locale;

public class DoctorDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_detail);

        // Hide action bar jika ada
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Tombol back
        ImageButton btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        // Tombol kembali ke daftar dokter
        Button btnBackToList = findViewById(R.id.btn_back_to_list);
        if (btnBackToList != null) {
            btnBackToList.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        // Ambil data dokter dari intent
        Doctor doctor = getIntent().getParcelableExtra("DOCTOR_DATA");

        if (doctor != null) {
            // 1. Data utama dokter
            TextView tvDetailName = findViewById(R.id.tv_detail_name);
            TextView tvDetailSpecialization = findViewById(R.id.tv_detail_specialization);
            TextView tvDetailHospital = findViewById(R.id.tv_detail_hospital);

            // 2. Avatar inisial
            TextView tvDetailAvatar = findViewById(R.id.tv_detail_avatar);

            // 3. Status online/offline
            TextView tvStatusIndicator = findViewById(R.id.tv_status_indicator);
            TextView tvStatusText = findViewById(R.id.tv_status_text);

            // 4. Rating dan pengalaman
            TextView tvDetailRating = findViewById(R.id.tv_detail_rating);
            AppCompatRatingBar ratingBarDetail = findViewById(R.id.rating_bar_detail);
            TextView tvDetailExperience = findViewById(R.id.tv_detail_experience);

            // 5. Informasi lengkap
            TextView tvDetailExpertise = findViewById(R.id.tv_detail_expertise);
            TextView tvDetailSchedule = findViewById(R.id.tv_detail_schedule);
            TextView tvDetailDescription = findViewById(R.id.tv_detail_description);

            // Set data ke UI

            // 1. Data utama
            if (tvDetailName != null) {
                tvDetailName.setText(doctor.getName());
            }

            if (tvDetailSpecialization != null) {
                tvDetailSpecialization.setText(doctor.getSpecialization());
            }

            if (tvDetailHospital != null) {
                tvDetailHospital.setText(doctor.getHospital());
            }

            // 2. Avatar inisial
            if (tvDetailAvatar != null) {
                String initials = "DR";
                if (doctor.getName() != null && !doctor.getName().isEmpty()) {
                    String[] nameParts = doctor.getName().split(" ");
                    for (String part : nameParts) {
                        if (part.length() > 0 && Character.isUpperCase(part.charAt(0))) {
                            // Cari singkatan dari gelar (Sp., Dr., dll)
                            if (part.equals("Dr.") || part.equals("Sp.") ||
                                    part.equals("Sp.A") || part.equals("Sp.PD") ||
                                    part.equals("Sp.JP") || part.equals("Sp.KK") ||
                                    part.equals("Sp.M") || part.equals("Sp.THT") ||
                                    part.equals("Sp.KG") || part.equals("Sp.OG") ||
                                    part.equals("Sp.S") || part.equals("Sp.B")) {
                                continue;
                            }

                            // Ambil inisial dari nama asli
                            if (part.contains(",")) {
                                part = part.split(",")[0];
                            }

                            if (part.length() > 0) {
                                initials = part.substring(0, 1).toUpperCase();
                                break;
                            }
                        }
                    }
                }
                tvDetailAvatar.setText(initials);
            }

            // 3. Status online/offline
            if (tvStatusIndicator != null && tvStatusText != null) {
                if (doctor.isAvailable()) {
                    tvStatusText.setText("Online");
                    tvStatusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    // Jika ada drawable untuk status online, bisa diset di sini
                    // tvStatusIndicator.setBackgroundResource(R.drawable.circle_green);
                } else {
                    tvStatusText.setText("Offline");
                    tvStatusText.setTextColor(getResources().getColor(android.R.color.darker_gray));
                    // Jika ada drawable untuk status offline
                    // tvStatusIndicator.setBackgroundResource(R.drawable.circle_gray);
                }
            }

            // 4. Rating dan pengalaman
            if (tvDetailRating != null) {
                // Format rating dengan koma untuk Indonesia
                String ratingText = String.format(Locale.getDefault(), "%.1f", doctor.getRating())
                        .replace(".", ",");
                tvDetailRating.setText(ratingText);
            }

            if (ratingBarDetail != null) {
                ratingBarDetail.setRating(doctor.getRating());
            }

            if (tvDetailExperience != null) {
                tvDetailExperience.setText(String.valueOf(doctor.getExperience()));
            }

            // 5. Informasi lengkap
            if (tvDetailExpertise != null && doctor.getExpertise() != null) {
                tvDetailExpertise.setText(doctor.getExpertise());
            }

            if (tvDetailSchedule != null && doctor.getSchedule() != null) {
                tvDetailSchedule.setText(doctor.getSchedule());
            }

            if (tvDetailDescription != null && doctor.getDescription() != null) {
                tvDetailDescription.setText(doctor.getDescription());
            }

        } else {
            Toast.makeText(this, "Data dokter tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}