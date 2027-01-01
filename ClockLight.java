package in.aurawear.lab;

import android.graphics.*;
import java.util.Calendar;

/** The phone tints a cached time mask. The watch receives a reflection in
 * the background only, leaving every reading to its own live clock. */
final class ClockLight {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private final Matrix shift=new Matrix();
 private LinearGradient shine,reflection;
 private Bitmap mask;
 private Canvas stencil;
 private int colour,reading=-1,position=-1,size=-1;
 private void palette(int ink){
  if(colour==ink&&shine!=null)return;
  colour=ink;
  int pale=WatchArt.mix(ink,Color.WHITE,.88f);
  int edge=WatchArt.mix(ink,0xff514a75,.19f);
  shine=new LinearGradient(-77,-20,77,20,new int[]{edge,ink,pale,ink,edge},
    new float[]{0,.18f,.48f,.78f,1},Shader.TileMode.CLAMP);
  int transparent=ink&0xffffff;
  reflection=new LinearGradient(-74,-22,74,22,
    new int[]{transparent,transparent|0x18000000,transparent|0x39000000,transparent|0x18000000,transparent},
    new float[]{0,.32f,.5f,.68f,1},Shader.TileMode.CLAMP);
 }
 private void light(Shader shader,float phase,float x,float y){
  float t=(float)(phase*Math.PI*2);
  shift.setTranslate(x-128*(float)Math.cos(t),y+7*(float)Math.sin(t));
  shader.setLocalMatrix(shift);p.setShader(shader);
 }
 static int centreX(int layout){return layout==6?0:layout<2?-50:layout<4?0:50;}
 static int centreY(int layout){return layout==6?-24:layout%2==0?-112:110;}
 void glow(Canvas c,int w,int h,int layout,int ink,float phase){
  palette(ink);
  boolean stacked=layout==6;
  float r=stacked?84:112,v=stacked?109:39;
  float unit=Math.min(w,h)/466f;
  c.save();c.translate(w*.5f,h*.5f);c.scale(unit,unit);
  c.translate(centreX(layout),centreY(layout));
  light(reflection,phase,0,0);p.setColor(Color.WHITE);
  c.drawRoundRect(-r,-v,r,v,stacked?41:39,stacked?41:39,p);
  c.restore();
 }
 // One reusable alpha plane. No per-frame glyph paths, strings or bitmaps.
 void time(Signature face,Canvas c,int w,int h,int layout,int ink,Calendar now,boolean format24,float phase,boolean animate){
  int hr=now.get(Calendar.HOUR_OF_DAY),min=now.get(Calendar.MINUTE);
  int key=(format24?1440:0)+hr*60+min;
  int scale=face.frames==null?0:face.frames.size;
  int x=centreX(layout),y=centreY(layout);
  int width=layout==6?186:236,height=layout==6?254:94;
  if(mask==null||mask.getWidth()!=width){
   mask=Bitmap.createBitmap(width,height,Bitmap.Config.ALPHA_8);
   mask.setDensity(Bitmap.DENSITY_NONE);
   stencil=new Canvas(mask);reading=-1;
  }
  if(key!=reading||position!=layout||scale!=size){
   mask.eraseColor(Color.TRANSPARENT);
   stencil.save();stencil.translate(width*.5f-233-x,height*.5f-233-y);
   if(face.id<50)face.indicators(stencil,466,466,now,format24,-1);
   else face.overlay(stencil,466,466,layout,-1,false,now,format24);
   stencil.restore();
   reading=key;position=layout;size=scale;
  }
  float unit=Math.min(w,h)/466f;
  c.save();c.translate(w*.5f,h*.5f);c.scale(unit,unit);
  c.translate(x-width*.5f,y-height*.5f);
  if(animate&&face.lighting){
   palette(ink);light(shine,phase,width*.5f,height*.5f);p.setColor(-1);
  }else{p.setShader(null);p.setColor(ink);}
  c.drawBitmap(mask,0,0,p);c.restore();
 }
}
