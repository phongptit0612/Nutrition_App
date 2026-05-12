package com.example.nutritionmanager.model;

/**
 * Model class for User Profile.
 * Stores all personal data and calculated nutritional goals.
 */
public class UserProfile {
    private int id;
    private int age;
    private String gender;      // "male" or "female"
    private double heightCm;
    private double weightKg;
    private int activityLevel;  // 1=Ít, 2=Vừa, 3=Nhiều
    private String goal;        // "lose", "maintain", "gain"
    private double tdee;
    private double calorieGoal;
    private double proteinGoal;
    private double carbsGoal;
    private double fatGoal;
    private boolean setupDone;

    public UserProfile() {}

    public UserProfile(int age, String gender, double heightCm, double weightKg,
                       int activityLevel, String goal) {
        this.age = age;
        this.gender = gender;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.activityLevel = activityLevel;
        this.goal = goal;
    }

    // =====================================================
    // GETTERS & SETTERS
    // =====================================================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public double getHeightCm() { return heightCm; }
    public void setHeightCm(double heightCm) { this.heightCm = heightCm; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

    public int getActivityLevel() { return activityLevel; }
    public void setActivityLevel(int activityLevel) { this.activityLevel = activityLevel; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public double getTdee() { return tdee; }
    public void setTdee(double tdee) { this.tdee = tdee; }

    public double getCalorieGoal() { return calorieGoal; }
    public void setCalorieGoal(double calorieGoal) { this.calorieGoal = calorieGoal; }

    public double getProteinGoal() { return proteinGoal; }
    public void setProteinGoal(double proteinGoal) { this.proteinGoal = proteinGoal; }

    public double getCarbsGoal() { return carbsGoal; }
    public void setCarbsGoal(double carbsGoal) { this.carbsGoal = carbsGoal; }

    public double getFatGoal() { return fatGoal; }
    public void setFatGoal(double fatGoal) { this.fatGoal = fatGoal; }

    public boolean isSetupDone() { return setupDone; }
    public void setSetupDone(boolean setupDone) { this.setupDone = setupDone; }
}
