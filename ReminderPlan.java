package in.aurawear.lab;

import java.time.*;
import java.util.*;

final class ReminderPlan {
 final long at;
 final boolean daily;
 final String title;
 ReminderPlan(long at,boolean daily,String title){
  this.at=at;this.daily=daily;this.title=Alerts.clean(title);
 }
 static ReminderPlan read(String raw){
  if(raw==null)return null;
  String[] parts=raw.split("\\|",3);
  if(parts.length!=3||!(parts[0].equals("d")||parts[0].equals("e"))||parts[2].trim().isEmpty())return null;
  try{
   long at=Long.parseLong(parts[1]);
   return at<=0||at>253402300799000L?null:new ReminderPlan(at,parts[0].equals("d"),parts[2]);
  }catch(NumberFormatException e){return null;}
 }
 String save(){return (daily?"d":"e")+"|"+at+"|"+title;}
 boolean due(long now){return now>=at&&now-at<60000;}
 static long next(LocalTime time,long now,ZoneId zone){
  ZonedDateTime start=Instant.ofEpochMilli(now).atZone(zone);
  ZonedDateTime candidate=start.toLocalDate().atTime(time).atZone(zone);
  if(candidate.toInstant().toEpochMilli()<=now)candidate=start.toLocalDate().plusDays(1).atTime(time).atZone(zone);
  return candidate.toInstant().toEpochMilli();
 }
 ReminderPlan advance(long now,ZoneId zone){
  if(!daily)return null;
  return new ReminderPlan(next(Instant.ofEpochMilli(at).atZone(zone).toLocalTime(),now,zone),true,title);
 }
 static List<ReminderPlan> load(Set<String> rows){
  ArrayList<ReminderPlan> result=new ArrayList<>();
  for(String row:rows){ReminderPlan p=read(row);if(p!=null)result.add(p);}
  result.sort(Comparator.comparingLong(x->x.at));return result;
 }
}
