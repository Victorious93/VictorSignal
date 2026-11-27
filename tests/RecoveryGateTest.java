package com.victorious.victorsignal;
public final class RecoveryGateTest {
    private static int checks;
    static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        check(RecoveryGate.blocked(true,true,false,true,1000,-1)==null);
        check(RecoveryGate.blocked(false,true,false,true,1000,-1)!=null);
        check(RecoveryGate.blocked(true,false,false,true,1000,-1)!=null);
        check(RecoveryGate.blocked(true,true,true,true,1000,-1)!=null);
        check(RecoveryGate.blocked(true,true,false,false,1000,-1)!=null);
        check(RecoveryGate.blocked(true,true,false,true,299999,0)!=null);
        check(RecoveryGate.blocked(true,true,false,true,300000,0)==null);
        check(RecoveryGate.blocked(true,true,false,true,100,500000)==null);
        System.out.println("PASS: "+checks+" recovery guard assertions");
    }
}
