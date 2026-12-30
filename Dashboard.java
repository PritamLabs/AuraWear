package in.aurawear.lab;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class Dashboard {
 final Main a;
 final SharedPreferences prefs;
 final LinearLayout home,grid,device;
 final TextView status,name,main,caption,sub,dots;
 final TextView[] values=new TextView[6],dates=new TextView[6];
 final String[] names={"Steps","Heart rate","SpO₂","Sleep","Stress","Active time"};
 final int[] tones={0xffff9b4e,0xffff706d,0xff68b6ff,0xffb598ff,0xff54dac5,0xffffc35c};
 final Ring ring;
 int slide;
 String activity;
 int dp(int n){return a.dp(n);}
 LinearLayout column(LinearLayout parent){
  LinearLayout b=new LinearLayout(a);b.setOrientation(1);parent.addView(b,-1,-2);return b;
 }
 TextView label(LinearLayout b,String text,int size,int color){
  TextView v=a.txt(b,text,size,color);v.setPadding(0,dp(2),0,dp(2));return v;
 }
 void weight(View v){v.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));}
 void inset(View v,int h,int y){v.setPadding(dp(h),dp(y),dp(h),dp(y));}
 TextView action(LinearLayout b,String text,Runnable on){
  TextView v=label(b,text,14,a.accent);v.setGravity(Gravity.CENTER);v.setMinHeight(dp(46));
  v.setTypeface(Typeface.DEFAULT_BOLD);v.setOnClickListener(x->on.run());return v;
 }
 Dashboard(Main host,LinearLayout sheet){
  a=host;prefs=a.getSharedPreferences("ui",0);
  home=new LinearLayout(a);home.setOrientation(1);sheet.addView(home,0,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout bar=a.horizontal(home);bar.setGravity(Gravity.CENTER_VERTICAL);inset(bar,2,8);
  LinearLayout head=column(bar);weight(head);
  name=label(head,"",22,a.paper);
  status=label(head,"",13,a.accent);
  head.setOnClickListener(v->device(true));
  TextView avatar=action(bar,"",()->profile());avatar.setLayoutParams(new LinearLayout.LayoutParams(dp(46),dp(46)));
  avatar.setBackground(a.panel(0xff573628,0xff211614,0x67ffb47f,28));
  avatar.setContentDescription("Edit profile");avatar.setTag("avatar");rename();
  LinearLayout hero=column(home);hero.setBackground(new Glow(0xffff8842,28,true));inset(hero,18,16);
  LinearLayout top=a.horizontal(hero);top.setGravity(Gravity.CENTER_VERTICAL);
  caption=label(top,"",13,0xffffc095);weight(caption);caption.setLetterSpacing(.12f);
  action(top,"Edit goal",a::chooseGoal);
  LinearLayout line=a.horizontal(hero);line.setGravity(Gravity.CENTER_VERTICAL);
  ring=new Ring();line.addView(ring,dp(90),dp(90));
  LinearLayout nums=column(line);weight(nums);nums.setPadding(dp(16),0,0,0);
  main=label(nums,"—",36,a.paper);main.setSingleLine();main.setAutoSizeTextTypeUniformWithConfiguration(16,36,1,2);
  sub=label(nums,"",14,0xffe2ccc0);
  line.setOnClickListener(v->details(slide==0?0:3));
  dots=action(hero,"",this::flip);dots.setContentDescription("Switch between steps and sleep");
  hero.setOnTouchListener(new View.OnTouchListener(){
   float x,y;
   public boolean onTouch(View v,MotionEvent e){
    if(e.getActionMasked()==0){x=e.getX();y=e.getY();v.getParent().requestDisallowInterceptTouchEvent(true);}
    if(e.getActionMasked()==2&&Math.abs(e.getY()-y)>dp(12)&&Math.abs(e.getY()-y)>Math.abs(e.getX()-x))v.getParent().requestDisallowInterceptTouchEvent(false);
    if(e.getActionMasked()==1&&Math.abs(e.getX()-x)>dp(36))flip();
    return true;
   }
  });
  line.setOnTouchListener((v,e)->{
   if(e.getActionMasked()==0){v.setTag(Float.valueOf(e.getX()));v.getParent().requestDisallowInterceptTouchEvent(true);}
   if(e.getActionMasked()==1){if(Math.abs(e.getX()-(Float)v.getTag())>dp(36))flip();else v.performClick();}
   return true;
  });
  LinearLayout shortcuts=a.horizontal(home);inset(shortcuts,0,12);
  String[] keys={"Device","Sync","Faces"};
  for(int i=0;i<3;i++){
   int k=i;TextView v=action(shortcuts,keys[i],()->{
    if(k==0)device(true);
    if(k==1){if(a.syncHealth.isEnabled()){a.syncHealth.performClick();a.select(1);}else device(true);}
    if(k==2)new FaceStore(a).open();
   });
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(52),1);if(i==1)lp.setMargins(dp(8),0,dp(8));v.setLayoutParams(lp);
   v.setTextColor(i==1?0xff271102:a.paper);
   v.setBackground(i==1?a.panel(0xffffc089,0xffff8545,0x55ffffff,19):a.panel(0xff352118,0xff191313,0x44ff9955,19));
  }
  LinearLayout heading=a.horizontal(home);heading.setGravity(Gravity.CENTER_VERTICAL);
  weight(label(heading,"Your dashboard",21,a.paper));action(heading,"Edit",this::edit);
  grid=column(home);tiles();
  LinearLayout banner=column(home);inset(banner,16,16);banner.setBackground(new Glow(0xff6f9fff,22,true));
  label(banner,"Watch face studio",21,a.paper);
  label(banner,"Create a dial with your photo and a native clock.",14,a.gray);
  action(banner,"Customise  ›",a.studio::open);
  device=sheet;
  device(false);
 }
 void rename(){
  String who=prefs.getString("nickname","").trim();
  name.setText(who.isEmpty()?"Aura Wear":"Hi, "+who);
  ((TextView)home.findViewWithTag("avatar")).setText(who.isEmpty()?"A":who.substring(0,who.offsetByCodePoints(0,1)).toUpperCase(Locale.ROOT));
 }
 void profile(){
  EditText edit=new EditText(a);edit.setHint("Display name");edit.setSingleLine();edit.setText(prefs.getString("nickname",""));
  edit.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(22)});
  new AlertDialog.Builder(a).setTitle("Your profile").setMessage("Shown on this phone").setView(edit)
    .setPositiveButton("Save",(d,i)->{prefs.edit().putString("nickname",edit.getText().toString().trim()).apply();rename();})
    .setNeutralButton("Step goal",(d,i)->a.chooseGoal()).setNegativeButton("Cancel",null).show();
 }
 void device(boolean open){
  home.setVisibility(open?View.GONE:View.VISIBLE);
  for(int i=1;i<device.getChildCount();i++)device.getChildAt(i).setVisibility(open?View.VISIBLE:View.GONE);
  a.pager.screens[0].scrollTo(0,0);
 }
 void edit(){
  boolean[] on=new boolean[6];for(int i=0;i<6;i++)on[i]=prefs.getBoolean("tile"+i,true);
  new AlertDialog.Builder(a).setTitle("Show on dashboard").setMultiChoiceItems(names,on,(d,i,b)->on[i]=b)
   .setPositiveButton("Save",(d,k)->{SharedPreferences.Editor e=prefs.edit();for(int i=0;i<6;i++)e.putBoolean("tile"+i,on[i]);e.apply();tiles();a.refreshHealth();})
   .setNegativeButton("Cancel",null).show();
 }
 void tiles(){
  grid.removeAllViews();LinearLayout row=null;int count=0;
  for(int k:new int[]{0,5,1,2,3,4}){
   if(!prefs.getBoolean("tile"+k,true))continue;
   if(count++%2==0)row=a.horizontal(grid);
   LinearLayout cell=column(row);inset(cell,14,15);cell.setBackground(new Glow(tones[k],23,false));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(count%2==0?dp(5):0,0,count%2==1?dp(5):0,dp(11));cell.setLayoutParams(lp);
   label(cell,names[k]+"  ›",14,tones[k]);
   TextView value=values[k]=label(cell,"—",26,a.paper);value.setSingleLine();value.setAutoSizeTextTypeUniformWithConfiguration(13,26,1,2);value.setHeight(dp(52));
   dates[k]=label(cell,"No record",12,a.gray);cell.setOnClickListener(v->details(k));
  }
  if(count==0)action(grid,"Choose metrics",this::edit);
 }
 void details(int i){
  int k=i==5?0:i;
  new AlertDialog.Builder(a).setTitle(names[i]).setMessage(a.figures[k].getText()+"\n"+a.readings[k].getText()+(k==0&&activity!=null?"\n"+activity:""))
   .setPositiveButton("Fitness",(d,j)->a.select(1)).setNeutralButton("Trends",(d,j)->a.showTrends()).setNegativeButton("Close",null).show();
 }
 void flip(){slide=1-slide;update();}
 void update(){
  TgSession s=a.session();
  String line=s!=null&&s.owner.compatible()?(s.syncing?"Syncing…":s.level>=0?s.level+"% battery":"Connected"):"Open device  ›";
  Main.changed(status,"Optimus 2 Pro   ·   "+line);
  int k=slide==0?0:3;
  Main.changed(caption,k==0?"TODAY  /  STEPS":"SLEEP  /  LATEST");
  Main.changed(dots,k==0?"━━  •     Sleep  ›":"‹  Steps     •  ━━");
  int goal=prefs.getInt("goal",0);
  String today=java.time.LocalDate.now().toString();
  boolean fresh=a.readings[k].getText().toString().contains(today);
  String value=a.figures[k].getText().toString();
  Main.changed(main,k==0&&!fresh?"—":value);
  Main.changed(sub,k==0?(goal==0?"Set step goal":"/ "+String.format(Locale.getDefault(),"%,d",goal)+" steps"):datesFor(k));
  int steps=0;try{steps=Integer.parseInt(value);}catch(Exception ignored){}
  ring.progress=k==0&&goal>0&&fresh?Math.min(1f,(float)steps/goal):0;ring.invalidate();
 }
 String datesFor(int k){
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\d{4}-\\d{2}-\\d{2}").matcher(a.readings[k].getText());
  return m.find()?m.group():"No record";
 }
 void reading(int k,String record,String value){
  if(k==0){
   activity=record;
   java.util.regex.Matcher m=java.util.regex.Pattern.compile("Active time (\\d+) min").matcher(record==null?"":record);
   if(values[5]!=null){Main.changed(values[5],m.find()?m.group(1)+" min":"—");Main.changed(dates[5],datesFor(0));}
  }
  if(values[k]!=null){Main.changed(values[k],value+("—".equals(value)?"":k==1?" bpm":""));Main.changed(dates[k],datesFor(k));}
 }
 class Ring extends View{
  float progress;
  Ring(){super(Dashboard.this.a);}
  protected void onDraw(Canvas c){
   float u=getWidth()/100f;c.scale(u,u);
   Paint p=new Paint(3);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   int color=tones[slide==0?0:3];p.setStrokeWidth(10);p.setColor(color&0xffffff|0x40000000);c.drawCircle(50,50,43,p);
   p.setColor(color);if(progress>0)c.drawArc(7,7,93,93,-90,progress*360,false,p);
   p.setStrokeWidth(3);
   if(slide==1){c.drawArc(29,29,71,71,0,270,false,p);c.drawArc(50,8,92,50,90,90,false,p);}
   else{c.save();c.rotate(-24,50,50);for(int i=0;i<2;i++){float x=40+21*i,y=34+12*i;c.drawRoundRect(x-6,y-7,x+6,y+10,6,6,p);c.drawLine(x-3,y+17,x+3,y+17,p);}c.restore();}
  }
 }
 class Glow extends Drawable{
  final int color,r;final boolean wide;
  Glow(int c,int radius,boolean w){color=c;r=dp(radius);wide=w;}
  public void draw(Canvas c){
   RectF b=new RectF(getBounds());b.inset(1,1);if(b.width()<1||b.height()<1)return;
   Paint p=new Paint(3);int hue=color&0xffffff;
   p.setShader(new LinearGradient(0,0,0,b.bottom,new int[]{wide?0xff2b1b16:0xff131315,0xff0c0b0d,hue|0x66000000},new float[]{0,.65f,1},Shader.TileMode.CLAMP));
   c.drawRoundRect(b,r,r,p);p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));p.setColor(hue|0x50000000);c.drawRoundRect(b,r,r,p);
   Path clip=new Path();clip.addRoundRect(b,r,r,Path.Direction.CW);c.save();c.clipPath(clip);
   for(int i=0;i<5;i++){p.setColor(hue|((40-i*6)<<24));c.drawCircle(b.right*.94f,b.bottom*1.3f,b.width()*(wide?.40f:.52f)+dp(i*6),p);}
   c.restore();
  }
  public void setAlpha(int alpha){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
}
