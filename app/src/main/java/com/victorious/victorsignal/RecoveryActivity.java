package com.victorious.victorsignal;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioManager;
import android.net.*;
import android.net.wifi.WifiManager;
import android.os.*;
import android.telephony.*;
import android.view.*;
import android.widget.*;
import java.util.List;
import java.util.concurrent.*;
import rikka.shizuku.Shizuku;
public final class RecoveryActivity extends Activity {
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final Handler ui=new Handler(Looper.getMainLooper());
    private TextView output;private boolean busy,bound;private volatile boolean visible;private volatile IWifiOperations service;
    private Shizuku.UserServiceArgs args;
    private final Shizuku.OnRequestPermissionResultListener permissionListener=(code,result)->ui.post(()->{if(!isDestroyed()&&code==71){if(result==PackageManager.PERMISSION_GRANTED)connect();else output.setText("Shizuku permission denied.");}});
    private final ServiceConnection connection=new ServiceConnection(){
        @Override public void onServiceConnected(ComponentName name,IBinder binder){service=IWifiOperations.Stub.asInterface(binder);if(!isDestroyed())output.setText("Shizuku service connected. Check capabilities before use.");}
        @Override public void onServiceDisconnected(ComponentName name){service=null;if(!isDestroyed())output.setText("Shizuku service disconnected.");}
    };
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void label(LinearLayout l,String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xffeaf2f9);l.addView(t);}
    private void button(LinearLayout l,String title,Runnable action){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setOnClickListener(v->action.run());l.addView(b);}
    @Override public void onCreate(Bundle state){super.onCreate(state);
        ScrollView scroll=new ScrollView(this);LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(18),dp(24),dp(18),dp(24));scroll.addView(l);setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return i;});
        label(l,"Privileged network recovery",25);label(l,"Manual operations only. Root and Shizuku are optional. Wi-Fi recovery can interrupt calls, tethering and transfers. No cellular reset or automatic privileged changes are enabled.",14);
        output=new TextView(this);output.setTextColor(0xff63e3b4);output.setTextIsSelectable(true);output.setText("Select a backend and check capabilities.");l.addView(output);
        args=new Shizuku.UserServiceArgs(new ComponentName(this,WifiUserService.class)).daemon(false).processNameSuffix("wifi_recovery").version(2);
        Shizuku.addRequestPermissionResultListener(permissionListener);
        button(l,"Connect Shizuku / Sui",this::connect);
        button(l,"Check Shizuku capability",()->run(false,0));button(l,"Check root capability (requests root)",()->run(true,0));
        button(l,"Request scan via Shizuku",()->run(false,1));button(l,"Request scan via root",()->run(true,1));
        button(l,"Grant phone state permission",()->requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE},72));
        button(l,"Restart Wi-Fi via Shizuku root",()->confirm(false));button(l,"Restart Wi-Fi via root",()->confirm(true));
        button(l,"Open Android internet settings",()->startActivity(new Intent(Build.VERSION.SDK_INT>=29?android.provider.Settings.Panel.ACTION_INTERNET_CONNECTIVITY:android.provider.Settings.ACTION_WIRELESS_SETTINGS)));
        button(l,"Back",this::finish);
    }
    @Override protected void onResume(){super.onResume();visible=true;}
    @Override protected void onPause(){visible=false;super.onPause();}
    private void connect(){
        try{if(!Shizuku.pingBinder()){output.setText("Shizuku/Sui is not running or not compatible.");return;}
            if(Shizuku.isPreV11()){output.setText("Shizuku v11 or newer is required.");return;}
            if(Shizuku.checkSelfPermission()!=PackageManager.PERMISSION_GRANTED){
                if(Shizuku.shouldShowRequestPermissionRationale()){output.setText("Permission unavailable. Review permission in Shizuku.");return;}Shizuku.requestPermission(71);return;}
            if(bound){output.setText(service==null?"Waiting for Shizuku service. Reopen this screen if it does not connect.":"Already connected.");return;}
            Shizuku.bindUserService(args,connection);bound=true;output.setText("Connecting to Shizuku service…");
        }catch(RuntimeException e){output.setText("Shizuku unavailable: "+e.getClass().getSimpleName());}
    }
    private boolean callsIdle(){
        try{
            AudioManager audio=getSystemService(AudioManager.class);
            if(audio==null||audio.getMode()!=AudioManager.MODE_NORMAL)return false;
            if(!getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY))return true;
            if(checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED)return false;
            TelephonyManager tm=getSystemService(TelephonyManager.class);
            if(tm==null||tm.getCallState()!=TelephonyManager.CALL_STATE_IDLE)return false;
            SubscriptionManager sm=getSystemService(SubscriptionManager.class);
            List<SubscriptionInfo> list=sm==null?null:sm.getActiveSubscriptionInfoList();
            if(list==null)return false;
            for(SubscriptionInfo sub:list){
                TelephonyManager sim=tm.createForSubscriptionId(sub.getSubscriptionId());
                int state=Build.VERSION.SDK_INT>=31?sim.getCallStateForSubscription():sim.getCallState();
                if(state!=TelephonyManager.CALL_STATE_IDLE)return false;
            }
            return true;
        }catch(RuntimeException e){return false;}
    }
    private String gate(){
        if(!visible)return "Recovery requires this screen to remain visible.";
        try{WifiManager wifi=getApplicationContext().getSystemService(WifiManager.class);ConnectivityManager cm=getSystemService(ConnectivityManager.class);
            boolean vpn=false;for(Network n:cm.getAllNetworks()){NetworkCapabilities c=cm.getNetworkCapabilities(n);if(c!=null&&c.hasTransport(NetworkCapabilities.TRANSPORT_VPN))vpn=true;}
            long last=Store.prefs(this).getLong("last_wifi_restart_elapsed",-1);
            return RecoveryGate.blocked(callsIdle(),wifi!=null&&wifi.isWifiEnabled(),vpn,true,SystemClock.elapsedRealtime(),last);
        }catch(RuntimeException e){return "Cannot verify safe recovery conditions.";}
    }
    private void confirm(boolean root){if(busy)return;new AlertDialog.Builder(this).setTitle("Restart Wi-Fi subsystem?").setMessage("This can disconnect devices and interrupt Wi-Fi calling or ongoing transfers. Confirm that no hotspot, tethering, critical transfer or call is in use. A five-minute cooldown applies.").setNegativeButton("Cancel",null).setPositiveButton("Confirm and restart",(d,w)->run(root,2)).show();}
    private void run(boolean root,int action){
        if(busy)return;
        if(!root&&(service==null||!Shizuku.pingBinder())){output.setText("Connect Shizuku first.");return;}
        if(action==2){String reason=gate();if(reason!=null){output.setText(reason);return;}}
        busy=true;output.setText("Working…");
        final IWifiOperations remote=service;
        worker.execute(()->{
            String result;
            try{
                if(action==2){String reason=gate();if(reason!=null){complete(reason);return;}if(!Store.prefs(this).edit().putLong("last_wifi_restart_elapsed",SystemClock.elapsedRealtime()).commit()){complete("Unable to persist cooldown; restart blocked.");return;}}
                if(root)result=action==0?WifiCommands.capability(true):WifiCommands.execute(true,action==2);
                else result=action==0?remote.capability():action==1?remote.scan():remote.recover();
                if(action==2){
                    Store log=new Store(this);try{NetworkInspector.Snapshot snap=new NetworkInspector(this).snapshot();log.add(snap.transport,snap.validated,"Passive only",-1,"Manual Wi-Fi restart: "+(result.startsWith("Request accepted")?"request accepted":"not confirmed"));}finally{log.close();}
                }
            }catch(Exception e){result="Operation unavailable: "+e.getClass().getSimpleName();}
            complete(result);
        });
    }
    private void complete(String result){ui.post(()->{busy=false;if(!isDestroyed())output.setText(result);});}
    @Override protected void onDestroy(){Shizuku.removeRequestPermissionResultListener(permissionListener);if(bound)try{Shizuku.unbindUserService(args,connection,true);}catch(RuntimeException ignored){}service=null;worker.shutdownNow();super.onDestroy();}
}
