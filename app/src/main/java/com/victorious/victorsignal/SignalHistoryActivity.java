package com.victorious.victorsignal;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.*;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.Manifest;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;

public final class SignalHistoryActivity extends Activity {
    private final ExecutorService io=Executors.newSingleThreadExecutor();
    private final Handler ui=new Handler(Looper.getMainLooper());
    private Store store;private LinearLayout charts;private TextView status;private boolean visible;
    private final Runnable refresh=new Runnable(){@Override public void run(){if(!visible)return;reload();ui.postDelayed(this,15000);}};
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView label(LinearLayout parent,String text,int size){
        TextView t=new TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(0xffeaf2f9);t.setPadding(0,dp(5),0,dp(5));parent.addView(t);return t;
    }
    private void button(LinearLayout parent,String text,Runnable click){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setOnClickListener(v->click.run());parent.addView(b);}
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);store=new Store(this);
        ScrollView scroll=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(16),dp(16),dp(16),dp(16));scroll.addView(root);setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return i;});
        label(root,"Cellular signal history",24);
        label(root,"Samples are cached observations from Android, collected at the monitor interval. LTE RSRP and 5G NR SS-RSRP use separate series. Missing values are not zero. No location or cell identifiers are collected.",14);
        Switch history=new Switch(this);history.setText("Record local cellular history");history.setChecked(Store.prefs(this).getBoolean("signal_history",false));root.addView(history);
        Switch alerts=new Switch(this);alerts.setText("Alert on weak or unstable signal");alerts.setChecked(Store.prefs(this).getBoolean("signal_alerts",false));alerts.setEnabled(history.isChecked());root.addView(alerts);
        history.setOnCheckedChangeListener((v,on)->{Store.prefs(this).edit().putBoolean("signal_history",on).apply();alerts.setEnabled(on);if(!on){alerts.setChecked(false);Store.prefs(this).edit().putBoolean("signal_alerts",false).apply();}reload();});
        alerts.setOnCheckedChangeListener((v,on)->Store.prefs(this).edit().putBoolean("signal_alerts",on).apply());
        button(root,"Grant phone state permission",()->requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE},83));
        button(root,"Refresh history",this::reload);
        button(root,"Delete cellular history",()->new AlertDialog.Builder(this).setTitle("Delete cellular samples?").setMessage("Existing cellular history will be deleted and future recording disabled. Network event history remains separate.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{history.setChecked(false);alerts.setChecked(false);Store.prefs(this).edit().putBoolean("signal_history",false).putBoolean("signal_alerts",false).apply();io.execute(()->{try{store.clearSignals();ui.post(()->{if(!isDestroyed())reload();});}catch(RuntimeException e){ui.post(()->{if(!isDestroyed())status.setText("Deletion failed. Try again.");});}});}).show());
        status=label(root,"Loading…",14);charts=new LinearLayout(this);charts.setOrientation(LinearLayout.VERTICAL);root.addView(charts);
        button(root,"Back",this::finish);
    }
    @Override protected void onResume(){super.onResume();visible=true;ui.removeCallbacks(refresh);ui.post(refresh);}
    @Override protected void onPause(){visible=false;ui.removeCallbacks(refresh);super.onPause();}
    private void reload(){
        if(!visible||io.isShutdown())return;
        io.execute(()->{try{List<long[]> rows=store.signalRows(1200);ui.post(()->{if(visible&&!isDestroyed())show(rows);});}catch(RuntimeException e){ui.post(()->{if(visible&&!isDestroyed())status.setText("History unavailable: "+e.getClass().getSimpleName());});}});
    }
    private void show(List<long[]> rows){
        String state=Build.VERSION.SDK_INT<28?"Cellular signal sampling requires Android 9+":checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED?"Phone permission required":!Store.prefs(this).getBoolean("signal_history",false)?"Recording disabled":MonitorService.running?"Monitoring active":"Start monitoring on Home";
        status.setText(state+"\n"+rows.size()+" recent samples loaded; charts show up to 100 per series.");
        charts.removeAllViews();
        LinkedHashMap<String,List<long[]>> grouped=new LinkedHashMap<>();
        for(long[] row:rows){
            String key=row[1]+":"+row[2];List<long[]> series=grouped.get(key);
            if(series==null){if(grouped.size()>=8)continue;series=new ArrayList<>();grouped.put(key,series);}
            if(series.size()<100)series.add(row);
        }
        if(grouped.isEmpty()){label(charts,"No recorded samples.",15);return;}
        for(List<long[]> series:grouped.values()){
            long[] latest=series.get(0);
            Collections.reverse(series);
            label(charts,"SIM slot "+(latest[1]+1)+" · local subscription "+latest[2],18);
            label(charts,"Latest: "+(latest[3]>=0?latest[3]+"/4":"unavailable")+" · "+NetworkInspector.radio((int)latest[4])+" · "+java.text.DateFormat.getDateTimeInstance().format(new Date(latest[0])),13);
            label(charts,"Android signal level (0–4)",14);addGraph(series,3,0,4,0xff63e3b4);
            label(charts,"LTE RSRP (dBm)",14);addGraph(series,5,-160,-30,0xff70bdff);
            label(charts,"5G NR SS-RSRP (dBm)",14);addGraph(series,6,-160,-30,0xffe2ac67);
        }
    }
    private void addGraph(List<long[]> rows,int index,int low,int high,int color){
        SignalGraph view=new SignalGraph(this,rows,index,low,high,color);charts.addView(view,new LinearLayout.LayoutParams(-1,dp(125)));
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(request==83)reload();}
    @Override protected void onDestroy(){io.shutdown();new Thread(()->{try{io.awaitTermination(15,TimeUnit.SECONDS);}catch(InterruptedException e){Thread.currentThread().interrupt();}if(io.isTerminated())store.close();}).start();super.onDestroy();}
    private static final class SignalGraph extends View{
        final List<long[]> rows;final int index,low,high,color;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        SignalGraph(android.content.Context c,List<long[]> rows,int index,int low,int high,int color){super(c);this.rows=rows;this.index=index;this.low=low;this.high=high;this.color=color;setContentDescription("Signal history graph. Latest signal level and radio are described above.");}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float d=getResources().getDisplayMetrics().density,l=38*d,r=getWidth()-8*d,t=12*d,b=getHeight()-14*d;if(r<=l||b<=t)return;
            p.setTextSize(10*d);p.setStrokeWidth(d);p.setColor(0xff879bad);
            for(int i=0;i<=4;i++){float y=b-(b-t)*i/4;p.setColor(0xff354559);c.drawLine(l,y,r,y,p);p.setColor(0xffa8b9cc);c.drawText(Integer.toString(low+(high-low)*i/4),2*d,y+3*d,p);}
            boolean previous=false,any=false;float px=0,py=0;long prevTs=0;
            long first=rows.get(0)[0],last=rows.get(rows.size()-1)[0];
            for(int i=0;i<rows.size();i++){
                long[] row=rows.get(i);long v=row[index];
                if(v<low||v>high){previous=false;continue;}
                float x=last>first?(float)(l+(r-l)*Math.max(0,Math.min(1,(row[0]-first)/(double)(last-first)))):l+(r-l)*i/Math.max(1,rows.size()-1);
                float y=b-(b-t)*(v-low)/(high-low);p.setColor(color);p.setStrokeWidth(2*d);
                if(previous&&row[0]>=prevTs&&row[0]-prevTs<=300000)c.drawLine(px,py,x,y,p);
                c.drawCircle(x,y,2*d,p);previous=true;px=x;py=y;prevTs=row[0];any=true;
            }
            if(!any){p.setColor(0xffa8b9cc);c.drawText("No available readings",l+8*d,(b+t)/2,p);}
        }
    }
}
