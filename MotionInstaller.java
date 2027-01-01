package in.aurawear.lab;

import android.app.*;
import android.bluetooth.BluetoothGatt;
import android.widget.*;
import java.util.concurrent.CancellationException;

/** One cancellable preparation per activity. No watch write until a slot is confirmed. */
final class MotionInstaller {
 final Main a;
 AlertDialog dialog;
 volatile int generation;
 volatile boolean stopped;
 int frame,layout,tint,designCrop,designSize;
 boolean ticks,lighting;
 A9504.Timing timing;
 private CrownFace crown;
 // Keep a single action in the same dialog while a health read is finishing.
 void retry(int tag,String why,Runnable run){
  if(!current(tag))return;
  dialog.setMessage(why);
  Button pick=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
  pick.setText("Try again");
  pick.setOnClickListener(v->{
   if(!current(tag))return;
   pick.setVisibility(android.view.View.GONE);run.run();
  });
  pick.setVisibility(android.view.View.VISIBLE);
 }
 MotionInstaller(Main main){a=main;}
 void cancel(){
  generation++;stopped=true;
  if(dialog!=null)dialog.dismiss();
  dialog=null;target=null;gatt=null;crown=null;
 }
 boolean current(int tag){
  return tag==generation&&!stopped&&dialog!=null&&dialog.isShowing()&&!a.isDestroyed()&&!a.isFinishing();
 }
 void open(DialStudio design,boolean four){open(design,four,null);}
 void open(DialStudio design,boolean four,CrownFace original){
  if(design==null||design.gallery==null||(four&&original!=null)||(four||original!=null)!=(design.gallery.id<50)||design.analog)return;
  if(dialog!=null&&dialog.isShowing())return;
  WatchLink link=WatchLink.current;
  if(link!=null&&link.dial.active()){a.studio.note("A watch transfer is already running");return;}
  crown=original;stopped=false;int tag=++generation;
  timing=design.timing;frame=design.gallery.id;layout=design.layoutIndex;tint=design.clockTone;ticks=design.ticks;lighting=design.gallery.lighting;
  if(design.gallery.frames!=null){
   designCrop=design.gallery.frames.crop;designSize=design.gallery.frames.size;
  }
  dialog=new AlertDialog.Builder(a).setTitle(Signature.names[frame]+(four?" · Four dials":crown!=null?" · Classic hands":" · Animation"))
   .setMessage("Preparing animation…").setNegativeButton("Cancel",null)
   .setPositiveButton("Try again",null).create();
  dialog.setOnDismissListener(d->{if(tag==generation){generation++;stopped=true;dialog=null;target=null;gatt=null;crown=null;}});
  dialog.show();
  Button pick=dialog.getButton(AlertDialog.BUTTON_POSITIVE);pick.setVisibility(android.view.View.GONE);
  if(link==null||!link.compatible()){dialog.setMessage("Connect your paired Optimus 2 Pro first. No photo or animation sent.");return;}
  target=link;gatt=link.gatt;
  build(tag);
 }
 private WatchLink target;
 private BluetoothGatt gatt;
 void build(int tag){
  if(!current(tag))return;
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setVisibility(android.view.View.GONE);
  dialog.setMessage("Rendering "+timing.count+" frames on this phone…");
  if(target!=WatchLink.current||target.gatt!=gatt||!target.compatible()){
   dialog.setMessage("Watch connection changed. Reconnect, then start a new install.");return;
  }
  target.tg.editing();
  final int id=frame;
  final CrownFace donor=crown;
  final A9504 cached=a.studio.pack;
  final DialStudio worker=new DialStudio(a);
  worker.preset(new Signature(id));worker.backgroundOnly=true;worker.timing=timing;
  worker.layoutIndex=layout;worker.clockTone=tint;worker.ticks=ticks;worker.gallery.lighting=lighting;
  if(worker.gallery.frames!=null){
   worker.gallery.frames.crop=designCrop;
   worker.gallery.frames.size=designSize;
  }
  new Thread(()->{
   try{
    if(worker.gallery.frames!=null){
     worker.gallery.frames.load(a.getAssets(),1,()->stopped||generation!=tag);
     if(stopped||generation!=tag)return;
    }
    A9504 pack=donor!=null||cached!=null?cached:a.studio.readPack();
    byte[] bytes=donor==null?worker.animation(pack,()->stopped||generation!=tag)
      :worker.classic(donor,()->stopped||generation!=tag);
    a.ui.post(()->{
     if(!current(tag))return;
     if(donor==null)a.studio.pack=pack;awaitIdle(tag,id,bytes,0);
    });
   }catch(CancellationException ignored){}
   catch(Exception|OutOfMemoryError e){
    a.ui.post(()->{if(current(tag))dialog.setMessage("Animation could not be validated. No still image sent.");});
   }
  },"Aura-motion").start();
 }
 void awaitIdle(int tag,int id,byte[] bytes,int tries){
  if(!current(tag))return;
  if(target!=WatchLink.current||target.gatt!=gatt||!target.compatible()){
   dialog.setMessage("Watch changed or disconnected. Reconnect and try again.");return;
  }
  if(!a.foreground||WatchLink.screen!=a){
   if(tries<300)a.ui.postDelayed(()->awaitIdle(tag,id,bytes,tries+1),500);
   else dialog.setMessage("Session expired. Nothing sent.");
   return;
  }
  target.tg.editing();
  if(target.dial.active()){retry(tag,"A watch transfer is running. Wait for it to finish.",()->awaitIdle(tag,id,bytes,0));return;}
  if(!target.tg.available()||target.tg.locating||target.probe!=null){
   if(tries>=300){retry(tag,"The watch is still busy. Your animation is ready.",()->awaitIdle(tag,id,bytes,0));return;}
   if(tries%2==0)dialog.setMessage((target.tg.syncing?"Finishing sync":"Waiting for the watch")+"  ·  "+(tries/2)+" s\nYour animation is ready. Slot selection opens automatically.");
   a.ui.postDelayed(()->awaitIdle(tag,id,bytes,tries+1),500);return;
  }
  String issue=target.dial.check();
  if(issue!=null){retry(tag,issue,()->awaitIdle(tag,id,bytes,0));return;}
  final WatchLink link=target;
  link.dial.start(bytes,id,null,crown);
  if(!link.dial.active()){retry(tag,link.dial.status,()->awaitIdle(tag,id,bytes,0));return;}
  dialog.dismiss();
  a.studio.progress(link);
 }
}
