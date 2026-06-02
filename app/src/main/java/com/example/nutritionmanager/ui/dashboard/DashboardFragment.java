package com.example.nutritionmanager.ui.dashboard;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.database.DatabaseHelper;
import com.example.nutritionmanager.database.DailyLogDao;
import com.example.nutritionmanager.database.UserProfileDao;
import com.example.nutritionmanager.database.WaterWeightDao;
import com.example.nutritionmanager.model.DaySummary;
import com.example.nutritionmanager.model.UserProfile;
import com.example.nutritionmanager.ui.custom.CircularProgressBar;
import com.example.nutritionmanager.util.DateUtils;
import com.example.nutritionmanager.util.NutritionCalculator;

public class DashboardFragment extends Fragment {

    private CircularProgressBar circularProgressBar;
    private TextView tvCaloriesConsumed, tvCaloriesGoal, tvCaloriesRemaining;

    private ProgressBar pbProtein, pbCarbs, pbFat;
    private TextView tvProteinVal, tvCarbsVal, tvFatVal;
    private TextView tvProteinGoal, tvCarbsGoal, tvFatGoal;

    private TextView tvWaterAmount;
    private Button btnWaterPlus, btnWaterMinus;
    private ProgressBar pbWater;

    private TextView tvGreeting, tvGoalInfo;
    private Button btnUpdateWeight, btnResetProfile;
    private android.widget.Switch swWaterReminder;

    private UserProfileDao userProfileDao;
    private DailyLogDao dailyLogDao;
    private WaterWeightDao waterWeightDao;

    private static final int WATER_GOAL_ML = 2000;
    private static final int WATER_STEP_ML = 250;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        userProfileDao = new UserProfileDao(dbHelper);
        dailyLogDao = new DailyLogDao(dbHelper);
        waterWeightDao = new WaterWeightDao(dbHelper);

