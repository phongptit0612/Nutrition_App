package com.example.nutritionmanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "nutrition_manager.db";
    public static final int DATABASE_VERSION = 7; 

    public static final String TABLE_USER_PROFILE = "user_profile";
    public static final String TABLE_FOODS = "foods";
    public static final String TABLE_DAILY_LOG = "daily_log";
    public static final String TABLE_WATER_LOG = "water_log";
    public static final String TABLE_WEIGHT_LOG = "weight_log";

    public static final String COL_USER_ID = "id";
    public static final String COL_USER_AGE = "age";
    public static final String COL_USER_GENDER = "gender";
    public static final String COL_USER_HEIGHT = "height_cm";
    public static final String COL_USER_WEIGHT = "weight_kg";
    public static final String COL_USER_ACTIVITY = "activity_level";
    public static final String COL_USER_GOAL = "goal";
    public static final String COL_USER_TDEE = "tdee";
    public static final String COL_USER_CALORIE_GOAL = "calorie_goal";
    public static final String COL_USER_PROTEIN_GOAL = "protein_goal";
    public static final String COL_USER_CARBS_GOAL = "carbs_goal";
    public static final String COL_USER_FAT_GOAL = "fat_goal";
    public static final String COL_USER_SETUP_DONE = "setup_done";

    public static final String COL_FOOD_ID = "id";
    public static final String COL_FOOD_NAME = "name";
    public static final String COL_FOOD_CALORIES = "calories";
    public static final String COL_FOOD_PROTEIN = "protein";
    public static final String COL_FOOD_CARBS = "carbs";
    public static final String COL_FOOD_FAT = "fat";
    public static final String COL_FOOD_UNIT = "unit";
    public static final String COL_FOOD_IS_CUSTOM = "is_custom";
    public static final String COL_FOOD_IS_FAVORITE = "is_favorite";

    public static final String COL_LOG_ID = "id";
    public static final String COL_LOG_DATE = "log_date";
    public static final String COL_LOG_MEAL_TYPE = "meal_type";
    public static final String COL_LOG_FOOD_ID = "food_id";
    public static final String COL_LOG_PORTION = "portion";

    public static final String COL_WATER_ID = "id";
    public static final String COL_WATER_DATE = "log_date";
    public static final String COL_WATER_AMOUNT = "amount_ml";

    public static final String COL_WEIGHT_ID = "id";
    public static final String COL_WEIGHT_DATE = "log_date";
    public static final String COL_WEIGHT_VALUE = "weight_kg";

    private static final String CREATE_USER_PROFILE = "CREATE TABLE " + TABLE_USER_PROFILE + " (" + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_USER_AGE + " INTEGER NOT NULL, " + COL_USER_GENDER + " TEXT NOT NULL, " + COL_USER_HEIGHT + " REAL NOT NULL, " + COL_USER_WEIGHT + " REAL NOT NULL, " + COL_USER_ACTIVITY + " INTEGER NOT NULL, " + COL_USER_GOAL + " TEXT NOT NULL, " + COL_USER_TDEE + " REAL NOT NULL DEFAULT 0, " + COL_USER_CALORIE_GOAL + " REAL NOT NULL DEFAULT 0, " + COL_USER_PROTEIN_GOAL + " REAL NOT NULL DEFAULT 0, " + COL_USER_CARBS_GOAL + " REAL NOT NULL DEFAULT 0, " + COL_USER_FAT_GOAL + " REAL NOT NULL DEFAULT 0, " + COL_USER_SETUP_DONE + " INTEGER NOT NULL DEFAULT 0);";
    private static final String CREATE_FOODS = "CREATE TABLE " + TABLE_FOODS + " (" + COL_FOOD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_FOOD_NAME + " TEXT NOT NULL, " + COL_FOOD_CALORIES + " REAL NOT NULL, " + COL_FOOD_PROTEIN + " REAL NOT NULL DEFAULT 0, " + COL_FOOD_CARBS + " REAL NOT NULL DEFAULT 0, " + COL_FOOD_FAT + " REAL NOT NULL DEFAULT 0, " + COL_FOOD_UNIT + " TEXT NOT NULL DEFAULT '100g', " + COL_FOOD_IS_CUSTOM + " INTEGER NOT NULL DEFAULT 0, " + COL_FOOD_IS_FAVORITE + " INTEGER NOT NULL DEFAULT 0);";
    private static final String CREATE_DAILY_LOG = "CREATE TABLE " + TABLE_DAILY_LOG + " (" + COL_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_LOG_DATE + " TEXT NOT NULL, " + COL_LOG_MEAL_TYPE + " TEXT NOT NULL, " + COL_LOG_FOOD_ID + " INTEGER NOT NULL, " + COL_LOG_PORTION + " REAL NOT NULL DEFAULT 1.0, FOREIGN KEY (" + COL_LOG_FOOD_ID + ") REFERENCES " + TABLE_FOODS + "(" + COL_FOOD_ID + "));";
    private static final String CREATE_WATER_LOG = "CREATE TABLE " + TABLE_WATER_LOG + " (" + COL_WATER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_WATER_DATE + " TEXT NOT NULL UNIQUE, " + COL_WATER_AMOUNT + " INTEGER NOT NULL DEFAULT 0);";
    private static final String CREATE_WEIGHT_LOG = "CREATE TABLE " + TABLE_WEIGHT_LOG + " (" + COL_WEIGHT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_WEIGHT_DATE + " TEXT NOT NULL, " + COL_WEIGHT_VALUE + " REAL NOT NULL);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USER_PROFILE);
        db.execSQL(CREATE_FOODS);
        db.execSQL(CREATE_DAILY_LOG);
        db.execSQL(CREATE_WATER_LOG);
        db.execSQL(CREATE_WEIGHT_LOG);
        db.execSQL("PRAGMA foreign_keys = ON;");
        insertMockFoods(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 6) {

            try {
                
                db.execSQL("INSERT OR IGNORE INTO " + TABLE_FOODS + " (" + COL_FOOD_NAME + ", " + COL_FOOD_CALORIES + ", " + COL_FOOD_PROTEIN + ", " + COL_FOOD_CARBS + ", " + COL_FOOD_FAT + ", " + COL_FOOD_UNIT + ", " + COL_FOOD_IS_CUSTOM + ") VALUES " +
                        "('Chuối', 89, 1.1, 22.8, 0.3, '1 quả trung bình', 0)," +
                        "('Táo', 52, 0.3, 13.8, 0.2, '1 quả trung bình', 0)," +
                        "('Ổi', 68, 2.6, 14.3, 0.9, '1 quả trung bình', 0);");
            } catch (Exception e) {
                
                rebuildDatabase(db);
            }
        } else {
            
            rebuildDatabase(db);
        }
    }

    private void rebuildDatabase(SQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DAILY_LOG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WATER_LOG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WEIGHT_LOG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOODS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_PROFILE);
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.execSQL("PRAGMA foreign_keys = ON;");
    }

    private void insertMockFoods(SQLiteDatabase db) {
        
        insertFood(db, "Cơm trắng",       130, 2.7,  28.2, 0.3, "1 bát con");
        insertFood(db, "Bánh mì kẹp thịt", 450, 15.0, 50.0, 18.0, "1 cái");

        insertFood(db, "Phở bò (Bát thường)", 450, 25.0, 55.0, 15.0, "1 bát");
        insertFood(db, "Bún bò Huế",      480, 22.0, 58.0, 16.0, "1 bát trung bình");
        insertFood(db, "Bún riêu cua",    400, 15.0, 50.0, 14.0, "1 bát");

        insertFood(db, "Bún chả",         550, 25.0, 60.0, 22.0, "1 suất đầy đủ");
        insertFood(db, "Bánh cuốn",       350, 10.0, 55.0, 8.0,  "1 đĩa (5-7 cái)");
        insertFood(db, "Gỏi cuốn tôm thịt", 60,  4.0,  9.0,  1.0,  "1 cuốn");
        insertFood(db, "Bánh xèo",        350, 12.0, 40.0, 15.0, "1 cái");

        insertFood(db, "Nước lọc",          0,  0.0,  0.0,  0.0, "1 ly (250ml)");
        insertFood(db, "Cà phê sữa đá",    120, 2.0, 22.0,  4.0, "1 ly");
        insertFood(db, "Nước cam tươi",     45,  0.7, 10.4, 0.2, "100ml");
        insertFood(db, "Bia (Lon/Chai)",   140, 1.0, 12.0,  0.0, "330ml");

        insertFood(db, "Chuối",            89,  1.1, 22.8, 0.3, "1 quả trung bình");
        insertFood(db, "Táo",              52,  0.3, 13.8, 0.2, "1 quả trung bình");
        insertFood(db, "Xoài chín",        60,  0.8, 15.0, 0.4, "100g");
        insertFood(db, "Dưa hấu",          30,  0.6, 7.6,  0.2, "1 miếng lớn");
        insertFood(db, "Bơ (Avocado)",     160, 2.0, 8.5,  14.7, "1/2 quả");
        insertFood(db, "Ổi",               68,  2.6, 14.3, 0.9, "1 quả trung bình");
        insertFood(db, "Cam",              47,  0.9, 11.8, 0.1, "1 quả");

        insertFood(db, "Rau muống luộc",   19,  2.0, 3.1,  0.2, "1 đĩa nhỏ");
        insertFood(db, "Bông cải xanh",    34,  2.8, 6.6,  0.4, "100g");
        insertFood(db, "Cà rốt luộc",      41,  0.9, 9.6,  0.2, "1 củ");
        insertFood(db, "Salad/Xà lách",    15,  1.4, 2.9,  0.2, "1 đĩa");
        insertFood(db, "Khoai lang luộc",  86,  1.6, 20.1, 0.1, "1 củ vừa");
        insertFood(db, "Đậu phụ",          76,  8.0, 1.9,  4.2, "100g");
        insertFood(db, "Nấm hương",        34,  2.2, 6.8,  0.5, "100g");
    }

    private void insertFood(SQLiteDatabase db, String name, double cal,
                             double protein, double carbs, double fat, String unit) {
        ContentValues cv = new ContentValues();
        cv.put(COL_FOOD_NAME, name);
        cv.put(COL_FOOD_CALORIES, cal);
        cv.put(COL_FOOD_PROTEIN, protein);
        cv.put(COL_FOOD_CARBS, carbs);
        cv.put(COL_FOOD_FAT, fat);
        cv.put(COL_FOOD_UNIT, unit);
        cv.put(COL_FOOD_IS_CUSTOM, 0);
        db.insert(TABLE_FOODS, null, cv);
    }
}
