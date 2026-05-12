package com.example.nutritionmanager.ui.log;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.model.DailyLog;

import java.util.List;

/**
 * RecyclerView Adapter for log entries within a meal section.
 */
public class LogItemAdapter extends RecyclerView.Adapter<LogItemAdapter.LogViewHolder> {

    public interface OnDeleteListener {
        void onDelete(DailyLog log);
    }

    private List<DailyLog> logs;
    private final OnDeleteListener deleteListener;

    public LogItemAdapter(List<DailyLog> logs, OnDeleteListener deleteListener) {
        this.logs = logs;
        this.deleteListener = deleteListener;
    }

    public void updateData(List<DailyLog> newLogs) {
        this.logs = newLogs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_log_entry, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        DailyLog log = logs.get(position);
        holder.tvFoodName.setText(log.getFoodName());
        holder.tvPortion.setText(String.format("x%.1f %s", log.getPortion(), log.getFoodUnit()));
        holder.tvCalories.setText(String.format("%.0f kcal", log.getTotalCalories()));
        holder.tvMacros.setText(String.format("P:%.1fg  C:%.1fg  F:%.1fg",
                log.getTotalProtein(), log.getTotalCarbs(), log.getTotalFat()));

        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(log));
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName, tvPortion, tvCalories, tvMacros;
        ImageButton btnDelete;

        LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tv_log_food_name);
            tvPortion  = itemView.findViewById(R.id.tv_log_portion);
            tvCalories = itemView.findViewById(R.id.tv_log_calories);
            tvMacros   = itemView.findViewById(R.id.tv_log_macros);
            btnDelete  = itemView.findViewById(R.id.btn_log_delete);
        }
    }
}
