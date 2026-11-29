package com.victorious.victorsignal;
import static com.victorious.victorsignal.CellSecurityPolicy.Event.*;
public final class CellSecurityPolicyTest {
    private static int n;
    private static void check(Object a,Object b){n++;if(!a.equals(b))throw new AssertionError(n+": "+a+" != "+b);}
    public static void main(String[] args){
        CellSecurityPolicy p=new CellSecurityPolicy();
        check(p.observe(13,0),NONE);check(p.observe(2,15000),NONE);check(p.observe(2,15001),NONE);check(p.observe(2,30000),DOWNGRADE_2G);check(p.observe(2,45000),NONE);
        check(p.observe(20,60000),NONE);check(p.observe(1,75000),NONE);check(p.observe(1,90000),NONE);
        p=new CellSecurityPolicy();check(p.observe(16,0),NONE);check(p.observe(16,15000),LEGACY_2G);check(p.observe(16,30000),NONE);
        p=new CellSecurityPolicy();check(p.observe(13,0),NONE);check(p.observe(0,15000),NONE);check(p.observe(2,30000),NONE);check(p.observe(2,45000),LEGACY_2G);
        p=new CellSecurityPolicy();check(p.observe(13,0),NONE);check(p.observe(1,400000),NONE);check(p.observe(1,415000),LEGACY_2G);
        check(CellSecurityPolicy.legacy(3),false);check(CellSecurityPolicy.legacy(20),false);
        System.out.println("PASS: "+n+" cellular-security policy assertions");
    }
}
