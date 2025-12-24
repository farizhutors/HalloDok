package com.example.hallodok;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;  // TAMBAHKAN INI
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class QueueActivity extends AppCompatActivity implements QueueAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private QueueAdapter adapter;
    private List<QueueItem> queueList = new ArrayList<>();
    private TextView textEmptyQueue;
    private TextView textTotal, textWaiting, textCompleted;
    private Button btnNewQueue;

    // Debug
    private static final String TAG = "QueueActivity";

    // Activity Result Launcher
    private ActivityResultLauncher<Intent> createQueueLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                Log.d(TAG, "CreateQueueActivity returned: " + result.getResultCode());

                if (result.getResultCode() == RESULT_OK) {
                    Log.d(TAG, "New queue created successfully!");
                    Toast.makeText(this, "✅ Antrean baru berhasil dibuat!", Toast.LENGTH_SHORT).show();

                    // Refresh data dengan force reload
                    refreshDataWithDelay();

                } else if (result.getResultCode() == RESULT_CANCELED) {
                    Log.d(TAG, "Queue creation cancelled");
                    Toast.makeText(this, "Pembuatan antrean dibatalkan", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_queue);

        Log.d(TAG, "=== QueueActivity Created ===");

        // Initialize database
        initDatabase();

        initViews();
        setupRecyclerView();
        loadDataFromDatabase();
        updateStats();
    }

    private void initDatabase() {
        try {
            QueueDbHelper dbHelper = new QueueDbHelper(this);
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Log.d(TAG, "✅ Database initialized at: " + db.getPath());
            db.close();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error initializing database: " + e.getMessage());
        }
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewQueue);
        textEmptyQueue = findViewById(R.id.textEmptyQueue);

        textTotal = findViewById(R.id.textTotal);
        textWaiting = findViewById(R.id.textWaiting);
        textCompleted = findViewById(R.id.textCompleted);

        btnNewQueue = findViewById(R.id.btnNewQueue);
        btnNewQueue.setOnClickListener(v -> {
            Log.d(TAG, "Create Queue button clicked");
            openCreateQueueActivity();
        });

        // Refresh button
        Button btnRefresh = findViewById(R.id.btnRefresh);
        if (btnRefresh != null) {
            btnRefresh.setOnClickListener(v -> {
                Log.d(TAG, "Manual refresh triggered");
                forceRefreshData();
            });
        }

        // Setup debug menu dengan long press pada recycler view
        recyclerView.setOnLongClickListener(v -> {
            showDebugMenu();
            return true;
        });

        // Long press pada empty text untuk debug
        textEmptyQueue.setOnLongClickListener(v -> {
            showDebugMenu();
            return true;
        });
    }

    private void refreshDataWithDelay() {
        // Refresh setelah delay kecil untuk memastikan data tersimpan
        recyclerView.postDelayed(() -> {
            Log.d(TAG, "Refreshing data after create queue...");
            forceRefreshData();
        }, 300);
    }

    private void forceRefreshData() {
        // Clear cache dan load ulang
        queueList.clear();
        if (adapter != null) {
            adapter.updateData(queueList);
        }
        loadDataFromDatabase();
        Toast.makeText(this, "🔄 Data diperbarui", Toast.LENGTH_SHORT).show();
    }

    private void openCreateQueueActivity() {
        Log.d(TAG, "Opening CreateQueueActivity");

        // Log database status sebelum buka
        List<QueueItem> before = QueueManager.loadAllQueues(this);
        Log.d(TAG, "Before creating new queue: " + before.size() + " queues in database");

        Intent intent = new Intent(QueueActivity.this, CreateQueueActivity.class);
        createQueueLauncher.launch(intent);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new QueueAdapter(queueList, this);
        recyclerView.setAdapter(adapter);

        Log.d(TAG, "RecyclerView setup complete");
    }

    private void loadDataFromDatabase() {
        Log.d(TAG, "=== LOADING DATA FROM DATABASE ===");

        queueList.clear();

        // METHOD 1: Load dari QueueManager
        List<QueueItem> loadedQueues = QueueManager.loadAllQueues(this);
        Log.d(TAG, "QueueManager returned: " + (loadedQueues != null ? loadedQueues.size() : "null") + " queues");

        // METHOD 2: Load langsung dari database untuk verifikasi
        try {
            QueueDbHelper dbHelper = new QueueDbHelper(this);
            List<QueueItem> directQueues = dbHelper.getAllQueues();
            Log.d(TAG, "Direct DB load: " + directQueues.size() + " queues");

            if (directQueues.size() != loadedQueues.size()) {
                Log.w(TAG, "⚠️ Mismatch: QueueManager=" + loadedQueues.size() + ", DirectDB=" + directQueues.size());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in direct DB load: " + e.getMessage());
        }

        if (loadedQueues != null && !loadedQueues.isEmpty()) {
            queueList.addAll(loadedQueues);
            Log.d(TAG, "✅ Added " + loadedQueues.size() + " queues to UI list");

            // Log detail setiap antrean
            for (int i = 0; i < Math.min(loadedQueues.size(), 5); i++) {
                QueueItem item = loadedQueues.get(i);
                Log.d(TAG, "Queue " + (i+1) + ": " + item.getQueueNumber() +
                        " - " + item.getDoctorName() +
                        " - " + item.getDate() + " " + item.getTime());
            }

        } else {
            Log.d(TAG, "⚠️ Database is empty");
            // Tampilkan pesan khusus
            textEmptyQueue.setText("📭 Tidak ada antrean\n\nTekan tombol '+' untuk membuat antrean baru\n\n(Long press untuk debug)");
        }

        // Update adapter
        if (adapter != null) {
            adapter.updateData(queueList);
            Log.d(TAG, "Adapter updated with " + queueList.size() + " items");
        }

        updateEmptyView();
        updateStats();

        Log.d(TAG, "=== LOADING COMPLETE ===");
        Log.d(TAG, "UI showing " + queueList.size() + " queues");

        // Tampilkan toast jika kosong
        if (queueList.isEmpty()) {
            Toast.makeText(this, "Tidak ada antrean. Buat antrean baru!", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateEmptyView() {
        boolean isEmpty = queueList.isEmpty();

        Log.d(TAG, "updateEmptyView: isEmpty = " + isEmpty);

        if (isEmpty) {
            textEmptyQueue.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            textEmptyQueue.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        return sdf.format(new Date());
    }

    private void updateStats() {
        if (textTotal == null || textWaiting == null || textCompleted == null) return;

        int total = queueList.size();
        int waiting = 0;
        int completed = 0;

        for (QueueItem item : queueList) {
            String status = item.getStatus();
            if (status == null) continue;

            if (status.equals("MENUNGGU") || status.equals("DIPANGGIL")) {
                waiting++;
            } else if (status.equals("SELESAI")) {
                completed++;
            }
        }

        textTotal.setText(String.valueOf(total));
        textWaiting.setText(String.valueOf(waiting));
        textCompleted.setText(String.valueOf(completed));

        Log.d(TAG, "Stats updated: Total=" + total + ", Waiting=" + waiting + ", Completed=" + completed);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Refreshing data");
        loadDataFromDatabase();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart: Refreshing data");
        loadDataFromDatabase();
    }

    // ===== IMPLEMENTASI INTERFACE QUEUEADAPTER =====

    @Override
    public void onItemClick(int position) {
        Log.d(TAG, "Item clicked at position: " + position);

        if (position >= 0 && position < queueList.size()) {
            QueueItem item = queueList.get(position);
            showQueueOptionsDialog(item, position);
        }
    }

    @Override
    public void onCancelClick(int position) {
        Log.d(TAG, "Cancel clicked at position: " + position);

        if (position >= 0 && position < queueList.size()) {
            QueueItem item = queueList.get(position);
            showCancelConfirmationDialog(item, position);
        }
    }

    @Override
    public void onDetailClick(int position) {
        Log.d(TAG, "Detail clicked at position: " + position);

        if (position >= 0 && position < queueList.size()) {
            QueueItem item = queueList.get(position);
            showDetailDialog(item);
        }
    }

    private void showQueueOptionsDialog(QueueItem item, int position) {
        String[] options = {"📋 Lihat Detail", "📝 Edit Catatan", "✏️ Ubah Status", "❌ Batalkan Antrean"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Antrean " + item.getQueueNumber());
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // Detail
                    showDetailDialog(item);
                    break;
                case 1: // Edit Catatan
                    showEditNotesDialog(item);
                    break;
                case 2: // Ubah Status
                    showStatusDialog(item);
                    break;
                case 3: // Batalkan
                    showCancelConfirmationDialog(item, position);
                    break;
            }
        });

        builder.setNegativeButton("Tutup", null);
        builder.show();
    }

    private void showCancelConfirmationDialog(QueueItem item, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Konfirmasi Pembatalan");
        builder.setMessage("Yakin batalkan antrean " + item.getQueueNumber() + "?\n\n" +
                "Dokter: " + item.getDoctorName() + "\n" +
                "Tanggal: " + item.getDate() + " " + item.getTime());

        builder.setPositiveButton("Ya, Batalkan", (dialog, which) -> {
            item.setStatus("BATAL");
            updateQueueInDatabase(item);
            loadDataFromDatabase();
            Toast.makeText(this, "✅ Antrean dibatalkan", Toast.LENGTH_SHORT).show();

            Log.d(TAG, "Queue cancelled: " + item.getQueueNumber());
        });

        builder.setNegativeButton("Tidak", null);
        builder.show();
    }

    public void updateQueueInDatabase(QueueItem item) {
        Log.d(TAG, "Updating queue in database: " + item.getQueueNumber());
        QueueManager.updateQueue(this, item);
    }

    private void showDetailDialog(QueueItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("📋 Detail Antrean " + item.getQueueNumber());

        StringBuilder message = new StringBuilder();
        message.append("👨‍⚕️ **Dokter:** ").append(item.getDoctorName()).append("\n");
        message.append("🎯 **Spesialis:** ").append(item.getSpecialization()).append("\n");
        message.append("🏥 **Rumah Sakit:** ").append(item.getHospital()).append("\n");
        message.append("📅 **Tanggal:** ").append(item.getDate()).append("\n");
        message.append("🕒 **Waktu:** ").append(item.getTime()).append("\n");
        message.append("📊 **Status:** ").append(item.getStatus()).append("\n");
        message.append("💳 **Pembayaran:** ").append(item.getPaymentStatus()).append("\n");

        if (item.getSymptoms() != null && !item.getSymptoms().isEmpty()) {
            message.append("\n🤒 **Keluhan:**\n").append(item.getSymptoms()).append("\n");
        }

        if (item.getNotes() != null && !item.getNotes().isEmpty()) {
            message.append("\n📝 **Catatan:**\n").append(item.getNotes());
        }

        builder.setMessage(message.toString());
        builder.setPositiveButton("Tutup", (dialog, which) -> dialog.dismiss());

        // Tombol aksi tambahan
        if (item.getStatus() != null && item.getStatus().equals("MENUNGGU")) {
            builder.setNeutralButton("Ubah Status", (dialog, which) -> {
                showStatusDialog(item);
            });
        }

        builder.show();
    }

    private void showStatusDialog(QueueItem item) {
        String[] statusOptions = {"MENUNGGU", "DIPANGGIL", "SELESAI", "BATAL"};
        String[] statusIcons = {"⏳", "🔔", "✅", "❌"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ubah Status Antrean");

        // Buat array dengan icon
        String[] optionsWithIcons = new String[statusOptions.length];
        for (int i = 0; i < statusOptions.length; i++) {
            optionsWithIcons[i] = statusIcons[i] + " " + statusOptions[i];
        }

        builder.setItems(optionsWithIcons, (dialog, which) -> {
            String newStatus = statusOptions[which];
            item.setStatus(newStatus);
            updateQueueInDatabase(item);
            loadDataFromDatabase();

            String statusMessage = getStatusMessage(newStatus);
            Toast.makeText(this, "Status diubah: " + newStatus + "\n" + statusMessage,
                    Toast.LENGTH_LONG).show();
        });
        builder.show();
    }

    private String getStatusMessage(String status) {
        switch (status) {
            case "DIPANGGIL": return "⚠️ Silakan menuju ruang dokter";
            case "SELESAI": return "✅ Konsultasi telah selesai";
            case "BATAL": return "❌ Antrean telah dibatalkan";
            default: return "⏳ Antrean dalam antrian";
        }
    }

    private void showEditNotesDialog(QueueItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Catatan");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Masukkan catatan tambahan...");
        input.setMinLines(3);
        input.setMaxLines(5);

        if (item.getNotes() != null) {
            input.setText(item.getNotes());
        }

        // Set padding
        int padding = getResources().getDimensionPixelSize(android.R.dimen.app_icon_size) / 2;
        input.setPadding(padding, padding, padding, padding);

        builder.setView(input);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String notes = input.getText().toString();
            item.setNotes(notes);
            updateQueueInDatabase(item);
            loadDataFromDatabase();
            Toast.makeText(this, "📝 Catatan disimpan", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    // ===== DEBUG MENU =====
    private void showDebugMenu() {
        String[] debugOptions = {
                "🔍 Cek Database Status",
                "🔧 Database Integrity Check",
                "🧪 Test Database Langsung",
                "🧪 Tambah Data Sample (2)",
                "🗑️ Hapus Semua Data",
                "🔄 Force Refresh",
                "📋 Log Database"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("🔧 Menu Developer");
        builder.setItems(debugOptions, (dialog, which) -> {
            switch (which) {
                case 0: // Cek status
                    checkDatabaseStatus();
                    break;
                case 1: // Integrity check
                    checkDatabaseIntegrity();
                    break;
                case 2: // Test database langsung
                    testDatabaseDirectly();
                    break;
                case 3: // Tambah sample 2
                    addSampleData(2);
                    break;
                case 4: // Hapus semua
                    showClearDataConfirmation();
                    break;
                case 5: // Force refresh
                    forceRefreshData();
                    break;
                case 6: // Log database
                    logDatabaseContents();
                    break;
            }
        });
        builder.setNegativeButton("Tutup", null);
        builder.show();
    }

    private void checkDatabaseStatus() {
        try {
            QueueDbHelper dbHelper = new QueueDbHelper(this);
            String dbInfo = dbHelper.checkDatabase();

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("🔍 Database Status (SQLite)");
            builder.setMessage(dbInfo);
            builder.setPositiveButton("OK", null);
            builder.setNegativeButton("Refresh", (dialog, which) -> checkDatabaseStatus());
            builder.show();

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void checkDatabaseIntegrity() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        try {
            QueueDbHelper dbHelper = new QueueDbHelper(this);

            // Check 1: Database file exists
            String dbPath = getDatabasePath("hallodok.db").getPath();
            boolean dbExists = new java.io.File(dbPath).exists();

            // Check 2: Table exists
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='queue'",
                    null
            );
            boolean tableExists = false;
            if (cursor != null) {
                tableExists = cursor.getCount() > 0;
                cursor.close();  // PERBAIKAN: gunakan close() bukan .close
            }

            // Check 3: Row count
            int rowCount = dbHelper.getQueueCount();

            // Check 4: Try to insert test data
            QueueItem testItem = new QueueItem();
            testItem.setDoctorName("Dr. Test");
            testItem.setQueueNumber("TEST001");
            testItem.setDate("01 Jan 2024");
            testItem.setTime("10:00");

            long insertResult = dbHelper.addQueue(testItem);
            boolean canInsert = insertResult > 0;

            // Delete test data
            if (canInsert) {
                dbHelper.deleteQueue("TEST001");
            }

            StringBuilder result = new StringBuilder();
            result.append("=== DATABASE INTEGRITY CHECK ===\n\n");
            result.append("✅ Database file exists: ").append(dbExists).append("\n");
            result.append("✅ Table 'queue' exists: ").append(tableExists).append("\n");
            result.append("✅ Total rows in queue: ").append(rowCount).append("\n");
            result.append("✅ Can insert data: ").append(canInsert).append("\n");
            result.append("✅ Database path: ").append(dbPath).append("\n\n");

            result.append("=== CURRENT DATA ===\n");
            List<QueueItem> queues = dbHelper.getAllQueues();
            result.append("Total loaded: ").append(queues.size()).append("\n");

            if (!queues.isEmpty()) {
                for (int i = 0; i < Math.min(3, queues.size()); i++) {
                    QueueItem q = queues.get(i);
                    result.append(i+1).append(". ").append(q.getQueueNumber())
                            .append(" - ").append(q.getDoctorName()).append("\n");
                }
            }

            builder.setTitle("🔧 Database Integrity");
            builder.setMessage(result.toString());

        } catch (Exception e) {
            builder.setTitle("❌ Database Error");
            builder.setMessage("Error: " + e.getMessage());
        }

        builder.setPositiveButton("OK", null);
        builder.setNegativeButton("Recreate DB", (dialog, which) -> {
            recreateDatabase();
        });
        builder.show();
    }

    private void recreateDatabase() {
        try {
            QueueDbHelper dbHelper = new QueueDbHelper(this);
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            dbHelper.onUpgrade(db, 1, 2);
            db.close();

            Toast.makeText(this, "✅ Database recreated", Toast.LENGTH_SHORT).show();
            forceRefreshData();

        } catch (Exception e) {
            Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void testDatabaseDirectly() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("🧪 Test Database Langsung");

        try {
            QueueDbHelper dbHelper = new QueueDbHelper(this);

            // Test 1: Get count
            int count = dbHelper.getQueueCount();

            // Test 2: Get all queues
            List<QueueItem> queues = dbHelper.getAllQueues();

            // Test 3: Try to add test queue
            QueueItem testQueue = new QueueItem();
            testQueue.setDoctorName("Dr. Test Database");
            testQueue.setSpecialization("Spesialis Test");
            testQueue.setHospital("RS Test");
            testQueue.setDate("08 Des 2024");
            testQueue.setTime("10:00");
            testQueue.setQueueNumber("TEST999");
            testQueue.setSymptoms("Test gejala");
            testQueue.setNotes("Test catatan");
            testQueue.setStatus("MENUNGGU");
            testQueue.setPaymentStatus("BELUM_BAYAR");

            long insertResult = dbHelper.addQueue(testQueue);

            StringBuilder result = new StringBuilder();
            result.append("=== DIRECT DATABASE TEST ===\n\n");
            result.append("✅ Database created: YES\n");
            result.append("✅ Queue count before: ").append(count).append("\n");
            result.append("✅ Queues in DB: ").append(queues.size()).append("\n");
            result.append("✅ Insert test result: ").append(insertResult > 0 ? "SUCCESS" : "FAILED").append("\n\n");

            // Get updated count
            int newCount = dbHelper.getQueueCount();
            result.append("✅ Queue count after: ").append(newCount).append("\n");

            // Delete test data
            if (insertResult > 0) {
                dbHelper.deleteQueue("TEST999");
                result.append("✅ Test data cleaned up\n");
            }

            if (queues.size() > 0) {
                result.append("\n=== EXISTING QUEUES ===\n");
                for (int i = 0; i < Math.min(3, queues.size()); i++) {
                    QueueItem q = queues.get(i);
                    result.append(i+1).append(". ").append(q.getQueueNumber())
                            .append(" - ").append(q.getDoctorName())
                            .append(" (").append(q.getDate()).append(")\n");
                }
            } else {
                result.append("\n⚠️ No queues found in database!\n");
            }

            builder.setMessage(result.toString());

        } catch (Exception e) {
            builder.setMessage("❌ Database test failed:\n" + e.getMessage());
        }

        builder.setPositiveButton("OK", (dialog, which) -> {
            loadDataFromDatabase();
        });

        builder.setNegativeButton("Close", null);
        builder.show();
    }

    private void addSampleData(int count) {
        Log.d(TAG, "Adding " + count + " sample data");

        List<QueueItem> samples = new ArrayList<>();
        String[] doctors = {
                "Dr. Brandon Benediktus, Sp.A",
                "Dr. M. Farizh Anugrah, Sp.PD",
                "Dr. Sarah Wijaya, Sp.OG",
                "Dr. Aditya Pratama, Sp.KK",
                "Dr. Rina Santoso, Sp.M"
        };

        String[] specializations = {
                "Dokter Spesialis Anak",
                "Dokter Spesialis Penyakit Dalam",
                "Dokter Spesialis Kandungan",
                "Dokter Spesialis Kulit",
                "Dokter Spesialis Mata"
        };

        String[] hospitals = {
                "RS Harapan Kita",
                "RS Cipto Mangunkusumo",
                "RS Ibu dan Anak Bunda",
                "RS Premier Bintaro",
                "RS Mitra Keluarga"
        };

        String[] dates = {
                getCurrentDate(),
                "15 Des 2023",
                "20 Des 2023",
                "25 Des 2023",
                "30 Des 2023"
        };

        String[] times = {"09:00", "10:30", "13:00", "14:30", "16:00"};

        for (int i = 0; i < count; i++) {
            QueueItem sample = new QueueItem();
            sample.setDoctorName(doctors[i % doctors.length]);
            sample.setSpecialization(specializations[i % specializations.length]);
            sample.setHospital(hospitals[i % hospitals.length]);
            sample.setDate(dates[i % dates.length]);
            sample.setTime(times[i % times.length]);
            sample.setQueueNumber("SMP" + String.format("%03d", i + 101));

            if (i % 3 == 0) {
                sample.setStatus("MENUNGGU");
                sample.setPaymentStatus("BELUM_BAYAR");
            } else if (i % 3 == 1) {
                sample.setStatus("SELESAI");
                sample.setPaymentStatus("LUNAS");
            } else {
                sample.setStatus("DIPANGGIL");
                sample.setPaymentStatus("BAYAR_SEPARUH");
            }

            sample.setSymptoms("Keluhan sample " + (i + 1) + ": demam dan batuk");
            sample.setNotes("Catatan sample untuk pasien " + (i + 1));

            samples.add(sample);
        }

        // Simpan ke database
        QueueDbHelper dbHelper = new QueueDbHelper(this);
        for (QueueItem sample : samples) {
            long result = dbHelper.addQueue(sample);
            Log.d(TAG, "Sample saved: " + sample.getQueueNumber() + " - result: " + result);
        }

        loadDataFromDatabase();
        Toast.makeText(this, "✅ " + count + " data sample ditambahkan", Toast.LENGTH_SHORT).show();
    }

    private void showClearDataConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("⚠️ Hapus Semua Data");
        builder.setMessage("Apakah Anda yakin ingin menghapus SEMUA data antrean?\n\n" +
                "Tindakan ini tidak dapat dibatalkan!");

        builder.setPositiveButton("Ya, Hapus Semua", (dialog, which) -> {
            QueueManager.clearAllQueues(this);
            loadDataFromDatabase();
            Toast.makeText(this, "🗑️ Semua data telah dihapus", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    private void logDatabaseContents() {
        try {
            QueueDbHelper dbHelper = new QueueDbHelper(this);
            List<QueueItem> queues = dbHelper.getAllQueues();

            Log.d(TAG, "=== DATABASE CONTENTS ===");
            Log.d(TAG, "Total queues: " + queues.size());

            for (int i = 0; i < queues.size(); i++) {
                QueueItem q = queues.get(i);
                Log.d(TAG, "[" + (i + 1) + "] " + q.getQueueNumber() +
                        " | " + q.getDoctorName() +
                        " | " + q.getDate() + " " + q.getTime() +
                        " | " + q.getStatus());
            }

            Log.d(TAG, "=== END DATABASE CONTENTS ===");

            Toast.makeText(this, "✅ Database log berhasil. Cek Logcat dengan filter 'QueueActivity'",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}