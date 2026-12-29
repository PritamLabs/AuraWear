package in.aurawear.lab;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Feed rows newest first. Repeated syncs of a watch date count once. */
final class Trends {
 static final String[] units={"steps","bpm","%","min","stress"};
 final LocalDate today;
 final int metric,period;
 final Map<LocalDate,Integer> days=new HashMap<>();
 Trends(int metric,int period,LocalDate today){
  this.metric=metric;this.period=period;this.today=today;
 }
 LocalDate start(int i){
  if(period==0)return today.minusDays(i);
  if(period==1)return today.with(java.time.DayOfWeek.MONDAY).minusWeeks(i);
  return today.withDayOfMonth(1).minusMonths(i);
 }
 void add(String record){
  if(record==null||record.length()<15)return;
  try{
   LocalDate d=LocalDate.parse(record.substring(0,10));
   if(d.isAfter(today)||d.isBefore(start(6))||days.containsKey(d))return;
   String s=Metric.display(metric,record)[0].replace("%","");
   int value;
   if(metric==3){
    String[] parts=s.split(" ");
    if(parts.length!=4)return;
    int h=Integer.parseInt(parts[0]),m=Integer.parseInt(parts[2]);
    if(m>=60||h>24)return;
    value=h*60+m;
    if(value>1440||value==0)return;
   }else value=Integer.parseInt(s);
   if(value<0||(metric!=0&&value==0)||((metric==2||metric==4)&&value>100))return;
   days.put(d,value);
  }catch(DateTimeException|NumberFormatException ignored){}
 }
 int[] bucket(int i){
  LocalDate begin=start(i),end=i==0?today.plusDays(1):start(i-1);
  long sum=0;int count=0;
  for(LocalDate d=begin;d.isBefore(end);d=d.plusDays(1)){
   Integer v=days.get(d);if(v!=null){count++;sum+=v;}
  }
  return new int[]{count==0?0:(int)Math.round((double)sum/count),count};
 }
 String label(int i){
  return start(i).format(DateTimeFormatter.ofPattern(period==2?"MMM yy":"d MMM",Locale.getDefault()));
 }

 String format(int value){
  if(metric==3)return value/60+" h "+value%60+" min";
  return value+(metric==2?"%":" "+units[metric]);
 }
 String summary(){
  if(days.isEmpty())return "No saved days";
  int low=Collections.min(days.values()), high=Collections.max(days.values());
  long sum=0;for(int v:days.values())sum+=v;
  return days.size()+" recorded day"+(days.size()==1?"":"s")+"  ·  Daily mean "+format((int)Math.round((double)sum/days.size()))
    +"\nLow "+format(low)+"   ·   High "+format(high);
 }
}
