package com.example.nutritionmanager.ui.log;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.database.DailyLogDao;
import com.example.nutritionmanager.database.DatabaseHelper;
import com.example.nutritionmanager.model.DailyLog;
import com.example.nutritionmanager.ui.food.FoodSearchActivity;
import com.example.nutritionmanager.util.DateUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class LogFragment extends Fragment {

    public static final String EXTRA_DATE      = "extra_date";
    public static final String EXTRA_MEAL_TYPE = "extra_meal_type";

    private TextView tvCurrentDate;
    private ImageButton btnPrevDay, btnNextDay;
    private Button btnPickDate;

    private RecyclerView rvBreakfast, rvLunch, rvDinner, rvSnack;
    private Button btnAddBreakfast, btnAddLunch, btnAddDinner, btnAddSnack;
    private TextView tvBreakfastCal, tvLunchCal, tvDinnerCal, tvSnackCal;
    private TextView tvBreakfastEmpty, tvLunchEmpty, tvDinnerEmpty, tvSnackEmpty;
    private TextView tvTotalCal;

    private DailyLogDao dailyLogDao;
    private Calendar currentDate;

    private LogItemAdapter breakfastAdapter, lunchAdapter, dinnerAdapter, snackAdapter;

    private static final String MEAL_BREAKFAST = "Sáng";
    private static final String MEAL_LUNCH      = "Trưa";
    private static final String MEAL_DINNER     = "Tối";
    private static final String MEAL_SNACK      = "Snack";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_log, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        dailyLogDao = new DailyLogDao(dbHelper);
        currentDate = Calendar.getInstance();

        initViews(view);
        setupAdapters();
        setupDateNavigation();
        setupAddButtons();
        refreshLog();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshLog(); 
    }

    private void initViews(View view) {
        tvCurrentDate    = view.findViewById(R.id.tv_current_date);
        btnPrevDay       = view.findViewById(R.id.btn_prev_day);
        btnNextDay       = view.findViewById(R.id.btn_next_day);
        btnPickDate      = view.findViewById(R.id.btn_pick_date);

        rvBreakfast      = view.findViewById(R.id.rv_breakfast);
        rvLunch          = view.findViewById(R.id.rv_lunch);
        rvDinner         = view.findViewById(R.id.rv_dinner);
        rvSnack          = view.findViewById(R.id.rv_snack);

        btnAddBreakfast  = view.findViewById(R.id.btn_add_breakfast);
        btnAddLunch      = view.findViewById(R.id.btn_add_lunch);
        btnAddDinner     = view.findViewById(R.id.btn_add_dinner);
        btnAddSnack      = view.findViewById(R.id.btn_add_snack);

        tvBreakfastCal   = view.findViewById(R.id.tv_breakfast_cal);
        tvLunchCal       = view.findViewById(R.id.tv_lunch_cal);
        tvDinnerCal      = view.findViewById(R.id.tv_dinner_cal);
        tvSnackCal       = view.findViewById(R.id.tv_snack_cal);
        tvTotalCal       = view.findViewById(R.id.tv_total_cal);

        tvBreakfastEmpty = view.findViewById(R.id.tv_breakfast_empty);
        tvLunchEmpty     = view.findViewById(R.id.tv_lunch_empty);
        tvDinnerEmpty    = view.findViewById(R.id.tv_dinner_empty);
        tvSnackEmpty     = view.findViewById(R.id.tv_snack_empty);
    }

    private void setupAdapters() {
        breakfastAdapter = new LogItemAdapter(new ArrayList<>(), this::onDeleteLog);
        lunchAdapter     = new LogItemAdapter(new ArrayList<>(), this::onDeleteLog);
        dinnerAdapter    = new LogItemAdapter(new ArrayList<>(), this::onDeleteLog);
        snackAdapter     = new LogItemAdapter(new ArrayList<>(), this::onDeleteLog);

        rvBreakfast.setLayoutManager(new LinearLayoutManager(getContext()));
        rvLunch.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDinner.setLayoutManager(new LinearLayoutManager(getContext()));
        rvSnack.setLayoutManager(new LinearLayoutManager(getContext()));

        rvBreakfast.setAdapter(breakfastAdapter);
        rvLunch.setAdapter(lunchAdapter);
        rvDinner.setAdapter(dinnerAdapter);
        rvSnack.setAdapter(snackAdapter);
    }

    private void setupDateNavigation() {
        btnPrevDay.setOnClickListener(v -> {
            currentDate.add(Calendar.DAY_OF_YEAR, -1);
            refreshLog();
        });

        btnNextDay.setOnClickListener(v -> {
            currentDate.add(Calendar.DAY_OF_YEAR, 1);
            refreshLog();
        });

        btnPickDate.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dateView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_date_picker, null);
        DatePicker datePicker = dateView.findViewById(R.id.date_picker);

        datePicker.init(
                currentDate.get(Calendar.YEAR),
                currentDate.get(Calendar.MONTH),
                currentDate.get(Calendar.DAY_OF_MONTH),
                null
        );

        builder.setView(dateView)
               .setTitle("Chọn ngày")
               .setPositiveButton("Chọn", (dialog, which) -> {
                   currentDate.set(datePicker.getYear(), datePicker.getMonth(), datePicker.getDayOfMonth());
                   refreshLog();
               })
               .setNegativeButton("Hủy", null)
               .show();
    }

    private void setupAddButtons() {
        btnAddBreakfast.setOnClickListener(v -> openFoodSearch(MEAL_BREAKFAST));
        btnAddLunch.setOnClickListener(v -> openFoodSearch(MEAL_LUNCH));
        btnAddDinner.setOnClickListener(v -> openFoodSearch(MEAL_DINNER));
        btnAddSnack.setOnClickListener(v -> openFoodSearch(MEAL_SNACK));
    }

    private void openFoodSearch(String mealType) {
        Intent intent = new Intent(getActivity(), FoodSearchActivity.class);
        intent.putExtra(EXTRA_DATE, getCurrentDateString());
        intent.putExtra(EXTRA_MEAL_TYPE, mealType);
        startActivity(intent);
    }

    private void refreshLog() {
        String dateStr = getCurrentDateString();
        tvCurrentDate.setText(DateUtils.toDisplayFormat(dateStr));

        List<DailyLog> allLogs = dailyLogDao.getLogsForDate(dateStr);

        List<DailyLog> breakfast = filterByMeal(allLogs, MEAL_BREAKFAST);
        List<DailyLog> lunch     = filterByMeal(allLogs, MEAL_LUNCH);
        List<DailyLog> dinner    = filterByMeal(allLogs, MEAL_DINNER);
        List<DailyLog> snack     = filterByMeal(allLogs, MEAL_SNACK);

        breakfastAdapter.updateData(breakfast);
        lunchAdapter.updateData(lunch);
        dinnerAdapter.updateData(dinner);
        snackAdapter.updateData(snack);

        updateMealSectionVisibility(rvBreakfast, tvBreakfastEmpty, breakfast);
        updateMealSectionVisibility(rvLunch, tvLunchEmpty, lunch);
        updateMealSectionVisibility(rvDinner, tvDinnerEmpty, dinner);
        updateMealSectionVisibility(rvSnack, tvSnackEmpty, snack);

        tvBreakfastCal.setText(String.format("%.0f kcal", sumCalories(breakfast)));
        tvLunchCal.setText(String.format("%.0f kcal", sumCalories(lunch)));
        tvDinnerCal.setText(String.format("%.0f kcal", sumCalories(dinner)));
        tvSnackCal.setText(String.format("%.0f kcal", sumCalories(snack)));

        double totalCal = sumCalories(allLogs);
        tvTotalCal.setText(String.format("Tổng: %.0f kcal", totalCal));
    }

    private void updateMealSectionVisibility(RecyclerView rv, TextView emptyTv, List<DailyLog> logs) {
        if (logs.isEmpty()) {
            rv.setVisibility(View.GONE);
            emptyTv.setVisibility(View.VISIBLE);
        } else {
            rv.setVisibility(View.VISIBLE);
            emptyTv.setVisibility(View.GONE);
        }
    }

    private void onDeleteLog(DailyLog log) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xóa món ăn?")
                .setMessage("Bạn có muốn xóa \"" + log.getFoodName() + "\" khỏi nhật ký không?")
                .setPositiveButton("Xóa", (d, w) -> {
                    dailyLogDao.deleteLog(log.getId());
                    Toast.makeText(getContext(), "Đã xóa!", Toast.LENGTH_SHORT).show();
                    refreshLog();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private List<DailyLog> filterByMeal(List<DailyLog> logs, String mealType) {
        List<DailyLog> result = new ArrayList<>();
        for (DailyLog log : logs) {
            if (mealType.equals(log.getMealType())) {
                result.add(log);
            }
        }
        return result;
    }

    private double sumCalories(List<DailyLog> logs) {
        double sum = 0;
        for (DailyLog log : logs) sum += log.getTotalCalories();
        return sum;
    }

    private String getCurrentDateString() {
        SimpleDateFormat sdf = new SimpleDateFormat(DateUtils.DATE_FORMAT, Locale.getDefault());
        return sdf.format(currentDate.getTime());
    }
}
