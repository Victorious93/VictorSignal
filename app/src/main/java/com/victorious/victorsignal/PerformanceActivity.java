package com.victorious.victorsignal;

import android.app.Activity;
import android.app.AlertDialog;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowInsets;
import android.widget.*;
import android.text.InputType;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class PerformanceActivity extends Activity {
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private TextView output;private EditText latency,download,upload;private Spinner budget;
    private Button latencyButton,downloadButton,uploadButton,cancelButton;
    private PerformanceRunner current;private boolean busy,visible;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void label(LinearLayout l,String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xffeaf2f9);l.addView(t);}
    private EditText endpoint(LinearLayout l,String title,String initial){label(l,title,14);EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);e.setText(initial);e.setHint("https://your-server.example/test");l.addView(e);return e;}
    private Button button(LinearLayout l,String title,Runnable action){Button b=new Button(this);b.setAllCaps(false);b.setText(title);b.setOnClickListener(v->action.run());l.addView(b);return b;}
    @Override protected void onCreate(Bundle state){super.onCreate(state);
        ScrollView scroll=new ScrollView(this);LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(18),dp(18),dp(18),dp(18));scroll.addView(l);setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return i;});
        label(l,"Network performance",25);label(l,"On-demand HTTPS testing only. No automatic uploads or downloads. Tests use the current default network, including VPN, and stop on detected network changes. Protocol overhead may exceed the selected payload budget.",14);
        latency=endpoint(l,"HTTPS HEAD endpoint",Store.prefs(this).getString("endpoint",Store.DEFAULT_ENDPOINT));
        latencyButton=button(l,"Measure five response times",()->confirm(PerformanceRunner.Mode.LATENCY,latency));
        download=endpoint(l,"Download URL (GET; test file)","");
        upload=endpoint(l,"Upload URL (POST; controlled test server)","");
        label(l,"Maximum payload per transfer",14);
        budget=new Spinner(this);budget.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"1 MiB","5 MiB","10 MiB"}));l.addView(budget);
        downloadButton=button(l,"Measure download",()->confirm(PerformanceRunner.Mode.DOWNLOAD,download));
        uploadButton=button(l,"Measure upload",()->confirm(PerformanceRunner.Mode.UPLOAD,upload));
        cancelButton=button(l,"Cancel test",()->{if(current!=null){current.cancel();output.setText("Cancelling…");}});cancelButton.setEnabled(false);
        output=new TextView(this);output.setTextSize(16);output.setTextColor(0xff63e3b4);output.setTextIsSelectable(true);output.setText("Ready");l.addView(output);
        button(l,"Back",this::finish);
    }
    @Override protected void onResume(){super.onResume();visible=true;}
    @Override protected void onPause(){visible=false;if(current!=null)current.cancel();super.onPause();}
    private void confirm(PerformanceRunner.Mode mode,EditText field){
        if(busy||!visible)return;String address=field.getText().toString().trim();String host;
        try{host=PerformanceMath.endpoint(address).getHost();}catch(Exception e){output.setText("Enter a valid HTTPS endpoint without embedded credentials or fragment.");return;}
        int mib=new int[]{1,5,10}[budget.getSelectedItemPosition()];
        ConnectivityManager cm=getSystemService(ConnectivityManager.class);
        if(cm.getActiveNetwork()==null){output.setText("No active network.");return;}
        boolean metered=cm.isActiveNetworkMetered();
        String action=mode==PerformanceRunner.Mode.LATENCY?"Send five HEAD requests":mode==PerformanceRunner.Mode.DOWNLOAD?"Download up to "+mib+" MiB":"POST "+mib+" MiB of synthetic data to a server you control";
        new AlertDialog.Builder(this).setTitle("Run network test?").setMessage(action+" to "+host+".\n"+(metered?"Metered network: data charges may apply.":"Current network is unmetered.")+"\nThe server can see your IP. No personal files are sent.").setNegativeButton("Cancel",null).setPositiveButton("Run test",(d,w)->{if(visible&&!busy){if(!metered&&cm.isActiveNetworkMetered()){output.setText("Network is now metered. Confirm again.");return;}start(cm,mode,address,mib);}}).show();
    }
    private void controls(boolean active){busy=active;latencyButton.setEnabled(!active);downloadButton.setEnabled(!active);uploadButton.setEnabled(!active);cancelButton.setEnabled(active);}
    private void start(ConnectivityManager cm,PerformanceRunner.Mode mode,String address,int mib){
        PerformanceRunner runner=new PerformanceRunner(cm);current=runner;controls(true);output.setText("Starting…");
        worker.execute(()->{String result=runner.run(mode,address,mib,s->runOnUiThread(()->{if(!isDestroyed()&&current==runner&&visible)output.setText(s);}));runOnUiThread(()->{if(!isDestroyed()&&current==runner){current=null;controls(false);output.setText(result);}});});
    }
    @Override protected void onDestroy(){if(current!=null)current.cancel();worker.shutdownNow();super.onDestroy();}
}
