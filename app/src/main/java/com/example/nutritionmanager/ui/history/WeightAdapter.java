package com.example.nutritionmanager.ui.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.nutritionmanager.R;
import com.example.nutritionmanager.model.WeightLog;
import com.example.nutritionmanager.util.DateUtils;
import java.util.List;

public class WeightAdapter extends RecyclerView.Adapter<WeightAdapter.WeightViewHolder> {

    public interface OnWeightDeleteListener {
        void onDelete(WeightLog log);
    }

    private List<WeightLog> logs;
    private final OnWeightDeleteListener deleteListener;

    public WeightAdapter(List<WeightLog> logs, OnWeightDeleteListener deleteListener) {
        this.logs = logs;
        this.deleteListener = deleteListener;
    }

    public void updateData(List<WeightLog> newLogs) {
        this.logs = newLogs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WeightViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_weight, parent, false);
        return new WeightViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WeightViewHolder holder, int position) {
        WeightLog log = logs.get(position);
        holder.tvDate.setText(DateUtils.toDisplayFormat(log.getDate()));
        holder.tvWeight.setText(String.format(java.util.Locale.US, "%.1f kg", log.getWeight()));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(log));
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class WeightViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvWeight;
        ImageButton btnDelete;

        WeightViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tv_weight_date);
            tvWeight = itemView.findViewById(R.id.tv_weight_val);
            btnDelete = itemView.findViewById(R.id.btn_delete_weight);
        }
    }
}
