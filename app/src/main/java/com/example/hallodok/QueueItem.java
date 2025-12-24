package com.example.hallodok;

public class QueueItem {
    private String id;  // Tambah field id
    private String doctorName;
    private String specialization;
    private String hospital;
    private String date;
    private String time;
    private String queueNumber;
    private String status;
    private String paymentStatus;
    private String symptoms;
    private String notes;

    // Default constructor required for SQLite
    public QueueItem() {
        this.status = "MENUNGGU";
        this.paymentStatus = "BELUM_BAYAR";
    }

    // Constructor tanpa id (untuk create baru)
    public QueueItem(String doctorName, String specialization, String hospital,
                     String date, String time, String queueNumber) {
        this.doctorName = doctorName;
        this.specialization = specialization;
        this.hospital = hospital;
        this.date = date;
        this.time = time;
        this.queueNumber = queueNumber;
        this.status = "MENUNGGU";
        this.paymentStatus = "BELUM_BAYAR";
    }

    // Getters and Setters
    public String getId() {
        return id != null ? id : "";
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDoctorName() {
        return doctorName != null ? doctorName : "";
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getSpecialization() {
        return specialization != null ? specialization : "";
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getHospital() {
        return hospital != null ? hospital : "";
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getDate() {
        return date != null ? date : "";
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time != null ? time : "";
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getQueueNumber() {
        return queueNumber != null ? queueNumber : "";
    }

    public void setQueueNumber(String queueNumber) {
        this.queueNumber = queueNumber;
    }

    public String getStatus() {
        return status != null ? status : "MENUNGGU";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus != null ? paymentStatus : "BELUM_BAYAR";
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getSymptoms() {
        return symptoms != null ? symptoms : "";
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getNotes() {
        return notes != null ? notes : "";
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "QueueItem{" +
                "id='" + id + '\'' +
                ", queueNumber='" + queueNumber + '\'' +
                ", doctorName='" + doctorName + '\'' +
                ", date='" + date + '\'' +
                ", time='" + time + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}