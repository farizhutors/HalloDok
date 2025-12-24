package com.example.hallodok;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CreateQueueActivity extends AppCompatActivity {

    private EditText editSymptoms, editNotes;
    private Spinner spinnerDoctor, spinnerHospital;
    private TextView textDate, textTime;
    private Button btnSubmit, btnPickDate, btnPickTime;

    private Calendar selectedCalendar = Calendar.getInstance();

    // Data untuk dropdown
    private String[] doctors = {
            "Pilih Dokter",
            "Dr. Brandon Benediktus, Sp.A - Dokter Spesialis Anak",
            "Dr. M. Farizh Anugrah, Sp.PD - Dokter Spesialis Penyakit Dalam",
            "Dr. Calvin Damanik Gabriel, Sp.JP - Dokter Spesialis Jantung",
            "Dr. Sarah Wijaya, Sp.OG - Dokter Spesialis Kandungan",
            "Dr. Aditya Pratama, Sp.KK - Dokter Spesialis Kulit",
            "Dr. Rina Santoso, Sp.M - Dokter Spesialis Mata",
            "Dr. Budi Setiawan, Sp.OT - Dokter Spesialis Orthopedi"
    };

    private String[] hospitals = {
            "Pilih Rumah Sakit",
            "RS Harapan Kita - Jakarta",
            "RS Cipto Mangunkusumo - Jakarta",
            "RS Jantung Harapan - Jakarta",
            "RS Ibu dan Anak Bunda - Jakarta",
            "RS Premier Bintaro - Tangerang",
            "RS Mitra Keluarga - Bekasi",
            "RS Siloam - Lippo Village",
            "RS Islam Jakarta - Cempaka Putih",
            "RS Fatmawati - Jakarta Selatan",
            "RS Persahabatan - Jakarta Timur"
    };

    private String[] timeSlots = {
            "08:00", "08:30", "09:00", "09:30", "10:00", "10:30",
            "11:00", "11:30", "13:00", "13:30", "14:00", "14:30",
            "15:00", "15:30", "16:00", "16:30"
    };

    private static final String TAG = "CreateQueueActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_queue);

        Log.d(TAG, "CreateQueueActivity created");

        initViews();
        setupSpinners();
        setupDateTime();
        setupClickListeners();
    }

    private void initViews() {
        editSymptoms = findViewById(R.id.editSymptoms);
        editNotes = findViewById(R.id.editNotes);
        spinnerDoctor = findViewById(R.id.spinnerDoctor);
        spinnerHospital = findViewById(R.id.spinnerHospital);
        textDate = findViewById(R.id.textDate);
        textTime = findViewById(R.id.textTime);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnPickTime = findViewById(R.id.btnPickTime);
    }

    private void setupSpinners() {
        // Setup doctor spinner
        ArrayAdapter<String> doctorAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, doctors);
        doctorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDoctor.setAdapter(doctorAdapter);

        // Setup hospital spinner
        ArrayAdapter<String> hospitalAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, hospitals);
        hospitalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHospital.setAdapter(hospitalAdapter);
    }

    private void setupDateTime() {
        // Set default date (hari ini)
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
        textDate.setText(dateFormat.format(selectedCalendar.getTime()));

        // Set default time (slot terdekat)
        setNearestTimeSlot();
    }

    private void setNearestTimeSlot() {
        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY);
        int currentMinute = now.get(Calendar.MINUTE);

        String nearestTime = "08:00";
        for (String time : timeSlots) {
            String[] parts = time.split(":");
            int slotHour = Integer.parseInt(parts[0]);
            int slotMinute = Integer.parseInt(parts[1]);

            if (slotHour > currentHour || (slotHour == currentHour && slotMinute > currentMinute)) {
                nearestTime = time;
                break;
            }
        }

        textTime.setText(nearestTime);
    }

    private void setupClickListeners() {
        btnSubmit.setOnClickListener(v -> {
            Log.d(TAG, "Submit button clicked");
            if (validateForm()) {
                createQueue();
            }
        });

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickTime.setOnClickListener(v -> showTimePicker());

        // Text juga bisa diklik untuk date/time picker
        textDate.setOnClickListener(v -> showDatePicker());
        textTime.setOnClickListener(v -> showTimePicker());
    }

    private void showDatePicker() {
        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedCalendar.set(year, month, dayOfMonth);
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
                    textDate.setText(dateFormat.format(selectedCalendar.getTime()));
                },
                selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH)
        );

        // Set minimum date (hari ini)
        datePicker.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        // Set maximum date (3 bulan ke depan)
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.MONTH, 3);
        datePicker.getDatePicker().setMaxDate(maxDate.getTimeInMillis());

        datePicker.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedCalendar.set(Calendar.MINUTE, minute);

                    // Format waktu
                    String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                    textTime.setText(time);
                },
                selectedCalendar.get(Calendar.HOUR_OF_DAY),
                selectedCalendar.get(Calendar.MINUTE),
                true
        );

        timePicker.show();
    }

    private boolean validateForm() {
        // Validasi pilih dokter
        if (spinnerDoctor.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Silakan pilih dokter", Toast.LENGTH_SHORT).show();
            spinnerDoctor.requestFocus();
            return false;
        }

        // Validasi pilih rumah sakit
        if (spinnerHospital.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Silakan pilih rumah sakit", Toast.LENGTH_SHORT).show();
            spinnerHospital.requestFocus();
            return false;
        }

        // Validasi keluhan
        String symptoms = editSymptoms.getText().toString().trim();
        if (symptoms.isEmpty()) {
            Toast.makeText(this, "Silakan isi keluhan/gejala", Toast.LENGTH_SHORT).show();
            editSymptoms.requestFocus();
            return false;
        }

        if (symptoms.length() < 10) {
            Toast.makeText(this, "Deskripsikan keluhan minimal 10 karakter", Toast.LENGTH_SHORT).show();
            editSymptoms.requestFocus();
            return false;
        }

        return true;
    }

    private void createQueue() {
        Log.d(TAG, "=== CREATING NEW QUEUE ===");

        try {
            // Parse data dokter
            String doctorFull = spinnerDoctor.getSelectedItem().toString();
            String[] doctorParts = doctorFull.split(" - ");
            String doctorName = doctorParts[0];
            String specialization = doctorParts.length > 1 ? doctorParts[1] : "";

            // Parse data rumah sakit
            String hospitalFull = spinnerHospital.getSelectedItem().toString();
            String hospital = hospitalFull.split(" - ")[0];

            // Ambil data lainnya
            String date = textDate.getText().toString();
            String time = textTime.getText().toString();
            String symptoms = editSymptoms.getText().toString().trim();
            String notes = editNotes.getText().toString().trim();

            Log.d(TAG, "Data collected:");
            Log.d(TAG, "- Doctor: " + doctorName);
            Log.d(TAG, "- Specialization: " + specialization);
            Log.d(TAG, "- Hospital: " + hospital);
            Log.d(TAG, "- Date: " + date);
            Log.d(TAG, "- Time: " + time);
            Log.d(TAG, "- Symptoms length: " + symptoms.length());
            Log.d(TAG, "- Notes length: " + notes.length());

            // ⚠️ PERBAIKAN UTAMA: Gunakan QueueManager.generateQueueNumber()
            String queueNumber = QueueManager.generateQueueNumber(this);
            Log.d(TAG, "✅ Generated queue number from database: " + queueNumber);

            // Buat objek QueueItem dengan constructor yang benar
            QueueItem newQueue = new QueueItem();
            newQueue.setDoctorName(doctorName);
            newQueue.setSpecialization(specialization);
            newQueue.setHospital(hospital);
            newQueue.setDate(date);
            newQueue.setTime(time);
            newQueue.setQueueNumber(queueNumber);
            newQueue.setSymptoms(symptoms);
            newQueue.setNotes(notes);
            newQueue.setStatus("MENUNGGU");
            newQueue.setPaymentStatus("BELUM_BAYAR");

            Log.d(TAG, "📝 Queue item created: " + newQueue.toString());

            // SIMPAN KE DATABASE dengan verifikasi
            Log.d(TAG, "Saving to database...");

            // Simpan langsung ke database untuk memastikan
            QueueDbHelper dbHelper = new QueueDbHelper(this);
            long result = dbHelper.addQueue(newQueue);

            if (result > 0) {
                Log.d(TAG, "✅ DIRECT SAVE SUCCESS: ID = " + result);

                // Verifikasi langsung
                int count = dbHelper.getQueueCount();
                List<QueueItem> allQueues = dbHelper.getAllQueues();

                Log.d(TAG, "✅ VERIFICATION:");
                Log.d(TAG, "   - Total queues in DB: " + count);
                Log.d(TAG, "   - Loaded queues: " + allQueues.size());

                for (QueueItem q : allQueues) {
                    Log.d(TAG, "   - Queue: " + q.getQueueNumber() + " - " + q.getDoctorName());
                }

                // Juga simpan via QueueManager untuk konsistensi
                QueueManager.addQueue(this, newQueue);

            } else if (result == -1) {
                Log.e(TAG, "❌ DIRECT SAVE FAILED: Queue number already exists");
                Toast.makeText(this, "Nomor antrean sudah ada, coba lagi", Toast.LENGTH_SHORT).show();
                return;
            } else {
                Log.e(TAG, "❌ DIRECT SAVE FAILED: Unknown error");
                Toast.makeText(this, "Gagal menyimpan antrean", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tampilkan konfirmasi dengan nomor antrean
            showSuccessDialog(newQueue);

        } catch (Exception e) {
            Log.e(TAG, "❌ Error creating queue: " + e.getMessage(), e);
            Toast.makeText(this, "Terjadi kesalahan: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showSuccessDialog(QueueItem queue) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("✅ Antrean Berhasil Dibuat!");

        String message = "🎫 **Nomor Antrean:** " + queue.getQueueNumber() + "\n\n" +
                "👨‍⚕️ **Dokter:** " + queue.getDoctorName() + "\n" +
                "🏥 **Rumah Sakit:** " + queue.getHospital() + "\n" +
                "📅 **Tanggal:** " + queue.getDate() + "\n" +
                "🕒 **Waktu:** " + queue.getTime() + "\n\n" +
                "📊 **Status:** " + queue.getStatus() + "\n\n" +
                "💡 **Tips:** Silakan datang 15 menit sebelum waktu yang ditentukan.";

        builder.setMessage(message);
        builder.setPositiveButton("Lihat Antrean Saya", (dialog, which) -> {
            Log.d(TAG, "Success dialog - Lihat Antrean Saya clicked");
            setResult(RESULT_OK);
            finish();
        });

        builder.setNegativeButton("Buat Antrean Lagi", (dialog, which) -> {
            Log.d(TAG, "Success dialog - Buat Lagi clicked");
            resetForm();
        });

        builder.setNeutralButton("Simpan QR Code", (dialog, which) -> {
            Log.d(TAG, "Success dialog - Simpan QR clicked");
            Toast.makeText(this, "Fitur QR Code dalam pengembangan", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });

        builder.setCancelable(false);
        builder.show();
    }

    private void resetForm() {
        Log.d(TAG, "Resetting form");

        spinnerDoctor.setSelection(0);
        spinnerHospital.setSelection(0);
        editSymptoms.setText("");
        editNotes.setText("");

        selectedCalendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
        textDate.setText(dateFormat.format(selectedCalendar.getTime()));
        setNearestTimeSlot();

        spinnerDoctor.requestFocus();
        Toast.makeText(this, "Form telah direset", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        if (isFormFilled()) {
            showExitConfirmation();
        } else {
            super.onBackPressed();
        }
    }

    private boolean isFormFilled() {
        return spinnerDoctor.getSelectedItemPosition() > 0 ||
                spinnerHospital.getSelectedItemPosition() > 0 ||
                !editSymptoms.getText().toString().trim().isEmpty() ||
                !editNotes.getText().toString().trim().isEmpty();
    }

    private void showExitConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Konfirmasi Keluar");
        builder.setMessage("Form belum disimpan. Yakin ingin keluar?");

        builder.setPositiveButton("Ya, Keluar", (dialog, which) -> {
            Log.d(TAG, "Exit confirmation - Ya, Keluar clicked");
            setResult(RESULT_CANCELED);
            finish();
        });

        builder.setNegativeButton("Lanjutkan", null);
        builder.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "CreateQueueActivity destroyed");
    }
}