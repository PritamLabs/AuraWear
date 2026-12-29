package in.aurawear.lab;

import java.time.Instant;
final class SnapshotCsv {
 static final String HEADER="saved_utc,watch_date,metric,value,unit\r\n";
 static String line(long saved,int metric,String record){
  if(metric<0||metric>=Health.names.length)return null;
  Integer value=Changes.value(metric,record);
  if(value==null)return null;
  return Instant.ofEpochMilli(saved)+","+record.substring(0,10)+","+Health.names[metric]+","+value+","+Trends.units[metric]+"\r\n";
 }
}
