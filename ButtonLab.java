package in.aurawear.lab;
import android.app.*;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;

final class ButtonLab implements Runnable {
 final Main a;
 final WatchLink owner;
 final android.bluetooth.BluetoothGatt link;
 final AlertDialog dialog;
 final ButtonProbe probe=new ButtonProbe();
 long start;
 boolean active;
 ButtonLab(Main a){
  this.a=a;owner=WatchLink.current;link=a.link;
  dialog=new AlertDialog.Builder(a).setTitle("Lower button test")
    .setMessage("Start on the watch face. Keep this screen open. Press the lower button once only when prompted. Return to the face between presses using the crown or back gesture. Don’t start a workout.\n\n36 seconds • no button changes. Only counts and possible matches are shown.")
    .setPositiveButton("Start",null).setNegativeButton("Close",null).create();
  dialog.setOnDismissListener(d->stop());
  dialog.setOnKeyListener((d,key,e)->{
   InputDevice dev=e.getDevice();
   if(active&&dev!=null&&dev.isExternal()&&e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0)
    probe.add("key:"+e.getDeviceId()+":"+key,SystemClock.elapsedRealtime()-start,true);
   return false;
  });
  dialog.show();
  Button b=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
  if(!connected()){
   dialog.setMessage("Connect your paired Optimus 2 Pro first. This test checks for a signal, not Calculator support.");
   b.setEnabled(false);
  }else b.setOnClickListener(v->{
   if(!connected()||!owner.tg.available()||owner.tg.locating||owner.wrist.walk!=null||owner.wrist.focus!=0||a.began>=0||a.learning!=null){
    Toast.makeText(a,"Finish active tests, walk, timer or sync, then try again",Toast.LENGTH_LONG).show();return;
   }
   b.setVisibility(View.GONE);
   active=true;owner.probe=this;start=SystemClock.elapsedRealtime();
   dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
   run();
  });
 }
 boolean connected(){
  return owner!=null&&owner==WatchLink.current&&link!=null&&link==owner.gatt&&a.link==link&&owner.compatible();
 }
 void event(String id,byte[] data,long t){
  if(active&&connected())probe.add(Finder.signature(id,data),t-start,false);
 }
 void stop(){
  active=false;a.ui.removeCallbacks(this);probe.bits.clear();
  dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  if(owner!=null&&owner.probe==this){
   owner.probe=null;
   if(connected()){owner.schedule();owner.wrist.queue();}
  }
 }
 public void run(){
  if(!active)return;
  long elapsed=SystemClock.elapsedRealtime()-start;
  if(!connected()||!a.foreground||owner.probe!=this){
   dialog.setMessage("Test interrupted • reconnect and try again");stop();return;
  }
  if(elapsed>=ButtonProbe.END){
   dialog.setTitle("Lower button result");dialog.setMessage(probe.finish());stop();return;
  }
  int i=(int)(elapsed/ButtonProbe.SLOT);
  String instruction=i==0?"Keep the watch still":i%2==1?"Press lower button ONCE • "+(i+1)/2+" of 3":"Return to the watch face";
  dialog.setMessage(instruction+"\n\n"+(6-elapsed%6000/1000)+" s left in this step\n\nLeave the phone untouched. Do not start a workout.");
  a.ui.postDelayed(this,250);
 }
}
