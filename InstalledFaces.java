package in.aurawear.lab;

import android.app.*;
import android.bluetooth.BluetoothGatt;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.io.ByteArrayOutputStream;
import java.util.Date;

/** The watch is authoritative for membership. This screen never invents a preview. */
final class InstalledFaces extends PhotoUi {
 final FaceStore store;
 final ScrollView page;
 final LinearLayout body;
 private int generation;
 private WatchLink owner;
 private BluetoothGatt connection;
 private DialFlow reading;
 private SharedPreferences prefs;
 boolean visible;
 private static final int GREEN=0xff95e5c8;
 InstalledFaces(FaceStore store){
  super(store.a);this.store=store;
  page=new ScrollView(a);body=column();page.addView(body);
  body.setPadding(0,d(12),0,d(28));
 }
 static String encode(Bitmap original){
  try{
   Bitmap mini=Bitmap.createScaledBitmap(original,164,164,true);
   ByteArrayOutputStream out=new ByteArrayOutputStream();
   try{if(!mini.compress(Bitmap.CompressFormat.JPEG,88,out)||out.size()>56000)return "";}
   finally{if(mini!=original)mini.recycle();}
   return android.util.Base64.encodeToString(out.toByteArray(),android.util.Base64.NO_WRAP);
  }catch(RuntimeException|OutOfMemoryError ignored){return "";}
 }
 static Bitmap preview(SharedPreferences prefs,int key,int flags){
  String s=FaceIndex.image(prefs,key,flags);
  if(s.isEmpty()||s.length()>80000)return null;
  try{
   byte[] raw=android.util.Base64.decode(s,android.util.Base64.NO_WRAP);
   BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
   BitmapFactory.decodeByteArray(raw,0,raw.length,o);
   if(o.outWidth<1||o.outWidth>262||o.outWidth!=o.outHeight)return null;
   return BitmapFactory.decodeByteArray(raw,0,raw.length);
  }catch(RuntimeException|OutOfMemoryError bad){return null;}
 }
 void hide(){visible=false;generation++;page.setVisibility(View.GONE);owner=null;connection=null;reading=null;}
 boolean showing(int tag){return visible&&tag==generation&&store.dialog!=null&&store.dialog.isShowing()&&!a.isDestroyed();}
 boolean linked(){
  return owner!=null&&owner==WatchLink.current&&owner.compatible()&&owner.gatt==connection&&WatchLink.screen==a;
 }
 void show(){
  visible=true;page.setVisibility(View.VISIBLE);page.scrollTo(0,0);
  begin(false);
 }
 void begin(boolean force){
  int tag=++generation;reading=null;
  owner=WatchLink.current;connection=owner==null?null:owner.gatt;
  String address=a.savedAddress();
  prefs=linked()?owner.syncPrefs:address.isEmpty()?null:a.getSharedPreferences("automation."+address,0);
  if(!linked()){
   render(FaceIndex.load(prefs),"Connect your Optimus 2 Pro to refresh the list and manage faces.",true);
   return;
  }
  DialUpload u=owner.dial;
  if(!force&&!u.active()&&FaceIndex.checked(u.lastRead)&&
     android.os.SystemClock.elapsedRealtime()-u.readAt<30000L){showResult(tag);return;}
  render(FaceIndex.load(prefs),"Checking the watch twice…",false);
  owner.tg.editing();waitIdle(tag,0);
 }
 void waitIdle(int tag,int count){
  if(!showing(tag))return;
  if(!linked()){offline();return;}
  DialUpload u=owner.dial;
  if(u.active()){
   if(u.inspecting&&u.completed==null){follow(tag,u.request);return;}
   render(FaceIndex.load(prefs),"Wait for the current transfer to finish.",true);return;
  }
  if(!owner.tg.available()&&count<40){
   a.ui.postDelayed(()->waitIdle(tag,count+1),500);return;
  }
  String why=u.check(true);
  if(why!=null){render(FaceIndex.load(prefs),why,true);return;}
  u.inspect();follow(tag,u.request);
 }
 void follow(int tag,int token){
  if(!showing(tag))return;
  if(!linked()){offline();return;}
  if(owner.dial.request!=token){render(null,"The watch started another task. Refresh the list.",true);return;}
  if(owner.dial.active()){a.ui.postDelayed(()->follow(tag,token),350);return;}
  showResult(tag);
 }
 void offline(){reading=null;render(null,"Connection changed. Reconnect and refresh your watch faces.",true);}
 void showResult(int tag){
  if(!showing(tag))return;
  DialUpload u=owner.dial;
  if(!FaceIndex.checked(u.lastRead)){
   reading=null;render(FaceIndex.load(prefs),"The watch list could not be verified. Refresh before making changes.",true);return;
  }
  reading=u.lastRead;
  FaceIndex index=FaceIndex.load(prefs);
  render(index==null?FaceIndex.from(reading):index,"",true);
  observe(tag,reading);
 }
 void observe(int tag,DialFlow prior){
  a.ui.postDelayed(()->{
   if(!showing(tag))return;
   if(!linked()){offline();return;}
   if(owner.dial.lastRead!=prior){begin(false);return;}
   observe(tag,prior);
  },1300);
 }
 TextView line(LinearLayout box,String msg,int size,int color,int top){
  TextView v=text(msg,size,color);v.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
  v.setPadding(0,d(top),0,0);box.addView(v,-1,-2);return v;
 }
 void render(FaceIndex index,String info,boolean refresh){
  body.removeAllViews();
  boolean live=reading!=null&&index!=null;
  LinearLayout head=row();body.addView(head,-1,-2);
  TextView heading=text(index==null?"Watch faces":index.count+" of "+index.slots+" faces",19,WHITE);
  heading.setTypeface(Typeface.create("sans-serif-medium",0));heading.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);head.addView(heading,weight());
  if(refresh){
   TextView button=text("Refresh",15,ACCENT);button.setContentDescription("Refresh watch faces");
   head.addView(button,d(82),d(48));action(button,()->begin(true));
  }else head.addView(new ProgressBar(a),d(28),d(28));
  if(index!=null){
   LinearLayout meter=row();body.addView(meter,-1,d(9));
   for(int n=0;n<index.slots;n++){
    View dot=new View(a);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,d(5),1);lp.rightMargin=d(4);
    meter.addView(dot,lp);dot.setBackground(a.shape(n<index.count?ACCENT:Violet.RAISED,6));
   }
   int free=index.slots-index.count;
   String label=live?"Checked twice":"Last synced";
   Date at=new Date(index.time);
   String when=(live?"":android.text.format.DateFormat.getDateFormat(a).format(at)+" ")+android.text.format.DateFormat.getTimeFormat(a).format(at);
   line(body,label+"  ·  "+(free==0?"Full":free+" free")+"  ·  "+when,13,live?GREEN:MUTED,8);
  }
  if(!info.isEmpty())line(body,info,14,MUTED,14);
  if(index==null||index.count==0){
   if(refresh){
    TextView empty=line(body,index==null?"Your installed faces will appear here.":"Your watch has room for a new face.",16,WHITE,28);
    empty.setGravity(Gravity.CENTER);
    TextView go=pill("Explore faces",()->store.select(0));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,d(18),0,0);body.addView(go,lp);
   }
   return;
  }
  int pos=0;LinearLayout pair=null;
  for(int current=1;current>=0;current--)for(int n=1;n<=index.slots;n++){
   int f=index.flags(n);if(f<0||((f&2)!=0?1:0)!=current)continue;
   if(pos++%2==0){pair=row();pair.setPadding(0,d(12),0,0);body.addView(pair,-1,-2);}
   final int key=n;
   LinearLayout tile=column();tile.setGravity(Gravity.CENTER_HORIZONTAL);
   LinearLayout.LayoutParams lp=weight();lp.setMargins(d(4),0,d(4),0);pair.addView(tile,lp);
   tile.setBackground(a.panel(Violet.SURFACE,0xff161320,current==1?GREEN:Violet.LINE,21));
   tile.setPadding(d(6),d(12),d(6),d(12));
   Bitmap b=preview(prefs,key,f);String name=FaceIndex.title(prefs,key,f);
   int size=Math.min(d(116),d(Math.max(72,(a.getResources().getConfiguration().screenWidthDp-96)/2)));
   tile.addView(portrait(b,f),size,size);
   TextView title=text(name,15,WHITE);title.setPadding(0,d(9),0,d(4));title.setMaxLines(2);tile.addView(title,-1,-2);
   boolean can=live&&reading.canManage(key);
   String tag=current==1?"Active":!live?"Saved list":can?"Manage":(f&1)==0?"Locked":"View only";
   tile.addView(text(tag,13,current==1?GREEN:can?ACCENT:MUTED),-1,-2);
   tile.setContentDescription(name+", "+tag+(b==null?", preview unavailable":", local preview"));
   if(live){
    DialFlow seen=reading;
    action(tile,()->detail(seen,key,b,name));
   }
  }
  if(pos%2!=0)pair.addView(new Space(a),weight());
  line(body,"Pictures show the last artwork sent from this phone. A symbol means no picture is available. Check the watch if another app changed a face.",13,MUTED,17);
  if(live&&!reading.dynamicWarning().isEmpty())line(body,"A photo also carries an animation flag. This can affect new animations.",13,ACCENT,12);
 }
 View portrait(Bitmap image,int flags){
  FrameLayout ring=new FrameLayout(a);ring.setBackground(a.shape(0xff100e19,100));ring.setClipToOutline(true);
  if(image!=null){
   ring.addView(round(a,image),-1,-1);
  }else{
   View v=icon((flags&8)!=0?"gallery":(flags&4)!=0?"motion":"face",null,MUTED,null);
   ring.addView(v,new FrameLayout.LayoutParams(d(52),d(52),Gravity.CENTER));
  }
  return ring;
 }
 static View round(Main a,Bitmap image){
  return new View(a){
   final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
   protected void onSizeChanged(int w,int h,int oldW,int oldH){
    BitmapShader shader=new BitmapShader(image,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
    Matrix scale=new Matrix();scale.setScale(w/(float)image.getWidth(),h/(float)image.getHeight());
    shader.setLocalMatrix(scale);ink.setShader(shader);
   }
   protected void onDraw(Canvas c){c.drawCircle(getWidth()*.5f,getHeight()*.5f,Math.min(getWidth(),getHeight())*.5f,ink);}
  };
 }
 boolean valid(DialFlow seen,int key){
  if(!visible||!linked()||!a.foreground||reading!=seen||owner.dial.active()||
      owner.dial.lastRead!=seen||!seen.canManage(key)){
   a.studio.note("Face list changed. Refresh before continuing.");return false;
  }
  return true;
 }
 void detail(DialFlow seen,int key,Bitmap image,String name){
  int f=seen.flags(seen.indexOf(key));boolean can=seen.canManage(key);
  LinearLayout box=column();box.setGravity(Gravity.CENTER_HORIZONTAL);box.setPadding(d(22),d(10),d(22),0);
  box.addView(portrait(image,f),d(144),d(144));
  String tip=image==null?"This watch supplied no picture. Verify the face on your watch.":"Last local preview. Check that the artwork still matches your watch.";
  if((f&2)!=0)tip+=" Switch to a different face on your watch, then refresh.";
  else if(!can)tip+=" This face is view only.";
  line(box,tip,15,MUTED,14);
  if(can&&(f&4)!=0&&(f&8)==0&&animations(seen)>1){
   line(box,"Several animations are installed. Only explicit removal is available here.",14,ACCENT,10);
  }
  ScrollView scroll=new ScrollView(a);scroll.addView(box);
  AlertDialog.Builder modal=new AlertDialog.Builder(a).setTitle(name).setView(scroll).setNegativeButton("Close",null);
  if(can){
   if((f&8)!=0||animations(seen)==1)modal.setPositiveButton("Replace",(x,w)->{
    if(valid(seen,key))store.changeFace(seen,key,(f&8)!=0);
   });
   modal.setNeutralButton("Delete",(x,w)->{if(valid(seen,key))confirm(seen,key,name);});
  }
  modal.show();
 }
 int animations(DialFlow f){int n=0;for(int i=0;i<f.installed;i++)if(f.animationAt(i))n++;return n;}
 void confirm(DialFlow seen,int key,String name){
  new AlertDialog.Builder(a).setTitle("Delete "+name+"?")
   .setMessage("This permanently removes the selected face from your watch. Aura cannot restore it. No other face will be installed.")
   .setNegativeButton("Keep face",null).setPositiveButton("Delete from watch",(x,w)->{
    if(!valid(seen,key))return;
    String why=owner.dial.check();
    if(why!=null||!owner.dial.deleteFace(seen,key)){a.studio.note(why==null?"Refresh your watch faces.":why);return;}
    int tag=++generation;reading=null;
    render(null,"Checking the selection before removal…",false);
    waitDelete(tag,owner.dial.request);
   }).show();
 }
 void waitDelete(int tag,int token){
  if(!showing(tag))return;
  if(!linked()){offline();return;}
  if(owner.dial.request!=token){begin(true);return;}
  if(owner.dial.active()){a.ui.postDelayed(()->waitDelete(tag,token),350);return;}
  a.studio.note(owner.dial.status);begin(true);
 }
}
