package com.victorious.victorsignal;

import android.app.*;
import android.content.*;
import android.os.*;
import android.net.*;
import java.util.concurrent.*;

public final class MonitorService extends Service {
    static volatile boolean running=false;
    static final String STOP="com.victorious.victorsignal.STOP";
    private CellularSampler sampler; private long lastSignalSample=-1;
    private final java.util.Map<Integer,CellSecurityPolicy> securityPolicies=new java.util.HashMap<>();
    private final java.util.Map<Integer,SignalPolicy> signalPolicies=new java.util.HashMap<>();
    private ScheduledExecutorService executor; private Store store; private NetworkInspector inspector; private final RecoveryPolicy policy=new RecoveryPolicy(); private Network previous; private String previousTransport=""; private boolean first=true; private volatile boolean stopped; private ScheduledFuture<?> task; private ConnectivityManager.NetworkCallback callback;
    @Override public void onCreate(){super.onCreate();store=new Store(this);inspector=new NetworkInspector(this);sampler=new CellularSampler(this);executor=Executors.newSingleThreadScheduledExecutor();NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("monitor","Network monitor",NotificationManager.IMPORTANCE_LOW));nm.createNotificationChannel(new NotificationChannel("alerts","Network alerts",NotificationManager.IMPORTANCE_DEFAULT));}
    @Override public int onStartCommand(Intent intent,int flags,int startId){if(intent!=null&&STOP.equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}if(running)return START_NOT_STICKY;startForeground(1,notification("Monitoring network…",false));running=true;stopped=false;callback=new ConnectivityManager.NetworkCallback(){@Override public void onAvailable(Network n){wake();}@Override public void onLost(Network n){wake();}};try{inspector.cm.registerDefaultNetworkCallback(callback);}catch(RuntimeException e){callback=null;}wake();return START_NOT_STICKY;}
    private void wake(){if(stopped||executor.isShutdown())return;try{executor.execute(()->{if(stopped)return;if(task!=null)task.cancel(false);cycle();});}catch(RejectedExecutionException ignored){}}
    private void cycle(){if(stopped)return;int delay=60;try{android.content.SharedPreferences p=Store.prefs(this);delay=Math.max(15,p.getInt("interval",60));boolean keep=p.getBoolean("probe",false), recovery=p.getBoolean("recovery",false);NetworkInspector.Snapshot s=inspector.snapshot();boolean changed=!first&&(!java.util.Objects.equals(previous,s.network)||!previousTransport.equals(s.transport));if(changed)policy.reset();first=false;previous=s.network;previousTransport=s.transport;NetworkInspector.Probe result=keep?inspector.probe(s.network,p.getString("endpoint",Store.DEFAULT_ENDPOINT)):new NetworkInspector.Probe(s.validated,-1,"Passive only");if(stopped)return;
        collectSignals(p);
        RecoveryPolicy.Action action=policy.observe(result.ok, SystemClock.elapsedRealtime(),keep&&recovery);String event=changed?"Network changed":action==RecoveryPolicy.Action.RETRY?"Retry scheduled":action==RecoveryPolicy.Action.ALERT?"Recovery needs attention":"Sample";store.add(s.transport,s.validated,result.result,result.ms,event);
        NotificationManager nm=getSystemService(NotificationManager.class);nm.notify(1,notification(s.transport+" · "+(s.validated?"Validated":"Not validated")+(keep?" · "+result.result:""),false));if(action==RecoveryPolicy.Action.RETRY)delay=RecoveryPolicy.retrySeconds(delay);if(action==RecoveryPolicy.Action.ALERT)nm.notify(2,notification("Repeated probe failures. Open internet settings to recover.",true));else if(changed&&p.getBoolean("alerts",true))nm.notify(3,notification("Network changed to "+s.transport,true));
    }catch(RuntimeException e){if(!stopped)getSystemService(NotificationManager.class).notify(1,notification("Monitor error: "+e.getClass().getSimpleName(),false));}finally{if(!stopped&&!executor.isShutdown())try{task=executor.schedule(this::cycle,delay,TimeUnit.SECONDS);}catch(RejectedExecutionException ignored){}}}
    private void collectSignals(android.content.SharedPreferences prefs){
        boolean history=prefs.getBoolean("signal_history",false), security=prefs.getBoolean("cell_security",false);
        if(!history)signalPolicies.clear();if(!security)securityPolicies.clear();
        if((!history&&!security)||!sampler.available()){
            signalPolicies.clear();securityPolicies.clear();lastSignalSample=-1;return;
        }
        long now=SystemClock.elapsedRealtime();
        if(lastSignalSample>=0&&now-lastSignalSample<15_000)return;
        lastSignalSample=now;
        java.util.List<CellularSampler.Sample> samples=sampler.read();
        if(stopped||!sampler.available())return;
        if(prefs.getBoolean("cell_security",false))observeSecurity(samples,now);
        if(!prefs.getBoolean("signal_history",false))return;
        store.addSignals(samples);
        java.util.Set<Integer> active=new java.util.HashSet<>();
        StringBuilder alerts=new StringBuilder();
        for(CellularSampler.Sample s:samples){
            active.add(s.subscription);
            if(!prefs.getBoolean("signal_alerts",false))continue;
            SignalPolicy.Event event=signalPolicies.computeIfAbsent(s.subscription,k->new SignalPolicy()).observe(s.level,s.radio,now);
            if(event!=SignalPolicy.Event.NONE){
                if(alerts.length()>0)alerts.append(" · ");
                alerts.append("SIM slot ").append(s.slot+1).append(event==SignalPolicy.Event.WEAK?": repeated low signal":": repeated signal/radio changes");
            }
        }
        signalPolicies.keySet().retainAll(active);
        if(!prefs.getBoolean("signal_alerts",false))signalPolicies.clear();
        if(alerts.length()>0&&!stopped)getSystemService(NotificationManager.class).notify(4,notification(alerts.toString(),true));
    }
    private void observeSecurity(java.util.List<CellularSampler.Sample> samples,long now){
        java.util.Set<Integer> active=new java.util.HashSet<>();StringBuilder message=new StringBuilder();
        for(CellularSampler.Sample s:samples){
            active.add(s.subscription);
            CellSecurityPolicy.Event e=securityPolicies.computeIfAbsent(s.subscription,k->new CellSecurityPolicy()).observe(s.radio,now);
            if(e!=CellSecurityPolicy.Event.NONE){
                if(message.length()>0)message.append(" · ");
                message.append("SIM ").append(s.slot+1).append(e==CellSecurityPolicy.Event.DOWNGRADE_2G?": LTE/NR to 2G exposure":": sustained 2G exposure");
            }
        }
        securityPolicies.keySet().retainAll(active);
        if(message.length()>0&&!stopped&&Store.prefs(this).getBoolean("cell_security",false)){
            String text=message+". Review 2G settings. This is not evidence of an IMSI catcher.";
            getSystemService(NotificationManager.class).notify(5,notification(text,true));
        }
    }
    private Notification notification(String msg,boolean alert){PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,MonitorService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);Notification.Builder b=new Notification.Builder(this,alert?"alerts":"monitor").setSmallIcon(R.drawable.ic_signal).setContentTitle("VictorSignal").setContentText(msg).setStyle(new Notification.BigTextStyle().bigText(msg)).setContentIntent(open).setOngoing(!alert).setOnlyAlertOnce(!alert);if(!alert)b.addAction(new Notification.Action.Builder(null,"Stop",stop).build());return b.build();}
    @Override public void onDestroy(){stopped=true;running=false;if(callback!=null)try{inspector.cm.unregisterNetworkCallback(callback);}catch(RuntimeException ignored){}executor.shutdownNow();stopForeground(STOP_FOREGROUND_REMOVE); // Close only after pending DB work exits; never block main thread.
        new Thread(()->{try{executor.awaitTermination(20,TimeUnit.SECONDS);}catch(InterruptedException e){Thread.currentThread().interrupt();}if(executor.isTerminated())store.close();}).start();super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
