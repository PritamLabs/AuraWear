package in.aurawear.lab;
import java.util.*;
class SettingsTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  check(Arrays.equals(WatchSettings.QUIET.encode(true,1320,420),new byte[]{3,41,-86,22,0,7,0}));
  check(Arrays.equals(WatchSettings.WAKE.encode(false,0,0),new byte[]{3,40,85,0,0,0,0,0,0}));
  check(Arrays.equals(WatchSettings.OXYGEN.encode(true,1,1439),new byte[]{3,4,-120,1,0,1,23,59,60}));
  check(Arrays.equals(WatchSettings.HEART.encode(false,1,2),new byte[]{3,37,85,0,0,0,0,0,60}));
  try{WatchSettings.QUIET.encode(true,100,100);throw new AssertionError();}catch(IllegalArgumentException ok){}
  Health h=new Health();
  check(Arrays.equals(h.request(3,9),new byte[]{8,4,1}));
  check(!h.accept(new byte[]{8,4,1,10,-22,7,12,29,0,0,-107,1,0,0}));
  check(h.accept(new byte[]{8,-18})&&h.values[3].contains("6 h 45 min"));
  byte[] r=h.request(2,9,true);
  check(r[14]==0);
  h.request(2,9);
  check(!h.accept(new byte[]{51,-38,-83,-38,-83,1,16,0,4,0,10,0}));
  for(int i=1;i<12;i++){
   h.request(2,9);
   byte[] head=Arrays.copyOf(r,i+1),tail=new byte[20];tail[0]=51;
   System.arraycopy(r,i+1,tail,1,18-i);
   check(!h.accept(head)&&h.accept(tail)&&h.values[2].contains("Short reply"));
  }
  System.out.println("Settings, sleep, split headers, padding and sequence checks passed");
 }
}
