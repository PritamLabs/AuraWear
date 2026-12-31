package in.aurawear.lab;

import android.animation.ValueAnimator;
import android.view.*;
import android.widget.FrameLayout;

/** A two-page horizontal strip inside the vertically scrolling Home tab. */
final class SummaryPager extends FrameLayout {
 final Main host;
 final Runnable selected;
 final int slop;
 int index;
 float startX,startY,position;
 boolean horizontal,vertical;
 ValueAnimator animator;
 SummaryPager(Main a,Runnable selected){
  super(a);host=a;this.selected=selected;slop=ViewConfiguration.get(a).getScaledTouchSlop();
  setClipChildren(true);setClipToOutline(true);setOutlineProvider(new ViewOutlineProvider(){
   public void getOutline(View v,android.graphics.Outline o){o.setRoundRect(0,0,v.getWidth(),v.getHeight(),a.dp(29));}
  });
 }
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){super.onLayout(changed,l,t,r,b);place(position);}
 void place(float p){
  position=p;
  for(int i=0;i<getChildCount();i++){
   View page=getChildAt(i);page.setTranslationX((i-p)*getWidth());
   page.setImportantForAccessibility(i==index?IMPORTANT_FOR_ACCESSIBILITY_AUTO:IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
  }
 }
 void page(int which){
  if(animator!=null)animator.cancel();
  index=which;selected.run();
  if(!host.motion()||position==index){place(index);return;}
  animator=ValueAnimator.ofFloat(position,index);animator.setDuration(235);
  animator.setInterpolator(new android.view.animation.PathInterpolator(.17f,.73f,.26f,1));
  animator.addUpdateListener(v->place((Float)v.getAnimatedValue()));animator.start();
 }
 @Override public boolean onInterceptTouchEvent(MotionEvent e){
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:
    if(animator!=null)animator.cancel();
    place(index);startX=e.getX();startY=e.getY();vertical=horizontal=false;
    getParent().requestDisallowInterceptTouchEvent(true);break;
   case MotionEvent.ACTION_POINTER_DOWN:vertical=true;break;
   case MotionEvent.ACTION_MOVE:
    if(!vertical&&!horizontal){
     float x=Math.abs(e.getX()-startX),y=Math.abs(e.getY()-startY);
     if(Math.max(x,y)>slop){
      horizontal=x>y*1.15f;vertical=!horizontal;
      if(vertical)getParent().requestDisallowInterceptTouchEvent(false);
     }
    }
    break;
   case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_UP:getParent().requestDisallowInterceptTouchEvent(false);break;
  }
  return horizontal;
 }
 @Override public boolean onTouchEvent(MotionEvent e){
  int kind=e.getActionMasked();float dx=e.getX()-startX;
  if(kind==MotionEvent.ACTION_MOVE&&!vertical){
   if(Math.abs(dx)>slop)horizontal=true;
   if(horizontal&&host.motion())place(Math.max(0,Math.min(1,index-dx/Math.max(1,getWidth()))));
  }
  if(kind==MotionEvent.ACTION_CANCEL||kind==MotionEvent.ACTION_UP){
   getParent().requestDisallowInterceptTouchEvent(false);
   boolean flip=kind==MotionEvent.ACTION_UP&&horizontal&&!vertical&&Math.abs(dx)>Math.max(slop*2,getWidth()*.14f);
   page(flip?(dx<0?1:0):index);
  }
  return true;
 }
 @Override protected void onDetachedFromWindow(){if(animator!=null)animator.cancel();place(index);super.onDetachedFromWindow();}
}
