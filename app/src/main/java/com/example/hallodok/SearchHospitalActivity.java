package com.example.hallodok;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SearchHospitalActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HospitalAdapter adapter;
    private List<Hospital> hospitalList;
    private LinearLayout emptyState;
    private EditText searchInput;
    private ImageView btnClearSearch;

    // Filter state - ubah nama variabel untuk menghindari konflik
    private boolean isFilter24Hours = false;
    private boolean isFilterEmergency = false;
    private boolean isFilterBpjs = false;
    private boolean isFilterPrivate = false;
    private boolean isFilterGovernment = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_hospital);

        initViews();
        setupHospitalData();
        setupRecyclerView();
        setupSearch();
        setupFilters();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.hospital_recycler_view);
        emptyState = findViewById(R.id.empty_state);
        searchInput = findViewById(R.id.search_input);
        btnClearSearch = findViewById(R.id.btn_clear_search);
    }

    private void setupHospitalData() {
        hospitalList = new ArrayList<>();

        // Data dummy rumah sakit - RS Premier Bintaro
        Hospital hospital1 = new Hospital(1, "RS Premier Bintaro",
                "Jl. MH. Thamrin No. 1, Bintaro, Tangerang Selatan", 4.8, 1245,
                "021-12345678", "Rumah sakit swasta dengan fasilitas lengkap",
                true, true, 150, "hospital_default");
        hospital1.setType("private"); // Swasta
        hospital1.addFacility("IGD 24 Jam");
        hospital1.addFacility("Ambulans");
        hospital1.addFacility("Laboratorium");
        hospital1.addFacility("Radiologi");
        hospital1.addFacility("Apotek");

        // RS Pondok Indah
        Hospital hospital2 = new Hospital(2, "RS Pondok Indah",
                "Jl. Metro Duta Kav. UE, Pondok Indah, Jakarta Selatan", 4.9, 2341,
                "021-76543210", "Rumah sakit internasional terkemuka",
                true, true, 300, "hospital_default");
        hospital2.setType("private"); // Swasta
        hospital2.addFacility("ICU");
        hospital2.addFacility("NICU");
        hospital2.addFacility("Hemodialisis");
        hospital2.addFacility("Apotek 24 Jam");
        hospital2.addFacility("Radiologi");

        // RS Cipto Mangunkusumo
        Hospital hospital3 = new Hospital(3, "RS Cipto Mangunkusumo",
                "Jl. Diponegoro No. 71, Jakarta Pusat", 4.5, 5678,
                "021-1500135", "Rumah sakit pemerintah terbesar di Indonesia",
                true, true, 2000, "hospital_default");
        hospital3.setType("government"); // Pemerintah
        hospital3.setAcceptsBPJS(true); // Menerima BPJS
        hospital3.addFacility("BPJS");
        hospital3.addFacility("Rujukan Nasional");
        hospital3.addFacility("Pusat Penelitian");
        hospital3.addFacility("Teaching Hospital");
        hospital3.addFacility("IGD 24 Jam");

        // RS Siloam Semanggi
        Hospital hospital4 = new Hospital(4, "RS Siloam Semanggi",
                "Jl. Garnisun No. 1, Jakarta Selatan", 4.7, 1890,
                "021-29922888", "Rumah sakit swasta modern dengan teknologi terbaru",
                true, true, 250, "hospital_default");
        hospital4.setType("private"); // Swasta
        hospital4.setAcceptsBPJS(true); // Menerima BPJS
        hospital4.addFacility("IGD 24 Jam");
        hospital4.addFacility("BPJS");
        hospital4.addFacility("Ambulans");
        hospital4.addFacility("Laboratorium");

        // RS Mitra Keluarga Kelapa Gading
        Hospital hospital5 = new Hospital(5, "RS Mitra Keluarga Kelapa Gading",
                "Jl. Bukit Gading Raya, Kelapa Gading, Jakarta Utara", 4.6, 1567,
                "021-45854585", "Rumah sakit keluarga dengan pelayanan lengkap",
                true, true, 180, "hospital_default");
        hospital5.setType("private"); // Swasta
        hospital5.addFacility("IGD 24 Jam");
        hospital5.addFacility("Apotek");
        hospital5.addFacility("Kafetaria");
        hospital5.addFacility("Laboratorium");

        // RS Eka Hospital BSD
        Hospital hospital6 = new Hospital(6, "RS Eka Hospital BSD",
                "Jl. Boulevard BSD, Tangerang Selatan", 4.8, 2100,
                "021-50551111", "Rumah sakit dengan standar internasional",
                true, true, 220, "hospital_default");
        hospital6.setType("private"); // Swasta
        hospital6.addFacility("IGD 24 Jam");
        hospital6.addFacility("Radiologi");
        hospital6.addFacility("ICU");
        hospital6.addFacility("Ambulans");

        // RS Medistra
        Hospital hospital7 = new Hospital(7, "RS Medistra",
                "Jl. Gatot Subroto Kav. 59, Jakarta Selatan", 4.9, 1789,
                "021-5210200", "Rumah sakit premium dengan layanan eksklusif",
                true, true, 150, "hospital_default");
        hospital7.setType("private"); // Swasta
        hospital7.addFacility("IGD 24 Jam");
        hospital7.addFacility("Laboratorium");
        hospital7.addFacility("Radiologi");
        hospital7.addFacility("Kafetaria");

        // RS St. Carolus
        Hospital hospital8 = new Hospital(8, "RS St. Carolus",
                "Jl. Salemba Raya No. 41, Jakarta Pusat", 4.7, 2456,
                "021-3904444", "Rumah sakit Katolik dengan pelayanan holistik",
                true, true, 350, "hospital_default");
        hospital8.setType("private"); // Swasta
        hospital8.setAcceptsBPJS(true); // Menerima BPJS
        hospital8.addFacility("IGD 24 Jam");
        hospital8.addFacility("BPJS");
        hospital8.addFacility("Apotek");
        hospital8.addFacility("Laboratorium");

        // RS Mayapada
        Hospital hospital9 = new Hospital(9, "RS Mayapada",
                "Jl. Mayapada Tower, Jakarta Selatan", 4.8, 1320,
                "021-29228888", "Rumah sakit dengan konsep hotel bintang lima",
                true, true, 120, "hospital_default");
        hospital9.setType("private"); // Swasta
        hospital9.addFacility("IGD 24 Jam");
        hospital9.addFacility("Ambulans");
        hospital9.addFacility("Radiologi");
        hospital9.addFacility("Kafetaria");

        // RS Jakarta
        Hospital hospital10 = new Hospital(10, "RS Jakarta",
                "Jl. Jend. Sudirman Kav. 49, Jakarta Selatan", 4.5, 1980,
                "021-5261111", "Rumah sakit umum pemerintah DKI Jakarta",
                true, true, 400, "hospital_default");
        hospital10.setType("government"); // Pemerintah
        hospital10.setAcceptsBPJS(true); // Menerima BPJS
        hospital10.addFacility("BPJS");
        hospital10.addFacility("IGD 24 Jam");
        hospital10.addFacility("Laboratorium");
        hospital10.addFacility("Apotek");

        // Tambahkan rumah sakit yang tidak 24 jam untuk testing filter
        Hospital hospital11 = new Hospital(11, "RS Khusus Mata",
                "Jl. Cikini Raya No. 30, Jakarta Pusat", 4.3, 890,
                "021-3141516", "Rumah sakit khusus penyakit mata",
                false, false, 80, "hospital_default");
        hospital11.setType("private"); // Swasta
        hospital11.addFacility("Klinik Mata");
        hospital11.addFacility("Optik");
        hospital11.addFacility("Laboratorium");

        // Tambahkan semua rumah sakit ke list
        hospitalList.add(hospital1);
        hospitalList.add(hospital2);
        hospitalList.add(hospital3);
        hospitalList.add(hospital4);
        hospitalList.add(hospital5);
        hospitalList.add(hospital6);
        hospitalList.add(hospital7);
        hospitalList.add(hospital8);
        hospitalList.add(hospital9);
        hospitalList.add(hospital10);
        hospitalList.add(hospital11);
    }

    private void setupRecyclerView() {
        adapter = new HospitalAdapter(hospitalList, new HospitalAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Hospital hospital) {
                navigateToDetail(hospital);
            }
        });

        // Set click listener untuk tombol di adapter
        adapter.setOnButtonClickListener(new HospitalAdapter.OnButtonClickListener() {
            @Override
            public void onViewDetailClick(Hospital hospital) {
                navigateToDetail(hospital);
            }

            @Override
            public void onCallClick(Hospital hospital) {
                makePhoneCall(hospital.getPhone());
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void navigateToDetail(Hospital hospital) {
        Intent intent = new Intent(SearchHospitalActivity.this, HospitalDetailActivity.class);
        intent.putExtra("hospital_id", hospital.getId());
        intent.putExtra("hospital_name", hospital.getName());
        intent.putExtra("hospital_address", hospital.getAddress());
        intent.putExtra("hospital_rating", hospital.getRating());
        intent.putExtra("hospital_reviews", hospital.getReviewCount());
        intent.putExtra("hospital_phone", hospital.getPhone());
        intent.putExtra("hospital_description", hospital.getDescription());
        intent.putExtra("hospital_24hours", hospital.is24Hours());
        intent.putExtra("hospital_emergency", hospital.hasEmergency());
        intent.putExtra("hospital_beds", hospital.getBedCount());
        intent.putExtra("hospital_type", hospital.getType());
        intent.putExtra("hospital_accepts_bpjs", hospital.acceptsBPJS());

        // Tambahkan facilities
        StringBuilder facilities = new StringBuilder();
        List<String> facilityList = hospital.getFacilities();
        if (facilityList != null) {
            for (String facility : facilityList) {
                facilities.append(facility).append(",");
            }
            if (facilities.length() > 0) {
                facilities.setLength(facilities.length() - 1); // Remove last comma
                intent.putExtra("hospital_facilities", facilities.toString());
            }
        }

        startActivity(intent);
    }

    private void makePhoneCall(String phoneNumber) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak dapat melakukan panggilan", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.getFilter().filter(s);
                }

                // Toggle clear button visibility
                if (s.length() > 0) {
                    btnClearSearch.setVisibility(View.VISIBLE);
                } else {
                    btnClearSearch.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateEmptyState();
            }
        });

        btnClearSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchInput.setText("");
                btnClearSearch.setVisibility(View.GONE);
                searchInput.requestFocus();
            }
        });
    }

    private void setupFilters() {
        TextView filter24HoursView = findViewById(R.id.filter_24hours);
        TextView filterEmergencyView = findViewById(R.id.filter_emergency);
        TextView filterBpjsView = findViewById(R.id.filter_bpjs);
        TextView filterPrivateView = findViewById(R.id.filter_private);
        TextView filterGovernmentView = findViewById(R.id.filter_government);

        // Reset semua filter awal
        resetFilterStates();

        View.OnClickListener filterClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TextView textView = (TextView) v;
                String filterType = "";

                // Tentukan jenis filter berdasarkan ID - gunakan variabel member yang benar
                if (v.getId() == R.id.filter_24hours) {
                    isFilter24Hours = !isFilter24Hours;
                    filterType = "24hours";
                } else if (v.getId() == R.id.filter_emergency) {
                    isFilterEmergency = !isFilterEmergency;
                    filterType = "emergency";
                } else if (v.getId() == R.id.filter_bpjs) {
                    isFilterBpjs = !isFilterBpjs;
                    filterType = "bpjs";
                } else if (v.getId() == R.id.filter_private) {
                    isFilterPrivate = !isFilterPrivate;
                    filterType = "private";
                } else if (v.getId() == R.id.filter_government) {
                    isFilterGovernment = !isFilterGovernment;
                    filterType = "government";
                }

                // Update tampilan filter
                updateFilterAppearance(textView, filterType);

                // Apply filters
                applyFilters();
            }
        };

        filter24HoursView.setOnClickListener(filterClickListener);
        filterEmergencyView.setOnClickListener(filterClickListener);
        filterBpjsView.setOnClickListener(filterClickListener);
        filterPrivateView.setOnClickListener(filterClickListener);
        filterGovernmentView.setOnClickListener(filterClickListener);
    }

    private void resetFilterStates() {
        isFilter24Hours = false;
        isFilterEmergency = false;
        isFilterBpjs = false;
        isFilterPrivate = false;
        isFilterGovernment = false;
    }

    private void updateFilterAppearance(TextView textView, String filterType) {
        boolean isSelected = false;

        switch (filterType) {
            case "24hours":
                isSelected = isFilter24Hours;
                break;
            case "emergency":
                isSelected = isFilterEmergency;
                break;
            case "bpjs":
                isSelected = isFilterBpjs;
                break;
            case "private":
                isSelected = isFilterPrivate;
                break;
            case "government":
                isSelected = isFilterGovernment;
                break;
        }

        if (isSelected) {
            textView.setBackgroundResource(R.drawable.filter_chip_selected);
            textView.setTextColor(getResources().getColor(android.R.color.white));
        } else {
            textView.setBackgroundResource(R.drawable.filter_chip);
            textView.setTextColor(getResources().getColor(android.R.color.black));
        }
    }

    private void applyFilters() {
        String searchQuery = searchInput.getText().toString();

        // Jika tidak ada filter yang aktif, gunakan search filter biasa
        if (!isFilter24Hours && !isFilterEmergency && !isFilterBpjs && !isFilterPrivate && !isFilterGovernment) {
            adapter.getFilter().filter(searchQuery);
            return;
        }

        // Filter manual berdasarkan kriteria
        List<Hospital> filteredList = new ArrayList<>();

        for (Hospital hospital : hospitalList) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    hospital.getName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                    hospital.getAddress().toLowerCase().contains(searchQuery.toLowerCase());

            boolean matchesFilters = true;

            if (isFilter24Hours && !hospital.is24Hours()) {
                matchesFilters = false;
            }

            if (isFilterEmergency && !hospital.hasEmergency()) {
                matchesFilters = false;
            }

            if (isFilterBpjs && !hospital.acceptsBPJS()) {
                matchesFilters = false;
            }

            if (isFilterPrivate && !"private".equals(hospital.getType())) {
                matchesFilters = false;
            }

            if (isFilterGovernment && !"government".equals(hospital.getType())) {
                matchesFilters = false;
            }

            if (matchesSearch && matchesFilters) {
                filteredList.add(hospital);
            }
        }

        // Update adapter dengan hasil filter
        adapter.updateFilteredList(filteredList);
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (adapter != null) {
            if (adapter.getItemCount() == 0) {
                emptyState.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}