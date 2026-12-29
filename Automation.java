package in.aurawear.lab;

/** Elapsed-time deadlines. Only the service main thread advances the queue. */
final class Automation {
 static final long MIN=60000L;
 static final int BATTERY=1,HEALTH=2,SLEEP=3,STEPS=4,STRESS=5;
 boolean quick,visible;
 long steps,stress,lastSteps=-60000,lastStress=-60000;
 void tracking(long now,boolean enabled,boolean front){
  if(quick==enabled&&visible==front)return;
  quick=enabled;visible=front;
  if(!quick)return;
  if(front){
   steps=Math.max(now,lastSteps+10000);
   stress=Math.max(now,lastStress+15000);
  }else{
   steps=Math.max(now,lastSteps+2*MIN);
   stress=Math.max(now,lastStress+5*MIN);
  }
 }
 long battery,health,sleep;
 int interval;
 boolean includeSleep,retrying;
 int attempts;
 int pending;
 long regular;
 String last="No automatic read yet";
 void completed(long now,int received){
  if(interval==0)return;
  if(received<4&&!retrying){
   health=now+MIN; retrying=true;
  }else {retrying=false;pending=0;}
 }
 void configure(long now,int minutes,boolean withSleep){
  int old=interval;boolean oldSleep=includeSleep;
  interval=minutes==15||minutes==30||minutes==60?minutes:0;
  includeSleep=interval>0&&withSleep;
  if(old!=interval){
   pending=0;health=now+15000;retrying=false;attempts=0;last="No automatic read yet";
  }
  if(includeSleep!=oldSleep)sleep=now+35000;
 }
 void connected(long now){
  battery=now+5*MIN;
  if(retrying){retrying=false;pending=0;health=now+15000;}
  if(quick){steps=now;stress=now;}
 }
 int due(long now){
  if(interval>0&&now>=health)return HEALTH;
  if(includeSleep&&now>=sleep)return SLEEP;
  if(now>=battery)return BATTERY;
  if(quick&&now>=stress&&stress<steps&&!stressPending())return STRESS;
  if(quick&&now>=steps)return STEPS;
  return quick&&!stressPending()&&now>=stress?STRESS:0;
 }
 void started(int task,long now){
  if(quick&&((task==HEALTH&&(!retrying||(pending&1)!=0))||task==STEPS)){lastSteps=now;steps=now+(visible?20000:2*MIN);}
  if(quick&&((task==HEALTH&&(!retrying||(pending&16)!=0))||task==STRESS)){lastStress=now;stress=now+(visible?MIN:5*MIN);}
  if(task==HEALTH){attempts++;
   if(!retrying||regular<=now)regular=now+interval*MIN;
   health=regular;}
  if(task==SLEEP)sleep=now+6*60*MIN;
  if(task==BATTERY)battery=now+5*MIN;
 }
 boolean stressPending(){return retrying&&(pending&16)!=0;}
 long delay(long now){
  long next=quick?Math.min(battery,Math.min(steps,stressPending()?Long.MAX_VALUE:stress)):battery;
  if(interval>0)next=Math.min(next,health);
  if(includeSleep)next=Math.min(next,sleep);
  return Math.max(3000,next-now);
 }
}
