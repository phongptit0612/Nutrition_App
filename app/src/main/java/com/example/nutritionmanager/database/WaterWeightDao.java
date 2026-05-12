package com.example.nutritionmanager.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

/**
 * DAO for water_log and weight_log tables.
 */
public class WaterWeightDao {

    private final DatabaseHelper dbHelper;

    public WaterWeightDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // =====================================================
    // WATER LOG OPERATIONS
    // =====================================================

    /**
     * Get water intake (ml) for a given date.
     * Returns 0 if no record exists.
     */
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

    /**
     * Set water intake for a given date (INSERT or REPLACE).
     * Uses SQLite's INSERT OR REPLACE pattern.
     */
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

    // =====================================================
    // WEIGHT LOG OPERATIONS
    // =====================================================

    /**
     * INSERT a new weight log entry for today.
     */
    public long insertWeight(String date, double weightKg) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_WEIGHT_DATE, date);
        cv.put(DatabaseHelper.COL_WEIGHT_VALUE, weightKg);
        long id = db.insert(DatabaseHelper.TABLE_WEIGHT_LOG, null, cv);
        db.close();
        return id;
    }

    /**
     * Get the most recent weight entry.
     * Returns -1 if no records exist.
     */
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
}
