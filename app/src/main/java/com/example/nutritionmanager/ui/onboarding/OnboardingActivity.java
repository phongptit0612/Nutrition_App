package com.example.nutritionmanager.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.widget.TextView;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.database.DatabaseHelper;
import com.example.nutritionmanager.database.UserProfileDao;
import com.example.nutritionmanager.model.UserProfile;
import com.example.nutritionmanager.ui.main.MainActivity;
import com.example.nutritionmanager.util.NutritionCalculator;

/**
 * Module 1: Onboarding Screen.
 * Shown only on first launch. Collects user data,
 * calculates TDEE and calorie goals, saves to DB.
 */
public class OnboardingActivity extends AppCompatActivity {

    private EditText etAge, etHeight, etWeight;
    private RadioGroup rgGender, rgGoal;
    private Spinner spinnerActivity;
    private Button btnSave;
    private TextView tvResult;

    private UserProfileDao userProfileDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if setup is already done -> skip to MainActivity
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        userProfileDao = new UserProfileDao(dbHelper);

        if (userProfileDao.isSetupDone()) {
            startMainActivity();
            return;
        }

        setContentView(R.layout.activity_onboarding);
        initViews();
        setupActivitySpinner();

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();
            }
        });
    }

    private void initViews() {
        etAge = findViewById(R.id.et_age);
        etHeight = findViewById(R.id.et_height);
        etWeight = findViewById(R.id.et_weight);
        rgGender = findViewById(R.id.rg_gender);
        rgGoal = findViewById(R.id.rg_goal);
        spinnerActivity = findViewById(R.id.spinner_activity);
        btnSave = findViewById(R.id.btn_save_profile);
        tvResult = findViewById(R.id.tv_result);
    }

    private void setupActivitySpinner() {
        String[] activityLevels = {"Ít vận động (Văn phòng)", "Vừa phải (Tập 3-5 ngày/tuần)", "Nhiều vận động (Tập 6-7 ngày/tuần)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, activityLevels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerActivity.setAdapter(adapter);
    }

    private void saveProfile() {
        // Validate inputs
        String ageStr = etAge.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        if (ageStr.isEmpty() || heightStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rgGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Vui lòng chọn giới tính!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rgGoal.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Vui lòng chọn mục tiêu!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int age = Integer.parseInt(ageStr);
            double height = Double.parseDouble(heightStr);
            double weight = Double.parseDouble(weightStr);

            // Get gender
            RadioButton rbGender = findViewById(rgGender.getCheckedRadioButtonId());
            String gender = rbGender.getTag().toString(); // "male" or "female"

            // Get activity level (1-indexed from spinner position)
            int activityLevel = spinnerActivity.getSelectedItemPosition() + 1;

            // Get goal
            RadioButton rbGoal = findViewById(rgGoal.getCheckedRadioButtonId());
            String goal = rbGoal.getTag().toString(); // "lose", "maintain", "gain"

            // Build UserProfile
            UserProfile profile = new UserProfile(age, gender, height, weight, activityLevel, goal);

            // Calculate BMR, TDEE, calorie goals using Mifflin-St Jeor
            NutritionCalculator.calculate(profile);
            profile.setSetupDone(true);

            // Save to DB
            userProfileDao.insertUserProfile(profile);

            // Show calculated result to user
            String result = String.format(
                "Hồ sơ đã lưu!\n" +
                "BMR: %.0f kcal\n" +
                "TDEE: %.0f kcal\n" +
                "Mục tiêu Calo: %.0f kcal/ngày\n" +
                "Protein: %.0fg | Carbs: %.0fg | Fat: %.0fg",
                NutritionCalculator.calculateBMR(profile),
                profile.getTdee(),
                profile.getCalorieGoal(),
                profile.getProteinGoal(),
                profile.getCarbsGoal(),
                profile.getFatGoal()
            );
            tvResult.setText(result);
            tvResult.setVisibility(View.VISIBLE);

            // Navigate to main screen after short delay
            btnSave.postDelayed(new Runnable() {
                @Override
                public void run() {
                    startMainActivity();
                }
            }, 1500);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại!", Toast.LENGTH_SHORT).show();
        }
    }

    private void startMainActivity() {
        Intent intent = new Intent(OnboardingActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
