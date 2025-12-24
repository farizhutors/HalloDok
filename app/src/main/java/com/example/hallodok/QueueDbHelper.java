package com.example.hallodok;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class QueueDbHelper extends SQLiteOpenHelper {
    private static final String TAG = "QueueDbHelper";
    private static final String DATABASE_NAME = "hallodok.db";
    private static final int DATABASE_VERSION = 2; // Ubah ke versi 2

    // Nama table dan kolom
    public static final String TABLE_QUEUE = "queue";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_DOCTOR_NAME = "doctor_name";
    public static final String COLUMN_SPECIALIZATION = "specialization";
    public static final String COLUMN_HOSPITAL = "hospital";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_QUEUE_NUMBER = "queue_number";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_SYMPTOMS = "symptoms";
    public static final String COLUMN_NOTES = "notes";
    public static final String COLUMN_PAYMENT_STATUS = "payment_status";

    // SQL untuk create table
    private static final String CREATE_TABLE_QUEUE =
            "CREATE TABLE " + TABLE_QUEUE + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_DOCTOR_NAME + " TEXT NOT NULL, " +
                    COLUMN_SPECIALIZATION + " TEXT, " +
                    COLUMN_HOSPITAL + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_TIME + " TEXT, " +
                    COLUMN_QUEUE_NUMBER + " TEXT UNIQUE NOT NULL, " +
                    COLUMN_STATUS + " TEXT DEFAULT 'MENUNGGU', " +
                    COLUMN_SYMPTOMS + " TEXT, " +
                    COLUMN_NOTES + " TEXT, " +
                    COLUMN_PAYMENT_STATUS + " TEXT DEFAULT 'BELUM_BAYAR'" +
                    ");";

    public QueueDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        Log.d(TAG, "QueueDbHelper created with database: " + DATABASE_NAME);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Creating database table...");
        try {
            db.execSQL(CREATE_TABLE_QUEUE);
            Log.d(TAG, "Table created successfully: " + TABLE_QUEUE);
        } catch (Exception e) {
            Log.e(TAG, "Error creating table: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUEUE);
            onCreate(db);
        } catch (Exception e) {
            Log.e(TAG, "Error upgrading database: " + e.getMessage());
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        Log.d(TAG, "Database opened");
    }

    // ===== CRUD Operations =====

    // Add new queue
    public long addQueue(QueueItem queue) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();

            // Log untuk debugging
            Log.d(TAG, "Adding queue to database: " + queue.getQueueNumber());
            Log.d(TAG, "Doctor: " + queue.getDoctorName());
            Log.d(TAG, "Date: " + queue.getDate());

            ContentValues values = new ContentValues();
            values.put(COLUMN_DOCTOR_NAME, queue.getDoctorName());
            values.put(COLUMN_SPECIALIZATION, queue.getSpecialization());
            values.put(COLUMN_HOSPITAL, queue.getHospital());
            values.put(COLUMN_DATE, queue.getDate());
            values.put(COLUMN_TIME, queue.getTime());
            values.put(COLUMN_QUEUE_NUMBER, queue.getQueueNumber());
            values.put(COLUMN_STATUS, queue.getStatus());
            values.put(COLUMN_SYMPTOMS, queue.getSymptoms());
            values.put(COLUMN_NOTES, queue.getNotes());
            values.put(COLUMN_PAYMENT_STATUS, queue.getPaymentStatus());

            long id = db.insert(TABLE_QUEUE, null, values);

            if (id == -1) {
                Log.e(TAG, "❌ Failed to insert queue into database");
                // Coba update jika sudah ada
                int rowsUpdated = db.update(TABLE_QUEUE, values,
                        COLUMN_QUEUE_NUMBER + " = ?",
                        new String[]{queue.getQueueNumber()});
                if (rowsUpdated > 0) {
                    Log.d(TAG, "✅ Queue updated instead");
                    return 1;
                }
            } else {
                Log.d(TAG, "✅ Queue added successfully with ID: " + id);
            }

            return id;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in addQueue: " + e.getMessage());
            e.printStackTrace();
            return -1;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Get all queues
    public List<QueueItem> getAllQueues() {
        List<QueueItem> queueList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();

            // Cek apakah table ada
            Cursor tableCursor = db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='" + TABLE_QUEUE + "'",
                    null
            );
            boolean tableExists = tableCursor.getCount() > 0;
            tableCursor.close();

            if (!tableExists) {
                Log.e(TAG, "Table " + TABLE_QUEUE + " does not exist!");
                return queueList;
            }

            String query = "SELECT * FROM " + TABLE_QUEUE +
                    " ORDER BY " + COLUMN_DATE + " DESC, " + COLUMN_TIME + " DESC";

            Log.d(TAG, "Executing query: " + query);
            cursor = db.rawQuery(query, null);

            int count = cursor.getCount();
            Log.d(TAG, "Cursor count: " + count);

            if (cursor.moveToFirst()) {
                do {
                    QueueItem queue = new QueueItem();

                    // Gunakan getColumnIndex dengan fallback
                    int idIndex = cursor.getColumnIndex(COLUMN_ID);
                    int doctorNameIndex = cursor.getColumnIndex(COLUMN_DOCTOR_NAME);
                    int specializationIndex = cursor.getColumnIndex(COLUMN_SPECIALIZATION);
                    int hospitalIndex = cursor.getColumnIndex(COLUMN_HOSPITAL);
                    int dateIndex = cursor.getColumnIndex(COLUMN_DATE);
                    int timeIndex = cursor.getColumnIndex(COLUMN_TIME);
                    int queueNumberIndex = cursor.getColumnIndex(COLUMN_QUEUE_NUMBER);
                    int statusIndex = cursor.getColumnIndex(COLUMN_STATUS);
                    int symptomsIndex = cursor.getColumnIndex(COLUMN_SYMPTOMS);
                    int notesIndex = cursor.getColumnIndex(COLUMN_NOTES);
                    int paymentStatusIndex = cursor.getColumnIndex(COLUMN_PAYMENT_STATUS);

                    if (idIndex != -1) queue.setId(cursor.getString(idIndex));
                    if (doctorNameIndex != -1) queue.setDoctorName(cursor.getString(doctorNameIndex));
                    if (specializationIndex != -1) queue.setSpecialization(cursor.getString(specializationIndex));
                    if (hospitalIndex != -1) queue.setHospital(cursor.getString(hospitalIndex));
                    if (dateIndex != -1) queue.setDate(cursor.getString(dateIndex));
                    if (timeIndex != -1) queue.setTime(cursor.getString(timeIndex));
                    if (queueNumberIndex != -1) queue.setQueueNumber(cursor.getString(queueNumberIndex));
                    if (statusIndex != -1) queue.setStatus(cursor.getString(statusIndex));
                    if (symptomsIndex != -1) queue.setSymptoms(cursor.getString(symptomsIndex));
                    if (notesIndex != -1) queue.setNotes(cursor.getString(notesIndex));
                    if (paymentStatusIndex != -1) queue.setPaymentStatus(cursor.getString(paymentStatusIndex));

                    queueList.add(queue);

                    Log.d(TAG, "Loaded queue: " + queue.getQueueNumber() +
                            " - " + queue.getDoctorName());

                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getAllQueues: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }

        Log.d(TAG, "✅ Total queues loaded: " + queueList.size());
        return queueList;
    }

    // Update queue
    public int updateQueue(QueueItem queue) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(COLUMN_STATUS, queue.getStatus());
            values.put(COLUMN_NOTES, queue.getNotes());
            values.put(COLUMN_PAYMENT_STATUS, queue.getPaymentStatus());
            values.put(COLUMN_SYMPTOMS, queue.getSymptoms());

            int rowsAffected = db.update(TABLE_QUEUE, values,
                    COLUMN_QUEUE_NUMBER + " = ?",
                    new String[]{queue.getQueueNumber()});

            Log.d(TAG, "Rows affected in update: " + rowsAffected);
            return rowsAffected;

        } catch (Exception e) {
            Log.e(TAG, "❌ Error in updateQueue: " + e.getMessage());
            return 0;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Delete queue
    public void deleteQueue(String queueNumber) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            int rowsDeleted = db.delete(TABLE_QUEUE,
                    COLUMN_QUEUE_NUMBER + " = ?",
                    new String[]{queueNumber});
            Log.d(TAG, "Rows deleted: " + rowsDeleted);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in deleteQueue: " + e.getMessage());
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Generate queue number
    public String generateQueueNumber() {
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();

            // Cek apakah table ada
            Cursor tableCursor = db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='" + TABLE_QUEUE + "'",
                    null
            );
            boolean tableExists = tableCursor.getCount() > 0;
            tableCursor.close();

            if (!tableExists) {
                Log.d(TAG, "Table doesn't exist, returning A001");
                return "A001";
            }

            String query = "SELECT MAX(" + COLUMN_QUEUE_NUMBER + ") FROM " + TABLE_QUEUE;
            cursor = db.rawQuery(query, null);

            int maxNumber = 0;
            if (cursor.moveToFirst()) {
                String maxQueue = cursor.getString(0);
                Log.d(TAG, "Max queue number found: " + maxQueue);

                if (maxQueue != null && maxQueue.startsWith("A")) {
                    try {
                        maxNumber = Integer.parseInt(maxQueue.substring(1));
                        Log.d(TAG, "Parsed max number: " + maxNumber);
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "Error parsing queue number: " + e.getMessage());
                        maxNumber = 0;
                    }
                }
            }

            String newNumber = String.format("A%03d", maxNumber + 1);
            Log.d(TAG, "Generated new queue number: " + newNumber);
            return newNumber;

        } catch (Exception e) {
            Log.e(TAG, "❌ Error in generateQueueNumber: " + e.getMessage());
            // Fallback
            return "A001";
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // ===== Additional Methods =====

    // Get queue by queue number
    public QueueItem getQueueByNumber(String queueNumber) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        QueueItem queue = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_QUEUE, null,
                    COLUMN_QUEUE_NUMBER + " = ?",
                    new String[]{queueNumber},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                queue = new QueueItem();

                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                int doctorNameIndex = cursor.getColumnIndex(COLUMN_DOCTOR_NAME);
                int specializationIndex = cursor.getColumnIndex(COLUMN_SPECIALIZATION);
                int hospitalIndex = cursor.getColumnIndex(COLUMN_HOSPITAL);
                int dateIndex = cursor.getColumnIndex(COLUMN_DATE);
                int timeIndex = cursor.getColumnIndex(COLUMN_TIME);
                int queueNumberIndex = cursor.getColumnIndex(COLUMN_QUEUE_NUMBER);
                int statusIndex = cursor.getColumnIndex(COLUMN_STATUS);
                int symptomsIndex = cursor.getColumnIndex(COLUMN_SYMPTOMS);
                int notesIndex = cursor.getColumnIndex(COLUMN_NOTES);
                int paymentStatusIndex = cursor.getColumnIndex(COLUMN_PAYMENT_STATUS);

                if (idIndex != -1) queue.setId(cursor.getString(idIndex));
                if (doctorNameIndex != -1) queue.setDoctorName(cursor.getString(doctorNameIndex));
                if (specializationIndex != -1) queue.setSpecialization(cursor.getString(specializationIndex));
                if (hospitalIndex != -1) queue.setHospital(cursor.getString(hospitalIndex));
                if (dateIndex != -1) queue.setDate(cursor.getString(dateIndex));
                if (timeIndex != -1) queue.setTime(cursor.getString(timeIndex));
                if (queueNumberIndex != -1) queue.setQueueNumber(cursor.getString(queueNumberIndex));
                if (statusIndex != -1) queue.setStatus(cursor.getString(statusIndex));
                if (symptomsIndex != -1) queue.setSymptoms(cursor.getString(symptomsIndex));
                if (notesIndex != -1) queue.setNotes(cursor.getString(notesIndex));
                if (paymentStatusIndex != -1) queue.setPaymentStatus(cursor.getString(paymentStatusIndex));
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getQueueByNumber: " + e.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }

        return queue;
    }

    // Get queue count
    public int getQueueCount() {
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_QUEUE, null);

            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;

        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getQueueCount: " + e.getMessage());
            return 0;
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Delete all queues
    public void deleteAllQueues() {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            int rowsDeleted = db.delete(TABLE_QUEUE, null, null);
            Log.d(TAG, "Deleted all queues. Rows deleted: " + rowsDeleted);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in deleteAllQueues: " + e.getMessage());
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Check if queue number exists
    public boolean isQueueNumberExists(String queueNumber) {
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_QUEUE,
                    new String[]{COLUMN_QUEUE_NUMBER},
                    COLUMN_QUEUE_NUMBER + " = ?",
                    new String[]{queueNumber},
                    null, null, null);

            boolean exists = cursor != null && cursor.getCount() > 0;
            Log.d(TAG, "Queue number " + queueNumber + " exists: " + exists);
            return exists;

        } catch (Exception e) {
            Log.e(TAG, "❌ Error in isQueueNumberExists: " + e.getMessage());
            return false;
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Check database integrity
    public String checkDatabase() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        StringBuilder result = new StringBuilder();

        try {
            db = this.getReadableDatabase();

            // Check tables
            cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null);
            result.append("=== DATABASE CHECK ===\n");
            result.append("Tables found:\n");

            if (cursor.moveToFirst()) {
                do {
                    String tableName = cursor.getString(0);
                    result.append("- ").append(tableName).append("\n");
                } while (cursor.moveToNext());
            }
            cursor.close();

            // Check queue table structure
            result.append("\nQueue table columns:\n");
            cursor = db.rawQuery("PRAGMA table_info(" + TABLE_QUEUE + ")", null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String colName = cursor.getString(1);
                    String colType = cursor.getString(2);
                    result.append("- ").append(colName).append(" (").append(colType).append(")\n");
                } while (cursor.moveToNext());
            }

            // Check row count
            int count = getQueueCount();
            result.append("\nTotal rows in queue table: ").append(count);

            return result.toString();

        } catch (Exception e) {
            return "Database check failed: " + e.getMessage();
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }
}