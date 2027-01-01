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
 private int reviewToken;
 private DialFlow replacing;
 private int replaceKey;
 private String preview;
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
  open(design,four,original,0);
 }
 private void open(DialStudio design,boolean four,CrownFace original,int reviewRequest){
  if(design==null||design.gallery==null||(four&&original!=null)||(four||original!=null)!=(design.gallery.id<50)||design.analog)return;
  if(dialog!=null&&dialog.isShowing())return;
  WatchLink link=WatchLink.current;
  if(link!=null&&link.dial.active()&&!(link.dial.inspecting&&link.dial.completed==null)){a.studio.note("A watch transfer is already running");return;}
  crown=original;stopped=false;int tag=++generation;reviewToken=reviewRequest;
  replacing=reviewRequest==0?design.replacing:null;replaceKey=design.replaceKey;preview=null;
  timing=reviewToken==0?design.timing:A9504.Timing.COMPACT;
  frame=design.gallery.id;layout=design.layoutIndex;tint=design.clockTone;ticks=design.ticks;lighting=design.gallery.lighting;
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
  dialog.setMessage(reviewToken==0?"Rendering "+timing.count+" frames on this phone…":
    "Preparing a Compact copy. Installed faces will stay in place. Aura will check for free space twice.");
  if(target!=WatchLink.current||target.gatt!=gatt||!target.compatible()){
   dialog.setMessage("Watch connection changed. Reconnect, then start a new install.");return;
  }
  target.tg.editing();
  final int id=frame;
  final CrownFace donor=crown;
  final A9504 cached=a.studio.pack;
  final DialStudio worker=snapshot(id);worker.cacheArt=true;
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
     preview=worker.lastArt;
     if(donor==null)a.studio.pack=pack;awaitIdle(tag,id,bytes,0);
    });
   }catch(CancellationException ignored){}
   catch(Exception|OutOfMemoryError e){
    a.ui.post(()->{if(current(tag))dialog.setMessage("Animation could not be validated. No still image sent.");});
   }
  },"Aura-motion").start();
 }
 private DialStudio snapshot(int id){
  // Do not retain the decoded artwork or write a temporary choice to preferences.
  DialStudio copy=new DialStudio(a);
  copy.preset(new Signature(id));copy.backgroundOnly=true;copy.timing=timing;
  copy.layoutIndex=layout;copy.clockTone=tint;copy.ticks=ticks;copy.gallery.lighting=lighting;
  if(copy.gallery.frames!=null){
   copy.gallery.frames.crop=designCrop;copy.gallery.frames.size=designSize;
  }
  return copy;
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
  if(target.dial.active()&&target.dial.inspecting&&target.dial.completed==null&&tries<60){
   dialog.setMessage("Waiting for the watch face list…");
   a.ui.postDelayed(()->awaitIdle(tag,id,bytes,tries+1),500);return;
  }
  if(target.dial.active()){retry(tag,"A watch transfer is running. Wait for it to finish.",()->awaitIdle(tag,id,bytes,0));return;}
  if(!target.tg.available()||target.tg.locating||target.probe!=null){
   if(tries>=300){retry(tag,"The watch is still busy. Your animation is ready.",()->awaitIdle(tag,id,bytes,0));return;}
   if(tries%2==0)dialog.setMessage((target.tg.syncing?"Finishing sync":"Waiting for the watch")+"  ·  "+(tries/2)+" s\nYour animation is ready. Aura will check the watch for space.");
   a.ui.postDelayed(()->awaitIdle(tag,id,bytes,tries+1),500);return;
  }
  String issue=target.dial.check();
  if(issue!=null){retry(tag,issue,()->awaitIdle(tag,id,bytes,0));return;}
  final WatchLink link=target;
  if(reviewToken!=0&&!link.dial.canReview(reviewToken)){
   dialog.setMessage("Review expired. Open the animation again.");return;
  }
  link.dial.install(bytes,id,null,crown,reviewToken!=0,preview,replacing,replaceKey);
  if(!link.dial.active()){retry(tag,link.dial.status,()->awaitIdle(tag,id,bytes,0));return;}
  final int request=link.dial.request;
  final BluetoothGatt connection=gatt;
  final CrownFace original=crown;
  final DialStudio options=snapshot(id);
  dialog.dismiss();
  a.studio.progress(link,null,()->{
   if(WatchLink.current!=link||WatchLink.screen!=a||!a.foreground||link.gatt!=connection||
       !link.compatible()||!link.dial.canReview(request)){
    a.studio.note("Connection changed. Open the animation again.");return;
   }
   open(options,id<50&&original==null,original,request);
  });
 }
}
