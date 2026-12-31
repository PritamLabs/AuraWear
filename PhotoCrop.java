package in.aurawear.lab;
import android.graphics.*;
import android.view.*;

/** Use exactly the same transform for display and for the watch raster. */
final class PhotoCrop extends View {
 final Bitmap source;
 final CropTransform t;
 final Paint image=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 final Paint guide=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path circle=new Path();
 float px,py,span;
 int count;
 PhotoCrop(Main a,Bitmap b,CropTransform transform){
  super(a);source=b;t=transform;
  setContentDescription("Round crop. Drag to frame, pinch to zoom, double tap to reset.");
  circle.addCircle(0,0,233,Path.Direction.CW);
 }
 float unit(){return Math.max(1,Math.min(getWidth(),getHeight()))/466f;}
 void paint(Canvas c){
  c.save();c.translate(t.x,t.y);c.rotate(90*t.turns);c.scale(t.scale(),t.scale());
  c.drawBitmap(source,new Rect(0,0,t.width,t.height),new RectF(-t.width*.5f,-t.height*.5f,t.width*.5f,t.height*.5f),image);
  c.restore();
 }
 Bitmap render(){
  Bitmap out=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(out);c.drawColor(Color.BLACK);c.translate(233,233);paint(c);return out;
 }
 protected void onDraw(Canvas c){
  c.save();c.translate(getWidth()*.5f,getHeight()*.5f);c.scale(unit(),unit());
  paint(c);c.save();c.clipOutPath(circle);c.drawColor(0x92000000);c.restore();
  guide.setStyle(Paint.Style.STROKE);guide.setColor(0xbbffffff);guide.setStrokeWidth(1.2f);
  c.save();c.clipPath(circle);
  for(int s:new int[]{-1,1}){
   float n=s*233/3f;c.drawLine(n,-233,n,233,guide);c.drawLine(-233,n,233,n,guide);
  }
  c.restore();guide.setColor(Color.WHITE);guide.setStrokeWidth(3);
  c.drawCircle(0,0,231,guide);
  for(int x:new int[]{-1,1})for(int y:new int[]{-1,1}){
   c.drawLine(x*231,y*231,x*214,y*231,guide);c.drawLine(x*231,y*231,x*231,y*214,guide);
  }
  c.restore();
 }
 long lastTap;
 float downX,downY;
 boolean dragging;
 public boolean performClick(){super.performClick();return true;}
 public boolean onTouchEvent(MotionEvent e){
  int n=e.getPointerCount(),action=e.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();dragging=false;}
  if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_UP){
   count=0;
   if(action==MotionEvent.ACTION_UP&&!dragging){
    if(lastTap>0&&e.getEventTime()-lastTap<ViewConfiguration.getDoubleTapTimeout()){t.reset();invalidate();lastTap=0;}
    else lastTap=e.getEventTime();
    performClick();
   }else lastTap=0;
   return true;
  }
  if(n>1||Math.hypot(e.getX()-downX,e.getY()-downY)>12)dragging=true;
  float x=e.getX(),y=e.getY(),distance=0;
  if(n>1){
   distance=(float)Math.hypot(x-e.getX(1),y-e.getY(1));
   x=(x+e.getX(1))/2;y=(y+e.getY(1))/2;
  }
  x=(x-getWidth()/2f)/unit();y=(y-getHeight()/2f)/unit();
  if(count==n&&action==MotionEvent.ACTION_MOVE){
   t.pinch(n==2&&span>5?distance/span:1,px,py,x-px,y-py);invalidate();
  }
  px=x;py=y;span=distance;count=n;return true;
 }
}
