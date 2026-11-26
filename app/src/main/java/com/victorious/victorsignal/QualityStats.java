package com.victorious.victorsignal;
import java.util.*;
/** Statistics over ordered recorded samples, not elapsed-time uptime or ICMP loss. */
final class QualityStats {
    final int total, validated, probes, successes;
    final long median, p95;
    final List<Long> plot;
    private QualityStats(int total,int validated,int probes,int successes,long median,long p95,List<Long> plot){
        this.total=total;this.validated=validated;this.probes=probes;this.successes=successes;this.median=median;this.p95=p95;this.plot=Collections.unmodifiableList(plot);
    }
    static QualityStats from(List<String[]> newestFirst){
        int validated=0,probes=0,successes=0;ArrayList<Long> times=new ArrayList<>(),plot=new ArrayList<>();
        for(int i=newestFirst.size()-1;i>=0;i--){
            String[] r=newestFirst.get(i);if("1".equals(r[2]))validated++;
            if("Passive only".equals(r[3])){plot.add(-2L);continue;}
            probes++;long ms=Long.parseLong(r[4]);boolean ok=r[3].startsWith("HTTP 2")&&ms>=0;
            if(ok){successes++;times.add(ms);plot.add(ms);}else plot.add(-1L);
        }
        Collections.sort(times);
        return new QualityStats(newestFirst.size(),validated,probes,successes,percentile(times,.5),percentile(times,.95),plot);
    }
    static long percentile(List<Long> sorted,double p){return sorted.isEmpty()?-1:sorted.get(Math.max(0,(int)Math.ceil(p*sorted.size())-1));}
    String summary(){
        if(total==0)return "No samples yet. Start monitoring on Home.";
        String validation=String.format(Locale.US,"Android validated samples: %d/%d (%.1f%%)",validated,total,100.0*validated/total);
        if(probes==0)return validation+"\nNo active probes recorded.";
        return validation+String.format(Locale.US,"\nHTTPS success: %d/%d (%.1f%%)",successes,probes,100.0*successes/probes)+(successes==0?"\nNo successful response timings.":"\nMedian: "+median+" ms · P95: "+p95+" ms");
    }
}
