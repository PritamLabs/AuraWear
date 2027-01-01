package in.aurawear.lab;
import android.graphics.*;

/** Reused by the installation worker and Android render tests. */
final class MotionCanvas implements AutoCloseable {
 final Bitmap frame=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
 private final Canvas direct=new Canvas(frame);
 private final Paint filter=new Paint(Paint.FILTER_BITMAP_FLAG);
 private final int[] pixels=new int[466*466];
 private Bitmap high;
 private Canvas draw;
 int[] render(Signature sig,int k,int layout,int ink,boolean ticks){
  return render(sig,k,layout,ink,ticks,false);
 }
 int[] render(Signature sig,int k,int layout,int ink,boolean ticks,boolean classic){
  return render(sig,k,layout,ink,ticks,classic,A9504.Timing.ORIGINAL);
 }
 int[] render(Signature sig,int k,int layout,int ink,boolean ticks,boolean classic,A9504.Timing timing){
  if(k<0||k>=timing.count)throw new IllegalArgumentException("Invalid animation step");
  if(sig.frames!=null){
   // The image is already at panel resolution. Avoid a 932px copy and two resizes.
   frame.eraseColor(Color.BLACK);
   sig.background(direct,466,466,k/(float)timing.count,layout,ink,ticks,classic);
  }else{
   if(high==null){
    high=Bitmap.createBitmap(932,932,Bitmap.Config.ARGB_8888);
    draw=new Canvas(high);
   }
   high.eraseColor(Color.BLACK);
   sig.background(draw,932,932,k/(float)timing.count,layout,ink,ticks,classic);
   direct.save();direct.scale(.5f,.5f);direct.drawBitmap(high,0,0,filter);direct.restore();
  }
  frame.getPixels(pixels,0,466,0,0,466,466);
  return pixels;
 }
 public void close(){frame.recycle();if(high!=null)high.recycle();}
}
