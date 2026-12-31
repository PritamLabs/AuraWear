package in.aurawear.lab;

import android.service.notification.*;
import android.app.*;
import android.os.*;
import android.content.*;
import java.util.*;

/** Opt-in, main-thread notification bridge. No notification contents are saved. */
public final class Relay extends NotificationListenerService {
 static Relay instance;
 final AlertQueue queue=new AlertQueue();
 final Runnable deliver=this::drain;
 WatchLink owner;
 long token;
 String pendingTemp,lastTemp;
 long weatherAt,lastWeather;
 @Override public void onListenerConnected(){instance=this;reset();refresh();}
 @Override public void onListenerDisconnected(){close();}
 @Override public void onDestroy(){close();super.onDestroy();}
 void close(){if(instance==this){instance=null;reset();refresh();}}
 void refresh(){if(WatchLink.screen!=null&&WatchLink.screen.dashboard!=null)WatchLink.screen.dashboard.features.refresh();}
 void reset(){
  if(owner!=null)owner.h.removeCallbacks(deliver);
  owner=null;token=-1;queue.reset();pendingTemp=lastTemp=null;weatherAt=lastWeather=0;
 }
 static boolean eligible(StatusBarNotification n){
  return n!=null&&n.getNotification()!=null&&!n.getPackageName().equals("in.aurawear.lab")&&
   android.os.Process.myUserHandle().equals(n.getUser())&&(n.getNotification().flags&Notification.FLAG_GROUP_SUMMARY)==0;
 }
 String label(String pkg){
  for(int i=0;i<Alerts.packages.length;i++)if(pkg.equals(Alerts.packages[i]))return Alerts.labels[i];
  try{return Alerts.clean(getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString());}
  catch(Exception e){return Alerts.clean(pkg);}
 }
 boolean active(WatchLink w){
  return instance==this&&w!=null&&WatchLink.current==w&&w.token==WatchLink.generation&&w.syncPrefs!=null&&w.compatible();
 }
 void select(WatchLink w){
  if(owner!=w||token!=w.token){reset();owner=w;token=w.token;queue.all=true;}
 }
 boolean allow(String pkg){
  return AlertRules.mirror(owner.syncPrefs.getBoolean("notify",false),owner.syncPrefs.getStringSet("notifySet",Collections.emptySet()),pkg);
 }
 @Override public void onNotificationPosted(StatusBarNotification n){
  WatchLink w=WatchLink.current;
  if(!active(w)||!eligible(n))return;
  select(w);String pkg=n.getPackageName();long now=SystemClock.elapsedRealtime();
  if(w.syncPrefs.getBoolean("weather",false)&&pkg.equals(w.syncPrefs.getString("weatherSource",""))){
   String temperature=temperature(n);
   if(temperature!=null){
    if(!temperature.equals(lastTemp)||now-lastWeather>1800000L){
     pendingTemp=temperature;weatherAt=now;drain();
    }
    return;
   }
  }
  if(!allow(pkg)||n.isOngoing()||!n.isClearable()||(n.getNotification().flags&Notification.FLAG_FOREGROUND_SERVICE)!=0)return;
  queue.offer(pkg,now);drain();
 }
 void drain(){
  WatchLink w=owner;
  if(!active(w)||w.token!=token){reset();return;}
  w.h.removeCallbacks(deliver);
  long now=SystemClock.elapsedRealtime();
  if(!w.syncPrefs.getBoolean("weather",false)||now-weatherAt>30000)pendingTemp=null;
  queue.pending.entrySet().removeIf(e->now-e.getValue()>30000||!allow(e.getKey()));
  if(pendingTemp==null&&queue.pending.isEmpty())return;
  // Yield the channel to transfers, foreground commands and wrist reminders.
  if(w.canRemind()&&w.tg.available()&&w.pendingReminder==null&&now>=w.tg.manualUntil){
   if(pendingTemp!=null){
    if(w.sendMessage("Weather",pendingTemp)){lastTemp=pendingTemp;lastWeather=now;}
    pendingTemp=null;
   }else{
    String pkg=queue.poll(now);
    if(pkg!=null&&allow(pkg)&&w.sendMessage(label(pkg),"New notification"))queue.mark(pkg,now);
   }
  }
  if(pendingTemp!=null||!queue.pending.isEmpty())w.h.postDelayed(deliver,900);
 }
 StatusBarNotification[] current(){
  try{StatusBarNotification[] items=getActiveNotifications();if(items!=null)return items;}
  catch(RuntimeException ignored){}
  return new StatusBarNotification[0];
 }
 static String temperature(StatusBarNotification item){
  try{
   Bundle b=item.getNotification().extras;
   for(String key:new String[]{Notification.EXTRA_TITLE,Notification.EXTRA_TEXT,Notification.EXTRA_BIG_TEXT}){
    String temp=AlertRules.temperature(b.getCharSequence(key));if(temp!=null)return temp;
   }
  }catch(RuntimeException ignored){}
  return null;
 }
 Map<String,String> weatherApps(){
  Map<String,String> choices=new LinkedHashMap<>();
  for(StatusBarNotification n:current())if(eligible(n)){
   String temp=temperature(n);String pkg=n.getPackageName();
   if(temp!=null)choices.putIfAbsent(pkg,label(pkg)+"  ·  "+temp);
  }
  return choices;
 }
 static void weatherNow(Main a,SharedPreferences p){
  Relay listener=instance;WatchLink w=WatchLink.current;
  if(listener==null||!listener.active(w)||w.syncPrefs!=p||!p.getBoolean("weather",false)){
   a.studio.note("Connect this watch and enable weather access first");return;
  }
  String pkg=p.getString("weatherSource","");
  for(StatusBarNotification item:listener.current())if(eligible(item)&&pkg.equals(item.getPackageName())){
   String temp=temperature(item);if(temp==null)continue;
   listener.select(w);listener.pendingTemp=temp;listener.weatherAt=SystemClock.elapsedRealtime();listener.drain();
   a.studio.note(listener.pendingTemp!=null?"Queued for up to 30 seconds":w.alertStatus);return;
  }
  a.studio.note("No temperature in this app’s current notification");
 }
 static final class Reply {
  final String key,pkg,title;
  final long posted;
  final PendingIntent intent;
  final RemoteInput input;
  Reply(StatusBarNotification n,String title,PendingIntent intent,RemoteInput input){
   key=n.getKey();pkg=n.getPackageName();posted=n.getPostTime();this.title=title;this.intent=intent;this.input=input;
  }
 }
 List<Reply> choices(){
  List<Reply> items=new ArrayList<>();
  for(StatusBarNotification n:current())try{
   if(!eligible(n)||n.isOngoing())continue;
   Notification notice=n.getNotification();
   if(notice.actions==null)continue;
   CharSequence who=notice.extras.getCharSequence(Notification.EXTRA_TITLE);
   if(who==null||who.toString().trim().isEmpty())continue;
   for(Notification.Action action:notice.actions){
    if(action==null||action.actionIntent==null||action.getRemoteInputs()==null||
       !n.getPackageName().equals(action.actionIntent.getCreatorPackage())||
       action.actionIntent.isImmutable()||action.isAuthenticationRequired())continue;
    if(action.getSemanticAction()!=Notification.Action.SEMANTIC_ACTION_REPLY&&
       !(action.getSemanticAction()==0&&Notification.CATEGORY_MESSAGE.equals(notice.category)))continue;
    RemoteInput field=action.getRemoteInputs().length==1?action.getRemoteInputs()[0]:null;
    if(field==null||!field.getAllowFreeFormInput())continue;
    items.add(new Reply(n,WatchProfiles.clean(who.toString()),action.actionIntent,field));break;
   }
  }catch(RuntimeException ignored){}
  return items;
 }
 static boolean canReply(Main a,SharedPreferences p){
  return instance!=null&&a.foreground&&!a.isFinishing()&&p==a.dashboard.features.store()&&p.getBoolean("replies",false)
   &&!a.getSystemService(KeyguardManager.class).isDeviceLocked();
 }
 static void chooseReply(Main a,SharedPreferences p){
  if(!canReply(a,p)){a.studio.note("Unlock the phone and enable Quick replies first");return;}
  Relay service=instance;List<Reply> choices=service.choices();
  if(choices.isEmpty()){a.studio.note("No active messages with a reply action");return;}
  String[] labels=new String[choices.size()];
  for(int i=0;i<labels.length;i++){Reply r=choices.get(i);labels[i]=service.label(r.pkg)+"  ·  "+r.title;}
  new AlertDialog.Builder(a).setTitle("Choose a conversation").setItems(labels,(d,i)->{
   String[] replies=a.dashboard.features.tools.replies();
   new AlertDialog.Builder(a).setTitle(labels[i]).setItems(replies,(dialog,k)->{
    new AlertDialog.Builder(a).setTitle("Send to "+labels[i]+"?").setMessage(replies[k])
     .setNegativeButton("Cancel",null).setPositiveButton("Send reply",(prompt,which)->{
      Reply target=choices.get(i);
      if(instance==service&&canReply(a,p))for(Reply r:service.choices()){
       if(r.key.equals(target.key)&&r.pkg.equals(target.pkg)&&r.posted==target.posted&&r.title.equals(target.title)&&
          r.intent.equals(target.intent)&&r.input.getResultKey().equals(target.input.getResultKey())){
        try{
         Bundle result=new Bundle();result.putCharSequence(r.input.getResultKey(),replies[k]);Intent fill=new Intent();
         RemoteInput.addResultsToIntent(new RemoteInput[]{r.input},fill,result);
         r.intent.send(a,0,fill);a.studio.note("Reply passed to "+service.label(r.pkg));return;
        }catch(PendingIntent.CanceledException|RuntimeException e){break;}
       }
      }
      a.studio.note("Message changed or unavailable. Check the conversation.");
     }).show();
   }).setNegativeButton("Cancel",null).show();
  }).setNegativeButton("Cancel",null).show();
 }
}
