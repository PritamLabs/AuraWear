package in.aurawear.lab;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Manage the user's own static photo separately from the animated studio state. */
final class PhotoFaces extends PhotoUi {
 static final int CAMERA=830,GALLERY=831,PACK=832;
 static final int GRANTS=Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
 static final String[] COLOURS={"White","Lavender","Mint","Peach","Sky","Rose"};
 ScrollView store;
 Uri capture;
 boolean loading;
 Dialog sheet;
 Bitmap source,frame;
 CropTransform transform;
 int index,tone,generation;
 PhotoSlots slots;
 PhotoFaces(Main main){super(main);}
 boolean attached(){return !a.isFinishing()&&!a.isDestroyed()&&store!=null&&store.isAttachedToWindow();}
 void note(String message){if(attached())Toast.makeText(a,message,Toast.LENGTH_SHORT).show();}
 ScrollView customPage(java.util.function.BooleanSupplier showing){
  ScrollView panel=new ScrollView(a);
  LinearLayout body=column();panel.addView(body);body.setPadding(d(19),d(16),d(19),d(16));
  TextView heading=text("Photo Watchface",16,WHITE);heading.setGravity(Gravity.START);body.addView(heading,-1,-2);
  LinearLayout choices=row();body.addView(choices,-1,-2);choices.setPadding(0,d(12),0,d(17));
  for(int i=0;i<2;i++){
   boolean camera=i==0;
   LinearLayout card=column();card.setGravity(Gravity.CENTER);card.setBackground(a.shape(Violet.RAISED,19));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,d(114),1);if(!camera)lp.leftMargin=d(10);
   choices.addView(card,lp);
   card.addView(icon(camera?"camera":"gallery",null,WHITE,null),d(48),d(48));
   TextView name=text(camera?"Camera":"Gallery",15,WHITE);card.addView(name,-1,d(30));
   card.setContentDescription(camera?"Take a photo":"Choose a photo");
   action(card,()->{
    if(!showing.getAsBoolean()||loading)return;
    store=panel;
    if(camera)camera();else gallery();
   });
  }
  rule(body);
  TextView more=text("Studio backgrounds",16,WHITE);more.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);body.addView(more,-1,d(54));
  LinearLayout art=row();body.addView(art,-1,-2);
  for(int i:new int[]{3,1,2}){
   LinearLayout tile=column();tile.setGravity(Gravity.CENTER);art.addView(tile,weight());
   ImageView sample=new ImageView(a);long id=(i<<9)|i;sample.setImageBitmap(FaceStore.draw(id,180,false));
   sample.setBackground(a.shape(BG,48));sample.setClipToOutline(true);
   tile.addView(sample,d(78),d(78));tile.addView(text(FaceStore.names[i],13,MUTED),-1,d(38));
   tile.setContentDescription("Edit "+FaceStore.names[i]);
   action(tile,()->{if(!loading&&showing.getAsBoolean()){store=panel;edit(FaceStore.draw(id,932,false));}});
  }
  body.addView(new Space(a),-1,d(12));rule(body);
  option(body,"Watch face studio",a.studio::open);
  option(body,"Check watch faces",a.studio::inspect);return panel;
 }
 void option(LinearLayout body,String title,Runnable run){
  LinearLayout r=row();body.addView(r,-1,d(57));
  TextView name=text(title,16,WHITE);name.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);r.addView(name,weight());
  r.setContentDescription(title);r.addView(icon("chevron",null,WHITE,null),d(27),d(27));action(r,run);rule(body);
 }
 void leaveStore(ScrollView view){if(view==store)close();}
 void close(){
  generation++;loading=false;store=null;releaseCapture();
  if(sheet!=null)sheet.dismiss();
  sheet=null;source=frame=null;transform=null;
  if(slots!=null)slots.cancel();slots=null;
 }
 void releaseCapture(){
  if(capture==null)return;
  try{a.revokeUriPermission(capture,GRANTS);}catch(RuntimeException ignored){}
  CaptureProvider.resolve(a,capture).delete();capture=null;
 }
 void camera(){
  if(a.checkSelfPermission(android.Manifest.permission.CAMERA)!=0){
   a.requestPermissions(new String[]{android.Manifest.permission.CAMERA},CAMERA);return;
  }
  try{
   capture=CaptureProvider.create(a);
   Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT,capture).addFlags(GRANTS);
   i.setClipData(ClipData.newRawUri("Photo",capture));a.startActivityForResult(i,CAMERA);
  }catch(Exception e){releaseCapture();note("Camera unavailable. Choose a photo from Gallery.");}
 }
 void permission(){
  if(!attached())return;
  if(a.checkSelfPermission(android.Manifest.permission.CAMERA)==0)camera();else note("Camera permission denied. Gallery is still available.");
 }
 void browse(int code,String type){
  try{a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type),code);}
  catch(RuntimeException e){note("No file picker available");}
 }
 void gallery(){
  if(Build.VERSION.SDK_INT>=33)try{
   a.startActivityForResult(new Intent(MediaStore.ACTION_PICK_IMAGES).setType("image/*"),GALLERY);return;
  }catch(RuntimeException ignored){}
  browse(GALLERY,"image/*");
 }
 boolean result(int request,int result,Intent data){
  if(request<CAMERA||request>PACK)return false;
  Uri uri=request==CAMERA?capture:data==null?null:data.getData();
  if(!attached()||result!=Activity.RESULT_OK||uri==null||!"content".equals(uri.getScheme())){
   if(request==CAMERA)releaseCapture();
   return true;
  }
  if(request==PACK){if(slots!=null)slots.prepare(uri);return true;}
  int tag=++generation;loading=true;
  new Thread(()->{
   Bitmap bitmap=null;
   try{
    bitmap=ImageDecoder.decodeBitmap(ImageDecoder.createSource(a.getContentResolver(),uri),(decoder,info,src)->{
     decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
     int w=info.getSize().getWidth(),h=info.getSize().getHeight();
     if(Math.max(w,h)>2048){
      float k=2048f/Math.max(w,h);decoder.setTargetSize(Math.max(1,Math.round(w*k)),Math.max(1,Math.round(h*k)));
     }
    });
   }catch(Exception|OutOfMemoryError ignored){}
   Bitmap decoded=bitmap;
   a.ui.post(()->{
    if(tag!=generation)return;
    loading=false;
    if(request==CAMERA)releaseCapture();
    if(!attached())return;
    if(decoded==null)note("Could not read this photo. Try another image.");else edit(decoded);
   });
  },"Aura-photo").start();
  return true;
 }
 void edit(Bitmap image){
  source=image;transform=new CropTransform(image.getWidth(),image.getHeight());
  index=tone=0;crop();
 }
 void display(LinearLayout body,int bg,Runnable back){
  if(sheet==null){
   sheet=page(body,bg);
   sheet.setOnDismissListener(w->{
    if(w!=sheet)return;
    sheet=null;frame=source=null;transform=null;
    if(slots!=null)slots.cancel();slots=null;
   });
  }else{
   sheet.setContentView(body);sheet.getWindow().setStatusBarColor(bg);sheet.getWindow().setNavigationBarColor(bg);
  }
  sheet.setOnKeyListener((dlg,key,e)->{
   if(key!=KeyEvent.KEYCODE_BACK)return false;
   if(e.getAction()==KeyEvent.ACTION_UP&&!e.isCanceled())back.run();
   return true;
  });
 }
 void crop(){
  LinearLayout body=column();body.setBackgroundColor(Color.BLACK);body.setPadding(d(20),0,d(20),d(18));
  LinearLayout top=row();top.setGravity(Gravity.END);body.addView(top,-1,d(52));
  Runnable exit=()->sheet.dismiss();
  top.addView(icon("close","Close crop",WHITE,exit),d(48),d(48));
  PhotoCrop crop=new PhotoCrop(a,source,transform);body.addView(crop,fill());
  LinearLayout tools=row();body.addView(tools,-1,d(64));
  View turn=icon("rotate","Rotate 90 degrees",BG,()->{transform.rotate();crop.invalidate();});
  View reset=icon("reset","Reset crop",BG,()->{transform.reset();crop.invalidate();});
  for(View b:new View[]{turn,reset}){
   b.setBackground(a.shape(ACCENT,26));tools.addView(b,d(48),d(48));tools.addView(new Space(a),d(12),1);
  }
  tools.addView(new Space(a),weight());
  View next=icon("next","Preview crop",BG,()->{frame=crop.render();preview();});
  next.setBackground(a.shape(ACCENT,12));tools.addView(next,d(64),d(48));
  display(body,Color.BLACK,exit);
 }
 int diameter(float ratio){
  android.content.res.Configuration c=a.getResources().getConfiguration();
  return Math.min(d(Math.round(c.screenWidthDp*ratio)),d(Math.round(c.screenHeightDp*ratio*.6f)));
 }
 void preview(){
  if(slots!=null)slots.cancel();slots=null;
  LinearLayout root=column();root.setBackgroundColor(BG);header(root,"Preview",this::crop);
  ScrollView scroll=new ScrollView(a);root.addView(scroll,fill());
  LinearLayout body=column();body.setGravity(Gravity.CENTER_HORIZONTAL);scroll.addView(body);
  body.setPadding(d(19),d(18),d(19),d(14));
  Clock photo=new Clock();int size=diameter(.535f);body.addView(photo,size,size);
  LinearLayout edit=row();edit.setGravity(Gravity.CENTER);body.addView(edit,-1,d(55));
  edit.addView(icon("edit",null,WHITE,null),d(31),d(31));
  edit.addView(text("Edit Frames",16,WHITE));edit.setContentDescription("Edit Frames");action(edit,this::crop);
  body.addView(new Space(a),-1,d(20));
  option(body,"Font Colour",()->pick(photo,true));option(body,"Display Position",()->pick(photo,false));
  LinearLayout footer=column();footer.setPadding(d(19),d(10),d(19),d(18));root.addView(footer,-1,-2);
  footer.addView(pill("Next",()->{slots=new PhotoSlots(this);slots.open();}),-1,-2);
  display(root,BG,this::crop);
 }
 void pick(Clock v,boolean colour){
  String[] labels=colour?COLOURS:DialStudio.layouts;
  ArrayAdapter<String> adapter=new ArrayAdapter<String>(a,android.R.layout.simple_list_item_single_choice,labels){
   public View getView(int n,View reuse,ViewGroup parent){
    TextView t=(TextView)super.getView(n,reuse,parent);
    if(colour)t.setTextColor(a.studio.inks[n]);return t;
   }
  };
  new AlertDialog.Builder(a).setTitle(colour?"Font Colour":"Display Position")
   .setSingleChoiceItems(adapter,colour?tone:index,(dialog,n)->{
    if(colour)tone=n;else index=n;v.invalidate();dialog.dismiss();
   }).setNegativeButton("Cancel",null).show();
 }
 final class Clock extends View{
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  final Path mask=new Path();
  Clock(){super(a);mask.addCircle(233,233,233,Path.Direction.CW);setContentDescription("Photo with live clock preview");}
  protected void onDraw(Canvas c){
   if(frame==null)return;
   c.save();c.scale(getWidth()/466f,getHeight()/466f);c.clipPath(mask);
   c.drawBitmap(frame,null,new Rect(0,0,466,466),p);
   LocalDateTime now=LocalDateTime.now();boolean stack=index==6,upper=index%2==0;
   String time=now.format(DateTimeFormatter.ofPattern(android.text.format.DateFormat.is24HourFormat(a)?"HH:mm":"hh:mm",Locale.US));
   String date=now.format(DateTimeFormatter.ofPattern("EEE dd",Locale.US));
   p.setColor(a.studio.inks[tone]);p.setShadowLayer(5,0,2,0x66000000);
   if(stack){
    p.setTextAlign(Paint.Align.CENTER);p.setTextSize(138);
    c.drawText(time.substring(0,2),233,202,p);c.drawText(time.substring(3),233,326,p);
    p.setTextSize(34);c.drawText(date,233,387,p);
   }else{
    p.setTextAlign(index<2?Paint.Align.LEFT:index<4?Paint.Align.CENTER:Paint.Align.RIGHT);
    float x=index<2?68:index<4?233:398;
    p.setTextSize(87);c.drawText(time,x,upper?155:327,p);
    p.setTextSize(36);c.drawText(date,x,upper?213:377,p);
   }
   p.clearShadowLayer();c.restore();
   if(isShown())postInvalidateDelayed(60025-System.currentTimeMillis()%60000);
  }
 }
}
