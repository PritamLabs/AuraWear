package in.aurawear.lab;

import android.animation.*;
import android.graphics.*;
import android.view.*;
import android.view.animation.*;

/** Draw only while visible. No frame bitmaps or timers survive a hidden page. */
final class MotionRing extends View {
 static final int IDLE=0,ACTIVE=1,DONE=2,PARTIAL=3;
 final Main host;
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path tick=new Path();
 int state;
 float phase;
 ValueAnimator animator;
 boolean visible;
 MotionRing(Main a){
  super(a);host=a;p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);
  setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
 }
 void set(int next){
  if(state==next)return;
  state=next;restart();
 }
 public void onVisibilityAggregated(boolean shown){
  super.onVisibilityAggregated(shown);visible=shown;restart();
 }
 protected void onDetachedFromWindow(){
  visible=false;restart();super.onDetachedFromWindow();
 }
 void restart(){
  if(animator!=null){animator.cancel();animator=null;}
  phase=1;invalidate();
  if(!visible||!host.motion()||state==IDLE||state==PARTIAL)return;
  phase=0;
  animator=ValueAnimator.ofFloat(0,1);
  if(state==ACTIVE){
   animator.setDuration(1200);animator.setRepeatCount(ValueAnimator.INFINITE);animator.setInterpolator(new LinearInterpolator());
  }else{animator.setDuration(420);animator.setInterpolator(new DecelerateInterpolator());}
  animator.addUpdateListener(a->{phase=(Float)a.getAnimatedValue();invalidate();});animator.start();
 }
 protected void onDraw(Canvas c){
  float k=Math.min(getWidth(),getHeight())/36f;
  c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(k,k);
  p.setColor(0x33e4deff);c.drawCircle(0,0,13,p);
  p.setColor(state==PARTIAL?Violet.BRIGHT:state==DONE?0xffabf1cf:host.accent);
  if(state==ACTIVE){
   float angle=phase*360-90;
   c.drawArc(-13,-13,13,13,angle,100+55*(float)Math.sin(phase*Math.PI*2),false,p);
   c.drawArc(-8,-8,8,8,180-angle,80,false,p);
  }else if(state==DONE){
   c.drawArc(-13,-13,13,13,-90,360*phase,false,p);
   tick.rewind();tick.moveTo(-6,0);tick.lineTo(-6+5*Math.min(1,phase*2),5*Math.min(1,phase*2));
   if(phase>.5f)tick.lineTo(-1+8*(phase*2-1),5-10*(phase*2-1));
   c.drawPath(tick,p);
  }else if(state==PARTIAL){
   c.drawLine(0,-6,0,1,p);c.drawPoint(0,6,p);
  }else c.drawLine(-5,0,5,0,p);
  c.restore();
 }
}
