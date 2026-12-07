package com.example.signupapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(Context c) {
        super(c, "signup.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "roll_no TEXT UNIQUE NOT NULL, " +
                "reg_date TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    public long insertUser(User u) {
        ContentValues cv = new ContentValues();
        cv.put("username", u.username);
        cv.put("password", u.password);
        cv.put("roll_no", u.rollNo);
        cv.put("reg_date", u.regDate);
        return getWritableDatabase().insert("users", null, cv);
    }

    public boolean exists(String username, String rollNo) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM users WHERE username=? OR roll_no=?",
                new String[]{username, rollNo});
        boolean found = c.moveToFirst();
        c.close();
        return found;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM users", null);
        while (c.moveToNext()) {
            list.add(new User(c.getString(1), c.getString(2), c.getString(3), c.getString(4)));
        }
        c.close();
        return list;
    }
}
