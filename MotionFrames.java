package in.aurawear.lab;

import android.content.res.AssetManager;
import android.graphics.*;
import java.io.*;
import java.util.function.BooleanSupplier;

/** Owns one visible gesture. No media player, decoder or file access during drawing. */
final class MotionFrames {
 final MotionTheme theme;
 final WatchArt art;
 private final Paint sample=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG);
 private final Paint shade=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF dest=new RectF();
 private final Path circle=new Path();
 private static final Bitmap[] DRAWN=new Bitmap[0];
 private volatile Bitmap[] frames;
 int crop,size;
 MotionFrames(MotionTheme theme){
  this.theme=theme;art=new WatchArt(theme);
  if(theme.procedural())frames=DRAWN;
  circle.addCircle(0,0,233,Path.Direction.CW);
  shade.setShader(new LinearGradient(0,-133,0,101,
   new int[]{0x79060811,theme.shade<<24|0x070712,theme.shade<<24|0x090915,0},new float[]{0,.38f,.64f,1},Shader.TileMode.CLAMP));
 }
 boolean ready(){return frames!=null;}
 interface Source { InputStream open(String path)throws IOException; }
 void load(AssetManager assets,int sampleSize,BooleanSupplier cancel)throws IOException{
  load(assets::open,sampleSize,cancel);
 }
 void load(Source source,int sampleSize,BooleanSupplier cancel)throws IOException{
  if(theme.procedural())return;
  BitmapFactory.Options options=new BitmapFactory.Options();
  options.inSampleSize=sampleSize;options.inScaled=false;
  Bitmap[] decoded=new Bitmap[sampleSize==1?10:5];
  for(int k=0;k<decoded.length;k++){
   if(cancel.getAsBoolean())return;
   int index=Math.round(k*9f/(decoded.length-1));
   try(InputStream in=source.open("motion/"+theme.folder+"/"+index+".webp")){
    Bitmap b=BitmapFactory.decodeStream(in,null,options);
    if(b==null||b.getWidth()!=466/sampleSize||b.getHeight()!=466/sampleSize)
     throw new IOException("Invalid frame in "+theme.name);
    decoded[k]=b;
   }
  }
  if(!cancel.getAsBoolean())frames=decoded;
 }
 void clear(){if(!theme.procedural())frames=null;}
 void preparePreview(){
  Bitmap[] loop=frames;
  if(loop!=null)for(Bitmap picture:loop)picture.prepareToDraw();
 }
 void draw(Canvas c,int w,int h,float phase,int layout){draw(c,w,h,phase,layout,theme.ink);}
 void draw(Canvas c,int w,int h,float phase,int layout,int tint){
  Bitmap[] loop=frames;
  if(loop==null)throw new IllegalStateException("Load motion artwork before rendering");
  c.save();c.translate(w*.5f,h*.5f);float k=Math.min(w,h)/466f;c.scale(k,k);c.clipPath(circle);
  boolean upper=layout%2==0;
  float r=crop==0?233:crop==3?275:255;
  float y=crop==1?-22:crop==2?22:0;
  float x=0;
  if(crop==0){
   x=theme.shiftX(layout);y=theme.shiftY(layout,size);
   r+=Math.max(Math.abs(x),Math.abs(y));
  }
  dest.set(x-r,y-r,x+r,y+r);
  c.save();
  if(loop.length==0){
   c.translate(x,y);c.scale(r/233,r/233);
   art.scene(c,phase);
  }else{
   float pos=MotionTheme.sample(phase,loop.length);
   int i=(int)pos,alpha=Math.round(255*(pos-i));
   sample.setAlpha(255);c.drawBitmap(loop[i],null,dest,sample);
   if(alpha>0&&i+1<loop.length){
    sample.setAlpha(alpha);c.drawBitmap(loop[i+1],null,dest,sample);sample.setAlpha(255);
   }
   c.translate(x,y);c.scale(r/233,r/233);
   art.detail(c,phase);
  }
  c.restore();
  c.save();c.translate(0,upper?-112:110);if(!upper)c.scale(1,-1);
  c.drawRect(-233,-133,233,101,shade);c.restore();
  art.rim(c,phase,layout,tint);
  c.restore();
 }
}
