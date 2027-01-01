package in.aurawear.lab;
import android.app.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.content.*;
import java.util.*;

/** On-device collections. Only raster artwork ever enters the dial renderer. */
final class FaceStore {
 static final String[] names={"Afterglow","Orbit","Silk","Highlands","Solstice","Halo"};
 static final int[][] palettes={
  {0xff191437,0xff9f58da,0xffffac89},{0xff091640,0xff3076c7,0xff81f8ff},
  {0xff041c21,0xff0b967e,0xffd0ffb4},{0xff1b2446,0xff516eaa,0xfffea9b9},
  {0xff321334,0xffd53964,0xffffd578},{0xff191229,0xff5953cc,0xffefbaff}};
 private static final java.util.concurrent.ExecutorService DECODER=java.util.concurrent.Executors.newFixedThreadPool(2);
 final Main a;
 final DialStudio studio;
 final SharedPreferences prefs;
 boolean digital=true;TextView dig;
 final Set<String> saved;
 int page;
 boolean library;
 LinearLayout grid;
 Dialog dialog;
 Button previous,next;

 FaceStore(Main host){
  a=host;studio=a.studio;prefs=a.getSharedPreferences("faces",0);
  for(String key:prefs.getString("recent","").split(","))if(known(key)&&!recent.contains(key)&&recent.size()<8)recent.add(key);
  saved=new HashSet<>(prefs.getStringSet("saved",Collections.emptySet()));saved.removeIf(k->!known(k));
 }
 static boolean known(String key){
  if(key==null||key.isEmpty())return false;
  try{
   if(key.startsWith("live")){int index=Integer.parseInt(key.substring(4));return index>=0&&index<Signature.names.length&&key.equals("live"+index);}
   long id=Long.parseLong(key);return id>=0&&(id&15)<names.length;
  }catch(NumberFormatException ignored){return false;}
 }
 String query="";
 TextView explore,mine;
 ArrayList<String> recent=new ArrayList<>();
 TextView[] tabs=new TextView[3];
 View[] bars=new View[3];
 LinearLayout catalogue,kinds,collections,controls,changing;
 InstalledFaces installed;
 TextView onWatch,bookmarks,changeTitle;
 ScrollView results;
 DialFlow replacing;
 int replaceKey;
 ScrollView custom;
 boolean scrolling;
 final Runnable resumeTiles=()->{scrolling=false;invalidateTiles();};
 void invalidateTiles(){
  for(int i=0;i<grid.getChildCount();i++){
   View v=grid.getChildAt(i);
   if(!(v instanceof LinearLayout))continue;
   LinearLayout r=(LinearLayout)v;
   for(int j=0;j<r.getChildCount();j++)if(r.getChildAt(j) instanceof LinearLayout){
    View live=((LinearLayout)r.getChildAt(j)).getChildAt(0);
    if(live instanceof Live)live.invalidate();
   }
  }
 }
 void open(){
  PhotoFaces ui=a.photos;
  LinearLayout root=ui.column();root.setBackgroundColor(PhotoUi.BG);
  ui.header(root,"Watch faces",()->dialog.dismiss());
  LinearLayout nav=ui.row();root.addView(nav,-1,-2);
  String[] labels={"Explore","My Watch faces","Custom"};
  for(int i=0;i<3;i++){
   final int k=i;
   LinearLayout tab=ui.column();nav.addView(tab,new LinearLayout.LayoutParams(0,-2,i==1?1.4f:1f));
   tabs[i]=ui.text(labels[i],14,a.gray);tab.addView(tabs[i],-1,a.dp(45));
   bars[i]=new View(a);tab.addView(bars[i],-1,a.dp(2));
   ui.action(tabs[i],()->select(k));
  }
  changing=ui.row();root.addView(changing,-1,-2);changing.setPadding(a.dp(16),0,a.dp(8),0);
  changing.setBackgroundColor(Violet.RAISED);changeTitle=ui.text("",14,a.paper);changing.addView(changeTitle,ui.weight());
  TextView cancel=ui.text("Cancel",15,a.accent);changing.addView(cancel,a.dp(74),a.dp(48));ui.action(cancel,()->select(1));
  catalogue=ui.column();catalogue.setPadding(a.dp(16),a.dp(10),a.dp(16),a.dp(12));
  root.addView(catalogue,ui.fill());
  custom=ui.customPage(()->dialog.isShowing());root.addView(custom,ui.fill());
  kinds=ui.row();catalogue.addView(kinds,-1,-2);
  for(String t:new String[]{"Crown","Digital"}){
   TextView label=ui.text(t,15,a.paper);
   kinds.addView(label,new LinearLayout.LayoutParams(0,a.dp(44),1));
   if(t.equals("Crown"))explore=label;else dig=label;
   ui.action(label,()->{digital=label==dig;page=0;searchReset();});
  }
  mine=tabs[1];
  installed=new InstalledFaces(this);
  collections=ui.row();catalogue.addView(collections,-1,-2);
  onWatch=ui.text("On watch",15,a.paper);bookmarks=ui.text("Saved & recent",15,a.paper);
  for(TextView label:new TextView[]{onWatch,bookmarks}){
   collections.addView(label,new LinearLayout.LayoutParams(0,a.dp(46),1));
   ui.action(label,()->collection(label==onWatch));
  }
  catalogue.addView(installed.page,ui.fill());
  search=new EditText(a);search.setSingleLine();search.setHint("Search by name or colour");search.setTextSize(15);
  search.setBackground(a.shape(Violet.SURFACE,16));search.setPadding(a.dp(15),0,a.dp(10),0);catalogue.addView(search,-1,a.dp(48));
  search.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence t,int s,int c,int n){}
   public void onTextChanged(CharSequence t,int s,int b,int c){page=0;query=t.toString().toLowerCase(Locale.ROOT).trim();refresh();}
   public void afterTextChanged(android.text.Editable e){}
  });
  ScrollView scroll=results=new ScrollView(a);
  grid=new LinearLayout(a);grid.setOrientation(1);scroll.addView(grid);
  scroll.setOnScrollChangeListener((view,x,y,ox,oy)->{
   // Keep the last rendered tile while scrolling. Do not start a decode
   // for every card that briefly crosses the viewport during a fling.
   scrolling=true;
   scroll.removeCallbacks(resumeTiles);scroll.postDelayed(resumeTiles,90);
  });
  catalogue.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  controls=a.horizontal(catalogue);
  previous=a.button(controls,"Previous",()->{if(page>0){page--;refresh();}});
  next=a.button(controls,"Next",()->{page++;refresh();});a.split(controls);
  select(0);dialog=ui.page(root,PhotoUi.BG);
  dialog.setOnDismissListener(x->{scroll.removeCallbacks(resumeTiles);scrolling=false;installed.hide();clearChange();ui.leaveStore(custom);});
 }
 void clearChange(){
  replacing=null;replaceKey=0;changing.setVisibility(View.GONE);a.photos.replacing=null;a.photos.replaceKey=0;
  a.photos.endSelection=null;
 }
 void changeFace(DialFlow seen,int key,boolean photo){
  select(photo?2:0);
  changing.setVisibility(View.VISIBLE);
  changeTitle.setText(photo?"Choose a replacement photo":"Choose a replacement animation");
  if(photo){a.photos.replacing=seen;a.photos.replaceKey=key;a.photos.endSelection=this::clearChange;}
  else{replacing=seen;replaceKey=key;}
 }
 void collection(boolean live){
  for(TextView label:new TextView[]{onWatch,bookmarks}){
   boolean selected=live==(label==onWatch);
   label.setSelected(selected);label.setTextColor(selected?Violet.BRIGHT:a.gray);
   label.setBackground(selected?a.shape(Violet.RAISED,22):null);
  }
  search.setVisibility(live?View.GONE:View.VISIBLE);results.setVisibility(live?View.GONE:View.VISIBLE);
  controls.setVisibility(live?View.GONE:View.VISIBLE);
  if(live){search.clearFocus();grid.removeAllViews();installed.show();}
  else{installed.hide();page=0;searchReset();}
 }
 void select(int chosen){
  clearChange();installed.hide();
  for(int i=0;i<3;i++){
   tabs[i].setSelected(i==chosen);tabs[i].setTextColor(i==chosen?PhotoUi.WHITE:PhotoUi.MUTED);
   bars[i].setBackgroundColor(i==chosen?PhotoUi.ACCENT:PhotoUi.LINE);
  }
  custom.setVisibility(chosen==2?View.VISIBLE:View.GONE);
  catalogue.setVisibility(chosen==2?View.GONE:View.VISIBLE);
  kinds.setVisibility(chosen==0?View.VISIBLE:View.GONE);
  if(chosen==2){search.clearFocus();grid.removeAllViews();return;}
  library=chosen==1;collections.setVisibility(library?View.VISIBLE:View.GONE);
  collection(library);
 }
 EditText search;
 void searchReset(){if(search.length()==0)refresh();else search.setText("");}
 void refresh(){
  if(library&&installed.visible)return;
  for(TextView tab:new TextView[]{explore,dig}){
   boolean chosen=tab==(library?mine:digital?dig:explore);
   tab.setTextColor(chosen?Violet.BRIGHT:a.gray);tab.setSelected(chosen);
   tab.setBackground(chosen?a.shape(Violet.RAISED,24):null);
  }
  grid.removeAllViews();
  ArrayList<String> keys=new ArrayList<>();
  if(library){
   keys.addAll(saved);for(String key:recent)if(!keys.contains(key))keys.add(key);
   keys.removeIf(k->!matches(k));
  }else{
   for(int i:MotionTheme.GALLERY)if(digital==(i>=50)&&matches("live"+i))keys.add("live"+i);
  }
  int pages=Math.max(1,(keys.size()+5)/6);page=Math.min(page,pages-1);
  ((View)previous.getParent()).setVisibility(pages<2?View.GONE:View.VISIBLE);
  previous.setEnabled(page>0);next.setEnabled(page+1<pages);
  int first=page*6;
  group((library?"Saved & recent":digital?"Digital":"Crown")+"  ·  "+keys.size()+(pages==1?"":"      "+(page+1)+" / "+pages),keys.subList(first,Math.min(first+6,keys.size())));
  grid.post(()->((ScrollView)grid.getParent()).scrollTo(0,0));
 }
 boolean matches(String key){
  if(key.startsWith("live")){
   int i=Integer.parseInt(key.substring(4));
   String tags=i==Ember.NIGHT?" black white blink eyes":i==Ember.BLAZE?" fire flame blink eyes aag":i==Ember.FIRE?" fire flames aag":"";
   if(i>=MotionTheme.FIRST)tags=" "+MotionTheme.get(i).tags;
   return (Signature.names[i]+" "+Signature.hues[Signature.hue(i)]+tags).toLowerCase(Locale.ROOT).contains(query);
  }
  return names[(int)(Long.parseLong(key)&15)].toLowerCase(Locale.ROOT).contains(query);
 }
 void group(String label,List<String> items){
  TextView h=a.txt(grid,label,15,a.gray);h.setPadding(0,a.dp(16),0,a.dp(8));

  LinearLayout row=null;int count=0;
  for(String key:items){
   boolean live=key.startsWith("live");
   long id=Long.parseLong(live?key.substring(4):key);int type=(int)(id&15);
   String caption=live?Signature.names[(int)id]:names[type];
   if(count++%2==0)row=a.horizontal(grid);
   LinearLayout item=new LinearLayout(a);item.setOrientation(1);item.setGravity(Gravity.CENTER);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(6,6,6,10);row.addView(item,lp);
   item.setBackground(a.panel(Violet.SURFACE,0xff120e1c,Violet.LINE,24));item.setPadding(a.dp(7),a.dp(10),a.dp(7),0);
   if(live)item.addView(new Live((int)id,false),-1,a.dp(132));
   else{ImageView sample=new ImageView(a);sample.setImageBitmap(draw(id,260,true));item.addView(sample,-1,a.dp(122));}
   LinearLayout line=a.horizontal(item);
   TextView name=a.txt(line,caption,14,a.paper);name.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
   TextView star=a.txt(line,saved.contains(key)?"★":"☆",22,a.accent);star.setGravity(Gravity.CENTER);
   star.setLayoutParams(new LinearLayout.LayoutParams(a.dp(44),a.dp(48)));star.setContentDescription("Bookmark "+caption);
   star.setOnClickListener(v->{if(!saved.add(key))saved.remove(key);prefs.edit().putStringSet("saved",new HashSet<>(saved)).apply();
    if(library)refresh();else star.setText(saved.contains(key)?"★":"☆");});
   item.setOnClickListener(v->{if(live)showLive((int)id);else choose(id);});
   name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);
   name.setOnClickListener(v->item.performClick());
  }
  if(count==0)a.txt(grid,query.isEmpty()?"No designs here yet.":"No matches for this search.",14,a.gray);
 }
 final class Live extends View {
  final Signature face;final Calendar clock=Calendar.getInstance();
  final boolean big,format24;final Rect visible=new Rect();
  final DialStudio digital;boolean four;
  Live(int id,boolean large){
   super(a);face=new Signature(id);big=large;
   four=id<50;digital=new DialStudio(a);
   digital.preset(face);format24=android.text.format.DateFormat.is24HourFormat(a);
   setContentDescription(Signature.names[id]+" live "+(id<50?"Crown":"Digital"));
  }
  volatile int loadId;
  boolean loading,failed,stepped;
  ThumbLoop thumbnails;
  int options(){
   int key=(digital.layoutIndex*11+digital.clockTone)*2+(digital.ticks?1:0);
   key=key*2+(face.lighting?1:0);
   return face.frames==null?key:key*16+face.frames.crop*4+face.frames.size;
  }
  void prepare(boolean animate){
   if(loading||failed||!isAttachedToWindow()||!isShown()||!getLocalVisibleRect(visible))return;
   loading=true;
   int job=++loadId;
   int layout=digital.layoutIndex,tint=digital.inks[digital.clockTone];
   boolean marks=digital.ticks,glow=face.lighting;
   int crop=face.frames==null?0:face.frames.crop,size=face.frames==null?0:face.frames.size;
   DECODER.execute(()->{
    if(job!=loadId)return;
    ThumbLoop result=null;
    try{
     if(big){
      face.frames.load(a.getAssets(),1,()->job!=loadId);
      if(job==loadId)face.frames.preparePreview();
     }
     else result=ThumbLoop.build(face.id,layout,tint,marks,glow,crop,size,animate,a.getAssets()::open,()->job!=loadId);
    }catch(java.io.IOException|OutOfMemoryError error){
     android.util.Log.w("AuraFaces","Unable to prepare "+Signature.names[face.id]);
    }
    ThumbLoop ready=result;
    a.ui.post(()->{
     if(job!=loadId)return;
     thumbnails=ready;loading=false;failed=big?!face.frames.ready():ready==null;invalidate();
    });
   });
  }
  void stop(){
   loadId++;loading=failed=false;thumbnails=null;
   if(face.frames!=null)face.frames.clear();
  }
  protected void onDetachedFromWindow(){stop();super.onDetachedFromWindow();}
  protected void onDraw(Canvas c){
   if(!isShown()||!getLocalVisibleRect(visible))return;
   boolean animate=a.motion();
   if(!big&&thumbnails!=null&&animate!=(thumbnails.count()>1))stop();
   if(big?face.frames!=null&&!face.frames.ready():thumbnails==null){
    if(hasWindowFocus()&&(big||!scrolling))prepare(animate);
    face.pen(0xff1f192e,0);c.drawCircle(getWidth()*.5f,getHeight()*.5f,Math.min(getWidth(),getHeight())*.49f,face.p);
    face.text(c,failed?"Unavailable":"…",getWidth()*.5f,getHeight()*.52f,a.dp(14),a.gray);return;
   }
   long ms=System.currentTimeMillis(),frame=getDrawingTime();
   boolean classic=face.id<50&&!four,simulate=stepped&&!classic;
   if(big&&classic)clock.setTimeInMillis(animate?ms:ms/1000*1000);
   else if(clock.getTimeInMillis()/60000!=ms/60000)clock.setTimeInMillis(ms);
   float phase=animate?MotionTheme.phase(frame,digital.timing,simulate):0;
   int w=getWidth(),h=getHeight();
   if(!big){
    thumbnails.draw(c,w,h,phase);
    face.clockLight.time(face,c,w,h,digital.layoutIndex,digital.inks[digital.clockTone],clock,format24,phase,animate);
   }else if(classic)face.draw(c,w,h,phase,clock,format24);
   else digital.liveDigital(c,w,h,phase,clock,format24,animate&&!simulate);
   if(!hasWindowFocus()||!big&&scrolling)return;
   if(!animate)postInvalidateDelayed(classic?1000-ms%1000:60000-ms%60000);
   else if(simulate)postInvalidateDelayed(digital.timing.period-frame%digital.timing.period);
   else if(big)postInvalidateOnAnimation();
   else postInvalidateDelayed(32);
  }
  public void onVisibilityAggregated(boolean visible){super.onVisibilityAggregated(visible);if(visible)invalidate();else stop();}
  public void onWindowFocusChanged(boolean focus){
   super.onWindowFocusChanged(focus);
   if(focus){
    if(!big){int before=options();digital.preset(face);if(options()!=before)stop();}
    invalidate();
   }else if(loading)stop();
  }
 }
 void showLive(int id){
  String key="live"+id;
  recent.remove(key);recent.add(0,key);if(recent.size()>8)recent.remove(recent.size()-1);
  prefs.edit().putString("recent",android.text.TextUtils.join(",",recent)).apply();
  boolean crown=id<50;
  LinearLayout body=new LinearLayout(a);body.setOrientation(1);int pad=a.dp(18);body.setPadding(pad,a.dp(4),pad,0);
  Live face=new Live(id,true);
  face.digital.replacing=replacing;face.digital.replaceKey=replaceKey;
  face.setContentDescription(crown?"Four live pointers":"Live digital time");
  body.addView(face,-1,a.dp(Math.min(268,a.getResources().getConfiguration().screenHeightDp/3)));
  TextView mode=a.txt(body,"",15,a.accent);
  mode.setGravity(Gravity.CENTER);
  Runnable caption=()->mode.setText(crown?(face.four?"Four dials   ·   Built in":"Classic hands   ·   Phone preview"):
    "Digital   ·   "+(face.digital.timing==A9504.Timing.COMPACT?"Compact · ":"")+face.digital.timing.count+" animated frames");
  caption.run();
  if(crown){
   String guide="Top pair for hours, bottom pair for minutes. Count clockwise from 0 at the top. No file needed.";
   TextView help=a.txt(body,guide,14,a.gray);help.setGravity(Gravity.CENTER);
   Button install=a.button(body,"Install animation",()->{
    if(face.four)a.motionInstall.open(face.digital,true);
    else a.classic.open(face.digital);
   });
   install.setTextColor(Violet.INK);install.setBackground(a.shape(a.accent,26));
   Button action=a.button(body,"Preview classic hands",()->{});
   action.setOnClickListener(v->{
    face.four=!face.four;
    boolean saved=!face.four&&a.classic.saved();
    face.setContentDescription(face.four?"Four live pointers":"Live analog hands");
    caption.run();face.invalidate();
    install.setVisibility(face.four||saved?View.VISIBLE:View.GONE);
    install.setText(face.four?"Install animation":"Install saved hands");
    if(saved)mode.setText("Classic hands   ·   Saved layout");
    help.setText(face.four?guide:saved?"Uses the hands confirmed on this watch. They may differ from this preview.":
      "Classic hands need native watch support. Switch back to install Four dials without a file.");
    action.setText(face.four?"Preview classic hands":"Back to Four dials");
   });
   playback(a.disclosure(body,"Playback"),face,caption);
   if(a.classic.saved())a.button(body,"Forget saved layout",a.classic::forget);
  }else{
   LinearLayout options=a.disclosure(body,face.face.frames==null?"Clock & markers":"Edit face");
   controls(options,face,id,caption);
   Button install=a.button(body,"Install animation",()->a.motionInstall.open(face.digital,false));
   install.setTextColor(Violet.INK);install.setBackground(a.shape(a.accent,26));
  }
  ScrollView scroll=new ScrollView(a);scroll.addView(body);
  new AlertDialog.Builder(a).setTitle(Signature.names[id]).setView(scroll).setPositiveButton("Done",null)
   .setOnDismissListener(d->{
    if(dialog==null||!dialog.isShowing())return;
    if(replacing!=null&&face.digital.replacing==replacing&&
       (WatchLink.current==null||WatchLink.current.dial.lastRead!=replacing))select(1);
    else if(library)refresh();
   }).show();
 }
 void playback(LinearLayout options,Live face,Runnable caption){
   DialStudio model=face.digital;
   model.option(options,"Playback speed",DialStudio.SPEEDS,model.timing.ordinal(),n->{
    model.timing(n);caption.run();face.invalidate();
   });
   Switch simulate=a.toggle();simulate.setText("Preview watch timing");simulate.setChecked(face.stepped);
   simulate.setOnCheckedChangeListener((v,on)->{face.stepped=on;face.invalidate();});
   options.addView(simulate,-1,a.dp(48));
   Switch light=a.toggle();light.setText("Clock light");light.setChecked(face.face.lighting);
   light.setOnCheckedChangeListener((v,on)->{
    face.face.lighting=on;
    model.prefs.edit().putBoolean("face."+face.face.id+".light",on).apply();
    face.invalidate();
   });
   options.addView(light,-1,a.dp(48));
   a.txt(options,"Fluid requests 20 frames at 80 ms. Compact sends a smaller animation with less detail at the Original pace. The preview simulates timing only. On the watch, light moves behind a fixed clock colour.",13,a.gray);
 }
 void controls(LinearLayout options,Live face,int id){controls(options,face,id,()->{});}
 void controls(LinearLayout options,Live face,int id,Runnable caption){
   DialStudio design=face.digital;
   String configKey="face."+id+".";
   MotionFrames art=face.face.frames;
   if(art!=null){
    design.option(options,"Framing",MotionTheme.CROPS,art.crop,n->{
     art.crop=n;design.prefs.edit().putInt(configKey+"crop",n).apply();face.invalidate();
    });
    design.option(options,"Clock size",MotionTheme.SIZES,art.size,n->{
     art.size=n;design.prefs.edit().putInt(configKey+"size",n).apply();face.invalidate();
    });
   }
   design.option(options,"Position",face.face.horizontalOnly()?Arrays.copyOf(DialStudio.layouts,6):DialStudio.layouts,design.layoutIndex,n->{
    design.layoutIndex=n;design.prefs.edit().putInt(configKey+"layout",n).apply();face.invalidate();
   });
   a.txt(options,"Clock colour",15,a.gray);
   design.swatches(options,design.inks,design.clockTone,n->{
    design.clockTone=n;design.prefs.edit().putInt(configKey+"ink",n).apply();face.invalidate();
   });
   Switch marks=a.toggle();marks.setText("Minute markers");marks.setChecked(design.ticks);
   marks.setOnCheckedChangeListener((v,on)->{design.ticks=on;design.prefs.edit().putBoolean(configKey+"ticks",on).apply();face.invalidate();});
   options.addView(marks,-1,a.dp(48));
   playback(options,face,caption);
   a.button(options,"Restore matched settings",()->{
    SharedPreferences.Editor edit=design.prefs.edit();
    for(String field:new String[]{"layout","size","ink","crop","ticks","original","profile","light"})edit.remove(configKey+field);
    edit.apply();face.stepped=false;design.preset(face.face);face.invalidate();
    caption.run();options.removeAllViews();controls(options,face,id,caption);
   });
 }
 void choose(long id){
  String key=""+id,name=names[(int)(id&15)];
  ImageView sample=new ImageView(a);sample.setImageBitmap(draw(id,466,true));sample.setAdjustViewBounds(true);sample.setMaxHeight(a.dp(248));
  new AlertDialog.Builder(a).setTitle(name+"  ·  "+Long.toHexString(id>>>32).toUpperCase(Locale.ROOT))
   .setView(sample).setPositiveButton("Use in Studio",(d,i)->{
    recent.remove(key);recent.add(0,key);if(recent.size()>8)recent.remove(recent.size()-1);
    prefs.edit().putString("recent",android.text.TextUtils.join(",",recent)).apply();
    dialog.dismiss();studio.photo=draw(id,932,false);studio.style=0;studio.color=(int)((id>>>8)%5);studio.open();studio.save();
   }).setNeutralButton("Save PNG",(d,i)->{
    studio.output=draw(id,1080,false);studio.launch(studio.create("image/png","Aura-"+name+"-"+Long.toHexString(id)+".png"),DialStudio.PNG);
   }).setNegativeButton(saved.contains(key)?"Remove":"Save",(d,i)->{
    if(!saved.add(key))saved.remove(key);
    prefs.edit().putStringSet("saved",new HashSet<>(saved)).apply();
    if(library&&page>0&&page*6>=saved.size())page--;
    refresh();
   }).show();
 }
 static Bitmap draw(long id,int size,boolean sample){
  Random rng=new Random(id);
  int theme=(int)(id&15);
  int[] col=palettes[(int)((id>>>9)%palettes.length)];
  int dark=col[0],mid=col[1],light=col[2];
  Bitmap image=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(image);c.scale(size/500f,size/500f);
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  if(sample){Path mask=new Path();mask.addCircle(250,250,246,Path.Direction.CW);c.clipPath(mask);}
  float x=130+rng.nextInt(240),y=100+rng.nextInt(150);
  p.setShader(new RadialGradient(x,y,390,new int[]{light,mid,dark},null,Shader.TileMode.CLAMP));
  c.drawPaint(p);p.setShader(null);
  if(theme==0||theme==3){
   p.setColor(0xfffff4ce);c.drawCircle(x,y,32+rng.nextInt(44),p);
   for(int j=0;j<6;j++){
    Path path=new Path();path.moveTo(0,510);double phase=rng.nextDouble()*6;
    for(int k=0;k<=504;k+=4)path.lineTo(k,(float)(230+j*45+40*Math.sin(k*.015+phase)+18*Math.sin(k*.032+phase)+(theme==3?rng.nextInt(16):0)));
    path.lineTo(510,510);path.close();p.setColor(Color.argb(80+j*32,Color.red(dark),Color.green(dark),Color.blue(dark)));c.drawPath(path,p);
   }
  }else if(theme==2){
   c.drawColor(0x55000000);p.setStrokeWidth(2);p.setStyle(Paint.Style.STROKE);
   float f=.006f+.014f*rng.nextFloat();
   for(int j=-15;j<72;j++){
    Path wave=new Path();p.setColor((j%7==0?light:0x80ffffff));
    for(int k=0;k<=500;k+=5){float h=(float)(j*9+65*Math.sin(k*f+j*.075)+45*Math.sin(k*.011));if(k==0)wave.moveTo(k,h);else wave.lineTo(k,h);}
    c.drawPath(wave,p);
   }
  }else{
   c.drawColor(0x66000000);
   for(int j=0;j<160;j++){p.setColor(0xbbffffff);c.drawCircle(rng.nextInt(500),rng.nextInt(500),rng.nextFloat()*2,p);}
   c.save();c.rotate(rng.nextInt(80)-40,250,250);p.setStyle(Paint.Style.STROKE);
   for(int j=0;j<14;j++){p.setColor(j%4==0?light:0x77ffffff);p.setStrokeWidth(j%4==0?3:1);float r=80+j*15;
    if(theme==1)c.drawOval(250-r,250-r*.46f,250+r,250+r*.46f,p);else c.drawCircle(250,250,r,p);}
   p.setStyle(Paint.Style.FILL);p.setColor(dark);c.drawCircle(250,250,theme==5?147:102,p);
   if(theme==4){p.setColor(light);c.drawCircle(200,150,48,p);}
   c.restore();
  }
  if(sample){
   c.drawColor(0x70000000);p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
   p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(90);c.drawText("10:08",250,281,p);
   p.setTextSize(21);c.drawText("A U R A",250,151,p);
  }
  return image;
 }
}
