package com.victorious.victorsignal;
import android.content.Context;
import android.graphics.*;
import android.view.View;
final class HistoryGraph extends View {
    private QualityStats stats;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    HistoryGraph(Context c){super(c);setContentDescription("HTTPS response timing chart; statistics are provided above.");}
    void setStats(QualityStats s){stats=s;invalidate();}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);if(stats==null||stats.plot.isEmpty())return;
        float d=getResources().getDisplayMetrics().density,left=8*d,top=16*d,bottom=getHeight()-20*d,right=getWidth()-8*d;
        if(right<=left||bottom<=top)return;
        long max=100;for(long v:stats.plot)if(v>=0)max=Math.max(max,v);
        paint.setColor(0xff39495b);paint.setStrokeWidth(d);
        for(int i=0;i<=4;i++){float y=top+(bottom-top)*i/4;c.drawLine(left,y,right,y,paint);}
        paint.setTextSize(10*d);paint.setColor(0xffa8b9cc);c.drawText(max+" ms",left,12*d,paint);c.drawText("0 ms",left,getHeight()-4*d,paint);
        int count=stats.plot.size();float step=(right-left)/Math.max(1,count);
        float lastX=0,lastY=0;boolean last=false;
        for(int i=0;i<count;i++){
            long v=stats.plot.get(i);float x=left+(i+.5f)*step;
            if(v>=0){float y=bottom-(bottom-top)*v/max;paint.setColor(0xff63e3b4);paint.setStrokeWidth(2*d);if(last)c.drawLine(lastX,lastY,x,y,paint);c.drawCircle(x,y,Math.min(3*d,Math.max(d,step/2)),paint);last=true;lastX=x;lastY=y;}
            else{paint.setColor(v==-1?0xffef7777:0xff788a9e);c.drawCircle(x,v==-1?top:bottom,Math.min(3*d,Math.max(d,step/2)),paint);last=false;}
        }
    }
}
