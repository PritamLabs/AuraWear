package in.aurawear.lab;
import java.util.*;
final class AlertQueue {
 boolean all;
 final boolean[] picks=new boolean[Alerts.labels.length];
 final LinkedHashMap<String,Long> pending=new LinkedHashMap<>();
 final LinkedHashMap<String,Long> sent=new LinkedHashMap<>();
 boolean allows(String pkg){
  if(pkg==null||pkg.isEmpty()||pkg.equals("in.aurawear.lab")||pkg.equals("in.aurawear.preview"))return false;
  if(all)return true;
  for(int i=0;i<picks.length;i++)if(picks[i]&&Alerts.packages[i].equals(pkg))return true;
  return false;
 }
 void reset(){all=false;Arrays.fill(picks,false);pending.clear();sent.clear();}
 void offer(String pkg,long now){
  if(!allows(pkg)||now-sent.getOrDefault(pkg,-10000L)<10000)return;
  pending.put(pkg,now);
  if(pending.size()>12)pending.remove(pending.keySet().iterator().next());
 }
 String poll(long now){
  while(!pending.isEmpty()){
   String pkg=pending.keySet().iterator().next();
   long age=now-pending.remove(pkg);
   if(age<=30000&&allows(pkg))return pkg;
  }
  return null;
 }
 void mark(String pkg,long now){
  sent.put(pkg,now);
  if(sent.size()>128)sent.remove(sent.keySet().iterator().next());
 }
}
