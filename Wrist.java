package in.aurawear.lab;
import android.os.SystemClock;
import java.time.*;
import java.time.format.DateTimeFormatter;

/** Runs on the link's main handler. Never requests a second simultaneous BLE operation. */
final class Wrist implements Runnable {
 final WatchLink w;
 Walk walk;
 String day;
 long reminder,focus;
 String focusNote="";
 Wrist(WatchLink w){this.w=w;}
 long now(){return SystemClock.elapsedRealtime();}
 int minutes(){return w.syncPrefs.getInt("nudgeMin",0);}
 String message(){return w.syncPrefs.getString("nudgeText","Drink water");}
 void configure(int minutes,String text){
  w.syncPrefs.edit().putInt("nudgeMin",minutes).putString("nudgeText",text).apply();
  reset();
 }
 void reset(){reminder=minutes()>0?now()+minutes()*60000L:0;queue();}
 void timer(int minutes){
  focus=minutes>0?now()+minutes*60000L:0;focusNote="";queue();
 }
 void begin(int goal){
  day=LocalDate.now().toString();walk=new Walk(goal,now());run();
 }
 void end(String reason){
  if(walk==null)return;
  String result=LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM HH:mm"))+"  ·  "+reason;
  result+="\n"+(walk.samples<2?"Too few watch samples":walk.stats());
  String[] old=w.syncPrefs.getString("walkLog","").split("\n\n");
  for(int i=0;i<Math.min(4,old.length);i++)if(!old[i].isEmpty())result+="\n\n"+old[i];
  w.syncPrefs.edit().putString("walkLog",result).apply();walk=null;queue();
 }
 void disconnected(){
  if(focus!=0)focusNote="Focus cancelled • disconnected";
  focus=reminder=0;end("Disconnected");w.h.removeCallbacks(this);
 }
 void queue(){
  w.h.removeCallbacks(this);
  long n=now(),due=Long.MAX_VALUE;
  if(walk!=null)due=Math.min(walk.next,n+20000);
  if(focus!=0)due=Math.min(due,focus);
  if(reminder!=0)due=Math.min(due,reminder);
  if(due!=Long.MAX_VALUE)w.h.postDelayed(this,Math.max(1500,due-n));
 }
 public void run(){
  if(w.probe!=null)return;
  if(w!=WatchLink.current||w.token!=WatchLink.generation||!w.compatible())return;
  long n=now();
  if(walk!=null&&(walk.expired(n)||!day.equals(LocalDate.now().toString())))
   end(walk.ended?"Counter reset":!day.equals(LocalDate.now().toString())?"New day":n-walk.requested>=14400000?"4 hour limit":"No fresh data");
  if(focus!=0&&n-focus>60000){focus=0;focusNote="Focus ended • alert missed";}
  if(reminder!=0&&n>=reminder&&(Walk.quiet(LocalTime.now().getHour())||n-reminder>60000))
   reminder=n+minutes()*60000L;
  if(w.tg.available()&&!w.tg.locating){
   if(focus!=0&&n>=focus){
    focus=0;focusNote=w.sendMessage("Focus complete")?"Focus ended • check watch":"Focus ended • send failed";
   }else if(reminder!=0&&n>=reminder){
    reminder=n+minutes()*60000L;
    if(!w.sendMessage(message()))w.alertNote("Reminder could not be sent");
   }else if(walk!=null&&n>=walk.next){
    walk.next=n+20000;
    if(w.automation.quick){w.automation.lastSteps=n;w.automation.steps=n+20000;w.schedule();}
    w.tg.one(0);
   }
  }
  queue();
 }
}
