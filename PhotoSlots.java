package in.aurawear.lab;

import android.app.*;
import android.bluetooth.BluetoothGatt;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.io.ByteArrayOutputStream;

/** The preview owns only the selection. DialUpload owns a confirmed transfer. */
final class PhotoSlots extends PhotoUi {
 final PhotoFaces editor;
 final Bitmap photo;
 final int layout,tint;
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
  super(ui.a);editor=ui;photo=ui.frame;layout=ui.index;tint=a.studio.inks[ui.tone];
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
   if(i==0)label.addView(text("   Replacing with   ",14,MUTED));
  }
  carousel=new HorizontalScrollView(a);rail=row();carousel.addView(rail);body.addView(carousel,-1,-2);
  carousel.setHorizontalScrollBarEnabled(false);carousel.setClipToPadding(false);carousel.setPadding(d(12),0,d(12),0);
  help=text("",14,MUTED);help.setPadding(d(20),d(8),d(20),0);body.addView(help,-1,-2);
  refresh=text("Refresh slots",15,WHITE);body.addView(refresh,-1,d(48));body.addView(new Space(a),fill());
  LinearLayout footer=column();footer.setPadding(d(19),d(10),d(19),d(18));root.addView(footer,-1,-2);
  install=pill("Install on Device",()->confirm(selected,false));footer.addView(install,-1,-2);
  editor.display(root,BG,editor::preview);
  prepare(null);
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
  clear();status(info,"Refresh slots",()->prepare(null));
 }
 void setup(String note){
  clear();status(note,"Choose template ZIP",()->editor.browse(PhotoFaces.PACK,"*/*"));
 }
 void prepare(Uri uri){
  cancel();clear();committed=false;
  final int tag=generation;
  if(uri==null&&ready!=null){connect(tag);return;}
  final A9504 cached=a.studio.pack;
  if(uri==null&&cached==null&&!a.studio.packFile().isFile()){
   setup("Select the original custom_FT_A9504.zip once to prepare photos for this watch.");return;
  }
  status("Preparing photo…","",null);
  new Thread(()->{
   A9504 pack;
   try{pack=uri==null&&cached!=null?cached:a.studio.readPack(uri);}
   catch(Exception e){
    a.ui.post(()->{if(current(tag))setup("Template unreadable. Choose the original custom_FT_A9504.zip.");});return;
   }
   try{
    Bitmap small=Bitmap.createScaledBitmap(photo,262,262,true);
    byte[] file=pack.custom(layout,DialStudio.pixels(photo),DialStudio.pixels(small));
    A9504.numbersOnly(file);
    byte[] out=tint==WHITE?file:A9504.clock(file,tint,null);
    A9504.check(out);if(A9504.isMotion(out))throw new IllegalArgumentException();
    ByteArrayOutputStream jpeg=new ByteArrayOutputStream();
    Bitmap.createScaledBitmap(small,132,132,true).compress(Bitmap.CompressFormat.JPEG,85,jpeg);
    String preview=android.util.Base64.encodeToString(jpeg.toByteArray(),android.util.Base64.NO_WRAP);
    a.ui.post(()->{
     if(!current(tag))return;
     a.studio.pack=pack;ready=out;thumbnail=preview;connect(tag);
    });
   }catch(RuntimeException|OutOfMemoryError ex){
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
  if(!watch.tg.available()&&!watch.busy&&tries<40){
   status("Waiting for the current watch task…","",null);
   a.ui.postDelayed(()->waitForWatch(tag,tries+1),400);return;
  }
  String reason=watch.dial.check();
  if(reason!=null){retry(reason);return;}
  status("Reading watch faces…","",null);
  watch.dial.start(ready,-1,thumbnail);poll(tag);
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
 Bitmap cachedPhoto(int id){
  if(watch.syncPrefs==null)return null;
  String s=watch.syncPrefs.getString("lastPhoto",""),prefix=id+".";
  if(!s.startsWith(prefix)||s.length()>80000)return null;
  try{
   byte[] raw=android.util.Base64.decode(s.substring(prefix.length()),android.util.Base64.NO_WRAP);
   return BitmapFactory.decodeByteArray(raw,0,raw.length);
  }catch(RuntimeException ignored){return null;}
 }
 void showList(){
  rail.removeAllViews();
  for(int id=1;id<=list.slots;id++){
   int i=list.indexOf(id);
   final int key=id;
   int flags=i<0?0:list.flags(i);
   String kind=i<0?"Free":(flags&2)!=0?"Active":(flags&1)==0?"Locked":(flags&12)==12?"Photo":(flags&12)==4?"Motion":(flags&12)==8?"Custom":"Built-in";
   LinearLayout card=column();card.setGravity(Gravity.CENTER_HORIZONTAL);
   rail.addView(card,d(104),-2);
   FrameLayout circle=new FrameLayout(a);card.addView(circle,d(90),d(90));
   circle.setBackground(a.shape(Violet.BRIGHT,52));circle.setClipToOutline(true);
   Bitmap local=i>=0&&i==list.photoIndex()?cachedPhoto(id):null;
   if(local!=null){
    ImageView v=new ImageView(a);v.setImageBitmap(local);circle.addView(v,-1,-1);kind+=" · local";
   }else circle.addView(icon("gallery",null,0xff383449,null),new FrameLayout.LayoutParams(d(37),d(37),Gravity.CENTER));
   TextView num=text(Integer.toString(id),15,WHITE);
   num.setBackground(a.shape(0xb6292b32,16));circle.addView(num,new FrameLayout.LayoutParams(d(25),d(23),Gravity.CENTER_HORIZONTAL|Gravity.TOP));
   circle.setContentDescription("ID "+id+", "+kind);
   action(circle,()->{if(list!=null){selected=key;highlight();}});
   card.addView(text(kind,12,MUTED),-1,d(24));
   TextView del=text("Delete",15,ACCENT);card.addView(del,-1,d(45));
   boolean allowed=list.disposable(key);del.setContentDescription("Delete ID "+key);
   if(allowed)action(del,()->confirm(key,true));
   else{del.setEnabled(false);del.setAlpha(.38f);}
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
  boolean ok=list.photoTarget(selected);enable(ok);
  int i=list.indexOf(selected);
  String hint;
  if(ok)hint=i<0?"Add to free ID "+selected+" • existing faces stay in place":"Replace ID "+selected+" • old face removed before upload";
  else if(i>=0&&(list.flags(i)&2)!=0)hint="Active face. Switch to another face on the watch and refresh.";
  else if(list.hasPhoto())hint="The watch already has a photo. Choose photo ID "+list.id(list.photoIndex())+" after switching away from it.";
  else if(list.room())hint="Select free ID "+list.unusedId()+" to add this photo.";
  else hint="Select a removable, inactive custom face.";
  status(hint+(toneNotice()?"\nCustom clock colour is experimental.":""),"Refresh slots",()->prepare(null));
 }
 boolean toneNotice(){return tint!=WHITE;}
 void confirm(int key,boolean erase){
  final DialFlow expected=list;
  if(expected==null||(erase?!expected.disposable(key):!expected.photoTarget(key)))return;
  boolean replace=expected.indexOf(key)>=0;
  final int rev=expected.revision,tag=generation;
  String title=(erase?"Delete ID ":replace?"Replace ID ":"Install at ID ")+key+"?";
  String msg=erase?"Permanently remove this watch face. No photo will be sent.":replace?
   "The selected watch face is deleted first. If the transfer fails, it cannot be restored automatically.":
   "This adds a photo without removing another face.";
  new AlertDialog.Builder(a).setTitle(title).setMessage(msg)
   .setNegativeButton("Cancel",null).setPositiveButton(erase?"Delete":replace?"Replace":"Install",(dialog,which)->{
    if(!current(tag)||committed||!linked()||!a.foreground||list!=expected||rev!=expected.revision||
       !watch.dial.choosing(expected)||watch.dial.prepared!=ready||(!erase&&key!=selected)){
     editor.note("Selection expired. Refresh the watch list.");return;
    }
    committed=true;clear();
    watch.dial.selectPhoto(expected,rev,key,erase);
    WatchLink owner=watch;
    if(erase){retry("Check the updated watch list before installing.");}
    else editor.preview();
    a.studio.progress(owner,photo);
   }).show();
 }
}
