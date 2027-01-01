"""Run the service uploader against simulated Android callbacks and a single paired watch."""
from pathlib import Path
import sys
from subprocess import run
from tempfile import TemporaryDirectory

root = Path(__file__).resolve().parents[1]
stubs = {
    "android/bluetooth/BluetoothDevice.java": """package android.bluetooth;
public class BluetoothDevice {public static final int BOND_BONDED=12; public int getBondState(){return 12;}}
""",
    "android/bluetooth/BluetoothGattCharacteristic.java": """package android.bluetooth;
public class BluetoothGattCharacteristic {int i;public BluetoothGattCharacteristic(int id){i=id;}public Integer getUuid(){return i;}public int getProperties(){return 4;}}
""",
    "android/bluetooth/BluetoothGattService.java": """package android.bluetooth;
public class BluetoothGattService {public BluetoothGattCharacteristic getCharacteristic(Integer i){return new BluetoothGattCharacteristic(i);}}
""",
    "android/content/SharedPreferences.java": """package android.content;
public class SharedPreferences {
 java.util.HashMap<String,String> map=new java.util.HashMap<>();
 public String getString(String k,String def){return map.getOrDefault(k,def);}
 public Editor edit(){return new Editor();}
 public class Editor {
  public Editor putString(String k,String v){map.put(k,v);return this;}public void apply(){}
 }
}
""",
    "android/media/AudioManager.java": """package android.media;
public class AudioManager {public static final int MODE_NORMAL=0; public int getMode(){return 0;}}
""",
    "android/os/SystemClock.java": """package android.os;
public class SystemClock { public static long elapsedRealtime(){return 50000;} }
""",
    "Simulate.java": """package in.aurawear.lab;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import android.bluetooth.*;
final class Signature{static String[] names=new String[116];static{names[5]="Moonrise";names[51]="Voyager";names[52]="Apollo";names[114]="Prism Eyes";}}
final class TgSession {
 boolean available(){return true;}
 int level=87;boolean fileSubscribed=true,locating;
 static Integer uuid(int id){return id;}
 int tx,ops;byte[] last;
 boolean write(int id,byte[] packet){tx=id;last=packet;ops++;return true;}
}
final class WatchLink{
 final WatchLink gatt=this,h=this;
 final BluetoothDevice watch=new BluetoothDevice();
 final TgSession tg=new TgSession();
 final android.content.SharedPreferences syncPrefs=new android.content.SharedPreferences();
 boolean busy;
 boolean connected=true;
 boolean compatible(){return connected;}
 Object probe;
 HashSet<Runnable> timers=new HashSet<>();
 boolean requestMtu(int size){return true;}
 void removeCallbacks(Runnable r){timers.remove(r);}
 int lastDelay;void postDelayed(Runnable r,int delay){lastDelay=delay;timers.add(r);}
 void fire(Runnable r){assert timers.remove(r);r.run();}
 BluetoothGattService getService(Integer i){return new BluetoothGattService();}
 android.media.AudioManager getSystemService(Class<?> cls){return new android.media.AudioManager();}
}
class Simulate {
 static WatchLink w=new WatchLink();
 static DialUpload u=new DialUpload(w);
 static byte[] profile=new byte[]{2,9,5,0,0,0,0,0,0,0,0,0,(byte)128};
 static byte[] clean=ActiveSlotTest.list(1,3,2,1,3,1,4,13);
 static byte[] active=ActiveSlotTest.list(1,1,2,1,3,1,4,13,5,7);
 static byte[] parked=ActiveSlotTest.list(5,5,1,3,2,1,3,1,4,13);
 static int reads;
 static void reply(byte[] b){
  assert u.flow.writing&&u.flow.waitReply;
  var c=new BluetoothGattCharacteristic(w.tg.tx);
  String id=w.tg.tx==0x27f6?"27F7":"27F2";
  if(reads++%2==0){assert u.incoming(id,b);u.written(c,0);}
  else{u.written(c,0);assert u.incoming(id,b);}
 }
 static void ok(int code){reply(new byte[]{w.tg.last[0],w.tg.last[1],(byte)code});}
 static void release(DialFlow f,int target,byte[] approved,byte[] remaining,boolean delayed){
  assert f.motionPin==target&&u.choosing(f)&&!f.motionSwitch();
  u.replaceMotion(f,f.revision-1,target);assert u.choosing(f);
  u.replaceMotion(f,f.revision,target);reply(approved);
  assert f.stage==DialFlow.Stage.REMOVE&&w.tg.last[2]==2&&A9504.buffer(w.tg.last).getInt(3)==target;
  int writes=w.tg.ops;
  ok(1);
  for(int i=0;i<(delayed?2:1);i++){
   assert !f.vacantTarget()&&w.tg.ops==writes+i&&w.timers.size()==1&&w.lastDelay==3000;
   u.pump();assert w.tg.ops==writes+i&&w.timers.size()==1;
   w.fire(u.settle);assert Arrays.equals(w.tg.last,new byte[]{14,2});
   reply(i==0&&delayed?approved:remaining);
  }
  assert f.vacantTarget()&&f.removed&&f.removeCode==1&&f.stage==DialFlow.Stage.OPEN;
  assert w.tg.last[2]==1&&w.tg.last[7]==1&&A9504.buffer(w.tg.last).getInt(3)==target;
 }
 static void run(byte[] b,boolean second,boolean stall){
  run(b,second,stall,null);
 }
 static void run(byte[] b,boolean second,boolean stall,CrownFace donor){
  int id=donor==null?(second?52:51):5;
  assert u.check()==null&&!w.busy&&!u.active();u.start(b,id,null,donor);
  if(u.mtu==0)u.negotiated(185,0);
  assert w.busy&&u.active()&&u.flow.motion&&u.flow.confirmed==0;
  reply(profile);reply(second?active:clean);
  DialFlow f=u.flow;
  if(second){
   assert u.choosing(f)&&!f.confirmMotionReplacement(5)&&f.motionSwitch();
   u.refreshMotion(f,f.revision,5);reply(parked);
   release(f,5,parked,clean,false);
  }else{u.replace(f,-1);reply(clean);}
  assert f.stage==DialFlow.Stage.OPEN&&w.tg.last[7]==1&&f.target==5&&f.removeSent==second;
  int sent=stream(f,b,stall);
  if(stall){assert sent==-1;return;}
  ok(1);w.fire(u.settle);reply(profile);reply(second?parked:active);w.fire(u.settle);reply(second?parked:active);
  assert !u.active()&&u.completed==null&&!w.busy&&w.timers.isEmpty()&&u.check()==null;
  String report=w.syncPrefs.getString("dialMotionReport","");
  assert report.contains(Signature.names[id])&&report.contains("FINISH 1")&&report.contains(second?"inactive":"active");
  if(donor!=null)assert report.contains("Classic")&&!report.contains("Four dials");
  System.out.println("Saved result for "+Signature.names[id]+" • "+sent+" B • clean session");
 }
 static int stream(DialFlow f,byte[] b,boolean stall){
  ok(1);w.fire(u.settle);assert f.stage==DialFlow.Stage.FILE;
  assert A9504.buffer(w.tg.last).getInt(3)==b.length;
  ok(0);ok(10);int sent=0,sum=0;
  while(f.stage==DialFlow.Stage.DATA){
   byte[] packet=w.tg.last;assert w.tg.tx==0x27f6&&packet.length<=182;
   for(int i=3;i<packet.length;i++){assert packet[i]==b[sent++];sum+=packet[i]&255;}
   if(f.waitReply){
    assert f.inWindow==10||(!f.motion&&sent==b.length);
    if(sent==b.length&&stall){
     u.written(new BluetoothGattCharacteristic(w.tg.tx),0);w.fire(u.timeout);
     assert u.reconnectRequired&&u.status.contains("unconfirmed")&&!u.active()&&f.verifyCode<0&&!w.busy;
     return -1;
    }
    reply(DialFlow.frame(11,209,2).put((byte)0).putInt(sum).putInt(sent).array());
   }else u.written(new BluetoothGattCharacteristic(w.tg.tx),0);
  }
  assert sent==b.length&&f.confirmed==sent&&f.stage==DialFlow.Stage.VERIFY;
  ok(0);assert f.stage==DialFlow.Stage.FINISH&&w.tg.last[7]==f.requestType();
  return sent;
 }
 static void selected(byte[] b,int id,int target,byte[] initial,byte[] refreshed,byte[] after){
  u.start(b,id);assert u.active()&&u.flow.motion;
  reply(profile);reply(initial);DialFlow f=u.flow;
  assert f.currentTarget()==target&&f.motionSwitch()&&!f.refreshMotion(0)&&!f.add();
  assert !f.confirmMotionReplacement(target)&&!f.removeSent;
  u.refreshMotion(f,f.revision-1,target);assert u.choosing(f);
  u.refreshMotion(f,f.revision,target);reply(refreshed);
  int[] ids=new int[(f.installed-1)*2];int n=0;
  for(int j=f.installed-1;j>=0;j--)if(f.id(j)!=target){ids[n++]=f.id(j);ids[n++]=f.flags(j);}
  release(f,target,refreshed,ActiveSlotTest.list(ids),true);
  assert w.tg.last[7]==1&&f.target==target&&f.removeSent;
  assert stream(f,b,false)==b.length;
  ok(1);w.fire(u.settle);reply(profile);reply(after);w.fire(u.settle);reply(after);
  assert !u.active()&&!w.busy&&w.timers.isEmpty();
  String report=w.syncPrefs.getString("dialMotionReport","");
  assert report.contains("Same ID "+target)&&report.contains("FINISH 1")&&report.contains("After");
  assert !report.contains("unconfirmed")&&!report.contains("photo");
  assert report.contains("REMOVE 1")&&report.contains("vacant verified");
  assert report.contains("Locked ID "+target)&&report.contains("Confirmed ID "+target);
  assert w.syncPrefs.getString("motionVacancy","").equals("0");
 }
 static void testPhoto(boolean replacing,boolean stacked,boolean missing,int color)throws Exception{
  byte[] vacant=ActiveSlotTest.list(1,3,2,1,3,1);
  byte[] b=MotionFixture.still(stacked);
  // Give the synthetic fixture an opaque white clock, like the original layout.
  A9504.buffer(b).putInt(15,-1).putInt(4,A9504.sum(b));
  if(color!=-1)b=A9504.clock(b,color,null);
  u.start(b,-1,"our-thumbnail");
  if(u.mtu==0)u.negotiated(185,0);
  reply(profile);reply(replacing?clean:vacant);
  DialFlow f=u.flow;
  assert u.choosing(f)&&f.photoTarget(4);
  u.selectPhoto(f,f.revision,4,false);reply(replacing?clean:vacant);
  if(replacing){assert f.stage==DialFlow.Stage.REMOVE;ok(1);reply(vacant);}
  assert f.stage==DialFlow.Stage.OPEN&&f.target==4&&w.tg.last[7]==2;
  int sent=stream(f,b,false);assert sent==b.length;
  ok(1);w.fire(u.settle);reply(profile);
  byte[] finalList=missing?vacant:ActiveSlotTest.list(1,3,2,1,3,1,4,9);
  reply(finalList);w.fire(u.settle);reply(finalList);
  assert !u.active()&&!w.busy&&u.flow==null&&u.completed==null&&w.timers.isEmpty();
  assert (missing?"":"4.our-thumbnail").equals(w.syncPrefs.getString("lastPhoto",""));
 }
 static DialFlow readFaces(byte[] first,byte[] second){
  u.inspect();
  if(u.mtu==0)u.negotiated(185,0);
  reply(profile);reply(first);w.fire(u.settle);reply(second);
  assert !w.busy&&!u.active()&&w.timers.isEmpty();
  return u.lastRead;
 }
 static void manager(byte[] normal,byte[] compact){
  byte[] list=ActiveSlotTest.list(4,1,1,3,5,1,2,13);
  byte[] reorder=ActiveSlotTest.list(2,13,5,1,4,1,1,3);
  byte[] other=ActiveSlotTest.list(4,1,1,1,5,1,2,15);
  byte[] removed=ActiveSlotTest.list(4,1,1,3,5,1);
  byte[] withMotion=ActiveSlotTest.list(4,1,1,3,5,1,2,13,3,5);
  for(int trial=0;trial<10;trial++){
   w=new WatchLink();u=new DialUpload(w);
   w.syncPrefs.edit().putString("lastPhoto","2.legacy").apply();
   DialFlow seen=readFaces(list,reorder);
   FaceIndex current=FaceIndex.load(w.syncPrefs);
   assert current.count==4&&current.slots==5&&current.flags(1)==3&&current.flags(3)==-1;
   assert FaceIndex.image(w.syncPrefs,2,13).equals("legacy");
   assert !seen.canManage(1)&&!seen.canManage(4)&&!seen.canManage(3)&&seen.canManage(2);
   assert !u.deleteFace(seen,1)&&!u.deleteFace(seen,5)&&!u.deleteFace(seen,3);
   assert !u.deleteFace(null,2);
   if(trial==0){u.disconnected();assert !u.deleteFace(seen,2);continue;}
   if(trial==1){assert readFaces(list,other)==null&&!u.deleteFace(seen,2);continue;}
   if(trial==2){w.tg.level=25;assert !u.deleteFace(seen,2);continue;}
   if(trial==3){assert readFaces(list,list)!=seen&&!u.deleteFace(seen,2);continue;}
   assert u.deleteFace(seen,2)&&u.active()&&!u.deleteFace(seen,2);
   DialFlow rm=u.flow;
   assert rm.file==null&&rm.deleteOnly&&!rm.inspecting();
   if(trial==4){
    byte[] changed=profile.clone();changed[2]=6;reply(changed);
    assert !u.active()&&!rm.removeSent;continue;
   }
   reply(profile);reply(trial==5?other:list);
   if(trial==5){assert !u.active()&&!rm.removeSent;continue;}
   assert rm.target==2&&rm.removeSent&&w.tg.last.length==7&&w.tg.last[2]==2;
   if(trial==6){ok(6);assert !u.active()&&!rm.removed&&u.reconnectRequired;continue;}
   ok(1);int ops=w.tg.ops;
   if(trial==7){Runnable stale=u.settle;u.disconnected();stale.run();assert w.tg.ops==ops;continue;}
   w.fire(u.settle);
   if(trial==8){reply(ActiveSlotTest.list(1,3,5,1,2,13));assert !rm.removed&&!u.active();continue;}
   reply(list);w.fire(u.settle);reply(removed);
   assert rm.removed&&!u.active()&&rm.offset==0&&w.tg.ops==ops+2;
   assert FaceIndex.image(w.syncPrefs,2,13).isEmpty();
   assert readFaces(removed,removed)!=null&&FaceIndex.load(w.syncPrefs).count==3;
  }
  w=new WatchLink();u=new DialUpload(w);
  DialFlow seen=readFaces(list,list);
  byte[] still=MotionFixture.still();
  u.install(still,-1,"photo",null,false,"photo",seen,2);
  reply(profile);reply(removed);
  assert !u.active()&&u.status.contains("changed");
  seen=readFaces(list,list);
  u.install(still,-1,"picture",null,false,"picture",seen,2);
  reply(profile);reply(reorder);
  DialFlow f=u.flow;
  assert u.choosing(f)&&!f.removeSent&&!u.addIfFree(f,u.request);
  u.selectPhoto(f,f.revision,2,false);reply(list);assert f.removeSent;ok(1);reply(removed);
  assert f.target==2&&f.requestType()==2&&stream(f,still,false)==still.length;
  byte[] fixed=ActiveSlotTest.list(4,1,1,3,5,1,2,9);
  ok(1);w.fire(u.settle);reply(profile);reply(fixed);w.fire(u.settle);reply(fixed);
  assert u.verifiedInstall&&FaceIndex.image(w.syncPrefs,2,9).equals("picture");
  assert !u.deleteFace(seen,2);
  assert !FaceIndex.matches(DialFlow.deletion(u.lastRead,2),u.lastRead);
  readFaces(list,list);assert FaceIndex.image(w.syncPrefs,2,13).isEmpty();
  w=new WatchLink();u=new DialUpload(w);
  seen=readFaces(list,reorder);
  u.install(normal,114,null,null,false,"eyes",null,0);reply(profile);reply(list);
  f=u.flow;
  assert !u.addIfFree(f,u.request-1)&&u.addIfFree(f,u.request)&&!u.addIfFree(f,u.request);
  reply(reorder);assert f.target==3&&!f.removeSent;ok(6);
  assert !u.active()&&f.offset==0&&u.canReview(u.request);
  u.install(compact,114,null,null,true,"eyes",null,0);
  reply(profile);reply(list);w.fire(u.settle);reply(reorder);
  f=u.flow;assert u.addIfFree(f,u.request);reply(list);
  assert f.target==3&&!f.removeSent&&stream(f,compact,false)==compact.length;
  ok(1);w.fire(u.settle);reply(profile);reply(withMotion);w.fire(u.settle);reply(withMotion);
  assert u.verifiedInstall&&FaceIndex.design(w.syncPrefs,3,5)==114;
  assert FaceIndex.title(w.syncPrefs,3,5).equals("Prism Eyes")&&FaceIndex.image(w.syncPrefs,3,5).equals("eyes");
  assert FaceIndex.image(new WatchLink().syncPrefs,3,5).isEmpty();
  seen=u.lastRead;
  u.install(normal,114,null,null,false,"another",seen,3);reply(profile);reply(withMotion);
  assert !u.addIfFree(u.flow,u.request)&&u.choosing(u.flow)&&!u.flow.removeSent;u.stop("Cancel");
  assert FaceIndex.image(w.syncPrefs,3,5).equals("eyes");
  seen=readFaces(withMotion,withMotion);
  u.install(normal,114,null,null,false,"another",seen,3);reply(profile);reply(list);
  assert !u.active()&&u.status.contains("changed");
  readFaces(list,list);assert FaceIndex.image(w.syncPrefs,3,5).isEmpty();
  w.syncPrefs.edit().putString("faces.rows.1","malformed,4,2").apply();
  assert FaceIndex.load(w.syncPrefs)==null;
  System.out.println("Manager passed • independent delete, stale selections, preview isolation, photo replace, auto placement and Compact on the same 4/5 list");
 }
 static void refusedEmpty(byte[] normal,byte[] compact){
  byte[] previous=ActiveSlotTest.list(4,1,1,3,5,1,2,13);
  byte[] rotated=ActiveSlotTest.list(2,13,1,3,4,1,5,1);
  byte[] afterPhoto=ActiveSlotTest.list(4,1,1,3,5,1);
  byte[] finished=ActiveSlotTest.list(4,1,1,1,5,1,2,7);
  String oldReport="OPEN • Watch declined empty ID 3 (code 6). No animation data sent. No face was removed.";
  for(int trial=0;trial<8;trial++){
   w=new WatchLink();u=new DialUpload(w);
   w.syncPrefs.edit().putString("dialMotionReport",oldReport).apply();
   u.start(normal,114);u.negotiated(185,0);reply(profile);reply(previous);
   DialFlow choice=u.flow;
   assert u.choosing(choice)&&choice.suggestedId()==3&&choice.flaggedPhotoId()==2;
   assert !choice.confirmMotionReplacement(2)&&!choice.confirmFlaggedPhoto(1)&&!choice.chooseEmpty(2);
   assert !choice.removeSent&&choice.next()==null;
   int ops=w.tg.ops;
   u.replaceFlaggedPhoto(choice,choice.revision-1,2);
   assert u.choosing(choice)&&w.tg.ops==ops;
   if(trial==0){u.stop("Keep photo");assert w.tg.ops==ops;continue;}
   if(trial==1){
    u.addMotion(choice,choice.revision,3);reply(rotated);ok(6);
    assert !choice.removeSent&&choice.offset==0&&u.canReview(u.request);
    u.start(compact,114,null,null,true);reply(profile);reply(previous);w.fire(u.settle);reply(rotated);
    DialFlow review=u.flow;
    assert review.reviewing&&review.flaggedPhotoId()==0&&!review.confirmFlaggedPhoto(2);
    ops=w.tg.ops;u.replaceFlaggedPhoto(review,review.revision,2);
    assert w.tg.ops==ops&&u.choosing(review);
    u.addMotion(review,review.revision,3);reply(previous);ok(6);
    assert !u.active()&&!review.removeSent&&review.offset==0;continue;
   }
   if(trial==2)w.tg.level=17;
   u.replaceFlaggedPhoto(choice,choice.revision,2);
   if(trial==2){assert !u.active()&&!choice.removeSent&&w.tg.ops==ops;continue;}
   assert Arrays.equals(w.tg.last,new byte[]{14,2});
   reply(trial==3?ActiveSlotTest.list(4,1,1,1,5,1,2,15):trial==4?ActiveSlotTest.list(4,1,1,3,5,1,2,9):rotated);
   if(trial<=4){assert !u.active()&&!choice.removeSent;continue;}
   assert Arrays.equals(w.tg.last,new byte[]{3,(byte)228,2,2,0,0,0});
   ok(1);w.fire(u.settle);
   reply(trial==5?ActiveSlotTest.list(4,1,1,3,2,13):afterPhoto);
   if(trial==5){assert !u.active()&&choice.openCode<0;continue;}
   assert choice.vacantTarget()&&choice.target==2&&choice.removed&&w.tg.last[2]==1&&w.tg.last[7]==1;
   if(trial==6){ops=w.tg.ops;ok(6);assert !u.active()&&w.tg.ops==ops&&u.status.contains("ID 2 was removed");continue;}
   assert stream(choice,normal,false)==normal.length;ok(1);w.fire(u.settle);reply(profile);
   reply(finished);w.fire(u.settle);reply(finished);
   assert u.status.contains("Same ID 2")&&u.status.contains("Confirmed photo ID 2");
  }
  for(int flag:new int[]{0,1,4,5,8,9,12,16,29}){
   DialFlow f=MotionTransferTest.prepare(normal,ActiveSlotTest.list(4,1,1,3,5,1,2,flag),185);
   f.declinedId=3;assert f.flaggedPhotoId()==0&&!f.confirmFlaggedPhoto(2);
  }
  System.out.println("Single vacancy, dynamic photo conflict, cancellation, permission, revalidation and confirmed replacement passed");
  byte[] one=ActiveSlotTest.list(1,3,2,1,4,1,5,1);
  w=new WatchLink();u=new DialUpload(w);
  u.start(normal,114);u.negotiated(185,0);reply(profile);reply(one);
  assert u.flow.suggestedId()==3&&u.flow.dynamicWarning().isEmpty();
  u.addMotion(u.flow,u.flow.revision,3);reply(one);ok(6);
  assert u.canReview(u.request)&&u.status.contains("No face was removed");
  assert w.syncPrefs.getString("dialMotionReport","").contains("Prism Eyes");
  u.start(compact,114,null,null,true);reply(profile);reply(one);w.fire(u.settle);reply(one);
  DialFlow single=u.flow;
  assert single.suggestedId()==3&&single.declinedId==3&&!single.removeSent;
  u.addMotion(single,single.revision,3);reply(one);
  assert single.target==3&&stream(single,compact,false)==compact.length;ok(1);
  byte[] active=ActiveSlotTest.list(1,1,2,1,3,7,4,1,5,1);
  w.fire(u.settle);reply(profile);reply(active);w.fire(u.settle);reply(active);
  assert u.status.contains("ID 3 listed")&&!single.removeSent&&!u.canReview(u.request);
  byte[] gaps=ActiveSlotTest.list(1,3,4,13,5,1);
  byte[] reorder=ActiveSlotTest.list(5,1,1,3,4,13);
  byte[] changed=ActiveSlotTest.list(1,3,2,1,4,13,5,1);
  byte[] collision=ActiveSlotTest.list(1,3,2,5,4,13,5,1);
  byte[] full=ActiveSlotTest.list(1,3,2,1,3,1,4,13,5,1);
  DialFlow pinned=MotionTransferTest.prepare(compact,gaps,185);
  assert pinned.chooseEmpty(3);
  pinned.target=2;MotionTransferTest.inventory(pinned,gaps);
  assert pinned.ended()&&pinned.next()==null&&!pinned.removeSent;
  for(int scenario=0;scenario<10;scenario++){
   w=new WatchLink();u=new DialUpload(w);
   w.syncPrefs.edit().putString("motionVacancy","3").apply();
   u.start(normal,52);u.negotiated(185,0);reply(profile);reply(gaps);
   DialFlow first=u.flow;
   assert first.suggestedId()==3&&first.dynamicWarning().contains("Photo ID 4");
   u.addMotion(first,first.revision,3);reply(reorder);
   assert !first.removeSent&&first.target==3&&w.tg.last[2]==1;
   int ops=w.tg.ops;ok(6);
   int token=u.request;
   assert !u.active()&&u.canReview(token)&&first.offset==0&&w.tg.ops==ops&&w.timers.isEmpty();
   assert u.status.contains("No face was removed")&&u.status.contains("animation flag");
   assert DialUpload.priorRefusal(w.syncPrefs.getString("dialMotionReport",""))==3;
   if(scenario==0){
    u.disconnected();assert !u.canReview(token);u.start(compact,52,null,null,true);
    assert !u.active()&&w.tg.ops==ops;continue;
   }
   if(scenario==1){
    // The next ordinary install can read a v72 report, but cannot infer consent from it.
    w.syncPrefs.edit().putString("motionDeclined",null).apply();
    u.start(normal,52);reply(profile);reply(gaps);
    assert u.flow.suggestedId()==2&&u.flow.emptyMotionId(3)&&!u.flow.confirmedChoice;
    assert !u.canReview(token);u.stop("Cancel");continue;
   }
   u.start(compact,52,null,null,true);reply(profile);
   byte[] firstList=scenario==2?full:scenario==3?collision:gaps;
   reply(firstList);assert u.settle!=null&&w.lastDelay==3000;
   DialFlow f=u.flow;
   if(scenario==4){
    Runnable stale=u.settle;int before=w.tg.ops;u.disconnected();stale.run();
    assert !u.active()&&w.tg.ops==before;continue;
   }
   w.fire(u.settle);reply(scenario==5?changed:scenario<=3?firstList:reorder);
   if(scenario<=5){assert !u.active()&&!f.removeSent&&f.openCode<0;continue;}
   assert u.choosing(f)&&f.suggestedId()==2&&f.emptyMotionId(3)&&f.reviewing;
   assert !f.confirmMotionReplacement(4)&&!f.add()&&!f.chooseEmpty(4)&&!f.chooseEmpty(0);
   ops=w.tg.ops;
   u.addMotion(first,first.revision,3);u.addMotion(f,f.revision-1,3);
   assert w.tg.ops==ops&&u.choosing(f);
   if(scenario==6){w.tg.level=29;u.addMotion(f,f.revision,2);assert !u.active()&&w.tg.ops==ops;continue;}
   int target=scenario==8?3:2;
   u.addMotion(f,f.revision,target);u.addMotion(f,f.revision,3);
   assert w.tg.ops==ops+1&&Arrays.equals(w.tg.last,new byte[]{14,2});
   reply(scenario==7?changed:gaps);
   if(scenario==7){assert !u.active()&&!f.removeSent&&f.openCode<0;continue;}
   assert f.target==target&&!f.removeSent&&w.tg.last[2]==1&&w.tg.last[7]==1;
   assert A9504.buffer(w.tg.last).getInt(3)==target&&A9504.buffer(w.tg.last).getInt(8)==compact.length;
   if(scenario==8){
    ops=w.tg.ops;ok(6);assert f.offset==0&&w.tg.ops==ops&&!u.active()&&u.canReview(u.request);continue;
   }
   assert stream(f,compact,false)==compact.length;ok(1);w.fire(u.settle);reply(profile);
   reply(collision);w.fire(u.settle);reply(collision);
   assert !u.active()&&u.status.contains("ID 2 listed")&&!f.removeSent&&!w.busy;
   assert w.syncPrefs.getString("motionDeclined","").equals("0");
  }
  System.out.println("OPEN 6 on empty ID 3, old report, fresh lists, compact retry, stale and occupied IDs passed");
 }
 public static void main(String[] args)throws Exception{
  A9504 p=args.length==0?null:new A9504(Files.readAllBytes(Paths.get(args[0])));
  byte[] first=A9504.motion((p==null?MotionFixture.still(true):p.faces[6]),RepeatInstallTest::pixels);
  byte[] next=A9504.motion((p==null?MotionFixture.still(false):p.faces[2]),k->RepeatInstallTest.pixels(9-k));
  manager(next,A9504.motion(MotionFixture.still(false),RepeatInstallTest::pixels,null,A9504.Timing.COMPACT));
  refusedEmpty(next,A9504.motion(MotionFixture.still(false),RepeatInstallTest::pixels,null,A9504.Timing.COMPACT));
  w=new WatchLink();u=new DialUpload(w);
  u.start((p==null?MotionFixture.still(false):p.faces[2]),52);assert !w.busy&&w.tg.ops==0;
  u.start(first,2);assert !w.busy&&!u.active()&&w.tg.ops==0;
  byte[] crown=A9504.motion(A9504.clock(p==null?MotionFixture.withDigits(true):p.faces[6],-1,Regulator::pixels),RepeatInstallTest::pixels);
  u.start(crown,51);assert !w.busy&&!u.active()&&w.tg.ops==0;
  u.start(crown,3);assert u.active()&&u.animation==3&&u.prepared==crown;
  u.stop("Cancelled before any file or slot command");
  w=new WatchLink();u=new DialUpload(w);
  CrownFace original=CrownFace.inspect(CrownFaceTest.fixture());
  byte[] classic=original.animate(RepeatInstallTest.pixels(0),new int[262*262],RepeatInstallTest::pixels);
  u.start(classic,5);assert !w.busy&&!u.active()&&w.tg.ops==0;
  u.start(classic,51,null,original);assert !w.busy&&!u.active()&&w.tg.ops==0;
  u.start(first,5,null,original);assert !w.busy&&!u.active()&&w.tg.ops==0;
  u.start(crown,5,null,original);assert !w.busy&&!u.active()&&w.tg.ops==0;
  run(classic,false,false,original);run(classic,true,false,original);
  w=new WatchLink();u=new DialUpload(w);
  byte[] photo=MotionFixture.still(false);
  u.start(photo,-1,"tiny");u.negotiated(185,0);reply(profile);reply(clean);
  DialFlow session=u.flow;
  assert u.choosing(session)&&session.photoTarget(4);
  u.selectPhoto(session,session.revision-1,4,true);assert u.choosing(session);
  u.selectPhoto(session,session.revision,4,true);reply(clean);
  assert w.tg.last[2]==2;ok(1);reply(ActiveSlotTest.list(1,3,2,1,3,1));
  assert !w.busy&&!u.active()&&session.offset==0&&u.status.contains("removed");
  u.start(photo,-1,"tiny");u.leavePanel(photo);reply(profile);
  assert !w.busy&&!u.active();
  u.start(photo,-1,"tiny");reply(profile);reply(clean);
  u.leavePanel(photo.clone());assert u.active();u.leavePanel(photo);
  assert !w.busy&&!u.active()&&w.timers.isEmpty();
  int tests=0;
  for(boolean replace:new boolean[]{false,true})for(boolean stacked:new boolean[]{true,false})
   for(boolean missing:new boolean[]{false,true})for(int tint:new int[]{-1,0xffd5baff,0xffa7f3d0,0xffffbe96,0xff99dcff,0xffffb3cd}){
    testPhoto(replace,stacked,missing,tint);tests++;
   }
  System.out.println("Full simulated photo transfers passed "+tests+" scenarios, including a missing listing after FINISH");
  run(first,false,false);run(next,true,false);
  byte[] full=ActiveSlotTest.list(1,3,2,1,3,1,4,13,5,1);
  byte[] updated=ActiveSlotTest.list(1,7,2,1,3,1,4,13,5,1);
  selected(first,51,1,full,ActiveSlotTest.list(4,13,3,1,5,1,1,1,2,3),updated);
  // The reported watch had an active animation in 3 and an ordinary face in 2.
  byte[] wrist=ActiveSlotTest.list(2,1,4,1,1,1,5,1,3,7);
  byte[] switched=ActiveSlotTest.list(3,5,5,1,4,1,1,1,2,3);
  byte[] shortList=ActiveSlotTest.list(4,1,1,1,5,1,3,7);
  byte[] inactive=ActiveSlotTest.list(5,3,3,5,4,1,1,1);
  byte[] gaps=ActiveSlotTest.list(1,1,4,1,5,3);
  selected(next,52,3,wrist,switched,wrist);
  selected(first,51,3,shortList,inactive,shortList);
  // No action, a stale button, an invalid ID and an expired session cannot remove anything.
  for(int mode=0;mode<5;mode++){
   u.start(next,52);reply(profile);reply(wrist);
   DialFlow locked=u.flow;int operations=w.tg.ops;
   assert locked.motionPin==3;
   if(mode==0)u.refreshMotion(locked,locked.revision,0);
   if(mode==1)u.replaceMotion(locked,locked.revision,2);
   if(mode==2)u.replace(locked,-1);
   if(mode==3)w.fire(u.timeout);
   if(mode==4)u.stop("Cancelled");
   assert !u.active()&&!locked.removeSent&&w.tg.ops==operations&&!w.busy&&w.timers.isEmpty();
  }
  // Already switched before the app opens, with 2 missing and 3 inactive.
  u.start(next,52);reply(profile);reply(inactive);
  DialFlow locked=u.flow;
  assert locked.motionPin==3&&locked.unusedId()==2&&locked.motionAddition()==0&&!locked.add();
  assert !locked.confirmMotionReplacement(2)&&!locked.confirmMotionReplacement(4);
  release(locked,3,inactive,gaps,false);
  int writes=w.tg.ops;ok(6);
  assert !u.active()&&!w.busy&&w.timers.isEmpty()&&w.tg.ops==writes&&locked.offset==0;
  assert u.status.contains("empty ID 3 (code 6)")&&u.status.contains("Do not delete another face");
  assert w.syncPrefs.getString("motionVacancy","").equals("3");
  u.inspect();reply(profile);reply(gaps);w.fire(u.settle);reply(gaps);
  assert !u.active()&&u.status.contains("Empty ID 2")&&u.status.contains("Empty ID 3");
  // Retry with two holes can only use the released ID. No second removal.
  u=new DialUpload(w);u.start(next,52);u.negotiated(185,0);reply(profile);reply(gaps);
  locked=u.flow;
  assert locked.motionPin==0&&locked.motionAddition()==3&&!locked.confirmMotionReplacement(4);
  u.replace(locked,-1);reply(gaps);
  assert !locked.removeSent&&locked.target==3&&w.tg.last[2]==1&&A9504.buffer(w.tg.last).getInt(3)==3;
  assert stream(locked,next,false)==next.length;ok(1);w.fire(u.settle);reply(profile);
  reply(shortList);w.fire(u.settle);reply(shortList);
  assert !u.active()&&u.status.contains("ID 3 listed")&&w.syncPrefs.getString("motionVacancy","").equals("0");
  u.inspect();reply(profile);reply(shortList);w.fire(u.settle);reply(shortList);
  assert !u.active()&&u.status.contains("Animation ID 3")&&u.status.contains("Empty ID 2");
  System.out.println("5/5 and 4/5 ID 3 locked, stale actions, code 6, two gaps and same-ID recovery passed");
  byte[] ordinary=ActiveSlotTest.list(1,1,2,1,3,1,4,13,5,3);
  selected(first,51,5,ordinary,full,active);
  System.out.println("Full watch, three selected IDs and repeated transfers passed");
  u.start(next,52);reply(profile);reply(ordinary);DialFlow last=u.flow;
  u.refreshMotion(last,last.revision,5);reply(full);
  u.replaceMotion(last,last.revision,5);reply(full);
  assert last.stage==DialFlow.Stage.REMOVE;ok(1);
  Runnable pending=u.settle;int before=w.tg.ops;
  u.disconnected();pending.run();
  assert !u.active()&&w.timers.isEmpty()&&w.tg.ops==before&&last.openCode<0&&!last.removed;
  System.out.println("Disconnect during slot release cancels further writes");
  run(next,true,true);
  assert !w.busy&&w.timers.isEmpty()&&u.check()!=null;
  u.disconnected();assert u.check()==null&&u.mtu==0;
  System.out.println("Two uploads on one service, early/late replies, still guard, dropped final ACK and reconnect all passed");
 }
}
""",
}
with TemporaryDirectory() as tmp:
    folder = Path(tmp)
    for name, source in stubs.items():
        f = folder / name
        f.parent.mkdir(exist_ok=True, parents=True)
        f.write_text(source)
    files = ["A9504.java", "CrownFace.java", "OfflineFace.java", "Regulator.java", "DialFlow.java", "DialUpload.java", "FaceIndex.java", "DialFile.java",
             "tests/MotionFixture.java", "tests/CrownFaceTest.java", "tests/MotionTransferTest.java", "tests/ActiveSlotTest.java",
             "tests/DialTest.java", "tests/RepeatInstallTest.java"]
    run(["java", "-m", "jdk.compiler/com.sun.tools.javac.Main", "-encoding", "UTF-8", "-d", tmp,
         *[str(root / f) for f in files], *stubs], cwd=tmp, check=True)
    run(["java", "-ea", "-cp", tmp, "in.aurawear.lab.Simulate", *[str(Path(f).resolve()) for f in sys.argv[1:]]], cwd=tmp, check=True)
