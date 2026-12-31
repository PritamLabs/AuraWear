package in.aurawear.lab;
import android.graphics.*;

/** Reused by the installation worker and Android render tests. */
final class MotionCanvas implements AutoCloseable {
 private final Bitmap high=Bitmap.createBitmap(932,932,Bitmap.Config.ARGB_8888);
 final Bitmap frame=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
 private final Canvas draw=new Canvas(high),down=new Canvas(frame);
 private final Paint filter=new Paint(Paint.FILTER_BITMAP_FLAG);
 private final int[] pixels=new int[466*466];
 MotionCanvas(){down.scale(.5f,.5f);}
 int[] render(Signature sig,int k,int layout,int ink,boolean ticks){
  high.eraseColor(Color.BLACK);
  sig.background(draw,932,932,k/(float)A9504.FRAMES,layout,ink,ticks);
  down.drawBitmap(high,0,0,filter);
  frame.getPixels(pixels,0,466,0,0,466,466);
  return pixels;
 }
 public void close(){frame.recycle();high.recycle();}
}
