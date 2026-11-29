package com.victorious.victorsignal;

import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

final class PerformanceMath {
    static final int MIB=1024*1024;
    static int byteBudget(int mib) {
        if(mib!=1&&mib!=5&&mib!=10)throw new IllegalArgumentException("Select 1, 5 or 10 MiB");
        return mib*MIB;
    }
    static double mbps(long bytes,long elapsedNs) {
        if(bytes<=0||elapsedNs<=0)throw new IllegalArgumentException("No measurable transfer");
        return bytes*8000.0/elapsedNs;
    }
    static URL endpoint(String input) throws Exception {
        URL u=new URL(input.trim());
        if(!"https".equalsIgnoreCase(u.getProtocol())||u.getHost().isEmpty()||u.getUserInfo()!=null||u.getRef()!=null)
            throw new IllegalArgumentException("Enter an HTTPS URL without credentials or fragment");
        return u;
    }
    static String latencySummary(List<Long> attempts) {
        ArrayList<Long> success=new ArrayList<>();
        long previous=-1;double variation=0;int pairs=0;
        for(long ms:attempts) {
            if(ms<0){previous=-1;continue;}
            success.add(ms);
            if(previous>=0){variation+=Math.abs((double)ms-previous);pairs++;}
            previous=ms;
        }
        Collections.sort(success);
        String base="Successful HTTPS responses: "+success.size()+"/"+attempts.size();
        if(success.isEmpty())return base+"\nNo response timings.";
        long median=success.get((int)Math.ceil(success.size()*.5)-1);
        long p95=success.get((int)Math.ceil(success.size()*.95)-1);
        return base+"\nMedian: "+median+" ms · P95: "+p95+" ms\nMean absolute successive response variation: "+(pairs==0?"unavailable":String.format(Locale.US,"%.1f ms",variation/pairs));
    }
}
