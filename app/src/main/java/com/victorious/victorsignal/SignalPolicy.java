package com.victorious.victorsignal;

import java.util.ArrayDeque;

/** Observed signal-level instability, not proof of a disconnected data session. */
final class SignalPolicy {
    enum Event { NONE, WEAK, UNSTABLE }
    static final long WINDOW_MS=300_000L, COOLDOWN_MS=600_000L;
    private final ArrayDeque<Long> changes=new ArrayDeque<>();
    private int previous=-1, weak=0, previousRadio=-1;
    private long lastSample=-1,lastAlert=-1;
    void reset(){changes.clear();previous=-1;weak=0;previousRadio=-1;lastSample=-1;lastAlert=-1;}
    Event observe(int level,int radio,long now) {
        if(level<0||level>4){changes.clear();previous=-1;weak=0;previousRadio=-1;lastSample=-1;return Event.NONE;}
        if(lastSample>=0&&(now<lastSample||now-lastSample>WINDOW_MS)){
            changes.clear();weak=0;previous=-1;previousRadio=-1;
            if(now<lastSample)lastAlert=-1;
        }
        if(lastSample>=0&&now-lastSample<15_000L)return Event.NONE;
        while(!changes.isEmpty()&&now-changes.peekFirst()>WINDOW_MS)changes.removeFirst();
        if(previous>=0&&(Math.abs(level-previous)>=2||(radio>0&&previousRadio>0&&radio!=previousRadio)))changes.addLast(now);
        weak=level<=1?Math.min(weak+1,3):0;
        previous=level;previousRadio=radio;lastSample=now;
        if(lastAlert>=0&&now-lastAlert<COOLDOWN_MS)return Event.NONE;
        Event event=changes.size()>=3?Event.UNSTABLE:weak>=3?Event.WEAK:Event.NONE;
        if(event!=Event.NONE){lastAlert=now;changes.clear();weak=0;}
        return event;
    }
}
