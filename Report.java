package in.aurawear.lab;
import java.util.*;
final class Report {
 static String id(UUID u){
  String s=u.toString().toUpperCase(Locale.ROOT);
  return s.startsWith("0000")&&s.endsWith("-0000-1000-8000-00805F9B34FB")?s.substring(4,8):s;
 }
 static String properties(int flags){
  StringJoiner parts=new StringJoiner(" ");
  String[] labels={"Broadcast","Read","WriteNR","Write","Notify","Indicate","Signed","Extended"};
  for(int i=0;i<labels.length;i++)if((flags&(1<<i))!=0)parts.add(labels[i]);
  return parts.length()==0?"—":parts.toString();
 }
 static boolean accept(String hint,String address,String advertised,String cached){
  if(hint.isEmpty())return Fastrack.matches(advertised)||Fastrack.matches(cached);
  if(Fastrack.matches(advertised)&&advertised.matches(".*[_ -][0-9a-fA-F]{4}$"))
   return Fastrack.suffix(hint,null,advertised);
  return Fastrack.suffix(hint,address,advertised);
 }
}
