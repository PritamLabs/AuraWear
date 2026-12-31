package in.aurawear.lab;
import java.util.*;
import java.util.regex.*;

final class AlertRules {
 static final Pattern TEMP=Pattern.compile("(?<![0-9.,])([+\\-−]?[0-9]{1,3})(?:[.,][0-9])?\\s*[°º]\\s*([CcFf])(?![A-Za-z])");
 static String temperature(CharSequence raw){
  if(raw==null)return null;
  String sample=raw.subSequence(0,Math.min(320,raw.length())).toString().replace("℃","°C").replace("℉","°F");
  Matcher m=TEMP.matcher(sample);
  while(m.find()){
   int v=Integer.parseInt(m.group(1).replace('−','-'));
   String unit=m.group(2).toUpperCase(Locale.ROOT);
   if(unit.equals("C")?v>=-90&&v<=65:v>=-130&&v<=149)return v+"°"+unit;
  }
  return null;
 }
 static boolean mirror(boolean enabled,Set<String> allowed,String pkg){
  return enabled&&pkg!=null&&!pkg.isEmpty()&&!"in.aurawear.lab".equals(pkg)&&
   (allowed.contains("*")||allowed.contains(pkg));
 }
 private AlertRules(){}
}
