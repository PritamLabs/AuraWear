package in.aurawear.lab;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

final class DialStudio {
 static final int PHOTO=701,PNG=702,CSV=703,PACK=704,ART=705;
 int zoom=0,panX=50,panY=50,shade;
 boolean ticks;
 static final String[] layouts={"Upper left","Lower left","Upper centre","Lower centre","Upper right","Lower right","Stacked"};
 A9504 pack;
 int layoutIndex=2;
 TextView position;
 final Main a;
 final SharedPreferences prefs;
 Bitmap photo,output;
 Dial view;
 int color,style,font;
 String watch;
 boolean backgroundOnly;
 static final int[] palette={0xffd5baff,0xffa7f3d0,0xffffbe96,0xff99dcff,0xffffb3cd};
 DialStudio(Main host){
  a=host;prefs=a.getSharedPreferences("dial",0);
  layoutIndex=prefs.getInt("watchLayout",2);
  shade=prefs.getInt("shade",34);ticks=prefs.getBoolean("ticks",true);
  color=prefs.getInt("color",0);style=prefs.getInt("style",0);font=prefs.getInt("font",0);
 }
 void open(){
  LinearLayout box=new LinearLayout(a);box.setOrientation(1);
  int p=a.dp(20);box.setPadding(p,p/2,p,p);
  view=new Dial();
  box.addView(view,-1,a.dp(218));
  a.txt(box,"Phone preview • the watch uses its own digital clock. Pick a layout before sending.",14,a.gray);
  LinearLayout controls=a.horizontal(box);
  a.button(controls,"Choose photo",()->launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),PHOTO));
  a.button(controls,"Send to watch",this::transfer);a.split(controls);
  position=a.txt(box,"Clock position   ·   "+layouts[layoutIndex]+"   ›",16,a.accent);
  position.setGravity(Gravity.CENTER_VERTICAL);position.setMinHeight(a.dp(48));
  position.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Position on watch")
    .setSingleChoiceItems(layouts,layoutIndex,(d,i)->{setLayout(i);position.setText("Clock position   ·   "+layouts[i]+"   ›");d.dismiss();})
    .setNegativeButton("Close",null).show());
  WatchLink lastLink=WatchLink.current;
  if(lastLink!=null&&!"No transfer yet".equals(lastLink.dial.status))a.txt(box,lastLink.dial.status,13,a.gray);
  LinearLayout frame=a.disclosure(box,"Photo framing & markers");
  slider(frame,"Zoom",zoom,n->zoom=n);
  slider(frame,"Horizontal position",panX,n->panX=n);
  slider(frame,"Vertical position",panY,n->panY=n);
  slider(frame,"Darken photo",shade,n->shade=n);
  Switch marks=a.toggle();marks.setText("Minute markers");marks.setChecked(ticks);frame.addView(marks,-1,-2);
  marks.setOnClickListener(v->{ticks=marks.isChecked();prefs.edit().putBoolean("ticks",ticks).apply();view.invalidate();});
  a.txt(frame,"Pan after zooming. Changes apply to My design.",13,a.gray);
  a.button(frame,"Import HWT / ZIP artwork",()->launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),ART));
  a.txt(frame,"Reads a standalone background image only. Native clocks, encrypted themes and compiled resources are unsupported.",13,a.gray);
  a.button(frame,"Remove photo",()->{photo=null;view.invalidate();});
  a.txt(box,"Accent colour",16,a.paper);
  LinearLayout colors=new LinearLayout(a);box.addView(colors);
  String[] labels={"Lilac","Mint","Peach","Sky","Rose"};
  for(int i=0;i<palette.length;i++){
   final int k=i;
   Button b=new Button(a);b.setTextColor(0xff101018);b.setBackground(a.shape(palette[k],24));
   b.setContentDescription(labels[k]);b.setPadding(0,0,0,0);
   LinearLayout.LayoutParams size=new LinearLayout.LayoutParams(0,a.dp(48),1);size.setMargins(4,6,4,6);
   colors.addView(b,size);
   b.setOnClickListener(v->{color=k;save();for(int j=0;j<colors.getChildCount();j++)((Button)colors.getChildAt(j)).setText(j==color?"✓":"");});
   b.setText(k==color?"✓":"");
  }
  a.txt(box,"Preview layout and font",16,a.paper);
  choice(box,new String[]{"Orbit · digital","Classic · hands","Stack · digital"},style,true);
  choice(box,new String[]{"Rounded","Serif","Mono"},font,false);
  a.button(box,"Personalise dial",()->{
   EditText name=new EditText(a);name.setSingleLine();name.setHint("Up to 12 characters");
   name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(12)});
   name.setText(prefs.getString("label","A U R A"));
   new AlertDialog.Builder(a).setTitle("Dial signature").setView(name).setPositiveButton("Apply",(d,i)->{
    prefs.edit().putString("label",name.getText().toString().trim()).apply();view.invalidate();
   }).setNegativeButton("Cancel",null).show();
  });
  LinearLayout tools=a.disclosure(box,"Templates & install report");
  a.button(tools,"Import A9504 ZIP",this::pickPack);
  a.button(tools,"Check watch faces",this::inspect);
  a.button(tools,"Last install report",()->{
   WatchLink w=WatchLink.current;
   if(w==null||!w.compatible()||w.syncPrefs==null){note("Connect the watch to read its last report");return;}
   new AlertDialog.Builder(a).setTitle("Last install report").setMessage(w.syncPrefs.getString("dialReport","No report recorded since this update.")).setPositiveButton("Close",null).show();
  });
  LinearLayout exports=a.disclosure(box,"Export artwork");
  a.button(exports,"Save PNG",()->{
   output=Bitmap.createBitmap(1080,1080,Bitmap.Config.ARGB_8888);
   paint(new Canvas(output),1080,1080);
   launch(create("image/png","Aura-Dial.png"),PNG);
  });
  a.button(exports,"Save background without clock",()->{
   output=Bitmap.createBitmap(1080,1080,Bitmap.Config.ARGB_8888);
   backgroundOnly=true;
   try{paint(new Canvas(output),1080,1080);}finally{backgroundOnly=false;}
   launch(create("image/png","Aura-Background.png"),PNG);
  });
  ScrollView scroll=new ScrollView(a);scroll.addView(box);
  box.setBackgroundColor(a.ink);
  AlertDialog editor=new AlertDialog.Builder(a).setTitle("Watch face studio").setView(scroll).setPositiveButton("Done",null).show();
  editor.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(a.ink));editor.getWindow().setLayout(-1,-1);
 }
 void setLayout(int index){
  if(position!=null)position.setText("Clock position   ·   "+layouts[index]+"   ›");
  layoutIndex=index;prefs.edit().putInt("watchLayout",index).apply();
  if(view!=null)view.invalidate();
 }
 void slider(LinearLayout box,String label,int initial,java.util.function.IntConsumer apply){
  TextView text=a.txt(box,label+"   "+initial+"%",14,a.gray);
  SeekBar bar=new SeekBar(a);bar.setMax(100);bar.setProgress(initial);box.addView(bar,-1,a.dp(42));
  bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar b,int v,boolean user){
    apply.accept(v);text.setText(label+"   "+v+"%");view.invalidate();
   }
   public void onStartTrackingTouch(SeekBar b){}
   public void onStopTrackingTouch(SeekBar b){prefs.edit().putInt("shade",shade).apply();}
  });
 }
 void pickPack(){
  launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
    .putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/zip","application/x-zip-compressed","application/octet-stream"}),PACK);
 }
 java.io.File packFile(){return new java.io.File(a.getNoBackupFilesDir(),"a9504.zip");}
 void loadPack(Uri uri){
  new Thread(()->{
   try{
    byte[] bytes;
    try(java.io.InputStream in=uri==null?new java.io.FileInputStream(packFile()):a.getContentResolver().openInputStream(uri)){
     bytes=A9504.read(in,1600000);
    }
    A9504 loaded=new A9504(bytes);
    if(uri!=null){
     android.util.AtomicFile dest=new android.util.AtomicFile(packFile());
     java.io.FileOutputStream out=dest.startWrite();
     try{out.write(bytes);dest.finishWrite(out);}catch(Exception ex){dest.failWrite(out);throw ex;}
    }
    a.ui.post(()->{if(!a.isDestroyed()&&!a.isFinishing()){pack=loaded;transfer();}});
   }catch(Exception ex){note("Import the original custom_FT_A9504.zip without repacking it.");}
  },"Aura-import").start();
 }
 void transfer(){
  WatchLink link=WatchLink.current;
  if(link!=null&&link.dial.active()){progress(link);return;}
  if(pack==null){if(packFile().isFile())loadPack(null);else pickPack();return;}
  String[] items={"1    Upper left","2    Lower left","3    Upper centre","4    Lower centre",
   "5    Upper right","6    Lower right","7    Stacked"};
  new AlertDialog.Builder(a).setTitle("Watch clock layout")
   .setSingleChoiceItems(items,layoutIndex,(d,i)->setLayout(i))
   .setPositiveButton("My design",(d,i)->confirmPack(pack,layoutIndex,true))
   .setNeutralButton("Original",(d,i)->confirmPack(pack,layoutIndex,false))
   .setNegativeButton("Back",null).show();
 }
 static int[] pixels(Bitmap b){
  int w=b.getWidth();int[] px=new int[w*w];b.getPixels(px,0,w,0,0,w,w);return px;
 }
 void confirmPack(A9504 source,int index,boolean custom){
  WatchLink link=WatchLink.current;
  android.bluetooth.BluetoothGatt original=link==null?null:link.gatt;
  Bitmap base=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
  Canvas canvas=new Canvas(base);canvas.drawColor(Color.BLACK);
  Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  Rect square=new Rect(0,0,466,466);
  if(custom){
   backgroundOnly=true;
   try{paint(canvas,466,466);}finally{backgroundOnly=false;}
   brush.setColor(palette[color]);brush.setTextSize(20);brush.setTextAlign(Paint.Align.CENTER);
   String label=prefs.getString("label","A U R A");
   if(brush.measureText(label)>200)brush.setTextSize(4000/brush.measureText(label));
   if(index!=6)canvas.drawText(label,233,index%2==0?330:165,brush);
  }else{
   byte[] image=source.background;
   canvas.drawBitmap(BitmapFactory.decodeByteArray(image,0,image.length),null,square,brush);
  }
  Bitmap sample=base.copy(Bitmap.Config.ARGB_8888,true);
  byte[] image=source.styles[index];
  new Canvas(sample).drawBitmap(BitmapFactory.decodeByteArray(image,0,image.length),null,square,brush);
  ScrollView scroll=new ScrollView(a);
  LinearLayout body=new LinearLayout(a);body.setOrientation(1);
  body.setPadding(a.dp(18),a.dp(6),a.dp(18),a.dp(10));scroll.addView(body);
  ImageView preview=new ImageView(a);preview.setImageBitmap(sample);
  preview.setContentDescription("Approximate template preview");body.addView(preview,-1,a.dp(200));
  a.txt(body,"A9504  ·  WF "+(index+1)+"  ·  "+source.faces[index].length+" B",16,a.paper);
  a.txt(body,custom?"Your background with the watch’s clock. Time and position shown are approximate.":"Original template unchanged. Sample time shown.",14,a.gray);
  a.txt(body,"Experimental • check the watch list before sending. Keep the watch nearby until installation finishes.",14,a.accent);
  a.button(body,"Save for Fastrack",()->saveForFastrack(base));
  a.txt(body,"466 × 466 PNG without the clock. In Fastrack, open Watch faces → Custom and select this image.",13,a.gray);
  String why=link==null?"Connect your Optimus 2 Pro first":link.dial.check();
  if(why!=null)a.txt(body,why,15,a.paper);
  AlertDialog prompt=new AlertDialog.Builder(a).setTitle(custom?"My design":"Original template").setView(scroll)
   .setPositiveButton("Check slot",null).setNegativeButton("Back",null).show();
  Button send=prompt.getButton(AlertDialog.BUTTON_POSITIVE);
  send.setEnabled(why==null);
  send.setOnClickListener(v->{
   send.setEnabled(false);send.setText("Preparing…");
   new Thread(()->{
    try{
     byte[] data=custom?source.custom(index,pixels(base),pixels(Bitmap.createScaledBitmap(base,262,262,true))):source.faces[index].clone();
     A9504.check(data);
     a.ui.post(()->{
      if(!prompt.isShowing()||a.isDestroyed())return;
      prompt.dismiss();
      if(link!=WatchLink.current||link.gatt!=original||WatchLink.screen!=a){note("Connection changed. Preview again.");return;}
      String error=link.dial.check();
      if(error!=null){note(error);return;}
      link.dial.start(data);progress(link,base);
     });
    }catch(RuntimeException e){a.ui.post(()->{prompt.dismiss();note("WF validation failed. Nothing sent.");});}
   },"Aura-dial").start();
  });
 }
 void inspect(){
  WatchLink link=WatchLink.current;
  if(link==null||!link.compatible()){note("Connect your paired watch first");return;}
  TgSession session=link.tg;
  session.editing();
  AlertDialog wait=new AlertDialog.Builder(a).setTitle("Check watch faces")
   .setMessage("Waiting for the current watch task…").setNegativeButton("Cancel",null).show();
  new Runnable(){
   int tries;
   public void run(){
    if(!wait.isShowing()||a.isDestroyed())return;
    if(link!=WatchLink.current||link.tg!=session||!link.compatible()||WatchLink.screen!=a){
     wait.dismiss();note("Reconnect and check again");return;
    }
    if(!session.available()&&!link.busy&&tries++<90){a.ui.postDelayed(this,500);return;}
    wait.dismiss();
    String why=link.dial.check(true);
    if(why!=null){note(why);return;}
    link.dial.inspect();progress(link);
   }
  }.run();
 }
 void picker(LinearLayout rows,DialUpload upload,DialFlow snapshot){
  rows.removeAllViews();
  a.txt(rows,"Choose within 90 seconds. Numbers follow the watch list. If unsure, cancel.",14,a.gray);
  boolean photo=snapshot.hasPhoto();
  if(photo)a.txt(rows,"Only the existing photo can be replaced. This deletes it first. Other faces are locked.",15,a.accent);
  else if(!snapshot.room())a.txt(rows,"All slots used. Choose one removable face. Active and protected faces are locked.",15,a.accent);
  if(!photo&&snapshot.room()){
   a.txt(rows,"Aura will recheck the list and use the available ID for this experimental install. No replacement requested.",14,a.accent);
   a.button(rows,"Add ID "+snapshot.unusedId()+" without replacing",()->{
    if(!upload.choosing(snapshot))return;
    if(WatchLink.current!=upload.link||WatchLink.screen!=a){upload.stop("Connection changed");return;}
    upload.replace(snapshot,-1);
   });
  }
  for(int i=0;i<snapshot.installed;i++){
   int slot=i;
   String label=snapshot.slotLabel(i);
   if(!snapshot.eligible(i)){a.txt(rows,label,14,a.gray);continue;}
   a.button(rows,label,()->{
    if(!upload.choosing(snapshot))return;
    rows.removeAllViews();
    a.txt(rows,label,18,a.paper);
    a.txt(rows,photo?"Permanently delete Photo ID "+snapshot.id(slot)+" before uploading? Even with a free slot, this removes the old photo. If installation fails it cannot be restored by Aura. Cancel to keep it.":"Aura will delete this face first. It will be lost even if the new installation fails. Aura has no backup. Keep the watch nearby and connected.",15,a.accent);
    a.button(rows,"Cancel and keep current face",()->{if(upload.choosing(snapshot))upload.stop("Cancelled • no changes made");});
    a.button(rows,(photo?"Delete & replace Photo ID ":"Delete and replace ID ")+snapshot.id(slot),()->{
     rows.removeAllViews();
     if(WatchLink.current!=upload.link||WatchLink.screen!=a){
      if(upload.choosing(snapshot))upload.stop("Connection changed");
      return;
     }
     upload.replace(snapshot,slot);
    });
    a.button(rows,"Back to list",()->picker(rows,upload,snapshot));
   });
  }
  a.button(rows,"Cancel transfer",()->{if(upload.choosing(snapshot))upload.stop("Cancelled • no file sent");});
 }
 void saveForFastrack(Bitmap base){
  output=base;launch(create("image/png","Aura-Fastrack-466.png"),PNG);
 }
 void progress(WatchLink link){progress(link,null);}
 void progress(WatchLink link,Bitmap art){
  ScrollView scroll=new ScrollView(a);
  LinearLayout panel=new LinearLayout(a);panel.setOrientation(LinearLayout.VERTICAL);
  panel.setPadding(a.dp(22),a.dp(12),a.dp(22),a.dp(8));scroll.addView(panel);
  TextView info=a.txt(panel,"Starting…",16,a.paper);
  LinearLayout rows=new LinearLayout(a);rows.setOrientation(LinearLayout.VERTICAL);panel.addView(rows);

  AlertDialog p=new AlertDialog.Builder(a).setTitle(link.dial.inspecting?"Watch faces · read only":"Watch face transfer")
   .setView(scroll).setCancelable(false).setPositiveButton("Close",null).show();
  p.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  new Runnable(){
   DialFlow selection,waiting;
   public void run(){
    if(!p.isShowing()||a.isDestroyed())return;
    boolean live=link.dial.active();
    p.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!live);
    DialFlow current=link.dial.flow;
    if(live&&current!=null&&current.waiting()){
     if(waiting!=current){
      waiting=current;selection=null;rows.removeAllViews();
      a.txt(rows,"On the watch, hold the clock, swipe to a different face and tap to apply. Leave this screen open. Aura checks every 3 seconds. Nothing is deleted automatically.",15,a.paper);
      if(art!=null)a.button(rows,"Stop & save for Fastrack",()->{
       if(link.dial.flow!=current||!current.waiting())return;
       link.dial.stop("No changes made");p.dismiss();saveForFastrack(art);
      });
      a.button(rows,"Cancel",()->{if(link.dial.flow==current&&current.waiting())link.dial.stop("Cancelled • no changes made");});
     }
    }else if(link.dial.choosing(current)){
     waiting=null;
     if(selection!=link.dial.flow){selection=link.dial.flow;picker(rows,link.dial,selection);}
    }else if(selection!=null||waiting!=null){waiting=null;rows.removeAllViews();selection=null;scroll.scrollTo(0,0);}
    info.setText(link.dial.status+(live&&selection==null?"\n\nKeep the watch close and leave Bluetooth on.":""));
    if(live)a.ui.postDelayed(this,350);
    else p.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
   }
  }.run();
 }
 void choice(LinearLayout box,String[] names,int initial,boolean layout){
  Spinner s=new Spinner(a);s.setSaveEnabled(false);
  s.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,names));
  s.setSelection(initial);box.addView(s,-1,a.dp(50));
  s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
   public void onNothingSelected(AdapterView<?> parent){}
   public void onItemSelected(AdapterView<?> parent,View v,int pos,long id){
    if(layout)style=pos;else font=pos;save();
   }
  });
 }
 void save(){prefs.edit().putInt("style",style).putInt("color",color).putInt("font",font).apply();view.invalidate();}
 Intent create(String type,String title){
  return new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type).putExtra(Intent.EXTRA_TITLE,title);
 }
 void launch(Intent intent,int code){
  try{a.startActivityForResult(intent,code);}catch(RuntimeException e){note("File picker unavailable");}
 }
 void export(){
  watch=a.savedAddress();
  if(watch.isEmpty()){note("Connect your watch first");return;}
  new AlertDialog.Builder(a).setTitle("Export health history?")
   .setMessage("The CSV contains personal readings and dates for this watch. Choose a private location. No Bluetooth address is included.")
   .setPositiveButton("Choose location",(d,i)->launch(create("text/csv","Aura-Health.csv"),CSV)).setNegativeButton("Cancel",null).show();
 }
 void note(String msg){a.ui.post(()->{if(!a.isDestroyed())Toast.makeText(a,msg,Toast.LENGTH_LONG).show();});}
 void result(int code,int result,Intent data){
  if(result!=Activity.RESULT_OK||data==null||data.getData()==null){output=null;return;}
  Uri uri=data.getData();if(!"content".equals(uri.getScheme())){note("Select a document provider");return;}
  ContentResolver r=a.getContentResolver();
  if(code==ART){
   new Thread(()->{
    try(java.io.InputStream in=r.openInputStream(uri)){
     byte[] bytes=BackgroundArt.extract(in);
     BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
     BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);
     if(o.outWidth<120||o.outHeight<120||o.outWidth>8192||o.outHeight>8192)throw new java.io.IOException();
     o.inJustDecodeBounds=false;o.inSampleSize=1;
     while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>1600)o.inSampleSize*=2;
     Bitmap chosen=BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);
     if(chosen==null)throw new java.io.IOException();
     a.ui.post(()->{if(!a.isDestroyed()&&view!=null){photo=chosen;view.invalidate();note("Background ready • check the preview");}});
    }catch(Exception e){note("No supported background. Choose a PNG or JPG instead.");}
   },"Aura-background").start();return;
  }
  if(code==PACK){loadPack(uri);return;}
  if(code==CSV){
   if(watch==null||!watch.equals(a.savedAddress())){note("Watch changed. Export again.");return;}
   HealthLog.get(a).csv(watch,r,uri,this::note);return;
  }
  Bitmap image=output;output=null;
  new Thread(()->{
   try{
    if(code==PHOTO){
     Bitmap chosen=ImageDecoder.decodeBitmap(ImageDecoder.createSource(r,uri),(decoder,info,src)->{
      decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
      int w=info.getSize().getWidth(),h=info.getSize().getHeight();
      float scale=Math.min(1f,1440f/Math.max(w,h));
      decoder.setTargetSize(Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)));
     });
     a.ui.post(()->{if(!a.isDestroyed()&&view!=null){photo=chosen;view.invalidate();}});
    }else if(code==PNG&&image!=null){
     try(java.io.OutputStream out=r.openOutputStream(uri,"wt")){
      if(out==null||!image.compress(Bitmap.CompressFormat.PNG,100,out))throw new java.io.IOException();
     }
     note("Saved "+image.getWidth()+" × "+image.getHeight()+" PNG");
    }else note("Open the studio and try again");
   }catch(Exception e){note("File unavailable. Try another file or location.");}
  },"Aura-artwork").start();
 }
 final class Dial extends View{
  Dial(){super(a);setContentDescription("Watch face preview");}
  protected void onDraw(Canvas c){paint(c,getWidth(),getHeight());if(isShown())postInvalidateDelayed(1000);}
 }
 void paint(Canvas c,int width,int height){
  c.save();c.translate(width/2f,height/2f);float scale=Math.min(width,height)/500f;c.scale(scale,scale);
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);int tone=palette[color];
  Path clip=new Path();clip.addCircle(0,0,248,Path.Direction.CW);c.clipPath(clip);
  p.setShader(new RadialGradient(60,-150,370,new int[]{0xff40325a,0xff161321,0xff080910},null,Shader.TileMode.CLAMP));
  c.drawCircle(0,0,250,p);p.setShader(null);
  if(photo!=null){
   int w=photo.getWidth(),h=photo.getHeight(),side=Math.max(1,Math.min(w,h)*100/(100+zoom)),left=(w-side)*panX/100,top=(h-side)*panY/100;
   c.drawBitmap(photo,new Rect(left,top,left+side,top+side),new RectF(-250,-250,250,250),p);
   c.drawColor((shade*255/100)<<24);
  }
  p.setStrokeCap(Paint.Cap.ROUND);
  if(ticks)for(int i=0;i<60;i++){
   p.setColor(i%5==0?tone:0x80ffffff);p.setStrokeWidth(i%5==0?5:2);
   c.drawLine(0,-232,0,i%5==0?-215:-227,p);c.rotate(6);
  }
  if(backgroundOnly){c.restore();return;}
  LocalDateTime t=LocalDateTime.now();
  p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create(new String[]{"sans-serif-medium","serif","monospace"}[font],Typeface.BOLD));
  p.setColor(tone);p.setTextSize(22);String label=prefs.getString("label","A U R A");if(p.measureText(label)>240)p.setTextSize(22*240/p.measureText(label));c.drawText(label,0,style==2?-144:-100,p);
  p.setColor(Color.WHITE);
  if(style==1){
   p.setTextSize(23);c.drawText(t.format(DateTimeFormatter.ofPattern("EEE d")),0,98,p);
   for(int i=0;i<3;i++){
    c.save();c.rotate(i==0?t.getHour()*30+t.getMinute()/2f:i==1?t.getMinute()*6:t.getSecond()*6);
    p.setStrokeWidth(i==0?15:i==1?9:3);p.setColor(i==2?tone:Color.WHITE);
    c.drawLine(0,20,0,i==0?-108:i==1?-167:-190,p);c.restore();
   }
   c.drawCircle(0,0,11,p);
  }else{
   p.setTextSize(104);
   if(style==0)c.drawText(t.format(DateTimeFormatter.ofPattern("HH:mm")),0,32,p);
   else{c.drawText(t.format(DateTimeFormatter.ofPattern("HH")),0,-25,p);p.setColor(tone);c.drawText(t.format(DateTimeFormatter.ofPattern("mm")),0,77,p);}
   p.setTextSize(23);p.setColor(tone);c.drawText(t.format(DateTimeFormatter.ofPattern("EEE  dd MMM")),0,style==2?132:103,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(6);c.drawArc(-196,-196,196,196,-90,t.getSecond()*6,false,p);
  }
  c.restore();
 }
}
