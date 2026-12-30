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
  LayoutParams content=new LayoutParams(-1,-1);content.bottomMargin=a.dp(84);addView(deck,content);
  View glow=new View(a);
  glow.setBackground(a.panel(0x55613820,0x332f1f12,0,32));
  glow.setAlpha(.46f);
  LayoutParams light=new LayoutParams(-1,a.dp(76),Gravity.BOTTOM);light.setMargins(a.dp(12),0,a.dp(12),a.dp(6));addView(glow,light);
  for(int i=0;i<screens.length;i++){
   ScrollView sv=screens[i]=new ScrollView(a);
   if(i==0&&!a.getSharedPreferences("ui",0).getBoolean("amoled",false)){
    android.graphics.drawable.GradientDrawable sky=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xff381709,0xff140b07,0xff050505,0xff050505});
    sv.setBackground(sky);
   }
   sv.setVerticalScrollBarEnabled(false);sv.setOverScrollMode(OVER_SCROLL_NEVER);
   sv.setVisibility(i==0?VISIBLE:INVISIBLE);deck.addView(sv,-1,-1);
  }
  dock=new LinearLayout(a){
   @Override protected void dispatchDraw(Canvas c){
    float step=(getWidth()-2*host.dp(5))/(float)screens.length;
    float x=host.dp(5)+step*position;
    float stretch=host.dp(4)*(float)Math.abs(Math.sin(position*Math.PI));
    float inset=Math.max(host.dp(3),(step-host.dp(60))/2);
    bounds.set(x+inset-stretch,host.dp(5),x+step-inset+stretch,host.dp(63));
    c.drawRoundRect(bounds,host.dp(28),host.dp(28),lens);
    c.drawRoundRect(bounds,host.dp(28),host.dp(28),rim);
    super.dispatchDraw(c);
   }
  };
  dock.setPadding(a.dp(5),a.dp(5),a.dp(5),a.dp(5));
  dock.setBackground(a.panel(0xee252323,0xf0131314,0x39fff6ec,36));
  dock.setClickable(true);
  LayoutParams lp=new LayoutParams(-1,a.dp(68),Gravity.BOTTOM);
  lp.setMargins(a.dp(13),0,a.dp(13),a.dp(12));addView(dock,lp);
  lens.setShader(new LinearGradient(0,0,0,a.dp(65),0xed533221,0xc22d201b,Shader.TileMode.CLAMP));
  rim.setStyle(Paint.Style.STROKE);rim.setStrokeWidth(a.dp(1));
  rim.setShader(new LinearGradient(0,0,0,a.dp(65),0x50ffffff,0x12ffd6b5,Shader.TileMode.CLAMP));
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
  super.onDetachedFromWindow();
 }
}
