package com.example.nutritionmanager.model;

/**
 * Model class for a daily food log entry.
 * References a Food item with a portion multiplier.
 */
public class DailyLog {
    private int id;
    private String date;        // YYYY-MM-DD
    private String mealType;    // "Sáng", "Trưa", "Tối", "Snack"
    private int foodId;
    private double portion;     // portion multiplier (e.g. 1.5 = 1.5x the base unit)

    // Joined fields from food table (not stored in DB, filled via JOIN query)
    private String foodName;
    private double baseCal;
    private double baseProtein;
    private double baseCarbs;
    private double baseFat;
    private String foodUnit;

    public DailyLog() {}

    public DailyLog(String date, String mealType, int foodId, double portion) {
        this.date = date;
        this.mealType = mealType;
        this.foodId = foodId;
        this.portion = portion;
    }

    // =====================================================
    // Computed helpers (calories * portion)
    // =====================================================
    public double getTotalCalories() { return baseCal * portion; }
    public double getTotalProtein()  { return baseProtein * portion; }
    public double getTotalCarbs()    { return baseCarbs * portion; }
    public double getTotalFat()      { return baseFat * portion; }

    // =====================================================
    // GETTERS & SETTERS
    // =====================================================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }

    public double getPortion() { return portion; }
    public void setPortion(double portion) { this.portion = portion; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public double getBaseCal() { return baseCal; }
    public void setBaseCal(double baseCal) { this.baseCal = baseCal; }

    public double getBaseProtein() { return baseProtein; }
    public void setBaseProtein(double baseProtein) { this.baseProtein = baseProtein; }

    public double getBaseCarbs() { return baseCarbs; }
    public void setBaseCarbs(double baseCarbs) { this.baseCarbs = baseCarbs; }

    public double getBaseFat() { return baseFat; }
    public void setBaseFat(double baseFat) { this.baseFat = baseFat; }

    public String getFoodUnit() { return foodUnit; }
    public void setFoodUnit(String foodUnit) { this.foodUnit = foodUnit; }
}
