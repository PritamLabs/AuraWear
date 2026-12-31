package in.aurawear.lab;

import android.app.*;
import android.bluetooth.BluetoothGatt;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.widget.*;
import java.util.concurrent.CancellationException;

/** One cancellable preparation per activity. No watch write until a slot is confirmed. */
final class MotionInstaller {
 static final int PICK=841;
 final Main a;
 AlertDialog dialog;
 volatile int generation;
 volatile boolean stopped;
 boolean picking;
 int frame,layout,tint;
 boolean ticks;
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
  generation++;stopped=true;picking=false;
  if(dialog!=null)dialog.dismiss();
  dialog=null;target=null;gatt=null;
 }
 boolean current(int tag){
  return tag==generation&&!stopped&&dialog!=null&&dialog.isShowing()&&!a.isDestroyed()&&!a.isFinishing();
 }
 void open(DialStudio design,boolean four){
  if(design==null||design.gallery==null||four!=(design.gallery.id<50)||design.analog)return;
  if(dialog!=null&&dialog.isShowing())return;
  WatchLink link=WatchLink.current;
  if(link!=null&&link.dial.active()){a.studio.note("A watch transfer is already running");return;}
  stopped=false;int tag=++generation;
  frame=design.gallery.id;layout=design.layoutIndex;tint=design.clockTone;ticks=design.ticks;
  dialog=new AlertDialog.Builder(a).setTitle(Signature.names[frame]+(four?" · Four dials":" · Animation"))
   .setMessage("Preparing ten animation frames…").setNegativeButton("Cancel",null)
   .setPositiveButton("Choose ZIP",null).create();
  dialog.setOnDismissListener(d->{if(tag==generation){generation++;stopped=true;picking=false;dialog=null;target=null;gatt=null;}});
  dialog.show();
  Button pick=dialog.getButton(AlertDialog.BUTTON_POSITIVE);pick.setVisibility(android.view.View.GONE);
  pick.setOnClickListener(v->{
   if(!current(tag)||picking)return;
   try{
    picking=true;
    a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),PICK);
   }catch(RuntimeException e){picking=false;dialog.setMessage("File picker unavailable");}
  });
  if(link==null||!link.compatible()){dialog.setMessage("Connect your paired Optimus 2 Pro first. No photo or animation sent.");return;}
  target=link;gatt=link.gatt;
  if(a.studio.pack==null&&!a.studio.packFile().isFile()){setup();return;}
  build(tag,null);
 }
 private WatchLink target;
 private BluetoothGatt gatt;
 void setup(){
  dialog.setMessage("Choose the original custom_FT_A9504.zip once. Aura uses the verified clock layout to build a moving face.");
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setText("Choose ZIP");
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setVisibility(android.view.View.VISIBLE);
 }
 boolean result(int request,int result,Intent data){
  if(request!=PICK)return false;
  if(!picking||!current(generation))return true;
  picking=false;
  if(result==Activity.RESULT_OK&&data!=null&&data.getData()!=null&&"content".equals(data.getData().getScheme()))build(generation,data.getData());
  return true;
 }
 void build(int tag,Uri uri){
  if(!current(tag))return;
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setVisibility(android.view.View.GONE);
  dialog.setMessage("Checking template and rendering ten frames…");
  if(target!=WatchLink.current||target.gatt!=gatt||!target.compatible()){
   dialog.setMessage("Watch connection changed. Reconnect, then start a new install.");return;
  }
  target.tg.editing();
  final int id=frame;
  final A9504 cached=a.studio.pack;
  final DialStudio worker=new DialStudio(a);
  worker.preset(new Signature(id));worker.backgroundOnly=true;
  worker.layoutIndex=layout;worker.clockTone=tint;worker.ticks=ticks;
  new Thread(()->{
   A9504 pack;
   try{pack=uri==null&&cached!=null?cached:a.studio.readPack(uri);}
   catch(Exception e){a.ui.post(()->{if(current(tag))setup();});return;}
   try{
    byte[] bytes=worker.animation(pack,()->stopped||generation!=tag);
    a.ui.post(()->{
     if(!current(tag))return;
     a.studio.pack=pack;awaitIdle(tag,id,bytes,0);
    });
   }catch(CancellationException ignored){}
   catch(RuntimeException|OutOfMemoryError e){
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
  link.dial.start(bytes,id);
  if(!link.dial.active()){retry(tag,link.dial.status,()->awaitIdle(tag,id,bytes,0));return;}
  dialog.dismiss();
  a.studio.progress(link);
 }
}
