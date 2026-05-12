package com.example.nutritionmanager.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Utility class for date formatting used throughout the app.
 */
public class DateUtils {

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DISPLAY_FORMAT = "dd/MM/yyyy";

    /**
     * Returns today's date as a YYYY-MM-DD string (for DB storage).
     */
    public static String today() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(new Date());
    }

    /**
     * Formats a DB date string (YYYY-MM-DD) to display format (dd/MM/yyyy).
     */
    public static String toDisplayFormat(String dbDate) {
        try {
            SimpleDateFormat from = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            SimpleDateFormat to = new SimpleDateFormat(DISPLAY_FORMAT, Locale.getDefault());
            return to.format(from.parse(dbDate));
        } catch (Exception e) {
            return dbDate;
        }
    }

    /**
     * Gets a short day label like "T2", "T3" for the history chart.
     */
    public static String toShortDay(String dbDate) {
        try {
            SimpleDateFormat from = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            SimpleDateFormat to = new SimpleDateFormat("EEE", new Locale("vi", "VN"));
            return to.format(from.parse(dbDate));
        } catch (Exception e) {
            return dbDate;
        }
    }
}