        initViews(view);
        setupWaterButtons();
        setupUpdateWeightButton();
        setupResetProfileButton();
        setupWaterReminderSwitch();
    }

    @Override
    public void onResume() {
        super.onResume();
        
        refreshDashboard();
    }

    private void initViews(View view) {
        circularProgressBar = view.findViewById(R.id.circular_progress_bar);
        tvCaloriesConsumed  = view.findViewById(R.id.tv_calories_consumed);
        tvCaloriesGoal      = view.findViewById(R.id.tv_calories_goal);
        tvCaloriesRemaining = view.findViewById(R.id.tv_calories_remaining);

        pbProtein   = view.findViewById(R.id.pb_protein);
        pbCarbs     = view.findViewById(R.id.pb_carbs);
        pbFat       = view.findViewById(R.id.pb_fat);
        tvProteinVal = view.findViewById(R.id.tv_protein_val);
        tvCarbsVal   = view.findViewById(R.id.tv_carbs_val);
        tvFatVal     = view.findViewById(R.id.tv_fat_val);
        tvProteinGoal = view.findViewById(R.id.tv_protein_goal);
        tvCarbsGoal   = view.findViewById(R.id.tv_carbs_goal);
        tvFatGoal     = view.findViewById(R.id.tv_fat_goal);

        tvWaterAmount   = view.findViewById(R.id.tv_water_amount);
        btnWaterPlus    = view.findViewById(R.id.btn_water_plus);
        btnWaterMinus   = view.findViewById(R.id.btn_water_minus);
        pbWater         = view.findViewById(R.id.pb_water);

        tvGreeting      = view.findViewById(R.id.tv_greeting);
        tvGoalInfo      = view.findViewById(R.id.tv_goal_info);
        btnUpdateWeight = view.findViewById(R.id.btn_update_weight);
        btnResetProfile = view.findViewById(R.id.btn_reset_profile);
        swWaterReminder = view.findViewById(R.id.sw_water_reminder);
    }

    private void refreshDashboard() {
        String today = DateUtils.today();
        UserProfile profile = userProfileDao.getUserProfile();
        if (profile == null) return;

        tvGreeting.setText("Xin chào!");
        tvGoalInfo.setText("Mục tiêu: " + NutritionCalculator.getGoalLabel(profile.getGoal()) +
                           " | " + NutritionCalculator.getActivityLabel(profile.getActivityLevel()));

        DaySummary summary = dailyLogDao.getSummaryForDate(today);
        double calorieGoal = profile.getCalorieGoal();
        double consumed = summary.getTotalCalories();
        double remaining = calorieGoal - consumed;

        int progress = (calorieGoal > 0) ? (int) Math.min(100, (consumed / calorieGoal) * 100) : 0;
        circularProgressBar.setProgress(progress);
        tvCaloriesConsumed.setText(String.format("%.0f kcal", consumed));
        tvCaloriesGoal.setText(String.format("/ %.0f kcal", calorieGoal));
        tvCaloriesRemaining.setText(String.format("Còn lại: %.0f kcal", Math.max(0, remaining)));

        updateMacroBar(pbProtein, tvProteinVal, tvProteinGoal,
                summary.getTotalProtein(), profile.getProteinGoal(), "g");
        updateMacroBar(pbCarbs, tvCarbsVal, tvCarbsGoal,
                summary.getTotalCarbs(), profile.getCarbsGoal(), "g");
        updateMacroBar(pbFat, tvFatVal, tvFatGoal,
                summary.getTotalFat(), profile.getFatGoal(), "g");

        int waterMl = waterWeightDao.getWaterForDate(today);
        updateWaterDisplay(waterMl);
    }

    private void updateMacroBar(ProgressBar pb, TextView tvVal, TextView tvGoal,
                                 double consumed, double goal, String unit) {
        int progress = (goal > 0) ? (int) Math.min(100, (consumed / goal) * 100) : 0;
        pb.setProgress(progress);
        tvVal.setText(String.format("%.1f%s", consumed, unit));
        tvGoal.setText(String.format("/ %.0f%s", goal, unit));
    }

    private void setupWaterButtons() {
        btnWaterPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String today = DateUtils.today();
                int current = waterWeightDao.getWaterForDate(today);
                int newAmount = Math.min(current + WATER_STEP_ML, WATER_GOAL_ML + 500);
                waterWeightDao.setWaterForDate(today, newAmount);
                updateWaterDisplay(newAmount);
            }
        });

        btnWaterMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String today = DateUtils.today();
                int current = waterWeightDao.getWaterForDate(today);
                int newAmount = Math.max(0, current - WATER_STEP_ML);
                waterWeightDao.setWaterForDate(today, newAmount);
                updateWaterDisplay(newAmount);
            }
        });
    }

    private void updateWaterDisplay(int currentMl) {
        int glasses = currentMl / WATER_STEP_ML;
        tvWaterAmount.setText(currentMl + " ml (" + glasses + " ly)");
        int progress = (int) Math.min(100, ((double) currentMl / WATER_GOAL_ML) * 100);
        pbWater.setProgress(progress);
    }

    private void setupUpdateWeightButton() {
        btnUpdateWeight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUpdateWeightDialog();
            }
        });
    }

    private void showUpdateWeightDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Cập nhật Cân nặng");

        final EditText etWeight = new EditText(getContext());
        etWeight.setHint("Nhập cân nặng mới (kg)");
        etWeight.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        builder.setView(etWeight);

        builder.setPositiveButton("Lưu", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String input = etWeight.getText().toString().trim();
                if (input.isEmpty()) {
                    Toast.makeText(getContext(), "Vui lòng nhập cân nặng!", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    double newWeight = Double.parseDouble(input);
                    updateWeightAndRecalculate(newWeight);
                } catch (NumberFormatException e) {
                    Toast.makeText(getContext(), "Dữ liệu không hợp lệ!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void updateWeightAndRecalculate(double newWeight) {
        UserProfile profile = userProfileDao.getUserProfile();
        if (profile == null) return;

        waterWeightDao.insertWeight(DateUtils.today(), newWeight);

        profile.setWeightKg(newWeight);
        NutritionCalculator.calculate(profile);
        userProfileDao.updateUserProfile(profile);

        Toast.makeText(getContext(),
                String.format("Đã cập nhật! Mục tiêu mới: %.0f kcal/ngày", profile.getCalorieGoal()),
                Toast.LENGTH_LONG).show();

        refreshDashboard();
    }

    private void setupResetProfileButton() {
        btnResetProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showResetProfileConfirmDialog();
            }
        });
    }

    private void showResetProfileConfirmDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Reset ứng dụng?")
                .setMessage("Bạn có chắc chắn muốn xóa hồ sơ hiện tại và thiết lập lại từ đầu không?\n\nToàn bộ nhật ký ăn uống, lượng nước và lịch sử cân nặng của bạn cũng sẽ được reset sạch.")
                .setPositiveButton("Reset & Đăng xuất", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        performAppReset();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void performAppReset() {
        try {
            DatabaseHelper dbHelper = new DatabaseHelper(getContext());
            android.database.sqlite.SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.execSQL("DELETE FROM " + DatabaseHelper.TABLE_USER_PROFILE);
            db.execSQL("DELETE FROM " + DatabaseHelper.TABLE_DAILY_LOG);
            db.execSQL("DELETE FROM " + DatabaseHelper.TABLE_WATER_LOG);
            db.execSQL("DELETE FROM " + DatabaseHelper.TABLE_WEIGHT_LOG);
            db.execSQL("DELETE FROM " + DatabaseHelper.TABLE_FOODS + " WHERE " + DatabaseHelper.COL_FOOD_IS_CUSTOM + " = 1");
            db.close();

            Toast.makeText(getContext(), "Đã reset toàn bộ dữ liệu ứng dụng!", Toast.LENGTH_SHORT).show();

            android.content.Intent intent = new android.content.Intent(getActivity(), com.example.nutritionmanager.ui.onboarding.OnboardingActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            if (getActivity() != null) {
                getActivity().finish();
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Lỗi khi reset: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupWaterReminderSwitch() {
        android.content.SharedPreferences prefs = getActivity().getSharedPreferences("NutritionPrefs", android.content.Context.MODE_PRIVATE);
        boolean isEnabled = prefs.getBoolean("water_reminder_enabled", false);
        swWaterReminder.setChecked(isEnabled);

        swWaterReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("water_reminder_enabled", isChecked).apply();
            if (isChecked) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    if (androidx.core.content.ContextCompat.checkSelfPermission(getContext(), android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 102);
                    }
                }
                scheduleWaterReminder();
            } else {
                cancelWaterReminder();
            }
        });
    }

    private void scheduleWaterReminder() {
        try {
            android.app.AlarmManager alarmManager = (android.app.AlarmManager) getContext().getSystemService(android.content.Context.ALARM_SERVICE);
            if (alarmManager == null) return;

            android.content.Intent intent = new android.content.Intent(getContext(), com.example.nutritionmanager.util.WaterReminderReceiver.class);
            int flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                flags |= android.app.PendingIntent.FLAG_IMMUTABLE;
            }
            android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(getContext(), 0, intent, flags);

            long firstTrigger = System.currentTimeMillis() + 10000; 
            long interval = 2 * 60 * 60 * 1000; 

            alarmManager.setRepeating(android.app.AlarmManager.RTC_WAKEUP, firstTrigger, interval, pendingIntent);
            Toast.makeText(getContext(), "Đã bật nhắc nhở! Thông báo đầu tiên sau 10 giây.", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Lỗi khi đặt lịch: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void cancelWaterReminder() {
        try {
            android.app.AlarmManager alarmManager = (android.app.AlarmManager) getContext().getSystemService(android.content.Context.ALARM_SERVICE);
            if (alarmManager == null) return;

            android.content.Intent intent = new android.content.Intent(getContext(), com.example.nutritionmanager.util.WaterReminderReceiver.class);
            int flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                flags |= android.app.PendingIntent.FLAG_IMMUTABLE;
            }
            android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(getContext(), 0, intent, flags);

            alarmManager.cancel(pendingIntent);
            Toast.makeText(getContext(), "Đã tắt nhắc nhở uống nước!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Lỗi khi hủy: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
