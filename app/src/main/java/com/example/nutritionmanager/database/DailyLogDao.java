package com.example.nutritionmanager.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.nutritionmanager.model.DailyLog;
import com.example.nutritionmanager.model.DaySummary;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO for daily_log table.
 * Handles all CRUD operations for meal log entries.
 * Uses JOIN queries to retrieve food details alongside log entries.
 */
public class DailyLogDao {

    private final DatabaseHelper dbHelper;

    public DailyLogDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * INSERT a new log entry (add food to a meal).
     * Returns the new row ID or -1 on failure.
     */
    public long insertLog(DailyLog log) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_LOG_DATE, log.getDate());
        cv.put(DatabaseHelper.COL_LOG_MEAL_TYPE, log.getMealType());
        cv.put(DatabaseHelper.COL_LOG_FOOD_ID, log.getFoodId());
        cv.put(DatabaseHelper.COL_LOG_PORTION, log.getPortion());
        long id = db.insert(DatabaseHelper.TABLE_DAILY_LOG, null, cv);
        db.close();
        return id;
    }

    /**
     * DELETE a log entry by its ID.
     */
    public int deleteLog(int logId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(
                DatabaseHelper.TABLE_DAILY_LOG,
                DatabaseHelper.COL_LOG_ID + " = ?",
                new String[]{String.valueOf(logId)}
        );
        db.close();
        return rows;
    }

    /**
     * SELECT all log entries for a given date with food details (JOIN).
     * SQL JOIN: daily_log LEFT JOIN foods ON daily_log.food_id = foods.id
     */
    public List<DailyLog> getLogsForDate(String date) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<DailyLog> logs = new ArrayList<>();

        String sql =
            "SELECT dl." + DatabaseHelper.COL_LOG_ID + " AS log_id, " +
            "       dl." + DatabaseHelper.COL_LOG_DATE + ", " +
            "       dl." + DatabaseHelper.COL_LOG_MEAL_TYPE + ", " +
            "       dl." + DatabaseHelper.COL_LOG_FOOD_ID + ", " +
            "       dl." + DatabaseHelper.COL_LOG_PORTION + ", " +
            "       f."  + DatabaseHelper.COL_FOOD_NAME + " AS food_name, " +
            "       f."  + DatabaseHelper.COL_FOOD_CALORIES + " AS base_cal, " +
            "       f."  + DatabaseHelper.COL_FOOD_PROTEIN + " AS base_protein, " +
            "       f."  + DatabaseHelper.COL_FOOD_CARBS + " AS base_carbs, " +
            "       f."  + DatabaseHelper.COL_FOOD_FAT + " AS base_fat, " +
            "       f."  + DatabaseHelper.COL_FOOD_UNIT + " AS food_unit " +
            "FROM " + DatabaseHelper.TABLE_DAILY_LOG + " dl " +
            "LEFT JOIN " + DatabaseHelper.TABLE_FOODS + " f " +
            "   ON dl." + DatabaseHelper.COL_LOG_FOOD_ID + " = f." + DatabaseHelper.COL_FOOD_ID +
            " WHERE dl." + DatabaseHelper.COL_LOG_DATE + " = ?" +
            " ORDER BY dl." + DatabaseHelper.COL_LOG_MEAL_TYPE + " ASC, log_id ASC";

        Cursor cursor = db.rawQuery(sql, new String[]{date});
        if (cursor.moveToFirst()) {
            do {
                DailyLog log = new DailyLog();
                log.setId(cursor.getInt(cursor.getColumnIndexOrThrow("log_id")));
                log.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LOG_DATE)));
                log.setMealType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LOG_MEAL_TYPE)));
                log.setFoodId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LOG_FOOD_ID)));
                log.setPortion(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LOG_PORTION)));
                log.setFoodName(cursor.getString(cursor.getColumnIndexOrThrow("food_name")));
                log.setBaseCal(cursor.getDouble(cursor.getColumnIndexOrThrow("base_cal")));
                log.setBaseProtein(cursor.getDouble(cursor.getColumnIndexOrThrow("base_protein")));
                log.setBaseCarbs(cursor.getDouble(cursor.getColumnIndexOrThrow("base_carbs")));
                log.setBaseFat(cursor.getDouble(cursor.getColumnIndexOrThrow("base_fat")));
                log.setFoodUnit(cursor.getString(cursor.getColumnIndexOrThrow("food_unit")));
                logs.add(log);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return logs;
    }

    /**
     * SELECT aggregated nutrition summary for a single date.
     * Uses SUM and JOIN to aggregate all meals.
     */
    public DaySummary getSummaryForDate(String date) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        DaySummary summary = new DaySummary(date, 0, 0, 0, 0);

        String sql =
            "SELECT " +
            "   SUM(f." + DatabaseHelper.COL_FOOD_CALORIES + " * dl." + DatabaseHelper.COL_LOG_PORTION + ") AS total_cal, " +
            "   SUM(f." + DatabaseHelper.COL_FOOD_PROTEIN  + " * dl." + DatabaseHelper.COL_LOG_PORTION + ") AS total_protein, " +
            "   SUM(f." + DatabaseHelper.COL_FOOD_CARBS    + " * dl." + DatabaseHelper.COL_LOG_PORTION + ") AS total_carbs, " +
            "   SUM(f." + DatabaseHelper.COL_FOOD_FAT      + " * dl." + DatabaseHelper.COL_LOG_PORTION + ") AS total_fat " +
            "FROM " + DatabaseHelper.TABLE_DAILY_LOG + " dl " +
            "LEFT JOIN " + DatabaseHelper.TABLE_FOODS + " f " +
            "   ON dl." + DatabaseHelper.COL_LOG_FOOD_ID + " = f." + DatabaseHelper.COL_FOOD_ID +
            " WHERE dl." + DatabaseHelper.COL_LOG_DATE + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{date});
        if (cursor.moveToFirst()) {
            summary.setTotalCalories(cursor.isNull(0) ? 0 : cursor.getDouble(0));
            summary.setTotalProtein(cursor.isNull(1) ? 0 : cursor.getDouble(1));
            summary.setTotalCarbs(cursor.isNull(2) ? 0 : cursor.getDouble(2));
            summary.setTotalFat(cursor.isNull(3) ? 0 : cursor.getDouble(3));
        }
        cursor.close();
        db.close();
        return summary;
    }

    /**
     * SELECT aggregated calorie summary for the last N days.
     * Used for the Bar Chart in History screen.
     */
    public List<DaySummary> getCaloriesForLastNDays(int days) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<DaySummary> summaries = new ArrayList<>();

        String sql =
            "SELECT dl." + DatabaseHelper.COL_LOG_DATE + ", " +
            "   SUM(f." + DatabaseHelper.COL_FOOD_CALORIES + " * dl." + DatabaseHelper.COL_LOG_PORTION + ") AS total_cal " +
            "FROM " + DatabaseHelper.TABLE_DAILY_LOG + " dl " +
            "LEFT JOIN " + DatabaseHelper.TABLE_FOODS + " f " +
            "   ON dl." + DatabaseHelper.COL_LOG_FOOD_ID + " = f." + DatabaseHelper.COL_FOOD_ID +
            " GROUP BY dl." + DatabaseHelper.COL_LOG_DATE +
            " ORDER BY dl." + DatabaseHelper.COL_LOG_DATE + " DESC" +
            " LIMIT " + days;

        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            do {
                DaySummary s = new DaySummary();
                s.setDate(cursor.getString(0));
                s.setTotalCalories(cursor.isNull(1) ? 0 : cursor.getDouble(1));
                summaries.add(s);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return summaries;
    }
}
