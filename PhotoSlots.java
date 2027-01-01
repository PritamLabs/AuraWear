package in.aurawear.lab;

import android.app.*;
import android.bluetooth.BluetoothGatt;
import android.graphics.*;
import android.view.*;
import android.widget.*;


/** The preview owns only the selection. DialUpload owns a confirmed transfer. */
final class PhotoSlots extends PhotoUi {
 final PhotoFaces editor;
 final Bitmap photo;
 final int layout,tint;
 final DialFlow original;final int keyToReplace;
 LinearLayout rail;
 HorizontalScrollView carousel;
 TextView help,refresh,install;
 DialFlow list;
 int generation,selected;
 WatchLink watch;
 BluetoothGatt connection;
 byte[] ready;
 String thumbnail;
 boolean committed;
 PhotoSlots(PhotoFaces ui){
  super(ui.a);original=ui.replacing;keyToReplace=ui.replaceKey;editor=ui;photo=ui.frame;layout=ui.index;tint=a.studio.inks[ui.tone];
 }
 boolean current(int tag){
  return generation==tag&&editor.slots==this&&editor.sheet!=null&&editor.sheet.isShowing()&&editor.attached();
 }
 void cancel(){
  ++generation;
  if(watch!=null&&!committed)watch.dial.leavePanel(ready);
  watch=null;list=null;
 }
 void open(){
  LinearLayout root=column();root.setBackgroundColor(BG);header(root,"Preview",editor::preview);
  ScrollView scroll=new ScrollView(a);scroll.setFillViewport(true);root.addView(scroll,fill());
  LinearLayout body=column();body.setGravity(Gravity.CENTER_HORIZONTAL);body.setPadding(0,d(15),0,d(6));scroll.addView(body);
  body.addView(new Space(a),fill());
  int size=editor.diameter(.38f);
  body.addView(editor.new Clock(),size,size);body.addView(new Space(a),fill());
  LinearLayout label=row();label.setPadding(d(18),d(8),d(18),d(8));body.addView(label,-1,-2);
  for(int i=0;i<2;i++){
   View line=new View(a);line.setBackgroundColor(LINE);label.addView(line,new LinearLayout.LayoutParams(0,d(1),1));
   if(i==0)label.addView(text("   On your watch   ",14,MUTED));
  }
  carousel=new HorizontalScrollView(a);rail=row();carousel.addView(rail);body.addView(carousel,-1,-2);
  carousel.setHorizontalScrollBarEnabled(false);carousel.setClipToPadding(false);carousel.setPadding(d(12),0,d(12),0);
  help=text("",14,MUTED);help.setPadding(d(20),d(8),d(20),0);body.addView(help,-1,-2);
  refresh=text("Refresh watch faces",15,WHITE);body.addView(refresh,-1,d(48));body.addView(new Space(a),fill());
  LinearLayout footer=column();footer.setPadding(d(19),d(10),d(19),d(18));root.addView(footer,-1,-2);
  install=pill("Install on Device",()->confirm(selected));footer.addView(install,-1,-2);
  editor.display(root,BG,editor::preview);
  prepare();
 }
 void enable(boolean on){install.setEnabled(on);install.setAlpha(on?1:.4f);}
 void status(String info,String button,Runnable run){
  help.setText(info);refresh.setVisibility(run==null?View.INVISIBLE:View.VISIBLE);
  refresh.setText(button);if(run!=null)action(refresh,run);
 }
 void clear(){
  enable(false);rail.removeAllViews();list=null;selected=0;
 }
 void retry(String info){
  clear();status(info,"Refresh watch faces",()->prepare());
 }
 void prepare(){
  cancel();clear();committed=false;
  final int tag=generation;
  if(ready!=null){connect(tag);return;}
  final A9504 cached=a.studio.pack;
  status("Preparing photo…","",null);
  new Thread(()->{
   try{
    A9504 pack=cached!=null?cached:a.studio.readPack();
    Bitmap small=Bitmap.createScaledBitmap(photo,262,262,true);
    byte[] file=pack.custom(layout,DialStudio.pixels(photo),DialStudio.pixels(small));
    A9504.numbersOnly(file);
    byte[] out=tint==WHITE?file:A9504.clock(file,tint,null);
    A9504.check(out);if(A9504.isMotion(out))throw new IllegalArgumentException();
    String preview=InstalledFaces.encode(small);
    if(small!=photo)small.recycle();
    a.ui.post(()->{
     if(!current(tag))return;
     a.studio.pack=pack;ready=out;thumbnail=preview;connect(tag);
    });
   }catch(Exception|OutOfMemoryError ex){
    a.ui.post(()->{if(current(tag))retry("Could not prepare the photo. Go back and try the original white clock.");});
   }
  },"Aura-photo-pack").start();
 }
 boolean linked(){
  return watch!=null&&watch==WatchLink.current&&watch.gatt==connection&&watch.compatible()&&WatchLink.screen==a;
 }
 void connect(int tag){
  watch=WatchLink.current;
  if(watch==null||!watch.compatible()){retry("Connect your paired Optimus 2 Pro to read its faces.");return;}
  connection=watch.gatt;watch.tg.editing();waitForWatch(tag,0);
 }
 void waitForWatch(int tag,int tries){
  if(!current(tag))return;
  if(!linked()){retry("Connection changed. Reconnect before checking slots.");return;}
  if(!watch.tg.available()&&(!watch.busy||watch.dial.inspecting&&watch.dial.completed==null)&&tries<40){
   status("Waiting for the current watch task…","",null);
   a.ui.postDelayed(()->waitForWatch(tag,tries+1),400);return;
  }
  String reason=watch.dial.check();
  if(reason!=null){retry(reason);return;}
  status("Reading watch faces…","",null);
  watch.dial.install(ready,-1,thumbnail,null,false,thumbnail,original,keyToReplace);poll(tag);
 }
 void poll(int tag){
  if(!current(tag)||committed)return;
  if(!linked()){cancel();retry("Connection changed. Refresh before sending.");return;}
  DialUpload u=watch.dial;
  if(u.prepared!=ready||!u.panel){retry(u.active()?"Another watch task started":u.status);return;}
  if(u.choosing(u.flow)&&list!=u.flow){
   list=u.flow;
   if(list.hasPhoto())selected=list.id(list.photoIndex());
   else selected=list.unusedId();
   showList();
  }
  a.ui.postDelayed(()->poll(tag),300);
 }
 void showList(){
  rail.removeAllViews();
  if(!list.hasPhoto()&&!list.room())for(int id=1;id<=list.slots;id++)if(list.photoTarget(id)){selected=id;break;}
  for(int id=1;id<=list.slots;id++){
   int i=list.indexOf(id);
   final int key=id;
   int flags=i<0?-1:list.flags(i);
   String kind=i<0?"Free space":(flags&2)!=0?"Active":(flags&1)==0?"Locked":(flags&8)!=0?"Photo":(flags&4)!=0?"Motion":"Watch face";
   LinearLayout card=column();card.setGravity(Gravity.CENTER_HORIZONTAL);
   rail.addView(card,d(104),-2);
   FrameLayout circle=new FrameLayout(a);card.addView(circle,d(90),d(90));
   circle.setBackground(a.shape(Violet.SURFACE,52));circle.setClipToOutline(true);
   Bitmap local=InstalledFaces.preview(watch.syncPrefs,key,flags);
   if(local!=null){
    circle.addView(InstalledFaces.round(a,local),-1,-1);kind+=" · local";
   }else circle.addView(icon(i<0?"next":(flags&8)!=0?"gallery":(flags&4)!=0?"motion":"face",null,MUTED,null),new FrameLayout.LayoutParams(d(46),d(46),Gravity.CENTER));
   circle.setContentDescription(kind);
   boolean available=list.photoTarget(key)&&(original==null||keyToReplace==key);
   if(available)action(circle,()->{if(list!=null){selected=key;highlight();}});
   else circle.setAlpha(.55f);
   card.addView(text(kind,12,MUTED),-1,d(28));
  }
  highlight();
  final int tag=generation;
  carousel.post(()->{if(current(tag))carousel.scrollTo(Math.max(0,(selected-2)*d(104)),0);});
 }
 void highlight(){
  for(int n=0;n<rail.getChildCount();n++){
   ViewGroup card=(ViewGroup)rail.getChildAt(n);
   View circle=card.getChildAt(0);
   android.graphics.drawable.GradientDrawable ring=a.shape(Color.TRANSPARENT,52);
   if(n+1==selected)ring.setStroke(d(3),ACCENT);
   circle.setSelected(n+1==selected);circle.setForeground(ring);
  }
  boolean ok=list.photoTarget(selected)&&(original==null||selected==keyToReplace);enable(ok);
  install.setText(ok&&list.indexOf(selected)>=0?"Review replacement":"Install on Device");
  int i=list.indexOf(selected);
  String hint;
  if(ok)hint=i<0?"Free space selected. All installed faces stay in place.":"Review the selected face before replacing it.";
  else if(i>=0&&(list.flags(i)&2)!=0)hint="Switch away from the active photo on your watch, then refresh.";
  else if(list.hasPhoto())hint="This photo is protected. Check your watch before continuing.";
  else hint="No available space. Open My Watch faces to manage your watch.";
  status(hint+(toneNotice()?"\nCustom clock colour is experimental.":""),"Refresh watch faces",()->prepare());
 }
 boolean toneNotice(){return tint!=WHITE;}
 void confirm(int key){
  final DialFlow expected=list;
  if(expected==null||!expected.photoTarget(key)||original!=null&&key!=keyToReplace)return;
  int pos=expected.indexOf(key);
  final int rev=expected.revision,tag=generation;
  Runnable send=()->{
   if(!current(tag)||committed||!linked()||!a.foreground||list!=expected||rev!=expected.revision||
      !watch.dial.choosing(expected)||watch.dial.prepared!=ready||key!=selected){
    editor.note("Selection expired. Refresh the watch list.");return;
   }
   committed=true;clear();WatchLink owner=watch;
   owner.dial.selectPhoto(expected,rev,key,false);
   if(editor.endSelection!=null)editor.endSelection.run();
   editor.replacing=null;editor.replaceKey=0;
   editor.preview();a.studio.progress(owner,photo);
  };
  if(pos<0){send.run();return;}
  String who=FaceIndex.title(watch.syncPrefs,key,expected.flags(pos));
  new AlertDialog.Builder(a).setTitle("Replace "+who+"?")
   .setMessage("This permanently deletes the selected face before sending the photo. If the watch declines the upload, Aura cannot restore it.")
   .setNegativeButton("Keep face",null).setPositiveButton("Delete & replace",(dialog,which)->send.run()).show();
 }
}
