package in.aurawear.lab;
import android.graphics.*;
import java.util.Calendar;
import static java.lang.Math.*;
import static in.aurawear.lab.Signature.*;

/** One set of glyphs serves the clock preview and the watch's alpha-only FONT bank. */
final class DialLettering {
 static final int[] SEG={119,36,93,109,46,107,123,37,127,111};
 // Seven rows, five columns. The same masks go into the hardware glyph tiles.
 static final int[][] DOT={
  {14,17,19,21,25,17,14},{4,12,4,4,4,4,14},{14,17,1,2,4,8,31},{30,1,1,14,1,1,30},{2,6,10,18,31,2,2},
  {31,16,16,30,1,1,30},{14,16,16,30,17,17,14},{31,1,2,4,8,8,8},{14,17,17,14,17,17,14},{14,17,17,15,1,1,14}
 };
 final Signature sig;
 final int style,variant;
 final Paint paint=new Paint(3);
 final Path[] glyph=new Path[10];
 final RectF[] bounds=new RectF[10];
 final Typeface dial;
 DialLettering(Signature face){
  sig=face;style=face.frames!=null?face.frames.theme.style:face.id>=Ember.NIGHT?new int[]{0,2,1}[face.id-Ember.NIGHT]:(face.id*7+4)%10;variant=face.id>=Ember.NIGHT?5:face.id%50/10;
  dial=Typeface.create(new String[]{"sans-serif-black","serif","sans-serif-condensed","sans-serif-light","monospace",
    "sans-serif-medium","serif","sans-serif","sans-serif-condensed","sans-serif-black"}[style],
    (style==1||style==2||style==9?Typeface.BOLD:0)|(variant==1||style==6?Typeface.ITALIC:0));
  paint.setTextSize(120);paint.setTypeface(dial);paint.setStrokeJoin(Paint.Join.ROUND);
  for(int i=0;i<10;i++){
   String ch=Integer.toString(i);Path g=glyph[i]=new Path();paint.getTextPath(ch,0,1,0,0,g);
   RectF b=bounds[i]=new RectF();g.computeBounds(b,true);
  }
 }
 void digit(Canvas c,int n,float x,float y,float width,float height,int colour){
  c.save();c.translate(x,y);
  paint.setColor(colour);paint.setStyle(Paint.Style.FILL);
  float w=width*(.82f+.029f*variant),h=height*(.90f+.006f*sig.v);
  if(sig.frames!=null){
   MotionTheme theme=sig.frames.theme;
   float scale=sig.frames.size==1?.84f:sig.frames.size==2?1.09f:1;
   w=width*min(.95f,theme.width*scale);h=height*min(.95f,theme.height*scale);
  }
  if(sig.id==54||sig.id==69||sig.id==72||sig.id==85||sig.id==97){
   c.scale(w/50,h/70);
   for(int i=0;i<7;i++)for(int j=0;j<5;j++)if((DOT[n][i]&(16>>j))!=0){
    int xx=(j-2)*10,yy=(i-3)*10;
    if(variant==0||variant==3)c.drawCircle(xx,yy,3.8f+variant*.25f,paint);
    else c.drawRoundRect(xx-4,yy-4,xx+4,yy+4,variant==1?0:variant==2?2:3,variant==1?0:2,paint);
   }
  }else if(style==4||style==7){
   c.scale(w/60,h/100);
   if(variant%2==1)c.skew(-.062f,0);
   if(variant==3||variant==4){
    // Chamfered racing numerals.
    for(int i=0;i<7;i++)if((SEG[n]&(1<<i))!=0){
     c.save();if(i%3==0)c.translate(0,(i/3-1)*44);
     else{c.translate(i%3==1?-22:22,i<3?-22:22);c.rotate(90);}
     float r=style==4?5:3;
     Path segment=sig.path;segment.rewind();segment.moveTo(-20,0);segment.lineTo(-15,-r);
     segment.lineTo(15,-r);segment.lineTo(20,0);segment.lineTo(15,r);segment.lineTo(-15,r);
     segment.close();c.drawPath(segment,paint);c.restore();
    }
    c.restore();return;
   }
   paint.setStrokeWidth(7+variant*.83f);paint.setStyle(Paint.Style.STROKE);
   paint.setStrokeCap(style==4?Paint.Cap.SQUARE:Paint.Cap.ROUND);
   for(int i=0;i<7;i++)if((SEG[n]&(1<<i))!=0){
    if(i%3==0){int yy=(i/3-1)*44;c.drawLine(-15,yy,15,yy,paint);}
    else{int xx=i%3==1?-23:23,yy=i<3?-22:22;c.drawLine(xx,yy-14,xx,yy+14,paint);}
   }
  }else{
   RectF b=bounds[n];Path g=glyph[n];
   float ratio=n==1?max(.55f,min(1,b.width()/bounds[0].width())):1;
   c.scale(w*ratio/max(1,b.width()),h/max(1,b.height()));c.translate(-b.centerX(),-b.centerY());
   if(style==5||style==9){
    float r=b.top+b.height()*(.34f+.06f*variant);
    c.clipOutRect(b.left-10,r,b.right+10,r+3);
   }
   if(variant==4&&style%2==0){
    for(int k=1;k<5;k++){float yy=b.top+b.height()*k/5;c.clipOutRect(b.left-10,yy,b.right+10,yy+1.9f);}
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
 void furniture(Canvas c,int layout,int tone,boolean ticks){
  if(!ticks)return;
  c.save();
  for(int i=0;i<60;i++){
   sig.pen(i%5==0?tone:0x9effffff,i%5==0?4:1.5f);
   c.drawLine(0,-224,0,i%5==0?-212:-220,sig.p);c.rotate(6);
  }
  c.restore();
 }
 void clock(Canvas c,int layout,int tone,Calendar now,boolean format24){
  int hr=now.get(Calendar.HOUR_OF_DAY),min=now.get(Calendar.MINUTE);
  if(!format24)hr=(hr+11)%12+1;
  boolean stack=layout==6,upper=layout%2==0;
  int x=stack?0:layout<2?-50:layout<4?0:50;
  if(stack){
   pair(c,hr,0,-83,71,109,tone);pair(c,min,0,36,71,109,tone);
  }else{
   int y=upper?-112:110;
   pair(c,hr,x-56,y,47,74,tone);pair(c,min,x+56,y,47,74,tone);
   sig.pen(tone,0);c.drawCircle(x,y-13,4.5f,sig.p);c.drawCircle(x,y+13,4.5f,sig.p);
  }

 }
}
