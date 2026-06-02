package com.example.nutritionmanager.model;

public class WeightLog {
    private int id;
    private String date;
    private double weight;

    public WeightLog() {}

    public WeightLog(int id, String date, double weight) {
        this.id = id;
        this.date = date;
        this.weight = weight;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
}
