package com.example.hallodok;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class QueueAdapter extends RecyclerView.Adapter<QueueAdapter.ViewHolder> {

    private List<QueueItem> queueList;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onCancelClick(int position);
        void onDetailClick(int position);
    }

    public QueueAdapter(List<QueueItem> queueList, Context context) {
        this.queueList = queueList;
        this.context = context;

        if (context instanceof OnItemClickListener) {
            this.listener = (OnItemClickListener) context;
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_queue, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QueueItem item = queueList.get(position);

        holder.textQueueNumber.setText(item.getQueueNumber());
        holder.textDoctorName.setText(item.getDoctorName());
        holder.textSpecialization.setText(item.getSpecialization());
        holder.textHospital.setText(item.getHospital());
        holder.textDate.setText(item.getDate());
        holder.textTime.setText(item.getTime());
        holder.textStatus.setText(item.getStatus());

        // Set warna status
        setStatusColor(holder, item.getStatus());

        // Set button visibility berdasarkan status
        setButtonVisibility(holder, item.getStatus());

        // Set click listeners
        holder.btnDetail.setOnClickListener(v -> {
            if (listener != null && holder.getAdapterPosition() != RecyclerView.NO_POSITION) {
                listener.onDetailClick(holder.getAdapterPosition());
            }
        });

        holder.btnCancel.setOnClickListener(v -> {
            if (listener != null && holder.getAdapterPosition() != RecyclerView.NO_POSITION) {
                listener.onCancelClick(holder.getAdapterPosition());
            }
        });

        // Click pada seluruh item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null && holder.getAdapterPosition() != RecyclerView.NO_POSITION) {
                listener.onItemClick(holder.getAdapterPosition());
            }
        });
    }

    private void setStatusColor(ViewHolder holder, String status) {
        int color;
        switch (status) {
            case "MENUNGGU":
                color = context.getResources().getColor(android.R.color.holo_orange_dark);
                break;
            case "DIPANGGIL":
                color = context.getResources().getColor(android.R.color.holo_green_dark);
                break;
            case "SELESAI":
                color = context.getResources().getColor(android.R.color.darker_gray);
                break;
            case "BATAL":
                color = context.getResources().getColor(android.R.color.holo_red_dark);
                break;
            default:
                color = context.getResources().getColor(android.R.color.darker_gray);
        }
        holder.textStatus.setTextColor(color);
    }

    private void setButtonVisibility(ViewHolder holder, String status) {
        if (status.equals("MENUNGGU")) {
            holder.btnCancel.setVisibility(View.VISIBLE);
            holder.btnCancel.setText("Batalkan");
            holder.btnCancel.setBackgroundColor(context.getResources().getColor(android.R.color.holo_red_dark));
        } else if (status.equals("BATAL")) {
            holder.btnCancel.setVisibility(View.VISIBLE);
            holder.btnCancel.setText("Dibatalkan");
            holder.btnCancel.setBackgroundColor(context.getResources().getColor(android.R.color.darker_gray));
            holder.btnCancel.setEnabled(false);
        } else {
            holder.btnCancel.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return queueList.size();
    }

    public void updateData(List<QueueItem> newList) {
        queueList.clear();
        queueList.addAll(newList);
        notifyDataSetChanged();
    }

    public void updateItem(int position, QueueItem item) {
        if (position >= 0 && position < queueList.size()) {
            queueList.set(position, item);
            notifyItemChanged(position);
        }
    }

    public QueueItem getItem(int position) {
        if (position >= 0 && position < queueList.size()) {
            return queueList.get(position);
        }
        return null;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textQueueNumber, textDoctorName, textSpecialization,
                textHospital, textDate, textTime, textStatus;
        Button btnDetail, btnCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textQueueNumber = itemView.findViewById(R.id.textQueueNumber);
            textDoctorName = itemView.findViewById(R.id.textDoctorName);
            textSpecialization = itemView.findViewById(R.id.textSpecialization);
            textHospital = itemView.findViewById(R.id.textHospital);
            textDate = itemView.findViewById(R.id.textDate);
            textTime = itemView.findViewById(R.id.textTime);
            textStatus = itemView.findViewById(R.id.textStatus);
            btnDetail = itemView.findViewById(R.id.btnDetail);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}