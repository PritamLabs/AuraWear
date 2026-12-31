package in.aurawear.lab;

import android.graphics.*;
import static java.lang.Math.*;
import static in.aurawear.lab.Signature.*;
import static in.aurawear.lab.Signature.TAU;

/** One continuous loop, sampled at tenths for the paired watch. */
final class Ember {
 static final int NIGHT=100, BLAZE=101, FIRE=102;
 final int id;
 final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.DITHER_FLAG);
 final Path shape=new Path();
 final Shader eye,pupil,glow,fire,core;
 Ember(int id){
  this.id=id;
  boolean warm=id==BLAZE;
  eye=new RadialGradient(0,10,87,
   warm?new int[]{0xfffffff2,0xffffed98,0xffff8417,0xffc1230a,0xff3d0604}:
        new int[]{0xffffffff,0xffffffff,0xffeeeeee,0xff99999d,0xff18181c},
   new float[]{0,.46f,.70f,.90f,1},Shader.TileMode.CLAMP);
  pupil=new LinearGradient(0,-35,0,41,0xff111521,0xff000000,Shader.TileMode.CLAMP);
  glow=new RadialGradient(0,0,112,new int[]{0xd6ff7005,0x64ff2900,0x00ff1300},null,Shader.TileMode.CLAMP);
  fire=new LinearGradient(0,0,0,-153,new int[]{0xfffff69a,0xffffa10d,0xfff14604,0xffad0c06,0x00de1104},
    new float[]{0,.27f,.53f,.82f,1},Shader.TileMode.CLAMP);
  core=new LinearGradient(0,0,0,-93,0xfffffee4,0x00ffbc00,Shader.TileMode.CLAMP);
 }
 static float open(float t){
  float x=min(1,abs(t-.5f)/.155f);
  return x*x*(3-2*x);
 }
 void fill(Canvas c,Shader s){
  paint.setShader(s);paint.setColor(Color.WHITE);c.drawPath(shape,paint);paint.setShader(null);
 }
 void draw(Canvas c,float phase,float offset){
  c.drawColor(Color.BLACK);
  float t=phase*TAU;
  if(id==FIRE){flames(c,t,false);return;}
  // Blink once in the loop. The pupils continue their arc behind the lids.
  float amount=open(phase),look=29*s(t+.24f)+4*s(2*t);
  c.save();c.translate(0,offset<0?-49:24);
  if(id==BLAZE){
   for(int side=-1;side<=1;side+=2){
    c.save();c.translate(side*103,5);paint.setShader(glow);paint.setAlpha((int)(190*amount));
    c.drawCircle(0,0,112,paint);paint.setAlpha(255);paint.setShader(null);c.restore();
   }
  }
  for(int side=-1;side<=1;side+=2){
   c.save();c.translate(side*103,0);c.scale(-side,1);
   // Each outer corner stays put as the upper and lower lids meet.
   shape.rewind();shape.moveTo(-78,-36);
   shape.cubicTo(-40,-16+50*(1-amount),30,16+33*(1-amount),77,29);
   shape.cubicTo(47,49+67*amount,-43,34+105*amount,-78,-36);
   shape.close();
   fill(c,eye);
   if(amount>.015f){
    c.save();c.clipPath(shape);c.translate(6-side*look,4+4*q(t));
    paint.setShader(pupil);c.drawCircle(0,0,40,paint);paint.setShader(null);
    paint.setColor(0xbfe7edf8);c.drawCircle(-22,-1,7,paint);
    paint.setColor(0xb3ffffff);c.drawCircle(-24,-3,3,paint);
    c.restore();
   }else{
    shape.rewind();shape.moveTo(-78,-36);shape.cubicTo(-40,34,30,49,77,29);
    paint.setColor(id==BLAZE?0xffff7c29:0xffb1b1b5);
    paint.setStrokeWidth(3);paint.setStyle(Paint.Style.STROKE);c.drawPath(shape,paint);paint.setStyle(Paint.Style.FILL);
   }
   c.restore();
  }
  c.restore();
  if(id==BLAZE)flames(c,t,true);
 }
 void flames(Canvas c,float t,boolean low){
  // The flame front drifts sideways as heat lifts the tips, with a smaller
  // hotter front rising out of the same base. Sparks wrap at zero opacity.
  c.save();c.translate(0,235);
  float lift=low?.85f+.10f*s(t):.69f+.29f*q(t);
  c.scale(1,low?.64f*lift:1.55f*lift);
  paint.setShader(glow);
  c.save();c.scale(2.1f,1.45f);c.drawCircle(0,-27,112,paint);c.restore();paint.setShader(null);
  for(int layer=0;layer<3;layer++){
   c.save();c.translate(0,-13+layer*4);
   c.scale(1,layer==0?1f:layer==1?.73f:.57f);
   for(int i=-4;i<=4;i++){
    float angle=i*2.71f+layer*4.6f;
    float x=i*48+12*s(t+angle)+6*s(2*t-angle);
    float heat=1-.25f*abs(i)/4;
    float h=(101+29*s(2*t+angle)+20*q(t-angle))*heat;
    float tip=x+24*s(angle+t)+12*s(2*t+angle);
    float wind=27*q(t+angle);
    shape.rewind();shape.moveTo(x-54,28);
    shape.cubicTo(x-56,-h*.46f,x+wind,-h*.32f,tip,-h);
    shape.cubicTo(tip+16,-h*.73f,x+43-wind,-h*.52f,x+31,-h*.28f);
    shape.quadTo(x+46,-h*.34f,x+49,-h*.57f);
    shape.quadTo(x+62,-30,x+47,28);shape.close();
    fill(c,layer==2?core:fire);
   }
   c.restore();
  }
  c.restore();
  for(int i=0;i<28;i++){
   float f=(t/TAU+i*.618034f)%1f;
   float x=(i*103%385)-192+21*s(t+i*.4f);
   float y=214-f*(low?110:250);
   paint.setColor(alpha(i%2==0?0xffffcc51:0xffff5509,(int)(239*s((float)PI*f))));
   c.drawOval(x-1.6f,y-3.4f,x+1.6f,y+3.4f,paint);
  }
 }
}
