package in.aurawear.lab;
import android.graphics.*;
import java.util.Calendar;
import static java.lang.Math.*;
import static in.aurawear.lab.Signature.*;

/** One set of glyphs serves the clock preview and the watch's alpha-only FONT bank. */
final class DialLettering {
 static final int[] SEG={119,36,93,109,46,107,123,37,127,111};
 static final String[] DAYS={"","SUN","MON","TUE","WED","THU","FRI","SAT"};
 // Seven rows, five columns. The same masks go into the hardware glyph tiles.
 static final int[][] DOT={
  {14,17,19,21,25,17,14},{4,12,4,4,4,4,14},{14,17,1,2,4,8,31},{30,1,1,14,1,1,30},{2,6,10,18,31,2,2},
  {31,16,16,30,1,1,30},{14,16,16,30,17,17,14},{31,1,2,4,8,8,8},{14,17,17,14,17,17,14},{14,17,17,15,1,1,14}
 };
 final Signature sig;
 final int style,variant,accent;
 final Paint paint=new Paint(3);
 final Path[] glyph=new Path[10];
 final RectF[] bounds=new RectF[10];
 final Path logo=new Path();
 final String edition;
 final Paint word=new Paint(3);
 final float half;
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
  edition=names[face.id].toUpperCase(java.util.Locale.ROOT);
  caption.setTextAlign(Paint.Align.CENTER);caption.setTypeface(Typeface.create("sans-serif-medium",0));
  caption.setLetterSpacing(.08f);
  word.setTextAlign(Paint.Align.CENTER);
  word.setTypeface(Typeface.create(new String[]{"sans-serif-medium","serif","sans-serif-condensed","monospace","sans-serif-black"}[face.v],
    face.f%4==1?Typeface.BOLD_ITALIC:Typeface.BOLD));
  word.setLetterSpacing(.035f+.035f*(face.f%4));
  word.setTextSize(17);
  word.setTextSize(17*min(1f,100/max(1f,word.measureText(edition))));
  half=word.measureText(edition)/2;
  emblem();
 }
 void emblem(){
  // Each family gets a different silhouette. Variants use different geometry.
  final int n=sig.v;
  switch(sig.f){
   case 0:
    logo.addCircle(0,0,6+n*.65f,Path.Direction.CW);
    logo.addOval(-13,-3,13,3,Path.Direction.CW);break;
   case 1:
    logo.moveTo(-13,8);logo.lineTo(-4,-10);logo.lineTo(6,8);
    logo.moveTo(1,-1);logo.lineTo(5,-4-n);logo.lineTo(13,8);break;
   case 2:
    for(int i=-1;i<=1;i++){logo.moveTo(-12,i*6);logo.cubicTo(-4,-11-n+i*5,3,12+n+i*5,12,i*5);}break;
   case 3:
    for(int i=0;i<4+n;i++){
     float a=TAU*i/(4+n);logo.addCircle(s(a)*7,q(a)*7,3.6f,Path.Direction.CW);
    }break;
   case 4:
    for(int i=0;i<8+n;i++){
     float a=TAU*i/(8+n);logo.moveTo(6*s(a),6*q(a));logo.lineTo(11*s(a),11*q(a));
    }logo.addCircle(0,0,4,Path.Direction.CW);break;
   case 5:
    logo.moveTo(-11,-2);logo.lineTo(-6,-8);logo.lineTo(6,-8);logo.lineTo(11,-2);
    logo.lineTo(0,10);logo.close();logo.moveTo(-11,-2);logo.lineTo(11,-2);
    logo.moveTo(-4+n,-8);logo.lineTo(0,9);break;
   case 6:
    logo.moveTo(-12,6);logo.quadTo(-5,-10,10,-7);
    logo.quadTo(0,-4,3,4);logo.quadTo(7,9,12,4);logo.moveTo(-11,10);logo.lineTo(8,10);break;
   case 7:
    for(int i=0;i<8;i++){
     float a=TAU*i/8,r=i%2==0?11:2+n*.55f;
     if(i==0)logo.moveTo(0,-r);else logo.lineTo(r*s(a),-r*q(a));
    }logo.close();break;
   case 8:
    logo.addCircle(-3,0,8,Path.Direction.CW);logo.addCircle(4,0,7+n*.6f,Path.Direction.CW);break;
   default:
    for(int i=-2;i<=2;i++){float h=3+7*abs(s(i*1.8f+.7f*n));logo.moveTo(i*5,-h);logo.lineTo(i*5,h);}
  }
 }
 void digit(Canvas c,int n,float x,float y,float width,float height,int colour){
  c.save();c.translate(x,y);
  paint.setColor(colour);paint.setStyle(Paint.Style.FILL);
  float w=width*(.82f+.029f*variant),h=height*(.90f+.006f*sig.v);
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
 void signature(Canvas c,int y,int tone){
  c.save();c.translate(0,y);
  float edge=half+25;
  if(y==-176&&edge>59)c.scale(59f/edge,1);
  sig.pen(0xd7060711,0);float corner=sig.v%2==0?14:5;
  c.drawRoundRect(-edge,-14,edge,14,corner,corner,sig.p);
  word.setColor(tone);c.drawText(edition,13,-(word.ascent()+word.descent())*.5f,word);
  c.translate(-half-4,0);c.scale(.78f,.78f);
  if(sig.f==0||sig.f==7||sig.f==8)c.rotate(13*sig.v-32);
  sig.pen(accent,2.8f);c.drawPath(logo,sig.p);
  c.restore();
 }
 void furniture(Canvas c,int layout,int tone,boolean ticks){
  boolean stack=layout==6;
  int x=stack?0:layout<2?-50:layout<4?0:50;
  int y=stack?0:layout%2==0?-88:95;
  int mode=(sig.id+variant*3)%10;
  sig.pen(0x23040813,0);c.drawCircle(0,0,233,sig.p);
  c.save();c.translate(x,y);
  float w=stack?88:123,h=stack?164:76;
  sig.pen(mode==3?0x9a080814:0xb4070912,0);
  if(mode==6||mode==7){
   sig.pen(0x72030711,0);c.drawOval(-w*1.18f,-h*1.15f,w*1.18f,h*1.15f,sig.p);
   sig.pen(tone,3);
   float y0=stack?h-57:y>0?-22:22;
   if(mode==6)c.drawLine(-41,y0,41,y0,sig.p);
   else for(int i=-1;i<=1;i+=2)c.drawLine(67*i,y0,92*i,y0,sig.p);
  }else if(mode==8){
   sig.pen(0x8a060915,0);c.drawRoundRect(-w,-h,w,h,23,23,sig.p);
   sig.pen(accent,5);c.drawLine(-w+19,-h,-w+61,-h,sig.p);c.drawLine(w-61,h,w-19,h,sig.p);
  }else if(mode==9){
   sig.pen(0xb0050711,0);c.drawRoundRect(-w,-h,w,h,42,42,sig.p);
   sig.pen(alpha(tone,202),3);c.drawArc(-w,-h,w,h,47,79,false,sig.p);c.drawArc(-w,-h,w,h,227,79,false,sig.p);
  }else if(mode==0)c.drawRoundRect(-w,-h,w,h,15,15,sig.p);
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
  signature(c,DialMark.centre(layout),tone);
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
