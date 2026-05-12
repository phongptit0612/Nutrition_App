package com.example.nutritionmanager.model;

/**
 * Holds aggregated nutrition summary for a given date.
 * Used to populate Dashboard and History screens.
 */
public class DaySummary {
    private String date;
    private double totalCalories;
    private double totalProtein;
    private double totalCarbs;
    private double totalFat;

    public DaySummary() {}

    public DaySummary(String date, double totalCalories,
                      double totalProtein, double totalCarbs, double totalFat) {
        this.date = date;
        this.totalCalories = totalCalories;
        this.totalProtein = totalProtein;
        this.totalCarbs = totalCarbs;
        this.totalFat = totalFat;
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public double getTotalCalories() { return totalCalories; }
    public void setTotalCalories(double totalCalories) { this.totalCalories = totalCalories; }

    public double getTotalProtein() { return totalProtein; }
    public void setTotalProtein(double totalProtein) { this.totalProtein = totalProtein; }

    public double getTotalCarbs() { return totalCarbs; }
    public void setTotalCarbs(double totalCarbs) { this.totalCarbs = totalCarbs; }

    public double getTotalFat() { return totalFat; }
    public void setTotalFat(double totalFat) { this.totalFat = totalFat; }
}
