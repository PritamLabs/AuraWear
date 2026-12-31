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
 final TextView[] values=new TextView[7],dates=new TextView[7];
 final String[] names={"Steps","Heart rate","SpO₂","Sleep","Stress","Active time","Calories"};
 final int[] tones={0xffff982f,0xffff5742,0xff4699ff,0xff9a62ff,0xff9686ff,0xffffac67,0xffff682e};
 final Ring ring;
 final TextView[] stats=new TextView[3];
 final String[] totals={"—","—","—"};
 final int honey=0xffffac65;
 final float density(){return a.getResources().getDisplayMetrics().density;}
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
  TextView v=label(b,text,14,honey);v.setGravity(Gravity.CENTER);v.setMinHeight(dp(46));
  v.setTypeface(Typeface.DEFAULT_BOLD);v.setOnClickListener(x->on.run());return v;
 }
 Dashboard(Main host,LinearLayout sheet){
  a=host;prefs=a.getSharedPreferences("ui",0);
  home=new LinearLayout(a);home.setOrientation(1);sheet.addView(home,0,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout bar=a.horizontal(home);bar.setGravity(Gravity.CENTER_VERTICAL);inset(bar,2,8);
  LinearLayout head=column(bar);weight(head);
  name=label(head,"",22,a.paper);name.setSingleLine();name.setEllipsize(android.text.TextUtils.TruncateAt.END);
  status=label(head,"",13,a.accent);
  head.setContentDescription("Your device");head.setMinimumHeight(dp(52));
  head.setOnClickListener(v->deviceSheet());
  TextView avatar=action(bar,"",()->profile());avatar.setLayoutParams(new LinearLayout.LayoutParams(dp(46),dp(46)));
  avatar.setBackground(a.panel(0xff60301c,0xff271509,0x97ffc28b,28));
  avatar.setContentDescription("Edit profile");avatar.setTag("avatar");rename();
  LinearLayout hero=column(home);hero.setBackground(new DashboardArt(-1,0xffad4a18,density()));inset(hero,12,9);
  ((LinearLayout.LayoutParams)hero.getLayoutParams()).topMargin=dp(10);
  LinearLayout top=a.horizontal(hero);top.setGravity(Gravity.CENTER_VERTICAL);
  inset(top,6,0);caption=label(top,"",12,honey);weight(caption);caption.setLetterSpacing(.12f);
  action(top,"Edit goal",a::chooseGoal);
  LinearLayout line=a.horizontal(hero);line.setGravity(Gravity.CENTER_VERTICAL);
  line.setContentDescription("Open activity details");
  ring=new Ring();line.addView(ring,dp(72),dp(72));
  LinearLayout nums=column(line);weight(nums);nums.setPadding(dp(16),0,0,0);
  main=label(nums,"—",36,a.paper);main.setSingleLine();main.setAutoSizeTextTypeUniformWithConfiguration(16,36,1,2);
  sub=label(nums,"",14,a.gray);
  inset(line,6,5);line.setBackground(a.panel(0x6a100906,0x880b0807,0x4bffdec1,22));
  icon(line,R.drawable.forward,30,6).setColorFilter(0xffffdec4);
  line.setOnClickListener(v->details(slide==0?0:3));
  LinearLayout chips=a.horizontal(hero);inset(chips,0,8);
  String[] units={"Active min","Calories","Distance"};
  int[] glow={0xffff9a34,0xffff6644,0xff6d9eff};
  for(int j=0;j<3;j++){
   LinearLayout cell=column(chips);cell.setGravity(Gravity.CENTER);inset(cell,2,6);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
   lp.setMargins(j==0?0:dp(3),0,j==2?0:dp(3),0);cell.setLayoutParams(lp);
   cell.setBackground(a.panel(0x12000000,0x5a070709,0x25ffe0cc,20));
   cell.addView(new Symbol(j,glow[j]),dp(42),dp(42));
   TextView v=stats[j]=label(cell,"—",20,a.paper);v.setSingleLine();v.setGravity(Gravity.CENTER);
   v.setTypeface(Typeface.DEFAULT_BOLD);v.setAutoSizeTextTypeUniformWithConfiguration(11,20,1,2);
   v.setHeight(dp(31));v.setWidth(dp(84));
   label(cell,units[j],12,0xffdbd3cd).setGravity(Gravity.CENTER);
   cell.setOnClickListener(x->details(0));
  }
  dots=action(home,"",this::flip);dots.setContentDescription("Switch between steps and sleep");
  dots.setMinHeight(dp(44));dots.setTextSize(13);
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
  LinearLayout row=a.horizontal(parent);
  String[] titles={"Sync now","Faces","Device"};
  int[] icons={R.drawable.refresh,R.drawable.faces,R.drawable.watch};
  for(int i=0;i<3;i++){
   int k=i;LinearLayout item=column(row);item.setGravity(Gravity.CENTER);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
   lp.setMargins(i==0?0:dp(4),0,i==2?0:dp(4),0);item.setLayoutParams(lp);
   item.setBackground(a.panel(i==1?0xff712f09:0xff311d0e,i==1?0xff3c1a05:0xff20150e,i==1?0xafff8f32:0x48ffbc7c,19));
   inset(item,3,6);
   ImageView mark=icon(item,icons[i],33,4);mark.setColorFilter(i==1?0xffffb067:0xffffc089);
   TextView t=label(item,titles[i],14,a.paper);t.setGravity(Gravity.CENTER);
   t.setSingleLine();t.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,2);t.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(26)));
   if(i==0){syncButton=item;syncIcon=mark;syncTitle=t;}
   item.setOnClickListener(v->{if(k==0)runSync(syncChoice());else if(k==1)new FaceStore(a).open();else device(true);});
  }
  LinearLayout opts=a.horizontal(parent);inset(opts,3,0);
  syncNote=label(opts,"",13,a.gray);weight(syncNote);syncNote.setMaxLines(2);
  action(opts,"Sync options",this::syncPicker);
 }
 void deviceSheet(){
  WatchLink link=WatchLink.current;
  boolean off=false;
  try{off=a.adapter!=null&&a.allowed()&&!a.adapter.isEnabled();}catch(SecurityException ignored){}
  boolean enable=off;
  Dialog d=new Dialog(a,android.R.style.Theme_Material_Dialog_NoActionBar);
  LinearLayout card=new LinearLayout(a);card.setOrientation(1);inset(card,22,18);
  card.setBackground(a.panel(0xff201d1c,0xff111113,0x33ffffff,26));
  LinearLayout row=a.horizontal(card);weight(label(row,"Your device",23,a.paper));action(row,"Close",d::dismiss);
  LinearLayout deviceRow=a.horizontal(card);deviceRow.setGravity(Gravity.CENTER_VERTICAL);inset(deviceRow,6,10);
  deviceRow.setBackground(a.shape(enable?0x42c94e3a:0x222ecdae,20));
  ImageView badge=icon(deviceRow,R.drawable.watch,55,9);badge.setColorFilter(enable?0xffff9179:0xff8ef3cb);
  LinearLayout lines=column(deviceRow);weight(lines);
  label(lines,enable?"Bluetooth is off":link==null?"Optimus 2 Pro":name.getText().toString().replace("  ⌄",""),18,a.paper);
  label(lines,enable?"Turn on Bluetooth to connect.":link==null?"Connect your watch":status.getText().toString(),14,enable?0xffffaf92:0xff8ef3cb);
  a.button(card,enable?"Turn on Bluetooth":"Open device",()->{d.dismiss();device(true);if(enable)a.requestPower(false);});
  if(link!=null&&!enable)a.button(card,"Disconnect device",()->{
   if(link!=WatchLink.current||link.dial.active()){a.studio.note("Device changed or transfer in progress");return;}
   d.dismiss();a.close();a.refreshHealth();
  });
  d.setContentView(card);Window window=d.getWindow();window.setGravity(Gravity.BOTTOM);
  window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));d.show();window.setLayout(-1,-2);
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
  panel.setBackground(a.panel(0xff271d18,0xff121113,0x37ffab65,28));
  LinearLayout title=a.horizontal(panel);title.setGravity(Gravity.CENTER_VERTICAL);
  weight(label(title,"Sync options",23,a.paper));action(title,"Done",dialog::dismiss);
  TextView progress=label(panel,connected?s.syncStatus:"Connect your watch to read saved data.",14,a.gray);
  if(missing!=0){
   label(panel,"Missing  ·  "+s.missingNames(),14,0xffffcb98);
   a.button(panel,"Retry missing",()->{
    if(s!=a.session()||!s.available()||s.locating||s.missing!=missing){a.studio.note("Sync changed. Open options again.");return;}
    dialog.dismiss();s.editing();s.sync(false,missing);a.refreshHealth();
   });
  }
  label(panel,"Choose what the Home shortcut reads",14,honey);
  int[] pick={syncChoice()};TextView[] choices=new TextView[syncOptions.length];
  Runnable refresh=()->{
   for(int k=0;k<choices.length;k++){
    TextView item=choices[k];boolean on=k==pick[0];item.setSelected(on);
    item.setBackground(a.shape(on?0xff67391f:0x0bffffff,15));item.setTextColor(on?a.paper:a.gray);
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
  start.setTextColor(0xff251107);start.setBackground(a.shape(0xffffad67,24));
  ScrollView scroll=new ScrollView(a);scroll.addView(panel);dialog.setContentView(scroll);
  Window window=dialog.getWindow();window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));window.setGravity(Gravity.BOTTOM);
  dialog.show();window.setLayout(-1,-2);
  // A previous sheet captured busy=true forever. Reflect the active session.
  new Runnable(){
   public void run(){
    if(!dialog.isShowing()||a.isDestroyed())return;
    TgSession live=a.session();
    boolean online=live!=null&&live.owner.compatible();
    boolean ready=!online||live.available()&&!live.locating;
    Main.changed(progress,online?live.syncStatus:"Connect your watch to read saved data.");
    Main.changed(start,!online?"Open device":ready?"Sync now":live.syncing?"Sync in progress":"Watch busy");
    start.setEnabled(ready);start.setAlpha(ready?1f:.65f);
    a.ui.postDelayed(this,650);
   }
  }.run();
 }
 void rename(){
  String who=prefs.getString("nickname","").trim();
  if(name.length()==0)name.setText("Aura Wear  ⌄");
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
  a.pager.screens[0].setBackground(open?null:new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
   new int[]{0xff321409,0xff130907,0xff050507,0xff050507}));
  a.pager.screens[0].scrollTo(0,0);
 }
 void edit(){
  boolean[] on=new boolean[names.length];for(int i=0;i<on.length;i++)on[i]=prefs.getBoolean("tile"+i,i!=5);
  new AlertDialog.Builder(a).setTitle("Show on dashboard").setMultiChoiceItems(names,on,(d,i,b)->on[i]=b)
   .setPositiveButton("Save",(d,k)->{SharedPreferences.Editor e=prefs.edit();for(int i=0;i<on.length;i++)e.putBoolean("tile"+i,on[i]);e.apply();tiles();a.refreshHealth();})
   .setNegativeButton("Cancel",null).show();
 }
 void tiles(){
  grid.removeAllViews();Arrays.fill(values,null);Arrays.fill(dates,null);LinearLayout row=null;int count=0;
  for(int k:new int[]{0,6,1,2,3,4,5}){
   if(!prefs.getBoolean("tile"+k,k!=5))continue;
   if(count++%2==0)row=a.horizontal(grid);
   LinearLayout cell=column(row);inset(cell,7,16);cell.setGravity(Gravity.CENTER);cell.setMinimumHeight(dp(152));cell.setBackground(new DashboardArt(k,tones[k],density()));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(count%2==0?dp(5):0,0,count%2==1?dp(5):0,dp(11));cell.setLayoutParams(lp);
   label(cell,names[k],16,a.paper).setGravity(Gravity.CENTER);
   TextView value=values[k]=label(cell,"—",28,a.paper);value.setSingleLine();value.setGravity(Gravity.CENTER);
   value.setAutoSizeTextTypeUniformWithConfiguration(13,29,1,2);value.setHeight(dp(60));value.setWidth(dp(148));
   dates[k]=label(cell,"No record",12,0xffc3bfc3);dates[k].setGravity(Gravity.CENTER);cell.setOnClickListener(v->details(k));
  }
  if(count==0)action(grid,"Choose metrics",this::edit);
 }
 void details(int i){
  int k=i>=5?0:i;
  new AlertDialog.Builder(a).setTitle(names[i]).setMessage(a.figures[k].getText()+"\n"+a.readings[k].getText()+(k==0&&activity!=null?"\n"+activity+"\nCalories and distance use unconfirmed watch units.":""))
   .setPositiveButton("Fitness",(d,j)->a.select(1)).setNeutralButton("Trends",(d,j)->a.showTrends()).setNegativeButton("Close",null).show();
 }
 void flip(){slide=1-slide;update();}
 void update(){
  TgSession s=a.session();
  boolean connected=s!=null&&s.owner.compatible(),busy=connected&&s.syncing;
  String line=connected?(s.level>=0?s.level+"% battery":"Connected"):"Set up watch";
  String watch=connected&&s.owner.label!=null&&!s.owner.label.trim().isEmpty()?s.owner.label:"Aura Wear";
  Main.changed(name,watch+"  ⌄");
  Main.changed(status,busy?"Sync in progress…":connected?line:"Optimus 2 Pro   ·   Set up watch");
  status.setTextColor(connected?0xff76eabe:honey);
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
  Main.changed(caption,k==0?"STEPS  ·  TODAY":"SLEEP  ·  LATEST");
  Main.changed(dots,k==0?"━━  •     Sleep  ›":"‹  Steps     •  ━━");
  int goal=prefs.getInt("goal",0);
  String today=java.time.LocalDate.now().toString();
  boolean fresh=today.equals(datesFor(k));
  String value=a.figures[k].getText().toString();
  Main.changed(main,k==0&&!fresh?"—":value);
  boolean todaySteps=today.equals(datesFor(0));
  for(int j=0;j<stats.length;j++)Main.changed(stats[j],todaySteps?totals[j]:"—");
  Main.changed(sub,k==0?(goal==0?"Set step goal":"/ "+String.format(Locale.getDefault(),"%,d",goal)+" steps"):datesFor(k));
  int steps=0;try{steps=Integer.parseInt(value);}catch(Exception ignored){}
  ring.show(k,k==0&&goal>0&&fresh?Math.min(1f,(float)steps/goal):0);
 }
 static final java.util.regex.Pattern DAY=java.util.regex.Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
 String datesFor(int k){
  java.util.regex.Matcher m=DAY.matcher(a.readings[k].getText());
  return m.find()?m.group():"No record";
 }
 void reading(int k,String record,String value){
  if(k==0){
   activity=record;
   for(int j=0;j<3;j++){
    java.util.regex.Matcher m=METRICS[j].matcher(record==null?"":record);
    totals[j]=m.find()?m.group(1):"—";
    if(j<2&&values[j+5]!=null){
     Main.changed(values[j+5],totals[j]+(j==0&&!"—".equals(totals[j])?" min":""));
     Main.changed(dates[j+5],datesFor(0));
    }
   }
  }
  if(values[k]!=null){Main.changed(values[k],value+("—".equals(value)?"":k==1?" bpm":""));Main.changed(dates[k],datesFor(k));}
 }
 static final java.util.regex.Pattern[] METRICS={
  java.util.regex.Pattern.compile("Active time ([0-9]+) min"),java.util.regex.Pattern.compile("Calories ([0-9]+)"),java.util.regex.Pattern.compile("Distance ([0-9]+)")};
 class Symbol extends View {
  final Paint p=new Paint(3);final Path path=new Path();final int tone;
  Symbol(int kind,int col){
   super(Dashboard.this.a);tone=col;
   if(kind==0){
    path.addCircle(56,31,5,Path.Direction.CW);path.moveTo(29,48);path.lineTo(38,39);path.lineTo(50,41);
    path.lineTo(42,54);path.lineTo(57,59);path.lineTo(53,74);path.moveTo(50,41);path.lineTo(59,51);path.lineTo(72,49);
    path.moveTo(43,53);path.lineTo(34,64);path.lineTo(23,62);
   }else if(kind==1){
    path.moveTo(50,24);path.cubicTo(55,42,24,43,34,65);path.cubicTo(45,85,79,68,65,45);
    path.lineTo(58,51);path.quadTo(60,31,50,24);path.close();
   }else{
    path.moveTo(62,31);path.lineTo(42,31);path.cubicTo(28,31,28,50,42,50);path.lineTo(58,50);
    path.cubicTo(72,50,72,69,58,69);path.lineTo(38,69);path.addCircle(67,31,4,Path.Direction.CW);path.addCircle(33,69,4,Path.Direction.CW);
   }
   p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
  }
  protected void onDraw(Canvas c){
   float scale=getWidth()/100f;c.scale(scale,scale);
   p.setColor(tone&0xffffff|0x40000000);p.setStyle(Paint.Style.FILL);c.drawCircle(50,50,50,p);
   p.setStrokeWidth(5);p.setStyle(Paint.Style.STROKE);p.setColor(tone&0xffffff|0xb0000000);c.drawCircle(50,50,41,p);
   p.setColor(0xffffebe0);p.setStrokeWidth(3.6f);c.drawPath(path,p);
  }
 }
 class Ring extends View{
  float progress;int displayed=-1;
  final Paint p=new Paint(3);
  Ring(){super(Dashboard.this.a);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);}
  void show(int page,float value){
   if(page==displayed&&value==progress)return;
   displayed=page;progress=value;invalidate();
  }
  protected void onDraw(Canvas c){
   float u=getWidth()/100f;c.scale(u,u);

   int color=tones[slide==0?0:3];p.setStrokeWidth(10);p.setColor(color&0xffffff|0x40000000);c.drawCircle(50,50,43,p);
   p.setColor(color);if(progress>0)c.drawArc(7,7,93,93,-90,progress*360,false,p);
   p.setStrokeWidth(3);
   if(slide==1){c.drawArc(29,29,71,71,0,270,false,p);c.drawArc(50,8,92,50,90,90,false,p);}
   else{c.save();c.rotate(-24,50,50);for(int i=0;i<2;i++){float x=40+21*i,y=34+12*i;c.drawRoundRect(x-6,y-7,x+6,y+10,6,6,p);c.drawLine(x-3,y+17,x+3,y+17,p);}c.restore();}
  }
 }
}
