package in.aurawear.lab;
import android.app.*;
import android.os.*;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import android.content.pm.PackageManager;
import java.util.*;
import static android.Manifest.permission.*;

public class Main extends Activity {
 final QrSetup qr=new QrSetup(this);
 DialStudio studio;
 PhotoFaces photos;
 MotionInstaller motionInstall;
 Dashboard dashboard;
 TextView goalText;ProgressBar goalBar;
 final WatchExplorer explorer=new WatchExplorer(this);
 final Handler ui=new Handler(Looper.getMainLooper());
 int accent=Violet.ACCENT,gray=Violet.MUTED,paper=Violet.TEXT,ink=Violet.NIGHT;
 int plum=Violet.RAISED,iris=0xff211a2e,grape=0xff211a2e,dusk=Violet.SURFACE;
 Face face;
 MotionRing connectionRing,syncRing;
 boolean reduceMotion;
 boolean motion(){return !reduceMotion&&android.animation.ValueAnimator.areAnimatorsEnabled();}
 static void changed(TextView v,String text){
  if(!android.text.TextUtils.equals(v.getText(),text))v.setText(text);
 }
 TextView statusLine(LinearLayout box,MotionRing ring,String text,int tint){
  LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);
  box.addView(line,-1,-2);line.addView(ring,dp(30),dp(34));
  TextView t=txt(line,text,14,tint);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.leftMargin=dp(7);t.setLayoutParams(lp);
  return t;
 }
 TextView watchState;
 GradientDrawable shape(int color,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;
 }
 final int[] glyphs={R.drawable.home,R.drawable.fitness,R.drawable.alerts,R.drawable.settings,R.drawable.lab};
 GradientDrawable panel(int start,int end,int border,int radius){
  GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{start,end});
  d.setCornerRadius(dp(radius));d.setStroke(dp(1),border);return d;
 }
 LinearLayout list;
 TextView status,events,info;
 BluetoothAdapter adapter;
 TextView finderText;
 Button learn;
 Finder learning;
 final PhoneTone preview=new PhoneTone(this);
 LinearLayout horizontal(LinearLayout parent){
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
  parent.addView(row,-1,-2);return row;
 }
 LinearLayout actions(LinearLayout parent){
  LinearLayout row=horizontal(parent);
  if(getResources().getConfiguration().fontScale>1.1f||getResources().getConfiguration().screenWidthDp<340)row.setOrientation(1);
  return row;
 }
 void split(LinearLayout row){
  if(row.getOrientation()==1)return;
  for(int i=0;i<row.getChildCount();i++){
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
   p.setMargins(i==0?0:dp(8),dp(4),0,dp(4));row.getChildAt(i).setLayoutParams(p);
  }
 }
 LinearLayout labelRow(LinearLayout parent,int icon,String title){
  LinearLayout row=horizontal(parent);
  ImageView image=new ImageView(this);image.setImageResource(icon);image.setColorFilter(accent);
  image.setBackground(shape(0x17c6aaff,20));image.setPadding(dp(9),dp(9),dp(9),dp(9));
  row.addView(image,dp(40),dp(40));
  LinearLayout labels=new LinearLayout(this);labels.setOrientation(1);labels.setPadding(dp(12),0,dp(6),0);
  row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
  TextView name=txt(labels,title,17,paper);name.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));name.setPadding(0,dp(3),0,0);
  return labels;
 }
 LinearLayout disclosure(LinearLayout box,String label){
  TextView trigger=txt(box,label,15,accent);
  trigger.setGravity(Gravity.CENTER_VERTICAL);trigger.setMinHeight(dp(48));
  trigger.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
  trigger.setCompoundDrawablesWithIntrinsicBounds(0,0,R.drawable.forward,0);
  trigger.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x24d8baff),null,shape(-1,12)));
  LinearLayout body=new LinearLayout(this);body.setOrientation(1);box.addView(body,-1,-2);
  body.setVisibility(View.GONE);trigger.setStateDescription("Collapsed");
  trigger.setOnClickListener(v->{
   boolean open=body.getVisibility()!=View.VISIBLE;body.setVisibility(open?View.VISIBLE:View.GONE);
   trigger.setCompoundDrawablesWithIntrinsicBounds(0,0,open?R.drawable.up:R.drawable.forward,0);
   trigger.setStateDescription(open?"Expanded":"Collapsed");
  });
  return body;
 }
 void finderPanel(){
  LinearLayout card=section(dusk);
  LinearLayout labels=labelRow(card,R.drawable.phone,"Find phone");
  finderText=txt(labels,"Connect your watch first",14,gray);
  LinearLayout pair=actions(card);
  button(pair,"Test • 2 s",()->{
   preview.play(2);
   Toast.makeText(this,preview.result,Toast.LENGTH_LONG).show();
  });
  button(pair,"Stop sound",()->{preview.stop();if(WatchLink.current!=null)WatchLink.current.ring.stop();});
  split(pair);
  txt(card,"Keep the phone away from your ear.",13,gray);
  LinearLayout box=disclosure(card,"Phone alert settings");
  button(box,"Alarm volume",()->startActivity(new android.content.Intent(android.provider.Settings.ACTION_SOUND_SETTINGS)));
  learn=button(box,"Learn Find Phone",()->{
   WatchLink w=WatchLink.current;
   if(link==null||w==null||w.frame!=null||stats==null||checking!=null||trial!=null){finderText.setText("Connect BLE and finish any other test first.");return;}
   if(w.tg!=null&&w.tg.pair==1){w.finderOff=w.tg.find;w.tg.find=!w.finderOff;w.clearFinder();showTg();return;}
   if(w.findKey!=null){w.clearFinder();finderText.setText("Watch alert off");learn.setText("Learn Find Phone");return;}
   learning=new Finder();learn.setEnabled(false);finderText.setText("Preparing notifications…");subscribe();
  });

 }
 void finderReset(){
  learning=null;learn.setEnabled(true);learn.setText("Learn Find Phone");
  finderText.setText("Connect your watch first");
 }
 void finderReady(){
  boolean on=WatchLink.current!=null&&WatchLink.current.findKey!=null;
  learn.setText(on?"Disable Find Phone":"Learn Find Phone");
  finderText.setText(on?"Enabled for this BLE session • tap Find Phone on watch":"BLE ready • open Find Phone on your watch before starting.");
 }
 void learnTick(long ms){
  int phase=Finder.phase(ms);
  if(phase>=0){
   finderText.setText((phase%2==0?"Wait • leave watch idle":"Tap Find Phone once • "+(phase==1?"1/2":"2/2"))+"  ·  "+((7500-ms%7500+999)/1000)+" s");
   return;
  }
  boolean ok=learning.finish();
  WatchLink w=WatchLink.current;
  if(ok)w.findKey=learning.key;
  finderText.setText(ok?"Pattern found • tap Find Phone again to test. Active until disconnect.":"No unique repeat signal. Check the report below.");
  learn.setText(ok?"Disable Find Phone":"Retry Find Phone");learn.setEnabled(true);
  status.setText("Find Phone • "+finderText.getText());
  detail.setText("Idle / Tap 1 / Idle / Tap 2\n"+trial.render().substring(trial.render().indexOf('\n')+1)+"\n"+profile);
  learning=null;began=-1;trial=null;w.busy=false;refreshHealth();listen.setVisibility(View.VISIBLE);
  getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
 }
 TextView syncMessage,locateMessage;
 TextView[] readings=new TextView[Health.names.length];
 Button autoSettings;
 Switch autoSleep,quickReads;
 TextView autoStatus;
 Button syncHealth,locateWatch;
 String logWatch="";
 int historyFilter=-1;
 long logRevision=-1,loadToken;
 HealthLog.Page logPage;
 final Deque<Long> pages=new ArrayDeque<>();
 TextView logSummary;
 Button historyToggle,older,newer;
 LinearLayout logRows,logBody;
 boolean logError;
 void showTrends(){
  String address=savedAddress();
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);
  panel.setPadding(dp(20),dp(8),dp(20),dp(10));
  Spinner metric=new Spinner(this),period=new Spinner(this);
  metric.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,Health.names));
  period.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Daily","Weekly","Monthly","Yearly"}));
  panel.addView(metric,-1,dp(50));panel.addView(period,-1,dp(50));
  LinearLayout bars=new LinearLayout(this);bars.setOrientation(1);panel.addView(bars);
  ScrollView scroll=new ScrollView(this);scroll.addView(panel);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Health trends").setView(scroll).setPositiveButton("Close",null).show();
  AdapterView.OnItemSelectedListener update=new AdapterView.OnItemSelectedListener(){
   int version;
   public void onNothingSelected(AdapterView<?> a){}
   public void onItemSelected(AdapterView<?> a,View view,int position,long id){
    int m=metric.getSelectedItemPosition(),p=period.getSelectedItemPosition(),token=++version;
    if(m<0||p<0)return;
    bars.removeAllViews();txt(bars,"Loading…",14,gray);
    HealthLog.get(Main.this).trends(address,m,p,t->{
     if(token!=version||!dialog.isShowing()||isDestroyed())return;
     bars.removeAllViews();
     if(!address.equals(savedAddress())){dialog.dismiss();return;}
     if(t==null){txt(bars,"History unavailable",16,gray);return;}
     if(t.days.isEmpty()){
      txt(bars,"No "+Health.names[m].toLowerCase(Locale.ROOT)+" records yet",19,paper);
      txt(bars,m==3?"Read sleep duration after wearing your watch overnight.":"Sync a saved watch record to see it here. Missing days stay blank.",15,gray);
      return;
     }
     int[] colours={0xffd2baff,0xffe3a9fc,0xffa5b5ff,0xffcbb2ff,0xffcfb2ff};
     int color=colours[m];
     txt(bars,t.summary(),15,color);
     txt(bars,p==0?"Last synced record for each watch date":"Mean of recorded days only • "+(p==1?"Monday starts the week":p==3?"calendar years":"calendar months"),13,gray);
     renderBars(bars,t,color);
     txt(bars,"Watch dates  ·  newest first",16,paper);
     for(int j=0;j<7;j++){
      int[] value=t.bucket(j);
      if(value[1]==0)continue;
      TextView row=txt(bars,t.label(j)+"    "+t.format(value[0])+(p==0?"":"    "+value[1]+"d"),15,paper);
      row.setPadding(dp(12),dp(10),dp(10),dp(10));
      row.setBackground(shape(j%2==0?plum:dusk,12));
     }
     txt(bars,"Repeated syncs count once per date. These are saved records, not continuous measurements.",13,gray);
    });
   }
  };
  metric.setOnItemSelectedListener(update);period.setOnItemSelectedListener(update);
  update.onItemSelected(metric,null,0,0);
 }
 void renderBars(LinearLayout parent,Trends t,int color){
  int max=1;
  for(int i=0;i<7;i++)max=Math.max(max,t.bucket(i)[0]);
  HorizontalScrollView scroll=new HorizontalScrollView(this);
  LinearLayout plot=new LinearLayout(this);plot.setOrientation(0);
  scroll.addView(plot);parent.addView(scroll,-1,-2);
  int width=Math.max(dp(42),(getResources().getDisplayMetrics().widthPixels-dp(100))/7);
  TextView focus=new TextView(this);
  int newest=-1;
  for(int i=6;i>=0;i--){
   int[] b=t.bucket(i);boolean has=b[1]!=0;
   LinearLayout column=new LinearLayout(this);column.setOrientation(1);
   column.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
   plot.addView(column,width,dp(154));
   View mark=new View(this);
   mark.setBackground(shape(has?color:0xff635d6c,8));
   int height=has?Math.max(3,Math.round(110f*b[0]/max)):2;
   column.addView(mark,dp(has?19:10),dp(height));
   TextView label=txt(column,t.label(i).replace(" ","\n"),12,has?paper:gray);
   label.setGravity(Gravity.CENTER);
   String value=t.label(i)+"   ·   "+(has?t.format(b[0]):"No record");
   column.setContentDescription(value);
   column.setOnClickListener(v->{for(int k=0;k<plot.getChildCount();k++)plot.getChildAt(k).setBackground(null);v.setBackground(shape(0x306b55aa,12));focus.setText(value);});
   if(has)newest=6-i;
  }
  focus.setTextColor(color);focus.setTextSize(16);focus.setGravity(Gravity.CENTER);
  focus.setPadding(0,dp(10),0,dp(8));parent.addView(focus,-1,-2);
  if(newest>=0)plot.getChildAt(newest).callOnClick();
  scroll.post(()->scroll.fullScroll(View.FOCUS_RIGHT));
 }
 void historyPanel(LinearLayout box){
  logSummary=txt(box,"",14,gray);
  button(box,"Activity calendar",()->new CalendarSheet(this).open());
  button(box,"Export CSV",studio::export);
  historyToggle=button(box,"View saved readings",()->{
   boolean opening=logBody.getVisibility()!=View.VISIBLE;
   logBody.setVisibility(opening?View.VISIBLE:View.GONE);
   if(!opening)logRows.removeAllViews();
   historyToggle.setText(opening?"Hide saved readings":"View saved readings");
   if(opening){
    pages.clear();logRevision=-1;refreshHealth();
    logBody.post(()->pager.screens[1].smoothScrollTo(0,box.getTop()));
   }
  });
  logBody=new LinearLayout(this);logBody.setOrientation(1);box.addView(logBody);
  logBody.setVisibility(View.GONE);
  txt(logBody,"Reading history",20,-1);
  txt(logBody,"Times show when your phone first saved each change. Identical consecutive records are skipped.",14,gray);
  Spinner filter=new Spinner(this);
  filter.setSaveEnabled(false);
  filter.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
    new String[]{"All readings","Steps","Heart rate","SpO₂","Sleep","Stress"}));
  logBody.addView(filter,-1,dp(52));
  filter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
   public void onNothingSelected(AdapterView<?> parent){}
   public void onItemSelected(AdapterView<?> parent,View view,int index,long id){
    if(historyFilter==index-1)return;
    historyFilter=index-1;pages.clear();logRows.removeAllViews();logRevision=-1;refreshHealth();
   }
  });
  newer=button(logBody,"Newer readings",()->{if(!pages.isEmpty()){pages.pop();logRevision=-1;refreshHealth();}});
  logRows=new LinearLayout(this);logRows.setOrientation(1);logBody.addView(logRows);
  older=button(logBody,"Older readings",()->{
   if(logPage!=null&&logPage.more){pages.push(logPage.rows.get(logPage.rows.size()-1).id);logRevision=-1;refreshHealth();}
  });
 }
 void loadHistory(){
  HealthLog log=HealthLog.get(this);
  String address=savedAddress();
  if(!address.equals(logWatch)){
   logWatch=address;pages.clear();logPage=null;logRevision=-1;logRows.removeAllViews();
  }
  if(logRevision==log.revision)return;
  logRevision=log.revision;long token=++loadToken;
  newer.setEnabled(false);older.setEnabled(false);
  boolean expanded=logBody.getVisibility()==View.VISIBLE;
  log.read(address,pages.isEmpty()?Long.MAX_VALUE:pages.peek(),historyFilter,expanded,page->{
   if(token!=loadToken||isDestroyed())return;
   logError=page==null;
   if(page!=null)logPage=page;
   logRows.removeAllViews();
   if(!expanded||logBody.getVisibility()!=View.VISIBLE){refreshHealth();return;}
   newer.setEnabled(true);older.setEnabled(true);
   newer.setVisibility(pages.isEmpty()?View.GONE:View.VISIBLE);
   older.setVisibility(page!=null&&page.more?View.VISIBLE:View.GONE);
   if(page==null)txt(logRows,"Could not open history. Close and reopen to retry.",15,accent);
   else if(page.rows.isEmpty())txt(logRows,"No matching records in this app for this watch. Other installations keep separate histories.",15,gray);
   else for(HealthLog.Entry e:page.rows){
    TextView label=txt(logRows,Health.names[e.metric]+"  •  "+e.stamp(),14,accent);
    label.setPadding(0,dp(14),0,dp(2));
    txt(logRows,Changes.compare(e.metric,e.prior==null?null:e.prior.result,e.result),17,paper);
    if(e.prior!=null)txt(logRows,"Previous save · "+e.prior.stamp(),13,gray);
    txt(logRows,"Watch record · "+e.result,14,gray);
   }
   refreshHealth();
  });
 }
 void displayHistory(TgSession s){
  loadHistory();
  boolean failed=HealthLog.get(this).failed.contains(logWatch);
  logSummary.setText(failed?"Some readings could not be saved. Check phone storage.":logError?"History unavailable":"Auto-save on  •  Stored on this phone for this watch");
  for(int i=0;i<Health.names.length;i++){
   HealthLog.Entry saved=logPage==null?null:logPage.latest[i];
   String current=s==null?"Not read":s.data.values[i];
   boolean success=s!=null&&s.data.success[i];
   String record=saved==null?null:saved.result;
   String stamp=saved==null?null:saved.stamp();
   String recent=s==null?null:s.data.lastValid[i];
   if(recent!=null&&(record==null||recent.substring(0,10).compareTo(record.substring(0,10))>0||
      (failed&&!recent.equals(record)&&recent.startsWith(record.substring(0,10))))){record=recent;stamp=null;}
   String[] parts=ReadingCard.present(i,current,success,record,stamp);
   changed(figures[i],parts[0]);
   changed(readings[i],parts[1]);
   if(dashboard!=null)dashboard.reading(i,success&&current.startsWith(parts[1].replace("Watch record · ","").split("\n")[0])?current:record,parts[0]);
  }
 }
 final TextView[] figures=new TextView[Health.names.length];
 void metric(LinearLayout parent,int i){
  int[] tones={0xffd2baff,0xffe3a9fc,0xffa5b5ff,0xffcbb2ff,0xffcfb2ff};
  String[] labels={"Steps","Saved pulse · bpm","SpO₂","Sleep","Stress · saved score"};
  TextView label=txt(parent,labels[i],14,tones[i]);label.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
  figures[i]=txt(parent,"—",i==0?48:i==3?30:36,paper);
  figures[i].setLetterSpacing(-.04f);
  figures[i].setPadding(0,0,0,0);
  readings[i]=txt(parent,"",13,gray);
 }
 void vital(LinearLayout row,int i,int color){
  LinearLayout tile=new LinearLayout(this);tile.setOrientation(1);tile.setPadding(dp(16),dp(15),dp(12),dp(15));
  tile.setBackground(shape(color,22));
  LinearLayout.LayoutParams spec=new LinearLayout.LayoutParams(0,-1,1);
  if(row.getOrientation()==1){
   spec=new LinearLayout.LayoutParams(-1,-2);
   if(i==2)spec.topMargin=dp(9);
  }else if(i==2)spec.leftMargin=dp(9);
  row.addView(tile,spec);metric(tile,i);
 }
 void chooseGoal(){
  int[] goals={0,3000,5000,6000,8000,10000,12000,15000,20000};
  new AlertDialog.Builder(this).setTitle("Daily steps · phone only")
   .setItems(new String[]{"Off","3,000","5,000","6,000","8,000","10,000","12,000","15,000","20,000"},(dialog,k)->{
    getSharedPreferences("ui",0).edit().putInt("goal",goals[k]).apply();refreshHealth();
   }).show();
 }
 void showGoal(){
  if(goalBar==null)return;
  int target=getSharedPreferences("ui",0).getInt("goal",0);
  goalBar.setVisibility(target==0?View.GONE:View.VISIBLE);
  if(target==0){goalText.setText("Set a daily step goal  ›");return;}
  HealthLog.Entry e=logPage==null||logError?null:logPage.latest[0];
  Integer steps=e!=null&&e.result.startsWith(java.time.LocalDate.now().toString())?Changes.value(0,e.result):null;
  goalBar.setMax(target);int progress=steps==null?0:Math.min(target,steps);
  if(goalBar.getProgress()!=progress)goalBar.setProgress(progress,motion()&&tab==1);
  goalText.setText(steps==null?"Goal "+target+" · no record today":steps+" / "+target+" saved today  ·  "+(steps>=target?"Goal met":(target-steps)+" to go"));
 }
 void healthPanel(){
  LinearLayout box=section(plum);
  metric(box,0);
  txt(box,"Last saved values stay visible while syncing.",13,gray);
  syncMessage=statusLine(box,syncRing=new MotionRing(this),"Connect your watch first",accent);
  syncHealth=button(box,"Sync health",()->{
   TgSession s=session();if(s!=null&&s.available())s.sync();
   else Toast.makeText(this,"Wait for watch setup or the current transfer",Toast.LENGTH_SHORT).show();
  });
  LinearLayout reports=actions(box);
  button(reports,"Health trends",this::showTrends);
  button(reports,"Compare readings",()->{
   if(logBody.getVisibility()!=View.VISIBLE)historyToggle.performClick();
   else pager.screens[1].smoothScrollTo(0,((View)logBody.getParent()).getTop());
  });
  split(reports);
  button(box,"Sync details",()->{
   TgSession s=session();
   StringBuilder text=new StringBuilder(s==null?"No active session":s.fullReport);
   if(s!=null)for(int i=0;i<Health.names.length;i++)
    text.append("\n\n").append(Health.names[i]).append("\n").append(s.results[i]==null?"Not checked":s.results[i]);
   AlertDialog.Builder replies=new AlertDialog.Builder(this).setTitle("Latest watch replies").setMessage(text.toString()).setPositiveButton("Close",null);
   if(s!=null&&s.available()&&s.missing!=0){
    int retryMask=s.missing;
    replies.setNeutralButton("Retry missing",(d,k)->{
     if(session()==s&&s.available()&&s.missing==retryMask)s.sync(false,retryMask);
     else Toast.makeText(this,"Watch status changed • reopen Sync details",Toast.LENGTH_SHORT).show();
    });
   }
   replies.show();
  });
  goalText=txt(box,"Set a daily step goal  ›",16,accent);
  goalText.setMinHeight(dp(48));goalText.setGravity(Gravity.CENTER_VERTICAL);
  goalText.setOnClickListener(v->chooseGoal());
  goalBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  goalBar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
  box.addView(goalBar,-1,dp(12));

  LinearLayout pair=new LinearLayout(this);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);
  sheets[group].addView(pair,lp);
  if(getResources().getConfiguration().fontScale>1.1f||getResources().getConfiguration().screenWidthDp<350){
   pair.setOrientation(1);
  }
  vital(pair,1,0xff352540);vital(pair,2,0xff292346);
  LinearLayout oxygen=section(iris);
  LinearLayout snapshot=actions(oxygen);
  controls.add(button(snapshot,"Read saved pulse",()->{TgSession s=session();if(s!=null)s.one(1);}));
  controls.add(button(snapshot,"Read saved SpO₂",()->{TgSession s=session();if(s!=null)s.one(2);}));split(snapshot);
  txt(oxygen,"Measure on the watch first. Check the date on each card.",13,gray);
  LinearLayout stress=section(dusk);
  metric(stress,4);
  LinearLayout stressActions=actions(stress);
  controls.add(button(stressActions,"Read saved stress",()->{TgSession s=session();if(s!=null)s.one(4);}));
  controls.add(button(stressActions,"Check stress history",()->{TgSession s=session();if(s!=null)s.stressHistory();}));split(stressActions);
  txt(stress,"Measure on the watch first. Use history if the watch returns no current score.",14,gray);

  LinearLayout sleep=section(plum);
  metric(sleep,3);
  controls.add(button(sleep,"Read sleep duration",()->{TgSession s=session();if(s!=null)s.one(3);}));
  LinearLayout smart=section(plum);
  txt(smart,"Smart automation",21,paper);
  quickReads=toggle();quickReads.setText("Auto steps & stress");quickReads.setSaveEnabled(false);
  smart.addView(quickReads,-1,-2);
  txt(smart,"Steps / stress • 20 s / 1 min while open, 2 / 5 min in background. Independent of full sync.",14,gray);
  quickReads.setOnClickListener(v->{
   TgSession s=session();
   if(s!=null&&s.owner==WatchLink.current&&s.owner.compatible()){
    s.owner.syncPrefs.edit().putBoolean("quick",quickReads.isChecked()).apply();
    s.owner.trackVisible(foreground);
   }
   refreshHealth();
  });
  autoStatus=txt(smart,"",14,gray);
  autoSettings=button(smart,"Auto sync interval",()->{
   WatchLink w=WatchLink.current;
   if(w==null||!w.compatible())return;
   TgSession initial=w.tg;int[] values={0,15,30,60};
   new AlertDialog.Builder(this).setTitle("Sync saved health data")
    .setItems(new String[]{"Off","Every 15 minutes","Every 30 minutes","Every hour"},(d,k)->{
     if(w!=WatchLink.current||!w.compatible()||session()!=w.tg||w.tg!=initial)return;
     w.syncPrefs.edit().putInt("minutes",values[k]).apply();w.applySchedule();refreshHealth();
    }).show();
  });
  autoSleep=toggle();autoSleep.setText("Sleep every 6 hours");autoSleep.setSaveEnabled(false);
  smart.addView(autoSleep,-1,-2);
  autoSleep.setOnClickListener(v->{
   WatchLink w=WatchLink.current;
   if(w!=null&&w.compatible()&&session()==w.tg){
    w.syncPrefs.edit().putBoolean("sleep",autoSleep.isChecked()).apply();w.applySchedule();
   }
   refreshHealth();
  });
  txt(smart,"First check in 15 seconds. Keep the watch connected. Android may delay background checks.",14,gray);
  LinearLayout saved=section(dusk);txt(saved,"History",22,paper);historyPanel(saved);
  LinearLayout sports=section(grape);
  txt(sports,"Sports & wellbeing",21,-1);
  button(sports,"Train",()->dashboard.features.tools.train());
  txt(sports,"Manage workout shortcuts and time a session on this phone. Watch workout records are separate.",15,gray);
  button(sports,"Blood pressure · manual log",()->PressureNotes.open(this));
  button(sports,"Monitoring settings",()->select(3));
  group=0;
  LinearLayout locate=section(dusk);
  LinearLayout caption=labelRow(locate,R.drawable.watch,"Find watch");
  locateMessage=txt(caption,"Connect your watch first",14,gray);
  locateWatch=button((LinearLayout)caption.getParent(),"Ring • 8 s",()->{
   TgSession s=session();
   if(s!=null&&(s.locating||s.available()))s.locate(!s.locating);
   else Toast.makeText(this,"Wait for watch setup or the current transfer",Toast.LENGTH_SHORT).show();
  });
  locateWatch.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
  locateWatch.setMinWidth(dp(86));
 }
 void refreshSchedule(){
  if(autoStatus==null)return;
  TgSession s=session();
  if(s==null||!s.owner.compatible()){autoStatus.setText("Paused • connect a paired watch");return;}
  Automation plan=s.owner.automation;
  if(s.automatic&&s.syncing){changed(autoStatus,"Auto sync • "+s.syncStatus);return;}
  if(plan.interval==0){changed(autoStatus,plan.quick?"Steps & stress active • full sync off":"Full sync off");return;}
  long left=(plan.health-SystemClock.elapsedRealtime()+999)/1000;
  String next=left<=0?"Due • waiting for watch":(plan.retrying?"Retry in ":"Next in ")+String.format(Locale.ROOT,"%d:%02d",left/60,left%60);
  autoStatus.setText("Every "+plan.interval+" min   ·   "+next+"\n"+plan.last);
 }
 void refreshHealth(){
  if(syncHealth==null)return;
  TgSession s=session();
  boolean enabled=s!=null&&s.available();
  boolean locating=s!=null&&s.locating;
  boolean ok=s!=null&&s.owner.compatible();
  changed(syncMessage,ok?s.syncStatus:"Waiting for paired Optimus 2 Pro");
  syncRing.set(!ok?0:s.syncing?1:s.readState);
  displayHistory(ok?s:null);showGoal();if(dashboard!=null)dashboard.update();
  if(autoSettings!=null&&autoSleep!=null){
   Automation plan=ok?s.owner.automation:null;
   int minutes=plan==null?0:plan.interval;
   quickReads.setEnabled(ok);quickReads.setChecked(ok&&plan.quick);autoSettings.setEnabled(ok);autoSleep.setEnabled(ok&&minutes>0);
   autoSleep.setChecked(ok&&plan.includeSleep);
   refreshSchedule();
  }
  syncHealth.setEnabled(enabled);
  for(Button control:controls)control.setEnabled(enabled);
  for(Button control:settingButtons)control.setEnabled(ok&&s.canEdit());
  if(cancelChange!=null){
   boolean waiting=ok&&s.change!=null;
   cancelChange.setVisibility(waiting?View.VISIBLE:View.GONE);
   if(waiting)cancelChange.setText(s.waitNote()+"\nTap to cancel");
  }
  if(clockNote!=null)clockNote.setText(ok?s.change!=null&&s.change.option==null?s.waitNote():s.clockStatus:"Clock sync • disconnected");
  if(settingText!=null)settingText.setText(ok?s.change!=null?s.waitNote():s.settingStatus:"Waiting for paired Optimus 2 Pro");
  locateMessage.setText(ok?s.locateStatus:"Waiting for paired Optimus 2 Pro");
  locateWatch.setEnabled(enabled||locating);
  locateWatch.setText(locating?"Stop":"Ring • 8 s");
 }
 TextView alertText;
 Button testWatch;
 Switch toggle(){
  Switch control=new Switch(this);control.setMinimumHeight(dp(52));control.setSingleLine(false);
  control.setGravity(Gravity.CENTER_VERTICAL);control.setSwitchMinWidth(dp(50));control.setSwitchPadding(dp(12));
  int[][] states={{-android.R.attr.state_enabled},{android.R.attr.state_checked},{}};
  control.setTrackTintList(new android.content.res.ColorStateList(states,new int[]{0xff47434e,accent,0xff716d7a}));
  control.setThumbTintList(new android.content.res.ColorStateList(states,new int[]{0xffa19ba9,0xff592893,0xffe6dfef}));
  control.setTextSize(16);control.setPadding(dp(4),0,dp(4),0);
  return control;
 }
 final WristPanel wristPanel=new WristPanel(this);
 void alertPanel(){
  wristPanel.build();
  LinearLayout box=section(dusk);
  txt(box,"Watch alerts",22,-1);
  alertText=txt(box,"Connect watch to test",15,accent);
  testWatch=button(box,"Send test to watch",()->{
   WatchLink w=WatchLink.current;
   if(w==null||!w.sendTestAlert())Toast.makeText(this,"Wait for watch setup or finish other tests",Toast.LENGTH_SHORT).show();
  });
  txt(box,"Notification forwarding is optional. Manage alerts, quick replies and weather in Device.",14,gray);
  button(box,"Manage device alerts",()->{select(0);dashboard.device(true);dashboard.features.openAlerts();});
  refreshAlerts();
 }
 void refreshAlerts(){
  refreshHealth();
  if(alertText==null||testWatch==null)return;
  WatchLink w=WatchLink.current;
  boolean ready=w!=null&&w.compatible();
  wristPanel.render();
  alertText.setText(ready?w.alertStatus:"Connect your Optimus 2 Pro to send a test");
  testWatch.setEnabled(ready&&!w.tg.active&&w.frame==null);
 }
 TextView tgText;
 Button syncTg,bindTg,callTg,connectNow;
 TgSession session(){WatchLink w=WatchLink.current;return w!=null&&w.gatt==link?w.tg:null;}
 final BluetoothPrompt prompt=new BluetoothPrompt();
 Button turnOn;
 boolean foreground;
 final Runnable checkPower=this::checkBluetooth;
 void checkBluetooth(){
  if(!foreground||WatchLink.screen!=this||prompt.pending!=0||prompt.handled)return;
  if(adapter==null){tgText.setText("Bluetooth unavailable");prompt.result(false);return;}
  try{
   boolean granted=allowed();
   int state=granted?adapter.getState():BluetoothAdapter.STATE_OFF;
   if(state==BluetoothAdapter.STATE_TURNING_ON||state==BluetoothAdapter.STATE_TURNING_OFF){
    ui.postDelayed(checkPower,450);return;
   }
   int step=prompt.next(granted,state==BluetoothAdapter.STATE_ON);
   if(step==BluetoothPrompt.NEARBY){
    requestPermissions(new String[]{BLUETOOTH_CONNECT,BLUETOOTH_SCAN},step);
   }else if(step==BluetoothPrompt.ENABLE){
    startActivityForResult(new android.content.Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE),step);
   }else if(step==1){
    turnOn.setVisibility(View.GONE);
    if(audio.profiles.isEmpty())audio.start();
    if(qr.pending){qr.open();return;}
    if(prompt.scan){prompt.scan=false;start();return;}
    if(WatchLink.current!=null)WatchLink.current.radioReady();
    else if(autoOpen.isChecked())resumeWatch();
    else showTg();
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(POST_NOTIFICATIONS)!=0&&!getSharedPreferences("link",0).getBoolean("noticeAsked",false)){
     getSharedPreferences("link",0).edit().putBoolean("noticeAsked",true).apply();
     requestPermissions(new String[]{POST_NOTIFICATIONS},18);
    }
   }else if(!granted)powerOff("Allow Nearby devices to connect.");
  }catch(RuntimeException ex){powerOff("Enable Bluetooth in phone settings.");}
 }
 void powerOff(String message){
  qr.pending=false;prompt.result(false);tgText.setText(message);turnOn.setVisibility(View.VISIBLE);
 }
 void requestPower(boolean scanAfter){
  if(prompt.pending!=0)return;
  prompt.handled=false;prompt.asked=false;prompt.scan=scanAfter;
  ui.removeCallbacks(checkPower);checkBluetooth();
 }
 protected void onActivityResult(int request,int result,android.content.Intent data){
  super.onActivityResult(request,result,data);
  if(motionInstall.result(request,result,data)||photos.result(request,result,data))return;
  if(request==QrSetup.CAMERA||request==QrSetup.IMAGE){
   if(result==RESULT_OK&&data!=null)qr.result(request,data);
   return;
  }
  if(request>=DialStudio.PHOTO&&request<=DialStudio.VIDEO){studio.result(request,result,data);return;}
  if(request!=BluetoothPrompt.ENABLE)return;
  if(result!=RESULT_OK){powerOff("Bluetooth off • tap below to retry.");return;}
  prompt.result(true);
  if(foreground){ui.removeCallbacks(checkPower);ui.post(checkPower);}
 }
 protected void onResume(){
  super.onResume();foreground=true;qr.advance(session());refreshHealth();ui.removeCallbacks(pulse);pulse.run();
  if(WatchLink.current!=null)WatchLink.current.trackVisible(true);
  ui.removeCallbacks(checkPower);ui.postDelayed(checkPower,150);
 }
 ButtonLab lowerTest;
 protected void onPause(){
  if(lowerTest!=null&&lowerTest.active)lowerTest.dialog.dismiss();
  ui.removeCallbacks(pulse);foreground=false;if(WatchLink.current!=null)WatchLink.current.trackVisible(false);ui.removeCallbacks(checkPower);super.onPause();
 }
 Switch autoOpen;
 TextView callingState;
 boolean launching;
 final Runnable openWatch=this::resumeWatch;
 String savedAddress(){
  String addr=getSharedPreferences("link",0).getString("device","");
  if(addr.isEmpty()){
   String old=getSharedPreferences("watch_alerts",0).getString("last","");
   if(old.startsWith("ble."))addr=old.substring(4);
  }
  return addr;
 }
 void resumeWatch(){
  if(qr.scanning||WatchLink.screen!=this||!AutoTarget.canStart(autoOpen.isChecked(),WatchLink.current!=null,launching,checking!=null,scan!=null))return;
  if(!allowed()){tgText.setText("Allow Nearby devices via BLE scan to connect.");return;}
  try{
   if(adapter==null||!adapter.isEnabled()){
    tgText.setText("Turn on Bluetooth to reconnect.");
    if(adapter!=null)ui.postDelayed(openWatch,3000);
    return;
   }
   String remembered=savedAddress();
   Map<String,BluetoothDevice> paired=new HashMap<>();
   for(BluetoothDevice d:adapter.getBondedDevices()){
    String addr=d.getAddress();
    if(!Fastrack.matches(d.getName())||d.getType()==BluetoothDevice.DEVICE_TYPE_CLASSIC)continue;
    if(!addr.equals(remembered)){
     boolean voice=false;
     ParcelUuid[] ids=d.getUuids();
     if(ids!=null)for(ParcelUuid id:ids){
      String code=Report.id(id.getUuid());
      if(code.equals("111E")||code.equals("1108")||code.equals("1131"))voice=true;
     }
     if(voice)continue;
     BluetoothClass type=d.getBluetoothClass();
     if(type!=null&&type.getMajorDeviceClass()==BluetoothClass.Device.Major.AUDIO_VIDEO)continue;
     if(d.getType()!=BluetoothDevice.DEVICE_TYPE_LE&&!Fastrack.clean(d.getName()).endsWith(Fastrack.clean(addr).substring(8)))continue;
    }
    paired.put(addr,d);
   }
   String selected=AutoTarget.choose(remembered,paired.keySet());
   if(selected==null){tgText.setText("Select your watch once in BLE scan. Aura will remember its data address.");return;}
   BluetoothDevice d=paired.get(selected);
   connect(d,1,d.getName(),true);
  }catch(RuntimeException ex){tgText.setText("Auto-connect unavailable • use BLE scan");}
 }
 void autoPanel(LinearLayout box){
  autoOpen=toggle();autoOpen.setText("Auto-connect");autoOpen.setTextColor(paper);
  autoOpen.setChecked(getSharedPreferences("link",0).getBoolean("auto",true));
  autoOpen.setSaveEnabled(false);box.addView(autoOpen,-1,-2);
  autoOpen.setOnClickListener(v->{
   getSharedPreferences("link",0).edit().putBoolean("auto",autoOpen.isChecked()).apply();
   ui.removeCallbacks(openWatch);if(autoOpen.isChecked())requestPower(false);
  });
  callingState=txt(box,"Checking call audio…",14,gray);
 }
 void connectDevice(){
  if(launching||checking!=null||WatchLink.current!=null){
   if(WatchLink.current!=null&&WatchLink.current.compatible())dashboard.deviceSheet();
   else{requestPower(false);studio.note("Watch setup in progress");}
   return;
  }
  ui.removeCallbacks(openWatch);select(4);
  if(scan==null)requestPower(true);
  hint.post(()->pager.screens[4].scrollTo(0,((View)hint.getParent()).getTop()+hint.getTop()-dp(122)));
 }
 void tgPanel(){
  LinearLayout hero=section(plum);hero.setBackground(new DashboardArt(-1,0xff8345ea,getResources().getDisplayMetrics().density));
  hero.setGravity(Gravity.CENTER_HORIZONTAL);hero.setPadding(dp(12),dp(4),dp(12),dp(10));
  face=new Face(this);
  hero.addView(face,-1,dp(118));
  TextView device=txt(hero,"Optimus 2 Pro",21,paper);device.setLetterSpacing(-.02f);device.setPadding(0,0,0,0);
  LinearLayout state=horizontal(hero);state.setGravity(Gravity.CENTER);
  state.addView(connectionRing=new MotionRing(this),dp(23),dp(28));
  watchState=txt(state,"Disconnected",14,accent);
  face.setOnClickListener(v->{
   TgSession active=session();
   new AlertDialog.Builder(this).setTitle("Aura Wear · v0.1.66")
    .setMessage(active==null?tgText.getText():active.summary()).setPositiveButton("Close",null).show();
  });
  connectNow=button(hero,"Connect now",this::connectDevice);
  connectNow.setLayoutParams(new LinearLayout.LayoutParams(dp(205),-2));
  LinearLayout box=section(dusk);
  txt(box,"Connection",20,paper);
  tgText=txt(box,"Tap Scan to connect your watch.",14,gray);
  tgText.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence x,int a,int b,int c){}
   public void onTextChanged(CharSequence x,int a,int b,int c){tgText.setVisibility(x.length()==0?View.GONE:View.VISIBLE);}
   public void afterTextChanged(android.text.Editable e){}
  });
  turnOn=button(box,"Turn on Bluetooth",()->requestPower(false));
  turnOn.setVisibility(View.GONE);
  LinearLayout quick=actions(box);
  syncTg=button(quick,"Refresh",()->{
   WatchLink w=WatchLink.current;
   if(link==null||stats==null||w==null||w.busy||w.frame!=null||w.gatt!=link||checking!=null||trial!=null){
    Toast.makeText(this,"Connect BLE and finish other tests first",Toast.LENGTH_SHORT).show();return;
   }
   if(w.tg!=null){
    if(w.tg.active||w.tg.blocked)return;
    if(w.compatible()){w.tg.poll();return;}
    w.tg.cancel();
   }
   w.tg=new TgSession(w);w.tg.begin();
  });
  bindTg=button(box,"Pair Aura with watch",()->{
   TgSession s=session();if(s==null||!s.canBind)return;
   new AlertDialog.Builder(this).setTitle("Pair Aura with this watch?")
    .setMessage("This may save a companion pairing on the watch. Continue only for your own unbound Optimus 2 Pro. Approve the watch prompt if shown. No reset or firmware update.")
    .setNegativeButton("Cancel",null).setPositiveButton("Pair",(d,i)->{if(session()==s)s.bind();}).show();
  });
  callTg=button(box,"Set up calling",()->{
   TgSession s=session();if(s==null||s.address==null)return;
   try{
    BluetoothDevice d=adapter.getRemoteDevice(s.address);
    boolean paired=d.getBondState()==BluetoothDevice.BOND_BONDED;
    new AlertDialog.Builder(this).setTitle("Calling device • "+s.address.substring(12))
     .setMessage(paired?"Already paired. Check Phone calls in Android Bluetooth settings.":"Pair the audio address reported by your watch? Only confirm if your own watch responds.")
     .setNegativeButton("Cancel",null).setPositiveButton(paired?"Open settings":"Pair audio",(dialog,n)->{
      if(session()!=s)return;
      try{
       if(paired){d.fetchUuidsWithSdp();startActivity(new android.content.Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));}
       else tgText.setText(s.summary()+(d.createBond()?"\nCheck Android pairing prompt":"\nAndroid did not start pairing"));
      }catch(RuntimeException e){tgText.setText(s.summary()+"\nCheck Android Bluetooth settings");}
     }).show();
   }catch(RuntimeException e){tgText.setText(s.summary()+"\nCalling address unavailable");}
  });
  bindTg.setVisibility(View.GONE);callTg.setVisibility(View.GONE);
  button(quick,"Scan",()->{
   ui.removeCallbacks(openWatch);
   select(4);hint.post(()->pager.screens[4].scrollTo(0,((View)hint.getParent()).getTop()+hint.getTop()-dp(40)));
  });
  split(quick);
  button(box,"Scan watch QR",qr::open);
  syncTg.setCompoundDrawablesWithIntrinsicBounds(R.drawable.refresh,0,0,0);
  syncTg.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(0xff32125d));
  syncTg.setContentDescription("Refresh watch battery and status");
 }
 void showTg(){
  refreshAlerts();
  TgSession s=session();
  if(qr.target!=null&&s!=null)ui.post(()->{if(s==session())qr.advance(s);});
  face.update(s==null?-1:s.level);
  boolean paired=s!=null&&s.owner.compatible();
  boolean checkingLink=link!=null&&s!=null&&!paired&&!s.active;
  connectionRing.set(paired?2:checkingLink?3:WatchLink.current!=null?1:0);
  changed(watchState,paired?"Connected"+(s.level<0?"":"  ·  "+s.level+"%"):checkingLink?"Check setup":link!=null?"Checking watch":WatchLink.current!=null?"Connecting…":"Disconnected");
  connectNow.setText(paired?"Manage device":s!=null&&s.canBind?"Pair watch":WatchLink.current!=null?"Connection status":"Connect now");
  connectNow.setOnClickListener(v->{
   if(WatchLink.current!=null&&WatchLink.current.compatible())dashboard.deviceSheet();
   else if(bindTg.isShown())bindTg.performClick();
   else if(WatchLink.current!=null)pager.screens[0].smoothScrollTo(0,((View)tgText.getParent()).getTop());
   else connectDevice();
  });
  watchState.setTextColor(paired?0xffbaf4e1:accent);
  boolean running=s!=null&&s.active;
  if(s!=null)tgText.setText(paired?(s.level<0?"Battery unavailable":"Watch battery · "+s.level+"%"):s.summary());
  else tgText.setText(link==null?(WatchLink.current==null?"Tap Scan to connect your watch.":WatchLink.current.message):"BLE ready • checking paired watch…");
  syncTg.setEnabled(link!=null&&!readingStandard&&!running&&(s==null||!s.blocked));
  bindTg.setVisibility(s!=null&&s.canBind&&!running?View.VISIBLE:View.GONE);
  callTg.setVisibility(s!=null&&s.address!=null&&!running?View.VISIBLE:View.GONE);
  listen.setEnabled(!running);
  learn.setEnabled(!running);
  if(s!=null&&s.pair==1&&!s.find){
   finderText.setText("Find Phone off");learn.setText("Enable Find Phone");
  }else if(s!=null&&s.find){
   finderText.setText(getSystemService(android.media.AudioManager.class).getStreamVolume(4)==0?"Vibration only · Alarm muted":"Ready · Use Find Phone on your watch");
   learn.setText("Disable Find Phone");
  }
 }
 AudioPanel audio;
 BluetoothLeScanner scanner;
 ScanCallback scan;
 TextView signal;
 LinkStats stats;
 long nextSample;
 final Runnable pulse=new Runnable(){
  public void run(){
   if(stats==null||link==null||!foreground)return;
   long now=SystemClock.elapsedRealtime();
   if(tab==2&&alertText!=null)wristPanel.render();
   if(tab==1)refreshSchedule();
   if(tab==4)changed(signal,stats.summary(now));
   if(tab==4||tab==1||tab==2)ui.postDelayed(this,1000);
  }
 };
 void holdLink(){
  if(stats==null){
   stats=WatchLink.current.stats;
   BluetoothGatt owner=link;ui.postDelayed(()->{if(link==owner&&began<0)getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);},90000);
   signal.setVisibility(View.VISIBLE);pulse.run();
  }
  status.setText("BLE data link active • audio shown separately");
  listen.setVisibility(View.VISIBLE);
 }
 void endSignal(){
  ui.removeCallbacks(pulse);
  if(stats!=null)signal.setText("Ended • "+stats.summary(SystemClock.elapsedRealtime()));
  stats=null;
 }
 BluetoothGatt link;
 Candidates<BluetoothDevice> seen=new Candidates<>();
 ArrayDeque<BluetoothGattCharacteristic> reads=new ArrayDeque<>();
 Button copy; TextView detail;
 EditText hint;
 String suffix="";
 Set<BluetoothDevice> live=new HashSet<>(),matched=new HashSet<>(),unnamed=new HashSet<>();
 void summary(){
  info.setText("Live BLE devices: "+live.size()+"  •  Unnamed: "+unnamed.size()+"\nLive candidates: "+matched.size());
 }
 boolean monitor;
 int count;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 int group,tab;
 final String[] tabs={"Home","Fitness","Alerts","Settings","Lab"};
 final String[] titles={"‹  Device","Fitness","Wrist tools","Settings","Connection lab"};
 final ImageView[] nav=new ImageView[5];
 final TextView[] navLabels=new TextView[5];
 final LinearLayout[] sheets=new LinearLayout[5];
 GlassPager pager;
 TextView settingText;
 Button cancelChange;
 final List<Button> settingButtons=new ArrayList<>();
 final List<Button> controls=new ArrayList<>();
 void select(int index){
  if(index!=tab&&hint!=null&&hint.hasFocus()){
   hint.clearFocus();
   getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(hint.getWindowToken(),0);
  }
  if(index==1&&tab!=1&&foreground&&WatchLink.current!=null)WatchLink.current.trackVisible(true);
  if(index==3&&tab!=3&&session()!=null)session().editing();
  tab=index;if(index==2&&alertText!=null)wristPanel.render();if(index==1)refreshSchedule();
  for(int i=0;i<nav.length;i++){
   boolean active=i==index;
   nav[i].setColorFilter(active?Violet.ACCENT:0xffb9b6bf);
   navLabels[i].setTextColor(active?Violet.BRIGHT:0xffc5c1cd);
   nav[i].setSelected(active);pager.dock.getChildAt(i).setSelected(active);
  }
  pager.settle(index);ui.removeCallbacks(pulse);pulse.run();
  if(motion()){
   ImageView target=nav[index];
   target.animate().cancel();target.setAlpha(.65f);
   target.animate().alpha(1f).setDuration(180).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
  }
 }
 @Override public void onBackPressed(){
  if(tab==0&&dashboard!=null&&dashboard.home.getVisibility()!=View.VISIBLE){dashboard.device(false);return;}
  super.onBackPressed();
 }
 void navigation(){
  pager=new GlassPager(this);
  pager.setBackgroundColor(ink);
  for(int i=0;i<tabs.length;i++){
   int index=i;
   LinearLayout sheet=sheets[i]=new LinearLayout(this);
   sheet.setOrientation(1);sheet.setPadding(dp(16),dp(12),dp(16),dp(16));
   pager.screens[i].addView(sheet);
   LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);
   TextView heading=txt(brand,titles[i],i==4?26:30,paper);
   heading.setLetterSpacing(-.03f);heading.setPadding(0,dp(6),0,dp(6));heading.setAccessibilityHeading(true);
   heading.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
   ImageView mark=new ImageView(this);mark.setImageResource(R.drawable.emblem);
   mark.setBackground(shape(Violet.RAISED,20));mark.setContentDescription("About Aura Wear");
   mark.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Aura Wear").setMessage("Version 0.1.66\nFastrack Optimus 2 Pro + standard BLE explorer").setPositiveButton("Close",null).show());
   brand.addView(mark,dp(48),dp(48));brand.setPadding(dp(3),0,dp(3),dp(14));sheet.addView(brand,-1,-2);
   if(i==0)heading.setOnClickListener(v->dashboard.device(false));
   ImageView item=nav[i]=new ImageView(this);

   item.setImageDrawable(getDrawable(glyphs[i]).mutate());
   item.setScaleType(ImageView.ScaleType.FIT_CENTER);
   item.setPadding(dp(6),dp(2),dp(6),0);
   View.OnClickListener selectTab=v->{if(index==0&&dashboard!=null)dashboard.device(false);if(tab==index)pager.screens[index].smoothScrollTo(0,0);select(index);};
   LinearLayout tabButton=new LinearLayout(this);tabButton.setOrientation(1);tabButton.setGravity(Gravity.CENTER);
   tabButton.setOnClickListener(selectTab);tabButton.setContentDescription(tabs[i]);tabButton.setTooltipText(tabs[i]);
   tabButton.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
   item.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);item.setClickable(false);
   tabButton.addView(item,-1,dp(25));
   TextView label=navLabels[i]=new TextView(this);label.setText(tabs[i]);label.setGravity(Gravity.CENTER);
   label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   label.setSingleLine();label.setIncludeFontPadding(false);label.setAutoSizeTextTypeUniformWithConfiguration(8,11,1,2);
   tabButton.addView(label,-1,dp(17));pager.dock.addView(tabButton,new LinearLayout.LayoutParams(0,dp(48),1));
  }
  setContentView(pager);
 }
 String clock(int minutes){return String.format(Locale.ROOT,"%02d:%02d",minutes/60,minutes%60);}
 void edit(WatchSettings option){
  TgSession original=session();
  if(original==null||!original.canEdit())return;
  original.editing();
  boolean quiet=option==WatchSettings.QUIET,scheduled=option!=WatchSettings.WAKE;
  int[] range={quiet?1320:0,quiet?420:1439};
  LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(20),dp(10),dp(20),0);
  txt(form,scheduled?"Choose a new schedule. Times shown are suggestions.":"Turn the display on when you raise your wrist.",15,gray);
  if(scheduled)for(int i=0;i<2;i++){
   int n=i;String prefix=n==0?"From   ":"Until   ";
   Button t=button(form,prefix+clock(range[n]),()->{});
   t.setOnClickListener(v->new TimePickerDialog(this,(p,h,m)->{
    range[n]=h*60+m;t.setText(prefix+clock(range[n]));
   },range[n]/60,range[n]%60,true).show());
  }
  AlertDialog.OnClickListener send=(dialog,which)->{
   boolean on=which==AlertDialog.BUTTON_POSITIVE;
   if(on&&scheduled&&range[0]==range[1]){Toast.makeText(this,"Choose different start and end times",Toast.LENGTH_SHORT).show();return;}
   if(session()!=original||!original.requestChange(option,on,range[0],range[1]))
    Toast.makeText(this,"Setting not sent • check the connection or active transfer",Toast.LENGTH_SHORT).show();
  };
  new AlertDialog.Builder(this).setTitle(option.label).setView(form).setNeutralButton("Cancel",null)
   .setNegativeButton("Send off",send).setPositiveButton("Send on",send).show();
 }
 TextView clockNote;
 void confirmClock(){
  TgSession target=session();
  boolean paired=target!=null&&target.owner.compatible();
  boolean idle=paired&&target.canEdit();
  if(idle)target.editing();
  java.time.ZonedDateTime now=java.time.ZonedDateTime.now();
  String message=now.format(java.time.format.DateTimeFormatter.ofPattern("EEE, dd MMM yyyy · HH:mm:ss"))+"\n"+now.getZone().getId()+"\n\n";
  AlertDialog.Builder prompt=new AlertDialog.Builder(this).setTitle("Watch date & time");
  if(!paired)message+="Connect your paired watch first.";
  else if(!idle)message+=target.change!=null?target.waitNote():"Finish watch setup or the current transfer first.";
  else{
   message+="Experimental • set this Optimus 2 Pro to the phone’s current local time and date. Check both on the watch after sending.";
   prompt.setPositiveButton("Send now",(dialog,i)->{
    if(target!=session()||target.owner!=WatchLink.current||!target.requestChange(null,false,0,0)){
     Toast.makeText(this,"Clock not sent • check the connection or active transfer.",Toast.LENGTH_SHORT).show();return;
    }

   });
  }
  prompt.setMessage(message).setNegativeButton(idle?"Cancel":"Close",null).show();
 }
 void settingsPanel(){
  LinearLayout box=section(plum);
  txt(box,"Watch faces",21,paper);
  LinearLayout samples=horizontal(box);
  FaceStore previews=new FaceStore(this);
  for(int id:new int[]{5,51,22}){
   View art=previews.new Live(id,false);
   art.setContentDescription("Preview "+Signature.names[id]);
   art.setOnClickListener(v->new FaceStore(this).showLive(id));
   LinearLayout.LayoutParams tile=new LinearLayout.LayoutParams(0,dp(94),1);
   tile.setMargins(dp(4),0,dp(4),dp(6));samples.addView(art,tile);
  }
  LinearLayout design=actions(box);
  button(design,"Watch face studio",studio::open);
  button(design,"Face store",()->new FaceStore(this).open());split(design);
  box=section(dusk);txt(box,"Style & clock",20,paper);
  button(box,"Watch date & time",this::confirmClock);
  button(box,"Preview animation",()->{
   MotionRing demo=new MotionRing(this);
   android.widget.FrameLayout frame=new android.widget.FrameLayout(this);
   frame.addView(demo,new android.widget.FrameLayout.LayoutParams(dp(76),dp(96),Gravity.CENTER));
   AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Motion preview").setView(frame).setPositiveButton("Close",null).show();
   demo.set(MotionRing.ACTIVE);
   demo.postDelayed(()->{if(dialog.isShowing())demo.set(MotionRing.DONE);},1500);
  });
  clockNote=txt(box,"Clock sync • disconnected",14,gray);
  Switch black=toggle();black.setText("AMOLED black");black.setSaveEnabled(false);
  black.setChecked(getSharedPreferences("ui",0).getBoolean("amoled",false));
  box.addView(black,-1,-2);
  black.setOnClickListener(v->{getSharedPreferences("ui",0).edit().putBoolean("amoled",black.isChecked()).apply();recreate();});
  button(box,"Daily step goal",this::chooseGoal);
  Switch reduce=toggle();reduce.setText("Reduce motion");reduce.setSaveEnabled(false);
  reduce.setChecked(reduceMotion);box.addView(reduce,-1,-2);
  reduce.setOnClickListener(v->{
   reduceMotion=reduce.isChecked();
   getSharedPreferences("ui",0).edit().putBoolean("reduceMotion",reduceMotion).apply();
   connectionRing.restart();syncRing.restart();
   if(reduceMotion)face.stopMotion();
  });
  box=section(iris);
  cancelChange=button(box,"Cancel pending change",()->{
   TgSession s=session();if(s!=null)s.dropChange("Cancelled • not sent");
  });
  cancelChange.setVisibility(View.GONE);
  txt(box,"Display & focus",21,-1);
  settingText=txt(box,"Waiting for your watch",15,accent);
  txt(box,"Experimental controls. Only Send on or Send off changes your watch. Check each change on the watch.",14,gray);
  for(WatchSettings option:WatchSettings.values()){
   if(option==WatchSettings.OXYGEN){
    box=section(dusk);txt(box,"Health monitoring",21,-1);
    txt(box,"Hourly tracking may use more battery. Read stored results in Fitness after wearing the watch.",14,gray);
   }
   Button row=button(box,option.label,()->edit(option));
   row.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);row.setPadding(dp(16),0,dp(16),0);
   row.setCompoundDrawablesWithIntrinsicBounds(0,0,R.drawable.forward,0);
   row.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x38d8baff),shape(0x12ffffff,14),null));
   settingButtons.add(row);
  }
  box=section(plum);txt(box,"On the watch",21,-1);
  txt(box,"Display & language",16,accent);
  txt(box,"Open the watch gear menu for brightness, display and language. Aura cannot read their current values.",14,gray);
  txt(box,"Clock, games & weather",16,accent);
  txt(box,"Use Device → Weather sync for temperature alerts. Open the clock and games on the watch.",14,gray);
  button(box,"Phone & calling",()->{select(0);dashboard.device(true);});
  button(box,"Test watch alert",()->{
   select(2);pager.screens[2].post(()->pager.screens[2].fullScroll(View.FOCUS_DOWN));
  });
 }
 LinearLayout section(int color){
  LinearLayout box=new LinearLayout(this);box.setOrientation(1);
  box.setBackground(shape(color==plum?Violet.RAISED:dusk,22));
  int space=getResources().getConfiguration().screenWidthDp<360?12:16;
  box.setPadding(dp(space),dp(13),dp(space),dp(13));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);sheets[group].addView(box,p);return box;
 }
 TextView txt(LinearLayout box,String s,int size,int color){
  TextView t=new TextView(this);t.setTextSize(size>=21?size-1:size);t.setLineSpacing(dp(1),1.04f);t.setTextColor(color==-1?paper:color);if(size>=21)t.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));t.setText(s);t.setPadding(0,dp(4),0,dp(5));box.addView(t);return t;
 }
 Button button(LinearLayout box,String label,Runnable action){
  Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setStateListAnimator(null);b.setElevation(0);
  boolean primary=label.equals("Connect now")||label.startsWith("Install animation")||label.equals("Send animation")||label.equals("Save analog video")||label.startsWith("Apply to ID ")||label.equals("Watch face studio")||label.equals("Send to watch")||label.equals("Refresh")||label.startsWith("Sync ")||label.startsWith("Connect •")||label.startsWith("Scan for")||label.startsWith("Read watch")||label.startsWith("Send test")||label.startsWith("Pair ")||label.startsWith("Turn on");
  boolean stop=label.startsWith("Delete & reinstall ID ")||label.startsWith("Stop ")||label.startsWith("Disable ");
  int[][] states={{-android.R.attr.state_enabled},{}};
  b.setTextColor(new android.content.res.ColorStateList(states,new int[]{0xffaca5b4,primary?Violet.INK:stop?0xffffbac1:0xfff1eaff}));
  android.graphics.drawable.StateListDrawable fill=new android.graphics.drawable.StateListDrawable();
  fill.addState(states[0],shape(0x14ffffff,16));
  fill.addState(states[1],shape(primary?accent:stop?0x16ff8595:0x0fffffff,24));
  b.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));b.setLetterSpacing(0);b.setTextSize(15);
  b.setBackgroundTintList(null);
  b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x40d8baff),fill,null));
  b.setPadding(dp(10),dp(6),dp(10),dp(6));b.setMinimumHeight(dp(48));b.setMinHeight(dp(48));
  LinearLayout.LayoutParams layout=new LinearLayout.LayoutParams(-1,-2);layout.setMargins(0,dp(5),0,dp(5));
  b.setOnClickListener(v->action.run());box.addView(b,layout);return b;
 }
 public void onCreate(Bundle b){
  super.onCreate(b);reduceMotion=getSharedPreferences("ui",0).getBoolean("reduceMotion",false);studio=new DialStudio(this);photos=new PhotoFaces(this);motionInstall=new MotionInstaller(this);
  if(getSharedPreferences("ui",0).getBoolean("amoled",false)){ink=0xff000000;dusk=iris=grape=0xff101014;}
  getWindow().setStatusBarColor(ink);getWindow().setNavigationBarColor(ink);
  navigation();
  tgPanel();group=1;healthPanel();finderPanel();group=2;alertPanel();group=3;settingsPanel();group=0;
  audio=new AudioPanel(this);group=4;
  LinearLayout card=section(dusk);
  txt(card,"Watch compatibility",21,paper);
  button(card,"Explore watches",()->{
   if(checking!=null||launching){status.setText("Finish watch setup first");return;}
   if(scan!=null){stop();status.setText("Scan paused");}
   explorer.open();
  });
  button(card,"Lower button test",()->lowerTest=new ButtonLab(this));
  txt(card,"Standard BLE • battery, manufacturer, model and firmware when available",14,gray);
  txt(card,"Fastrack • full connection",20,paper);
  txt(card,"FT_A9504   /   FT_38153",14,gray);
  status=txt(card,"Ready to scan nearby devices",15,accent);
  signal=txt(card,"",17,-1);signal.setVisibility(View.GONE);
  info=txt(card,"Select your paired watch. Connection stays active in the background. Use Disconnect to end it.",14,gray);
  pairing=txt(card,"",16,accent);pairing.setVisibility(View.GONE);
  pair=button(card,"Pair with Android",()->{});pair.setVisibility(View.GONE);
  listen=button(card,"Start 40 s comparison",this::subscribe);
  listen.setVisibility(View.GONE);
  copy=button(card,"Copy BLE report",()->{
   String text="Aura Wear 0.1.66\n"+(session()==null?tgText.getText():session().summary())+"\n"+alertText.getText()+"\n"+audio.output.getText()+"\n"+signal.getText()+"\n"+status.getText()+"\n"+info.getText()+"\n"+pairing.getText()+"\n"+detail.getText();
   getSystemService(android.content.ClipboardManager.class).setPrimaryClip(android.content.ClipData.newPlainText("BLE report",text));
   Toast.makeText(this,"Report copied",Toast.LENGTH_SHORT).show();
  });
  copy.setVisibility(View.GONE);
  detail=txt(card,"",13,gray);detail.setTypeface(android.graphics.Typeface.MONOSPACE);detail.setVisibility(View.GONE);
  txt(card,"Filter by watch name or address ending. Optional: last 4 MAC digits from Watch → About. Helps find unnamed devices. Confirm the watch before connecting.",13,gray);
  hint=new EditText(this);hint.setHint("Last 4 • optional");hint.setSingleLine(true);hint.setSaveEnabled(false);
  hint.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(4)});
  hint.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  card.addView(hint);
  button(card,"Scan for watch",()->requestPower(true));
  list=new LinearLayout(this);list.setOrientation(1);card.addView(list);
  button(card,"Stop scan & disconnect Aura",()->{close();status.setText(checking==null?"Idle":"BLE closed • Android pairing may continue");});
  LinearLayout keys=section(iris);
  txt(keys,"Phone input test (separate)",21,-1);
  txt(keys,"Start the test, then press the watch button or turn the crown. Keep this screen open. Phone keys can also appear. Try volume up as a control.",15,gray);
  Button toggle=button(keys,"Start test",()->{});
  toggle.setOnClickListener(v->{monitor=!monitor;toggle.setText(monitor?"Stop test":"Start test");if(monitor){count=0;events.setText("Listening for Android input…");}});
  events=txt(keys,"No events yet",15,accent);
  txt(keys,"Only input delivered to this screen is visible. A silent test is inconclusive. Reports are copied only on request.",14,gray);
  dashboard=new Dashboard(this,sheets[0]);if(b!=null&&b.getBoolean("devicePage"))dashboard.device(true);refreshHealth();select(b==null?0:b.getInt("tab"));
  adapter=getSystemService(BluetoothManager.class).getAdapter();
  if(b!=null){
   prompt.pending=b.getInt("powerRequest");prompt.asked=b.getBoolean("powerAsked");prompt.scan=b.getBoolean("powerScan");
  }
 }
 void log(String s){
  String old=count==0?"":events.getText().toString();
  events.setText("#"+(++count)+"  "+s+"\n"+old.substring(0,Math.min(260,old.length())));
 }
 public boolean dispatchKeyEvent(KeyEvent e){
  if(monitor && e.getAction()==0 && e.getRepeatCount()==0)log(KeyEvent.keyCodeToString(e.getKeyCode())+" • input "+e.getDeviceId());
  return super.dispatchKeyEvent(e);
 }
 public boolean dispatchGenericMotionEvent(MotionEvent e){
  if(monitor && e.getAction()==MotionEvent.ACTION_SCROLL)log("Scroll "+(e.getAxisValue(MotionEvent.AXIS_SCROLL)+e.getAxisValue(MotionEvent.AXIS_VSCROLL))+" • input "+e.getDeviceId());
  return super.dispatchGenericMotionEvent(e);
 }
 boolean allowed(){return checkSelfPermission(BLUETOOTH_SCAN)==0 && checkSelfPermission(BLUETOOTH_CONNECT)==0;}
 public void onRequestPermissionsResult(int id,String[] p,int[] r){
  super.onRequestPermissionsResult(id,p,r);
  if(id==PhotoFaces.CAMERA){photos.permission();return;}
  if(id==QrSetup.CAMERA){
   if(checkSelfPermission(CAMERA)==0)qr.camera();else qr.note("Camera denied • use QR image");
   return;
  }
  if(id==BluetoothPrompt.NEARBY){
   if(!allowed()){powerOff("Allow Nearby devices in app settings.");return;}
   prompt.result(true);
   if(foreground){audio.start();ui.removeCallbacks(checkPower);ui.post(checkPower);}
   return;
  }
  if(id==18)return;audio.start();if(id==19)return;if(allowed())start();else status.setText("Allow Nearby devices to scan.");
 }
 void stop(){
  ScanCallback old=scan;scan=null;
  if(old!=null)try{scanner.stopScan(old);}catch(RuntimeException ignored){}
 }
 void close(){qr.target=null;ui.removeCallbacks(checkPower);prompt.handled=true;ui.removeCallbacks(openWatch);launching=false;WatchLink.cancel();detach();}
 void detach(){
  finderReset();endSignal();
  getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  pair.setVisibility(View.GONE);subscriptions.clear();pending=null;began=-1;listen.setVisibility(View.GONE);stop();BluetoothGatt g=link;link=null;reads.clear();standardRead=null;readingStandard=false;
  trial=null;showTg();
 }
 void found(BluetoothDevice d,String advertised,int source){
  String cached=d.getName();
  String n=Fastrack.matches(advertised)?advertised:cached;
  boolean exact=Fastrack.matches(n);
  boolean accept=Report.accept(suffix,d.getAddress(),advertised,cached);

  if(source==3){
   boolean changed=live.add(d);
   if(advertised==null && changed)unnamed.add(d);
   if(advertised!=null)changed|=unnamed.remove(d);
   if(accept)changed|=matched.add(d);
   if(changed)summary();
  }
  if(!accept)return;
  if(!exact)n="Suffix match";

  if(source==1 && d.getType()==BluetoothDevice.DEVICE_TYPE_CLASSIC)return;
  if(!seen.add(n,d,source))return;
  list.removeAllViews();
  for(String name:seen.groups.keySet()){
   List<BluetoothDevice> options=seen.ordered(name);
   String known=savedAddress();
   options.sort(Comparator.comparingInt(device->device.getAddress().equals(known)?0:1));
   txt(list,Fastrack.source(seen.groups.get(name).get(options.get(0)))+(name.equals("SUFFIX MATCH")?" • identity unverified":""),14,accent);
   button(list,"Connect • "+name,()->connect(options.get(0),1,name));
   if(options.size()>1){
    txt(list,"Same name on "+options.size()+" addresses. Try the first, then another if needed.",14,gray);
    for(int k=1;k<options.size();k++){
     int pos=k;
     txt(list,Fastrack.source(seen.groups.get(name).get(options.get(pos))),14,accent);
     button(list,"Try alternate BLE address "+(pos+1),()->connect(options.get(pos),pos+1,name));
    }
   }
  }
 }
 void start(){
  if(checking!=null){status.setText("Waiting for Android pairing");return;}
  pairing.setText("");pairing.setVisibility(View.GONE);profile=null;hideReport();close();list.removeAllViews();seen.groups.clear();signal.setText("");signal.setVisibility(View.GONE);live.clear();matched.clear();unnamed.clear();summary();
  suffix=hint.getText().toString().trim();
  if(!suffix.isEmpty()&&!suffix.matches("[a-fA-F0-9]{4}")){hint.setError("Use 4 hex digits or leave blank");return;}
  hint.clearFocus();
  if(!allowed()){requestPermissions(new String[]{BLUETOOTH_SCAN,BLUETOOTH_CONNECT},1);return;}
  try{
   if(adapter==null||!adapter.isEnabled()||(scanner=adapter.getBluetoothLeScanner())==null){status.setText("Turn Bluetooth on and retry.");return;}
   for(BluetoothDevice d:adapter.getBondedDevices())found(d,null,1);
   for(BluetoothDevice d:getSystemService(BluetoothManager.class).getConnectedDevices(BluetoothProfile.GATT))found(d,null,2);
   status.setText("Scanning for 25 seconds…");
   ScanCallback cb=new ScanCallback(){
    public void onScanResult(int type,ScanResult r){
     if(scan==this)try{found(r.getDevice(),r.getScanRecord()==null?null:r.getScanRecord().getDeviceName(),3);}catch(SecurityException ex){stop();status.setText("Check Nearby devices permission.");}
    }
    public void onScanFailed(int code){if(scan==this){stop();status.setText("Scan error "+code+". Try again later.");}}
   };
   scan=cb;scanner.startScan(null,new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),cb);
   ui.postDelayed(()->{if(scan==cb){stop();status.setText(live.isEmpty()?"No live BLE results":matched.isEmpty()?"BLE active • no live watch match":"Live candidate found • check below");}},25000);
  }catch(RuntimeException e){close();status.setText("Bluetooth unavailable. Retry.");}
 }
 void hideReport(){copy.setVisibility(View.GONE);detail.setVisibility(View.GONE);detail.setText("");}
 void connect(BluetoothDevice d,int number,String name){connect(d,number,name,false);}
 void connect(BluetoothDevice d,int number,String name,boolean automatic){
  if(launching||(WatchLink.current!=null&&d.equals(WatchLink.current.watch)))return;
  if(checking!=null){status.setText("Waiting for Android pairing");return;}
  pairing.setText("");pairing.setVisibility(View.GONE);profile=null;hideReport();
  close();signal.setText("");signal.setVisibility(View.GONE);trial=null;status.setText("Connecting over BLE…");info.setText(name+" • option "+number);
  try{
   launching=true;list.removeAllViews();tgText.setText("Connecting to "+name+"…");
   WatchLink.begin(this,d,name+(automatic?" • automatic":" • option "+number),automatic);
  }catch(RuntimeException ex){close();status.setText("Connection unavailable");}
 }
 void queue(BluetoothGatt g,int service,int id){
  BluetoothGattService s=g.getService(uuid(service));if(s==null){info.append(id==0x2a19?"\nStandard battery service absent":"\nStandard device info absent");return;}
  BluetoothGattCharacteristic c=s.getCharacteristic(uuid(id));if(c!=null && (c.getProperties()&2)!=0)reads.add(c);else info.append(id==0x2a19?"\nBattery unavailable":"\nFirmware unavailable");
 }
 UUID uuid(int n){return UUID.fromString("0000"+Integer.toHexString(n)+"-0000-1000-8000-00805f9b34fb");}
 BluetoothGattCharacteristic standardRead;boolean readingStandard;
 void next(BluetoothGatt g){
  try{while(!reads.isEmpty()){BluetoothGattCharacteristic item=reads.remove();
   if(g.readCharacteristic(item)){
    standardRead=item;
    ui.postDelayed(()->{if(link==g&&standardRead==item){standardRead=null;reads.clear();info.append("\nStandard read timed out");next(g);}},4000);
    return;
   }info.append("\nRead request rejected");}}catch(RuntimeException ex){info.append("\nRead interrupted");}
  if(WatchLink.current!=null&&WatchLink.current.gatt==g&&readingStandard){readingStandard=false;WatchLink.current.busy=false;standardRead=null;}
  if(!info.getText().toString().contains("\n"))info.append("\nNo standard values readable.");
  if(g.getService(uuid(0x27f0))!=null && g.getService(uuid(0x2760))!=null){
   profile=detail.getText().toString();
   offer(g);
   detail.setText("Optional comparison. Four 10 s phases: idle, button, crown, then Find Phone (may ring). Skip if unavailable. Keep Aura visible.\n"+profile);
   holdLink();finderReady();showTg();
   if(tab==4&&pair.getVisibility()!=View.VISIBLE&&checking==null)select(0);
  }else{close();status.setText("Profile mismatch • link closed");}
 }
  Button pair;
 TextView pairing;
 BluetoothDevice checking;
 long requested;
 BondCheck progress;
 void showPairing(String message){
  pairing.setVisibility(View.VISIBLE);pairing.setText(message);
 }
 void offer(BluetoothGatt g){
  try{
   BluetoothDevice d=g.getDevice();
   if(d.getBondState()==BluetoothDevice.BOND_BONDED){showPairing("Android paired");return;}
   if(qr.selected(d)&&checking==null){requestBond(d);return;}
   showPairing("Android pairing available • optional");
   pair.setVisibility(View.VISIBLE);
   pair.setOnClickListener(v->{
    if(link!=g||checking!=null)return;
    String address=d.getAddress();
    String ending=address.substring(address.length()-5);
    new AlertDialog.Builder(this).setTitle("Pair with this watch?")
     .setMessage(info.getText().toString().split("\n")[0]+"\nBluetooth address ends "+ending+"\n\nOnly continue for your own watch. Android may save a Bluetooth bond. Check any prompts on both devices.")
     .setNegativeButton("Cancel",null).setPositiveButton("Pair",(dialog,which)->{
      if(link==g&&checking==null)requestBond(d);
     }).show();
   });
  }catch(SecurityException e){showPairing("Nearby devices permission required");}
 }
 void requestBond(BluetoothDevice d){
  pair.setVisibility(View.GONE);listen.setVisibility(View.GONE);
  try{
   int state=d.getBondState();
   if(state==BluetoothDevice.BOND_NONE&&!d.createBond()){finishCheck("Android did not start pairing");return;}
   checking=d;requested=SystemClock.elapsedRealtime();progress=new BondCheck();
   status.setText("Checking Android pairing…");
   showPairing("Check phone and watch for a pairing prompt");
   poll.run();
  }catch(RuntimeException e){finishCheck("Pairing unavailable • check Bluetooth permissions");}
 }
 final Runnable poll=new Runnable(){
  public void run(){
   if(checking==null)return;
   try{
    if(!adapter.isEnabled()){finishCheck("Bluetooth is off");return;}
    String result=progress.update(checking.getBondState(),SystemClock.elapsedRealtime()-requested);
    if(result!=null){finishCheck(result);return;}
    ui.postDelayed(this,500);
   }catch(RuntimeException ex){finishCheck("Unable to check pairing");}
  }
 };
 void finishCheck(String result){
  if(!result.equals("Android paired"))qr.target=null;
  checking=null;ui.removeCallbacks(poll);showPairing(result);
  if(link!=null&&WatchLink.current!=null){holdLink();WatchLink.current.setup(link);return;}
  status.setText("Pairing check ended • check BLE status");
 }
 protected void onDestroy(){if(motionInstall!=null)motionInstall.cancel();if(photos!=null)photos.close();ui.removeCallbacks(poll);checking=null;super.onDestroy();}
 Trial trial;
 Button listen;
 String profile;
 long began=-1;
 final ArrayDeque<BluetoothGattDescriptor> subscriptions=new ArrayDeque<>();
 BluetoothGattDescriptor pending;
 void subscribe(){
  BluetoothGatt g=link;
  if(g==null||WatchLink.current==null||WatchLink.current.busy||WatchLink.current.frame!=null||(session()!=null&&session().active))return;
  pair.setVisibility(View.GONE);listen.setVisibility(View.GONE);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  WatchLink.current.busy=true;refreshHealth();trial=new Trial();
  for(BluetoothGattService svc:g.getServices())for(BluetoothGattCharacteristic ch:svc.getCharacteristics()){
   String id=Report.id(ch.getUuid());
   if(!Trial.supported(Report.id(svc.getUuid()),id)||(ch.getProperties()&16)==0)continue;
   BluetoothGattDescriptor d=ch.getDescriptor(uuid(0x2902));
   trial.state.put(id,d==null?"no CCCD":"queued");
   if(d!=null)subscriptions.add(d);
  }
  advance(g);
 }
 void advance(BluetoothGatt g){
  status.setText("Enabling watch notifications…");
  while(!subscriptions.isEmpty()){
   BluetoothGattDescriptor d=subscriptions.remove();
   String id=Report.id(d.getCharacteristic().getUuid());
   try{
    if(g.setCharacteristicNotification(d.getCharacteristic(),true)){
     byte[] value=BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE;
     boolean ok;
     if(Build.VERSION.SDK_INT>=33)ok=g.writeDescriptor(d,value)==0;
     else ok=d.setValue(value)&&g.writeDescriptor(d);
     if(ok){
      pending=d;trial.state.put(id,"pending");renderTrial();
      ui.postDelayed(()->{if(link==g&&pending==d&&trial!=null){trial.state.put(id,"timeout");renderTrial();close();status.setText("Subscription timed out");}},8000);
      return;
     }
    }
   }catch(RuntimeException ignored){}
   trial.state.put(id,"failed");
  }
  renderTrial();
  if(!trial.state.containsValue("on")){close();status.setText("No channel enabled • copy report");return;}
  began=SystemClock.elapsedRealtime();findViewById(android.R.id.content).post(()->{if(link==g)pager.screens[4].scrollTo(0,0);});tick(g);
 }
 void renderTrial(){detail.setText(trial.render()+"\n\n"+profile);}
 void tick(BluetoothGatt g){
  if(link!=g||trial==null)return;
  long ms=SystemClock.elapsedRealtime()-began;
  if(learning!=null){learnTick(ms);if(learning!=null)ui.postDelayed(()->tick(g),150);return;}
  if(ms>=Trial.duration){renderTrial();began=-1;trial=null;WatchLink.current.busy=false;refreshHealth();getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);status.setText("40 s complete • BLE connected");return;}
  status.setText(Trial.prompts[(int)(ms/10000)]+" • "+(10-ms%10000/1000)+" s");
  renderTrial();ui.postDelayed(()->tick(g),200);
 }
 void countEvent(BluetoothGatt g,BluetoothGattCharacteristic ch){
  long t=SystemClock.elapsedRealtime();
  ui.post(()->{if(link==g&&began>=0&&Trial.supported(Report.id(ch.getService().getUuid()),Report.id(ch.getUuid())))trial.record(Report.id(ch.getUuid()),learning==null?t-began:(t-began)*4/3);});
 }
 final BluetoothGattCallback callback=new BluetoothGattCallback(){
  public void onDescriptorWrite(BluetoothGatt g,BluetoothGattDescriptor d,int code){
   ui.post(()->{if(link!=g||pending!=d||trial==null)return;pending=null;trial.state.put(Report.id(d.getCharacteristic().getUuid()),code==0?"on":"error "+code);advance(g);});
  }
  public void onCharacteristicChanged(BluetoothGatt g,BluetoothGattCharacteristic ch){countEvent(g,ch);}
  public void onCharacteristicChanged(BluetoothGatt g,BluetoothGattCharacteristic ch,byte[] ignored){countEvent(g,ch);}
  public void onServicesDiscovered(BluetoothGatt g,int code){ui.post(()->{
   if(link!=g)return;
   if(code!=0){close();status.setText("Service error "+code);return;}
   info.append(" • "+g.getServices().size()+" BLE services");
   StringBuilder report=new StringBuilder();
   for(BluetoothGattService service:g.getServices()){
    report.append("Service ").append(Report.id(service.getUuid())).append("\n");
    for(BluetoothGattCharacteristic ch:service.getCharacteristics()){
     report.append("  ").append(Report.id(ch.getUuid())).append("  ").append(Report.properties(ch.getProperties())).append("\n");
    }
   }
   detail.setText(report.toString());detail.setVisibility(View.VISIBLE);copy.setVisibility(View.VISIBLE);
   WatchLink w=WatchLink.current;
   if(w!=null&&w.gatt==g&&w.tg==null&&!w.busy){
    readingStandard=w.busy=true;
    queue(g,0x180f,0x2a19);queue(g,0x180a,0x2a26);
   }
   next(g);
  });}
  public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic c,int code){read(g,c,c.getValue(),code);}
  public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic c,byte[] value,int code){read(g,c,value,code);}
  void read(BluetoothGatt g,BluetoothGattCharacteristic c,byte[] v,int code){ui.post(()->{
   if(link!=g)return;
   if(standardRead!=c)return;standardRead=null;
   if(code==0 && v!=null && v.length>0){
    if(c.getUuid().equals(uuid(0x2a19))){if((v[0]&255)<=100)info.append("\nBattery   "+(v[0]&255)+"%");}
    else info.append("\nFirmware   "+new String(v,0,Math.min(36,v.length)).replaceAll("[^ -~]",""));
   }else info.append("\nRead failed • status "+code);
   next(g);
  });}
 };
 void ended(String reason){
  launching=false;detach();status.setText(reason);tgText.setText(reason);
 }
 void present(WatchLink s){
  if(WatchLink.current!=s)return;
  launching=false;
  if(link!=null&&link==s.gatt&&stats!=null)return;
  detach();status.setText(s.message);info.setText(s.label);
  if(s.stats==null){showTg();return;}
  link=s.gatt;profile=null;
  callback.onServicesDiscovered(link,0);
 }
 protected void onStart(){
  super.onStart();WatchLink.screen=this;audio.start();
  launching=false;
  if(WatchLink.current!=null)present(WatchLink.current);
  else if(!WatchLink.last.isEmpty())status.setText(WatchLink.last);
 }
 protected void onStop(){
  qr.cancel();explorer.close();prompt.leave();ui.removeCallbacks(openWatch);preview.stop();audio.stop();
  if(WatchLink.screen==this){
   WatchLink.screen=null;
   if(WatchLink.current!=null&&!WatchLink.current.dial.active())WatchLink.current.busy=false;
  }
  if(scan!=null)status.setText("Scan paused • scan again");
  detach();super.onStop();
 }
 protected void onSaveInstanceState(Bundle out){
  out.putBoolean("devicePage",dashboard!=null&&dashboard.home.getVisibility()!=View.VISIBLE);
  super.onSaveInstanceState(out);out.putInt("tab",tab);
  out.putInt("powerRequest",prompt.pending);out.putBoolean("powerAsked",prompt.asked);out.putBoolean("powerScan",prompt.scan);
  out.putString("bondLabel",pairing.getText().toString());
  out.putParcelable("checking",checking);out.putLong("requested",requested);
  out.putString("summary",status.getText()+" — "+info.getText());
 }
 protected void onRestoreInstanceState(Bundle saved){
  super.onRestoreInstanceState(saved);
  if(WatchLink.current!=null)return;
  status.setText("Previous session • scan again");
  info.setText(saved.getString("summary",""));
  String label=saved.getString("bondLabel","");
  if(!label.isEmpty()){pairing.setVisibility(View.VISIBLE);pairing.setText(label);}
  checking=saved.getParcelable("checking");
  if(checking!=null){requested=saved.getLong("requested");progress=new BondCheck();poll.run();}
 }
}
