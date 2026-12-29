package in.aurawear.lab;

import android.bluetooth.*;
import android.os.SystemClock;

/** Owned by the active service. No activity references or automatic retries. */
final class DialUpload {
 final WatchLink link;
 final Runnable timeout=()->timedOut();
 void timedOut(){if(choosing(flow)){stop("Selection expired • no transfer");return;}stop((flow==null?"MTU":flow.stage.toString())+" • No reply • reconnect before retrying");}
 DialFlow flow;
 byte[] prepared;
 String status="No transfer yet";
 int mtu,tx;
 long started;
 boolean active(){return prepared!=null;}
 DialUpload(WatchLink owner){link=owner;}
 String check(){
  if(active())return "A dial transfer is running";
  if(!link.compatible())return "Connect and pair an Optimus 2 Pro first";
  if(!link.tg.available()||link.tg.locating||link.probe!=null)return "Finish the current watch task first";
  if(link.tg.level<30||link.tg.level>100)return "Refresh watch status and charge to at least 30%";
  try{
   if(link.watch.getBondState()!=BluetoothDevice.BOND_BONDED)return "Pair in Android first";
   BluetoothGattService s=link.gatt.getService(TgSession.uuid(0x27f0));
   for(int id:new int[]{0x27f1,0x27f6})
    if((s.getCharacteristic(TgSession.uuid(id)).getProperties()&4)==0)return "Dial channel unavailable";
  }catch(RuntimeException e){return "Check Bluetooth access and reconnect";}
  return null;
 }
 void start(byte[] data){
  String why=check();
  if(why!=null){if(!active())status=why;return;}
  link.busy=true;prepared=data;started=SystemClock.elapsedRealtime();
  status="Checking Bluetooth packet size…";
  if(mtu>=41){begin();return;}
  arm(12000);
  try{if(link.gatt.requestMtu(247))return;}catch(RuntimeException ignored){}
  stop("Bluetooth busy • try again");
 }
 void negotiated(int size,int code){
  if(!active()||flow!=null)return;
  if(code!=0||size<41){stop("Bluetooth packets too small for file verification");return;}
  mtu=size;begin();
 }
 void begin(){
  flow=new DialFlow(prepared,mtu);pump();
 }
 void arm(int ms){
  link.h.removeCallbacks(timeout);link.h.postDelayed(timeout,ms);
 }
 boolean choosing(DialFlow expected){
  return expected!=null&&flow==expected&&flow.stage==DialFlow.Stage.CHOOSE;
 }
 void replace(DialFlow expected,int slot){
  if(!choosing(expected))return;
  if(!link.compatible()||link.tg.level<30||link.tg.level>100||!flow.choose(slot)){
   stop("Could not verify slot or battery • no transfer");return;
  }
  pump();
 }
 void pump(){
  if(flow==null)return;
  if(choosing(flow)){
   status="All "+flow.slots+" slots are listed. Select an inactive, removable face or cancel.";
   arm(90000);return;
  }
  if(flow.ended()){
   stop(flow.error==null?"Watch acknowledged the dial • check its display":flow.error+flow.detail()+" • MTU "+mtu+(flow.stage==DialFlow.Stage.FAILED&&flow.error.startsWith("OPEN • watch code")?" • request declined, no file data sent":" • reconnect before retrying"));return;
  }
  if(SystemClock.elapsedRealtime()-started>600000){stop("Transfer exceeded ten minutes");return;}
  if(flow.writing||flow.waitReply)return;
  if(!link.compatible()){stop("Watch connection changed");return;}
  tx=flow.fileChannel()?0x27f6:0x27f1;
  byte[] packet=flow.next();
  status=flow.stage+"  ·  "+(100*flow.confirmed/prepared.length)+"% confirmed";
  arm(flow.stage==DialFlow.Stage.FINISH?60000:flow.stage==DialFlow.Stage.VERIFY?30000:15000);
  if(!link.tg.write(tx,packet))stop("Bluetooth write failed at "+flow.stage+" • reconnect");
 }
 void written(BluetoothGattCharacteristic c,int code){
  if(flow==null||!flow.writing||!c.getUuid().equals(TgSession.uuid(tx)))return;
  if(code!=0){stop("Bluetooth write error "+code);return;}
  flow.written();pump();
 }
 boolean incoming(String id,byte[] b){
  if(flow==null||!("27F7".equals(id)||"27F2".equals(id)))return false;
  if(!flow.reply("27F7".equals(id),b))return false;
  pump();return true;
 }
 void stop(String reason){
  if(!active())return;
  link.h.removeCallbacks(timeout);
  status=reason+(flow==null?"":" • "+flow.confirmed+" B confirmed");
  prepared=null;flow=null;link.busy=false;
 }
 void disconnected(){mtu=0;stop("Link lost • dial not confirmed");}
}
