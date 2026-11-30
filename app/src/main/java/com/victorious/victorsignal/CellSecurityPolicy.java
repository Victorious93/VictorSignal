package com.victorious.victorsignal;

/** Indicators of radio exposure, not a classifier for rogue base stations. */
final class CellSecurityPolicy {
    enum Event { NONE, LEGACY_2G, DOWNGRADE_2G }
    private long last=-1,lastAlert=-1;
    private int previous=0, consecutive=0;
    private boolean downgrade=false, alerted=false;
    static boolean legacy(int radio){return radio==1||radio==2||radio==16;}
    static boolean modern(int radio){return radio==13||radio==19||radio==20;}
    Event observe(int radio,long now){
        if(last>=0&&(now<last||now-last>300000)){previous=0;consecutive=0;downgrade=false;alerted=false;if(now<last)lastAlert=-1;last=-1;}
        if(last>=0&&now-last<15000)return Event.NONE;
        last=now;
        if(!legacy(radio)){previous=radio;consecutive=0;downgrade=false;alerted=false;return Event.NONE;}
        if(consecutive==0)downgrade=modern(previous);
        consecutive=Math.min(3,consecutive+1);previous=radio;
        if(consecutive<2||alerted||(lastAlert>=0&&now-lastAlert<600000))return Event.NONE;
        alerted=true;lastAlert=now;
        return downgrade?Event.DOWNGRADE_2G:Event.LEGACY_2G;
    }
}
