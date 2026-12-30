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
 TextView syncTitle,syncNote;
 ImageView syncIcon;
 LinearLayout syncButton;
 final String[] syncOptions={"Daily sync","Activity","Heart rate","SpO₂","Sleep","Stress"};
 final TextView status,name,main,caption,sub,dots;
 final TextView[] values=new TextView[6],dates=new TextView[6];
 final String[] names={"Steps","Heart rate","SpO₂","Sleep","Stress","Active time"};
 final int[] tones={0xffcfafff,0xffff706d,0xff68b6ff,0xffb598ff,0xff54dac5,0xffb8e994};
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
  head.setContentDescription("Device");head.setMinimumHeight(dp(52));
  head.setOnClickListener(v->device(true));
  TextView avatar=action(bar,"",()->profile());avatar.setLayoutParams(new LinearLayout.LayoutParams(dp(46),dp(46)));
  avatar.setBackground(a.panel(0xff624690,0xff271e40,0x67e0cdff,28));
  avatar.setContentDescription("Edit profile");avatar.setTag("avatar");rename();
  LinearLayout hero=column(home);hero.setBackground(a.panel(0xff403056,0xff231b36,0x295d4c82,28));inset(hero,18,10);
  LinearLayout top=a.horizontal(hero);top.setGravity(Gravity.CENTER_VERTICAL);
  caption=label(top,"",13,a.accent);weight(caption);caption.setLetterSpacing(.12f);
  action(top,"Edit goal",a::chooseGoal);
  LinearLayout line=a.horizontal(hero);line.setGravity(Gravity.CENTER_VERTICAL);
  ring=new Ring();line.addView(ring,dp(90),dp(90));
  LinearLayout nums=column(line);weight(nums);nums.setPadding(dp(16),0,0,0);
  main=label(nums,"—",36,a.paper);main.setSingleLine();main.setAutoSizeTextTypeUniformWithConfiguration(16,36,1,2);
  sub=label(nums,"",14,a.gray);
  line.setOnClickListener(v->details(slide==0?0:3));
  dots=action(hero,"",this::flip);dots.setContentDescription("Switch between steps and sleep");
  line.setOnTouchListener(new View.OnTouchListener(){
   float x,y;boolean vertical;
   public boolean onTouch(View v,MotionEvent e){
    float dx=e.getX()-x,dy=e.getY()-y;
    if(e.getActionMasked()==0){x=e.getX();y=e.getY();vertical=false;v.getParent().requestDisallowInterceptTouchEvent(true);}
    if(e.getActionMasked()==2&&Math.abs(dy)>dp(10)&&Math.abs(dy)>Math.abs(dx)){vertical=true;v.getParent().requestDisallowInterceptTouchEvent(false);}
    if(e.getActionMasked()==1&&!vertical){if(Math.abs(dx)>dp(36))flip();else v.performClick();}
    return true;
   }
  });
  controls(home);
  LinearLayout heading=a.horizontal(home);heading.setGravity(Gravity.CENTER_VERTICAL);
  weight(label(heading,"Your dashboard",21,a.paper));action(heading,"Edit",this::edit);
  grid=column(home);tiles();
  device=sheet;
  LinearLayout title=(LinearLayout)device.getChildAt(1);
  title.getChildAt(0).setContentDescription("Back to home");
  headerTool(title,R.drawable.refresh,"Sync options",this::syncPicker);
  headerTool(title,R.drawable.faces,"Faces",()->new FaceStore(a).open());
  device(false);
 }
 ImageView icon(LinearLayout parent,int image,int size,int pad){
  ImageView v=new ImageView(a);v.setImageResource(image);v.setColorFilter(a.accent);
  v.setPadding(dp(pad),dp(pad),dp(pad),dp(pad));parent.addView(v,dp(size),dp(size));
  return v;
 }
 void headerTool(LinearLayout header,int image,String title,Runnable tap){
  ImageView tool=icon(header,image,48,12);
  header.removeView(tool);header.addView(tool,header.getChildCount()-1);
  tool.setContentDescription(title);tool.setTooltipText(title);tool.setOnClickListener(v->tap.run());
  tool.setBackground(a.shape(0x0fffffff,24));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(48),dp(48));lp.rightMargin=dp(6);tool.setLayoutParams(lp);
 }
 void controls(LinearLayout parent){
  LinearLayout panel=column(parent);panel.setBackground(a.panel(0xff201d2b,0xff15151c,0x24cfafff,22));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
  lp.setMargins(0,dp(12),0,dp(4));panel.setLayoutParams(lp);inset(panel,12,4);
  LinearLayout row=a.horizontal(panel);row.setGravity(Gravity.CENTER_VERTICAL);
  syncButton=a.horizontal(row);weight(syncButton);syncButton.setGravity(Gravity.CENTER_VERTICAL);
  syncButton.setMinimumHeight(dp(64));syncButton.setOnClickListener(v->runSync(syncChoice()));
  syncIcon=icon(syncButton,R.drawable.refresh,40,8);syncIcon.setBackground(a.shape(0x1cc3a3ff,20));
  LinearLayout desc=column(syncButton);weight(desc);desc.setPadding(dp(10),0,dp(3),0);
  syncTitle=label(desc,"Sync now",16,a.paper);syncTitle.setTypeface(Typeface.DEFAULT_BOLD);
  syncNote=label(desc,"",13,a.gray);syncNote.setMaxLines(2);syncNote.setEllipsize(android.text.TextUtils.TruncateAt.END);
  ImageView tune=icon(row,R.drawable.settings,48,13);
  tune.setContentDescription("Sync options");tune.setTooltipText("Sync options");tune.setOnClickListener(v->syncPicker());
  View line=new View(a);line.setBackgroundColor(0x35ffffff);row.addView(line,dp(1),dp(32));
  LinearLayout faces=column(row);faces.setGravity(Gravity.CENTER);
  // This is a horizontal row. Reserve width for the weighted sync control.
  faces.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));faces.setMinimumWidth(dp(72));
  faces.setContentDescription("Faces");faces.setOnClickListener(v->new FaceStore(a).open());inset(faces,3,5);
  icon(faces,R.drawable.faces,28,2);label(faces,"Faces",13,a.paper).setGravity(Gravity.CENTER);
 }
 int syncChoice(){
  int k=prefs.getInt("syncChoice",0);return k>=0&&k<syncOptions.length?k:0;
 }
 void runSync(int choice){
  TgSession s=a.session();
  if(s==null||!s.owner.compatible()){device(true);a.studio.note("Connect your watch to sync");return;}
  if(!s.available()||s.locating){
   if(s.syncing)syncPicker();else a.studio.note("Finish the current watch task first");
   return;
  }
  s.editing();if(choice==0)s.sync();else s.one(choice-1);a.refreshHealth();
 }
 void syncPicker(){
  TgSession s=a.session();
  boolean connected=s!=null&&s.owner.compatible();
  int missing=connected&&!s.syncing&&!s.single?s.missing:0;
  Dialog dialog=new Dialog(a,android.R.style.Theme_Material_Dialog_NoActionBar);
  LinearLayout panel=new LinearLayout(a);panel.setOrientation(1);inset(panel,22,14);
  panel.setBackground(a.panel(0xff252132,0xff131219,0x28dfccff,28));
  LinearLayout title=a.horizontal(panel);title.setGravity(Gravity.CENTER_VERTICAL);
  weight(label(title,"Sync options",23,a.paper));action(title,"Done",dialog::dismiss);
  label(panel,connected?s.syncStatus:"Connect your watch to read saved data.",14,a.gray);
  if(missing!=0){
   label(panel,"Missing  ·  "+s.missingNames(),14,0xffffcb98);
   a.button(panel,"Retry missing",()->{
    if(s!=a.session()||!s.available()||s.locating||s.missing!=missing){a.studio.note("Sync changed. Open options again.");return;}
    dialog.dismiss();s.editing();s.sync(false,missing);a.refreshHealth();
   });
  }
  label(panel,"Choose what the Home shortcut reads",14,a.accent);
  int[] pick={syncChoice()};TextView[] choices=new TextView[syncOptions.length];
  Runnable refresh=()->{
   for(int k=0;k<choices.length;k++){
    TextView item=choices[k];boolean on=k==pick[0];item.setSelected(on);
    item.setBackground(a.shape(on?0xff493761:0x0bffffff,15));item.setTextColor(on?a.paper:a.gray);
    item.setText((on?"✓  ":"")+syncOptions[k]);
   }
  };
  for(int i=0;i<syncOptions.length;i++){
   int k=i;TextView item=choices[i]=action(panel,syncOptions[i],()->{
    pick[0]=k;prefs.edit().putInt("syncChoice",k).apply();refresh.run();update();
   });
   item.setContentDescription(syncOptions[i]);item.setGravity(Gravity.CENTER_VERTICAL);inset(item,14,6);
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(4);item.setLayoutParams(p);
  }
  refresh.run();label(panel,"Daily sync includes activity, heart rate, SpO₂ and stress. Sleep is a separate reading.",13,a.gray);
  Button start=a.button(panel,connected?"Sync now":"Open device",()->{dialog.dismiss();runSync(pick[0]);});
  if(connected&&s.syncing){start.setText("Sync in progress");start.setEnabled(false);}
  ScrollView scroll=new ScrollView(a);scroll.addView(panel);dialog.setContentView(scroll);
  Window window=dialog.getWindow();window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));window.setGravity(Gravity.BOTTOM);
  dialog.show();window.setLayout(-1,-2);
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
   LinearLayout cell=column(row);inset(cell,14,15);cell.setBackground(a.shape(a.dusk,21));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(count%2==0?dp(5):0,0,count%2==1?dp(5):0,dp(11));cell.setLayoutParams(lp);
   LinearLayout top=a.horizontal(cell);
   weight(label(top,names[k],14,tones[k]));
   ImageView glyph=new ImageView(a);glyph.setImageResource(k==3?R.drawable.watch:k==0||k==5?R.drawable.fitness:R.drawable.forward);
   glyph.setColorFilter(tones[k]);top.addView(glyph,dp(17),dp(17));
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
  boolean connected=s!=null&&s.owner.compatible(),busy=connected&&s.syncing;
  String line=connected?(s.level>=0?s.level+"% battery":"Connected"):"Set up watch";
  Main.changed(status,"Optimus 2 Pro  ·  "+line+"  ›");
  int choice=syncChoice();
  Main.changed(syncTitle,busy?"Syncing…":choice==0?"Sync now":choice==3?"Sync SpO₂":"Sync "+syncOptions[choice].toLowerCase(Locale.ROOT));
  String detail=!connected?"Connect watch":busy?s.syncStatus:s.readState==0?"Ready":
   s.readState==2?"Updated  ·  "+s.syncStatus.substring(s.syncStatus.lastIndexOf(" ")+1):
   !s.single&&s.missing!=0?Integer.bitCount(s.missing)+" missing  ·  Tap options":"No data received";
  Main.changed(syncNote,detail);syncButton.setContentDescription(syncTitle.getText()+" · "+detail);
  syncNote.setTextColor(connected&&!busy&&s.readState==3?0xffffcb98:a.gray);
  if(busy&&a.motion()&&syncIcon.getAnimation()==null){
   android.view.animation.RotateAnimation spin=new android.view.animation.RotateAnimation(0,360,1,.5f,1,.5f);
   spin.setRepeatCount(-1);spin.setDuration(1250);spin.setInterpolator(new android.view.animation.LinearInterpolator());syncIcon.startAnimation(spin);
  }else if(!busy||!a.motion())syncIcon.clearAnimation();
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
}
