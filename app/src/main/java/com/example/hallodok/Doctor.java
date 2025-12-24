package com.example.hallodok;

import android.os.Parcel;
import android.os.Parcelable;

public class Doctor implements Parcelable {
    private String id;
    private String name;
    private String specialization;
    private String hospital;
    private float rating;
    private int experience;
    private String expertise;
    private boolean isAvailable;
    private String schedule;
    private String description;
    private int consultationFee;

    // Constructor
    public Doctor(String id, String name, String specialization, String hospital,
                  float rating, int experience, String expertise, boolean isAvailable,
                  String schedule, String description, int consultationFee) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.hospital = hospital;
        this.rating = rating;
        this.experience = experience;
        this.expertise = expertise;
        this.isAvailable = isAvailable;
        this.schedule = schedule;
        this.description = description;
        this.consultationFee = consultationFee;
    }

    // Parcelable implementation
    protected Doctor(Parcel in) {
        id = in.readString();
        name = in.readString();
        specialization = in.readString();
        hospital = in.readString();
        rating = in.readFloat();
        experience = in.readInt();
        expertise = in.readString();
        isAvailable = in.readByte() != 0;
        schedule = in.readString();
        description = in.readString();
        consultationFee = in.readInt();
    }

    public static final Creator<Doctor> CREATOR = new Creator<Doctor>() {
        @Override
        public Doctor createFromParcel(Parcel in) {
            return new Doctor(in);
        }

        @Override
        public Doctor[] newArray(int size) {
            return new Doctor[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
        dest.writeString(specialization);
        dest.writeString(hospital);
        dest.writeFloat(rating);
        dest.writeInt(experience);
        dest.writeString(expertise);
        dest.writeByte((byte) (isAvailable ? 1 : 0));
        dest.writeString(schedule);
        dest.writeString(description);
        dest.writeInt(consultationFee);
    }

    // Getters (add these if not already present)
    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public String getHospital() { return hospital; }
    public float getRating() { return rating; }
    public int getExperience() { return experience; }
    public String getExpertise() { return expertise; }
    public boolean isAvailable() { return isAvailable; }
    public String getSchedule() { return schedule; }
    public String getDescription() { return description; }
    public int getConsultationFee() { return consultationFee; }
}