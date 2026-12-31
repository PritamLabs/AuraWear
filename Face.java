package in.aurawear.lab;
import android.graphics.*;
import android.view.View;
import android.animation.ValueAnimator;

/** The connected watch uses the last reported battery. The idle face carries the Aura mark. */
final class Face extends View {
 final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path strap=new Path();
 final RectF display=new RectF(-41,-41,41,41);
 int level=-1;
 float sweep;
 ValueAnimator anim;
 final Shader steel=new LinearGradient(-45,-50,45,48,new int[]{0xffb699f7,0xfff7f0ff,0xff6947a4,0xffc2a1ff,0xff6744a2},null,Shader.TileMode.CLAMP);
 final Shader dial=new RadialGradient(-18,-27,72,0xff51317e,0xff100b1b,Shader.TileMode.CLAMP);
 final Shader band=new LinearGradient(-25,0,25,0,new int[]{0xff34224e,0xff7251a7,0xff4e3773,0xff2e1b4c},null,Shader.TileMode.CLAMP);
 Face(Main host){
  super(host);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
  pen.setTextAlign(Paint.Align.CENTER);pen.setTypeface(Typeface.create("sans-serif-medium",0));
  strap.moveTo(-20,-76);strap.quadTo(-20,-41,-32,-33);strap.lineTo(-32,33);
  strap.quadTo(-20,43,-20,76);strap.lineTo(20,76);strap.quadTo(21,42,32,33);strap.lineTo(32,-33);
  strap.quadTo(20,-42,20,-76);strap.close();
  setContentDescription("Aura watch • connection details");
 }
 void stopMotion(){if(anim!=null)anim.cancel();sweep=Math.max(0,level)*3.6f;invalidate();}
 public void onVisibilityAggregated(boolean visible){super.onVisibilityAggregated(visible);if(!visible)stopMotion();}
 void update(int v){
  if(v<0||v>100)v=-1;if(level==v)return;level=v;
  setContentDescription(v<0?"Aura watch • connection details":"Watch battery "+v+" percent");
  if(anim!=null)anim.cancel();float target=Math.max(v,0)*3.6f;
  if(v<0||!isShown()||!((Main)getContext()).motion()){sweep=target;invalidate();return;}
  anim=ValueAnimator.ofFloat(sweep,target);anim.setDuration(480);
  anim.addUpdateListener(a->{sweep=(Float)a.getAnimatedValue();invalidate();});anim.start();
 }
 void pen(int color,float width,Shader shader){
  pen.setShader(shader);pen.setColor(color);pen.setStrokeWidth(width);pen.setStyle(width==0?Paint.Style.FILL:Paint.Style.STROKE);
 }
 @Override protected void onDraw(Canvas c){
  float k=Math.min(getWidth(),getHeight())/143f;
  c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(k,k);
  pen(0x28e4ccff,.8f,null);
  for(int i=0;i<3;i++)c.drawCircle(0,0,64+i*15,pen);
  c.save();c.rotate(9);pen(-1,0,band);c.drawPath(strap,pen);
  pen(0x77dcc3ff,.8f,null);c.drawPath(strap,pen);
  pen(-1,0,steel);c.drawRoundRect(47,-19,55,-6,2,2,pen);c.drawRoundRect(46,10,52,21,2,2,pen);
  c.drawCircle(0,0,52,pen);c.restore();
  pen(0xff120d1d,0,null);c.drawCircle(0,0,48,pen);
  pen(-1,0,dial);c.drawCircle(0,0,46,pen);
  pen(0x719778cf,1,null);c.drawCircle(0,0,45,pen);
  if(level<0){
   pen(0xffebdfff,3.7f,null);c.drawCircle(0,0,27,pen);
   c.drawLine(-12,10,0,-14,pen);c.drawLine(0,-14,12,10,pen);c.drawLine(-6,1,6,1,pen);
   pen(0xffabf4e1,0,null);c.drawCircle(20,-19,4.8f,pen);
  }else{
   pen(0xff48396c,4,null);c.drawCircle(0,0,41,pen);
   pen(Violet.ACCENT,4,null);if(sweep>0)c.drawArc(display,-90,sweep,false,pen);
   pen(-1,0,null);pen.setTextSize(21);c.drawText(level+"%",0,4,pen);pen.setTextSize(10);c.drawText("Battery",0,18,pen);
  }
  c.restore();
 }
}
