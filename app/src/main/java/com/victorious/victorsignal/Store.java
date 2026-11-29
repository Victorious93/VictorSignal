package com.victorious.victorsignal;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

final class Store extends SQLiteOpenHelper {
    private static final Object SIGNAL_LOCK = new Object();
    private final Context context;
    static final String DEFAULT_ENDPOINT = "https://connectivitycheck.gstatic.com/generate_204";
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("settings", Context.MODE_PRIVATE); }
    Store(Context c) { super(c, "network-history.db", null, 2); context=c.getApplicationContext(); }
    @Override public void onCreate(SQLiteDatabase db) { db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY, ts INTEGER NOT NULL, transport TEXT NOT NULL, validated INTEGER NOT NULL, probe TEXT NOT NULL, ms INTEGER NOT NULL, event TEXT NOT NULL)"); createSignals(db); }
    @Override public void onUpgrade(SQLiteDatabase db,int oldV,int newV) { if(oldV==1&&newV==2){createSignals(db);return;}throw new IllegalStateException("No migration defined"); }
    void add(String transport, boolean validated, String probe, long ms, String event) {
        SQLiteDatabase db = getWritableDatabase(); db.beginTransaction();
        try { db.execSQL("INSERT INTO events(ts,transport,validated,probe,ms,event) VALUES(?,?,?,?,?,?)",new Object[]{System.currentTimeMillis(),transport,validated?1:0,probe,ms,event});
            db.execSQL("DELETE FROM events WHERE id NOT IN (SELECT id FROM events ORDER BY id DESC LIMIT 10000)"); db.setTransactionSuccessful(); }
        finally { db.endTransaction(); }
    }
    List<String[]> rows(int limit) { List<String[]> out = new ArrayList<>(); try(Cursor c=getReadableDatabase().rawQuery("SELECT ts,transport,validated,probe,ms,event FROM events ORDER BY id DESC LIMIT ?",new String[]{Integer.toString(limit)})){ while(c.moveToNext()){String[] row=new String[6]; for(int i=0;i<6;i++)row[i]=c.getString(i);out.add(row);} } return out; }
    private static void createSignals(SQLiteDatabase db){
        db.execSQL("CREATE TABLE signals (id INTEGER PRIMARY KEY, ts INTEGER NOT NULL, slot INTEGER NOT NULL, subscription INTEGER NOT NULL, level INTEGER NOT NULL, radio INTEGER NOT NULL, lte INTEGER NOT NULL, nr INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX signals_series ON signals(slot,subscription,id)");
    }
    void addSignals(List<CellularSampler.Sample> samples){
        synchronized(SIGNAL_LOCK){
        if(samples.isEmpty()||!prefs(context).getBoolean("signal_history",false))return;
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            long ts=System.currentTimeMillis();
            for(CellularSampler.Sample s:samples)db.execSQL("INSERT INTO signals(ts,slot,subscription,level,radio,lte,nr) VALUES(?,?,?,?,?,?,?)",new Object[]{ts,s.slot,s.subscription,s.level,s.radio,s.lte,s.nr});
            db.execSQL("DELETE FROM signals WHERE id NOT IN (SELECT id FROM signals ORDER BY id DESC LIMIT 20000)");
            db.setTransactionSuccessful();
        }finally{db.endTransaction();}
    }
    }
    List<long[]> signalRows(int limit){
        List<long[]> out=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT ts,slot,subscription,level,radio,lte,nr FROM signals ORDER BY id DESC LIMIT ?",new String[]{Integer.toString(limit)})){
            while(c.moveToNext()){long[] row=new long[7];for(int i=0;i<7;i++)row[i]=c.getLong(i);out.add(row);}
        }return out;
    }
    void clearSignals(){synchronized(SIGNAL_LOCK){prefs(context).edit().putBoolean("signal_history",false).putBoolean("signal_alerts",false).apply();getWritableDatabase().delete("signals",null,null);}}
    void clear() { getWritableDatabase().delete("events",null,null); }
}
