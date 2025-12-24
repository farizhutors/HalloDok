package com.example.hallodok;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class SearchDoctorActivity extends AppCompatActivity {

    private RecyclerView rvDoctors;
    private EditText etSearch;
    private DoctorAdapter doctorAdapter;
    private List<Doctor> doctorList = new ArrayList<>();
    private List<Doctor> filteredList = new ArrayList<>();
    private GridLayout gridSpecialties;
    private TextView tvSeeAll;
    private FloatingActionButton fabBook;

    private String selectedSpecialty = "Semua";

    // Data spesialisasi dengan icon
    private Specialty[] specialties = {
            new Specialty("Semua", "🏥"),
            new Specialty("Anak", "👶"),
            new Specialty("Jantung", "❤"),
            new Specialty("Kulit", "✨"),
            new Specialty("Mata", "👁"),
            new Specialty("THT", "👂"),
            new Specialty("Gigi", "🦷"),
            new Specialty("Kandungan", "🤰"),
            new Specialty("Saraf", "🧠"),
            new Specialty("Bedah", "🔪"),
            new Specialty("Penyakit Dalam", "🫀"),
            new Specialty("Umum", "👨‍⚕")
    };

    private static class Specialty {
        String name;
        String icon;

        Specialty(String name, String icon) {
            this.name = name;
            this.icon = icon;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_doctor);

        // Hide action bar jika ada
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeViews();
        setupDoctorData();
        setupSpecialtyFilters();
        setupSearch();
        setupClickListeners();
    }

    private void initializeViews() {
        rvDoctors = findViewById(R.id.rv_doctors);
        etSearch = findViewById(R.id.et_search);
        gridSpecialties = findViewById(R.id.grid_specialties);
        tvSeeAll = findViewById(R.id.tv_see_all);
        fabBook = findViewById(R.id.fab_book);

        // Setup RecyclerView
        rvDoctors.setLayoutManager(new LinearLayoutManager(this));
        doctorAdapter = new DoctorAdapter(doctorList, new DoctorAdapter.OnDoctorClickListener() {
            @Override
            public void onDetailClick(Doctor doctor) {
                // Pindah ke DoctorDetailActivity
                openDoctorDetail(doctor);
            }

            @Override
            public void onDoctorClick(Doctor doctor) {
                // Klik card juga membuka detail
                openDoctorDetail(doctor);
            }
        });
        rvDoctors.setAdapter(doctorAdapter);

        // Setup status bar color
        try {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, android.R.color.black));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupDoctorData() {
        doctorList.clear();

        // Dokter Spesialis Anak
        doctorList.add(new Doctor(
                "1",
                "Dr. Brandon Benediktus, Sp.A",
                "Spesialis Anak",
                "RS Anak Jakarta",
                4.9f,
                15,
                "Tumbuh Kembang Anak & Nutrisi",
                true,
                "Senin-Jumat, 08:00-16:00",
                "Spesialis anak dengan pengalaman 15 tahun, ahli dalam masalah tumbuh kembang anak dan gangguan nutrisi pada balita",
                0 // fee 0 karena hanya untuk melihat informasi
        ));

        doctorList.add(new Doctor(
                "2",
                "Dr. Sari Indah, Sp.A",
                "Spesialis Anak",
                "RS Anak Sejahtera",
                4.8f,
                12,
                "Imunisasi & Penyakit Infeksi",
                true,
                "Senin-Sabtu, 09:00-17:00",
                "Ahli imunisasi dan penyakit infeksi pada anak, berpengalaman menangani kasus demam berdarah dan campak",
                0
        ));

        // Dokter Spesialis Penyakit Dalam
        doctorList.add(new Doctor(
                "3",
                "Dr. M. Farizh Anugrah, Sp.PD",
                "Spesialis Penyakit Dalam",
                "RS Umum Nasional",
                4.7f,
                20,
                "Diabetes & Hipertensi",
                true,
                "Setiap hari, 08:00-20:00",
                "Dokter penyakit dalam senior spesialis penyakit metabolik dan gangguan hormonal",
                0
        ));

        doctorList.add(new Doctor(
                "4",
                "Dr. Rina Hartati, Sp.PD",
                "Spesialis Penyakit Dalam",
                "RS Medika Utama",
                4.9f,
                18,
                "Gangguan Pencernaan & Hati",
                false,
                "Senin-Jumat, 10:00-18:00",
                "Spesialis gangguan pencernaan dan penyakit hati, ahli endoskopi saluran cerna",
                0
        ));

        // Dokter Spesialis Jantung
        doctorList.add(new Doctor(
                "5",
                "Dr. Calvin Damanik Gabriel, Sp.JP",
                "Spesialis Jantung",
                "RS Jantung Harapan",
                4.9f,
                25,
                "Kardiologi Intervensi & Kateterisasi",
                true,
                "Selasa-Kamis, 09:00-15:00",
                "Kardiologis berpengalaman dalam kateterisasi jantung dan pemasangan stent",
                0
        ));

        doctorList.add(new Doctor(
                "6",
                "Dr. Andi Wijaya, Sp.JP",
                "Spesialis Jantung",
                "RS Jantung Sehat",
                4.8f,
                22,
                "Gangguan Irama Jantung & Pacemaker",
                true,
                "Senin-Jumat, 08:00-16:00",
                "Ahli gangguan irama jantung dan pemasangan alat pacu jantung",
                0
        ));

        // Dokter Spesialis Kulit
        doctorList.add(new Doctor(
                "7",
                "Dr. Maya Sari, Sp.KK",
                "Spesialis Kulit",
                "RS Kulit dan Kelamin",
                4.7f,
                10,
                "Dermatologi & Kosmetik",
                true,
                "Senin-Sabtu, 09:00-17:00",
                "Dokter kulit dan kecantikan spesialis perawatan kulit, jerawat, dan penuaan dini",
                0
        ));

        // Dokter Spesialis Mata
        doctorList.add(new Doctor(
                "8",
                "Dr. Budi Santoso, Sp.M",
                "Spesialis Mata",
                "RS Mata Jakarta",
                4.9f,
                15,
                "Bedah Lasik, Katarak & Glaukoma",
                true,
                "Senin-Jumat, 08:00-16:00",
                "Spesialis mata dan bedah refraktif, ahli dalam operasi katarak dan glaukoma",
                0
        ));

        // Dokter Spesialis THT
        doctorList.add(new Doctor(
                "9",
                "Dr. Lisa Anggraeni, Sp.THT",
                "Spesialis THT",
                "RS THT Nasional",
                4.6f,
                8,
                "Gangguan Pendengaran & Sinus",
                true,
                "Senin-Kamis, 10:00-18:00",
                "Ahli telinga hidung tenggorokan, spesialis gangguan pendengaran dan sinusitis",
                0
        ));

        // Dokter Spesialis Gigi
        doctorList.add(new Doctor(
                "10",
                "Dr. Dian Permata, Sp.KG",
                "Spesialis Gigi",
                "RS Gigi Sehat",
                4.8f,
                12,
                "Ortodonti & Estetik Dental",
                true,
                "Selasa-Jumat, 09:00-17:00",
                "Dokter gigi spesialis ortodonti dan estetik, ahli kawat gigi dan veneer",
                0
        ));

        // Dokter Spesialis Kandungan
        doctorList.add(new Doctor(
                "11",
                "Dr. Sarah Putri, Sp.OG",
                "Spesialis Kandungan",
                "RS Ibu dan Anak",
                4.9f,
                20,
                "Kehamilan Risiko Tinggi & USG",
                true,
                "Senin-Sabtu, 08:00-16:00",
                "Dokter kandungan dan kebidanan spesialis USG dan kehamilan risiko tinggi",
                0
        ));

        // Dokter Spesialis Saraf
        doctorList.add(new Doctor(
                "12",
                "Dr. Agus Setiawan, Sp.S",
                "Spesialis Saraf",
                "RS Saraf Medika",
                4.7f,
                18,
                "Stroke, Epilepsi & Saraf Tepi",
                true,
                "Senin-Jumat, 09:00-17:00",
                "Neurologis berpengalaman dalam penanganan stroke akut dan epilepsi",
                0
        ));

        // Dokter Spesialis Bedah
        doctorList.add(new Doctor(
                "13",
                "Dr. Hendra Gunawan, Sp.B",
                "Spesialis Bedah",
                "RS Umum Sentosa",
                4.8f,
                22,
                "Bedah Digestif & Laparoskopi",
                false,
                "Selasa-Kamis, 08:00-16:00",
                "Ahli bedah umum spesialis bedah digestif dan laparoskopi minimal invasif",
                0
        ));

        // Dokter Umum
        doctorList.add(new Doctor(
                "14",
                "Dr. Ahmad Fauzi",
                "Dokter Umum",
                "Klinik Sehat Bahagia",
                4.5f,
                8,
                "Penyakit Dalam & Konsultasi Umum",
                true,
                "Setiap hari, 07:00-21:00",
                "Dokter umum berpengalaman dalam penanganan penyakit dalam dan konsultasi kesehatan umum",
                0
        ));

        filteredList.addAll(doctorList);
        if (doctorAdapter != null) {
            doctorAdapter.updateData(filteredList);
        }
    }

    private void setupSpecialtyFilters() {
        if (gridSpecialties == null) return;

        gridSpecialties.removeAllViews();

        for (final Specialty specialty : specialties) {
            TextView specialtyView = new TextView(this);

            String displayText = specialty.icon + "\n" + specialty.name;
            specialtyView.setText(displayText);
            specialtyView.setTextSize(12);
            specialtyView.setGravity(Gravity.CENTER);
            specialtyView.setPadding(16, 24, 16, 24);
            specialtyView.setLines(2);
            specialtyView.setMaxLines(2);
            specialtyView.setTag(specialty.name);

            // Set selected state
            if (specialty.name.equals("Semua")) {
                specialtyView.setBackgroundResource(R.drawable.bg_specialty_selected);
                specialtyView.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            } else {
                specialtyView.setBackgroundResource(R.drawable.bg_specialty_unselected);
                specialtyView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            }

            // Set click listener
            specialtyView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedSpecialty = specialty.name;
                    updateSpecialtySelection();
                    filterDoctors(etSearch.getText().toString());
                }
            });

            // Add to grid
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8);

            specialtyView.setLayoutParams(params);
            gridSpecialties.addView(specialtyView);
        }
    }

    private void updateSpecialtySelection() {
        if (gridSpecialties == null) return;

        for (int i = 0; i < gridSpecialties.getChildCount(); i++) {
            View childView = gridSpecialties.getChildAt(i);
            if (childView instanceof TextView) {
                TextView specialtyView = (TextView) childView;
                String tag = (String) specialtyView.getTag();

                if (tag != null && tag.equals(selectedSpecialty)) {
                    specialtyView.setBackgroundResource(R.drawable.bg_specialty_selected);
                    specialtyView.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                } else {
                    specialtyView.setBackgroundResource(R.drawable.bg_specialty_unselected);
                    specialtyView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
                }
            }
        }
    }

    private void setupSearch() {
        if (etSearch == null) return;

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDoctors(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Setup filter icon click
        TextView ivFilter = findViewById(R.id.iv_filter);
        if (ivFilter != null) {
            ivFilter.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Filter pencarian");
                    // TODO: Implement filter dialog
                }
            });
        }
    }

    private void setupClickListeners() {
        if (tvSeeAll != null) {
            tvSeeAll.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedSpecialty = "Semua";
                    updateSpecialtySelection();
                    if (etSearch != null) {
                        etSearch.setText("");
                    }
                    filterDoctors("");
                    showToast("Menampilkan semua dokter");
                }
            });
        }

        if (fabBook != null) {
            fabBook.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Booking jadwal konsultasi");
                    // TODO: Implement booking functionality
                }
            });
        }
    }

    private void filterDoctors(String searchText) {
        if (doctorAdapter == null) return;

        filteredList.clear();

        String searchLower = searchText.toLowerCase().trim();

        for (Doctor doctor : doctorList) {
            boolean matchesSearch = searchText.isEmpty() ||
                    doctor.getName().toLowerCase().contains(searchLower) ||
                    doctor.getSpecialization().toLowerCase().contains(searchLower) ||
                    doctor.getHospital().toLowerCase().contains(searchLower) ||
                    doctor.getExpertise().toLowerCase().contains(searchLower);

            boolean matchesSpecialty = selectedSpecialty.equals("Semua") ||
                    doctor.getSpecialization().toLowerCase().contains(selectedSpecialty.toLowerCase()) ||
                    (selectedSpecialty.equals("Umum") && doctor.getSpecialization().toLowerCase().contains("umum")) ||
                    (selectedSpecialty.equals("Penyakit Dalam") && doctor.getSpecialization().toLowerCase().contains("penyakit dalam"));

            if (matchesSearch && matchesSpecialty) {
                filteredList.add(doctor);
            }
        }

        doctorAdapter.updateData(filteredList);

        if (filteredList.isEmpty() && !searchText.isEmpty()) {
            Toast.makeText(this, "Tidak ditemukan dokter dengan kriteria tersebut", Toast.LENGTH_SHORT).show();
        }
    }

    // Method untuk membuka detail dokter
    private void openDoctorDetail(Doctor doctor) {
        if (doctor == null) return;

        Intent intent = new Intent(SearchDoctorActivity.this, DoctorDetailActivity.class);
        intent.putExtra("DOCTOR_DATA", doctor);
        startActivity(intent);

        // Optional: Tambahkan animasi transisi
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}