package in.aurawear.lab;

import android.app.*;
import android.content.*;
import android.text.InputFilter;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Phone-side shortcuts. All watch alerts are handled by the existing paired link. */
final class WristTools {
 final Dashboard d;
 final Main a;
 final SharedPreferences prefs;
 static final String[] sports={"Walk","Run","Cycle","Yoga","Strength","Swimming","Hiking","Badminton","Football","Dance","Stretch"};
 static final String[] defaults={"On my way","I’ll call you back","Can we talk later?","Thank you!","Sounds good"};
 WristTools(Dashboard dash){d=dash;a=d.a;prefs=d.prefs;}
 LinearLayout column(){
  LinearLayout b=new LinearLayout(a);b.setOrientation(1);d.inset(b,20,8);return b;
 }
 AlertDialog page(String title,LinearLayout body){
  ScrollView scroll=new ScrollView(a);scroll.addView(body);
  return new AlertDialog.Builder(a).setTitle(title).setView(scroll).setNegativeButton("Done",null).create();
 }
 void bytes(){
  LinearLayout b=column();AlertDialog dialog=page("Bytes",b);
  d.label(b,"Today at a glance",18,Violet.BRIGHT);
  DayGoals goals=d.goals;
  if(goals!=null){
   String[] labels={"Steps","Active time","Sleep"};
   for(int k=0;k<3;k++){
    int idx=k;int target=goals.targets[k],value=goals.values[k];
    String detail=value<0?"No reading today":target==0?"Goal off":value>=target?"Goal met":
      (k==0?(target-value)+" steps":d.duration(target-value))+" to goal";
    LinearLayout row=d.column(b);d.inset(row,14,10);row.setBackground(a.shape(Violet.RAISED,17));
    ((LinearLayout.LayoutParams)row.getLayoutParams()).topMargin=a.dp(8);
    d.label(row,labels[k]+"   ·   "+(value<0?"—":k==0?""+value:d.duration(value)),16,a.paper);
    d.label(row,detail,14,a.accent);
    row.setOnClickListener(v->{dialog.dismiss();d.details(idx==0?0:idx==1?5:3);});
   }
  }
  a.button(b,"See trends",()->{dialog.dismiss();a.showTrends();});
  a.button(b,"Read watch data",()->{dialog.dismiss();d.syncPicker();});
  dialog.show();
 }
 boolean[] favourite(){
  boolean[] selected=new boolean[sports.length];
  for(int k=0;k<sports.length;k++)selected[k]=prefs.getBoolean("sport."+k,k<4);
  return selected;
 }
 void editSports(){
  boolean[] favourite=favourite();
  new AlertDialog.Builder(a).setTitle("Edit multisport • Train shortcuts")
   .setMultiChoiceItems(sports,favourite,(dialog,i,b)->favourite[i]=b)
   .setPositiveButton("Save",(dialog,i)->{
    SharedPreferences.Editor e=prefs.edit();
    for(int j=0;j<sports.length;j++)e.putBoolean("sport."+j,favourite[j]);
    e.apply();a.studio.note("Updated Train shortcuts on this phone");
   }).setNegativeButton("Cancel",null).show();
 }
 void train(){
  LinearLayout b=column();AlertDialog dialog=page("Train",b);
  int sport=prefs.getInt("training",-1);
  long started=prefs.getLong("trainingStart",0);
  if(sport>=0&&sport<sports.length&&started>0){
   d.label(b,sports[sport]+"  ·  Phone timer",17,a.accent);
   Chronometer elapsed=new Chronometer(a);elapsed.setTextColor(a.paper);elapsed.setTextSize(36);
   elapsed.setBase(android.os.SystemClock.elapsedRealtime()-Math.max(0,System.currentTimeMillis()-started));
   b.addView(elapsed,-1,-2);elapsed.start();dialog.setOnDismissListener(x->elapsed.stop());
   a.button(b,"Finish session",()->{
    long time=Math.max(0,System.currentTimeMillis()-started)/1000;
    String result=sports[sport]+"   ·   "+time/60+" min "+time%60+" s\n"+LocalDate.now();
    prefs.edit().putString("recentTraining",result).remove("training").remove("trainingStart").apply();
    dialog.dismiss();train();
   });
  }else{
   d.label(b,"Pick a workout to start a timer on this phone.",14,a.gray);
   boolean[] fav=favourite();
   for(int k=0;k<sports.length;k++)if(fav[k]){
    int selected=k;
    a.button(b,sports[k],()->{
     prefs.edit().putInt("training",selected).putLong("trainingStart",System.currentTimeMillis()).apply();
     dialog.dismiss();train();
    });
   }
   a.button(b,"Edit multisport",()->{dialog.dismiss();editSports();});
  }
  String recent=prefs.getString("recentTraining","");
  if(!recent.isEmpty())d.label(b,"Last session\n"+recent,15,Violet.BRIGHT);
  a.button(b,"Watch walk mode",()->{dialog.dismiss();a.select(2);a.pager.screens[2].scrollTo(0,0);});
  dialog.show();
 }
 String[] replies(){
  String[] list=defaults.clone();
  for(int k=0;k<list.length;k++)list[k]=prefs.getString("reply."+k,list[k]);
  return list;
 }
 void editReplies(){
  String[] list=replies();
  new AlertDialog.Builder(a).setTitle("Saved replies").setItems(list,(dialog,k)->{
   EditText text=new EditText(a);text.setSingleLine();text.setText(list[k]);text.setSelectAllOnFocus(true);
   text.setFilters(new InputFilter[]{new InputFilter.LengthFilter(100)});
   new AlertDialog.Builder(a).setTitle("Edit reply").setView(text).setPositiveButton("Save",(x,i)->{
    String updated=text.getText().toString().trim();
    if(!updated.isEmpty())prefs.edit().putString("reply."+k,updated).apply();
   }).setNeutralButton("Copy",(x,i)->{
    a.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Quick reply",text.getText().toString()));
    a.studio.note("Reply copied");
   }).setNegativeButton("Cancel",null).show();
  }).setNegativeButton("Done",null).show();
 }
 void schedule(boolean event){
  SharedPreferences p=d.features.store();
  LinearLayout box=column();AlertDialog dialog=page(event?"Event reminders":"My alarms",box);
  d.label(box,"Watch alerts run while connected, including during quiet hours. Android may delay them. Keep important alarms in your phone’s Clock app.",14,a.gray);
  if(p==null){
   d.label(box,"Connect your watch once to save its schedule.",16,a.accent);
   a.button(box,"Connect now",()->{dialog.dismiss();a.connectDevice();});dialog.show();return;
  }
  List<ReminderPlan> list=ReminderPlan.load(WristSchedule.rows(p));int count=0;
  for(ReminderPlan row:list)if(event!=row.daily){
   count++;
   String time=Instant.ofEpochMilli(row.at).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern(event?"dd MMM yyyy  ·  HH:mm":"'Daily'  ·  HH:mm"));
   a.button(box,time+"\n"+row.title,()->{
    new AlertDialog.Builder(a).setTitle(row.title).setMessage(time)
     .setPositiveButton("Edit",(x,i)->{dialog.dismiss();create(event,p,row);})
     .setNeutralButton("Delete",(x,i)->{WristSchedule.change(p,row,null);dialog.dismiss();schedule(event);})
     .setNegativeButton("Cancel",null).show();
   });
  }
  if(count==0)d.label(box,event?"No saved events":"No daily alarms",16,Violet.BRIGHT);
  a.button(box,event?"Add event":"Add daily alarm",()->{dialog.dismiss();create(event,p,null);});
  dialog.show();
 }
 void create(boolean event,SharedPreferences p,ReminderPlan old){
  LocalDateTime base=old==null?LocalDateTime.now().plusMinutes(5):LocalDateTime.ofInstant(Instant.ofEpochMilli(old.at),ZoneId.systemDefault());
  if(!event){time(null,base,p,old);return;}
  DatePickerDialog date=new DatePickerDialog(a,(view,y,m,day)->time(LocalDate.of(y,m+1,day),base,p,old),base.getYear(),base.getMonthValue()-1,base.getDayOfMonth());
  date.getDatePicker().setMinDate(System.currentTimeMillis()-1000);date.show();
 }
 void time(LocalDate date,LocalDateTime base,SharedPreferences p,ReminderPlan old){
  new TimePickerDialog(a,(view,h,m)->{
   LocalTime time=LocalTime.of(h,m);
   EditText title=new EditText(a);title.setSingleLine();
   title.setHint(date==null?"Alarm":"Event name");title.setFilters(new InputFilter[]{new InputFilter.LengthFilter(48)});
   if(old!=null)title.setText(old.title);
   new AlertDialog.Builder(a).setTitle((date==null?"Daily":date.toString())+"  ·  "+time).setView(title)
    .setPositiveButton("Save",(x,i)->{
     if(p!=d.features.store()){a.studio.note("Watch changed. Reopen the schedule.");return;}
     long now=System.currentTimeMillis();ZoneId zone=ZoneId.systemDefault();
     long at=date==null?ReminderPlan.next(time,now,zone):date.atTime(time).atZone(zone).toInstant().toEpochMilli();
     if(at<=now){a.studio.note("Choose a future time");return;}
     String label=title.getText().toString().trim();
     if(label.isEmpty())label=date==null?"Alarm":"Event";
     WristSchedule.change(p,old,new ReminderPlan(at,date==null,label));schedule(date!=null);
    }).setNegativeButton("Cancel",null).show();
  },base.getHour(),base.getMinute(),android.text.format.DateFormat.is24HourFormat(a)).show();
 }
}
