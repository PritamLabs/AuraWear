package in.aurawear.lab;
import java.util.*;
final class Finder {
 final Set<String> idle=new HashSet<>(),first=new HashSet<>(),second=new HashSet<>();
 String key;
 boolean overflow;
 static int phase(long ms){return ms<0||ms>=30000?-1:(int)(ms/7500);}
 void collect(String event,long ms){
  int p=phase(ms);
  if(p<0||event==null||overflow)return;
  if(idle.size()+first.size()+second.size()>=128){overflow=true;return;}
  (p==1?first:p==3?second:idle).add(event);
 }
 boolean finish(){
  first.retainAll(second);first.removeAll(idle);
  key=!overflow&&first.size()==1?first.iterator().next():null;
  first.clear();second.clear();idle.clear();
  return key!=null;
 }
 static String signature(String id,byte[] bytes){
  if(bytes==null||bytes.length==0||bytes.length>128)return null;
  return id+":"+Base64.getEncoder().encodeToString(bytes);
 }
}
