package com.victorious.victorsignal;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.*;
import java.util.ArrayList;
import java.util.List;

/** Cached modem observations exposed by Android. No location, phone numbers or cell IDs. */
final class CellularSampler {
    static final class Sample {
        final int slot, subscription, level, radio, lte, nr;
        Sample(int slot,int subscription,int level,int radio,int lte,int nr){
            this.slot=slot;this.subscription=subscription;this.level=level;this.radio=radio;this.lte=lte;this.nr=nr;
        }
    }
    private final Context context;
    CellularSampler(Context c){context=c.getApplicationContext();}
    boolean available(){
        return Build.VERSION.SDK_INT>=28&&context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE)==PackageManager.PERMISSION_GRANTED;
    }
    List<Sample> read(){
        List<Sample> samples=new ArrayList<>();
        if(Build.VERSION.SDK_INT<28||context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED)return samples;
        try {
            SubscriptionManager sm=context.getSystemService(SubscriptionManager.class);
            TelephonyManager tm=context.getSystemService(TelephonyManager.class);
            if(sm==null||tm==null)return samples;
            List<SubscriptionInfo> subs=sm.getActiveSubscriptionInfoList();
            if(subs==null)return samples;
            for(SubscriptionInfo sub:subs){
                int slot=sub.getSimSlotIndex(),id=sub.getSubscriptionId();
                if(slot<0)continue;
                int level=-1,radio=0,lte=Integer.MAX_VALUE,nr=Integer.MAX_VALUE;
                try{
                    TelephonyManager t=tm.createForSubscriptionId(id);
                    radio=t.getDataNetworkType();
                    SignalStrength s=t.getSignalStrength();
                    if(s!=null){
                        int candidate=s.getLevel();
                        if(candidate>=0&&candidate<=4)level=candidate;
                        if(Build.VERSION.SDK_INT>=29){
                            // Each radio series remains separate. Pick strongest exposed valid RSRP
                            // if Android supplies multiple observations of the same radio family.
                            for(CellSignalStrength strength:s.getCellSignalStrengths()){
                                if(strength instanceof CellSignalStrengthLte){
                                    int v=((CellSignalStrengthLte)strength).getRsrp();
                                    if(valid(v))lte=lte==Integer.MAX_VALUE?v:Math.max(lte,v);
                                }else if(strength instanceof CellSignalStrengthNr){
                                    int v=((CellSignalStrengthNr)strength).getSsRsrp();
                                    if(valid(v))nr=nr==Integer.MAX_VALUE?v:Math.max(nr,v);
                                }
                            }
                        }
                    }
                }catch(SecurityException ignored){/* Permission may have been revoked. */}catch(RuntimeException ignored){/* Preserve missing readings rather than fabricate a measurement. */}
                samples.add(new Sample(slot,id,level,radio,lte,nr));
            }
        }catch(SecurityException ignored){/* Permission may have been revoked. */}catch(RuntimeException ignored){/* Permission may be revoked or telephony unavailable. */}
        return samples;
    }
    static boolean valid(int dbm){return dbm>=-160&&dbm<=-30;}
}
