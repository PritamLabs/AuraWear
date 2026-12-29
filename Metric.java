package in.aurawear.lab;
import java.util.regex.*;
final class Metric {
 static final Pattern[] patterns={
  Pattern.compile("([0-9]+) steps"),Pattern.compile("([0-9]+) bpm"),
  Pattern.compile("([0-9]+)%"),Pattern.compile("([0-9]+ h [0-9]+ min)"),Pattern.compile("([0-9]+) stress")
 };
 static String[] display(int index,String record){
  int split=record.indexOf("  •  ");
  if(split!=10||!record.substring(0,10).matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))return new String[]{"—",record};
  Matcher m=patterns[index].matcher(record.substring(split+5));
  if(!m.lookingAt())return new String[]{"—",record};
  String more=record.substring(split+5+m.end()).replace(" (last stored)","").trim();
  return new String[]{m.group(1)+(index==2?"%":""),record.substring(0,10)+(more.isEmpty()?"":"\n"+more)};
 }
}
