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

/**
 * Module 2: Food Database Fragment (tab in bottom nav).
 * Shows full food list, search bar, and "Create new food" button.
 */
public class FoodFragment extends Fragment {

    private EditText etSearch;
    private RecyclerView rvFoods;
    private Button btnCreateFood;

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

        rvFoods.setLayoutManager(new LinearLayoutManager(getContext()));

        loadAllFoods();

        // Real-time search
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
        List<Food> foods = foodDao.getAllFoods();
        if (adapter == null) {
            adapter = new FoodAdapter(foods, null); // no add-to-log in this context
            rvFoods.setAdapter(adapter);
        } else {
            adapter.updateData(foods);
        }
    }

    private void searchFoods(String keyword) {
        List<Food> foods = keyword.isEmpty()
                ? foodDao.getAllFoods()
                : foodDao.searchFoods(keyword);
        adapter.updateData(foods);
    }

    private void showCreateFoodDialog() {
        CreateFoodDialog dialog = new CreateFoodDialog(getContext(), food -> {
            foodDao.insertFood(food);
            loadAllFoods();
        });
        dialog.show();
    }
}
