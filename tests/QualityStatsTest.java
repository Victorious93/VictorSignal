package com.victorious.victorsignal;
import java.util.*;
public final class QualityStatsTest {
    static String[] row(String valid,String probe,long ms){return new String[]{"0","Wi-Fi",valid,probe,Long.toString(ms),"Sample"};}
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        QualityStats s=QualityStats.from(Arrays.asList(row("1","HTTP 204",40),row("0","HTTP 503",100),row("1","Passive only",-1),row("1","HTTP 200",20)));
        check(s.total==4&&s.validated==3);check(s.probes==3&&s.successes==2);check(s.median==20&&s.p95==40);check(s.plot.equals(Arrays.asList(20L,-2L,-1L,40L)));check(QualityStats.from(Collections.emptyList()).median==-1);check(QualityStats.from(Collections.singletonList(row("0","No network",-1))).successes==0);System.out.println("PASS: 6 quality assertions");
    }
}
