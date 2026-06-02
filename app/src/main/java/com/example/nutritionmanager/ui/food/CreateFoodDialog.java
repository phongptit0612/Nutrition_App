package com.example.nutritionmanager.ui.food;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.model.Food;

public class CreateFoodDialog extends Dialog {

    public interface OnFoodCreatedListener {
        void onCreated(Food food);
    }

    private final OnFoodCreatedListener listener;
    private Food foodToEdit = null;

    private EditText etName, etCalories, etProtein, etCarbs, etFat, etUnit;
    private Button btnCreate, btnCancel;

    public CreateFoodDialog(@NonNull Context context, OnFoodCreatedListener listener) {
        super(context);
        this.listener = listener;
    }

    public CreateFoodDialog(@NonNull Context context, Food foodToEdit, OnFoodCreatedListener listener) {
        super(context);
        this.listener = listener;
        this.foodToEdit = foodToEdit;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_create_food);
        
        etName     = findViewById(R.id.et_new_food_name);
        etCalories = findViewById(R.id.et_new_food_calories);
        etProtein  = findViewById(R.id.et_new_food_protein);
        etCarbs    = findViewById(R.id.et_new_food_carbs);
        etFat      = findViewById(R.id.et_new_food_fat);
        etUnit     = findViewById(R.id.et_new_food_unit);
        btnCreate  = findViewById(R.id.btn_new_food_create);
        btnCancel  = findViewById(R.id.btn_new_food_cancel);

        if (foodToEdit != null) {
            setTitle("Cập nhật thực phẩm");
            btnCreate.setText("Cập nhật");
            etName.setText(foodToEdit.getName());
            etCalories.setText(String.format(java.util.Locale.US, "%.1f", foodToEdit.getCalories()));
            etProtein.setText(String.format(java.util.Locale.US, "%.1f", foodToEdit.getProtein()));
            etCarbs.setText(String.format(java.util.Locale.US, "%.1f", foodToEdit.getCarbs()));
            etFat.setText(String.format(java.util.Locale.US, "%.1f", foodToEdit.getFat()));
            etUnit.setText(foodToEdit.getUnit());
        } else {
            setTitle("Tạo thực phẩm mới");
        }

        btnCancel.setOnClickListener(v -> dismiss());

        btnCreate.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String calStr = etCalories.getText().toString().trim();

            if (name.isEmpty() || calStr.isEmpty()) {
                Toast.makeText(getContext(), "Tên và Calo không được để trống!", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double calories = Double.parseDouble(calStr);
                double protein  = parseDoubleOrZero(etProtein.getText().toString().trim());
                double carbs    = parseDoubleOrZero(etCarbs.getText().toString().trim());
                double fat      = parseDoubleOrZero(etFat.getText().toString().trim());
                String unit     = etUnit.getText().toString().trim();
                if (unit.isEmpty()) unit = "100g";

                if (foodToEdit != null) {
                    foodToEdit.setName(name);
                    foodToEdit.setCalories(calories);
                    foodToEdit.setProtein(protein);
                    foodToEdit.setCarbs(carbs);
                    foodToEdit.setFat(fat);
                    foodToEdit.setUnit(unit);
                    listener.onCreated(foodToEdit);
                } else {
                    Food food = new Food(name, calories, protein, carbs, fat, unit, true);
                    listener.onCreated(food);
                }
                dismiss();

            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Vui lòng nhập số hợp lệ!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private double parseDoubleOrZero(String s) {
        if (s.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
