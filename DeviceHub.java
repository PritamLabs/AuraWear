package in.aurawear.lab;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;

/** A single entry point for the connected watch, including offline setup. */
final class DeviceHub {
 final Main a;
 final Dashboard d;
 final WristTools tools;
 final LinearLayout alerts;
 final Switch[] toggles=new Switch[3];
 final TextView[] notes=new TextView[3];
 static final String[] names={"Device notifications","Quick replies","Weather sync"};
 static final String[] keys={"notify","replies","weather"};
 final String[] explain={
  "Shows app names and a generic alert on this watch. Message text stays off the watch. Choose apps below.",
  "Choose a saved reply on this phone for an active message notification. Review the recipient and confirm each send. No automatic replies.",
  "Shares the temperature from one weather app’s notification as a watch alert. No location or Internet permission. The built-in weather widget is separate."};
 int dp(int n){return a.dp(n);}
 DeviceHub(Dashboard dashboard){
  d=dashboard;a=d.a;tools=new WristTools(d);
  LinearLayout panel=new LinearLayout(a);panel.setOrientation(1);
  d.device.addView(panel,3,new LinearLayout.LayoutParams(-1,-2));
  gallery(panel);
  heading(panel,"Alerts");
  alerts=d.column(panel);alerts.setBackground(a.panel(0xff211a30,0xff191421,0x27c7a2ff,21));
  int[] icons={R.drawable.alerts,R.drawable.chat,R.drawable.cloud};
  for(int k=0;k<3;k++){
   final int i=k;LinearLayout row=a.horizontal(alerts);d.inset(row,10,6);row.setMinimumHeight(dp(67));
   d.icon(row,icons[k],38,7);
   LinearLayout title=d.column(row);d.weight(title);title.setPadding(dp(7),0,dp(3),0);
   d.label(title,names[k],16,a.paper);notes[k]=d.label(title,"",12,a.gray);
   Switch toggle=toggles[k]=a.toggle();toggle.setContentDescription("Enable "+names[k]);toggle.setSaveEnabled(false);
   row.addView(toggle,-2,-2);toggle.setOnClickListener(v->{refresh();setup(i);});
   row.setOnClickListener(v->setup(i));row.setContentDescription(names[k]+" settings");
   if(i<2){
    View rule=new View(a);rule.setBackgroundColor(0x1ed9baff);
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.leftMargin=dp(54);lp.rightMargin=dp(12);alerts.addView(rule,lp);
   }
  }
  heading(panel,"Device features");
  LinearLayout grid=a.horizontal(panel);grid.setGravity(Gravity.TOP);
  String[] labels={"Edit multisport","My alarms","Event reminders"};
  int[] glyphs={R.drawable.run,R.drawable.clock,R.drawable.calendar};
  for(int i=0;i<3;i++){
   int k=i;LinearLayout item=d.column(grid);item.setGravity(Gravity.CENTER_HORIZONTAL);d.inset(item,3,9);
   item.setBackground(a.panel(0xff302343,0xff1e182b,Violet.LINE,19));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(i==0?0:dp(3),0,i==2?0:dp(3),0);item.setLayoutParams(lp);
   d.icon(item,glyphs[i],40,6);
   TextView caption=d.label(item,labels[i],14,a.paper);caption.setGravity(Gravity.CENTER);
   caption.setMinHeight(dp(42));item.setOnClickListener(v->{if(k==0)tools.editSports();else tools.schedule(k==2);});
  }
  ((LinearLayout.LayoutParams)grid.getLayoutParams()).bottomMargin=dp(14);
 }
 void heading(LinearLayout panel,String text){
  TextView v=d.label(panel,text,17,Violet.BRIGHT);v.setPadding(dp(4),dp(15),0,dp(10));v.setTypeface(Typeface.create("sans-serif-medium",0));
 }
 void gallery(LinearLayout panel){
  LinearLayout box=a.horizontal(panel);box.setBackground(a.panel(0xff1a1327,0xff473076,0x40cfb1ff,23));
  box.setClipToOutline(true);box.setPadding(dp(16),0,dp(8),0);
  LinearLayout body=d.column(box);d.weight(body);d.inset(body,0,12);
  TextView title=d.label(body,"Find your watch face",21,a.paper);title.setTypeface(Typeface.DEFAULT_BOLD);
  d.label(body,MotionTheme.GALLERY.length+" Aura designs",14,a.gray);
  Button open=a.button(body,"Explore now",()->new FaceStore(a).open());
  open.setBackground(a.shape(Violet.ACCENT,24));open.setTextColor(Violet.INK);open.setMinimumWidth(0);
  FrameLayout stack=new FrameLayout(a);box.addView(stack,dp(106),dp(166));
  FaceStore previews=new FaceStore(a);
  int[] ids={0,MotionTheme.FIRST,38};
  for(int i=0;i<3;i++){
   FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(dp(84),dp(84));
   lp.leftMargin=dp(i==1?2:19);lp.topMargin=dp(-46+87*i);
   View live=previews.new Live(ids[i],false);live.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   stack.addView(live,lp);
  }
  stack.setOnClickListener(v->open.performClick());stack.setContentDescription("Explore watches and faces");
 }
 void openAlerts(){a.pager.screens[0].post(()->a.pager.screens[0].smoothScrollTo(0,((View)alerts.getParent()).getTop()+alerts.getTop()-dp(50)));}
 SharedPreferences store(){
  WatchLink w=WatchLink.current;
  if(w!=null&&w.compatible()&&a.session()==w.tg)return w.syncPrefs;
  String saved=a.savedAddress();return saved.isEmpty()?null:a.getSharedPreferences("automation."+saved,0);
 }
 boolean granted(){
  try{return a.getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(a,Relay.class));}
  catch(RuntimeException ex){return false;}
 }
 void refresh(){
  SharedPreferences p=store();boolean access=Relay.instance!=null;
  for(int i=0;i<3;i++){
   boolean enabled=p!=null&&p.getBoolean(keys[i],false);
   toggles[i].setChecked(enabled&&access);
   Main.changed(notes[i],enabled&&!access?"Needs notification access":enabled?(i==0?"App names only":i==1?"Reply from phone":"Temperature alerts"):
    i==0?"Choose apps":i==1?"Edit saved replies":"Choose weather app");
  }
 }
 void settings(){
  try{a.startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}
  catch(RuntimeException e){a.studio.note("Open Notification access in Android Settings");}
 }
 void configure(SharedPreferences p,int k,boolean on){
  if(p==null||p!=store()){a.studio.note("Connect your watch first");return;}
  p.edit().putBoolean(keys[k],on).apply();
  if(Relay.instance!=null)Relay.instance.reset();
  refresh();
  if(on&&!granted())settings();
  else if(on&&Relay.instance==null){
   try{Relay.requestRebind(new ComponentName(a,Relay.class));}catch(RuntimeException ignored){}
   a.studio.note("Waiting for notification access");
  }
 }
 void setup(int k){
  SharedPreferences p=store();boolean on=p!=null&&p.getBoolean(keys[k],false);
  LinearLayout box=new LinearLayout(a);box.setOrientation(1);d.inset(box,20,8);
  d.label(box,explain[k],15,a.paper);
  if(k==1){
   a.button(box,"Edit saved replies",tools::editReplies);
   if(on&&Relay.instance!=null)a.button(box,"Reply to a notification",()->Relay.chooseReply(a,p));
  }
  if(p==null)d.label(box,"Pair your Optimus 2 Pro to enable this for your watch.",14,a.accent);
  else{
   if(k==0)a.button(box,"Choose apps",()->apps(p));
   if(k==2){
    a.button(box,"Choose weather app",()->weather(p));
    if(on&&Relay.instance!=null)a.button(box,"Send current temperature",()->Relay.weatherNow(a,p));
   }
   if(!granted())d.label(box,"Android notification access lets Aura see notifications. Only enabled features use them. You can revoke access in Android Settings.",14,a.gray);
   else if(on&&Relay.instance==null)d.label(box,"Waiting for Android to connect. Check notification access if this continues.",14,a.gray);
   if(on||granted())a.button(box,"Notification access",this::settings);
  }
  ScrollView scroll=new ScrollView(a);scroll.addView(box);
  AlertDialog.Builder dialog=new AlertDialog.Builder(a).setTitle(names[k]).setView(scroll).setNegativeButton("Close",null);
  if(p!=null)dialog.setPositiveButton(on?"Turn off":"Enable",(x,i)->{
   if(on){configure(p,k,false);return;}
   if(k==2&&p.getString("weatherSource","").isEmpty()){weather(p);return;}
   if(k==0&&!p.contains("notifySet")){apps(p);return;}
   configure(p,k,true);
  });
  dialog.show();
 }
 void apps(SharedPreferences p){
  String[] list={"All apps","WhatsApp","Instagram","Telegram","Gmail"};
  Set<String> picked=p.getStringSet("notifySet",Collections.emptySet());
  boolean[] checked=new boolean[list.length];checked[0]=picked.contains("*");
  for(int i=1;i<list.length;i++)checked[i]=picked.contains(Alerts.packages[i-1]);
  new AlertDialog.Builder(a).setTitle("Watch alerts • app names only").setMultiChoiceItems(list,checked,(dialog,i,yes)->{
   checked[i]=yes;
   if(yes)for(int j=0;j<checked.length;j++)if(i==0&&j>0||i>0&&j==0){
    checked[j]=false;((AlertDialog)dialog).getListView().setItemChecked(j,false);
   }
  }).setPositiveButton("Save & enable",(dialog,i)->{
   if(store()!=p)return;Set<String> out=new HashSet<>();
   for(int j=0;j<checked.length;j++)if(checked[j])out.add(j==0?"*":Alerts.packages[j-1]);
   p.edit().putStringSet("notifySet",out).apply();configure(p,0,!out.isEmpty());
  }).setNegativeButton("Cancel",null).show();
 }
 void weather(SharedPreferences p){
  if(!granted()){new AlertDialog.Builder(a).setTitle("Weather notifications")
   .setMessage("Allow notification access, then choose an app showing a temperature in °C or °F. Only the temperature is sent to the watch.")
   .setPositiveButton("Open settings",(x,i)->settings()).setNegativeButton("Cancel",null).show();return;}
  if(Relay.instance==null){a.studio.note("Waiting for Android notification access");return;}
  Map<String,String> sources=Relay.instance.weatherApps();
  if(sources.isEmpty()){
   a.studio.note("Enable a weather notification with °C or °F on your phone, then check again.");return;
  }
  String[] pkgs=sources.keySet().toArray(new String[0]);
  new AlertDialog.Builder(a).setTitle("Enable temperature alerts from").setItems(sources.values().toArray(new String[0]),(x,k)->{
   if(p!=store())return;
   p.edit().putString("weatherSource",pkgs[k]).apply();configure(p,2,true);
   Relay.weatherNow(a,p);
  }).setNegativeButton("Cancel",null).show();
 }
}
