package com.victorious.victorsignal;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.telephony.*;
import android.view.WindowInsets;
import android.widget.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CellSecurityActivity extends Activity {
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private TextView result, status;
    private boolean busy;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView label(LinearLayout l,String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xffeaf2f9);t.setPadding(0,dp(6),0,dp(6));l.addView(t);return t;}
    private void button(LinearLayout l,String title,Runnable click){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setOnClickListener(v->click.run());l.addView(b);}
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);ScrollView scroll=new ScrollView(this);LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(16),dp(16),dp(16),dp(16));scroll.addView(l);setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return i;});
        label(l,"Cellular security",25);
        label(l,"IMSI-catcher awareness: observations can indicate increased exposure, but cannot prove or rule out a rogue base station. Ordinary coverage changes, roaming and carrier maintenance can cause similar behavior.",15);
        Switch monitoring=new Switch(this);monitoring.setText("Monitor legacy 2G exposure and downgrades");monitoring.setChecked(Store.prefs(this).getBoolean("cell_security",false));l.addView(monitoring);
        monitoring.setOnCheckedChangeListener((v,on)->{Store.prefs(this).edit().putBoolean("cell_security",on).apply();refreshStatus();});
        status=label(l,"",14);
        button(l,"Grant phone state permission",()->requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE},81));
        button(l,"Grant precise location for cell audit",()->requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION},82));
        button(l,"Audit current cellular environment",()->run(this::audit));
        label(l,"Protection settings",20);
        label(l,"Disable Allow 2G per SIM where supported. On compatible Android 16 devices, enable mobile network security notifications for unencrypted connections and identifier disclosures. Keep Android and modem firmware updated. These settings are managed by Android; this app cannot verify or force them.",14);
        button(l,"Open mobile network settings",()->openSettings(Settings.ACTION_WIRELESS_SETTINGS));
        button(l,"Open security settings",()->openSettings(Settings.ACTION_SECURITY_SETTINGS));
        label(l,"Rooted-device diagnostics",20);
        label(l,"Optional read-only compatibility check. It checks root identity and whether /dev/diag is visible/readable; it does not open the diagnostic device or capture signaling. A positive result does not establish modem compatibility.",14);
        button(l,"Check root diagnostic capability",()->new AlertDialog.Builder(this).setTitle("Request root access?").setMessage("Only fixed read-only capability checks will be executed. No modem changes or captures.").setNegativeButton("Cancel",null).setPositiveButton("Check",(d,w)->run(WifiCommands::cellDiagnosticCapability)).show());
        result=label(l,"No audit performed.",14);result.setTextIsSelectable(true);
        button(l,"Android cellular security guidance",()->openLink("https://source.android.com/docs/security/features/cellular-security"));
        button(l,"Back",this::finish);
    }
    private void refreshStatus(){
        if(status==null)return;
        boolean enabled=Store.prefs(this).getBoolean("cell_security",false);
        status.setText("Android security patch: "+Build.VERSION.SECURITY_PATCH+"\n"+(!enabled?"Monitoring disabled":Build.VERSION.SDK_INT<28?"Monitoring requires Android 9+":checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED?"Phone permission required":MonitorService.running?"Monitoring enabled; observations depend on modem availability":"Start monitoring on Home. Alerts require notification permission."));
    }
    @Override protected void onResume(){super.onResume();refreshStatus();}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);refreshStatus();}
    private void openSettings(String action){try{startActivity(new Intent(action));}catch(ActivityNotFoundException e){startActivity(new Intent(Settings.ACTION_SETTINGS));}}
    private void openLink(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(ActivityNotFoundException e){result.setText("No browser available.");}}
    private void run(java.util.concurrent.Callable<String> action){
        if(busy)return;busy=true;result.setText("Checking…");
        worker.execute(()->{String value;try{value=action.call();}catch(Exception e){value="Unavailable: "+e.getClass().getSimpleName();}final String text=value;runOnUiThread(()->{busy=false;if(!isDestroyed())result.setText(text);});});
    }
    private String audit(){
        StringBuilder out=new StringBuilder("Passive cellular audit\n");
        List<CellularSampler.Sample> samples=new CellularSampler(this).read();
        if(samples.isEmpty())out.append("No accessible per-SIM readings. Check permission, SIM and Android version.\n");
        for(CellularSampler.Sample s:samples){
            out.append("SIM ").append(s.slot+1).append(": ").append(NetworkInspector.radio(s.radio));
            if(CellSecurityPolicy.legacy(s.radio))out.append(" — 2G exposure observed");
            else if(s.radio==0)out.append(" — unknown");
            out.append('\n');
        }
        if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED)return out+"\nPrecise location permission required for Android cell inventory. No GPS or cell identities are recorded.";
        try{
            TelephonyManager tm=getSystemService(TelephonyManager.class);
            List<CellInfo> cells=tm==null?null:tm.getAllCellInfo();
            if(cells==null||cells.isEmpty())return out+"\nCell inventory unavailable. Enable location if required; the modem may not expose neighbors.";
            int registered=0,gsm=0,lte=0,nr=0,other=0;long oldest=0;long now=SystemClock.elapsedRealtime();
            for(CellInfo c:cells){
                if(c.isRegistered())registered++;
                if(c instanceof CellInfoGsm)gsm++;else if(c instanceof CellInfoLte)lte++;else if(Build.VERSION.SDK_INT>=29&&c instanceof CellInfoNr)nr++;else other++;
                long ts=Build.VERSION.SDK_INT>=30?c.getTimestampMillis():c.getTimeStamp()/1000000L;
                if(ts>0&&ts<=now)oldest=Math.max(oldest,now-ts);
            }
            out.append("\nDevice-reported cells: ").append(cells.size()).append("\nRegistered: ").append(registered).append("\nGSM: ").append(gsm).append(" · LTE: ").append(lte).append(" · NR: ").append(nr).append(" · Other: ").append(other).append("\nOldest known reading: ").append(oldest/1000).append(" s (cached; age may be unavailable).\nNeighbor counts are incomplete and not evidence of a fake tower.");
        }catch(RuntimeException e){out.append("\nCell inventory unavailable: ").append(e.getClass().getSimpleName());}
        return out.toString();
    }
    @Override protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
}
