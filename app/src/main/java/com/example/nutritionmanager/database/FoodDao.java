package com.example.nutritionmanager.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.nutritionmanager.model.Food;

import java.util.ArrayList;
import java.util.List;

public class FoodDao {

    private final DatabaseHelper dbHelper;

    public FoodDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public long insertFood(Food food) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = buildContentValues(food);
        long id = db.insert(DatabaseHelper.TABLE_FOODS, null, cv);
        db.close();
        return id;
    }

    public List<Food> getAllFoods() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Food> foods = new ArrayList<>();

        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_FOODS +
                     " ORDER BY " + DatabaseHelper.COL_FOOD_NAME + " ASC";
        Cursor cursor = db.rawQuery(sql, null);

        if (cursor.moveToFirst()) {
            do {
                foods.add(cursorToFood(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return foods;
    }

    public List<Food> searchFoods(String keyword) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Food> foods = new ArrayList<>();

        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_FOODS +
                     " WHERE " + DatabaseHelper.COL_FOOD_NAME + " LIKE ?" +
                     " ORDER BY " + DatabaseHelper.COL_FOOD_NAME + " ASC";
        Cursor cursor = db.rawQuery(sql, new String[]{"%" + keyword + "%"});

        if (cursor.moveToFirst()) {
            do {
                foods.add(cursorToFood(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return foods;
    }

    public Food getFoodById(int foodId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Food food = null;

        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_FOODS +
                     " WHERE " + DatabaseHelper.COL_FOOD_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(foodId)});

        if (cursor.moveToFirst()) {
            food = cursorToFood(cursor);
        }
        cursor.close();
        db.close();
        return food;
    }

    public int deleteFood(int foodId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(
                DatabaseHelper.TABLE_FOODS,
                DatabaseHelper.COL_FOOD_ID + " = ?",
                new String[]{String.valueOf(foodId)}
        );
        db.close();
        return rows;
    }

    public int updateFood(Food food) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = buildContentValues(food);
        int rows = db.update(
                DatabaseHelper.TABLE_FOODS,
                cv,
                DatabaseHelper.COL_FOOD_ID + " = ?",
                new String[]{String.valueOf(food.getId())}
        );
        db.close();
        return rows;
    }

    private ContentValues buildContentValues(Food f) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_FOOD_NAME, f.getName());
        cv.put(DatabaseHelper.COL_FOOD_CALORIES, f.getCalories());
        cv.put(DatabaseHelper.COL_FOOD_PROTEIN, f.getProtein());
        cv.put(DatabaseHelper.COL_FOOD_CARBS, f.getCarbs());
        cv.put(DatabaseHelper.COL_FOOD_FAT, f.getFat());
        cv.put(DatabaseHelper.COL_FOOD_UNIT, f.getUnit());
        cv.put(DatabaseHelper.COL_FOOD_IS_CUSTOM, f.isCustom() ? 1 : 0);
        cv.put(DatabaseHelper.COL_FOOD_IS_FAVORITE, f.isFavorite() ? 1 : 0);
        return cv;
    }

    private Food cursorToFood(Cursor cursor) {
        Food f = new Food();
        f.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_ID)));
        f.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_NAME)));
        f.setCalories(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_CALORIES)));
        f.setProtein(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_PROTEIN)));
        f.setCarbs(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_CARBS)));
        f.setFat(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_FAT)));
        f.setUnit(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_UNIT)));
        f.setCustom(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_IS_CUSTOM)) == 1);
        f.setFavorite(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_IS_FAVORITE)) == 1);
        return f;
    }

    public void toggleFavorite(int foodId, boolean isFavorite) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_FOOD_IS_FAVORITE, isFavorite ? 1 : 0);
        db.update(DatabaseHelper.TABLE_FOODS, cv, DatabaseHelper.COL_FOOD_ID + " = ?", new String[]{String.valueOf(foodId)});
        db.close();
    }

    public List<Food> getFavoriteFoods() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Food> foods = new ArrayList<>();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_FOODS +
                     " WHERE " + DatabaseHelper.COL_FOOD_IS_FAVORITE + " = 1" +
                     " ORDER BY " + DatabaseHelper.COL_FOOD_NAME + " ASC";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            do {
                foods.add(cursorToFood(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return foods;
    }
}
