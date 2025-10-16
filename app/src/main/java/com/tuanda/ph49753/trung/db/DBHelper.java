package com.tuanda.ph49753.trung.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.tuanda.ph49753.trung.model.Contact;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "contacts.db";
    private static final int DATABASE_VERSION = 1;


    private static final String TABLE_CONTACTS = "contacts";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_PHONE = "phone";
    private static final String COL_EMAIL = "email";


    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String create = "CREATE TABLE " + TABLE_CONTACTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT, "
                + COL_PHONE + " TEXT, "
                + COL_EMAIL + " TEXT)";
        db.execSQL(create);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }
    public long addContact(Contact c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, c.getName());
        values.put(COL_PHONE, c.getPhone());
        values.put(COL_EMAIL, c.getEmail());
        long id = db.insert(TABLE_CONTACTS, null, values);
        db.close();
        return id;
    }


    public int updateContact(Contact c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, c.getName());
        values.put(COL_PHONE, c.getPhone());
        values.put(COL_EMAIL, c.getEmail());
        int rows = db.update(TABLE_CONTACTS, values, COL_ID + "=?", new String[]{String.valueOf(c.getId())});
        db.close();
        return rows;
    }


    public int deleteContact(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_CONTACTS, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }


    public List<Contact> getAllContacts() {
        List<Contact> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CONTACTS, null, null, null, null, null, COL_NAME + " COLLATE NOCASE ASC");
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Contact c = new Contact();
                    c.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                    c.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)));
                    c.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)));
                    c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)));
                    list.add(c);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        return list;
    }


    public Contact getContactById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CONTACTS, null, COL_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Contact c = new Contact();
            c.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
            c.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)));
            c.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)));
            c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)));
            cursor.close();
            db.close();
            return c;
        }
        if (cursor != null) cursor.close();
        db.close();
        return null;
    }
}

