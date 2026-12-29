package in.aurawear.lab;

/** Elapsed-time deadlines. Only the service main thread advances the queue. */
final class Automation {
 static final long MIN=60000L;
 static final int BATTERY=1,HEALTH=2,SLEEP=3;
 long battery,health,sleep;
 int interval;
 boolean includeSleep,retrying;
 int attempts;
 String last="No automatic read yet";
 void completed(long now,int received){
  if(interval==0)return;
  if(received==0&&!retrying){
   health=now+MIN; retrying=true;
  }else retrying=false;
 }
 void configure(long now,int minutes,boolean withSleep){
  int old=interval;boolean oldSleep=includeSleep;
  interval=minutes==15||minutes==30||minutes==60?minutes:0;
  includeSleep=interval>0&&withSleep;
  if(old!=interval){
   health=now+15000;retrying=false;attempts=0;last="No automatic read yet";
  }
  if(includeSleep!=oldSleep)sleep=now+35000;
 }
 void connected(long now){battery=now+5*MIN;}
 int due(long now){
  if(interval>0&&now>=health)return HEALTH;
  if(includeSleep&&now>=sleep)return SLEEP;
  return now>=battery?BATTERY:0;
 }
 void started(int task,long now){
  if(task==HEALTH){attempts++;health=now+interval*MIN;}
  if(task==SLEEP)sleep=now+6*60*MIN;
  if(task==BATTERY)battery=now+5*MIN;
 }
 long delay(long now){
  long next=battery;
  if(interval>0)next=Math.min(next,health);
  if(includeSleep)next=Math.min(next,sleep);
  return Math.max(3000,next-now);
 }
}
