package com.example.apirest.electricity;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Local SQLite database helper for caching the 24 hourly PVPC electricity prices.
 */
public class ElectricityDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricity_prices.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_PRICES = "pvpc_prices";
    private static final String COL_ID = "_id";
    private static final String COL_DATE = "price_date";
    private static final String COL_HOUR = "hour_range";
    private static final String COL_PCB_MWH = "pcb_mwh";
    private static final String COL_CYM_MWH = "cym_mwh";

    public ElectricityDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_PRICES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_DATE + " TEXT NOT NULL, "
                + COL_HOUR + " TEXT NOT NULL, "
                + COL_PCB_MWH + " REAL NOT NULL, "
                + COL_CYM_MWH + " REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRICES);
        onCreate(db);
    }

    /**
     * Replaces all cached prices with the 24 hourly entries for the given date.
     */
    public void savePricesForDate(String date, List<HourlyPrice> prices) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_PRICES, null, null);
            for (HourlyPrice price : prices) {
                ContentValues values = new ContentValues();
                values.put(COL_DATE, date);
                values.put(COL_HOUR, price.getHour());
                values.put(COL_PCB_MWH, price.getPcbMwh());
                values.put(COL_CYM_MWH, price.getCymMwh());
                db.insert(TABLE_PRICES, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Reads cached hourly prices for the specified date in chronological order.
     */
    public List<HourlyPrice> getPricesForDate(String date) {
        List<HourlyPrice> result = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String[] columns = {COL_DATE, COL_HOUR, COL_PCB_MWH, COL_CYM_MWH};
        try (Cursor cursor = db.query(
                TABLE_PRICES,
                columns,
                COL_DATE + " = ?",
                new String[]{date},
                null,
                null,
                COL_ID + " ASC")) {
            int dateIdx = cursor.getColumnIndexOrThrow(COL_DATE);
            int hourIdx = cursor.getColumnIndexOrThrow(COL_HOUR);
            int pcbIdx = cursor.getColumnIndexOrThrow(COL_PCB_MWH);
            int cymIdx = cursor.getColumnIndexOrThrow(COL_CYM_MWH);

            while (cursor.moveToNext()) {
                result.add(new HourlyPrice(
                        cursor.getString(dateIdx),
                        cursor.getString(hourIdx),
                        cursor.getDouble(pcbIdx),
                        cursor.getDouble(cymIdx)
                ));
            }
        }
        return result;
    }

    /**
     * Clears all cached hourly prices.
     */
    public void clearAll() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_PRICES, null, null);
    }
}
