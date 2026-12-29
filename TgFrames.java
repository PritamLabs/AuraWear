package in.aurawear.lab;
import java.util.Locale;
final class TgFrames {
 enum Request {
  INFO(2,1), BATTERY(2,5), CALL_ADDRESS(2,4), PAIR(4,1);
  final int group,cmd;
  Request(int group,int cmd){this.group=group;this.cmd=cmd;}
  byte[] bytes(){
   if(this==PAIR)return new byte[]{4,1,(byte)243,0,0,0};
   return new byte[]{(byte)group,(byte)cmd};
  }
  boolean matches(byte[] b){return b!=null&&b.length>=2&&b[0]==group&&b[1]==cmd;}
 }
 static int level(int n){return n>=0&&n<=100?n:-1;}
 static int battery(byte[] b){
  if(!Request.BATTERY.matches(b)||b.length<13)return -1;
  return level(b[6]&255);
 }
 static boolean info(byte[] b){return Request.INFO.matches(b)&&b.length>=14;}
 static String address(byte[] b){
  if(!Request.CALL_ADDRESS.matches(b)||b.length<14)return null;
  String s=String.format(Locale.ROOT,"%02X:%02X:%02X:%02X:%02X:%02X",b[8],b[9],b[10],b[11],b[12],b[13]);
  return s.equals("00:00:00:00:00:00")||s.equals("FF:FF:FF:FF:FF:FF")?null:s;
 }
 static int phone(byte[] b){
  return b!=null&&b.length>=3&&b[0]==7&&b[1]==2&&(b[2]==0||b[2]==1)?b[2]:-1;
 }
}
