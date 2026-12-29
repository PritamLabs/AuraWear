package in.aurawear.lab;

/** Counts changes between accepted snapshots of the same day's watch counter. */
final class Walk {
 final int goal;
 final long requested;
 int base=-1,last,samples;
 long start,seen,next;
 boolean ended;
 Walk(int goal,long now){this.goal=goal;requested=next=now;}
 void accept(String record,String today,long now){
  if(ended||!record.startsWith(today+"  •  "))return;
  int count;
  try{count=Integer.parseInt(Metric.display(0,record)[0]);}catch(NumberFormatException e){return;}
  if(base<0){base=count;start=now;}
  else if(count<last){ended=true;return;}
  last=count;seen=now;samples++;next=now+20000;
 }
 int steps(){return last-base;}
 boolean expired(long now){return ended||now-(base<0?requested:seen)>=120000||now-requested>=14400000;}
 String stats(){
  long seconds=(seen-start)/1000;
  return steps()+" / "+goal+" steps"+(steps()>=goal?"  ✓":"")+"\n"+base+" → "+last+"  ·  "+seconds/60+"m "+seconds%60+"s"
   +(seconds>=60?"  ·  "+Math.round(steps()*60.0/seconds)+" steps/min":"");
 }
 static boolean quiet(int hour){return hour>=22||hour<7;}
}
