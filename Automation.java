package in.aurawear.lab;

/** Elapsed-time deadlines. Only the service main thread advances the queue. */
final class Automation {
 static final long MIN=60000L;
 static final int BATTERY=1,HEALTH=2,SLEEP=3;
 long battery,health,sleep;
 int interval;
 boolean includeSleep;
 void configure(long now,int minutes,boolean withSleep){
  interval=minutes==15||minutes==30||minutes==60?minutes:0;
  includeSleep=interval>0&&withSleep;
  health=now+15000; sleep=now+35000;
 }
 void connected(long now){battery=now+5*MIN;}
 int due(long now){
  if(interval>0&&now>=health)return HEALTH;
  if(includeSleep&&now>=sleep)return SLEEP;
  return now>=battery?BATTERY:0;
 }
 void started(int task,long now){
  if(task==HEALTH)health=now+interval*MIN;
  if(task==SLEEP)sleep=now+6*60*MIN;
  if(task==BATTERY)battery=now+5*MIN;
 }
 long delay(long now){
  long next=battery;
  if(interval>0)next=Math.min(next,health);
  if(includeSleep)next=Math.min(next,sleep);
  return Math.max(12000,next-now);
 }
}
