package com.victorious.victorsignal;
import java.util.Arrays;
import java.util.Collections;
public final class PerformanceMathTest {
    private static int count;
    private static void check(boolean ok){count++;if(!ok)throw new AssertionError("Check "+count);}
    public static void main(String[] args)throws Exception{
        check(PerformanceMath.byteBudget(1)==1048576);
        check(PerformanceMath.byteBudget(10)==10485760);
        try{PerformanceMath.byteBudget(11);throw new AssertionError();}catch(IllegalArgumentException expected){count++;}
        check(Math.abs(PerformanceMath.mbps(1000000,1000000000)-8)<.00001);
        try{PerformanceMath.mbps(0,1);throw new AssertionError();}catch(IllegalArgumentException expected){count++;}
        check(PerformanceMath.endpoint("https://example.org/test").getHost().equals("example.org"));
        for(String u:new String[]{"http://example.org","https://user:pass@example.org","https://example.org/#x"}){try{PerformanceMath.endpoint(u);throw new AssertionError(u);}catch(IllegalArgumentException expected){count++;}}
        String summary=PerformanceMath.latencySummary(Arrays.asList(10L,20L,-1L,100L,130L));
        check(summary.contains("4/5"));check(summary.contains("Median: 20 ms"));check(summary.contains("P95: 130 ms"));check(summary.contains("20.0 ms"));
        check(PerformanceMath.latencySummary(Collections.singletonList(-1L)).contains("No response timings"));
        check(PerformanceMath.latencySummary(Collections.singletonList(50L)).contains("unavailable"));
        System.out.println("PASS: "+count+" performance assertions");
    }
}
