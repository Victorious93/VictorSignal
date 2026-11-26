package com.victorious.victorsignal;
import static com.victorious.victorsignal.RecoveryPolicy.Action.*;
public final class RecoveryPolicyTest {
    private static int count;
    private static void check(Object a,Object b){count++;if(!a.equals(b))throw new AssertionError(a+" != "+b);}
    public static void main(String[] args){RecoveryPolicy p=new RecoveryPolicy();check(p.observe(false,0,false),NONE);p.reset();check(p.observe(false,0,true),RETRY);check(p.observe(false,1000,true),RETRY);check(p.observe(false,2000,true),ALERT);check(p.observe(false,3000,true),NONE);check(p.observe(false,302000,true),ALERT);check(p.observe(true,303000,true),NONE);check(p.observe(false,304000,true),RETRY);p.reset();check(p.observe(false,305000,true),RETRY);check(RecoveryPolicy.retrySeconds(180),30);check(RecoveryPolicy.retrySeconds(1),15);System.out.println("PASS: "+count+" assertions");}
}
