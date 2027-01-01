package in.aurawear.lab;

import android.app.AlertDialog;
import android.util.AtomicFile;
import java.io.*;

/** Legacy, per-watch opt-ins only. A new installation never needs a document. */
final class CrownSetup {
 private static final String KEY="classicLayout";
 final Main a;
 CrownSetup(Main activity){a=activity;}
 private static WatchLink watch(){
  WatchLink w=WatchLink.current;
  return w!=null&&w.compatible()&&w.syncPrefs!=null?w:null;
 }
 private AtomicFile file(WatchLink w){
  if(w==null)return null;
  String name=w.syncPrefs.getString(KEY,"");
  if(!name.matches("[0-9a-f-]{36}"))return null;
  return new AtomicFile(new File(a.getNoBackupFilesDir(),"classic-"+name));
 }
 boolean saved(){return file(watch())!=null;}
 void forget(){
  WatchLink w=watch();AtomicFile f=file(w);
  if(f==null){a.studio.note("No saved layout for this watch");return;}
  new AlertDialog.Builder(a).setTitle("Forget the saved layout?")
   .setMessage("Only the copy on this phone will be removed.")
   .setNegativeButton("Cancel",null).setPositiveButton("Forget",(d,i)->{
    w.syncPrefs.edit().remove(KEY).apply();
    new Thread(f::delete,"Aura-forget").start();a.studio.note("Local layout removed");
   }).show();
 }
 void open(DialStudio design){
  WatchLink w=watch();AtomicFile f=file(w);
  if(f==null){a.studio.note("No saved hands. Choose Four dials to install.");return;}
  AlertDialog progress=new AlertDialog.Builder(a).setMessage("Checking saved hands…").setNegativeButton("Cancel",null).show();
  new Thread(()->{
   CrownFace source=null;
   try(InputStream in=f.openRead()){source=CrownFace.read(in);}catch(IOException|RuntimeException ignored){}
   CrownFace original=source;
   a.ui.post(()->{
    if(!progress.isShowing()||a.isDestroyed()||a.isFinishing())return;
    progress.dismiss();
    if(w!=watch()||!saved()||original==null){a.studio.note("Saved hands unavailable. No watch changes.");return;}
    a.motionInstall.open(design,false,original);
   });
  },"Aura-saved-hands").start();
 }
}
