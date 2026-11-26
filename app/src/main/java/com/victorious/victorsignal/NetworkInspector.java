package com.victorious.victorsignal;

import android.content.Context;
import android.net.*;
import android.net.wifi.WifiManager;
import android.net.wifi.ScanResult;
import android.telephony.*;
import java.net.URL;
import java.util.*;
import javax.net.ssl.HttpsURLConnection;

final class NetworkInspector {
    final ConnectivityManager cm;
    final Context context;
    NetworkInspector(Context c){context=c.getApplicationContext();cm=c.getSystemService(ConnectivityManager.class);}
    static final class Snapshot {
        Network network; String transport="Offline"; boolean validated, captive, metered; String detail="No active network";
    }
    Snapshot snapshot(){Snapshot s=new Snapshot();s.network=cm.getActiveNetwork();if(s.network==null)return s;NetworkCapabilities n=cm.getNetworkCapabilities(s.network); if(n==null)return s;
        ArrayList<String> types=new ArrayList<>(); if(n.hasTransport(NetworkCapabilities.TRANSPORT_VPN))types.add("VPN"); if(n.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))types.add("Wi-Fi"); if(n.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))types.add("Cellular"); if(n.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))types.add("Ethernet");s.transport=types.isEmpty()?"Other":String.join(" + ",types);
        s.validated=n.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);s.captive=n.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL);s.metered=cm.isActiveNetworkMetered();
        LinkProperties lp=cm.getLinkProperties(s.network);s.detail="Internet validation: "+(s.validated?"Passed":"Not validated")+"\nMetered: "+s.metered+"\nCaptive portal: "+s.captive+"\nEstimated link capacity: ↓ "+n.getLinkDownstreamBandwidthKbps()+" kbps / ↑ "+n.getLinkUpstreamBandwidthKbps()+" kbps";
        if (lp != null) {
            s.detail += "\nInterface: " + lp.getInterfaceName() + "\nDNS: " + lp.getDnsServers();
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                s.detail += "\nMTU: " + lp.getMtu();
            }
            s.detail += "\nRoutes: " + lp.getRoutes();
        }
        return s;
    }
    String compareNetworks(){
        Network active=cm.getActiveNetwork();
        ArrayList<String> rows=new ArrayList<>();
        for(Network network:cm.getAllNetworks()){
            NetworkCapabilities c=cm.getNetworkCapabilities(network);if(c==null)continue;
            String kind=c.hasTransport(NetworkCapabilities.TRANSPORT_VPN)?"VPN":c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)?"Cellular":c.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)?"Ethernet":"Other";
            boolean internet=c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            boolean validated=c.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            boolean unmetered=c.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
            if(!internet&&!Objects.equals(active,network))continue;
            rows.add((Objects.equals(active,network)?"ACTIVE · ":"")+kind+" · "+(validated?"validated":"not validated")+" · "+(unmetered?"unmetered":"metered")+"\nEstimated link capacity: "+c.getLinkDownstreamBandwidthKbps()+" kbps down / "+c.getLinkUpstreamBandwidthKbps()+" kbps up");
        }
        return (rows.isEmpty()?"No accessible network candidates.":String.join("\n\n",rows))+"\n\nPassive comparison only. Android may hide alternative networks. No routing changes or VPN bypass. Estimated capacity is not measured speed.";
    }
    static final class Probe { final boolean ok; final long ms; final String result; Probe(boolean o,long m,String r){ok=o;ms=m;result=r;} }
    Probe probe(Network network,String endpoint){ if(network==null)return new Probe(false,-1,"No network"); HttpsURLConnection conn=null; long start=android.os.SystemClock.elapsedRealtime();try{URL url=new URL(endpoint);if(!"https".equalsIgnoreCase(url.getProtocol())||url.getHost().isEmpty()||url.getUserInfo()!=null)throw new IllegalArgumentException("HTTPS URL required"); conn=(HttpsURLConnection)network.openConnection(url);conn.setConnectTimeout(5000);conn.setReadTimeout(5000);conn.setInstanceFollowRedirects(false);conn.setUseCaches(false);conn.setRequestMethod("HEAD");int code=conn.getResponseCode();boolean ok=code>=200&&code<300;return new Probe(ok,android.os.SystemClock.elapsedRealtime()-start,"HTTP "+code);}catch(Exception e){return new Probe(false,-1,e.getClass().getSimpleName());}finally{if(conn!=null)conn.disconnect();}}
    String cellular(){StringBuilder b=new StringBuilder();try{SubscriptionManager sm=context.getSystemService(SubscriptionManager.class);List<SubscriptionInfo> list=sm.getActiveSubscriptionInfoList();if(list==null||list.isEmpty())return "No accessible active SIMs";TelephonyManager tm=context.getSystemService(TelephonyManager.class);for(SubscriptionInfo sub:list){TelephonyManager t=tm.createForSubscriptionId(sub.getSubscriptionId());b.append("SIM ").append(sub.getSimSlotIndex()+1).append(" · ").append(sub.getCarrierName()).append("\nRadio type: ").append(radio(t.getDataNetworkType())).append("\n");SignalStrength strength=android.os.Build.VERSION.SDK_INT>=28?t.getSignalStrength():null;if(strength!=null){b.append("Signal level: ").append(strength.getLevel()).append(" / 4\n");if(android.os.Build.VERSION.SDK_INT>=29){for(CellSignalStrength cs:strength.getCellSignalStrengths()){b.append(cs.getClass().getSimpleName()).append(": ").append(metric(cs.getDbm())).append(" dBm");if(cs instanceof CellSignalStrengthLte){CellSignalStrengthLte l=(CellSignalStrengthLte)cs;b.append(" · RSRP ").append(metric(l.getRsrp())).append(" · RSRQ ").append(metric(l.getRsrq())).append(" · RSSNR ").append(metric(l.getRssnr()));}if(cs instanceof CellSignalStrengthNr){CellSignalStrengthNr nr=(CellSignalStrengthNr)cs;b.append(" · SS-RSRP ").append(metric(nr.getSsRsrp())).append(" · SS-RSRQ ").append(metric(nr.getSsRsrq())).append(" · SS-SINR ").append(metric(nr.getSsSinr()));}b.append("\n");}}}b.append("\n");}return b.toString();}catch(SecurityException e){return "Phone permission required";}catch(RuntimeException e){return "Cellular metrics unavailable: "+e.getClass().getSimpleName();}}
    static String metric(int v){return v==Integer.MAX_VALUE||v==Integer.MIN_VALUE?"unavailable":Integer.toString(v);}
    static String radio(int n){switch(n){case 20:return "NR (5G)";case 13:return "LTE (4G)";case 3:return "UMTS";case 10:return "HSPA";case 15:return "HSPA+";case 2:return "EDGE";case 1:return "GPRS";case 0:return "Unknown";default:return "Android radio type "+n;}}
    String wifi(boolean request){try{WifiManager wm=context.getSystemService(WifiManager.class);boolean accepted=!request||wm.startScan();List<ScanResult> list=new ArrayList<>(wm.getScanResults());list.sort((a,b)->Integer.compare(b.level,a.level));StringBuilder s=new StringBuilder(request?(accepted?"Scan requested; results below may be cached. Refresh shortly.\n":"Scan not accepted (OS throttling or unavailable); showing cache.\n"):"Cached scan results\n");long now=android.os.SystemClock.elapsedRealtime();for(ScanResult r:list){int channel=r.frequency==2484?14:r.frequency>=2412&&r.frequency<=2472?(r.frequency-2407)/5:r.frequency==5935?2:r.frequency>=5955&&r.frequency<=7115?(r.frequency-5950)/5:r.frequency>=5000&&r.frequency<=5895?(r.frequency-5000)/5:-1;s.append(r.SSID.isEmpty()?"Hidden SSID":r.SSID).append(" · ").append(r.level).append(" dBm\n").append(r.frequency).append(" MHz · channel ").append(channel<0?"?":channel).append(" · ").append(r.capabilities).append(" · age ").append(Math.max(0,now-r.timestamp/1000)/1000).append("s\n\n");}return list.isEmpty()?s+"No results; check location permission and location services.":s.toString();}catch(SecurityException e){return "Precise location permission and enabled location services required for Wi-Fi scanning.";}catch(RuntimeException e){return "Wi-Fi unavailable: "+e.getClass().getSimpleName();}}
}
