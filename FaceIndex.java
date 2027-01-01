package in.aurawear.lab;

import android.content.SharedPreferences;

/** Read-only, per-watch inventory. Cached rows and artwork never authorise writes. */
final class FaceIndex {
 private static final String ROWS="faces.rows.1",ART="faces.art.",NAME="faces.name.";
 final int slots,count;
 final int[] state;
 final long time;
 private FaceIndex(int slots,int count,int[] state,long time){
  this.slots=slots;this.count=count;this.state=state;this.time=time;
 }
 static boolean checked(DialFlow f){
  return f!=null&&f.inspecting()&&f.stage==DialFlow.Stage.DONE&&f.doubleCheck&&
    f.error==null&&f.validMotionList()&&
    (f.checkResult.equals("Both reads match")||f.checkResult.equals("Same IDs and status • order changed"));
 }
 static FaceIndex from(DialFlow f){
  if(!checked(f))return null;
  int[] state=new int[f.slots+1];
  java.util.Arrays.fill(state,-1);
  for(int i=0;i<f.installed;i++)state[f.id(i)]=f.flags(i);
  return new FaceIndex(f.slots,f.installed,state,System.currentTimeMillis());
 }
 int flags(int key){return key>0&&key<=slots?state[key]:-1;}
 static FaceIndex load(SharedPreferences prefs){
  if(prefs==null)return null;
  try{
   String[] fields=prefs.getString(ROWS,"").split(",",-1);
   if(fields.length<2||fields.length>16)return null;
   int[] state=new int[fields.length];int n=0,active=0;
   for(int key=1;key<fields.length;key++){
    int flags=state[key]=Integer.parseInt(fields[key]);
    if(flags< -1||flags>15)return null;
    if(flags>=0){n++;if((flags&2)!=0)active++;}
   }
   if(active!=(n==0?0:1))return null;
   return new FaceIndex(state.length-1,n,state,Long.parseLong(fields[0]));
  }catch(RuntimeException bad){return null;}
 }
 static void forget(SharedPreferences prefs,int key){
  if(prefs==null||key<1||key>15)return;
  SharedPreferences.Editor e=prefs.edit().putString(ART+key,"").putString(NAME+key,"");
  if(prefs.getString("lastPhoto","").startsWith(key+"."))e.putString("lastPhoto","");
  e.putString(ROWS,"").apply();
 }
 static void save(SharedPreferences prefs,DialFlow live){
  FaceIndex next=from(live);if(prefs==null||next==null)return;
  StringBuilder raw=new StringBuilder().append(next.time);
  for(int key=1;key<=next.slots;key++)raw.append(',').append(next.flags(key));
  SharedPreferences.Editor e=prefs.edit().putString(ROWS,raw.toString());
  String old=prefs.getString("lastPhoto","");
  for(int key=1;key<=15;key++){
   int f=next.flags(key);
   String previous=prefs.getString(NAME+key,"");
   boolean changed=!previous.isEmpty()&&!previous.startsWith((f&12)+".");
   if(f<0||(f&12)==0||changed){
    e.putString(NAME+key,"").putString(ART+key,"");
   }
   if(old.startsWith(key+".")&&(f<0||(f&8)==0||changed))e.putString("lastPhoto","");
  }
  e.apply();
 }
 static boolean matches(DialFlow before,DialFlow after){
  if(!checked(after)||before==null||before.file==null||before.stage!=DialFlow.Stage.DONE||
     !before.validMotionList()||before.target<=0||before.error!=null||
     before.confirmed!=before.file.length||before.verifyCode!=0||before.finishCode!=1||
     before.slots!=after.slots||after.installed!=before.installed+(before.replacement==0?1:0)||
     after.unrelatedChange(before))return false;
  int i=after.indexOf(before.target);
  return i>=0&&(before.motion?after.animationAt(i):after.photoIndex()==i);
 }
 static void installed(SharedPreferences prefs,DialFlow before,DialFlow after,int design,String image){
  if(prefs==null||!matches(before,after))return;
  int key=before.target,kind=after.flags(after.indexOf(key))&12;
  String name=kind+"."+(before.motion?design:-1)+"."+(before.motion?A9504.timing(before.file).ordinal():-1);
  String thumb=image!=null&&image.length()<=80000?image:"";
  SharedPreferences.Editor e=prefs.edit().putString(NAME+key,name).putString(ART+key,thumb);
  if(!before.motion)e.putString("lastPhoto",thumb.isEmpty()?"":key+"."+thumb);
  e.apply();
 }
 static String image(SharedPreferences prefs,int key,int flags){
  if(prefs==null||key<1||flags<0)return "";
  if(prefs.getString(NAME+key,"").startsWith((flags&12)+"."))return prefs.getString(ART+key,"");
  String old=prefs.getString("lastPhoto","");
  return (flags&8)!=0&&old.startsWith(key+".")?old.substring(old.indexOf('.')+1):"";
 }
 static int design(SharedPreferences prefs,int key,int flags){
  if(prefs==null||flags<0||(flags&12)!=4)return -1;
  String[] p=prefs.getString(NAME+key,"").split("\\.");
  if(p.length!=3||!p[0].equals("4"))return -1;
  try{int id=Integer.parseInt(p[1]);return id>=0&&id<Signature.names.length?id:-1;}
  catch(NumberFormatException bad){return -1;}
 }
 static String title(SharedPreferences prefs,int key,int flags){
  if(flags<0)return "Free space";
  int id=design(prefs,key,flags);
  if(id>=0)return Signature.names[id];
  if((flags&8)!=0)return "Custom photo";
  if((flags&4)!=0)return "Animation";
  return (flags&2)!=0?"Current face":"Watch face";
 }
}
