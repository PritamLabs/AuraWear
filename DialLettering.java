package in.aurawear.lab;
import android.graphics.*;
import java.util.Calendar;
import static java.lang.Math.*;
import static in.aurawear.lab.Signature.*;

/** One set of glyphs serves the clock preview and the watch's alpha-only FONT bank. */
final class DialLettering {
 static final int[] SEG={119,36,93,109,46,107,123,37,127,111};
 static final String[] DAYS={"","SUN","MON","TUE","WED","THU","FRI","SAT"};
 static final String[] LABEL={"ORBIT","ALPINE","SILK","FLORA","DRIVE","FRACTAL","TIDAL","NOVA","SOLAR","WAVE"};
 final Signature sig;
 final int style,variant,accent;
 final Paint paint=new Paint(3);
 final Path[] glyph=new Path[10];
 final RectF[] bounds=new RectF[10];
 final Path logo=new Path();
 final String edition;
 final Typeface dial;
 final Paint caption=new Paint(3);
 int day=-1;
 String date;
 DialLettering(Signature face){
  sig=face;style=(face.id*7+4)%10;variant=face.id%50/10;accent=face.art.glint;
  dial=Typeface.create(new String[]{"sans-serif-black","serif","sans-serif-condensed","sans-serif-light","monospace",
    "sans-serif-medium","serif","sans-serif","sans-serif-condensed","sans-serif-black"}[style],
    (style==1||style==2||style==9?Typeface.BOLD:0)|(variant==1||style==6?Typeface.ITALIC:0));
  paint.setTextSize(120);paint.setTypeface(dial);paint.setStrokeJoin(Paint.Join.ROUND);
  for(int i=0;i<10;i++){
   String ch=Integer.toString(i);Path g=glyph[i]=new Path();paint.getTextPath(ch,0,1,0,0,g);
   RectF b=bounds[i]=new RectF();g.computeBounds(b,true);
  }
  edition=LABEL[face.f]+"  /  "+face.number[face.id%50+1];
  caption.setTextAlign(Paint.Align.CENTER);caption.setTypeface(Typeface.create("sans-serif-medium",0));
  caption.setLetterSpacing(.08f);
  int spikes=3+face.id%7;
  for(int i=0;i<2*spikes;i++){
   float angle=TAU*i/(2*spikes),r=i%2==0?11:3+face.v*1.5f;
   if(i==0)logo.moveTo(0,-r);else logo.lineTo(r*s(angle),-r*q(angle));
  }
  logo.close();
 }
 void digit(Canvas c,int n,float x,float y,float width,float height,int colour){
  c.save();c.translate(x,y);
  paint.setColor(colour);paint.setStyle(Paint.Style.FILL);
  float w=width*(.82f+.029f*variant),h=height*.92f;
  if(style==4||style==7){
   c.scale(w/60,h/100);
   if(variant%2==1)c.skew(-.047f,0);
   paint.setStrokeWidth(7+variant*.83f);paint.setStyle(Paint.Style.STROKE);
   paint.setStrokeCap(style==4?Paint.Cap.SQUARE:Paint.Cap.ROUND);
   for(int i=0;i<7;i++)if((SEG[n]&(1<<i))!=0){
    if(i%3==0){int yy=(i/3-1)*44;c.drawLine(-15,yy,15,yy,paint);}
    else{int xx=i%3==1?-23:23,yy=i<3?-22:22;c.drawLine(xx,yy-14,xx,yy+14,paint);}
   }
  }else{
   RectF b=bounds[n];Path g=glyph[n];
   float ratio=n==1&&width>height*.46f?max(.55f,min(1,b.width()/bounds[0].width())):1;
   c.scale(w*ratio/max(1,b.width()),h/max(1,b.height()));c.translate(-b.centerX(),-b.centerY());
   if(style==5||style==9){
    float r=b.top+b.height()*(.34f+.06f*variant);
    c.clipOutRect(b.left-10,r,b.right+10,r+3);
   }
   if(style==8){
    paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3.2f+variant*.5f);
   }else if(style==3||style==5||variant==2){
    paint.setStyle(Paint.Style.FILL_AND_STROKE);paint.setStrokeWidth(style==3?2:1.2f);
   }
   c.drawPath(g,paint);
  }
  c.restore();
 }
 int[] glyphPixels(int n,int w,int h){
  Bitmap tile=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
  digit(new Canvas(tile),n,w*.5f,h*.5f,w,h,Color.WHITE);
  int[] pixels=new int[w*h];tile.getPixels(pixels,0,w,0,0,w,h);tile.recycle();return pixels;
 }
 void pair(Canvas c,int value,float x,float y,float w,float h,int tint){
  digit(c,value/10,x-w*.5f,y,w,h,tint);digit(c,value%10,x+w*.5f,y,w,h,tint);
 }
 void badge(Canvas c,float x,float y,int tone){
  c.save();c.translate(x,y);c.rotate(sig.id%5*12);
  sig.pen(tone,2.5f);c.drawPath(logo,sig.p);
  sig.pen(accent,0);c.drawCircle(0,0,2.6f,sig.p);c.restore();
 }
 void furniture(Canvas c,int layout,int tone,boolean ticks){
  boolean stack=layout==6;
  int x=stack?0:layout<2?-50:layout<4?0:50;
  int y=stack?0:layout%2==0?-88:95;
  int mode=(sig.id+variant)%6;
  sig.pen(0x23040813,0);c.drawCircle(0,0,233,sig.p);
  c.save();c.translate(x,y);
  float w=stack?88:123,h=stack?164:76;
  sig.pen(mode==3?0x9a080814:0xb4070912,0);
  if(mode==0)c.drawRoundRect(-w,-h,w,h,15,15,sig.p);
  else if(mode==1&&!stack){
   c.drawRoundRect(-w,-h,-3,h,25,25,sig.p);
   c.drawRoundRect(3,-h,w,h,25,25,sig.p);
  }else if(mode==2){
   c.drawRoundRect(-w,-h,w,h,32,32,sig.p);sig.pen(alpha(sig.a,150),2);
   c.drawRoundRect(-w,-h,w,h,32,32,sig.p);
   sig.pen(accent,5);c.drawLine(-w,-17,-w,17,sig.p);
  }else if(mode==3){
   c.drawRoundRect(-w,-h,w,h,7,7,sig.p);
   sig.pen(tone,3);
   for(int a=-1;a<=1;a+=2)for(int b=-1;b<=1;b+=2){
    c.drawLine(a*(w-18),b*h,a*w,b*h,sig.p);c.drawLine(a*w,b*h,a*w,b*(h-18),sig.p);
   }
  }else c.drawRoundRect(-w,-h,w,h,mode==5?50:69,mode==5?50:69,sig.p);
  c.restore();
  if(ticks||sig.f==4){
   c.save();for(int i=0;i<60;i++){
    sig.pen(i%5==0?tone:0x9effffff,i%5==0?4:1.5f);c.drawLine(0,-224,0,i%5==0?-212:-220,sig.p);c.rotate(6);
   }c.restore();
  }else if(mode==0||mode==4){
   sig.art.arc(c,218,0,360,alpha(sig.b,181),5);
   sig.art.arc(c,218,-90+sig.id*23,80+sig.v*12,tone,5);
  }else if(mode==2||mode==5){
   for(int i=0;i<4;i++)sig.art.arc(c,219,15+90*i,58,i%2==0?accent:tone,4);
  }
  int sy=DialMark.centre(layout);
  sig.brand.watch(c,layout,false,tone,DialMark.AURA);
  badge(c,-64,sy,tone);
  if(!stack){
   caption.setTextSize(12);caption.setColor(0xfff7f6ff);
   c.drawText(edition,0,sy+(sy<0?29:-21),caption);
  }
 }
 void clock(Canvas c,int layout,int tone,Calendar now,boolean format24){
  int hr=now.get(Calendar.HOUR_OF_DAY),min=now.get(Calendar.MINUTE);
  if(!format24)hr=(hr+11)%12+1;
  int stamp=now.get(Calendar.DAY_OF_MONTH)+100*now.get(Calendar.DAY_OF_WEEK);
  if(stamp!=day){day=stamp;date=DAYS[day/100]+" "+sig.number[day%100];}
  boolean stack=layout==6,upper=layout%2==0;
  int x=stack?0:layout<2?-50:layout<4?0:50;
  if(stack){
   pair(c,hr,0,-83,71,109,tone);pair(c,min,0,36,71,109,tone);
  }else{
   int y=upper?-112:110;
   pair(c,hr,x-56,y,47,74,tone);pair(c,min,x+56,y,47,74,tone);
   sig.pen(tone,0);c.drawCircle(x,y-13,4.5f,sig.p);c.drawCircle(x,y+13,4.5f,sig.p);
  }
  caption.setColor(tone);caption.setTextSize(stack?24:26);c.drawText(date,x,stack?139:upper?-38:62,caption);
 }
}
