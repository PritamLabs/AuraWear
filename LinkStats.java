package in.aurawear.lab;
final class LinkStats {
 final long start;
 long last;
 int count,value,background;
 void sample(long now,int rssi,int code,boolean hidden){
  int before=count;sample(now,rssi,code);
  if(hidden&&count>before)background++;
 }
 LinkStats(long now){start=now;}
 void sample(long now,int rssi,int code){
  if(code==0&&rssi>=-127&&rssi<=20){count++;last=now;value=rssi;}
 }
 String summary(long now){
  String signal=count==0?"No RSSI yet":value+" dBm • "+((now-last)/1000)+" s ago";
  return "Session "+((now-start)/1000)+" s • "+count+" signal reads\nBackground reads: "+background+"\n"+signal;
 }
}
