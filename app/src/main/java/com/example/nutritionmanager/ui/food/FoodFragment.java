package com.example.nutritionmanager.ui.food;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.database.DatabaseHelper;
import com.example.nutritionmanager.database.FoodDao;
import com.example.nutritionmanager.model.Food;

import java.util.List;

public class FoodFragment extends Fragment {

    private EditText etSearch;
    private RecyclerView rvFoods;
    private Button btnCreateFood;
    private android.widget.CheckBox cbFilterFavorites;
    private FoodDao foodDao;
    private FoodAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_food, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        foodDao = new FoodDao(dbHelper);

        etSearch    = view.findViewById(R.id.et_food_search);
        rvFoods     = view.findViewById(R.id.rv_foods);
        btnCreateFood = view.findViewById(R.id.btn_create_food);
        cbFilterFavorites = view.findViewById(R.id.cb_filter_favorites);

        rvFoods.setLayoutManager(new LinearLayoutManager(getContext()));

        cbFilterFavorites.setOnCheckedChangeListener((buttonView, isChecked) -> {
            loadAllFoods();
        });

        loadAllFoods();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchFoods(s.toString());
            }
        });

        btnCreateFood.setOnClickListener(v -> showCreateFoodDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAllFoods();
    }

    private void loadAllFoods() {
        boolean showOnlyFav = cbFilterFavorites != null && cbFilterFavorites.isChecked();
        List<Food> foods = showOnlyFav ? foodDao.getFavoriteFoods() : foodDao.getAllFoods();
        if (adapter == null) {
            adapter = new FoodAdapter(foods, this::onFoodItemClick, this::onFavoriteClick);
            rvFoods.setAdapter(adapter);
        } else {
            adapter.updateData(foods);
        }
    }

    private void onFavoriteClick(Food food) {
        boolean newFav = !food.isFavorite();
        food.setFavorite(newFav);
        foodDao.toggleFavorite(food.getId(), newFav);
        loadAllFoods();
        String msg = newFav ? "Đã thêm vào yêu thích! ❤️" : "Đã bỏ yêu thích! 💔";
        android.widget.Toast.makeText(getContext(), msg, android.widget.Toast.LENGTH_SHORT).show();
    }

    private void onFoodItemClick(Food food) {
        if (food.isCustom()) {
            
            String[] options = {"Chỉnh sửa", "Xóa", "Hủy"};
            new androidx.appcompat.app.AlertDialog.Builder(getContext())
                    .setTitle(food.getName())
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            
                            showEditFoodDialog(food);
                        } else if (which == 1) {
                            
                            confirmDeleteFood(food);
                        }
                    })
                    .show();
        } else {
            
            String detailMsg = String.format(java.util.Locale.getDefault(),
                    "Đơn vị tính: %s\n" +
                    "Calo: %.1f kcal\n" +
                    "Protein (Đạm): %.1f g\n" +
                    "Carbs (Tinh bột): %.1f g\n" +
                    "Fat (Chất béo): %.1f g",
                    food.getUnit(), food.getCalories(), food.getProtein(), food.getCarbs(), food.getFat());

            new androidx.appcompat.app.AlertDialog.Builder(getContext())
                    .setTitle(food.getName())
                    .setMessage(detailMsg)
                    .setPositiveButton("Đóng", null)
                    .show();
        }
    }

    private void showEditFoodDialog(Food food) {
        CreateFoodDialog dialog = new CreateFoodDialog(getContext(), food, updatedFood -> {
            foodDao.updateFood(updatedFood);
            loadAllFoods();
            android.widget.Toast.makeText(getContext(), "Đã cập nhật thực phẩm!", android.widget.Toast.LENGTH_SHORT).show();
        });
        dialog.show();
    }

    private void confirmDeleteFood(Food food) {
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Xóa thực phẩm?")
                .setMessage("Bạn có chắc chắn muốn xóa \"" + food.getName() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    foodDao.deleteFood(food.getId());
                    loadAllFoods();
                    android.widget.Toast.makeText(getContext(), "Đã xóa!", android.widget.Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void searchFoods(String keyword) {
        boolean showOnlyFav = cbFilterFavorites != null && cbFilterFavorites.isChecked();
        List<Food> foods;
        if (keyword.isEmpty()) {
            foods = showOnlyFav ? foodDao.getFavoriteFoods() : foodDao.getAllFoods();
        } else {
            List<Food> searchResults = foodDao.searchFoods(keyword);
            if (showOnlyFav) {
                foods = new java.util.ArrayList<>();
                for (Food f : searchResults) {
                    if (f.isFavorite()) foods.add(f);
                }
            } else {
                foods = searchResults;
            }
        }
        adapter.updateData(foods, keyword);
    }

    private void showCreateFoodDialog() {
        CreateFoodDialog dialog = new CreateFoodDialog(getContext(), food -> {
            foodDao.insertFood(food);
            loadAllFoods();
        });
        dialog.show();
    }
}
