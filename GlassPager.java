package in.aurawear.lab;
import android.animation.*;
import android.graphics.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

final class GlassPager extends FrameLayout {
 final Main host;
 final FrameLayout deck;
 final ScrollView[] screens;
 final LinearLayout dock;
 final int slop;
 final Paint lens=new Paint(Paint.ANTI_ALIAS_FLAG),rim=new Paint(Paint.ANTI_ALIAS_FLAG);
 final RectF bounds=new RectF();
 ValueAnimator motion;
 float position,downX,downY;
 int axis;
 boolean multi;
 GlassPager(Main a){
  super(a);host=a;slop=ViewConfiguration.get(a).getScaledTouchSlop();
  screens=new ScrollView[a.tabs.length];deck=new FrameLayout(a);
  addView(deck,new LayoutParams(-1,-1));
  if(android.os.Build.VERSION.SDK_INT>=31){
   glass.setRenderEffect(RenderEffect.createBlurEffect(a.dp(12),a.dp(12),Shader.TileMode.CLAMP));
  }
  for(int i=0;i<screens.length;i++){
   ScrollView sv=screens[i]=new ScrollView(a);
   if(i==0&&!a.getSharedPreferences("ui",0).getBoolean("amoled",false)){
    android.graphics.drawable.GradientDrawable sky=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xff241a36,0xff15121e,0xff100f16,0xff100f16});
    sv.setBackground(sky);
   }
   sv.setPadding(0,0,0,a.dp(74));sv.setClipToPadding(false);sv.setVerticalScrollBarEnabled(false);sv.setOverScrollMode(OVER_SCROLL_NEVER);
   sv.setVisibility(i==0?VISIBLE:INVISIBLE);deck.addView(sv,-1,-1);
  }
  dock=new LinearLayout(a){
   @Override protected void dispatchDraw(Canvas c){
    float step=(getWidth()-2*host.dp(5))/(float)screens.length;
    float x=host.dp(5)+step*position;
    float stretch=host.dp(4)*(float)Math.abs(Math.sin(position*Math.PI));
    float inset=Math.max(host.dp(3),(step-host.dp(56))/2);
    bounds.set(x+inset-stretch,host.dp(5),x+step-inset+stretch,host.dp(53));
    c.drawRoundRect(bounds,host.dp(28),host.dp(28),lens);
    c.drawRoundRect(bounds,host.dp(28),host.dp(28),rim);
    super.dispatchDraw(c);
   }
  };
  dock.setPadding(a.dp(5),a.dp(5),a.dp(5),a.dp(5));
  dock.setBackground(a.panel(0xb63c3450,0xde181522,0x50f0e5ff,29));
  dock.setClickable(true);
  LayoutParams lp=new LayoutParams(-1,a.dp(58),Gravity.BOTTOM);
  lp.setMargins(a.dp(23),0,a.dp(23),a.dp(9));addView(dock,lp);
  lens.setShader(new LinearGradient(0,0,0,a.dp(54),0xc58d66c9,0x833e276b,Shader.TileMode.CLAMP));
  rim.setStyle(Paint.Style.STROKE);rim.setStrokeWidth(a.dp(1));
  rim.setShader(new LinearGradient(0,0,0,a.dp(54),0x50ffffff,0x28e2ceff,Shader.TileMode.CLAMP));
 }
 // Record the page once. Blur only a narrow strip beneath the dock.
 final RenderNode page=new RenderNode("Aura page"),glass=new RenderNode("Aura dock");
 final Path pill=new Path();
 @Override protected boolean drawChild(Canvas c,View child,long time){
  if(child!=deck||!c.isHardwareAccelerated()||!isHardwareAccelerated()||dock==null||
     dock.getWidth()==0||getWidth()==0||getHeight()==0||!host.motion())return super.drawChild(c,child,time);
  page.setPosition(0,0,getWidth(),getHeight());
  RecordingCanvas frame=page.beginRecording();
  boolean more;
  try{more=super.drawChild(frame,child,time);}finally{page.endRecording();}
  c.drawRenderNode(page);
  int top=Math.max(0,dock.getTop()-host.dp(24));
  glass.setPosition(0,top,getWidth(),getHeight());
  RecordingCanvas crop=glass.beginRecording();
  try{crop.translate(0,-top);crop.drawRenderNode(page);}finally{glass.endRecording();}
  pill.reset();pill.addRoundRect(dock.getLeft(),dock.getTop(),dock.getRight(),dock.getBottom(),
   dock.getHeight()/2f,dock.getHeight()/2f,Path.Direction.CW);
  c.save();c.clipPath(pill);c.drawRenderNode(glass);c.restore();
  return more;
 }
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
  super.onLayout(changed,l,t,r,b);
  move(position);
 }
 void move(float p){
  position=p;
  for(int i=0;i<screens.length;i++){
   ScrollView v=screens[i];float delta=i-p;
   v.setVisibility(Math.abs(delta)<1?VISIBLE:INVISIBLE);
   if(v.getVisibility()==VISIBLE){v.setTranslationX(delta*getWidth());v.setAlpha(host.motion()?1f-.32f*Math.abs(delta):1f);}
   v.setImportantForAccessibility(i==host.tab?IMPORTANT_FOR_ACCESSIBILITY_AUTO:IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
  }
  dock.invalidate();
 }
 void settle(int target){
  if(motion!=null)motion.cancel();
  if(getWidth()==0||position==target||!host.motion()){move(target);return;}
  motion=ValueAnimator.ofFloat(position,target);
  motion.setDuration(Math.abs(position-target)>1?300:230);
  motion.setInterpolator(new PathInterpolator(.22f,.75f,.22f,1));
  motion.addUpdateListener(v->move((Float)v.getAnimatedValue()));motion.start();
 }
 @Override public boolean onInterceptTouchEvent(MotionEvent e){
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:
    axis=0;multi=false;downX=e.getX();downY=e.getY();
    if(motion!=null&&motion.isRunning()){motion.cancel();move(host.tab);}
    break;
   case MotionEvent.ACTION_POINTER_DOWN:multi=true;break;
   case MotionEvent.ACTION_MOVE:
    if(axis==0&&!multi)axis=Swipe.axis(e.getX()-downX,e.getY()-downY,slop);
    if(axis==1&&!multi){drag(e);return true;}
  }
  return false;
 }
 void drag(MotionEvent e){move(Swipe.progress(host.tab,screens.length,e.getX()-downX,getWidth()));}
 @Override public boolean onTouchEvent(MotionEvent e){
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_POINTER_DOWN:multi=true;break;
   case MotionEvent.ACTION_MOVE:
    if(axis==0)axis=Swipe.axis(e.getX()-downX,e.getY()-downY,slop);
    if(axis==1&&!multi)drag(e);break;
   case MotionEvent.ACTION_UP:
    if(axis==1&&!multi){
     drag(e);
     host.select(Swipe.destination(host.tab,position,e.getEventTime()-e.getDownTime()));
    }else settle(host.tab);
    axis=0;break;
   case MotionEvent.ACTION_CANCEL:axis=0;settle(host.tab);break;
  }
  return true;
 }
 @Override protected void onDetachedFromWindow(){
  if(motion!=null)motion.cancel();
  page.discardDisplayList();glass.discardDisplayList();super.onDetachedFromWindow();
 }
}
