"""Exercise the real session class against a small in-memory GATT fixture."""
from pathlib import Path
from tempfile import TemporaryDirectory
from subprocess import run
root=Path(__file__).resolve().parent.parent
files={
'android/os/Looper.java':'package android.os; public class Looper {public static Looper getMainLooper(){return new Looper();}}',
'android/os/Handler.java':'''package android.os;
public class Handler { public Handler(Looper l){} public Runnable timeout;
public void postDelayed(Runnable r,long ms){if(ms<1000) r.run();else timeout=r;}
public void removeCallbacksAndMessages(Object x){timeout=null;} }''',
'android/os/SystemClock.java':'package android.os; public class SystemClock { public static long elapsedRealtime(){return 50000;} }',
'android/os/Build.java':'package android.os; public class Build { public static class VERSION {public static int SDK_INT=34;} }',
'android/bluetooth/BluetoothDevice.java':'''package android.bluetooth;public class BluetoothDevice {
public static int BOND_BONDED=12;public int getBondState(){return 12;}
public String getName(){return "FT_A9504_TEST";}public String getAddress(){return "00:00:00:00:00:10";}}''',
'android/bluetooth/BluetoothGatt.java':'''package android.bluetooth;public class BluetoothGatt {
public byte[] last;public BluetoothGattService getService(java.util.UUID u){return new BluetoothGattService();}
public boolean setCharacteristicNotification(BluetoothGattCharacteristic c,boolean b){return true;}
public boolean writeDescriptor(BluetoothGattDescriptor d){return true;}
public int writeDescriptor(BluetoothGattDescriptor d,byte[] v){return 0;}
public int writeCharacteristic(BluetoothGattCharacteristic c,byte[] b,int t){last=b;return 0;}
public boolean writeCharacteristic(BluetoothGattCharacteristic c){return true;}}''',
'android/bluetooth/BluetoothGattService.java':'''package android.bluetooth;public class BluetoothGattService{
public BluetoothGattCharacteristic getCharacteristic(java.util.UUID u){return new BluetoothGattCharacteristic(u);}}''',
'android/bluetooth/BluetoothGattCharacteristic.java':'''package android.bluetooth;public class BluetoothGattCharacteristic{
java.util.UUID id;public BluetoothGattCharacteristic(java.util.UUID u){id=u;}
public java.util.UUID getUuid(){return id;} public int getProperties(){return 20;}
public BluetoothGattDescriptor getDescriptor(java.util.UUID u){return new BluetoothGattDescriptor(this);}
public static int WRITE_TYPE_NO_RESPONSE=1;public boolean setValue(byte[] b){return true;}public void setWriteType(int t){} }''',
'android/bluetooth/BluetoothGattDescriptor.java':'''package android.bluetooth;public class BluetoothGattDescriptor {
BluetoothGattCharacteristic c;public BluetoothGattDescriptor(BluetoothGattCharacteristic ch){c=ch;}
public BluetoothGattCharacteristic getCharacteristic(){return c;}
public boolean setValue(byte[] b){return true;}public static byte[] ENABLE_NOTIFICATION_VALUE={1,0};}''',
'WatchLink.java':'''package in.aurawear.lab;
import android.bluetooth.*;
class WatchLink{
 int seq; byte[] frame; TgSession tg; BluetoothGatt gatt=new BluetoothGatt(); BluetoothDevice watch=new BluetoothDevice();
 String result="";boolean restore,finderOff,busy;long lastRing=-10000;static WatchLink screen;WatchLink finderText=this,ring=this;
 int automaticCount=-1; void autoFinished(int n){automaticCount=n;} int saves; void saveReading(int part,String result){saves++;} void setupResult(TgSession s){} void showTg(){}void setText(String a){}void clearFinder(){}boolean sounding;
 boolean play(int s){return sounding=true;}void stop(){sounding=false;}
}''',
'Run.java':'''package in.aurawear.lab;
import static in.aurawear.lab.TgFrames.Request.*;
class Run {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static TgSession begin(){
  WatchLink w=new WatchLink();TgSession s=w.tg=new TgSession(w);s.begin();
  for(int i=0;i<5;i++){check(s.pending!=null);s.descriptor(s.pending,0);}
  check(s.fileSubscribed&&INFO.matches(w.gatt.last));return s;
 }
 static void reads(TgSession s,int pair){
  byte[] info=new byte[20];info[0]=2;info[1]=1;info[2]=52;info[3]=2;info[14]=33;info[15]=3;info[8]=(byte)pair;
  s.incoming("27F2",info);check(BATTERY.matches(s.g.last));
  byte[] b=new byte[14];b[0]=2;b[1]=5;b[6]=46;s.incoming("27F2",b);check(s.level==46);
 }
 public static void main(String[] args){
  TgSession s=begin();s.ui.timeout.run();check(!s.active&&!s.canBind);
  s=begin();reads(s,0);check(s.canBind&&!s.active&&BATTERY.matches(s.g.last));
  s.bind();check(PAIR.matches(s.g.last));s.incoming("27F2",new byte[]{4,1,0,1});check(s.blocked&&!s.active);
  s=begin();reads(s,0);s.bind();s.incoming("27F2",new byte[]{4,1,0,0});check(INFO.matches(s.g.last));
  reads(s,1);check(CALL_ADDRESS.matches(s.g.last));byte[] mac=new byte[14];mac[0]=2;mac[1]=4;mac[13]=16;s.incoming("27F2",mac);
  check(!s.active&&s.address.equals(s.owner.watch.getAddress()));s.incoming("27F7",new byte[]{7,2,0});check(s.owner.sounding);
  s.incoming("27F7",new byte[]{7,2,1});check(!s.owner.sounding);
  s=begin();reads(s,1);check(!s.canBind&&s.find);s.ui.timeout.run();check(!s.active);
  check(s.owner.restore);s=begin();s.owner.finderOff=true;reads(s,1);check(!s.find&&s.owner.restore);
  for(int size:new int[]{14,20}){
   s=begin();byte[] wrong=new byte[size];wrong[0]=2;wrong[1]=1;wrong[2]=52;wrong[3]=2;
   if(size==20){wrong[14]=33;wrong[15]=4;}
   s.incoming("27F2",wrong);s.bind();s.sync();s.locate(true);
   check(s.blocked&&!s.active&&!s.canBind&&INFO.matches(s.g.last));
  }
  s=begin();reads(s,1);s.ui.timeout.run();s.model=42;s.locate(true);check(!s.locating);
  s.model=564;s.protocol=801;s.locate(true);check(s.active&&s.g.last[0]==3&&s.g.last[1]==18&&(s.g.last[2]&255)==170);
  s.ui.timeout.run();check(!s.active&&s.g.last[2]==85);
  s.poll();check(BATTERY.matches(s.g.last));byte[] update=new byte[13];update[0]=2;update[1]=5;update[6]=39;
  s.incoming("27F2",update);check(s.level==39&&!s.active);
  s.sync();check(s.active&&s.g.last[1]==3);
  s.incoming("27F7",new byte[]{8,-18});check(s.data.index==1&&s.g.last[1]==7);
  s.ui.timeout.run();check(s.data.index==1&&s.repeated);s.ui.timeout.run();check(s.data.index==2&&s.g.last[0]==51);
  s.ui.timeout.run();check(s.active&&s.history&&s.g.last[14]==0);s.ui.timeout.run();check(s.active&&!s.history&&s.g.last[13]==16&&s.g.last[14]==1);
  s.ui.timeout.run();check(s.history&&s.g.last[14]==0);s.ui.timeout.run();check(!s.active&&!s.syncing);
  s.configure(WatchSettings.WAKE,true,0,0);check(s.active&&s.g.last[1]==40);
  s.incoming("27F2",new byte[]{3,41});check(s.active);
  s.incoming("27F2",new byte[]{3,40});check(!s.active&&s.pendingSetting==null);
  s.configure(WatchSettings.QUIET,true,1200,510);s.ui.timeout.run();check(!s.active&&s.pendingSetting==null);
  s.data.values[1]="62 bpm";s.one(2);check(s.active&&s.g.last[14]==1);
  s.ui.timeout.run();check(s.g.last[14]==0);
  s.ui.timeout.run();check(!s.active&&s.data.values[1].equals("62 bpm"));
  s.one(3);check(s.g.last[1]==4);s.ui.timeout.run();check(s.active&&s.repeated);s.ui.timeout.run();check(!s.active);
  check(s.owner.saves==0);
  for(int pass=1;pass<=2;pass++){
   s.sync();s.incoming("27F7",new byte[]{8,-18});
   s.incoming("27F7",new byte[]{8,7,1,10,-22,7,12,29,0,0,0,1,0,4});
   s.incoming("27F7",new byte[]{8,7,3,2,1,64});
   s.incoming("27F7",new byte[]{8,-18});
   check(s.owner.saves==pass);
   s.ui.timeout.run();s.ui.timeout.run();
   s.ui.timeout.run();s.ui.timeout.run();check(!s.active&&s.owner.saves==pass);
  }
  s.one(3);s.incoming("27F7",new byte[]{8,4,1,10,-22,7,12,29,0,0,-107,1,0,0});
  s.incoming("27F7",new byte[]{8,-18});check(s.owner.saves==3);
  s.one(4);check(s.g.last[13]==16);
  byte[] raw=new byte[46];
  Health.le(raw).putInt(0xaddaadda).put((byte)1).putShort((short)44).putShort((short)4).putShort((short)s.owner.seq)
   .put(12,(byte)16).putShort(16,(short)1).putInt(20,6).putShort(25,(short)2026).put(27,(byte)12).put(28,(byte)29)
   .putInt(38,200).put(42,(byte)42).putShort(44,(short)Alerts.crc(raw,0,44));
  for(int i=0;i<46;i+=19)s.incoming("27F7",Alerts.chunk(raw,i));
  check(!s.active&&s.owner.saves==4&&s.data.values[4].contains("42 stress"));
  s.sync(true);s.incoming("27F7",new byte[]{8,-18});s.ui.timeout.run();s.ui.timeout.run();
  for(int n=0;n<2;n++){
   byte[] small=new byte[30];
   Health.le(small).putInt(0xaddaadda).put((byte)1).putShort((short)28).putShort((short)4).putShort((short)s.owner.seq)
    .put(12,(byte)1).putShort(16,(short)1).putShort(28,(short)Alerts.crc(small,0,28));
   for(int i=0;i<30;i+=19)s.incoming("27F7",Alerts.chunk(small,i));
   if(n==0)check(s.history&&s.data.index==2);
  }
  check(s.data.index==4&&!s.data.success[2]);s.ui.timeout.run();s.ui.timeout.run();
  check(!s.active&&s.owner.automaticCount==0&&s.owner.saves==4&&s.syncStatus.contains("0/4"));
  for(int n=1;n<=2;n++){
   s.one(0);check(s.active&&s.g.last[1]==3);
   s.incoming("27F7",new byte[]{8,3,1,9,-22,7,12,29,0,0,0,0,0});
   byte[] stats=new byte[20];stats[0]=8;stats[1]=3;stats[2]=2;Health.le(stats).putInt(4,n*100);
   s.incoming("27F7",stats);s.incoming("27F7",new byte[]{8,-18});
   check(!s.active&&s.data.values[0].contains(n*100+" steps"));
  }
  s.one(4);Health.le(raw).putShort(9,(short)s.owner.seq).putShort(16,(short)0).putShort(44,(short)Alerts.crc(raw,0,44));
  for(int i=0;i<46;i+=19)s.incoming("27F7",Alerts.chunk(raw,i));
  check(s.history&&s.active&&s.g.last[14]==0);
  Health.le(raw).putShort(9,(short)s.owner.seq).putShort(16,(short)1).put(42,(byte)37).putShort(44,(short)Alerts.crc(raw,0,44));
  for(int i=0;i<46;i+=19)s.incoming("27F7",Alerts.chunk(raw,i));
  check(!s.active&&s.data.values[4].contains("37 stress")&&s.owner.saves==7);
  s.sync(true);
  s.incoming("27F7",new byte[]{8,3,1,9,-22,7,12,29,0,0,0,0,0});
  byte[] walk=new byte[20];walk[0]=8;walk[1]=3;walk[2]=2;Health.le(walk).putInt(4,350);
  s.incoming("27F7",walk);s.incoming("27F7",new byte[]{8,-18});
  s.incoming("27F7",new byte[]{8,-18});
  check(s.data.index==1&&s.repeated);s.incoming("27F7",new byte[]{8,-18});
  for(int i=0;i<4;i++)s.ui.timeout.run();
  check(s.readState==3);check(!s.active&&s.missing==22&&s.owner.automaticCount==1&&s.missingNames().contains("Stress"));
  s.sync(true,s.missing);check(s.data.index==1&&s.data.success[0]);
  s.ui.timeout.run();check(s.data.index==1&&s.repeated);s.ui.timeout.run();check(s.data.index==2);
  Health.le(raw).putShort(9,(short)s.owner.seq).put(12,(byte)1).putShort(16,(short)0).putShort(44,(short)Alerts.crc(raw,0,44));
  for(int i=0;i<46;i+=19)s.incoming("27F7",Alerts.chunk(raw,i));
  check(s.history&&s.g.last[14]==0);
  s.ui.timeout.run();check(s.data.index==4);s.ui.timeout.run();s.ui.timeout.run();
  check(!s.active&&s.syncStatus.contains("0/3")&&s.data.values[0].contains("350 steps"));
  s.one(1);s.incoming("27F7",new byte[]{8,-18});check(s.repeated);
  s.incoming("27F7",new byte[]{8,7,1,10,-22,7,12,29,0,0,0,1,0,4});
  s.incoming("27F7",new byte[]{8,7,3,2,1,72});
  s.incoming("27F7",new byte[]{8,-18});
  check(s.readState==2&&s.missing==20);check(!s.active&&s.data.success[1]&&s.results[1].contains("retry")&&s.fullReport.contains("0/3"));
  s.syncClock();check(s.active&&s.clockPending&&s.g.last.length==16&&s.g.last[1]==1);
  s.incoming("27F7",new byte[]{3,1});s.incoming("27F2",new byte[]{3,40});check(s.clockPending);
  s.incoming("27F2",new byte[]{3,1,0});check(!s.active&&s.clockStatus.contains("verify"));
  s.syncClock();s.ui.timeout.run();check(!s.active&&!s.clockPending&&s.clockStatus.contains("No clock reply"));
  s.sync(false,3);
  check(s.syncing&&s.requestChange(WatchSettings.WAKE,true,0,0));
  check(!s.requestChange(WatchSettings.HEART,true,0,600)&&s.change!=null);
  s.data.valid=true;s.advance();
  check(s.pendingSetting==WatchSettings.WAKE&&s.resumeMetric==1&&!s.syncing);
  s.incoming("27F2",new byte[]{3,40});
  check(s.syncing&&s.data.index==1&&s.resumeMetric==-1);
  s.data.valid=true;s.advance();check(s.available());
  s.poll();check(s.requestChange(null,false,0,0)&&!s.clockPending);
  s.incoming("27F2",update);check(s.clockPending&&s.change==null);
  s.ui.timeout.run();check(s.available());
  s.owner.frame=new byte[]{1};check(s.requestChange(WatchSettings.WAKE,false,0,0));
  s.dropChange("Cancelled");s.owner.frame=null;s.dispatchChange();check(s.available());
  s.poll();check(s.requestChange(WatchSettings.WAKE,false,0,0));s.ui.timeout.run();
  check(s.change==null&&s.polling);s.polling=s.active=false;
  s.owner.busy=true;check(!s.requestChange(null,false,0,0));s.owner.busy=false;
  s.poll();check(s.requestChange(null,false,0,0));s.cancel();check(s.change==null);
  s.protocol=800;s.syncClock();check(!s.active);s.protocol=801;s.pair=0;s.syncClock();check(!s.active);
  System.out.println("Simulated TouchGUI session tests passed");
 }
}'''
}
with TemporaryDirectory() as tmp:
 for name,src in files.items():
  p=Path(tmp)/name;p.parent.mkdir(exist_ok=True,parents=True);p.write_text(src)
 run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',tmp,*files,*[str(root/x) for x in ('TgSession.java','WatchClock.java','TgFrames.java','WatchProfiles.java','Fastrack.java','Health.java','Alerts.java','WatchSettings.java')]],cwd=tmp,check=True)
 run(['java','-cp',tmp,'in.aurawear.lab.Run'],check=True)
