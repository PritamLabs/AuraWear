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
   glass.setRenderEffect(RenderEffect.createBlurEffect(a.dp(9),a.dp(9),Shader.TileMode.CLAMP));
  }
  for(int i=0;i<screens.length;i++){
   ScrollView sv=screens[i]=new ScrollView(a);
   sv.setPadding(0,0,0,a.dp(84));sv.setClipToPadding(false);sv.setVerticalScrollBarEnabled(false);sv.setOverScrollMode(OVER_SCROLL_NEVER);
   sv.setVisibility(i==0?VISIBLE:INVISIBLE);deck.addView(sv,-1,-1);
  }
  dock=new LinearLayout(a){
   @Override protected void dispatchDraw(Canvas c){
    float step=(getWidth()-2*getPaddingLeft())/(float)screens.length;
    float center=getPaddingLeft()+step*(position+.5f);
    float half=step*.54f+host.dp(4)*(float)Math.abs(Math.sin(position*Math.PI));
    float edge=host.dp(4);
    bounds.set(Math.max(edge,center-half),edge,Math.min(getWidth()-edge,center+half),getHeight()-edge);
    c.drawRoundRect(bounds,host.dp(23),host.dp(23),lens);
    c.drawRoundRect(bounds,host.dp(23),host.dp(23),rim);
    super.dispatchDraw(c);
   }
  };
  dock.setPadding(a.dp(6),a.dp(3),a.dp(6),a.dp(3));
  android.graphics.drawable.GradientDrawable shell=new android.graphics.drawable.GradientDrawable(
   android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xf22d243e,0xed211a31,0xf0181324,0xf21b1529});
  shell.setCornerRadius(a.dp(27));shell.setStroke(a.dp(1),Violet.LINE);
  dock.setBackground(shell);dock.setClickable(true);
  LayoutParams lp=new LayoutParams(-1,a.dp(54),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
  lp.bottomMargin=a.dp(16);addView(dock,lp);
  lens.setShader(new LinearGradient(0,0,0,a.dp(54),new int[]{0x808d62d7,0x678d61d6,0x568564bd,0x558557bf},null,Shader.TileMode.CLAMP));
  rim.setStyle(Paint.Style.STROKE);rim.setStrokeWidth(a.dp(1));
  rim.setShader(new LinearGradient(0,0,0,a.dp(54),0x75dcc4ff,0x24dcc4ff,Shader.TileMode.CLAMP));
 }
 @Override protected void onMeasure(int w,int h){
  int width=MeasureSpec.getSize(w);
  LayoutParams lp=(LayoutParams)dock.getLayoutParams();
  lp.width=Math.min(width,Math.min(host.dp(440),Math.max(host.dp(252),Math.round(width*.91f))));
  super.onMeasure(w,h);
 }
 // Record the page once. Blur only a narrow strip beneath the dock.
 final RenderNode page=new RenderNode("Aura page"),glass=new RenderNode("Aura dock");
 final Path pill=new Path();
 @Override protected boolean drawChild(Canvas c,View child,long time){
  if(child!=deck||!host.motion()||!c.isHardwareAccelerated()||!isHardwareAccelerated()||dock==null||
     dock.getWidth()==0||getWidth()==0||getHeight()==0 )return super.drawChild(c,child,time);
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
