package in.aurawear.lab;
import static in.aurawear.lab.WatchProfiles.Field.*;
class WatchProfilesTest {
 public static void main(String[] args){
  assert WatchProfiles.controls(564,801,1);
  assert !WatchProfiles.controls(564,801,0);
  assert !WatchProfiles.controls(564,-1,1);
  assert !WatchProfiles.controls(565,801,1);
  assert BATTERY.service.toString().equals("0000180f-0000-1000-8000-00805f9b34fb");
  assert BATTERY.decode(new byte[]{0}).equals("0%");
  assert BATTERY.decode(new byte[]{100}).equals("100%");
  assert BATTERY.decode(new byte[]{101})==null&&BATTERY.decode(new byte[]{-1})==null;
  assert BATTERY.decode(new byte[]{80,1})==null;
  assert MODEL.decode(null)==null&&MAKER.decode(new byte[0])==null;
  assert FIRMWARE.decode(new byte[]{-1})==null;
  assert MODEL.decode("  Test\u0000".getBytes()).equals("Test");
  assert WatchProfiles.clean("A\u202eB").equals("A B");
  System.out.println("Profile routing, unknown models and standard BLE fields passed");
 }
}
