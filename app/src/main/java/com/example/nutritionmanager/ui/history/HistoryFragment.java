package com.example.nutritionmanager.ui.history;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.database.DailyLogDao;
import com.example.nutritionmanager.database.DatabaseHelper;
import com.example.nutritionmanager.database.UserProfileDao;
import com.example.nutritionmanager.model.DaySummary;
import com.example.nutritionmanager.model.UserProfile;
import com.example.nutritionmanager.ui.custom.BarChartView;
import com.example.nutritionmanager.util.DateUtils;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryFragment extends Fragment {

    private BarChartView barChart;
    private TextView tvChartTitle, tvAvgCalories, tvGoalLine;

    private com.example.nutritionmanager.ui.custom.WeightLineChartView weightLineChart;
    private TextView tvAvgWeight;
    private RecyclerView rvWeightHistory;
    private WeightAdapter weightAdapter;

    private DailyLogDao dailyLogDao;
    private UserProfileDao userProfileDao;
    private com.example.nutritionmanager.database.WaterWeightDao waterWeightDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        dailyLogDao   = new DailyLogDao(dbHelper);
        userProfileDao = new UserProfileDao(dbHelper);
        waterWeightDao = new com.example.nutritionmanager.database.WaterWeightDao(dbHelper);

        barChart      = view.findViewById(R.id.bar_chart);
        tvChartTitle  = view.findViewById(R.id.tv_chart_title);
        tvAvgCalories = view.findViewById(R.id.tv_avg_calories);
        tvGoalLine    = view.findViewById(R.id.tv_goal_line);
        
        weightLineChart = view.findViewById(R.id.weight_line_chart);
        tvAvgWeight     = view.findViewById(R.id.tv_avg_weight);
        
        rvWeightHistory = view.findViewById(R.id.rv_weight_history);
        rvWeightHistory.setLayoutManager(new LinearLayoutManager(getContext()));

        loadHistoryData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistoryData();
    }

    private void loadHistoryData() {
        
        List<DaySummary> summaries = dailyLogDao.getCaloriesForLastNDays(7);
        Collections.reverse(summaries);

        List<Float> values = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        double totalCal = 0;

        for (DaySummary s : summaries) {
            values.add((float) s.getTotalCalories());
            labels.add(DateUtils.toShortDay(s.getDate()));
            totalCal += s.getTotalCalories();
        }

        UserProfile profile = userProfileDao.getUserProfile();
        float goalLine = (profile != null) ? (float) profile.getCalorieGoal() : 0f;

        barChart.setData(values, labels, goalLine);

        double avg = summaries.isEmpty() ? 0 : totalCal / summaries.size();
        tvAvgCalories.setText(String.format("Trung bình 7 ngày: %.0f kcal/ngày", avg));

        if (profile != null) {
            tvGoalLine.setText(String.format("Mục tiêu: %.0f kcal (đường vàng)", profile.getCalorieGoal()));
        }
        tvChartTitle.setText("Lượng Calo 7 Ngày Gần Nhất");

        List<DaySummary> weightSummaries = waterWeightDao.getWeightHistory(7);
        Collections.reverse(weightSummaries);

        List<Float> weights = new ArrayList<>();
        List<String> weightLabels = new ArrayList<>();
        double totalWeight = 0;

        for (DaySummary s : weightSummaries) {
            weights.add((float) s.getTotalCalories()); 
            weightLabels.add(DateUtils.toShortDay(s.getDate()));
            totalWeight += s.getTotalCalories();
        }

        weightLineChart.setData(weights, weightLabels);

        double avgWeight = weightSummaries.isEmpty() ? 0 : totalWeight / weightSummaries.size();
        if (avgWeight > 0) {
            tvAvgWeight.setText(String.format("Cân nặng trung bình: %.1f kg", avgWeight));
        } else {
            tvAvgWeight.setText("Chưa có dữ liệu cân nặng lịch sử");
        }

        List<com.example.nutritionmanager.model.WeightLog> weightLogs = waterWeightDao.getRecentWeightLogs(7);
        if (weightAdapter == null) {
            weightAdapter = new WeightAdapter(weightLogs, this::onWeightDeleteClick);
            rvWeightHistory.setAdapter(weightAdapter);
        } else {
            weightAdapter.updateData(weightLogs);
        }
    }

    private void onWeightDeleteClick(com.example.nutritionmanager.model.WeightLog log) {
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Xóa mốc cân nặng?")
                .setMessage("Bạn có chắc chắn muốn xóa mốc cân nặng \"" + log.getWeight() + " kg\" ngày " + DateUtils.toDisplayFormat(log.getDate()) + " không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    waterWeightDao.deleteWeight(log.getId());
                    loadHistoryData();
                    android.widget.Toast.makeText(getContext(), "Đã xóa mốc cân nặng!", android.widget.Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
