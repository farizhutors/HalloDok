package com.example.hallodok.models;

import java.io.Serializable;

public class Doctor implements Serializable {
    private String name;
    private String specialization;
    private String availability;
    private String rating;
    private String reviewCount;
    private String reviewText;
    private String reviewerName;
    private String status;
    private String consultationPrice;
    private String originalPrice;
    private String discount;
    private String hospitalName;
    private String distance;
    private String nextAvailable;
    private String popularity;
    private String imageUrl;
    private boolean isFavorite;

    // ============ CONSTRUCTORS ============

    // Constructor 1: Untuk chat dokter (6 parameter)
    public Doctor(String name, String specialization, String rating,
                  String status, String consultationPrice, String originalPrice) {
        this.name = name;
        this.specialization = specialization;
        this.rating = rating;
        this.status = status;
        this.consultationPrice = consultationPrice;
        this.originalPrice = originalPrice;
        this.availability = "Dokter tersedia 24/7";
        this.isFavorite = false;
        this.hospitalName = null;
        this.distance = null;
        this.nextAvailable = null;
        this.popularity = null;
    }

    // Constructor 2: Untuk janji RS (TAMBAHKAN PARAMETER KE-7 untuk bedakan)
    public Doctor(String name, String specialization, String hospitalName,
                  String distance, String nextAvailable, String popularity,
                  String status) {  // Tambah parameter ke-7
        this.name = name;
        this.specialization = specialization;
        this.hospitalName = hospitalName;
        this.distance = distance;
        this.nextAvailable = nextAvailable;
        this.popularity = popularity;
        this.status = status;  // Parameter baru
        this.isFavorite = false;
        this.rating = null;
        this.consultationPrice = null;
        this.originalPrice = null;
        this.availability = null;
    }

    // Constructor 3: Lengkap (15 parameter)
    public Doctor(String name, String specialization, String availability,
                  String rating, String reviewCount, String reviewText,
                  String reviewerName, String status, String consultationPrice,
                  String originalPrice, String hospitalName, String distance,
                  String nextAvailable, String popularity, String imageUrl) {
        this.name = name;
        this.specialization = specialization;
        this.availability = availability;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.reviewText = reviewText;
        this.reviewerName = reviewerName;
        this.status = status;
        this.consultationPrice = consultationPrice;
        this.originalPrice = originalPrice;
        this.hospitalName = hospitalName;
        this.distance = distance;
        this.nextAvailable = nextAvailable;
        this.popularity = popularity;
        this.imageUrl = imageUrl;
        this.isFavorite = false;

        // Hitung discount jika ada
        if (originalPrice != null && consultationPrice != null &&
                !originalPrice.equals(consultationPrice)) {
            try {
                double original = Double.parseDouble(originalPrice.replaceAll("[^\\d]", ""));
                double current = Double.parseDouble(consultationPrice.replaceAll("[^\\d]", ""));
                double discountPercent = ((original - current) / original) * 100;
                this.discount = String.format("%.0f%%", discountPercent);
            } catch (NumberFormatException e) {
                this.discount = null;
            }
        }
    }

    // ============ GETTERS ============
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public String getAvailability() { return availability; }
    public String getRating() { return rating; }
    public String getReviewCount() { return reviewCount; }
    public String getReviewText() { return reviewText; }
    public String getReviewerName() { return reviewerName; }
    public String getStatus() { return status; }
    public String getConsultationPrice() { return consultationPrice; }
    public String getOriginalPrice() { return originalPrice; }
    public String getDiscount() { return discount; }
    public String getHospitalName() { return hospitalName; }
    public String getDistance() { return distance; }
    public String getNextAvailable() { return nextAvailable; }
    public String getPopularity() { return popularity; }
    public String getImageUrl() { return imageUrl; }
    public boolean isFavorite() { return isFavorite; }

    // ============ SETTERS ============
    public void setName(String name) { this.name = name; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setAvailability(String availability) { this.availability = availability; }
    public void setRating(String rating) { this.rating = rating; }
    public void setReviewCount(String reviewCount) { this.reviewCount = reviewCount; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }
    public void setStatus(String status) { this.status = status; }
    public void setConsultationPrice(String consultationPrice) { this.consultationPrice = consultationPrice; }
    public void setOriginalPrice(String originalPrice) { this.originalPrice = originalPrice; }
    public void setDiscount(String discount) { this.discount = discount; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public void setDistance(String distance) { this.distance = distance; }
    public void setNextAvailable(String nextAvailable) { this.nextAvailable = nextAvailable; }
    public void setPopularity(String popularity) { this.popularity = popularity; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    // ============ HELPER METHODS ============
    public String getRatingDisplay() {
        if (rating != null && reviewCount != null) {
            return rating + "% Puas (" + reviewCount + ")";
        } else if (rating != null) {
            return rating + "% Puas";
        }
        return "No Rating";
    }

    public String getPriceDisplay() {
        if (originalPrice != null && consultationPrice != null &&
                !originalPrice.equals(consultationPrice)) {
            return consultationPrice + " " + originalPrice;
        }
        return consultationPrice != null ? consultationPrice : "Gratis";
    }

    public boolean hasDiscount() {
        return discount != null && !discount.isEmpty();
    }

    public boolean isOnline() {
        return "Online".equalsIgnoreCase(status) || "Available".equalsIgnoreCase(status);
    }
}