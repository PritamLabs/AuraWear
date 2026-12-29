package in.aurawear.lab;
import android.graphics.*;
import android.view.View;
import android.animation.ValueAnimator;

// A battery gauge drawn entirely from the current watch status.
final class Face extends View {
 final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path flower=new Path();
 int level=-1;
 float sweep;
 ValueAnimator anim;
 Face(Main host){
  super(host);
  for(int n=0;n<=360;n++){
   double a=n*Math.PI/180,r=66+4*Math.cos(12*a);
   float x=(float)(r*Math.cos(a)),y=(float)(r*Math.sin(a));
   if(n==0)flower.moveTo(x,y);else flower.lineTo(x,y);
  }
  flower.close();pen.setStrokeCap(Paint.Cap.ROUND);
  pen.setTextAlign(Paint.Align.CENTER);pen.setTypeface(Typeface.create("sans-serif-medium",0));
  setContentDescription("Watch battery unavailable");
 }
 void stopMotion(){
  if(anim!=null)anim.cancel();
  sweep=Math.max(0,level)*3.6f;invalidate();
 }
 public void onVisibilityAggregated(boolean visible){
  super.onVisibilityAggregated(visible);if(!visible)stopMotion();
 }
 void update(int v){
  if(v<0||v>100)v=-1;
  if(level==v)return;
  level=v;
  setContentDescription(v<0?"Watch battery unavailable":"Watch battery "+v+" percent");
  if(anim!=null)anim.cancel();
  float target=Math.max(v,0)*3.6f;
  if(v<0||!isShown()||!((Main)getContext()).motion()){sweep=target;invalidate();return;}
  anim=ValueAnimator.ofFloat(sweep,target);anim.setDuration(480);
  anim.addUpdateListener(a->{sweep=(Float)a.getAnimatedValue();invalidate();});anim.start();
 }
 void fill(int color){pen.setStyle(Paint.Style.FILL);pen.setColor(color);}
 @Override protected void onDraw(Canvas c){
  float k=Math.min(getWidth(),getHeight())/150f;
  c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(k,k);
  fill(0xffd3bbff);c.drawPath(flower,pen);
  c.rotate(13);fill(0xff61449a);c.drawRoundRect(-23,-74,23,74,10,10,pen);
  fill(0xff201735);c.drawRoundRect(40,-10,49,6,4,4,pen);c.drawCircle(0,0,46,pen);
  c.rotate(-13);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(5);
  pen.setColor(0xff4b3b69);c.drawCircle(0,0,37,pen);
  pen.setColor(0xffc7f586);if(sweep>0)c.drawArc(-37,-37,37,37,-90,sweep,false,pen);
  fill(0xfff9f1ff);pen.setTextSize(23);c.drawText(level<0?"—":level+"%",0,5,pen);
  pen.setTextSize(10);pen.setColor(0xffdbc9ff);c.drawText("Battery",0,20,pen);
  c.restore();
 }
}
