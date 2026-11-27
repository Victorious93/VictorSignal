package com.victorious.victorsignal;
import android.content.Context;
import android.os.Binder;
/** Shizuku UserService: fixed Wi-Fi operations; no arbitrary shell interface. */
public final class WifiUserService extends IWifiOperations.Stub {
    private final int ownerUid;
    public WifiUserService(Context context){ownerUid=context.getApplicationInfo().uid;}
    private void check(){if(Binder.getCallingUid()!=ownerUid)throw new SecurityException("Caller must be VictorSignal");}
    @Override public String capability(){check();return WifiCommands.capability(false);}
    @Override public String scan(){check();return WifiCommands.execute(false,false);}
    @Override public String recover(){check();return WifiCommands.execute(false,true);}
    @Override public void destroy(){int caller=Binder.getCallingUid();if(caller!=ownerUid&&caller!=0&&caller!=2000)throw new SecurityException("Caller not authorized");System.exit(0);}
}
