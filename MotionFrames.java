package in.aurawear.lab;

import android.content.res.AssetManager;
import android.graphics.*;
import java.io.*;
import java.util.function.BooleanSupplier;

/** A decoded loop belongs to a single visible view, encoder or export job. */
final class MotionFrames {
 final MotionTheme theme;
 private final Paint sample=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG);
 private final Paint shade=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF dest=new RectF();
 private final Path circle=new Path();
 private volatile Bitmap[] frames;
 int crop,size;
 MotionFrames(MotionTheme theme){
  this.theme=theme;
  circle.addCircle(0,0,233,Path.Direction.CW);
  // Gradual falloff on the artwork keeps bright details away from the
  // native numerals without drawing any clock pixels into the background.
  shade.setShader(new LinearGradient(0,-112,0,112,
   new int[]{0,theme.shade<<24,theme.shade<<24,0},new float[]{0,.32f,.68f,1},Shader.TileMode.CLAMP));
 }
 boolean ready(){return frames!=null;}
 interface Source { InputStream open(String path)throws IOException; }
 void load(AssetManager assets,int sampleSize,BooleanSupplier cancel)throws IOException{
  load(assets::open,sampleSize,cancel);
 }
 void load(Source source,int sampleSize,BooleanSupplier cancel)throws IOException{
  BitmapFactory.Options options=new BitmapFactory.Options();
  options.inSampleSize=sampleSize;options.inScaled=false;
  Bitmap[] decoded=new Bitmap[A9504.FRAMES];
  for(int k=0;k<decoded.length;k++){
   if(cancel.getAsBoolean())return;
   try(InputStream in=source.open("motion/"+theme.folder+"/"+k+".webp")){
    Bitmap b=BitmapFactory.decodeStream(in,null,options);
    if(b==null||b.getWidth()!=466/sampleSize||b.getHeight()!=466/sampleSize)
     throw new IOException("Invalid frame in "+theme.name);
    decoded[k]=b;
   }
  }
  if(!cancel.getAsBoolean())frames=decoded;
 }
 void clear(){frames=null;}
 void draw(Canvas c,int w,int h,float phase,int layout){
  Bitmap[] loop=frames;
  if(loop==null)throw new IllegalStateException("Load motion artwork before rendering");
  c.save();c.translate(w*.5f,h*.5f);float k=Math.min(w,h)/466f;c.scale(k,k);c.clipPath(circle);
  float r=crop==0?233:crop==3?275:255;
  float y=crop==1?-22:crop==2?22:0;
  dest.set(-r,y-r,r,y+r);
  c.drawBitmap(loop[MotionTheme.frame(phase)],null,dest,sample);
  c.translate(0,layout%2==0?-112:110);
  c.drawRect(-233,-112,233,112,shade);
  c.restore();
 }
}
