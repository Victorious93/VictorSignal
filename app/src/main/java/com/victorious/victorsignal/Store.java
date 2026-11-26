package com.victorious.victorsignal;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

final class Store extends SQLiteOpenHelper {
    static final String DEFAULT_ENDPOINT = "https://connectivitycheck.gstatic.com/generate_204";
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("settings", Context.MODE_PRIVATE); }
    Store(Context c) { super(c, "network-history.db", null, 1); }
    @Override public void onCreate(SQLiteDatabase db) { db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY, ts INTEGER NOT NULL, transport TEXT NOT NULL, validated INTEGER NOT NULL, probe TEXT NOT NULL, ms INTEGER NOT NULL, event TEXT NOT NULL)"); }
    @Override public void onUpgrade(SQLiteDatabase db,int oldV,int newV) { throw new IllegalStateException("No migration defined"); }
    void add(String transport, boolean validated, String probe, long ms, String event) {
        SQLiteDatabase db = getWritableDatabase(); db.beginTransaction();
        try { db.execSQL("INSERT INTO events(ts,transport,validated,probe,ms,event) VALUES(?,?,?,?,?,?)",new Object[]{System.currentTimeMillis(),transport,validated?1:0,probe,ms,event});
            db.execSQL("DELETE FROM events WHERE id NOT IN (SELECT id FROM events ORDER BY id DESC LIMIT 10000)"); db.setTransactionSuccessful(); }
        finally { db.endTransaction(); }
    }
    List<String[]> rows(int limit) { List<String[]> out = new ArrayList<>(); try(Cursor c=getReadableDatabase().rawQuery("SELECT ts,transport,validated,probe,ms,event FROM events ORDER BY id DESC LIMIT ?",new String[]{Integer.toString(limit)})){ while(c.moveToNext()){String[] row=new String[6]; for(int i=0;i<6;i++)row[i]=c.getString(i);out.add(row);} } return out; }
    void clear() { getWritableDatabase().delete("events",null,null); }
}
