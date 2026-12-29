package in.aurawear.lab;
import java.util.*;

/** Passive, one-run comparison. Never persist frames or expose key codes. */
final class ButtonProbe {
 static final int SLOT=6000,END=6*SLOT;
 final Map<String,Integer> bits=new HashMap<>();
 final int[] ble=new int[6],keys=new int[6];
 boolean overflow;
 void add(String signature,long ms,boolean input){
  if(ms<0||ms>=END||signature==null||overflow)return;
  int i=(int)(ms/SLOT);
  (input?keys:ble)[i]++;
  if(bits.size()>=256&&!bits.containsKey(signature)){overflow=true;return;}
  bits.put(signature,bits.getOrDefault(signature,0)|(1<<i));
 }
 String candidates(boolean input){
  Set<String> channels=new TreeSet<>();
  for(Map.Entry<String,Integer> e:bits.entrySet()){
   String k=e.getKey();
   if(e.getValue()==42&&input==k.startsWith("key:"))
    channels.add(input?"external input":k.split(":",2)[0]);
  }
  return channels.isEmpty()?"no distinct repeat":"possible repeat • "+String.join(", ",channels);
 }
 String finish(){
  String report=overflow?"Too much traffic • retry":"BLE • "+candidates(false)+"\nAndroid • "+candidates(true);
  bits.clear();
  return report+"\n\nIdle / press / return / press / return / press\nBLE "+Arrays.toString(ble)+"\nExternal keys "+Arrays.toString(keys)
   +"\n\nA repeat is a clue only. Silence can mean the watch handles this locally. Neither result confirms remapping.";
 }
}
