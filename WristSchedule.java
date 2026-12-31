package in.aurawear.lab;

import android.content.SharedPreferences;
import java.time.*;
import java.util.*;

/** Runs only inside this paired watch's foreground link. Expired alerts never replay. */
final class WristSchedule implements Runnable {
 final WatchLink w;
 WristSchedule(WatchLink w){this.w=w;}
 static Set<String> rows(SharedPreferences prefs){
  return new HashSet<>(prefs.getStringSet("plannedAlerts",Collections.emptySet()));
 }
 static void change(SharedPreferences prefs,ReminderPlan old,ReminderPlan next){
  Set<String> entries=rows(prefs);
  if(old!=null)entries.remove(old.save());
  if(next!=null)entries.add(next.save());
  prefs.edit().putStringSet("plannedAlerts",entries).apply();
  WatchLink link=WatchLink.current;
  if(link!=null&&link.syncPrefs==prefs)link.alarms.arm();
 }
 void arm(){
  w.h.removeCallbacks(this);
  if(w!=WatchLink.current||!w.compatible()||w.syncPrefs==null)return;
  List<ReminderPlan> list=ReminderPlan.load(rows(w.syncPrefs));
  if(!list.isEmpty())w.h.postDelayed(this,Math.min(60000L,Math.max(1200L,list.get(0).at-System.currentTimeMillis())));
 }
 public void run(){
  if(w!=WatchLink.current||!w.compatible()||w.token!=WatchLink.generation)return;
  long now=System.currentTimeMillis();Set<String> entries=rows(w.syncPrefs);boolean dirty=false,sent=false;
  for(ReminderPlan r:ReminderPlan.load(entries)){
   if(r.at>now)break;
   if(r.due(now)){
    if(sent||!w.canRemind()||!w.tg.available()||w.pendingReminder!=null)break;
    sent=true;w.sendMessage(r.daily?"Alarm":"Event",r.title);
   }
   dirty=true;entries.remove(r.save());
   ReminderPlan next=r.advance(now,ZoneId.systemDefault());if(next!=null)entries.add(next.save());
  }
  if(dirty)w.syncPrefs.edit().putStringSet("plannedAlerts",entries).apply();
  arm();
 }
}
