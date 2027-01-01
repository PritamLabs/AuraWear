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
 static final int PHOTO=701,PNG=702,CSV=703,ART=705;
 int zoom=0,panX=50,panY=50,shade;
 boolean ticks;
 static final String[] layouts={"Upper left","Lower left","Upper centre","Lower centre","Upper right","Lower right","Stacked"};
 volatile A9504 pack;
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
  layoutIndex=Math.max(0,Math.min(layouts.length-1,prefs.getInt("watchLayout",2)));
  shade=prefs.getInt("shade",34);ticks=prefs.getBoolean("ticks",true);
  color=Math.max(0,Math.min(palette.length-1,prefs.getInt("color",0)));style=prefs.getInt("style",0);font=prefs.getInt("font",0);
 }
 int faceFont,clockTone,handStyle;
 boolean analog;
 Dialog editor;
 final String[] fontNames={"Original","Bold","Serif","Mono"};
 static final int[] STANDARD_INKS={Color.WHITE,0xffd5baff,0xffa7f3d0,0xffffbe96,0xff99dcff,0xffffb3cd};
 int[] inks=STANDARD_INKS;
 LinearLayout group(LinearLayout parent){
  LinearLayout b=new LinearLayout(a);b.setOrientation(1);b.setBackground(a.shape(a.dusk,22));
  b.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=a.dp(12);parent.addView(b,lp);return b;
 }
 void swatches(LinearLayout parent,int[] tones,int initial,java.util.function.IntConsumer apply){
  LinearLayout row=a.horizontal(parent);
  String[] names={"White","Lilac","Mint","Peach","Sky","Rose","Matched"};
  for(int i=0;i<tones.length;i++){
   int k=i;TextView v=new TextView(a);v.setGravity(Gravity.CENTER);v.setTextSize(19);v.setTextColor(0xff21182b);
   v.setContentDescription((tones==inks?"Clock colour ":"Dial accent ")+names[tones==inks?i:i+1]);v.setText(initial==k?"✓":"");v.setSelected(initial==k);
   android.graphics.drawable.GradientDrawable circle=a.shape(tones[i],24);
   circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
   int size=a.dp(Math.min(36,(a.getResources().getConfiguration().screenWidthDp-68)/tones.length-4));
   circle.setSize(size,size);
   android.graphics.drawable.LayerDrawable bg=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{circle});
   bg.setLayerGravity(0,Gravity.CENTER);bg.setLayerSize(0,size,size);v.setBackground(bg);
   row.addView(v,new LinearLayout.LayoutParams(0,a.dp(48),1));
   v.setOnClickListener(x->{apply.accept(k);if(view!=null)view.invalidate();for(int j=0;j<row.getChildCount();j++){
    TextView item=(TextView)row.getChildAt(j);item.setSelected(j==k);item.setText(j==k?"✓":"");
   }});
  }
 }
 TextView option(LinearLayout parent,String title,String[] names,int initial,java.util.function.IntConsumer apply){
  TextView v=a.txt(parent,title+"    ·    "+names[initial],16,a.paper);v.setMinHeight(a.dp(50));
  v.setGravity(Gravity.CENTER_VERTICAL);v.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));v.setCompoundDrawablesWithIntrinsicBounds(0,0,R.drawable.forward,0);
  v.setTag(initial);v.setContentDescription(title+" "+names[initial]);
  v.setOnClickListener(x->new AlertDialog.Builder(a).setTitle(title).setSingleChoiceItems(names,(int)v.getTag(),(d,i)->{
   v.setTag(i);v.setContentDescription(title+" "+names[i]);v.setText(title+"    ·    "+names[i]);apply.accept(i);if(view!=null)view.invalidate();d.dismiss();
  }).setNegativeButton("Cancel",null).show());
  return v;
 }
 void saveImage(){
  output=Bitmap.createBitmap(1080,1080,Bitmap.Config.ARGB_8888);paint(new Canvas(output),1080,1080);
  launch(create("image/png","Aura-Dial.png"),PNG);
 }
 // Isolate a gallery install from the user's unfinished Custom design.

 Signature gallery;
 A9504.Timing timing=A9504.Timing.FLOW;
 static final String[] SPEEDS={"Original · 10 frames","Smooth · 16 frames","Fluid · 20 frames","Compact · 10 frames, less data"};
 void timing(int index){
  timing=A9504.Timing.values()[index];
  String key="face."+gallery.id+".";
  prefs.edit().putInt(key+"profile",index).putBoolean(key+"original",timing==A9504.Timing.ORIGINAL).apply();
 }
 // One preset for the gallery, both install modes, and the encoded WF banks.
 DialFlow replacing;
 int replaceKey;
 boolean cacheArt;
 String lastArt;
 void preset(Signature sig){
  gallery=sig;signature=prefs.getString("label",DialMark.AURA);
  analog=false;zoom=0;shade=12;
  String key="face."+sig.id+".";
  int choice=prefs.getInt(key+"profile",prefs.getBoolean(key+"original",false)?0:1);
  timing=choice>=0&&choice<SPEEDS.length?A9504.Timing.values()[choice]:A9504.Timing.FLOW;
  sig.lighting=prefs.getBoolean(key+"light",true);
  if(sig.id<50){layoutIndex=6;clockTone=0;ticks=false;inks=new int[]{WatchArt.mix(sig.a,Color.WHITE,.22f)};return;}
  color=new int[]{0,2,1,3,4,1,2,0,4,3}[Signature.hue(sig.id)];
  ticks=false;
  layoutIndex=sig.layout();
  faceFont=new int[]{1,1,2,1,3}[sig.v];
  clockTone=STANDARD_INKS.length;
  inks=Arrays.copyOf(STANDARD_INKS,clockTone+1);
  inks[clockTone]=sig.frames!=null?sig.frames.theme.ink:WatchArt.mix(sig.a,Color.WHITE,.14f);
  if(sig.frames!=null){
   sig.frames.size=MotionTheme.valid(prefs.getInt(key+"size",0),MotionTheme.SIZES);
   sig.frames.crop=MotionTheme.valid(prefs.getInt(key+"crop",0),MotionTheme.CROPS);
  }
  int savedLayout=prefs.getInt(key+"layout",layoutIndex);
  if(savedLayout>=0&&savedLayout<layouts.length&&!(savedLayout==6&&sig.horizontalOnly()))layoutIndex=savedLayout;
  int savedTone=prefs.getInt(key+"ink",clockTone);
  if(savedTone>=0&&savedTone<inks.length)clockTone=savedTone;
  ticks=prefs.getBoolean(key+"ticks",ticks);
 }
 void liveDigital(Canvas c,int w,int h,float phase,Calendar galleryTime,boolean format24,boolean animate){
  if(w<=0||h<=0)return;
  gallery.background(c,w,h,phase,layoutIndex,inks[clockTone],ticks);
  gallery.clockLight.time(gallery,c,w,h,layoutIndex,inks[clockTone],galleryTime,format24,phase,animate);
 }
 // Only the ring, numerals and animated art are rendered into these frames.
 // Live hands must come from the owner's original clock records.
 byte[] classic(CrownFace source,java.util.function.BooleanSupplier cancelled){
  if(source==null||gallery==null||gallery.id>=50||analog||!backgroundOnly)throw new IllegalArgumentException("Classic only");
  try(MotionCanvas renderer=new MotionCanvas()){
   java.util.function.IntFunction<int[]> render=k->{
    if(cancelled.getAsBoolean())throw new java.util.concurrent.CancellationException();
    return renderer.render(gallery,k,6,Color.WHITE,false,true,timing);
   };
   int[] first=render.apply(0);
   Bitmap thumb=Bitmap.createScaledBitmap(renderer.frame,262,262,true);
   if(cacheArt)lastArt=InstalledFaces.encode(thumb);
   try{return source.animate(first,pixels(thumb),render,timing);}finally{thumb.recycle();}
  }
 }
 byte[] animation(A9504 source,java.util.function.BooleanSupplier cancelled){
  if(gallery==null||analog||!backgroundOnly)throw new IllegalArgumentException("Choose a watch design");
  Signature sig=gallery;
  boolean four=sig.id<50;
  if(four&&(layoutIndex!=6||clockTone!=0))throw new IllegalArgumentException("Four dials need stacked time");
  try(MotionCanvas renderer=new MotionCanvas()){
   if(cancelled.getAsBoolean())throw new java.util.concurrent.CancellationException();
   int tint=inks[clockTone];
   int[] first=renderer.render(sig,0,layoutIndex,tint,ticks,false,timing);
   Bitmap thumb=Bitmap.createScaledBitmap(renderer.frame,262,262,true);
   if(cacheArt)lastArt=InstalledFaces.encode(thumb);
   byte[] base;
   try{base=source.custom(layoutIndex,first,pixels(thumb));}finally{thumb.recycle();}
   A9504.numbersOnly(base);
   base=A9504.clock(base,tint,four?Regulator::pixels:sig::glyph);
   byte[] motion=A9504.motion(base,k->{
    if(cancelled.getAsBoolean())throw new java.util.concurrent.CancellationException();
    return k==0?first:renderer.render(sig,k,layoutIndex,tint,ticks,false,timing);
   },null,timing);
   if(!A9504.isMotion(motion)||four!=Regulator.matches(motion))throw new IllegalArgumentException("Wrong clock");
   return motion;
  }
 }
 void open(){
  if(editor!=null&&editor.isShowing())return;
  analog=false;faceFont=Math.max(0,Math.min(fontNames.length-1,prefs.getInt("digits",0)));
  clockTone=Math.max(0,Math.min(inks.length-1,prefs.getInt("ink",0)));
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
   primary.setText(analog?"Save PNG":"Send to watch");if(view!=null)view.invalidate();
  };
  hands.setOnClickListener(v->select.accept(true));digital.setOnClickListener(v->select.accept(false));select.accept(prefs.getBoolean("customAnalog",false));
  LinearLayout frame=a.disclosure(art,"Framing & markers");
  slider(frame,"Zoom",zoom,n->zoom=n);
  slider(frame,"Horizontal position",panX,n->panX=n);
  slider(frame,"Vertical position",panY,n->panY=n);
  slider(frame,"Darken photo",shade,n->shade=n);
  Switch marks=a.toggle();marks.setText("Minute markers");marks.setChecked(ticks);frame.addView(marks,-1,-2);
  marks.setOnClickListener(v->{ticks=marks.isChecked();prefs.edit().putBoolean("ticks",ticks).apply();if(view!=null)view.invalidate();});
  a.txt(frame,"Pan after zooming. Changes apply to My design.",13,a.gray);
  a.button(frame,"Import HWT / ZIP artwork",()->launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),ART));
  a.txt(frame,"Reads a standalone background image only. Native clocks, encrypted themes and compiled resources are unsupported.",13,a.gray);
  a.button(frame,"Dial signature",()->{
   EditText name=new EditText(a);name.setSingleLine();name.setHint("Up to 12 characters");
   name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(12)});
   name.setText(prefs.getString("label",""));
   new AlertDialog.Builder(a).setTitle("Dial signature").setView(name).setPositiveButton("Apply",(d,i)->{
    prefs.edit().putString("label",name.getText().toString().trim()).apply();if(view!=null)view.invalidate();
   }).setNegativeButton("Cancel",null).show();
  });
  LinearLayout tools=a.disclosure(box,"Watch & template settings");
  a.button(tools,"Check watch faces",this::inspect);
  a.txt(tools,"Optimus 2 Pro layouts are built in. No download needed.",14,a.gray);
  a.button(tools,"Last install report",this::lastReport);
  a.button(tools,"Export a gallery video",()->new AlertDialog.Builder(a).setTitle("Save a preview video")
    .setItems(Arrays.stream(MotionTheme.GALLERY).mapToObj(i->Signature.names[i]).toArray(String[]::new),
      (d,k)->{int id=MotionTheme.GALLERY[k];video(id,id<50);}).setNegativeButton("Back",null).show());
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
    apply.accept(v);text.setText(label+"   "+v+"%");if(view!=null)view.invalidate();
   }
   public void onStartTrackingTouch(SeekBar b){}
   public void onStopTrackingTouch(SeekBar b){prefs.edit().putInt("shade",shade).apply();}
  });
 }
 A9504 readPack(){return A9504.local(null,(d,w,h)->raster(0,d,w,h));}
 void transfer(){
  if(analog)return;
  WatchLink link=WatchLink.current;
  if(link!=null&&link.dial.active()){progress(link);return;}
  if(pack==null)pack=readPack();
  confirmPack(pack,layoutIndex);
 }
 static int[] pixels(Bitmap b){
  int w=b.getWidth();int[] px=new int[w*w];b.getPixels(px,0,w,0,0,w,w);return px;
 }
 void confirmPack(A9504 source,int index){
  WatchLink link=WatchLink.current;
  android.bluetooth.BluetoothGatt original=link==null?null:link.gatt;
  Bitmap base=Bitmap.createBitmap(466,466,Bitmap.Config.ARGB_8888);
  Canvas canvas=new Canvas(base);canvas.drawColor(Color.BLACK);
  backgroundOnly=true;
  try{paint(canvas,466,466);}finally{backgroundOnly=false;}
  Bitmap sample=base.copy(Bitmap.Config.ARGB_8888,true);
  final int type=faceFont,tint=inks[clockTone];
  final Dialog origin=editor;
  final boolean styled=type!=0||tint!=Color.WHITE;
  paint(new Canvas(sample),466,466);
  ScrollView scroll=new ScrollView(a);
  LinearLayout body=new LinearLayout(a);body.setOrientation(1);
  body.setPadding(a.dp(18),a.dp(6),a.dp(18),a.dp(10));scroll.addView(body);
  ImageView preview=new ImageView(a);preview.setImageBitmap(sample);
  preview.setContentDescription("Approximate template preview");body.addView(preview,-1,a.dp(200));
  a.txt(body,layouts[index]+"  ·  "+fontNames[type]+" clock",16,a.paper);
  a.txt(body,styled?"Experimental font or colour. Appearance and installation on this watch are unverified. Check the clock on your watch after installing.":"The watch controls the time format. Position is approximate.",14,styled?a.accent:a.gray);
  a.button(a.disclosure(body,"Save for Fastrack"),"Save background PNG",()->saveForFastrack(base));
  String why=link==null?"Connect your Optimus 2 Pro first":link.dial.check();
  TextView availability=a.txt(body,why==null?"":why,15,a.paper);
  AlertDialog prompt=new AlertDialog.Builder(a).setTitle("Install still image").setView(scroll)
   .setPositiveButton("Install",null).setNegativeButton("Back",null).show();
  Button send=prompt.getButton(AlertDialog.BUTTON_POSITIVE);
  send.setEnabled(why==null);final boolean[] started={false};
  new Runnable(){
   public void run(){
    if(!prompt.isShowing()||started[0]||a.isDestroyed())return;
    String why=link==null||link!=WatchLink.current||link.gatt!=original?"Reconnect the watch and reopen this preview":link.dial.check();
    if(link!=null&&link==WatchLink.current&&link.tg!=null&&a.foreground)link.tg.editing();
    Main.changed(availability,why==null?"Ready":why);send.setEnabled(why==null);
    a.ui.postDelayed(this,650);
   }
  }.run();
  send.setOnClickListener(v->{
   started[0]=true;send.setEnabled(false);send.setText("Preparing…");
   new Thread(()->{
    try{
     Bitmap thumb=Bitmap.createScaledBitmap(base,262,262,true);
     byte[] data;
     try{data=source.custom(index,pixels(base),pixels(thumb));}finally{thumb.recycle();}
     A9504.numbersOnly(data);
     if(styled)data=A9504.clock(data,tint,type==0?null:(d,w,h)->raster(type,d,w,h));
     final byte[] ready=data;
     final String picture=InstalledFaces.encode(base);
     A9504.check(ready);
     if(A9504.isMotion(ready))throw new IllegalArgumentException("Face type mismatch");
     a.ui.post(()->{
      if(!prompt.isShowing()||a.isDestroyed())return;
      prompt.dismiss();
      if(editor!=origin||origin==null||!origin.isShowing()||gallery!=null||analog){
       note("Preview changed. Nothing sent.");return;
      }
      if(link!=WatchLink.current||link.gatt!=original||WatchLink.screen!=a){note("Connection changed. Preview again.");return;}
      String error=link.dial.check();
      if(error!=null){note(error);return;}
      link.dial.install(ready,-1,null,null,false,picture,null,0);progress(link,base);
     });
    }catch(RuntimeException e){a.ui.post(()->{
     if(!prompt.isShowing()||a.isDestroyed())return;
     prompt.dismiss();
     String reason=e instanceof IllegalArgumentException&&e.getMessage()!=null?e.getMessage():"Invalid face data";
     String message="Image validation failed • "+reason+". Nothing sent.";
     if(link!=null&&link==WatchLink.current&&link.gatt==original&&!link.dial.active())link.dial.record(message,-1);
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
  if(snapshot.motion){motionPicker(rows,upload,snapshot);return;}
  int rev=snapshot.revision;
  if(snapshot.photoReplacement()){
   int photo=snapshot.photoIndex();
   a.txt(rows,"Your watch already has a custom photo. Review the old face before replacing it.",15,a.paper);
   if(photo>=0&&snapshot.eligible(photo))stillReplacement(rows,upload,snapshot,photo);
  }else if(snapshot.room()){
   a.button(rows,"Install in free space",()->{
    if(ready(upload,snapshot,rev)&&a.foreground)upload.replace(snapshot,-1);
   });
  }else{
   a.txt(rows,"The watch is full. Only an inactive custom face or animation can be replaced here.",15,a.paper);
   for(int i=0;i<snapshot.installed;i++)if(snapshot.eligible(i)&&(snapshot.flags(i)&12)!=0)
    stillReplacement(rows,upload,snapshot,i);
  }
  a.button(rows,"Cancel transfer",()->{if(ready(upload,snapshot,rev))upload.stop("Cancelled • no changes made");});
 }
 void oldArt(LinearLayout rows,DialUpload u,DialFlow f,int key){
  int at=f.indexOf(key);if(at<0)return;
  Bitmap art=InstalledFaces.preview(u.link.syncPrefs,key,f.flags(at));
  if(art==null)return;
  ImageView image=new ImageView(a);image.setImageBitmap(art);
  image.setBackground(a.shape(Color.BLACK,100));image.setClipToOutline(true);
  image.setContentDescription("Last local preview");
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(a.dp(112),a.dp(112));
  lp.gravity=Gravity.CENTER_HORIZONTAL;rows.addView(image,lp);
  a.txt(rows,"Last preview saved on this phone",13,a.gray).setGravity(Gravity.CENTER);
 }
 void stillReplacement(LinearLayout rows,DialUpload u,DialFlow f,int i){
  int key=f.id(i),revision=f.revision;
  String name=FaceIndex.title(u.link.syncPrefs,key,f.flags(i));
  oldArt(rows,u,f,key);
  a.button(rows,"Replace "+name,()->{
   if(!ready(u,f,revision)||!a.foreground)return;
   new AlertDialog.Builder(a).setTitle("Replace "+name+"?")
    .setMessage("This permanently removes the selected watch face before sending the new photo. Aura cannot undo this if the transfer fails.")
    .setNegativeButton("Keep face",null).setPositiveButton("Delete & replace",(d,k)->{
     if(ready(u,f,revision)&&a.foreground)u.replace(f,i);
    }).show();
  });
 }
 boolean ready(DialUpload upload,DialFlow f,int revision){
  if(!upload.choosing(f)||f.revision!=revision)return false;
  if(WatchLink.current==upload.link&&WatchLink.screen==a)return true;
  upload.stop("Connection changed");return false;
 }
 void motionPicker(LinearLayout rows,DialUpload upload,DialFlow f){
  final int revision=f.revision,pin=f.motionPin;
  if(pin>0){
   if(f.motionSwitch()){
    a.txt(rows,"On the watch, hold the clock and switch to a different face. Keep this screen open.",16,a.paper);
    oldArt(rows,upload,f,pin);
    a.txt(rows,"Only the face you switch away from can be replaced.",15,a.accent);
    a.txt(rows,revision<22?"Checking every 3 seconds. Nothing is deleted until you confirm.":"Automatic checks paused. Check again after switching.",14,a.gray);
    Runnable check=new Runnable(){
     public void run(){
      if(!rows.isAttachedToWindow()||!ready(upload,f,revision))return;
      if(!a.foreground){a.ui.postDelayed(this,1000);return;}
      upload.refreshMotion(f,revision,pin);
     }
    };
    if(revision<22)a.ui.postDelayed(check,3000);
    a.button(rows,"Check watch now",check);
   }else{
    oldArt(rows,upload,f,pin);
    a.txt(rows,"The old face will be deleted first. If installation fails, the space can stay empty.",14,a.accent);
    slotAction(rows,upload,f,revision,f.indexOf(pin));
   }
  }else{
   int free=f.suggestedId();
   if(free>0){
    A9504.Timing mode=A9504.timing(f.file);
    a.txt(rows,(mode==A9504.Timing.COMPACT?"Compact copy · ":"")+mode.count+" frames · "+((f.file.length+1023)/1024)+" KiB",15,a.paper);
    boolean retry=free==f.declinedId;
    if(retry)a.txt(rows,"Your watch previously declined this free space. No face will be removed if you retry.",14,a.accent);
    if(!f.dynamicWarning().isEmpty())a.txt(rows,"An existing photo carries an animation flag. The watch may limit animations.",14,a.accent);
    a.button(rows,retry?"Retry in free space":"Install in free space",()->{
     if(ready(upload,f,revision)&&a.foreground)upload.addMotion(f,revision,free);
    });
    int photo=f.flaggedPhotoId();
    if(photo>0){
     a.txt(rows,"Optional replacement",15,a.paper);
     oldArt(rows,upload,f,photo);
     a.txt(rows,"Only if you can lose your custom photo. This would delete it before installing.",14,a.accent);
     a.button(rows,"Review photo replacement",()->{
      if(!ready(upload,f,revision)||!a.foreground||f.flaggedPhotoId()!=photo)return;
      AlertDialog confirm=new AlertDialog.Builder(a).setTitle("Replace custom photo?")
       .setMessage("This permanently deletes the custom photo first. Aura cannot restore it. The watch may still decline the animation.")
       .setNegativeButton("Keep photo",null)
       .setPositiveButton("Delete photo & install",(d,k)->{
        if(ready(upload,f,revision)&&a.foreground)upload.replaceFlaggedPhoto(f,revision,photo);
       }).show();
      confirm.getButton(AlertDialog.BUTTON_NEGATIVE).requestFocus();
     });
    }
   }else a.txt(rows,"No verified slot. Cancel and check your watch faces.",14,a.gray);
  }
  a.button(rows,"Cancel",()->{if(ready(upload,f,revision))upload.stop("Cancelled • no changes made");});
 }
 void slotAction(LinearLayout rows,DialUpload upload,DialFlow f,int revision,int index){
  if(!f.removableMotionTarget(index))return;
  int id=f.id(index);
  String kind=FaceIndex.title(upload.link.syncPrefs,id,f.flags(index));
  Button replace=a.button(rows,"Replace "+kind,()->{
   if(!ready(upload,f,revision))return;
   new AlertDialog.Builder(a).setTitle("Replace "+kind+"?")
    .setMessage("This permanently deletes the selected face before installing the animation. If the upload fails, there is no backup.")
    .setNegativeButton("Keep face",null)
    .setPositiveButton("Delete & install",(d,k)->{
     if(ready(upload,f,revision)&&a.foreground)upload.replaceMotion(f,revision,id);
    }).show();
  });
  if(f.motionPin==id){
   replace.setBackground(a.shape(a.accent,26));replace.setTextColor(Violet.INK);
  }
 }
 void saveForFastrack(Bitmap base){
  output=base;launch(create("image/png","Aura-Fastrack-466.png"),PNG);
 }
 void progress(WatchLink link){progress(link,null);}
 void progress(WatchLink link,Bitmap art){
  progress(link,art,null);
 }
 void progress(WatchLink link,Bitmap art,Runnable compact){
  final int request=link.dial.request;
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
    if(link.dial.request!=request){p.dismiss();return;}
    boolean live=link.dial.active();
    p.getButton(AlertDialog.BUTTON_POSITIVE).setVisibility(live?View.GONE:View.VISIBLE);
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
     if(link.dial.automatic&&a.foreground&&ready(link.dial,current,current.revision)
        &&link.dial.addIfFree(current,request)){
      a.ui.postDelayed(this,100);return;
     }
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
    int technical=status.indexOf("\nMotion · ");
    if(technical<0)technical=status.indexOf("\nAnimation • ");
    if(technical>0&&status.contains("\nAfter • "))technical=Math.min(technical,status.indexOf("\nAfter • "));
    if(!live&&(technical>0||link.dial.verifiedInstall)){
     if(technical>0)status=status.substring(0,technical);
     a.txt(a.disclosure(panel,"Transfer details"),link.dial.status,13,a.gray);
    }
    if(!live&&link.dial.verifiedInstall){
     status="Your watch lists the new face. Check the artwork on your wrist. Manage it in My Watch faces.";
    }else if(!live&&link.dial.canReview(request)&&status.contains("code 6")){
     boolean removed=link.dial.status.contains("Removal confirmed");
     status="The watch declined the animation before receiving data (code 6). "+
      (removed?"The old face was removed. Do not delete another face.":"No face was removed.")+
      (status.contains("animation flag")?" A photo may already use the animation allowance.":" Free space alone does not guarantee acceptance.");
    }
    if(!live&&art==null&&(link.dial.status.contains("Animation •")||link.dial.status.contains("Motion · ")||link.dial.status.contains("Read only •"))){
     String details=link.dial.status;
     boolean listing=details.contains("Read only •");
     if(!listing&&compact!=null&&link.dial.canReview(request)){
      boolean smaller=!details.contains("\nCompact · ");
      a.txt(rows,smaller?"Send a smaller copy with 10 frames after two checks. Your saved speed stays the same.":"Retry only after two fresh checks. No face will be deleted.",14,a.gray);
      a.button(rows,smaller?"Try Compact in free space":"Retry in free space",()->{
       if(!p.isShowing()||!a.foreground)return;
       p.dismiss();compact.run();
      });
     }
     if(!listing)a.button(rows,"Check watch faces · read only",()->{p.dismiss();inspect();});
     a.button(rows,listing?"Copy face list":"Copy transfer report",()->{
      a.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Aura Wear",details));
      note("Report copied");
     });
    }
    info.setText(status+(live&&selection==null?"\n\nKeep the watch close and leave Bluetooth on.":""));
    if(live)a.ui.postDelayed(this,350);
    else p.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
   }
  }.run();
 }
 void save(){prefs.edit().putInt("style",style).putInt("color",color).putInt("font",font).apply();if(view!=null)view.invalidate();}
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
    Signature art=new Signature(id);
    if(art.frames!=null){
     String key="face."+id+".";
     art.frames.crop=MotionTheme.valid(prefs.getInt(key+"crop",0),MotionTheme.CROPS);
     art.frames.load(a.getAssets(),1,()->false);
    }
    LoopVideo.encode(art,file,hands,n->a.ui.post(()->{if(wait.isShowing())wait.setMessage("Rendering background  ·  "+n+"%");}));
    try(java.io.OutputStream out=a.getContentResolver().openOutputStream(dest,"wt")){
     if(out==null)throw new java.io.IOException();java.nio.file.Files.copy(file.toPath(),out);
    }
    note(hands?"Analog video saved":"Animated background saved");
   }catch(Exception|OutOfMemoryError ex){note("Video export failed. Check storage or try another folder.");}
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
     a.ui.post(()->{if(!a.isDestroyed()&&view!=null){photo=chosen;if(view!=null)view.invalidate();note("Background ready • check the preview");}});
    }catch(Exception e){note("No supported background. Choose a PNG or JPG instead.");}
   },"Aura-background").start();return;
  }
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
     a.ui.post(()->{if(!a.isDestroyed()&&view!=null){photo=chosen;if(view!=null)view.invalidate();}});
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
  protected void onDraw(Canvas c){paint(c,getWidth(),getHeight());if(isShown()&&hasWindowFocus()){if(analog&&a.motion())postInvalidateOnAnimation();else postInvalidateDelayed(1000);}}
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
   p.setColor(tone);p.setTextSize(20);String label=prefs.getString("label","");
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
   MIN=DateTimeFormatter.ofPattern("mm",Locale.US);
 private LocalDateTime displayedMinute;
 private boolean display24;
 private String hour,minute,clockText;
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
  p.setTextSize(17);c.drawText(prefs.getString("label",""),0,-82,p);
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
