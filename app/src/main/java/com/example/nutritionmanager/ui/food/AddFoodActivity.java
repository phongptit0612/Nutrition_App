package com.example.nutritionmanager.ui.food;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.database.DailyLogDao;
import com.example.nutritionmanager.database.DatabaseHelper;
import com.example.nutritionmanager.model.DailyLog;

/**
 * Activity to confirm adding a food item to a meal log.
 * Allows setting the portion (multiplier) with quick selection buttons.
 */
public class AddFoodActivity extends AppCompatActivity {

    public static final String EXTRA_FOOD_ID       = "extra_food_id";
    public static final String EXTRA_FOOD_NAME     = "extra_food_name";
    public static final String EXTRA_FOOD_UNIT     = "extra_food_unit";
    public static final String EXTRA_FOOD_CALORIES = "extra_food_calories";
    public static final String EXTRA_DATE          = "extra_date";
    public static final String EXTRA_MEAL_TYPE     = "extra_meal_type";

    private TextView tvFoodName, tvBaseInfo, tvCalcCalories;
    private EditText etPortion;
    private Button btnAdd;
    private Button btn05, btn1, btn15, btn2;

    private DailyLogDao dailyLogDao;

    private int foodId;
    private String foodName, foodUnit, date, mealType;
    private double baseCal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Read intent extras
        foodId   = getIntent().getIntExtra(EXTRA_FOOD_ID, -1);
        foodName = getIntent().getStringExtra(EXTRA_FOOD_NAME);
        foodUnit = getIntent().getStringExtra(EXTRA_FOOD_UNIT);
        baseCal  = getIntent().getDoubleExtra(EXTRA_FOOD_CALORIES, 0);
        date     = getIntent().getStringExtra(EXTRA_DATE);
        mealType = getIntent().getStringExtra(EXTRA_MEAL_TYPE);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        dailyLogDao = new DailyLogDao(dbHelper);

        initViews();
        setupQuickPortionButtons();

        tvFoodName.setText(foodName);
        tvBaseInfo.setText(String.format("%.0f kcal / %s  |  Bữa %s", baseCal, foodUnit, mealType));

        // Live-update calculated calories
        etPortion.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateCalcDisplay(s.toString());
            }
        });
        updateCalcDisplay("1");

        btnAdd.setOnClickListener(v -> addToLog());
    }

    private void initViews() {
        tvFoodName     = findViewById(R.id.tv_food_name_add);
        tvBaseInfo     = findViewById(R.id.tv_base_info);
        tvCalcCalories = findViewById(R.id.tv_calc_calories);
        etPortion      = findViewById(R.id.et_portion);
        btnAdd         = findViewById(R.id.btn_add_to_log);

        btn05 = findViewById(R.id.btn_portion_05);
        btn1  = findViewById(R.id.btn_portion_1);
        btn15 = findViewById(R.id.btn_portion_15);
        btn2  = findViewById(R.id.btn_portion_2);
    }

    private void setupQuickPortionButtons() {
        btn05.setOnClickListener(v -> etPortion.setText("0.5"));
        btn1.setOnClickListener(v -> etPortion.setText("1.0"));
        btn15.setOnClickListener(v -> etPortion.setText("1.5"));
        btn2.setOnClickListener(v -> etPortion.setText("2.0"));
    }

    private void updateCalcDisplay(String portionStr) {
        try {
            double portion = Double.parseDouble(portionStr);
            double calcCal = baseCal * portion;
            tvCalcCalories.setText(String.format("= %.0f kcal", calcCal));
        } catch (NumberFormatException e) {
            tvCalcCalories.setText("= -- kcal");
        }
    }

    private void addToLog() {
        String portionStr = etPortion.getText().toString().trim();
        if (portionStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số lượng!", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double portion = Double.parseDouble(portionStr);
            if (portion <= 0) {
                Toast.makeText(this, "Số lượng phải lớn hơn 0!", Toast.LENGTH_SHORT).show();
                return;
            }

            DailyLog log = new DailyLog(date, mealType, foodId, portion);
            long id = dailyLogDao.insertLog(log);

            if (id > 0) {
                Toast.makeText(this, "Đã thêm " + foodName + "!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Lỗi khi thêm! Thử lại.", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số lượng không hợp lệ!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
