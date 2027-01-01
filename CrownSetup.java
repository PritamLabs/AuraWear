package in.aurawear.lab;

import android.app.*;
import android.content.Intent;
import android.net.Uri;
import android.util.AtomicFile;
import java.io.*;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/** A confirmed file stays private to this installation and paired watch. */
final class CrownSetup {
 static final int PICK=852;
 private static final String KEY="classicLayout";
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();
 final Main a;
 private int request;
 private DialStudio pending;
 CrownSetup(Main activity){a=activity;}
 private boolean live(int tag){return request==tag&&!a.isDestroyed()&&!a.isFinishing();}
 private static WatchLink watch(){
  WatchLink w=WatchLink.current;
  return w!=null&&w.compatible()&&w.syncPrefs!=null?w:null;
 }
 private AtomicFile file(WatchLink w,boolean create){
  if(w==null)return null;
  String name=w.syncPrefs.getString(KEY,"");
  if(!name.matches("[0-9a-f-]{36}")){
   if(!create)return null;
   name=UUID.randomUUID().toString();
   w.syncPrefs.edit().putString(KEY,name).apply();
  }
  return new AtomicFile(new File(a.getNoBackupFilesDir(),"classic-"+name));
 }
 boolean saved(){return file(watch(),false)!=null;}
 void forget(){
  WatchLink w=watch();AtomicFile f=file(w,false);
  if(f==null){a.studio.note("No layout for the connected watch");return;}
  new AlertDialog.Builder(a).setTitle("Forget the saved layout?")
   .setMessage("This removes the local copy for this watch. The installed face stays on the watch.")
   .setNegativeButton("Cancel",null).setPositiveButton("Forget",(d,i)->{
    request++;w.syncPrefs.edit().remove(KEY).apply();IO.execute(f::delete);
    a.studio.note("Local layout removed");
   }).show();
 }
 void open(DialStudio design){
  if(design==null||design.gallery==null||design.gallery.id>=50)return;
  int tag=++request;
  WatchLink w=watch();AtomicFile f=file(w,false);
  if(f==null){choose(design,null);return;}
  work(design,tag,()->{
   CrownFace original;
   try(InputStream stream=f.openRead()){original=CrownFace.read(stream);}
   return ()->install(w,design,original);
  });
 }
 private void choose(DialStudio design,String reason){
  new AlertDialog.Builder(a).setTitle(reason==null?"Set up classic hands":"Layout unavailable")
   .setMessage((reason==null?"Use a trusted .watch, .bin or ZIP you have already tested on this Optimus 2 Pro. All three hands must move around one centre.":reason)+
    "\n\nThe check runs on this phone. No digital conversion or watch write. Digital faces work without a file.")
   .setNegativeButton("Cancel",null).setPositiveButton("Check face file",(d,i)->{
    pending=design;
    design.launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),PICK);
   }).show();
 }
 void result(int code,Intent intent){
  DialStudio design=pending;pending=null;
  if(design==null||code!=Activity.RESULT_OK||intent==null)return;
  Uri uri=intent.getData();
  if(uri==null||!"content".equals(uri.getScheme())){choose(design,"Choose a local document from Files.");return;}
  work(design,++request,()->{
   CrownFace source;
   try(InputStream in=a.getContentResolver().openInputStream(uri)){
    if(in==null)throw new IOException();
    source=CrownFace.read(in);
   }
   return ()->confirm(design,source);
  });
 }
 private void confirm(DialStudio design,CrownFace source){
  WatchLink w=watch();
  if(w==null){
   choose(design,"Three centre layers found. Their motion is unverified. Connect the watch that ran this file before saving it.");
   return;
  }
  new AlertDialog.Builder(a).setTitle("Confirm the original face")
   .setMessage("466 × 466 · Three centre layers\n\nOnly continue if you saw the hour, minute and second hands keep time on this watch. File checks cannot prove movement.\n\nAura will keep the original layers, replace the background and save a private copy. Hands can look different from the preview. Experimental. Review the slot before sending.")
   .setNegativeButton("Cancel",null).setPositiveButton("I tested all three",(d,i)->{
    if(w!=watch()){a.studio.note("Watch changed. Nothing saved.");return;}
    AtomicFile f=file(w,true);
    work(design,++request,()->{
     FileOutputStream out=f.startWrite();
     try{source.save(out);f.finishWrite(out);}
     catch(IOException|RuntimeException e){f.failWrite(out);throw e;}
     return ()->install(w,design,source);
    });
   }).show();
 }
 private void install(WatchLink w,DialStudio design,CrownFace source){
  if(w==null||w!=watch()){a.studio.note("Reconnect the same watch and try again");return;}
  a.motionInstall.open(design,false,source);
 }
 private interface Task {Runnable run()throws IOException;}
 private void work(DialStudio design,int tag,Task task){
  AlertDialog progress=new AlertDialog.Builder(a).setMessage("Checking classic layout…")
    .setOnCancelListener(d->{if(request==tag)request++;}).show();
  IO.execute(()->{
   Runnable result;
   try{result=task.run();}
   catch(CrownFace.Rejected e){result=()->choose(design,e.getMessage());}
   catch(IOException|RuntimeException e){result=()->choose(design,"Could not read or save this layout. Choose a smaller, intact file.");}
   Runnable next=result;
   a.ui.post(()->{
    if(!a.isDestroyed())progress.dismiss();
    if(live(tag))next.run();
   });
  });
 }
}
