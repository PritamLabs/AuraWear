package in.aurawear.lab;

import android.graphics.*;
import static java.lang.Math.*;

/** Procedural layers in panel pixels. Every curve closes on the same phase.
 * Activity previews and encoded backgrounds call the same drawing routines. */
final class WatchArt {
 private static final float TAU=(float)(PI*2);
 private final MotionTheme theme;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.DITHER_FLAG);
 private final Path path=new Path(),lid=new Path();
 private final RectF track=new RectF(-222,-222,222,222);
 private final RectF trail=new RectF(-200,-200,200,200);
 private final Shader halo,sky,disc;
 private final Shader[] iris;
 private static final int[] EYES={0xff64ff94,0xff987bff,0xffffb638};
 private static final int[] BLOOM={0xff572052,0xff9a346c,0xffe9659d,0xffffa0c4,0xffffdce2};
 WatchArt(MotionTheme theme){
  this.theme=theme;
  p.setStrokeCap(Paint.Cap.ROUND);
  int light=theme.accent;
  halo=new RadialGradient(0,0,1,new int[]{alpha(light,235),alpha(light,88),alpha(light,0)},new float[]{0,.39f,1},Shader.TileMode.CLAMP);
  boolean pink=theme.scene==12;
  sky=new RadialGradient(0,48,246,pink?new int[]{0xfff19d9f,0xff652e58,0xff301839,0xff100f25}
    :new int[]{0xff8c1018,0xff380712,0xff170811,0xff080812},new float[]{0,.48f,.75f,1},Shader.TileMode.CLAMP);
  disc=new RadialGradient(-22,17,156,pink?new int[]{0xfffffff4,0xffffdfcb,0xffffa3ac}
    :new int[]{0xffff4938,0xfff52022,0xffa50612},new float[]{0,.63f,1},Shader.TileMode.CLAMP);
  iris=theme.scene==11?new Shader[3]:null;
  if(iris!=null)for(int i=0;i<iris.length;i++){
   int v=EYES[i];
   iris[i]=new RadialGradient(0,0,49,new int[]{0xff071020,mix(v,0xff101328,.5f),v,mix(v,-1,.35f),0xff0c1a20},
    new float[]{0,.25f,.74f,.90f,1},Shader.TileMode.CLAMP);
  }
 }
 private static float s(float a){return (float)sin(a);}
 private static float q(float a){return (float)cos(a);}
 private static int alpha(int v,int opacity){return (v&0xffffff)|(max(0,min(255,opacity))<<24);}
 static int mix(int a,int b,float u){
  u=max(0,min(1,u));
  return Color.rgb(round(Color.red(a)*(1-u)+Color.red(b)*u),round(Color.green(a)*(1-u)+Color.green(b)*u),round(Color.blue(a)*(1-u)+Color.blue(b)*u));
 }
 static int breathing(int ink,float phase){
  float wave=.5f-.5f*q(phase*TAU);
  return mix(ink,0xfffefbff,.44f*wave);
 }
 private void pen(int col,float width){
  p.setShader(null);p.setColor(col);p.setStyle(width==0?Paint.Style.FILL:Paint.Style.STROKE);p.setStrokeWidth(width);
 }
 private void dot(Canvas c,float x,float y,float r,int shade){pen(shade,0);c.drawCircle(x,y,r,p);}
 private void gleam(Canvas c,float x,float y,float rx,float ry,int opacity){
  c.save();c.translate(x,y);c.scale(rx,ry);pen(-1,0);p.setShader(halo);p.setAlpha(opacity);c.drawCircle(0,0,1,p);c.restore();
 }
 private void star(Canvas c,float x,float y,float radius,int colour){
  pen(colour,1.5f);c.drawLine(x-radius,y,x+radius,y,p);c.drawLine(x,y-radius*1.5f,x,y+radius*1.5f,p);
  dot(c,x,y,max(1,radius*.42f),colour);
 }
 // The WF clock is one fixed ARGB ink. Its reflected light, edge scale
 // and highlights live in the background and never contain numerals.
 void rim(Canvas c,float phase,int layout,int ink){
  float u=TAU*phase,breath=.5f-.5f*q(u);
  int x=layout<2?-50:layout<4?0:50,y=layout%2==0?-112:110;
  gleam(c,x,y,147,65,(int)(23+27*breath));
  int lum=breathing(ink,phase);
  int accent=ink==theme.ink?theme.accent:ink;
  pen(0x8505080d,9);c.drawCircle(0,0,228,p);
  pen(alpha(ink,66),1.6f);c.drawCircle(0,0,222,p);
  for(int i=0;i<2;i++){
   // Two arcs ease around the sides. A half-turn must not duplicate
   // the mirrored return of a gesture after RGB565 compression.
   float start=19+22*s(u)+180*i,theta=start*TAU/360;
   pen(alpha(accent,126),3);c.drawArc(track,start-38,38,false,p);
   pen(alpha(lum,220),3.5f);c.drawArc(track,start-14,14,false,p);
   dot(c,222*q(theta),222*s(theta),3.4f,lum);
  }
  c.save();
  for(int i=0;i<12;i++){
   int col=alpha(lum,i%3==0?228:130);
   pen(col,i%3==0?3.2f:2.05f);c.drawLine(0,-216,0,i%3==0?-206:-212,p);c.rotate(30);
  }
  c.restore();
  c.save();c.translate(x,y+(y<0?43:-43));
  pen(alpha(accent,155),2);c.drawLine(-27,0,-7,0,p);c.drawLine(7,0,27,0,p);
  c.rotate(45);pen(lum,0);float size=2.2f+breath*1.6f;c.drawRoundRect(-size,-size,size,size,1,1,p);c.restore();
 }
 private void drift(Canvas c,float phase,boolean sparks){
  for(int i=0;i<19;i++){
   float k=(phase+i*.381966f)%1,fade=s(k*(float)PI),x=(i*73%387)-193+9*s(k*TAU+i),y=180-k*228;
   int col=alpha((i%4==0)?-1:theme.ink,(int)(218*fade*fade));
   if(sparks){pen(col,1.5f+i%2);c.drawLine(x,y,x-3,y+4+i%6,p);}
   else if(i%3==0)star(c,x,y,fade*(2+i%4),col);
   else dot(c,x,y,1.3f+1.1f*fade,col);
  }
 }
 void detail(Canvas c,float phase){
  float u=phase*TAU,b=.5f-.5f*q(u);
  switch(theme.scene){
   case 0:gleam(c,0,91,132,120,(int)(23+50*b));drift(c,phase,true);break;
   case 1:
    gleam(c,0,-19,118,115,(int)(24+b*46));
    drift(c,phase,false);break;
   case 2:case 8:
    for(int i=0;i<12;i++){
     float k=(phase+i*.618034f)%1,x=398*k-199,y=105+i*6;
     pen(alpha(theme.accent,(int)(152*s((float)PI*k))),1.4f+i%2);
     c.drawLine(x-9-i%7,y,x+7,y,p);
    }
    gleam(c,0,116,201,37,(int)(20+65*b));break;
   case 3:case 7:drift(c,phase,false);break;
   case 4:case 9:
    gleam(c,-82+12*s(u),6,77,34,(int)(9+74*b));gleam(c,82+12*s(u),6,77,34,(int)(9+74*b));break;
   case 5:drift(c,phase,true);break;
   case 6:
    for(int i=0;i<3;i++){
     pen(alpha(EYES[i],115),2.65f);c.drawArc(trail,phase*360+i*120,21,false,p);
    }
    drift(c,phase,false);break;
  }
 }
 void scene(Canvas c,float phase){
  if(theme.scene==11){eyes(c,phase);return;}
  boolean pink=theme.scene==12;
  pen(-1,0);p.setShader(sky);c.drawRect(-234,-234,234,234,p);
  float u=phase*TAU;
  for(int i=0;i<48;i++){
   float x=i*137%445-222,y=i*67%339-148,v=.5f+.5f*s(u+i*2.41f);
   dot(c,x,y,1+.85f*v,alpha(theme.ink,(int)(161*v)));
  }
  gleam(c,0,49,172,172,(int)(154+31*s(u)));
  float radius=pink?84:115;
  dot(c,0,49,radius+2,alpha(theme.ink,151));p.setShader(disc);p.setColor(-1);c.drawCircle(0,49,radius,p);
  if(pink)blossom(c,phase);else scarlet(c,phase);
 }
 void scarlet(Canvas c,float phase){
  float u=phase*TAU;
  for(int i=0;i<6;i++){
   float x=(i%2==0?-148:148)+s(u+2*i)*15,y=-27+i*28;
   pen(0xb418080f,5+i);c.drawLine(x-47,y,x+57,y,p);
   pen(0xa6290d12,2);c.drawLine(x-71,y-10,x+74,y-10,p);
  }
  pen(0xff0d0910,0);
  path.rewind();path.moveTo(-155,112);path.quadTo(0,143,155,112);path.lineTo(142,131);path.quadTo(0,154,-142,131);path.close();c.drawPath(path,p);
  c.drawRect(-87,134,-65,226,p);c.drawRect(65,134,87,226,p);c.drawRect(-119,157,119,167,p);
  // Seated traveller and a loose scarf over a shrine gate.
  path.rewind();path.moveTo(-18,34);path.lineTo(-35,50);path.lineTo(-40,89);
  path.quadTo(-90,105,-34,127);path.lineTo(47,127);path.quadTo(75,98,33,90);
  path.lineTo(31,51);path.lineTo(11,34);path.close();c.drawPath(path,p);
  dot(c,-4,19,19,0xff0d0910);dot(c,-12,-1,8,0xff0d0910);
  pen(0xff0d0910,6);c.drawLine(20,60,48,5,p);c.drawLine(30,19,49,29,p);
  pen(0xffff8d62,2);c.drawLine(-31,51,-16,40,p);c.drawLine(33,51,37,72,p);
  path.rewind();path.moveTo(-20,41);path.cubicTo(-60,14+12*s(u),-77,79+13*q(u),-146,25+9*s(u));
  path.cubicTo(-76,53+8*q(u),-81,0,-17,32);path.close();pen(0xff620b18,0);c.drawPath(path,p);
  pen(0xffb51122,6);c.drawLine(-18,37,12,35,p);
  drift(c,phase,true);
 }
 private static final class Trees {
  static final Bitmap ink=draw();
  static Bitmap draw(){
   Bitmap b=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
   b.setDensity(Bitmap.DENSITY_NONE);
   Canvas c=new Canvas(b);c.translate(233,233);
   new WatchArt(MotionTheme.ALL[12]).branches(c);
   return b;
  }
 }
 private void branches(Canvas c){
  for(int side=-1;side<=1;side+=2){
   c.save();c.scale(side,1);
   for(int j=0;j<3;j++){
    c.save();c.translate(185,182-j*110);c.rotate(j==0?-47:j==1?-3:29);
    path.rewind();path.moveTo(42,126);path.quadTo(-24,19,-67,-72);
    pen(0xff2e1129,10-j);c.drawPath(path,p);
    for(int i=0;i<25;i++){
     float t=i*.41f,x=-57+i*2.7f+23*s(i*2.1f+side),y=-66+i*3.6f+21*q(i*1.66f);
     dot(c,x,y,10+i%5,BLOOM[i%3]);
     if(i%3!=0)continue;
     for(int k=0;k<5;k++,t+=TAU/5)dot(c,x+7*q(t),y+7*s(t),5.4f,BLOOM[2+(k+i)%2]);
     dot(c,x,y,2.4f,0xfffee3aa);
    }
    c.restore();
   }
   c.restore();
  }
 }
 void blossom(Canvas c,float phase){
  float u=TAU*phase;
  for(int i=0;i<25;i++){
   float a=i*2.4f,r=11+i*2.45f;
   dot(c,r*q(a),49+r*s(a),2+i%7,0x30b66d87);
  }
  // Branches and blossoms do not move. Cache their hundreds of paths once.
  pen(-1,0);c.drawBitmap(Trees.ink,-233,-233,p);
  for(int i=0;i<4;i++){
   float t=(phase+i*.083f)%1,x=t*400-200,y=62-i*10+6*s(u+i),wing=9*q(u*3+i*.6f);
   path.rewind();path.moveTo(x-13,y-wing);path.quadTo(x-4,y-5,x,y+3);path.quadTo(x+4,y-5,x+13,y-wing);
   pen(alpha(0xff281431,(int)(246*s(t*(float)PI))),2.65f);c.drawPath(path,p);
  }
  for(int i=0;i<19;i++){
   float t=(phase+i*.618f)%1,x=(i*133)%388-194+18*s(TAU*t+i),y=-74+t*289;
   c.save();c.translate(x,y);c.rotate(360*t+i*100);pen(alpha(BLOOM[3+i%2],(int)(250*s(t*(float)PI))),0);
   c.drawOval(-3,-7,3,7,p);c.restore();
  }
 }
 void eyes(Canvas c,float phase){
  c.drawColor(0xff030609);
  float u=phase*TAU,colour=phase*3;
  int n=(int)colour%3,next=(n+1)%3;
  float f=colour-(int)colour;f=f*f*(3-2*f);
  int tint=mix(EYES[n],EYES[next],f);
  float blink=(float)pow(max(0,-q(u)),23),open=1-.94f*blink;
  for(int side=-1;side<=1;side+=2){
   c.save();c.translate(side*94,39);c.scale(-side,open);
   lid.rewind();lid.moveTo(-75,-39);lid.cubicTo(-28,-43,31,-29,68,30);
   lid.cubicTo(5,49,-73,39,-75,-39);lid.close();
   pen(alpha(tint,41),17);c.drawPath(lid,p);pen(alpha(tint,167),3.4f);c.drawPath(lid,p);
   c.clipPath(lid);c.drawColor(mix(tint,0xff071520,.73f));c.translate(-7-side*11*s(u),-4);
   pen(-1,0);p.setShader(iris[n]);c.drawCircle(0,0,50,p);p.setShader(iris[next]);p.setAlpha(round(255*f));c.drawCircle(0,0,50,p);
   for(int i=0;i<58;i++){
    float k=TAU*i/58,r=34+i%8;
    pen(i%3==0?0x70213d36:0x7ffcffff,1.4f);c.drawLine(19*q(k),19*s(k),r*q(k),r*s(k),p);
   }
   pen(0xff041316,0);c.drawOval(-11,-39,11,39,p);
   dot(c,-15,-12,7,0xeaffffff);dot(c,-7,-4,2.9f,-1);c.restore();
  }
 }
}
