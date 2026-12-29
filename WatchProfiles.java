package in.aurawear.lab;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** A name or advertised service alone cannot authorize vendor controls. */
final class WatchProfiles {
 enum Route { STANDARD, OPTIMUS }
 static Route route(int model,int protocol){
  return model==564&&protocol==801?Route.OPTIMUS:Route.STANDARD;
 }
 static boolean controls(int model,int protocol,int pair){
  return pair==1&&route(model,protocol)==Route.OPTIMUS;
 }
 static UUID uuid(int number){
  return UUID.fromString(String.format(java.util.Locale.ROOT,"%08x-0000-1000-8000-00805f9b34fb",number));
 }
 static String clean(String raw){
  if(raw==null)return "";
  String s=raw.replaceAll("[\\p{Cc}\\p{Cf}\\p{Zl}\\p{Zp}]"," ").trim();
  return s.substring(0,Math.min(s.length(),56));
 }
 enum Field {
  BATTERY(0x180f,0x2a19,"Battery"), MAKER(0x180a,0x2a29,"Manufacturer"),
  MODEL(0x180a,0x2a24,"Model"), FIRMWARE(0x180a,0x2a26,"Firmware");
  final UUID service,id;final String label;
  Field(int s,int c,String l){service=uuid(s);id=uuid(c);label=l;}
  String decode(byte[] data){
   if(data==null||data.length==0||data.length>512)return null;
   if(this==BATTERY)return data.length==1&&(data[0]&255)<=100?(data[0]&255)+"%":null;
   String s=clean(new String(data,StandardCharsets.UTF_8));
   return s.isEmpty()||s.contains("\ufffd")?null:s;
  }
 }
}
