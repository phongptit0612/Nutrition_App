package com.example.nutritionmanager.ui.food;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.database.DatabaseHelper;
import com.example.nutritionmanager.database.FoodDao;
import com.example.nutritionmanager.model.Food;
import com.example.nutritionmanager.ui.log.LogFragment;

import java.util.List;

public class FoodSearchActivity extends AppCompatActivity {

    private EditText etSearch;
    private RecyclerView rvFoods;
    private Button btnCreateFood;
    private TextView tvMealTitle;

    private FoodDao foodDao;
    private FoodAdapter adapter;

    private String selectedDate;
    private String selectedMealType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_search);

        selectedDate     = getIntent().getStringExtra(LogFragment.EXTRA_DATE);
        selectedMealType = getIntent().getStringExtra(LogFragment.EXTRA_MEAL_TYPE);

        Toolbar toolbar = findViewById(R.id.toolbar_search);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        foodDao = new FoodDao(dbHelper);

        etSearch      = findViewById(R.id.et_search_food);
        rvFoods       = findViewById(R.id.rv_search_results);
        btnCreateFood = findViewById(R.id.btn_open_create_dialog);
        tvMealTitle   = findViewById(R.id.tv_meal_title_search);

        if (tvMealTitle != null && selectedMealType != null) {
            tvMealTitle.setText("Thêm vào bữa " + selectedMealType);
        }

        if (rvFoods != null) {
            rvFoods.setLayoutManager(new LinearLayoutManager(this));
            loadFoods(foodDao.getAllFoods());
        }

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void afterTextChanged(Editable s) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String kw = s.toString().trim();
                    List<Food> foods = kw.isEmpty() ? foodDao.getAllFoods() : foodDao.searchFoods(kw);
                    if (adapter != null) {
                        adapter.updateData(foods, kw);
                    }
                }
            });
        }

        if (btnCreateFood != null) {
            btnCreateFood.setOnClickListener(v -> {
                new CreateFoodDialog(this, food -> {
                    long id = foodDao.insertFood(food);
                    food.setId((int) id);
                    openAddFood(food);
                }).show();
            });
        }
    }

    private void loadFoods(List<Food> foods) {
        adapter = new FoodAdapter(foods, food -> openAddFood(food), food -> {
            boolean newFav = !food.isFavorite();
            food.setFavorite(newFav);
            foodDao.toggleFavorite(food.getId(), newFav);
            adapter.notifyDataSetChanged();
            String msg = newFav ? "Đã thêm vào yêu thích! ❤️" : "Đã bỏ yêu thích! 💔";
            android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show();
        });
        if (rvFoods != null) {
            rvFoods.setAdapter(adapter);
        }
    }

    private void openAddFood(Food food) {
        Intent intent = new Intent(this, AddFoodActivity.class);
        intent.putExtra(AddFoodActivity.EXTRA_FOOD_ID, food.getId());
        intent.putExtra(AddFoodActivity.EXTRA_FOOD_NAME, food.getName());
        intent.putExtra(AddFoodActivity.EXTRA_FOOD_UNIT, food.getUnit());
        intent.putExtra(AddFoodActivity.EXTRA_FOOD_CALORIES, food.getCalories());
        intent.putExtra(AddFoodActivity.EXTRA_DATE, selectedDate);
        intent.putExtra(AddFoodActivity.EXTRA_MEAL_TYPE, selectedMealType);
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
