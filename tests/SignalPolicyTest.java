package com.victorious.victorsignal;
import static com.victorious.victorsignal.SignalPolicy.Event.*;
public final class SignalPolicyTest {
    static int count;
    static void check(Object actual,Object expected){count++;if(!actual.equals(expected))throw new AssertionError("Check "+count+": "+actual+" expected "+expected);}
    public static void main(String[] args){
        SignalPolicy p=new SignalPolicy();
        check(p.observe(1,13,0),NONE);check(p.observe(1,13,100),NONE);
        check(p.observe(0,13,15000),NONE);check(p.observe(1,13,30000),WEAK);
        check(p.observe(0,13,45000),NONE);check(p.observe(0,13,60000),NONE);check(p.observe(0,13,75000),NONE);
        p.reset();check(p.observe(4,13,0),NONE);check(p.observe(2,13,15000),NONE);check(p.observe(4,13,30000),NONE);check(p.observe(2,13,45000),UNSTABLE);
        p.reset();check(p.observe(3,13,0),NONE);check(p.observe(3,20,15000),NONE);check(p.observe(3,13,30000),NONE);check(p.observe(3,20,45000),UNSTABLE);
        p.reset();check(p.observe(1,13,0),NONE);check(p.observe(1,13,15000),NONE);check(p.observe(-1,0,30000),NONE);check(p.observe(1,13,45000),NONE);check(p.observe(1,13,60000),NONE);check(p.observe(1,13,75000),WEAK);
        p.reset();check(p.observe(0,13,0),NONE);check(p.observe(0,13,15000),NONE);check(p.observe(0,13,400000),NONE);
        System.out.println("PASS: "+count+" signal policy assertions");
    }
}
