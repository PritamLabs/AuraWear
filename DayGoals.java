package in.aurawear.lab;

import java.util.regex.*;

/** Today's completion index uses only observed records with a positive target. */
final class DayGoals {
 private static final Pattern SLEEP=Pattern.compile("([0-9]{1,2}) h ([0-9]{1,2}) min");
 static int minutes(String text){
  Matcher m=SLEEP.matcher(text);
  if(!m.matches())return -1;
  int hour=Integer.parseInt(m.group(1)),minute=Integer.parseInt(m.group(2));
  int total=hour*60+minute;
  return total>0&&total<=1440&&minute<60?total:-1;
 }
 static int count(String text){
  try{return Math.max(-1,Integer.parseInt(text));}catch(NumberFormatException e){return -1;}
 }
 static float fraction(int value,int target){
  return value<0||target<=0?-1:Math.min(1f,value/(float)target);
 }
 final int[] values,targets;
 final int score,available;
 DayGoals(int steps,int goal,int active,int activeGoal,int sleep,int sleepGoal){
  values=new int[]{steps,active,sleep};
  targets=new int[]{goal,activeGoal,sleepGoal};
  float sum=0;int valid=0;
  for(int i=0;i<3;i++){
   float p=fraction(values[i],targets[i]);
   if(p>=0){sum+=p;valid++;}
  }
  available=valid;score=valid==0?-1:Math.round(100*sum/valid);
 }
}
