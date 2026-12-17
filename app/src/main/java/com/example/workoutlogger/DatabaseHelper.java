package com.example.workoutlogger;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "workout_logger.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_WORKOUTS = "workouts";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_CATEGORY = "category";
    private static final String COLUMN_EXERCISE = "exercise_name";
    private static final String COLUMN_WEIGHT = "weight";
    private static final String COLUMN_REPS = "reps";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_WORKOUTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CATEGORY + " TEXT, " +
                COLUMN_EXERCISE + " TEXT, " +
                COLUMN_WEIGHT + " REAL, " +
                COLUMN_REPS + " INTEGER)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORKOUTS);
        onCreate(db);
    }

    public long insertWorkout(String category, String exerciseName, double weight, int reps) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CATEGORY, category);
        values.put(COLUMN_EXERCISE, exerciseName);
        values.put(COLUMN_WEIGHT, weight);
        values.put(COLUMN_REPS, reps);
        long result = db.insert(TABLE_WORKOUTS, null, values);
        db.close();
        return result;
    }

    public List<WorkoutModel> getAllWorkouts() {
        List<WorkoutModel> workoutList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WORKOUTS + " ORDER BY " + COLUMN_ID + " ASC", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                String exercise = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXERCISE));
                double weight = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WEIGHT));
                int reps = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REPS));

                workoutList.add(new WorkoutModel(id, category, exercise, weight, reps));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return workoutList;
    }

    public int updateWorkout(int id, double weight, int reps) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_WEIGHT, weight);
        values.put(COLUMN_REPS, reps);
        int rows = db.update(TABLE_WORKOUTS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public void deleteWorkout(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_WORKOUTS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}