package in.aurawear.lab;

/** Stable IDs. Archive only in Explore and export. Bookmarks and recent IDs still resolve. */
final class MotionTheme {
 static final int FIRST=103;
 private static final int[] ARCHIVE={54,63,69,70,71,83,88,91,92,94};
 final String name,folder,tags;
 final int layout,ink,hue,style,shade;
 final float width,height;
 private MotionTheme(String name,String folder,String tags,int layout,int ink,int hue,int style,int shade,float width,float height){
  this.name=name;this.folder=folder;this.tags=tags;this.layout=layout;
  this.ink=ink;this.hue=hue;this.style=style;this.shade=shade;this.width=width;this.height=height;
 }
 // Layout is one of the six native horizontal clocks. Dimensions are fractions
 // of a digit's original bounding box, never a resize of the WF font bank.
 static final MotionTheme[] ALL={
  new MotionTheme("Phoenix","phoenix","wings flame fire gold bird aag",2,0xffffe4ad,6,1,176,.91f,.88f),
  new MotionTheme("Mahadev","mahadev","shiva trishul blue ice silver",3,0xffd3f1ff,9,2,160,.88f,.90f),
  new MotionTheme("Night Drive","midnight","red car eyes headlights black",3,0xffffd4cf,8,4,130,.85f,.84f),
  new MotionTheme("Bamboo","bamboo","panda wave green mint",3,0xffd8ffce,5,0,208,.90f,.82f),
  new MotionTheme("Red Grin","grin","smile eyes blink black red",2,0xffffede9,8,5,105,.84f,.86f),
  new MotionTheme("Ronin","ronin","samurai eclipse sword moon red",2,0xffffdfc5,8,6,148,.86f,.82f),
  new MotionTheme("Neon Bones","groove","skeleton rainbow dance purple",3,0xffe2d5ff,0,7,151,.82f,.85f),
  new MotionTheme("Sunlit Paws","canopy","cats kittens leaves yellow gold",3,0xffffedb6,1,3,203,.87f,.84f),
  new MotionTheme("Redline","velocity","red sports car smoke racing",2,0xfffff2ea,8,9,135,.90f,.86f),
  new MotionTheme("Phantom","phantom","eyes pink blink fangs black",2,0xffffcef0,4,2,143,.82f,.81f)
 };
 static MotionTheme get(int id){return id<FIRST?null:ALL[id-FIRST];}
 static boolean archived(int id){
  for(int old:ARCHIVE)if(id==old)return true;
  return false;
 }
 static int[] gallery(){
  int[] ids=new int[FIRST+ALL.length-ARCHIVE.length];
  int k=0;
  for(int id=FIRST;id<FIRST+ALL.length;id++)ids[k++]=id;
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
 static int frame(float phase){
  return Math.floorMod((int)Math.floor(phase*A9504.FRAMES+.00001f),A9504.FRAMES);
 }
 static final String[] SIZES={"Matched","Compact","Large"};
 static final String[] CROPS={"Fitted","Higher","Lower","Close-up"};
 static int valid(int index,String[] choices){return index>=0&&index<choices.length?index:0;}
}
