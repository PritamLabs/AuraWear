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
 int faceFont,clockTone,handStyle;
 boolean analog;
 Dialog editor;
 final String[] fontNames={"Original","Bold","Serif","Mono"};
 final int[] inks={Color.WHITE,0xffd5baff,0xffa7f3d0,0xffffbe96,0xff99dcff,0xffffb3cd};
 LinearLayout group(LinearLayout parent){
  LinearLayout b=new LinearLayout(a);b.setOrientation(1);b.setBackground(a.shape(a.dusk,22));
  b.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=a.dp(12);parent.addView(b,lp);return b;
 }
 void swatches(LinearLayout parent,int[] tones,int initial,java.util.function.IntConsumer apply){
  LinearLayout row=a.horizontal(parent);
  String[] names={"White","Lilac","Mint","Peach","Sky","Rose"};
  for(int i=0;i<tones.length;i++){
   int k=i;TextView v=new TextView(a);v.setGravity(Gravity.CENTER);v.setTextSize(19);v.setTextColor(0xff21182b);
   v.setContentDescription((tones==inks?"Clock colour ":"Dial accent ")+names[i+6-tones.length]);v.setText(initial==k?"✓":"");v.setSelected(initial==k);
   android.graphics.drawable.GradientDrawable circle=a.shape(tones[i],24);
   circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
   int size=a.dp(Math.min(36,(a.getResources().getConfiguration().screenWidthDp-68)/tones.length-4));
   circle.setSize(size,size);
   android.graphics.drawable.LayerDrawable bg=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{circle});
   bg.setLayerGravity(0,Gravity.CENTER);bg.setLayerSize(0,size,size);v.setBackground(bg);
   row.addView(v,new LinearLayout.LayoutParams(0,a.dp(48),1));
   v.setOnClickListener(x->{apply.accept(k);view.invalidate();for(int j=0;j<row.getChildCount();j++){
    TextView item=(TextView)row.getChildAt(j);item.setSelected(j==k);item.setText(j==k?"✓":"");
   }});
  }
 }
 TextView option(LinearLayout parent,String title,String[] names,int initial,java.util.function.IntConsumer apply){
  TextView v=a.txt(parent,title+"    ·    "+names[initial],16,a.paper);v.setMinHeight(a.dp(50));
  v.setGravity(Gravity.CENTER_VERTICAL);v.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));v.setCompoundDrawablesWithIntrinsicBounds(0,0,R.drawable.forward,0);
  v.setTag(initial);v.setContentDescription(title+" "+names[initial]);
  v.setOnClickListener(x->new AlertDialog.Builder(a).setTitle(title).setSingleChoiceItems(names,(int)v.getTag(),(d,i)->{
   v.setTag(i);v.setContentDescription(title+" "+names[i]);v.setText(title+"    ·    "+names[i]);apply.accept(i);view.invalidate();d.dismiss();
  }).setNegativeButton("Cancel",null).show());
  return v;
 }
 void saveImage(){
  output=Bitmap.createBitmap(1080,1080,Bitmap.Config.ARGB_8888);paint(new Canvas(output),1080,1080);
  launch(create("image/png","Aura-Dial.png"),PNG);
 }
 // Isolate a gallery install from the user's unfinished Custom design.
 int motionId=-1;
 Signature gallery;
 // One preset for the gallery, both install modes, and the encoded WF banks.
 void preset(Signature sig){
  gallery=sig;signature=prefs.getString("label",DialMark.AURA);
  analog=false;zoom=0;shade=12;
  color=new int[]{0,2,1,3,4,1,2,0,4,3}[Signature.hue(sig.id)];
  ticks=sig.id<50;
  layoutIndex=sig.id>=50&&(sig.v==1||sig.v==3)?6:2;
  faceFont=sig.id<50?0:new int[]{1,1,2,1,3}[sig.v];
  clockTone=sig.id<50?0:color+1;
  String key="face."+sig.id+".";
  layoutIndex=prefs.getInt(key+"layout",layoutIndex);
  clockTone=prefs.getInt(key+"ink",clockTone);
  ticks=prefs.getBoolean(key+"ticks",ticks);
 }
 void liveDigital(Canvas c,int w,int h,float phase){
  if(w<=0||h<=0)return;
  gallery.draw(c,w,h,phase,null,true);
  paint(c,w,h);
 }
 void plate(Canvas c,Paint p){
  int y=layoutIndex==6?0:layoutIndex%2==0?-88:97;
  int x=layoutIndex==6?0:layoutIndex<2?-50:layoutIndex<4?0:50;
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);
  p.setColor(gallery.b);c.drawCircle(0,0,219,p);
  p.setColor(gallery.a);c.drawArc(-219,-219,219,219,-90,118,false,p);
  p.setStyle(Paint.Style.FILL);p.setColor(0x98060610);
  if(layoutIndex==6)c.drawRoundRect(-102,-177,102,177,65,65,p);
  else c.drawRoundRect(x-132,y-82,x+132,y+82,48,48,p);
 }

 // Dedicated export worker owns these buffers. paint() consumes each frame
 // synchronously, so one raster and two canvases serve the entire animation.
 private Bitmap frameOut;
 private Canvas rawCanvas,frameCanvas;
 private int[] framePixels;
 int[] motionPixels(Signature sig,int k){
  if(frameOut==null){
   frameOut=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
   rawCanvas=new Canvas(photo);frameCanvas=new Canvas(frameOut);framePixels=new int[466*466];
  }
  photo.eraseColor(Color.BLACK);
  sig.draw(rawCanvas,466,466,k/(float)A9504.FRAMES,null,true);
  frameOut.eraseColor(Color.BLACK);
  paint(frameCanvas,466,466);
  frameOut.getPixels(framePixels,0,466,0,0,466,466);
  return framePixels;
 }
 void clearWorker(){
  if(frameOut!=null)frameOut.recycle();
  if(photo!=null)photo.recycle();
  frameOut=photo=null;rawCanvas=frameCanvas=null;framePixels=null;
 }
 void applyFrame(int id,boolean moving,boolean digitalChosen){
  if(id<50&&!digitalChosen){note("Analog stays in preview. Choose a digital layout to continue.");return;}
  if(editor!=null&&editor.isShowing())return;
  WatchLink link=WatchLink.current;
  if(link!=null&&link.dial.active()){progress(link);return;}
  final String key="face."+id+".";
  motionId=moving?id:-1;
  int oldLayout=layoutIndex,oldColor=color,oldFont=faceFont,oldTone=clockTone;
  boolean oldAnalog=analog,oldTicks=ticks;
  int oldZoom=zoom,oldShade=shade;
  Bitmap oldPhoto=photo;
  Signature design=new Signature(id);
  preset(design);
  Bitmap frame=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
  Canvas target=new Canvas(frame);
  photo=frame;
  LinearLayout body=new LinearLayout(a);body.setOrientation(1);
  int gap=a.dp(20);body.setPadding(gap,0,gap,gap);
  ScrollView scroll=new ScrollView(a);scroll.addView(body);
  view=new Dial();view.setContentDescription("Watch preview with live digital clock");
  body.addView(view,-1,a.dp(212));
  TextView mode=a.txt(body,moving?"Animation  ·  10 frames  ·  Digital time":"Still image  ·  Digital time",15,a.accent);
  mode.setGravity(Gravity.CENTER);
  LinearLayout options=group(body);
  TextView label=a.txt(options,"Choose frame",15,a.paper);
  SeekBar seek=new SeekBar(a);seek.setMax(143);seek.setContentDescription("Animation frame");
  options.addView(seek,-1,a.dp(46));
  java.util.function.IntConsumer draw=n->{
   frame.eraseColor(Color.BLACK);
   design.draw(target,466,466,moving?n/(float)A9504.FRAMES:n/144f,null,true);
   if(!moving)label.setText(String.format(Locale.ROOT,"Choose frame    ·    %.2f s",n/24f));
   view.invalidate();
  };
  seek.setProgress((int)(System.currentTimeMillis()%6000)*24/1000);
  draw.accept(moving?0:seek.getProgress());
  if(moving){label.setVisibility(View.GONE);seek.setVisibility(View.GONE);}
  seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar bar,int progress,boolean user){draw.accept(progress);}
   public void onStartTrackingTouch(SeekBar bar){}
   public void onStopTrackingTouch(SeekBar bar){}
  });
  option(options,"Position",layouts,layoutIndex,i->{layoutIndex=i;prefs.edit().putInt(key+"layout",i).apply();});
  a.txt(options,"Clock colour",15,a.gray);
  swatches(options,inks,clockTone,i->{clockTone=i;prefs.edit().putInt(key+"ink",i).apply();});
  Switch markers=a.toggle();markers.setText("Minute markers");markers.setChecked(ticks);
  markers.setOnCheckedChangeListener((v,on)->{ticks=on;prefs.edit().putBoolean(key+"ticks",on).apply();view.invalidate();});options.addView(markers,-1,a.dp(46));
  a.button(body,moving?"Send animation":"Send still image",()->{
   if(gallery!=design||motionId!=(moving?id:-1)){note("Selection changed. Reopen this face.");return;}
   transfer();
  });
  Dialog sheet=editor=new AlertDialog.Builder(a).setTitle(Signature.names[id]+"  ·  Watch preview")
   .setView(scroll).setNegativeButton("Back",null).create();
  sheet.setOnDismissListener(d->{
   if(editor!=sheet)return;
   gallery=null;motionId=-1;pending=0;view=null;photo=oldPhoto;layoutIndex=oldLayout;color=oldColor;faceFont=oldFont;
   clockTone=oldTone;analog=oldAnalog;ticks=oldTicks;zoom=oldZoom;shade=oldShade;
  });
  sheet.show();
  if(moving)a.ui.postDelayed(new Runnable(){
   int k;
   public void run(){
    if(editor!=sheet||!sheet.isShowing()||a.isDestroyed())return;
    if(a.motion()&&view!=null&&view.hasWindowFocus())draw.accept(++k%A9504.FRAMES);
    a.ui.postDelayed(this,A9504.INTERVAL);
   }
  },A9504.INTERVAL);
 }
 void open(){
  if(editor!=null&&editor.isShowing())return;
  analog=false;faceFont=prefs.getInt("digits",0);clockTone=prefs.getInt("ink",0);
  Dialog dialog=editor=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
  int p=a.dp(18);
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);root.setBackgroundColor(a.ink);root.setPadding(p,0,p,a.dp(6));
  LinearLayout top=a.horizontal(root);
  TextView back=a.txt(top,"‹",34,a.paper);back.setContentDescription("Back");back.setOnClickListener(v->dialog.dismiss());
  back.setLayoutParams(new LinearLayout.LayoutParams(a.dp(40),a.dp(58)));back.setGravity(Gravity.CENTER_VERTICAL);
  TextView title=a.txt(top,"Watch face studio",23,a.paper);title.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
  TextView gallery=a.txt(top,"Gallery",15,a.accent);gallery.setGravity(Gravity.CENTER);gallery.setMinHeight(a.dp(48));
  gallery.setOnClickListener(v->{dialog.dismiss();new FaceStore(a).open();});
  ScrollView scroll=new ScrollView(a);scroll.setVerticalScrollBarEnabled(false);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout box=new LinearLayout(a);box.setOrientation(1);scroll.addView(box);
  LinearLayout modes=a.horizontal(box);modes.setPadding(6,6,6,6);modes.setBackground(a.shape(a.dusk,26));
  TextView digital=a.txt(modes,"Digital",15,a.paper),hands=a.txt(modes,"Analog",15,a.paper);
  for(TextView tab:new TextView[]{digital,hands}){
   tab.setGravity(Gravity.CENTER);tab.setLayoutParams(new LinearLayout.LayoutParams(0,a.dp(44),1));tab.setTypeface(Typeface.DEFAULT_BOLD);
  }
  view=new Dial();view.setContentDescription("Phone preview");
  LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-1,a.dp(Math.min(250,a.getResources().getConfiguration().screenHeightDp/3)));
  vp.setMargins(0,p,0,a.dp(6));box.addView(view,vp);
  TextView hint=a.txt(box,"",13,a.gray);hint.setGravity(Gravity.CENTER);hint.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));hint.setPadding(0,0,0,a.dp(14));
  LinearLayout clock=group(box),mechanical=group(box);
  position=option(clock,"Position",layouts,layoutIndex,this::setLayout);
  option(clock,"Clock font",fontNames,faceFont,i->{faceFont=i;prefs.edit().putInt("digits",i).apply();});
  a.txt(clock,"Clock colour",15,a.gray);
  swatches(clock,inks,clockTone,i->{clockTone=i;prefs.edit().putInt("ink",i).apply();});
  option(mechanical,"Hands",new String[]{"Lumen","Precision","Diver"},handStyle,i->handStyle=i);
  LinearLayout art=group(box);
  LinearLayout photoRow=a.actions(art);
  a.button(photoRow,"Choose photo",()->launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),PHOTO));
  a.button(photoRow,"Reset photo",()->{photo=null;zoom=0;panX=panY=50;dialog.dismiss();open();});a.split(photoRow);
  a.txt(art,"Dial accent",15,a.gray);swatches(art,palette,color,i->{color=i;save();});
  Button primary=a.button(root,"Send to watch",()->{if(analog)saveImage();else transfer();});
  java.util.function.Consumer<Boolean> select=isAnalog->{
   analog=isAnalog;prefs.edit().putBoolean("customAnalog",analog).apply();
   for(TextView tab:new TextView[]{digital,hands}){
    boolean selected=(tab==hands)==analog;
    tab.setSelected(selected);tab.setBackground(selected?a.shape(0xff51406e,24):null);tab.setTextColor(selected?a.paper:a.gray);
   }
   hint.setText(analog?"Live preview only  ·  Save as a still image":"Optimus 2 Pro  ·  Approximate clock preview");
   clock.setVisibility(analog?View.GONE:View.VISIBLE);mechanical.setVisibility(analog?View.VISIBLE:View.GONE);
   primary.setText(analog?"Save PNG":"Send to watch");view.invalidate();
  };
  hands.setOnClickListener(v->select.accept(true));digital.setOnClickListener(v->select.accept(false));select.accept(prefs.getBoolean("customAnalog",false));
  LinearLayout frame=a.disclosure(art,"Framing & markers");
  slider(frame,"Zoom",zoom,n->zoom=n);
  slider(frame,"Horizontal position",panX,n->panX=n);
  slider(frame,"Vertical position",panY,n->panY=n);
  slider(frame,"Darken photo",shade,n->shade=n);
  Switch marks=a.toggle();marks.setText("Minute markers");marks.setChecked(ticks);frame.addView(marks,-1,-2);
  marks.setOnClickListener(v->{ticks=marks.isChecked();prefs.edit().putBoolean("ticks",ticks).apply();view.invalidate();});
  a.txt(frame,"Pan after zooming. Changes apply to My design.",13,a.gray);
  a.button(frame,"Import HWT / ZIP artwork",()->launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),ART));
  a.txt(frame,"Reads a standalone background image only. Native clocks, encrypted themes and compiled resources are unsupported.",13,a.gray);
  a.button(frame,"Dial signature",()->{
   EditText name=new EditText(a);name.setSingleLine();name.setHint("Up to 12 characters");
   name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(12)});
   name.setText(prefs.getString("label","A U R A"));
   new AlertDialog.Builder(a).setTitle("Dial signature").setView(name).setPositiveButton("Apply",(d,i)->{
    prefs.edit().putString("label",name.getText().toString().trim()).apply();view.invalidate();
   }).setNegativeButton("Cancel",null).show();
  });
  LinearLayout tools=a.disclosure(box,"Watch & template settings");
  a.button(tools,"Check watch faces",this::inspect);
  a.button(tools,"Preview original template",()->{if(analog){note("Select Digital first");return;}prepare(false);});
  a.button(tools,"Import A9504 ZIP",()->{pending=0;pickPack();});
  a.button(tools,"Last install report",this::lastReport);
  LinearLayout exports=a.disclosure(box,"Export artwork");
  a.button(exports,"Save snapshot",this::saveImage);
  a.button(exports,"Save background without clock",()->{
   output=Bitmap.createBitmap(1080,1080,Bitmap.Config.ARGB_8888);
   backgroundOnly=true;
   try{paint(new Canvas(output),1080,1080);}finally{backgroundOnly=false;}
   launch(create("image/png","Aura-Background.png"),PNG);
  });
  dialog.setContentView(root);dialog.getWindow().setStatusBarColor(a.ink);dialog.getWindow().setNavigationBarColor(a.ink);
  dialog.show();dialog.getWindow().setLayout(-1,-1);
 }
 void lastReport(){
  WatchLink w=WatchLink.current;
  String address=a.savedAddress();
  SharedPreferences store=w!=null&&w.compatible()?w.syncPrefs:
   address.isEmpty()?null:a.getSharedPreferences("automation."+address,0);
  String last=store==null?"":store.getString("dialReport","");
  String motion=store==null?"":store.getString("dialMotionReport","");
  String report=last+(motion.isEmpty()||last.equals(motion)?"":"\n\nPrevious animation\n"+motion);
  AlertDialog.Builder d=new AlertDialog.Builder(a).setTitle("Last install report")
   .setMessage(report.isEmpty()?"No transfers saved for this watch yet.":report).setPositiveButton("Close",null);
  if(!report.isEmpty())d.setNeutralButton("Copy report",(x,i)->{
   a.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Aura Wear",report));note("Report copied");
  });
  d.show();
 }
 void setLayout(int index){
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
 int pending;
 synchronized A9504 readPack(Uri uri)throws Exception{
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
    return loaded;
 }
 void loadPack(Uri uri){
  final Dialog owner=editor;final int action=pending;pending=0;
  new Thread(()->{
   try{
    A9504 loaded=readPack(uri);
    a.ui.post(()->{if(!a.isDestroyed()&&!a.isFinishing()){pack=loaded;if(editor==owner&&owner.isShowing()&&!analog&&action!=0)confirmPack(pack,layoutIndex,action==1);else note("Template ready");}});
   }catch(Exception ex){note("Import the original custom_FT_A9504.zip without repacking it.");}
  },"Aura-import").start();
 }
 void transfer(){if(!analog)prepare(true);}
 void prepare(boolean custom){
  WatchLink link=WatchLink.current;
  if(link!=null&&link.dial.active()){progress(link);return;}
  if(pack==null){
   pending=custom?1:2;
   if(packFile().isFile())loadPack(null);
   else new AlertDialog.Builder(a).setTitle("One-time setup").setMessage("Choose custom_FT_A9504.zip from your files. Aura keeps a private copy for future installs.").setPositiveButton("Choose ZIP",(d,i)->pickPack()).setNegativeButton("Cancel",null).show();
   return;
  }
  confirmPack(pack,layoutIndex,custom);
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
  }else{
   byte[] image=source.background;
   canvas.drawBitmap(BitmapFactory.decodeByteArray(image,0,image.length),null,square,brush);
  }
  Bitmap sample=base.copy(Bitmap.Config.ARGB_8888,true);
  byte[] image=source.styles[index];
  final int type=faceFont,tint=inks[clockTone];
  final int animation=custom?motionId:-1;
  final Dialog origin=editor;
  final Signature selection=gallery;
  final DialStudio worker=animation>=0?new DialStudio(a):null;
  if(worker!=null){
   worker.preset(new Signature(animation));worker.motionId=animation;worker.layoutIndex=index;worker.color=color;worker.shade=shade;
   worker.ticks=ticks;worker.backgroundOnly=true;
   worker.signature=signature;
  }
  final boolean styled=custom&&(type!=0||tint!=Color.WHITE);
  if(custom)paint(new Canvas(sample),466,466);
  else new Canvas(sample).drawBitmap(BitmapFactory.decodeByteArray(image,0,image.length),null,square,brush);
  ScrollView scroll=new ScrollView(a);
  LinearLayout body=new LinearLayout(a);body.setOrientation(1);
  body.setPadding(a.dp(18),a.dp(6),a.dp(18),a.dp(10));scroll.addView(body);
  ImageView preview=new ImageView(a);preview.setImageBitmap(sample);
  preview.setContentDescription("Approximate template preview");body.addView(preview,-1,a.dp(200));
  a.txt(body,layouts[index]+"  ·  "+(custom?fontNames[type]:"Original")+" clock",16,a.paper);
  if(worker!=null)a.txt(body,"10 frames with live digital time. Use a free slot first. To reuse the current slot, switch faces on your watch.",15,a.accent);
  a.txt(body,styled?"Experimental font or colour. Appearance and installation on this watch are unverified. Choose Original and white for the tested clock.":"The watch controls time format and date. Position is approximate.",14,styled?a.accent:a.gray);
  a.button(a.disclosure(body,"Save for Fastrack"),"Save background PNG",()->saveForFastrack(base));
  String why=link==null?"Connect your Optimus 2 Pro first":link.dial.check();
  if(why!=null)a.txt(body,why,15,a.paper);
  AlertDialog prompt=new AlertDialog.Builder(a).setTitle(worker!=null?"Install animation":custom?"Install still image":"Original template").setView(scroll)
   .setPositiveButton("Check slot",null).setNegativeButton("Back",null).show();
  Button send=prompt.getButton(AlertDialog.BUTTON_POSITIVE);
  send.setEnabled(why==null);
  send.setOnClickListener(v->{
   send.setEnabled(false);send.setText("Preparing…");
   new Thread(()->{
    try{
     byte[] data=custom?source.custom(index,pixels(base),pixels(Bitmap.createScaledBitmap(base,262,262,true))):source.faces[index].clone();
     if(styled)data=A9504.clock(data,tint,type==0?null:(d,w,h)->raster(type,d,w,h));
     if(worker!=null){
      Signature sig=worker.gallery;
      worker.photo=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
      try{data=A9504.motion(data,k->worker.motionPixels(sig,k));}
      finally{worker.clearWorker();}
     }
     final byte[] ready=data;
     A9504.check(ready);
     if(A9504.isMotion(ready)!=(worker!=null))throw new IllegalArgumentException("Face type mismatch");
     a.ui.post(()->{
      if(!prompt.isShowing()||a.isDestroyed())return;
      prompt.dismiss();
      if(editor!=origin||origin==null||!origin.isShowing()||selection!=gallery||analog||animation!=(custom?motionId:-1)){
       note("Preview changed. Nothing sent.");return;
      }
      if(link!=WatchLink.current||link.gatt!=original||WatchLink.screen!=a){note("Connection changed. Preview again.");return;}
      String error=link.dial.check();
      if(error!=null){note(error);return;}
      link.dial.start(ready,animation);progress(link,base);
     });
    }catch(RuntimeException e){a.ui.post(()->{
     if(!prompt.isShowing()||a.isDestroyed())return;
     prompt.dismiss();
     String reason=e instanceof IllegalArgumentException&&e.getMessage()!=null?e.getMessage():"Invalid face data";
     String message=(worker==null?"Image":"Animation")+" validation failed • "+reason+". Nothing sent.";
     if(link!=null&&link==WatchLink.current&&link.gatt==original&&!link.dial.active())link.dial.record(message,animation);
     new AlertDialog.Builder(a).setTitle("Could not build face").setMessage(message).setPositiveButton("Close",null).show();
    });}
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
  a.txt(rows,"Choose a face within 90 seconds.",14,a.gray);
  if(snapshot.motion){motionPicker(rows,upload,snapshot);return;}
  boolean photo=snapshot.photoReplacement();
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
   if(!snapshot.eligible(i)){if(!photo)a.txt(rows,label,14,a.gray);continue;}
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
 boolean ready(DialUpload upload,DialFlow f,int revision){
  if(!upload.choosing(f)||f.revision!=revision)return false;
  if(WatchLink.current==upload.link&&WatchLink.screen==a)return true;
  upload.stop("Connection changed");return false;
 }
 void motionPicker(LinearLayout rows,DialUpload upload,DialFlow f){
  int revision=f.revision,active=f.currentMotion();
  int free=f.motionPin==0?f.unusedId():0;
  if(free>0){
   a.txt(rows,"Use a free slot to keep your current face.",15,a.gray);
   a.button(rows,"Install animation · ID "+free,()->{
    if(ready(upload,f,revision))upload.replace(f,-1);
   });
  }
  if(active>=0&&f.motionPin==0){
   int id=f.id(active);
   a.txt(rows,"Animation "+id+" is live. Switch to a built-in face before updating this slot.",14,a.gray);
   a.button(rows,"Reuse ID "+id+" after switching",()->{
    if(ready(upload,f,revision))upload.selectMotion(f,revision,id,true,false);
   });
  }
  if(f.motionSwitch()){
   int id=f.motionPin;
   a.txt(rows,"ID "+id+" is selected. On your watch, switch to a different face temporarily. Aura will keep ID "+id+" as the target.",15,a.paper);
   a.button(rows,"I switched · check ID "+id,()->{
    if(ready(upload,f,revision))upload.selectMotion(f,revision,id,true,false);
   });
  }
  for(int i=0;i<f.installed;i++){
   if(i==active||!f.writableMotion(i))continue;
   int id=f.id(i);
   a.button(rows,"Replace animation · ID "+id,()->motionConfirm(rows,upload,f,revision,id));
  }
  if(active<0&&free==0&&f.motionPin==0)a.txt(rows,"Only inactive animations can be replaced.",14,a.gray);
  a.button(rows,f.motionPin==0?"Refresh watch selection":"Back to all slots",()->{
   if(ready(upload,f,revision))upload.selectMotion(f,revision,0,true,false);
  });
  a.button(rows,"Cancel transfer",()->{if(upload.choosing(f))upload.stop("Cancelled • no changes made");});
 }
 void motionConfirm(LinearLayout rows,DialUpload upload,DialFlow f,int revision,int id){
  if(!ready(upload,f,revision))return;
  rows.removeAllViews();
  a.txt(rows,"Animation · ID "+id,20,a.paper);
   a.txt(rows,"This animation is inactive. Try updating the same ID without deleting it first.",15,a.paper);
   a.button(rows,"Apply to ID "+id,()->{
    if(ready(upload,f,revision))upload.selectMotion(f,revision,id,false,true);
   });
   a.button(rows,"Reinstall options",()->{
    if(!ready(upload,f,revision))return;
    rows.removeAllViews();
    a.txt(rows,"Delete animation "+id+"?",20,a.paper);
    a.txt(rows,"Only use this if the watch refuses an update. Permanently delete ID "+id+" and install the new face in that slot. A failed transfer can leave it empty. No backup is available.",15,0xffffb5ba);
    a.button(rows,"Keep this face",()->motionConfirm(rows,upload,f,revision,id));
    a.button(rows,"Delete & reinstall ID "+id,()->{
     if(ready(upload,f,revision))upload.selectMotion(f,revision,id,false,false);
    });
   });
  a.button(rows,"Back to slots",()->{if(ready(upload,f,revision))picker(rows,upload,f);});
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
  ProgressBar bar=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);panel.addView(bar,-1,a.dp(10));
  LinearLayout rows=new LinearLayout(a);rows.setOrientation(LinearLayout.VERTICAL);panel.addView(rows);

  AlertDialog p=new AlertDialog.Builder(a).setTitle(link.dial.inspecting?"Watch faces · read only":"Watch face transfer")
   .setView(scroll).setCancelable(false).setPositiveButton("Close",null).show();
  p.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  new Runnable(){
   DialFlow selection,waiting;int revision=-1;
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
     if(selection!=current||revision!=current.revision){
      selection=current;revision=current.revision;picker(rows,link.dial,current);scroll.scrollTo(0,0);
     }
    }else if(selection!=null||waiting!=null){waiting=null;rows.removeAllViews();selection=null;scroll.scrollTo(0,0);}
    String status=link.dial.status;
    bar.setVisibility(live&&status.contains("% confirmed")?View.VISIBLE:View.GONE);
    if(bar.getVisibility()==View.VISIBLE){
     java.util.regex.Matcher percent=java.util.regex.Pattern.compile("([0-9]+)%").matcher(status);
     if(percent.find())bar.setProgress(Integer.parseInt(percent.group(1)));
    }
    if(!live&&status.contains("listed again")&&status.endsWith("FINISH 1")){
     status="Transfer complete. Check the new face on your watch.";
     a.txt(a.disclosure(panel,"Transfer details"),link.dial.status,13,a.gray);
    }
    info.setText(status+(live&&selection==null?"\n\nKeep the watch close and leave Bluetooth on.":""));
    if(live)a.ui.postDelayed(this,350);
    else p.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
   }
  }.run();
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
 static final int VIDEO=706;
 int selected=-1;
 boolean rendering,includeHands;
 void video(int id,boolean hands){
  if(rendering){note("Video export in progress");return;}
  selected=id;includeHands=hands&&id<50;
  launch(create("video/mp4","Aura-"+Signature.names[id]+(includeHands?"-Analog":"")+".mp4"),VIDEO);
 }
 void renderVideo(Uri dest){
  if(rendering||selected<0)return;
  int id=selected;boolean hands=includeHands;selected=-1;rendering=true;
  AlertDialog wait=new AlertDialog.Builder(a).setTitle("Saving animation").setMessage("Preparing video…").setCancelable(false).show();
  new Thread(()->{
   java.io.File file=null;
   try{
    file=java.io.File.createTempFile("aura",".mp4",a.getCacheDir());
    LoopVideo.encode(id,file,hands,n->a.ui.post(()->{if(wait.isShowing())wait.setMessage("Rendering background  ·  "+n+"%");}));
    try(java.io.OutputStream out=a.getContentResolver().openOutputStream(dest,"wt")){
     if(out==null)throw new java.io.IOException();java.nio.file.Files.copy(file.toPath(),out);
    }
    note(hands?"Analog video saved":"Animated background saved");
   }catch(Exception ex){note("Video export failed. Check storage or try another folder.");}
   finally{if(file!=null)file.delete();a.ui.post(()->{rendering=false;if(!a.isDestroyed())wait.dismiss();});}
  },"Aura-video").start();
 }
 void result(int code,int result,Intent data){
  if(result!=Activity.RESULT_OK||data==null||data.getData()==null){output=null;return;}
  Uri uri=data.getData();if(!"content".equals(uri.getScheme())){note("Select a document provider");return;}
  ContentResolver r=a.getContentResolver();
  if(code==VIDEO){renderVideo(uri);return;}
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
  protected void onDraw(Canvas c){paint(c,getWidth(),getHeight());if(isShown())postInvalidateDelayed(analog&&a.motion()?50:1000);}
 }
 private String signature=DialMark.AURA;
 private final Paint brush=new Paint();
 private final Path dialClip=new Path();
 private final Rect sourceRect=new Rect();
 private final RectF targetRect=new RectF(-250,-250,250,250);
 private Shader backdrop;
 void paint(Canvas c,int width,int height){
  c.save();c.translate(width/2f,height/2f);float scale=Math.min(width,height)/500f;c.scale(scale,scale);
  Paint p=brush;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);int tone=palette[color];
  if(dialClip.isEmpty())dialClip.addCircle(0,0,248,Path.Direction.CW);
  c.clipPath(dialClip);
  if(photo!=null||gallery==null){
  if(backdrop==null)backdrop=new RadialGradient(60,-150,370,new int[]{0xff40325a,0xff161321,0xff080910},null,Shader.TileMode.CLAMP);
  p.setShader(backdrop);
  c.drawCircle(0,0,250,p);p.setShader(null);
  }
  if(photo!=null){
   int w=photo.getWidth(),h=photo.getHeight(),side=Math.max(1,Math.min(w,h)*100/(100+zoom)),left=(w-side)*panX/100,top=(h-side)*panY/100;
   sourceRect.set(left,top,left+side,top+side);c.drawBitmap(photo,sourceRect,targetRect,p);
  }
  if(photo!=null||gallery!=null)c.drawColor((shade*255/100)<<24);
  boolean digital=gallery!=null&&gallery.id>=50;
  if(digital)plate(c,p);
  p.setStrokeCap(Paint.Cap.ROUND);
  c.save();
  if(ticks)for(int i=0;i<60;i++){
   p.setColor(i%5==0?tone:0x80ffffff);p.setStrokeWidth(i%5==0?5:2);
   c.drawLine(0,-232,0,i%5==0?-215:-227,p);c.rotate(6);
  }
  c.restore();
  c.scale(500f/466,500f/466);
  p.setTextAlign(Paint.Align.CENTER);
  if(gallery!=null){
   gallery.brand.watch(c,layoutIndex,!digital,digital?Color.WHITE:tone,digital?DialMark.AURA:signature);
  }else if(!analog&&layoutIndex!=6){
   p.setColor(tone);p.setTextSize(20);String label=prefs.getString("label","A U R A");
   if(p.measureText(label)>200)p.setTextSize(4000/p.measureText(label));
   int y=layoutIndex%2==0?97:-68;
   c.drawText(label,0,y,p);
  }
  if(!backgroundOnly){
   LocalDateTime now=LocalDateTime.now();
   if(analog)analog(c,p,now,tone);else time(c,p,now);
  }
  c.restore();
 }
 static final Typeface[] FONTS={Typeface.create("sans-serif",0),Typeface.create("sans-serif-medium",1),Typeface.create("serif",1),Typeface.create("monospace",1)};
 static Typeface digits(int choice){return FONTS[choice];}
 private static final DateTimeFormatter H24=DateTimeFormatter.ofPattern("HH",Locale.US),H12=DateTimeFormatter.ofPattern("hh",Locale.US),
   MIN=DateTimeFormatter.ofPattern("mm",Locale.US),DAY=DateTimeFormatter.ofPattern("EEE dd",Locale.US);
 private LocalDateTime displayedMinute;
 private boolean display24;
 private String hour,minute,dayText,clockText;
 static int[] raster(int choice,int d,int w,int h){
  Bitmap tile=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
  Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);pen.setTypeface(digits(choice));pen.setTextSize(150);pen.setColor(Color.WHITE);
  String ch=Integer.toString(d);Rect bounds=new Rect();pen.getTextBounds(ch,0,1,bounds);
  Canvas canvas=new Canvas(tile);canvas.scale(w/(float)bounds.width(),h/(float)bounds.height());
  canvas.drawText(ch,-bounds.left,-bounds.top,pen);
  int[] pixels=new int[w*h];tile.getPixels(pixels,0,w,0,0,w,h);tile.recycle();return pixels;
 }
 void time(Canvas c,Paint p,LocalDateTime t){
  boolean stack=layoutIndex==6,upper=layoutIndex%2==0;
  float x=layoutIndex<2?-50:layoutIndex<4||stack?0:50;
  float y=upper?-76:148;
  p.setColor(inks[clockTone]);p.setTypeface(digits(faceFont));p.setTextSize(stack?145:94);
  if(displayedMinute==null||!displayedMinute.toLocalDate().equals(t.toLocalDate())||
     displayedMinute.getHour()!=t.getHour()||displayedMinute.getMinute()!=t.getMinute()){
   displayedMinute=t;display24=android.text.format.DateFormat.is24HourFormat(a);
   hour=t.format(display24?H24:H12);minute=t.format(MIN);clockText=hour+":"+minute;
   dayText=t.format(DAY).toUpperCase(Locale.US);
  }
  if(stack&&gallery!=null){
   p.setTextSize(140);
   p.setTextScaleX(146/p.measureText("00"));
   c.drawText(hour,0,-32,p);c.drawText(minute,0,98,p);p.setTextScaleX(1);
  }else if(stack){c.drawText(hour,0,-28,p);c.drawText(minute,0,93,p);}
  else{
   String value=clockText;
   p.setTextScaleX(213/p.measureText(value));c.drawText(value,x,y,p);p.setTextScaleX(1);
  }
  p.setTypeface(Typeface.DEFAULT);p.setTextSize(stack&&gallery!=null?26:33);
  c.drawText(dayText,x,stack?148:upper?y+46:y-88,p);
 }
 void analog(Canvas c,Paint p,LocalDateTime t,int tone){
  boolean diver=handStyle==2,thin=handStyle==1;
  p.setColor(tone);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(diver?5:1.5f);
  c.drawCircle(0,0,diver?188:192,p);p.setStyle(Paint.Style.FILL);
  p.setTextSize(diver?35:27);p.setTypeface(Typeface.create(thin?"serif":"sans-serif-medium",0));
  for(int i=0;i<12;i++){
   double angle=i*Math.PI/6;
   if(thin||i%3==0)c.drawText(""+(i==0?12:i),(float)Math.sin(angle)*157,10-(float)Math.cos(angle)*157,p);
   else{c.save();c.rotate(i*30);p.setStrokeWidth(diver?12:4);c.drawLine(0,-168,0,-153,p);c.restore();}
  }
  p.setTextSize(17);c.drawText(prefs.getString("label","A U R A"),0,-82,p);
  p.setColor(0xff342944);c.drawRoundRect(-56,62,56,96,12,12,p);
  p.setColor(Color.WHITE);p.setTextSize(20);c.drawText(t.format(DateTimeFormatter.ofPattern("EEE dd",Locale.US)).toUpperCase(Locale.US),0,86,p);
  float sec=t.getSecond()+(a.motion()?t.getNano()/1e9f:0);
  for(int i=0;i<3;i++){
   c.save();c.rotate(i==0?t.getHour()*30+t.getMinute()/2f:i==1?t.getMinute()*6+sec/10:sec*6);
   float len=i==0?104:i==1?145:182;
   p.setColor(i==2?tone:0xfffaf5ff);p.setStrokeWidth(i==2?2:thin?5:diver?17:i==0?12:8);
   c.drawLine(0,i==2?40:16,0,-len,p);
   if(diver&&i!=2){p.setStrokeWidth(7);p.setColor(0xff574674);c.drawLine(0,-30,0,12-len,p);}
   if(i==2)c.drawCircle(0,34,6,p);c.restore();
  }
  c.drawCircle(0,0,12,p);p.setColor(0xff18131e);c.drawCircle(0,0,5,p);
 }
}
