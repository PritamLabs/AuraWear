package in.aurawear.lab;

import android.graphics.*;
import java.time.LocalTime;

final class DialDesign implements DialFile.Pixels {
 final boolean stack;
 final Bitmap base=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
 final Bitmap preview;
 final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 final int tint;

 DialDesign(DialStudio studio){
  stack=studio.style==2;tint=DialStudio.palette[studio.color];
  Canvas canvas=new Canvas(base);
  canvas.drawColor(Color.BLACK);
  studio.backgroundOnly=true;
  try{studio.paint(canvas,466,466);}finally{studio.backgroundOnly=false;}
  pen.setTypeface(Typeface.create(new String[]{"sans-serif-medium","serif","monospace"}[studio.font],Typeface.BOLD));
  pen.setTextAlign(Paint.Align.CENTER);pen.setColor(tint);pen.setTextSize(22);
  String name=studio.prefs.getString("label","A U R A");
  if(pen.measureText(name)>238)pen.setTextSize(22*238/pen.measureText(name));
  canvas.drawText(name,233,stack?114:145,pen);
  // One opaque clock panel keeps the shared numeral backgrounds identical.
  pen.setColor(Color.BLACK);
  canvas.drawRoundRect(stack?154:76,stack?124:171,stack?312:390,stack?346:295,24,24,pen);
  pen.setColor(tint);
  if(!stack){
   canvas.drawCircle(233,218,6,pen);canvas.drawCircle(233,248,6,pen);
  }
  pen.setTextSize(84);
  for(int n=0;n<10;n++)if(pen.measureText(""+n)>58)pen.setTextSize(pen.getTextSize()*58/pen.measureText(""+n));
  preview=base.copy(Bitmap.Config.ARGB_8888,true);
  Canvas face=new Canvas(preview);
  LocalTime now=LocalTime.now();
  int[] digits={now.getHour()/10,now.getHour()%10,now.getMinute()/10,now.getMinute()%10};
  for(int i=0;i<4;i++)face.drawBitmap(tile(i,digits[i]),DialFile.x(stack,i),DialFile.y(stack,i),null);
 }
 Bitmap tile(int slot,int digit){
  int x=DialFile.x(stack,slot),y=DialFile.y(stack,slot);
  Bitmap tile=Bitmap.createBitmap(DialFile.W,DialFile.H,Bitmap.Config.ARGB_8888);
  Canvas canvas=new Canvas(tile);canvas.drawBitmap(base,-x,-y,null);
  pen.setColor(Color.WHITE);
  canvas.drawText(""+digit,DialFile.W/2f,(DialFile.H-pen.ascent()-pen.descent())/2,pen);
  return tile;
 }
 public int[] render(int i,int w,int h){
  Bitmap b=i==0?base:i==1?Bitmap.createScaledBitmap(preview,w,h,true):tile((i-2)/10,(i-2)%10);
  int[] pixels=new int[w*h];b.getPixels(pixels,0,w,0,0,w,h);
  if(b!=base&&b!=preview)b.recycle();
  return pixels;
 }
}
