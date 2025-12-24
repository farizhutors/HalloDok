package com.example.hallodok;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HospitalAdapter extends RecyclerView.Adapter<HospitalAdapter.ViewHolder> implements Filterable {

    private List<Hospital> hospitalList;
    private List<Hospital> hospitalListFull;
    private OnItemClickListener listener;
    private OnButtonClickListener buttonClickListener;

    public interface OnItemClickListener {
        void onItemClick(Hospital hospital);
    }

    public interface OnButtonClickListener {
        void onViewDetailClick(Hospital hospital);
        void onCallClick(Hospital hospital);
        // void onDirectionsClick(Hospital hospital); // HAPUS JIKA TIDAK ADA
    }

    public void setOnButtonClickListener(OnButtonClickListener listener) {
        this.buttonClickListener = listener;
    }

    // Constructor dengan listener
    public HospitalAdapter(List<Hospital> hospitalList, OnItemClickListener listener) {
        this.hospitalList = hospitalList;
        this.hospitalListFull = new ArrayList<>(hospitalList);
        this.listener = listener;
    }

    // Constructor tanpa listener
    public HospitalAdapter(List<Hospital> hospitalList) {
        this.hospitalList = hospitalList;
        this.hospitalListFull = new ArrayList<>(hospitalList);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hospital, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Hospital hospital = hospitalList.get(position);

        // Set data dengan null safety
        holder.hospitalName.setText(hospital.getName() != null ? hospital.getName() : "");
        holder.hospitalAddress.setText(hospital.getAddress() != null ? hospital.getAddress() : "");
        holder.hospitalRating.setText(String.format("%.1f", hospital.getRating()));

        // Format review count
        if (hospital.getReviewCount() >= 1000) {
            holder.hospitalReviews.setText(String.format("(%.1fk)", hospital.getReviewCount() / 1000.0));
        } else {
            holder.hospitalReviews.setText(String.format("(%d)", hospital.getReviewCount()));
        }

        // Set deskripsi jika ada
        if (holder.hospitalDescription != null && hospital.getDescription() != null) {
            holder.hospitalDescription.setText(hospital.getDescription());
            holder.hospitalDescription.setVisibility(View.VISIBLE);
        } else if (holder.hospitalDescription != null) {
            holder.hospitalDescription.setVisibility(View.GONE);
        }

        // Set status 24 jam dengan container
        if (hospital.is24Hours()) {
            holder.badge24HoursContainer.setVisibility(View.VISIBLE);
            holder.hospital24Hours.setText("24 Jam");
        } else {
            holder.badge24HoursContainer.setVisibility(View.GONE);
        }

        // Set status emergency dengan container
        if (hospital.hasEmergency()) {
            holder.badgeEmergencyContainer.setVisibility(View.VISIBLE);
            holder.hospitalEmergency.setText("Emergency");
        } else {
            holder.badgeEmergencyContainer.setVisibility(View.GONE);
        }

        // Set bed count dengan format
        holder.hospitalBeds.setText(hospital.getBedCount() + " Tempat Tidur");

        // Set click listener untuk seluruh item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(hospital);
            }
        });

        // Set click listener untuk tombol Lihat Detail
        holder.btnViewDetail.setOnClickListener(v -> {
            if (buttonClickListener != null) {
                buttonClickListener.onViewDetailClick(hospital);
            }
        });

        // Set click listener untuk tombol Telepon
        holder.btnCall.setOnClickListener(v -> {
            if (buttonClickListener != null) {
                buttonClickListener.onCallClick(hospital);
            }
        });

        // HAPUS BAGIAN INI - TIDAK ADA hospital_distance di layout
        // if (holder.hospitalDistance != null && hospital.getDistance() > 0) {
        //     holder.hospitalDistance.setVisibility(View.VISIBLE);
        //     if (hospital.getDistance() < 1) {
        //         holder.hospitalDistance.setText(String.format("%.0f m", hospital.getDistance() * 1000));
        //     } else {
        //         holder.hospitalDistance.setText(String.format("%.1f km", hospital.getDistance()));
        //     }
        // }
    }

    @Override
    public int getItemCount() {
        return hospitalList != null ? hospitalList.size() : 0;
    }

    @Override
    public Filter getFilter() {
        return hospitalFilter;
    }

    private Filter hospitalFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Hospital> filteredList = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(hospitalListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();

                for (Hospital hospital : hospitalListFull) {
                    String name = hospital.getName() != null ? hospital.getName().toLowerCase() : "";
                    String address = hospital.getAddress() != null ? hospital.getAddress().toLowerCase() : "";
                    String description = hospital.getDescription() != null ? hospital.getDescription().toLowerCase() : "";
                    String type = hospital.getType() != null ? hospital.getType().toLowerCase() : "";

                    if (name.contains(filterPattern) ||
                            address.contains(filterPattern) ||
                            description.contains(filterPattern) ||
                            type.contains(filterPattern)) {
                        filteredList.add(hospital);
                    }
                }
            }

            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            if (results.values != null) {
                hospitalList.clear();
                hospitalList.addAll((List<Hospital>) results.values);
                notifyDataSetChanged();
            }
        }
    };

    // Method untuk update filtered list
    public void updateFilteredList(List<Hospital> filteredList) {
        if (filteredList != null) {
            hospitalList.clear();
            hospitalList.addAll(filteredList);
            notifyDataSetChanged();
        }
    }

    // Method untuk set listener jika menggunakan constructor tanpa listener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    // Method untuk update data
    public void updateData(List<Hospital> newHospitalList) {
        hospitalList.clear();
        hospitalList.addAll(newHospitalList);
        hospitalListFull.clear();
        hospitalListFull.addAll(newHospitalList);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView hospitalName;
        TextView hospitalAddress;
        TextView hospitalRating;
        TextView hospitalReviews;
        TextView hospitalDescription;
        View badge24HoursContainer;
        TextView hospital24Hours;
        View badgeEmergencyContainer;
        TextView hospitalEmergency;
        TextView hospitalBeds;
        // HAPUS: TextView hospitalDistance; // TIDAK ADA DI LAYOUT
        ImageView hospitalImage;
        Button btnViewDetail;
        Button btnCall;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            hospitalName = itemView.findViewById(R.id.hospital_name);
            hospitalAddress = itemView.findViewById(R.id.hospital_address);
            hospitalRating = itemView.findViewById(R.id.hospital_rating);
            hospitalReviews = itemView.findViewById(R.id.hospital_reviews);

            // Cari deskripsi (jika ada di layout)
            hospitalDescription = itemView.findViewById(R.id.hospital_description);

            // Gunakan container untuk badge
            badge24HoursContainer = itemView.findViewById(R.id.badge_24hours_container);
            hospital24Hours = itemView.findViewById(R.id.hospital_24hours);

            badgeEmergencyContainer = itemView.findViewById(R.id.badge_emergency_container);
            hospitalEmergency = itemView.findViewById(R.id.hospital_emergency);

            hospitalBeds = itemView.findViewById(R.id.hospital_beds);

            // HAPUS BARIS INI - TIDAK ADA hospital_distance di layout
            // hospitalDistance = itemView.findViewById(R.id.hospital_distance);

            hospitalImage = itemView.findViewById(R.id.hospital_image);
            btnViewDetail = itemView.findViewById(R.id.btn_view_detail);
            btnCall = itemView.findViewById(R.id.btn_call);
        }
    }
}