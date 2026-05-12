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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Module 6: History Fragment.
 * Shows a custom Bar Chart of calorie intake over the last 7 days.
 * Data sourced from daily_log table via SQL aggregate query.
 */
public class HistoryFragment extends Fragment {

    private BarChartView barChart;
    private TextView tvChartTitle, tvAvgCalories, tvGoalLine;

    private DailyLogDao dailyLogDao;
    private UserProfileDao userProfileDao;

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

        barChart      = view.findViewById(R.id.bar_chart);
        tvChartTitle  = view.findViewById(R.id.tv_chart_title);
        tvAvgCalories = view.findViewById(R.id.tv_avg_calories);
        tvGoalLine    = view.findViewById(R.id.tv_goal_line);

        loadHistoryData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistoryData();
    }

    private void loadHistoryData() {
        // Get last 7 days summary from DB
        List<DaySummary> summaries = dailyLogDao.getCaloriesForLastNDays(7);

        // Data comes DESC from DB, reverse to show oldest -> newest
        Collections.reverse(summaries);

        // Build chart data
        List<Float> values = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        double totalCal = 0;

        for (DaySummary s : summaries) {
            values.add((float) s.getTotalCalories());
            labels.add(DateUtils.toShortDay(s.getDate()));
            totalCal += s.getTotalCalories();
        }

        // Get user's calorie goal
        UserProfile profile = userProfileDao.getUserProfile();
        float goalLine = (profile != null) ? (float) profile.getCalorieGoal() : 0f;

        // Set chart data
        barChart.setData(values, labels, goalLine);

        // Summary info
        double avg = summaries.isEmpty() ? 0 : totalCal / summaries.size();
        tvAvgCalories.setText(String.format("Trung bình 7 ngày: %.0f kcal/ngày", avg));

        if (profile != null) {
            tvGoalLine.setText(String.format("Mục tiêu: %.0f kcal (đường vàng)", profile.getCalorieGoal()));
        }

        tvChartTitle.setText("Lượng Calo 7 Ngày Gần Nhất");
    }
}
