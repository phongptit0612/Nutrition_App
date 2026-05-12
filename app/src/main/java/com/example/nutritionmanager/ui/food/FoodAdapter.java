package com.example.nutritionmanager.ui.food;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.model.Food;

import java.util.List;

/**
 * RecyclerView Adapter for food list.
 * Used both in FoodFragment (browse) and FoodSearchActivity (select to add).
 */
public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    public interface OnFoodClickListener {
        void onClick(Food food);
    }

    private List<Food> foods;
    private final OnFoodClickListener clickListener;

    public FoodAdapter(List<Food> foods, OnFoodClickListener clickListener) {
        this.foods = foods;
        this.clickListener = clickListener;
    }

    public void updateData(List<Food> newFoods) {
        this.foods = newFoods;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        Food food = foods.get(position);

        holder.tvFoodName.setText(food.getName());
        holder.tvFoodUnit.setText(food.getUnit());
        holder.tvFoodCal.setText(String.format("%.0f kcal", food.getCalories()));
        holder.tvFoodMacros.setText(String.format("P:%.1fg  C:%.1fg  F:%.1fg",
                food.getProtein(), food.getCarbs(), food.getFat()));

        // Badge for custom foods
        holder.tvCustomBadge.setVisibility(food.isCustom() ? View.VISIBLE : View.GONE);

        if (clickListener != null) {
            holder.itemView.setOnClickListener(v -> clickListener.onClick(food));
        }
    }

    @Override
    public int getItemCount() {
        return foods.size();
    }

    static class FoodViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName, tvFoodUnit, tvFoodCal, tvFoodMacros, tvCustomBadge;

        FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName    = itemView.findViewById(R.id.tv_food_name);
            tvFoodUnit    = itemView.findViewById(R.id.tv_food_unit);
            tvFoodCal     = itemView.findViewById(R.id.tv_food_cal);
            tvFoodMacros  = itemView.findViewById(R.id.tv_food_macros);
            tvCustomBadge = itemView.findViewById(R.id.tv_custom_badge);
        }
    }
}
