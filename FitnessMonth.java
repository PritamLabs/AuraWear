package in.aurawear.lab;

import java.time.*;
import java.util.*;

/** One snapshot per metric and watch date, newest valid row first. */
final class FitnessMonth {
 final YearMonth month;
 final LocalDate today;
 final int goal;
 final Map<Integer,Integer[]> days=new TreeMap<>();

 FitnessMonth(YearMonth month,LocalDate today,int goal){
  this.month=month;this.today=today;this.goal=goal;
 }

 void accept(int metric,String result){
  if(metric<0||metric>=5)return;
  Integer value=Changes.value(metric,result);
  if(value==null)return;
  LocalDate date=LocalDate.parse(result.substring(0,10));
  if(!YearMonth.from(date).equals(month)||date.isAfter(today))return;
  Integer[] row=days.computeIfAbsent(date.getDayOfMonth(),k->new Integer[5]);
  if(row[metric]==null)row[metric]=value;
 }

 boolean met(int day){
  Integer[] row=days.get(day);
  return goal>0&&row!=null&&row[0]!=null&&row[0]>=goal;
 }

 String summary(){
  if(days.isEmpty())return "No saved readings this month";
  long sum=0;
  int count=0,best=0,hits=0,run=0,longest=0;
  for(int day=1;day<=month.lengthOfMonth();day++){
   Integer[] row=days.get(day);
   if(row!=null&&row[0]!=null){
    count++;sum+=row[0];
    if(best==0||row[0]>days.get(best)[0])best=day;
   }
   if(met(day)){hits++;longest=Math.max(longest,++run);}
   else run=0;
  }
  if(count==0)return "No step totals this month";
  return sum+" saved steps across "+count+(count==1?" day":" days")+
   "\nDaily average "+Math.round((double)sum/count)+"  ·  Best "+days.get(best)[0]+" on "+month.atDay(best)+
   (goal>0?"\nCurrent goal "+goal+"  ·  Days met "+hits+"  ·  Best streak "+longest+(longest==1?" day":" days"):"");
 }
}
