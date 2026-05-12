package com.example.nutritionmanager.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.nutritionmanager.model.UserProfile;

/**
 * DAO for user_profile table.
 * Handles all CRUD operations for user profile data.
 */
public class UserProfileDao {

    private final DatabaseHelper dbHelper;

    public UserProfileDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * INSERT a new user profile into the database.
     * Returns the new row ID or -1 on failure.
     */
    public long insertUserProfile(UserProfile profile) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = buildContentValues(profile);
        cv.put(DatabaseHelper.COL_USER_SETUP_DONE, 1);
        long id = db.insert(DatabaseHelper.TABLE_USER_PROFILE, null, cv);
        db.close();
        return id;
    }

    /**
     * UPDATE the existing user profile (always ID=1 for single-user app).
     */
    public int updateUserProfile(UserProfile profile) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = buildContentValues(profile);
        cv.put(DatabaseHelper.COL_USER_SETUP_DONE, profile.isSetupDone() ? 1 : 0);
        int rows = db.update(
                DatabaseHelper.TABLE_USER_PROFILE,
                cv,
                DatabaseHelper.COL_USER_ID + " = ?",
                new String[]{String.valueOf(profile.getId())}
        );
        db.close();
        return rows;
    }

    /**
     * SELECT the single user profile from database.
     * Returns null if no profile exists yet.
     */
    public UserProfile getUserProfile() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USER_PROFILE,
                null,           // all columns
                null, null, null, null,
                DatabaseHelper.COL_USER_ID + " ASC",
                "1"             // LIMIT 1
        );

        UserProfile profile = null;
        if (cursor.moveToFirst()) {
            profile = cursorToProfile(cursor);
        }
        cursor.close();
        db.close();
        return profile;
    }

    /**
     * Check if user has completed the initial setup.
     */
    public boolean isSetupDone() {
        UserProfile p = getUserProfile();
        return p != null && p.isSetupDone();
    }

    // =====================================================
    // HELPERS
    // =====================================================

    private ContentValues buildContentValues(UserProfile p) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_USER_AGE, p.getAge());
        cv.put(DatabaseHelper.COL_USER_GENDER, p.getGender());
        cv.put(DatabaseHelper.COL_USER_HEIGHT, p.getHeightCm());
        cv.put(DatabaseHelper.COL_USER_WEIGHT, p.getWeightKg());
        cv.put(DatabaseHelper.COL_USER_ACTIVITY, p.getActivityLevel());
        cv.put(DatabaseHelper.COL_USER_GOAL, p.getGoal());
        cv.put(DatabaseHelper.COL_USER_TDEE, p.getTdee());
        cv.put(DatabaseHelper.COL_USER_CALORIE_GOAL, p.getCalorieGoal());
        cv.put(DatabaseHelper.COL_USER_PROTEIN_GOAL, p.getProteinGoal());
        cv.put(DatabaseHelper.COL_USER_CARBS_GOAL, p.getCarbsGoal());
        cv.put(DatabaseHelper.COL_USER_FAT_GOAL, p.getFatGoal());
        return cv;
    }

    private UserProfile cursorToProfile(Cursor cursor) {
        UserProfile p = new UserProfile();
        p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)));
        p.setAge(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_AGE)));
        p.setGender(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_GENDER)));
        p.setHeightCm(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_HEIGHT)));
        p.setWeightKg(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_WEIGHT)));
        p.setActivityLevel(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ACTIVITY)));
        p.setGoal(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_GOAL)));
        p.setTdee(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_TDEE)));
        p.setCalorieGoal(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_CALORIE_GOAL)));
        p.setProteinGoal(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_PROTEIN_GOAL)));
        p.setCarbsGoal(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_CARBS_GOAL)));
        p.setFatGoal(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_FAT_GOAL)));
        p.setSetupDone(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_SETUP_DONE)) == 1);
        return p;
    }
}
