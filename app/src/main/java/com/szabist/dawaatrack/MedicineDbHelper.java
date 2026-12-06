package com.szabist.dawaatrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** SQLite data source for medicines. Use {@link #getInstance(Context)}. */
public class MedicineDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "dawaatrack.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "medicines";
    public static final String COL_ID = "_id";
    public static final String COL_NAME = "name";
    public static final String COL_STRENGTH = "strength";
    public static final String COL_TIME = "dose_time";
    public static final String COL_STOCK = "stock";
    public static final String COL_THRESHOLD = "threshold";
    public static final String COL_STATUS = "status";

    private static MedicineDbHelper instance;

    public static synchronized MedicineDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new MedicineDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private MedicineDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_STRENGTH + " TEXT NOT NULL, "
                + COL_TIME + " TEXT NOT NULL, "
                + COL_STOCK + " INTEGER NOT NULL, "
                + COL_THRESHOLD + " INTEGER NOT NULL, "
                + COL_STATUS + " TEXT NOT NULL DEFAULT '" + Medicine.STATUS_PENDING + "')");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private void seed(SQLiteDatabase db) {
        Medicine[] samples = {
                new Medicine("Panadol", "500 mg", "08:00 AM", 24, 10),
                new Medicine("Augmentin", "625 mg", "02:00 PM", 6, 8),
                new Medicine("Glucophage", "500 mg", "09:00 PM", 30, 10),
                new Medicine("Brufen", "400 mg", "01:00 PM", 4, 5),
                new Medicine("Disprin", "300 mg", "07:00 AM", 18, 6),
                new Medicine("Vitamin D3", "50,000 IU", "10:00 AM", 12, 4)
        };
        for (Medicine medicine : samples) {
            db.insert(TABLE, null, toValues(medicine, true));
        }
    }

    // ------------------------------------------------------------------ create

    /** @return the new row id, or -1 if the insert failed. */
    public long insertMedicine(Medicine medicine) {
        long id = getWritableDatabase().insert(TABLE, null, toValues(medicine, true));
        if (id != -1L) {
            medicine.setId(id);
        }
        return id;
    }

    // -------------------------------------------------------------------- read

    public List<Medicine> getAllMedicines() {
        return query(null, null);
    }

    /** Medicines whose stock is at or below their own threshold. */
    public List<Medicine> getLowStockMedicines() {
        return query(COL_STOCK + " <= " + COL_THRESHOLD, null);
    }

    /** Medicines that already have a dose action recorded (Taken, Snoozed or Skipped). */
    public List<Medicine> getHistoryMedicines() {
        return query(COL_STATUS + " <> ?", new String[]{Medicine.STATUS_PENDING});
    }

    public Medicine getMedicine(long id) {
        List<Medicine> result = query(COL_ID + " = ?", new String[]{String.valueOf(id)});
        return result.isEmpty() ? null : result.get(0);
    }

    // ------------------------------------------------------------------ update

    public int updateStock(long id, int stock) {
        ContentValues values = new ContentValues();
        values.put(COL_STOCK, Math.max(0, stock));
        return updateById(id, values);
    }

    public int updateStatus(long id, String status) {
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, status);
        return updateById(id, values);
    }

    public int updateStockAndStatus(long id, int stock, String status) {
        ContentValues values = new ContentValues();
        values.put(COL_STOCK, Math.max(0, stock));
        values.put(COL_STATUS, status);
        return updateById(id, values);
    }

    /** Edits the user-editable fields (status is left untouched). */
    public int updateMedicine(Medicine medicine) {
        return updateById(medicine.getId(), toValues(medicine, false));
    }

    // ------------------------------------------------------------------ delete

    public int deleteMedicine(long id) {
        return getWritableDatabase().delete(TABLE, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // ----------------------------------------------------------------- helpers

    private int updateById(long id, ContentValues values) {
        return getWritableDatabase().update(TABLE, values, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    private List<Medicine> query(String selection, String[] args) {
        List<Medicine> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE, null, selection, args, null, null, COL_ID + " ASC")) {
            while (c.moveToNext()) {
                list.add(new Medicine(
                        c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                        c.getString(c.getColumnIndexOrThrow(COL_STRENGTH)),
                        c.getString(c.getColumnIndexOrThrow(COL_TIME)),
                        c.getInt(c.getColumnIndexOrThrow(COL_STOCK)),
                        c.getInt(c.getColumnIndexOrThrow(COL_THRESHOLD)),
                        c.getString(c.getColumnIndexOrThrow(COL_STATUS))));
            }
        }
        return list;
    }

    private static ContentValues toValues(Medicine medicine, boolean includeStatus) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, medicine.getName());
        values.put(COL_STRENGTH, medicine.getStrength());
        values.put(COL_TIME, medicine.getTime());
        values.put(COL_STOCK, medicine.getStock());
        values.put(COL_THRESHOLD, medicine.getThreshold());
        if (includeStatus) {
            values.put(COL_STATUS, medicine.getStatus());
        }
        return values;
    }
}
