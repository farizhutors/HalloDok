package com.example.hallodok;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class QueueManager {
    private static final String TAG =  "QueueManagerSimple";
    private static final String PREF_NAME = "hallodok_queue_data";
    private static final String KEY_QUEUES = "saved_queues";
    private static final String KEY_COUNTER = "queue_counter";
    private static Gson gson = new Gson();

    // ===== LOAD SEMUA ANTREAN =====
    public static List<QueueItem> loadAllQueues(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String json = prefs.getString(KEY_QUEUES, "[]");

            Log.d(TAG, "Loading queues from SharedPreferences");
            Log.d(TAG, "JSON data: " + (json.length() > 100 ? json.substring(0, 100) + "..." : json));

            Type type = new TypeToken<List<QueueItem>>(){}.getType();
            List<QueueItem> queues = gson.fromJson(json, type);

            if (queues == null) {
                Log.d(TAG, "Gson returned null, returning empty list");
                return new ArrayList<>();
            }

            Log.d(TAG, "Successfully loaded " + queues.size() + " queues");

            // Urutkan: terbaru di atas (berdasarkan ID atau tanggal)
            Collections.sort(queues, new Comparator<QueueItem>() {
                @Override
                public int compare(QueueItem q1, QueueItem q2) {
                    // Coba urutkan berdasarkan ID (descending)
                    try {
                        int id1 = Integer.parseInt(q1.getId());
                        int id2 = Integer.parseInt(q2.getId());
                        return Integer.compare(id2, id1); // Terbaru pertama
                    } catch (Exception e) {
                        return 0;
                    }
                }
            });

            return queues;

        } catch (Exception e) {
            Log.e(TAG, "❌ Error loading queues: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ===== GENERATE NOMOR ANTREAN =====
    public static String generateQueueNumber(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            int counter = prefs.getInt(KEY_COUNTER, 0) + 1;

            String newNumber = String.format("A%03d", counter);
            Log.d(TAG, "✅ Generated queue number: " + newNumber);

            // Simpan counter baru
            prefs.edit().putInt(KEY_COUNTER, counter).apply();

            return newNumber;

        } catch (Exception e) {
            Log.e(TAG, "❌ Error generating queue number: " + e.getMessage());
            return "A001"; // Fallback
        }
    }

    // ===== TAMBAH ANTREAN BARU =====
    public static void addQueue(Context context, QueueItem newQueue) {
        try {
            Log.d(TAG, "=== ADDING NEW QUEUE ===");
            Log.d(TAG, "Queue number: " + newQueue.getQueueNumber());
            Log.d(TAG, "Doctor: " + newQueue.getDoctorName());
            Log.d(TAG, "Date: " + newQueue.getDate() + " " + newQueue.getTime());

            // Generate ID unik
            List<QueueItem> queues = loadAllQueues(context);
            int maxId = 0;
            for (QueueItem q : queues) {
                try {
                    int id = Integer.parseInt(q.getId());
                    if (id > maxId) maxId = id;
                } catch (Exception e) {
                    // Skip invalid ID
                }
            }
            newQueue.setId(String.valueOf(maxId + 1));

            // Tambah ke list
            queues.add(newQueue);

            // Simpan ke SharedPreferences
            saveAllQueues(context, queues);

            // Verifikasi
            List<QueueItem> verify = loadAllQueues(context);
            Log.d(TAG, "✅ AFTER SAVE - Total queues in DB: " + verify.size());
            Log.d(TAG, "✅ Queue added successfully!");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error adding queue: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ===== SIMPAN SEMUA ANTREAN =====
    private static void saveAllQueues(Context context, List<QueueItem> queues) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            String json = gson.toJson(queues);
            editor.putString(KEY_QUEUES, json);

            Log.d(TAG, "Saving " + queues.size() + " queues to SharedPreferences");
            Log.d(TAG, "JSON length: " + json.length() + " chars");

            boolean success = editor.commit(); // commit() untuk synchronous
            Log.d(TAG, "Save " + (success ? "successful" : "failed"));

        } catch (Exception e) {
            Log.e(TAG, "❌ Error saving queues: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ===== UPDATE ANTREAN =====
    public static void updateQueue(Context context, QueueItem updatedQueue) {
        try {
            Log.d(TAG, "Updating queue: " + updatedQueue.getQueueNumber());

            List<QueueItem> queues = loadAllQueues(context);
            boolean found = false;

            for (int i = 0; i < queues.size(); i++) {
                if (queues.get(i).getId().equals(updatedQueue.getId()) ||
                        queues.get(i).getQueueNumber().equals(updatedQueue.getQueueNumber())) {
                    queues.set(i, updatedQueue);
                    found = true;
                    Log.d(TAG, "✅ Queue updated successfully");
                    break;
                }
            }

            if (!found) {
                Log.e(TAG, "❌ Queue not found for update: " + updatedQueue.getQueueNumber());
            }

            saveAllQueues(context, queues);

        } catch (Exception e) {
            Log.e(TAG, "❌ Error updating queue: " + e.getMessage());
        }
    }

    // ===== HAPUS SEMUA DATA =====
    public static void clearAllQueues(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.commit();

            Log.d(TAG, "✅ All data cleared from SharedPreferences");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error clearing queues: " + e.getMessage());
        }
    }

    // ===== CEK STATISTIK =====
    public static int[] getQueueStatistics(Context context) {
        List<QueueItem> queues = loadAllQueues(context);
        int total = queues.size();
        int waiting = 0;
        int completed = 0;
        int cancelled = 0;

        for (QueueItem queue : queues) {
            String status = queue.getStatus();
            if (status == null) continue;

            switch (status) {
                case "MENUNGGU":
                case "DIPANGGIL":
                    waiting++;
                    break;
                case "SELESAI":
                    completed++;
                    break;
                case "BATAL":
                    cancelled++;
                    break;
            }
        }

        Log.d(TAG, String.format("📊 Stats: Total=%d, Waiting=%d, Completed=%d, Cancelled=%d",
                total, waiting, completed, cancelled));

        return new int[]{total, waiting, completed, cancelled};
    }

    // ===== GET DATABASE INFO =====
    public static String getDatabaseInfo(Context context) {
        List<QueueItem> queues = loadAllQueues(context);

        StringBuilder info = new StringBuilder();
        info.append("=== DATABASE INFO ===\n");
        info.append("Type: SharedPreferences\n");
        info.append("Preference: ").append(PREF_NAME).append("\n");
        info.append("Total queues: ").append(queues.size()).append("\n\n");

        if (!queues.isEmpty()) {
            info.append("Last 3 queues:\n");
            for (int i = 0; i < Math.min(3, queues.size()); i++) {
                QueueItem q = queues.get(i);
                info.append(i+1).append(". ").append(q.getQueueNumber())
                        .append(" - ").append(q.getDoctorName())
                        .append(" (").append(q.getDate()).append(")\n");
            }
        } else {
            info.append("⚠️ Database is empty!\n");
        }

        return info.toString();
    }
}