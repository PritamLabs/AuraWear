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
 final Main a;
 final DialStudio studio;
 final SharedPreferences prefs;
 final Random random=new Random();
 final ArrayList<Long> ids=new ArrayList<>();
 final Set<String> saved;
 int page;
 boolean library;
 LinearLayout grid;
 AlertDialog dialog;
 Button previous,next,filter;
 TextView title;
 FaceStore(Main host){
  a=host;studio=a.studio;prefs=a.getSharedPreferences("faces",0);
  saved=new HashSet<>(prefs.getStringSet("saved",Collections.emptySet()));
 }
 String query="";
 TextView explore,mine;
 ArrayList<String> recent=new ArrayList<>();
 void open(){
  for(String key:prefs.getString("recent","").split(","))if(!key.isEmpty())recent.add(key);
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);root.setBackgroundColor(a.ink);
  root.setPadding(a.dp(16),a.dp(14),a.dp(16),a.dp(14));
  LinearLayout heading=a.horizontal(root);
  title=a.txt(heading,"Watch faces",24,a.paper);title.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
  TextView done=a.txt(heading,"Done",16,a.accent);done.setOnClickListener(v->dialog.dismiss());done.setMinHeight(a.dp(44));done.setGravity(Gravity.CENTER);
  Signature.add(a,root);
  LinearLayout tabs=a.horizontal(root);
  for(String t:new String[]{"Explore","My faces","Custom"}){
   TextView label=a.txt(tabs,t,15,a.paper);label.setGravity(Gravity.CENTER);
   label.setLayoutParams(new LinearLayout.LayoutParams(0,a.dp(46),1));
   if(t.equals("Explore"))explore=label;else if(t.equals("My faces"))mine=label;
   label.setOnClickListener(v->{
    if(t.equals("Custom")){dialog.dismiss();studio.open();return;}
    library=v==mine;page=0;refresh();
   });
  }
  EditText search=new EditText(a);search.setSingleLine();search.setHint("Search by name or colour");search.setTextSize(15);
  search.setBackground(a.shape(0xff202022,16));search.setPadding(a.dp(15),0,a.dp(10),0);root.addView(search,-1,a.dp(48));
  search.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence t,int s,int c,int n){}
   public void onTextChanged(CharSequence t,int s,int b,int c){query=t.toString().toLowerCase(Locale.ROOT).trim();refresh();}
   public void afterTextChanged(android.text.Editable e){}
  });
  ScrollView scroll=new ScrollView(a);
  grid=new LinearLayout(a);grid.setOrientation(1);scroll.addView(grid);
  root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout controls=a.horizontal(root);
  previous=a.button(controls,"Previous",()->{if(page>0){page--;refresh();}});
  next=a.button(controls,"New set",()->{page++;refresh();});a.split(controls);
  dialog=new AlertDialog.Builder(a).setView(root).create();dialog.setOnShowListener(d->{
   dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(a.ink));
   dialog.getWindow().setLayout(-1,-1);
  });dialog.show();refresh();
 }
 void refresh(){
  mine.setTextColor(library?a.accent:a.gray);explore.setTextColor(library?a.gray:a.accent);
  previous.setVisibility(library?View.GONE:View.VISIBLE);next.setVisibility(library?View.GONE:View.VISIBLE);previous.setEnabled(page>0);
  grid.removeAllViews();
  if(library){
   group("Saved",new ArrayList<>(saved));group("Recently used",recent);
  }else{
   ArrayList<String> keys=new ArrayList<>();
   for(int i=0;i<6;i++){
    int at=page*6+i;
    if(ids.size()<=at)ids.add((random.nextLong()&0x0ffffffffffffff0L)+i);
    keys.add(""+ids.get(at));
   }
   group("Featured  /  "+(page+1),keys);
  }
  grid.post(()->((ScrollView)grid.getParent()).scrollTo(0,0));
 }
 void group(String label,List<String> items){
  TextView h=a.txt(grid,label,18,a.paper);h.setPadding(0,a.dp(16),0,a.dp(8));
  String[] hues={"orange violet peach sunset","blue cyan","green mint","blue pink mountain","red orange","purple violet"};
  LinearLayout row=null;int count=0;
  for(String key:items){
   long id=Long.parseLong(key);int type=(int)(id&15);
   if(!(names[type].toLowerCase(Locale.ROOT)+" "+hues[type]).contains(query))continue;
   if(count++%2==0)row=a.horizontal(grid);
   LinearLayout item=new LinearLayout(a);item.setOrientation(1);item.setGravity(Gravity.CENTER);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(6,6,6,10);row.addView(item,lp);
   item.setBackground(a.panel(0xff1d1d21,0xff0f0f11,0x22ffffff,22));item.setPadding(a.dp(7),a.dp(10),a.dp(7),0);
   ImageView sample=new ImageView(a);sample.setImageBitmap(draw(id,260,true));item.addView(sample,-1,a.dp(122));
   LinearLayout line=a.horizontal(item);
   TextView name=a.txt(line,names[type],14,a.paper);name.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
   TextView star=a.txt(line,saved.contains(key)?"★":"☆",22,a.accent);star.setGravity(Gravity.CENTER);
   star.setLayoutParams(new LinearLayout.LayoutParams(a.dp(41),a.dp(44)));star.setContentDescription("Bookmark "+names[type]);
   star.setOnClickListener(v->{if(!saved.add(key))saved.remove(key);prefs.edit().putStringSet("saved",new HashSet<>(saved)).apply();
    if(library)refresh();else star.setText(saved.contains(key)?"★":"☆");});
   item.setOnClickListener(v->choose(id));
  }
  if(count==0)a.txt(grid,query.isEmpty()?"No designs here yet.":"No matches for this search.",14,a.gray);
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
