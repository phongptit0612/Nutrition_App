package com.example.nutritionmanager.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class WaterWeightDao {

    private final DatabaseHelper dbHelper;

    public WaterWeightDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public int getWaterForDate(String date) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT " + DatabaseHelper.COL_WATER_AMOUNT +
                     " FROM " + DatabaseHelper.TABLE_WATER_LOG +
                     " WHERE " + DatabaseHelper.COL_WATER_DATE + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{date});
        int amount = 0;
        if (cursor.moveToFirst()) {
            amount = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return amount;
    }

    public void setWaterForDate(String date, int amountMl) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_WATER_DATE, date);
        cv.put(DatabaseHelper.COL_WATER_AMOUNT, Math.max(0, amountMl));
        db.insertWithOnConflict(
                DatabaseHelper.TABLE_WATER_LOG,
                null,
                cv,
                SQLiteDatabase.CONFLICT_REPLACE
        );
        db.close();
    }

    public long insertWeight(String date, double weightKg) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_WEIGHT_DATE, date);
        cv.put(DatabaseHelper.COL_WEIGHT_VALUE, weightKg);
        long id = db.insert(DatabaseHelper.TABLE_WEIGHT_LOG, null, cv);
        db.close();
        return id;
    }

    public double getLatestWeight() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT " + DatabaseHelper.COL_WEIGHT_VALUE +
                     " FROM " + DatabaseHelper.TABLE_WEIGHT_LOG +
                     " ORDER BY " + DatabaseHelper.COL_WEIGHT_DATE + " DESC LIMIT 1";
        Cursor cursor = db.rawQuery(sql, null);
        double weight = -1;
        if (cursor.moveToFirst()) {
            weight = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return weight;
    }

    public java.util.List<com.example.nutritionmanager.model.DaySummary> getWeightHistory(int limit) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        java.util.List<com.example.nutritionmanager.model.DaySummary> history = new java.util.ArrayList<>();
        String sql = "SELECT " + DatabaseHelper.COL_WEIGHT_DATE + ", " +
                     " AVG(" + DatabaseHelper.COL_WEIGHT_VALUE + ") AS avg_weight" +
                     " FROM " + DatabaseHelper.TABLE_WEIGHT_LOG +
                     " GROUP BY " + DatabaseHelper.COL_WEIGHT_DATE +
                     " ORDER BY " + DatabaseHelper.COL_WEIGHT_DATE + " DESC" +
                     " LIMIT " + limit;
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            do {
                com.example.nutritionmanager.model.DaySummary s = new com.example.nutritionmanager.model.DaySummary();
                s.setDate(cursor.getString(0));
                s.setTotalCalories(cursor.getDouble(1)); 
                history.add(s);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return history;
    }

    public int deleteWeight(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_WEIGHT_LOG, DatabaseHelper.COL_WEIGHT_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public java.util.List<com.example.nutritionmanager.model.WeightLog> getRecentWeightLogs(int limit) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        java.util.List<com.example.nutritionmanager.model.WeightLog> logs = new java.util.ArrayList<>();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_WEIGHT_LOG +
                     " ORDER BY " + DatabaseHelper.COL_WEIGHT_DATE + " DESC, " + DatabaseHelper.COL_WEIGHT_ID + " DESC" +
                     " LIMIT " + limit;
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            do {
                com.example.nutritionmanager.model.WeightLog log = new com.example.nutritionmanager.model.WeightLog(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_WEIGHT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_WEIGHT_DATE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_WEIGHT_VALUE))
                );
                logs.add(log);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return logs;
    }
}
