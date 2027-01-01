package in.aurawear.lab;

/** IDs survive upgrades. All new designs share one time anchor on the round panel. */
final class MotionTheme {
 static final int FIRST=103, RASTER_COUNT=10;
 private static final int[] ARCHIVE={54,63,69,70,71,83,88,91,92,94};
 final String name,folder,tags;
 final int layout=2,ink,hue,style,shade,accent,scene;
 final float width,height;
 private MotionTheme(int scene,String name,String folder,String tags,int ink,int accent,int hue,int style,int shade,float width,float height){
  this.name=name;this.folder=folder;this.tags=tags;this.scene=scene;this.accent=accent;
  this.ink=ink;this.hue=hue;this.style=style;this.shade=shade;this.width=width;this.height=height;
 }
 static final MotionTheme[] ALL={
  new MotionTheme(0,"Phoenix","phoenix","wings flame fire gold bird aag",0xffffce80,0xffff7625,6,1,184,.79f,.78f),
  new MotionTheme(1,"Mahadev","mahadev","shiva trishul blue ice silver",0xffa6e4ff,0xff59bcef,9,2,206,.75f,.79f),
  new MotionTheme(2,"Night Drive","midnight","red car eyes headlights black",0xffff9c96,0xffff382e,8,9,120,.74f,.74f),
  new MotionTheme(3,"Bamboo","bamboo","panda wave green mint",0xffc2ffcf,0xff56db9a,2,0,225,.77f,.76f),
  new MotionTheme(4,"Red Grin","grin","smile eyes blink black red",0xffff8389,0xffff2647,8,5,120,.73f,.75f),
  new MotionTheme(5,"Ronin","ronin","samurai eclipse sword moon red",0xffffb499,0xfff14035,8,6,176,.75f,.80f),
  new MotionTheme(6,"Neon Bones","groove","skeleton rainbow dance purple",0xffd6aaff,0xffac6eff,0,2,169,.72f,.78f),
  new MotionTheme(7,"Sunlit Paws","canopy","cats kittens leaves yellow gold",0xffffe895,0xffe9b843,1,1,229,.78f,.77f),
  new MotionTheme(8,"Redline","velocity","red sports car smoke racing",0xffff969c,0xffff2134,8,9,162,.77f,.74f),
  new MotionTheme(9,"Phantom","phantom","eyes red blink fangs black",0xffff8dbe,0xfff3357d,4,2,173,.78f,.80f),
  new MotionTheme(10,"Scarlet Sky",null,"red moon crow ninja clouds",0xffffb19d,0xffff342f,8,6,152,.78f,.78f),
  new MotionTheme(11,"Prism Eyes",null,"cat eyes emerald amethyst amber blink",0xffb9fbdb,0xff51eaae,2,0,117,.72f,.75f),
  new MotionTheme(12,"Petal Moon",null,"cherry blossom sakura birds pink purple",0xffffc8e4,0xffff81be,4,1,183,.73f,.77f)
 };
 boolean procedural(){return folder==null;}
 static MotionTheme get(int id){return id<FIRST?null:ALL[id-FIRST];}
 static boolean archived(int id){
  for(int old:ARCHIVE)if(id==old)return true;
  return false;
 }
 static int[] gallery(){
  int[] ids=new int[FIRST+ALL.length-ARCHIVE.length];
  int k=0;
  // Keep Phoenix on the first page with the three new drawn faces.
  ids[k++]=FIRST;
  for(int id=FIRST+RASTER_COUNT;id<FIRST+ALL.length;id++)ids[k++]=id;
  for(int id=FIRST+1;id<FIRST+RASTER_COUNT;id++)ids[k++]=id;
  for(int id=100;id<FIRST;id++)ids[k++]=id;
  for(int id=50;id<100;id++)if(!archived(id))ids[k++]=id;
  for(int id=0;id<50;id++)ids[k++]=id;
  return ids;
 }
 static final int[] GALLERY=gallery();
 static String[] names(String[] old){
  if(old.length!=FIRST)throw new IllegalArgumentException("Preset IDs changed");
  String[] names=java.util.Arrays.copyOf(old,FIRST+ALL.length);
  for(int i=0;i<ALL.length;i++)names[FIRST+i]=ALL[i].name;
  return names;
 }
 // One continuous excursion through a single gesture. Both turnarounds
 // have zero velocity, including the join from the last frame to the first.
 static float sample(float phase,int count){
  return (float)(.5-.5*Math.cos(phase*2*Math.PI))*(count-1);
 }
 static final String[] SIZES={"Matched","Compact","Large"};
 static final String[] CROPS={"Fitted","Higher","Lower","Close-up"};
 static int valid(int index,String[] choices){return index>=0&&index<choices.length?index:0;}
}
