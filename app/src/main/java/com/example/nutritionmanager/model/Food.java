package com.example.nutritionmanager.model;

public class Food {
    private int id;
    private String name;
    private double calories;
    private double protein;
    private double carbs;
    private double fat;
    private String unit;
    private boolean isCustom;
    private boolean isFavorite;

    public Food() {}

    public Food(String name, double calories, double protein,
                double carbs, double fat, String unit, boolean isCustom) {
        this.name = name;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.unit = unit;
        this.isCustom = isCustom;
        this.isFavorite = false;
    }

    public Food(String name, double calories, double protein,
                double carbs, double fat, String unit, boolean isCustom, boolean isFavorite) {
        this.name = name;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.unit = unit;
        this.isCustom = isCustom;
        this.isFavorite = isFavorite;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getCalories() { return calories; }
    public void setCalories(double calories) { this.calories = calories; }

    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }

    public double getCarbs() { return carbs; }
    public void setCarbs(double carbs) { this.carbs = carbs; }

    public double getFat() { return fat; }
    public void setFat(double fat) { this.fat = fat; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public boolean isCustom() { return isCustom; }
    public void setCustom(boolean custom) { isCustom = custom; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}
