package in.aurawear.lab;
import android.graphics.*;
import java.io.IOException;
import java.util.function.BooleanSupplier;

/** Background-only tiles for one visible grid card. Never keep source
 * frames or a recorded clock. Each card owns at most 8 × 160² ARGB pixels. */
final class ThumbLoop {
 static final int SIDE=160,COUNT=8;
 private final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
 private final RectF dst=new RectF();
 private final Bitmap[] tiles;
 private ThumbLoop(Bitmap[] frames){tiles=frames;}
 int count(){return tiles.length;}
 static ThumbLoop build(int id,int layout,int colour,boolean ticks,boolean lighting,int crop,int size,
                        boolean animate,MotionFrames.Source input,BooleanSupplier cancel)throws IOException{
  if(cancel.getAsBoolean())return null;
  Signature art=new Signature(id);art.lighting=lighting;
  try{
   if(art.frames!=null){
    art.frames.crop=crop;art.frames.size=size;art.frames.load(input,2,cancel);
    if(cancel.getAsBoolean()||!art.frames.ready())return null;
   }
   Bitmap[] tiles=new Bitmap[animate?COUNT:1];
   for(int i=0;i<tiles.length;i++){
    if(cancel.getAsBoolean())return null;
    Bitmap b=Bitmap.createBitmap(SIDE,SIDE,Bitmap.Config.ARGB_8888);
    art.background(new Canvas(b),SIDE,SIDE,i/(float)tiles.length,layout,colour,ticks);
    b.prepareToDraw();tiles[i]=b;
   }
   return cancel.getAsBoolean()?null:new ThumbLoop(tiles);
  }finally{if(art.frames!=null)art.frames.clear();}
 }
 void draw(Canvas c,int w,int h,float phase){
  int d=Math.min(w,h);dst.set((w-d)*.5f,(h-d)*.5f,(w+d)*.5f,(h+d)*.5f);
  float pos=phase*tiles.length;int n=(int)pos;
  paint.setAlpha(255);c.drawBitmap(tiles[n%tiles.length],null,dst,paint);
  if(tiles.length>1){
   int opacity=Math.round(255*(pos-n));
   if(opacity>0){paint.setAlpha(opacity);c.drawBitmap(tiles[(n+1)%tiles.length],null,dst,paint);}
  }
 }
}
