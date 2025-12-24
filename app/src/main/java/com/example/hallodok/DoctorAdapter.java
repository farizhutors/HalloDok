package com.example.hallodok;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    private List<Doctor> doctorList;
    private OnDoctorClickListener listener;

    public interface OnDoctorClickListener {
        void onDetailClick(Doctor doctor);
        void onDoctorClick(Doctor doctor);
    }

    public DoctorAdapter(List<Doctor> doctorList, OnDoctorClickListener listener) {
        this.doctorList = doctorList != null ? doctorList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<Doctor> newList) {
        this.doctorList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_doctor, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        if (doctorList == null || position >= doctorList.size()) return;

        Doctor doctor = doctorList.get(position);
        if (doctor == null) return;

        try {
            // Nama dokter
            holder.tvDoctorName.setText(doctor.getName());

            // Spesialisasi
            String specialization = doctor.getSpecialization();
            holder.tvSpecialization.setText(specialization);

            // Bidang keahlian spesifik
            if (doctor.getExpertise() != null && !doctor.getExpertise().isEmpty()) {
                holder.tvExpertise.setText(doctor.getExpertise());
                holder.tvExpertise.setVisibility(View.VISIBLE);
            } else {
                holder.tvExpertise.setVisibility(View.GONE);
            }

            // Lokasi rumah sakit
            holder.tvHospital.setText(doctor.getHospital());

            // Rating bintang (selalu 5 bintang penuh)
            holder.tvStars.setText("★★★★★");

            // Rating angka dengan koma (format Indonesia)
            String ratingText = String.format(Locale.getDefault(), "%.1f", doctor.getRating())
                    .replace(".", ",");
            holder.tvRating.setText(ratingText);

            // Pengalaman - "15 tahun" (huruf kecil)
            holder.tvExperience.setText(doctor.getExperience() + " tahun");

            // Status online
            if (doctor.isAvailable()) {
                holder.tvStatusBadge.setText("●");
                try {
                    holder.tvStatusBadge.setTextColor(holder.itemView.getContext()
                            .getResources().getColor(android.R.color.holo_green_dark));
                } catch (Exception e) {
                    holder.tvStatusBadge.setTextColor(0xFF4CAF50); // Green color
                }
            } else {
                holder.tvStatusBadge.setText("●");
                try {
                    holder.tvStatusBadge.setTextColor(holder.itemView.getContext()
                            .getResources().getColor(android.R.color.darker_gray));
                } catch (Exception e) {
                    holder.tvStatusBadge.setTextColor(0xFF757575); // Gray color
                }
            }

            // Avatar inisial
            String initials = "DR";
            if (doctor.getName() != null) {
                String[] nameParts = doctor.getName().split(" ");
                if (nameParts.length >= 2 && nameParts[1].length() > 0) {
                    // Ambil huruf pertama dari nama belakang
                    String lastName = nameParts[1].substring(0, 1);
                    initials = lastName.toUpperCase();
                } else if (nameParts.length >= 1 && nameParts[0].length() > 0) {
                    // Ambil dari nama depan jika ada
                    String firstName = nameParts[0].substring(0, 1);
                    initials = firstName.toUpperCase();
                }
            }
            holder.tvDoctorAvatar.setText(initials);

            // Tombol LIHAT
            holder.btnDetail.setOnClickListener(v -> {
                if (listener != null && doctor != null) {
                    listener.onDetailClick(doctor);
                }
            });

            // Klik seluruh card (opsional - bisa diaktifkan jika ingin)
            holder.itemView.setOnClickListener(v -> {
                if (listener != null && doctor != null) {
                    listener.onDoctorClick(doctor);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return doctorList != null ? doctorList.size() : 0;
    }

    // Method untuk filter/search
    public void filterList(List<Doctor> filteredList) {
        this.doctorList = filteredList;
        notifyDataSetChanged();
    }

    // Clear data jika perlu
    public void clearData() {
        if (doctorList != null) {
            doctorList.clear();
        }
        notifyDataSetChanged();
    }

    // Get item at position untuk detail
    public Doctor getItem(int position) {
        if (position >= 0 && position < getItemCount()) {
            return doctorList.get(position);
        }
        return null;
    }

    static class DoctorViewHolder extends RecyclerView.ViewHolder {
        TextView tvDoctorAvatar, tvDoctorName, tvSpecialization, tvExpertise, tvHospital;
        TextView tvStars, tvRating, tvExperience, tvStatusBadge;
        Button btnDetail;

        DoctorViewHolder(@NonNull View itemView) {
            super(itemView);

            // Pastikan ID ini sesuai dengan item_doctor.xml
            tvDoctorAvatar = itemView.findViewById(R.id.tv_doctor_avatar);
            tvDoctorName = itemView.findViewById(R.id.tv_doctor_name);
            tvSpecialization = itemView.findViewById(R.id.tv_specialization);
            tvExpertise = itemView.findViewById(R.id.tv_expertise);
            tvHospital = itemView.findViewById(R.id.tv_hospital);
            tvStars = itemView.findViewById(R.id.tv_stars);
            tvRating = itemView.findViewById(R.id.tv_rating);
            tvExperience = itemView.findViewById(R.id.tv_experience);
            tvStatusBadge = itemView.findViewById(R.id.tv_status_badge);
            btnDetail = itemView.findViewById(R.id.btn_detail);
        }
    }
}