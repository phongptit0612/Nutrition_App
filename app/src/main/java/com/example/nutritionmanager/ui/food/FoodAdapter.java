package com.example.nutritionmanager.ui.food;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.graphics.Color;

import com.example.nutritionmanager.R;
import com.example.nutritionmanager.model.Food;

import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    public interface OnFoodClickListener {
        void onClick(Food food);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Food food);
    }

    private List<Food> foods;
    private final OnFoodClickListener clickListener;
    private final OnFavoriteClickListener favoriteClickListener;
    private String currentQuery = "";

    public FoodAdapter(List<Food> foods, OnFoodClickListener clickListener) {
        this(foods, clickListener, null);
    }

    public FoodAdapter(List<Food> foods, OnFoodClickListener clickListener, OnFavoriteClickListener favoriteClickListener) {
        this.foods = foods;
        this.clickListener = clickListener;
        this.favoriteClickListener = favoriteClickListener;
    }

    public void updateData(List<Food> newFoods) {
        updateData(newFoods, "");
    }

    public void updateData(List<Food> newFoods, String query) {
        this.foods = newFoods;
        this.currentQuery = query != null ? query.trim().toLowerCase() : "";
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

        String name = food.getName();
        if (currentQuery != null && !currentQuery.isEmpty() && name.toLowerCase().contains(currentQuery)) {
            android.text.SpannableString spannable = new android.text.SpannableString(name);
            int start = name.toLowerCase().indexOf(currentQuery);
            while (start >= 0) {
                int end = start + currentQuery.length();
                spannable.setSpan(new android.text.style.ForegroundColorSpan(Color.parseColor("#FF6584")),
                        start, end, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                        start, end, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                start = name.toLowerCase().indexOf(currentQuery, end);
            }
            holder.tvFoodName.setText(spannable);
        } else {
            holder.tvFoodName.setText(name);
        }

        holder.tvFoodUnit.setText(food.getUnit());
        holder.tvFoodCal.setText(String.format("%.0f kcal", food.getCalories()));
        holder.tvFoodMacros.setText(String.format("P:%.1fg  C:%.1fg  F:%.1fg",
                food.getProtein(), food.getCarbs(), food.getFat()));

        holder.tvCustomBadge.setVisibility(food.isCustom() ? View.VISIBLE : View.GONE);

        if (favoriteClickListener != null) {
            holder.btnFavorite.setVisibility(View.VISIBLE);
            holder.btnFavorite.setImageResource(food.isFavorite() ? R.drawable.ic_heart_on : R.drawable.ic_heart_off);
            holder.btnFavorite.setOnClickListener(v -> favoriteClickListener.onFavoriteClick(food));
        } else {
            holder.btnFavorite.setVisibility(View.GONE);
        }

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
        android.widget.ImageButton btnFavorite;

        FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName    = itemView.findViewById(R.id.tv_food_name);
            tvFoodUnit    = itemView.findViewById(R.id.tv_food_unit);
            tvFoodCal     = itemView.findViewById(R.id.tv_food_cal);
            tvFoodMacros  = itemView.findViewById(R.id.tv_food_macros);
            tvCustomBadge = itemView.findViewById(R.id.tv_custom_badge);
            btnFavorite   = itemView.findViewById(R.id.btn_food_favorite);
        }
    }
}
