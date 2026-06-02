package com.example.nutritionmanager.util;

import com.example.nutritionmanager.model.UserProfile;

public class NutritionCalculator {

    private static final double ACTIVITY_LOW    = 1.2;
    private static final double ACTIVITY_MEDIUM = 1.55;
    private static final double ACTIVITY_HIGH   = 1.725;

    private static final int CALORIE_DEFICIT   = 500;
    private static final int CALORIE_SURPLUS   = 500;

    public static void calculate(UserProfile profile) {
        double bmr = calculateBMR(profile);
        double tdee = calculateTDEE(bmr, profile.getActivityLevel());
        double calorieGoal = calculateCalorieGoal(tdee, profile.getGoal());

        profile.setTdee(Math.round(tdee));
        profile.setCalorieGoal(Math.round(calorieGoal));

        profile.setProteinGoal(Math.round((calorieGoal * 0.25) / 4.0));
        profile.setCarbsGoal(Math.round((calorieGoal * 0.50) / 4.0));
        profile.setFatGoal(Math.round((calorieGoal * 0.25) / 9.0));
    }

    public static double calculateBMR(UserProfile profile) {
        double weight = profile.getWeightKg();
        double height = profile.getHeightCm();
        int age = profile.getAge();

        if ("male".equalsIgnoreCase(profile.getGender())) {
            return (10 * weight) + (6.25 * height) - (5 * age) + 5;
        } else {
            return (10 * weight) + (6.25 * height) - (5 * age) - 161;
        }
    }

    public static double calculateTDEE(double bmr, int activityLevel) {
        switch (activityLevel) {
            case 1: return bmr * ACTIVITY_LOW;
            case 2: return bmr * ACTIVITY_MEDIUM;
            case 3: return bmr * ACTIVITY_HIGH;
            default: return bmr * ACTIVITY_LOW;
        }
    }

    public static double calculateCalorieGoal(double tdee, String goal) {
        switch (goal) {
            case "lose":     return tdee - CALORIE_DEFICIT;
            case "gain":     return tdee + CALORIE_SURPLUS;
            case "maintain":
            default:         return tdee;
        }
    }

    public static String getActivityLabel(int level) {
        switch (level) {
            case 1: return "Ít vận động";
            case 2: return "Vừa phải";
            case 3: return "Nhiều vận động";
            default: return "Không xác định";
        }
    }

    public static String getGoalLabel(String goal) {
        switch (goal) {
            case "lose":     return "Giảm cân";
            case "maintain": return "Duy trì cân nặng";
            case "gain":     return "Tăng cân";
            default:         return "Không xác định";
        }
    }
}
