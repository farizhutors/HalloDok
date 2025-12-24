package com.example.hallodok;

import java.util.ArrayList;
import java.util.List;

public class Hospital {
    private int id;
    private String name;
    private String address;
    private double rating;
    private int reviewCount;
    private String phone;
    private String description;
    private boolean is24Hours;
    private boolean hasEmergency;
    private int bedCount;
    private String imageName;
    private String type;
    private boolean acceptsBPJS;
    private List<String> facilities;
    private double distance; // dalam km
    private String openingHours;
    private String website;

    // Constructor utama
    public Hospital(int id, String name, String address, double rating, int reviewCount,
                    String phone, String description, boolean is24Hours, boolean hasEmergency,
                    int bedCount, String imageName) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.phone = phone;
        this.description = description;
        this.is24Hours = is24Hours;
        this.hasEmergency = hasEmergency;
        this.bedCount = bedCount;
        this.imageName = imageName;
        this.facilities = new ArrayList<>();
        this.acceptsBPJS = false;
        this.type = "private";
        this.distance = 0.0;
        this.openingHours = "08:00 - 22:00";
        this.website = "";
    }

    // Constructor dengan semua parameter
    public Hospital(int id, String name, String address, double rating, int reviewCount,
                    String phone, String description, boolean is24Hours, boolean hasEmergency,
                    int bedCount, String imageName, String type, boolean acceptsBPJS,
                    double distance, String openingHours, String website) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.phone = phone;
        this.description = description;
        this.is24Hours = is24Hours;
        this.hasEmergency = hasEmergency;
        this.bedCount = bedCount;
        this.imageName = imageName;
        this.type = type;
        this.acceptsBPJS = acceptsBPJS;
        this.facilities = new ArrayList<>();
        this.distance = distance;
        this.openingHours = openingHours;
        this.website = website;
    }

    // Constructor kosong
    public Hospital() {
        this.facilities = new ArrayList<>();
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public double getRating() { return rating; }
    public int getReviewCount() { return reviewCount; }
    public String getPhone() { return phone; }
    public String getDescription() { return description; }
    public boolean is24Hours() { return is24Hours; }
    public boolean hasEmergency() { return hasEmergency; }
    public int getBedCount() { return bedCount; }
    public String getImageName() { return imageName; }
    public String getType() { return type; }
    public boolean acceptsBPJS() { return acceptsBPJS; }
    public List<String> getFacilities() { return facilities; }
    public double getDistance() { return distance; }
    public String getOpeningHours() { return openingHours; }
    public String getWebsite() { return website; }

    // Format review count untuk display
    public String getFormattedReviewCount() {
        if (reviewCount >= 1000) {
            return String.format("(%.1fk)", reviewCount / 1000.0);
        }
        return String.format("(%d)", reviewCount);
    }

    // Format distance untuk display
    public String getFormattedDistance() {
        if (distance < 1) {
            return String.format("%.0f m", distance * 1000);
        }
        return String.format("%.1f km", distance);
    }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setRating(double rating) { this.rating = rating; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setDescription(String description) { this.description = description; }
    public void setIs24Hours(boolean is24Hours) { this.is24Hours = is24Hours; }
    public void setHasEmergency(boolean hasEmergency) { this.hasEmergency = hasEmergency; }
    public void setBedCount(int bedCount) { this.bedCount = bedCount; }
    public void setImageName(String imageName) { this.imageName = imageName; }
    public void setType(String type) { this.type = type; }
    public void setAcceptsBPJS(boolean acceptsBPJS) { this.acceptsBPJS = acceptsBPJS; }
    public void addFacility(String facility) {
        if (facilities == null) facilities = new ArrayList<>();
        facilities.add(facility);
    }
    public void setFacilities(List<String> facilities) { this.facilities = facilities; }
    public void setDistance(double distance) { this.distance = distance; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
    public void setWebsite(String website) { this.website = website; }
}