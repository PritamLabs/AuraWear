package in.aurawear.lab;
import java.util.*;
import java.util.regex.*;
import java.net.URLDecoder;

/** Parse identifiers only. No links or payloads are opened or persisted. */
final class WatchCode {
 static final Pattern MAC=Pattern.compile("(?<![A-Z0-9])(?:[0-9A-F]{2}[:-]){5}[0-9A-F]{2}(?![A-Z0-9])");
 static final Pattern PLAIN=Pattern.compile("(?:^|(?:MAC|MACADDRESS|BTMAC|BLEMAC|ADDRESS|DEVICEID|DEVICE_MAC|MAC_ADDR)[\\s\\x22:=]+)([0-9A-F]{12})(?![A-Z0-9])");
 static final Pattern NAME=Pattern.compile("(?<![A-Z0-9])FT[_-](?:A9504|38153)[_-][A-F0-9]{4}(?![A-Z0-9])");
 final String mac,name;
 WatchCode(String m,String n){mac=m;name=n;}
 static WatchCode parse(String input){
  if(input==null||input.length()>2048)return null;
  String s;
  try{s=URLDecoder.decode(input.trim(),"UTF-8").toUpperCase(Locale.ROOT);}catch(Exception e){return null;}
  Set<String> ids=new HashSet<>(),names=new HashSet<>();
  Matcher m=MAC.matcher(s);while(m.find())ids.add(Fastrack.clean(m.group()));
  m=PLAIN.matcher(s);while(m.find())ids.add(m.group(1));
  m=NAME.matcher(s);while(m.find())names.add(Fastrack.clean(m.group()));
  if(ids.size()>1||names.size()>1||ids.contains("000000000000")||ids.contains("FFFFFFFFFFFF"))return null;
  if(ids.isEmpty()&&names.isEmpty())return null;
  return new WatchCode(ids.isEmpty()?null:ids.iterator().next(),names.isEmpty()?null:names.iterator().next());
 }
 boolean matches(String address,String label){
  return Fastrack.matches(label)&&(mac==null||mac.equals(Fastrack.clean(address)))&&(name==null||name.equals(Fastrack.clean(label)));
 }
}
