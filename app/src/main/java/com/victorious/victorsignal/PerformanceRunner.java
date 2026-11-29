package com.victorious.victorsignal;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.SystemClock;
import javax.net.ssl.HttpsURLConnection;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.URL;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

final class PerformanceRunner {
    enum Mode { LATENCY, DOWNLOAD, UPLOAD }
    interface Progress { void show(String text); }
    private final ConnectivityManager cm;
    private final Network initial;
    private final boolean initiallyMetered;
    private final AtomicBoolean cancelled=new AtomicBoolean();
    private final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor();
    private volatile HttpsURLConnection connection;
    PerformanceRunner(ConnectivityManager cm) {
        this.cm=cm;initial=cm.getActiveNetwork();initiallyMetered=cm.isActiveNetworkMetered();
    }
    void cancel(){
        if(cancelled.compareAndSet(false,true)) {
            // Closing a connection can block, so never do this on the UI thread.
            HttpsURLConnection c=connection;
            if(c!=null){Thread t=new Thread(c::disconnect,"performance-cancel");t.setDaemon(true);t.start();}
        }
    }
    private void check() throws IOException {
        if(cancelled.get()||Thread.currentThread().isInterrupted())throw new IOException("Cancelled or deadline exceeded");
        if(initial==null||!Objects.equals(initial,cm.getActiveNetwork()))throw new IOException("Active network changed; test stopped");
        if(!initiallyMetered&&cm.isActiveNetworkMetered())throw new IOException("Network became metered; test stopped");
    }
    private HttpsURLConnection open(URL url,String method) throws IOException {
        check();
        // Follow Android's current default route; never request a different network or bind around a VPN.
        HttpsURLConnection c=(HttpsURLConnection)url.openConnection();
        connection=c;c.setConnectTimeout(5000);c.setReadTimeout(5000);
        c.setInstanceFollowRedirects(false);c.setUseCaches(false);
        c.setRequestProperty("Cache-Control","no-cache, no-store");
        c.setRequestProperty("Accept-Encoding","identity");c.setRequestMethod(method);
        check();return c;
    }
    private void close(HttpsURLConnection c){if(c!=null)c.disconnect();connection=null;}
    private static void requireSuccess(int status) throws IOException {
        if(status<200||status>=300)throw new IOException("Server returned HTTP "+status+" (redirects are disabled)");
    }
    String run(Mode mode,String address,int mib,Progress progress) {
        ScheduledFuture<?> deadline=null;
        try {
            URL url=PerformanceMath.endpoint(address);check();
            deadline=timer.schedule(this::cancel,45,TimeUnit.SECONDS);
            if(mode==Mode.LATENCY)return latency(url,progress);
            int budget=PerformanceMath.byteBudget(mib);
            return mode==Mode.DOWNLOAD?download(url,budget,progress):upload(url,budget,progress);
        }catch(Exception e){return "Test stopped: "+(cancelled.get()?"cancelled or deadline exceeded":e instanceof IOException||e instanceof IllegalArgumentException?e.getMessage():e.getClass().getSimpleName())+"\nNo completed speed result.";}
        finally{if(deadline!=null)deadline.cancel(false);timer.shutdownNow();HttpsURLConnection c=connection;close(c);}
    }
    private String latency(URL url,Progress progress) throws Exception {
        ArrayList<Long> samples=new ArrayList<>();
        for(int i=0;i<5;i++){
            check();progress.show("HTTPS response check "+(i+1)+" of 5");HttpsURLConnection c=null;long start=SystemClock.elapsedRealtime();
            try{c=open(url,"HEAD");int code=c.getResponseCode();check();samples.add(code>=200&&code<300?SystemClock.elapsedRealtime()-start:-1L);}
            catch(IOException e){check();samples.add(-1L);}finally{close(c);}
            if(i<4)Thread.sleep(250);
        }
        check();return PerformanceMath.latencySummary(samples)+"\nHTTPS timings include connection/server overhead. Not ICMP ping, packet loss or network jitter.";
    }
    private String download(URL url,int budget,Progress progress) throws Exception {
        HttpsURLConnection c=null;long bytes=0;
        try{
            c=open(url,"GET");long start=SystemClock.elapsedRealtimeNanos();requireSuccess(c.getResponseCode());
            try(InputStream in=c.getInputStream()){
                byte[] buffer=new byte[16384];
                while(bytes<budget){check();int n=in.read(buffer,0,(int)Math.min(buffer.length,budget-bytes));if(n<0)break;if(n==0)continue;bytes+=n;
                    if(bytes%262144<16384)progress.show("Downloaded "+bytes+" / "+budget+" bytes");}
            }
            long elapsed=SystemClock.elapsedRealtimeNanos()-start;check();
            return result("Download",bytes,elapsed)+(bytes<budget?"\nServer response ended before the selected limit.":"\nSelected payload limit reached.");
        }finally{close(c);}
    }
    private String upload(URL url,int budget,Progress progress) throws Exception {
        HttpsURLConnection c=null;
        byte[] buffer=new byte[16384];new SecureRandom().nextBytes(buffer);
        try{
            c=open(url,"POST");c.setDoOutput(true);c.setFixedLengthStreamingMode(budget);c.setRequestProperty("Content-Type","application/octet-stream");
            long start=SystemClock.elapsedRealtimeNanos();int sent=0;
            try(OutputStream out=c.getOutputStream()){
                while(sent<budget){check();int n=Math.min(buffer.length,budget-sent);out.write(buffer,0,n);sent+=n;
                    if(sent%262144<16384)progress.show("Uploaded "+sent+" / "+budget+" bytes");}
                out.flush();
            }
            requireSuccess(c.getResponseCode());long elapsed=SystemClock.elapsedRealtimeNanos()-start;check();
            return result("Upload",sent,elapsed)+"\nIncludes server acknowledgement; only use an endpoint configured to accept and discard test payloads.";
        }finally{close(c);}
    }
    private static String result(String name,long bytes,long elapsed) {
        return String.format(Locale.US,"%s: %.2f Mbps\nPayload: %,d bytes\nElapsed: %.2f s\nSingle HTTPS transfer, including connection overhead; not maximum link capacity.",name,PerformanceMath.mbps(bytes,elapsed),bytes,elapsed/1e9);
    }
}
