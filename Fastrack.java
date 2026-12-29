package in.aurawear.lab;
import java.util.Locale;
final class Fastrack {
 static String clean(String s){return s==null?"":s.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]","");}
 static boolean matches(String name) {
  return name!=null && name.trim().toUpperCase(Locale.ROOT).matches("(FT[ _-]?(A9504|38153)|(?:FASTRACK[ _-]*)?OPTIMUS[ _-]*2[ _-]*PRO)(?:[ _-][A-Z0-9 _-]+)?");
 }
 static boolean suffix(String hint,String address,String name){
  String h=clean(hint);
  return h.matches("[A-F0-9]{4}")&&(clean(address).endsWith(h)||clean(name).endsWith(h));
 }
 static String source(int rank){return rank==3?"Live BLE scan":rank==2?"Connected in Android":"Saved pairing only";}
}
