package com.example.sqlitecrud;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database info
    private static final String DB_NAME    = "StudentsDB";
    private static final int    DB_VERSION = 1;

    // Table & columns
    private static final String TABLE_STUDENTS = "students";
    private static final String COL_ID     = "id";
    private static final String COL_NAME   = "name";
    private static final String COL_COURSE = "course";
    private static final String COL_AGE    = "age";

    private static final String CREATE_TABLE =
        "CREATE TABLE " + TABLE_STUDENTS + " (" +
        COL_ID     + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COL_NAME   + " TEXT NOT NULL, " +
        COL_COURSE + " TEXT NOT NULL, " +
        COL_AGE    + " INTEGER NOT NULL" +
        ");";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        onCreate(db);
    }

    // ─── CREATE ──────────────────────────────────────────────────────────────
    public long addStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,   student.getName());
        cv.put(COL_COURSE, student.getCourse());
        cv.put(COL_AGE,    student.getAge());
        long id = db.insert(TABLE_STUDENTS, null, cv);
        db.close();
        return id;
    }

    // ─── READ (all) ───────────────────────────────────────────────────────────
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_STUDENTS + " ORDER BY " + COL_NAME;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Student s = new Student(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_AGE))
                );
                list.add(s);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // ─── READ (single) ────────────────────────────────────────────────────────
    public Student getStudent(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
            null,
            COL_ID + "=?",
            new String[]{String.valueOf(id)},
            null, null, null);

        Student student = null;
        if (cursor != null && cursor.moveToFirst()) {
            student = new Student(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_AGE))
            );
            cursor.close();
        }
        db.close();
        return student;
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────
    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,   student.getName());
        cv.put(COL_COURSE, student.getCourse());
        cv.put(COL_AGE,    student.getAge());
        int rows = db.update(TABLE_STUDENTS, cv,
            COL_ID + "=?",
            new String[]{String.valueOf(student.getId())});
        db.close();
        return rows;
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────
    public void deleteStudent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENTS,
            COL_ID + "=?",
            new String[]{String.valueOf(id)});
        db.close();
    }

    // ─── COUNT ────────────────────────────────────────────────────────────────
    public int getStudentCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_STUDENTS, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }
}
