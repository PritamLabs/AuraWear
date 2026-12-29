package in.aurawear.lab;
import java.time.LocalDate;
import java.time.DateTimeException;

/** Compare snapshots, never interpret phone save times as sensor times. */
final class Changes {
 static Integer value(int metric,String result){
  if(result==null||result.length()<15)return null;
  try{
   LocalDate.parse(result.substring(0,10));
   String raw=Metric.display(metric,result)[0].replace("%","");
   if(metric==3){
    String[] pieces=raw.split(" ");
    if(pieces.length!=4)return null;
    int h=Integer.parseInt(pieces[0]),m=Integer.parseInt(pieces[2]);
    if(h>24||m>59||h*60+m>1440||h+m==0)return null;
    return h*60+m;
   }
   int v=Integer.parseInt(raw);
   if((metric!=0&&v==0)||((metric==2||metric==4)&&v>100))return null;
   return v;
  }catch(NumberFormatException|DateTimeException ex){return null;}
 }
 static String format(int m,int v){
  if(m==3)return v/60+" h "+v%60+" min";
  return v+(m==2?"%":" "+Trends.units[m]);
 }
 static String compare(int m,String before,String after){
  Integer a=value(m,before),b=value(m,after);
  if(b==null)return "Record unavailable";
  String end=format(m,b);
  if(before==null)return end+"  ·  First saved";
  if(a==null)return end+"  ·  Prior value unavailable";
  String path=format(m,a)+" → "+end;
  if(m==0&&!before.substring(0,10).equals(after.substring(0,10)))return path+"\nDifferent days · separate totals";
  if(m==0&&b<a)return path+"\nLower watch total · check for reset";
  int delta=b-a;
  if(delta==0)return path+"  ·  Unchanged";
  String change=m==2?Math.abs(delta)+" percentage points":format(m,Math.abs(delta));
  return path+"\n"+(delta>0?"+":"−")+change;
 }
}
