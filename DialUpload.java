package in.aurawear.lab;

import android.bluetooth.*;
import android.os.SystemClock;

/** Owned by the active service. No activity references or automatic retries. */
final class DialUpload {
 final WatchLink link;
 final Runnable timeout=()->timedOut();
 boolean fileReady;
 Runnable settle;
 boolean reconnectRequired;
 void timedOut(){
  if(choosing(flow)){stop("Selection expired • no transfer");return;}
  String stage=flow==null?"MTU":flow.stage.toString();
  String info="";
  if(flow!=null&&flow.fileChannel()){
   info="\nTX 27F6 · "+(flow.writing?"write callback missing":"write completed")+" · MTU "+mtu+
     "\nRX "+flow.notifications+" · last "+flow.lastRx+" · file "+flow.fileRx;
  }
  if(flow!=null&&flow.lastData()&&!flow.writing)stage="DATA • Final batch unconfirmed • verification did not start";
  stop(stage+" • No reply"+info+"\nWait for the normal watch screen, then reconnect.");
 }
 DialFlow flow;
 byte[] prepared;
 String status="No transfer yet";
 int mtu,tx;
 long started,readAt;
 boolean inspecting,secondRead;
 DialFlow completed;
 int animation=-1;
 CrownFace crown;
 int request,refused;
 boolean review,removing,automatic,verifiedInstall;
 DialFlow lastRead,selectedFrom;
 int selectedKey;
 String artwork;
 // This reference is live for one connection only. Never restore it from disk.
 void acceptList(DialFlow result){
  lastRead=FaceIndex.checked(result)?result:null;
  readAt=lastRead==null?0:SystemClock.elapsedRealtime();
  if(lastRead!=null)FaceIndex.save(link.syncPrefs,lastRead);
 }
 boolean deleteFace(DialFlow prior,int key){
  if(prior==null||prior!=lastRead||!prior.canManage(key)||check()!=null||mtu<41)return false;
  flow=DialFlow.deletion(prior,key);
  request++;automatic=verifiedInstall=false;refused=0;review=panel=abandoned=inspecting=secondRead=fileReady=false;
  lastRead=selectedFrom=null;selectedKey=0;thumbnail=artwork=null;animation=-1;
  started=SystemClock.elapsedRealtime();removing=link.busy=true;
  pump();return true;
 }
 // A gallery replacement is pinned to the row the user saw. Even the first
 // list must still agree before a replacement can be offered for confirmation.
 void install(byte[] data,int id,String photo,CrownFace donor,boolean compact,
              String preview,DialFlow selected,int key){
  if(active())return;
  if(selected!=null&&(compact||selected!=lastRead||!selected.canManage(key))){
   status="Selection expired. Refresh My Watch faces.";return;
  }
  start(data,id,photo,donor,compact);
  if(active()){
   artwork=preview;selectedFrom=selected;selectedKey=key;automatic=selected==null&&photo==null;
  }
 }
 // Only the foreground install action may consume this once, after LIST.
 // This routine has no way to select an occupied face or issue REMOVE.
 boolean addIfFree(DialFlow f,int token){
  if(!automatic||token!=request||!choosing(f)||selectedFrom!=null||panel||
     f.confirmedChoice||f.waiting()||f.removeSent||!f.validMotionList())return false;
  automatic=false;
  if(f.motion){
   int free=f.suggestedId();
   if(free==0||!f.emptyMotionId(free)||(!review&&free==f.declinedId))return false;
   addMotion(f,f.revision,free);
  }else{
   if(f.hasPhoto()||!f.room()||f.unusedId()==0)return false;
   replace(f,-1);
  }
  return true;
 }
 boolean matchesSelection(DialFlow next){
  if(selectedFrom==null)return true;
  return next.slots==selectedFrom.slots&&next.validMotionList()&&
    selectedFrom.difference(next.inventory,next.installed)==null&&
    (next.motion?next.motionPin==selectedKey&&next.removableMotionTarget(next.indexOf(selectedKey)):
     next.photoPanel&&next.photoTarget(selectedKey));
 }
 boolean canReview(int token){
  return refused>0&&request==token&&!active()&&!reconnectRequired;
 }
 // Only a hint for displaying the last refused ID after a 0.1.72 upgrade.
 // Never infer vacancy, replacement permission or a retry from a report.
 static int priorRefusal(String report){
  java.util.regex.Matcher match=java.util.regex.Pattern.compile(
   "(?:^|\\n)OPEN • Watch declined empty ID ([1-9]|1[0-5]) \\(code 6\\)\\. No animation data sent\\.").matcher(report);
  return match.find()?Integer.parseInt(match.group(1)):0;
 }
 void record(String result,int id){
  if(link.syncPrefs==null)return;
  String report=java.time.LocalDateTime.now().withNano(0).toString().replace('T',' ')+
   (id>=0?" · "+Signature.names[id]+(id<50?(crown!=null?" · Classic":" · Four dials"):""):"")+"\n"+result;
  android.content.SharedPreferences.Editor edit=link.syncPrefs.edit().putString("dialReport",report);
  if(id>=0)edit.putString("dialMotionReport",report);
  edit.apply();
 }
 void saveReport(String result){record(result,animation);}
 void checkInstall(){
  completed=flow;
  link.h.removeCallbacks(timeout);
  status="Transfer complete • installation unconfirmed. Waiting to check the face list…";
  saveReport(status+"\n"+completed.receipt());
  DialFlow expected=completed;
  settle=()->{
   if(completed!=expected||flow!=expected)return;
   settle=null;
   if(!link.compatible()){stop("Connection changed • installation unconfirmed");return;}
   inspecting=true;flow=new DialFlow();
   // Recheck a motion listing after the watch has had time to unpack it.
   flow.doubleCheck=true;secondRead=false;pump();
  };
  link.h.postDelayed(settle,12000);
 }
 boolean active(){return inspecting||removing||prepared!=null;}
 DialUpload(WatchLink owner){link=owner;}
 String check(){return check(false);}
 String check(boolean readOnly){
  if(active())return "A dial transfer is running";
  if(!readOnly&&reconnectRequired)return "Wait for the normal watch screen, then reconnect before sending again";
  if(!link.compatible())return "Connect and pair an Optimus 2 Pro first";
  if(!readOnly&&!link.tg.fileSubscribed)return "File notifications unavailable • reconnect before sending";
  if(!link.tg.available()||link.tg.locating||link.probe!=null)return "Finish the current watch task first";
  if(!readOnly&&(link.tg.level<30||link.tg.level>100))return "Refresh watch status and charge to at least 30%";
  try{
   if(link.watch.getBondState()!=BluetoothDevice.BOND_BONDED)return "Pair in Android first";
   BluetoothGattService s=link.gatt.getService(TgSession.uuid(0x27f0));
   for(int id:(readOnly?new int[]{0x27f1}:new int[]{0x27f1,0x27f6}))
    if((s.getCharacteristic(TgSession.uuid(id)).getProperties()&4)==0)return "Dial channel unavailable";
  }catch(RuntimeException e){return "Check Bluetooth access and reconnect";}
  return null;
 }
 void inspect(){start(null,-1);}
 boolean panel,abandoned;
 String thumbnail;
 void start(byte[] data,int expectedAnimation){start(data,expectedAnimation,null);}
 void start(byte[] data,int expectedAnimation,String preview){start(data,expectedAnimation,preview,null);}
 void start(byte[] data,int expectedAnimation,String preview,CrownFace donor){
  start(data,expectedAnimation,preview,donor,false);
 }
 void start(byte[] data,int expectedAnimation,String preview,CrownFace donor,boolean reviewSlots){
  if(active())return;
  if(reviewSlots&&(refused==0||expectedAnimation<0||data==null||!A9504.isMotion(data)||
      A9504.timing(data)!=A9504.Timing.COMPACT)){
   status="Slot review expired. Open the animation again.";return;
  }
  if(expectedAnimation< -1||expectedAnimation>=Signature.names.length||donor!=null&&(expectedAnimation<0||expectedAnimation>=50||preview!=null)||
     expectedAnimation>=0&&((expectedAnimation<50&&donor==null)!=Regulator.matches(data))||
     (expectedAnimation>=0)!=(data!=null&&A9504.isMotion(data))){
   status="Wrong face type • nothing sent";return;
  }
  if(preview!=null&&(expectedAnimation!=-1||data==null||data.length<8||data[0]!=87||data[1]!=70)){
   status="Invalid custom photo";return;
  }
  if(donor!=null)try{A9504.check(data,donor);}
  catch(IllegalArgumentException invalid){status="Classic layers changed • nothing sent";return;}
  crown=donor;animation=expectedAnimation;
  String why=check(data==null);
  if(why!=null){if(!active())status=why;return;}
  automatic=verifiedInstall=false;lastRead=selectedFrom=null;selectedKey=0;artwork=preview;
  request++;review=reviewSlots;
  if(!review)refused=0;
  thumbnail=preview;panel=preview!=null;abandoned=false;
  secondRead=false;inspecting=data==null;fileReady=false;link.busy=true;prepared=data;started=SystemClock.elapsedRealtime();
  status="Checking Bluetooth packet size…";
  if(mtu>=41){begin();return;}
  arm(12000);
  try{if(link.gatt.requestMtu(247))return;}catch(RuntimeException ignored){}
  stop("Bluetooth busy • try again");
 }
 void negotiated(int size,int code){
  if(!active()||flow!=null)return;
  if(code!=0||size<41){stop("Bluetooth packets too small for file verification");return;}
  mtu=size;begin();
 }
 void begin(){
  try{flow=inspecting?new DialFlow():new DialFlow(prepared,mtu,crown);}
  catch(IllegalArgumentException e){stop("Invalid face package • nothing sent");return;}
  if(flow.motion&&link.syncPrefs!=null){
   // Per watch. This is a preference among empty IDs only, never consent.
   try{flow.retryVacancy=Integer.parseInt(link.syncPrefs.getString("motionVacancy","0"));}
   catch(NumberFormatException ignored){flow.retryVacancy=0;}
   String hint=link.syncPrefs.getString("motionDeclined",null);
   if(hint==null)flow.declinedId=priorRefusal(link.syncPrefs.getString("dialMotionReport",""));
   else try{flow.declinedId=Integer.parseInt(hint);}catch(NumberFormatException ignored){}
  }
  if(review)flow.declinedId=refused;
  refused=0;
  flow.photoPanel=panel;flow.reviewing=review;flow.doubleCheck=inspecting||review;
  flow.freeOnly=inspecting||review||prepared.length<8||prepared[0]!=87||prepared[1]!=70;
  pump();
 }
 void arm(int ms){
  link.h.removeCallbacks(timeout);link.h.postDelayed(timeout,ms);
 }
 boolean choosing(DialFlow expected){
  return expected!=null&&flow==expected&&flow.stage==DialFlow.Stage.CHOOSE;
 }
 void leavePanel(byte[] owner){
  if(!panel||owner==null||prepared!=owner||completed!=null||flow!=null&&flow.confirmedChoice)return;
  abandoned=true;
  if(choosing(flow))stop("Selection cancelled • watch unchanged");
 }
 void selectPhoto(DialFlow expected,int revision,int key,boolean erase){
  if(!panel||abandoned||!choosing(expected)||flow.revision!=revision)return;
  if(!link.compatible()||link.tg.level<30||link.tg.level>100||!flow.choosePhoto(key,erase)){
   stop("Slot or battery changed • no transfer");return;
  }
  pump();
 }
 void replace(DialFlow expected,int slot){
  if(panel)return;
  if(!choosing(expected))return;
  if(!link.compatible()||link.tg.level<30||link.tg.level>100||!(slot==-1?flow.add():flow.choose(slot))){
   stop("Could not verify slot or battery • no transfer");return;
  }
  pump();
 }
 void refreshMotion(DialFlow expected,int revision,int pin){
  if(!choosing(expected)||!expected.motion||expected.revision!=revision)return;
  if(!link.compatible()||!expected.refreshMotion(pin)){stop("Watch or slot changed • no transfer");return;}
  pump();
 }
 void replaceMotion(DialFlow expected,int revision,int key){
  if(!choosing(expected)||!expected.motion||expected.revision!=revision)return;
  if(!link.compatible()||link.tg.level<30||link.tg.level>100||!expected.confirmMotionReplacement(key)){
   stop("Selection or battery changed • no transfer");return;
  }
  pump();
 }
 void addMotion(DialFlow expected,int revision,int key){
  if(!choosing(expected)||!expected.motion||expected.revision!=revision)return;
  if(!link.compatible()||link.tg.level<30||link.tg.level>100||!expected.chooseEmpty(key)){
   stop("Empty ID or battery changed • no transfer");return;
  }
  pump();
 }
 void replaceFlaggedPhoto(DialFlow expected,int revision,int key){
  if(!choosing(expected)||expected.revision!=revision||!expected.motion||review)return;
  if(!link.compatible()||link.tg.level<30||link.tg.level>100||!expected.confirmFlaggedPhoto(key)){
   stop("Photo or battery changed • no transfer");return;
  }
  pump();
 }
 // The watch needs time to commit removal. An acknowledgement alone is
 // insufficient. Read the list after settling and prove the specific vacancy.
 static final int RELEASE_WAIT_MS=3000;
 boolean releaseReady;
 boolean waitForRelease(){
  if((!flow.motion&&!removing)||flow.stage!=DialFlow.Stage.LIST||!flow.removeSent||flow.removeCode!=1)return false;
  if(releaseReady){releaseReady=false;return false;}
  if(settle!=null)return true;
  link.h.removeCallbacks(timeout);
  DialFlow expected=flow;
  status="Checking the watch after removal…";
  settle=()->{
   if(flow!=expected||expected.stage!=DialFlow.Stage.LIST)return;
   settle=null;
   if(!link.compatible()){stop("Disconnected after removal. Check the watch before retrying.");return;}
   releaseReady=true;pump();
  };
  link.h.postDelayed(settle,RELEASE_WAIT_MS);
  return true;
 }
 void pump(){
  if(flow==null)return;
  if(abandoned&&!flow.writing&&!flow.waitReply){stop("Selection cancelled • watch unchanged");return;}
  if(choosing(flow)&&!matchesSelection(flow)){
   stop("That face changed. Refresh My Watch faces. Nothing removed.");return;
  }
  if(choosing(flow)&&flow.waiting()){
   link.h.removeCallbacks(timeout);
   if(settle!=null)return;
   DialFlow expected=flow;
   status="Photo still active • check "+flow.checks+"/20";
   if(flow.checks>=20){stop("Photo still active after 20 checks. Use Save for Fastrack in the preview. No changes made.");return;}
   settle=()->{
    if(flow!=expected)return;
    settle=null;
    if(!link.compatible()||!expected.refreshPhoto()){stop("Face check stopped • no changes");return;}
    pump();
   };
   link.h.postDelayed(settle,3000);return;
  }
  if(choosing(flow)){
   status="Watch faces · "+flow.installed+" / "+flow.slots;
   arm(90000);return;
  }
  if(flow.ended()){
   if(completed!=null){
    if(flow==completed)return;
    acceptList(flow);
    boolean verified=verifiedInstall=FaceIndex.matches(completed,flow);
    if(verified)FaceIndex.installed(link.syncPrefs,completed,flow,animation,artwork);
    String result=flow.error==null?flow.compare(completed):"List unavailable • installation unconfirmed";
    if(!verified&&flow.error==null&&!completed.motion)
     result="Photo not confirmed. Refresh My Watch faces and check the watch.";
    if(completed.motion&&flow.inventory!=null){
     result+="\nAfter • "+flow.slotTrace();
     if(link.syncPrefs!=null&&verified)
      link.syncPrefs.edit().putString("motionVacancy","0").putString("motionDeclined","0").apply();
    }
    stop(result);return;
   }
   if(inspecting){
    acceptList(flow);
    String previous=link.syncPrefs==null?"":link.syncPrefs.getString("dialLastTarget","");
    stop(flow.error!=null?flow.error:flow.checkResult+"\n"+flow.report()+"\n"+flow.slotTrace()+
       (previous.isEmpty()?"":"\n\nPrevious request · "+previous)+"\n\nRead only • no faces changed");
    return;
   }
   if(flow.error==null&&flow.deleteOnly){
    stop("Face removed • checked on watch • no upload");return;
   }
   if(flow.error==null&&flow.motion&&(flow.confirmed!=flow.file.length||flow.verifyCode!=0||flow.finishCode!=1)){
    stop("Incomplete animation • installation not confirmed");return;
   }
   if(flow.error==null){checkInstall();return;}
   if(flow.checking33){stop(flow.error);return;}
   if(flow.error.startsWith("LIST •")&&!flow.removeSent){stop(flow.error+"\nNo changes made");return;}
   if(flow.motion&&flow.openCode>=0&&flow.openCode!=1){
    if(flow.openCode==6&&flow.offset==0&&flow.confirmed==0){
     refused=flow.target;
     if(link.syncPrefs!=null)link.syncPrefs.edit().putString("motionDeclined",Integer.toString(refused)).apply();
    }
    stop(flow.error);return;
   }
   if(flow.motion&&flow.finishCode>=0){stop(flow.error+" • motion install declined. No retry.");return;}
   stop(flow.error+flow.detail()+" • MTU "+mtu+(flow.stage==DialFlow.Stage.FAILED&&flow.error.startsWith("OPEN • watch code")?" • request declined, no file data sent":" • reconnect before retrying"));return;
  }
  if(SystemClock.elapsedRealtime()-started>600000){stop("Transfer exceeded ten minutes");return;}
  if(flow.writing||flow.waitReply)return;
  if(!link.compatible()){stop("Watch connection changed");return;}
  if(waitForRelease())return;
  if(!secondRead&&flow.doubleCheck&&flow.inventory!=null&&flow.stage==DialFlow.Stage.LIST){
   if(settle!=null)return;

   link.h.removeCallbacks(timeout);
   DialFlow expected=flow;
   status=completed!=null?"Confirming the installed face…":"First list received • checking again in 3 seconds…";
   settle=()->{
    if(flow!=expected)return;
    settle=null;

    secondRead=true;
    pump();
   };
   link.h.postDelayed(settle,3000);return;
  }
  if(flow.stage==DialFlow.Stage.FILE&&!fileReady){
   // Let the watch enter its receive screen before the single file header.
   if(settle!=null)return;
   link.h.removeCallbacks(timeout);
   status="Watch accepted • preparing file transfer…";
   DialFlow expected=flow;
   settle=()->{
    if(flow!=expected||expected.stage!=DialFlow.Stage.FILE)return;
    settle=null;fileReady=true;pump();
   };
   link.h.postDelayed(settle,900);
   return;
  }
  if(flow.stage==DialFlow.Stage.REMOVE||flow.stage==DialFlow.Stage.OPEN){
   if(flow.motion&&flow.removed&&flow.vacantTarget()&&link.syncPrefs!=null)
    link.syncPrefs.edit().putString("motionVacancy",Integer.toString(flow.target)).apply();
   if(link.tg.level<30||link.tg.level>100){stop("Check battery • replacement cancelled");return;}
   android.media.AudioManager audio=link.getSystemService(android.media.AudioManager.class);
   if(audio!=null&&audio.getMode()!=android.media.AudioManager.MODE_NORMAL){
    stop("Call or communication audio active. Transfer stopped. Wait for the call to end.");return;
   }
  }
  if(flow.stage==DialFlow.Stage.REMOVE||flow.stage==DialFlow.Stage.OPEN)FaceIndex.forget(link.syncPrefs,flow.target);
  if(link.syncPrefs!=null&&((flow.stage==DialFlow.Stage.REMOVE&&flow.photoIndex()>=0&&flow.id(flow.photoIndex())==flow.target)||
     (flow.stage==DialFlow.Stage.OPEN&&!flow.motion)))link.syncPrefs.edit().putString("lastPhoto","").apply();
  tx=flow.fileChannel()?0x27f6:0x27f1;
  byte[] packet=flow.next();
  if(packet==null){stop(flow.error==null?"Transfer stopped":flow.error);return;}
  if(flow.stage==DialFlow.Stage.OPEN&&flow.target>0){
   saveReport("Started • final result pending\n"+flow.receipt());
   if(flow.motion&&link.syncPrefs!=null)
    link.syncPrefs.edit().putString("dialLastTarget","Animation ID "+flow.target+" • absent from list").apply();
  }
  if(flow.stage==DialFlow.Stage.REMOVE&&flow.replacement>0&&link.syncPrefs!=null){
   saveReport("Removing ID "+flow.replacement+" • check faces before retrying"+(flow.motion?"\n"+flow.receipt():""));
   for(int i=0;i<flow.installed;i++)if(flow.id(i)==flow.replacement)
    link.syncPrefs.edit().putString("dialLastTarget",flow.slotLabel(i)).apply();
  }
  status=inspecting||removing?"Reading watch faces…":flow.stage+"  ·  "+(100*flow.confirmed/prepared.length)+"% confirmed";
  if(flow.waiting())status="Reading active face…";
  if(flow.stage==DialFlow.Stage.REMOVE)status="Removing the selected face…";
  if(flow.stage==DialFlow.Stage.LIST&&flow.removeSent)status=flow.checking33?"REMOVE 33 • checking watch faces…":"Checking the freed slot…";
  if(flow.stage==DialFlow.Stage.FINISH)status="File verified • waiting for install reply";
  if(flow.stage==DialFlow.Stage.FILE)status="FILE • waiting for watch acknowledgement";
  arm(flow.lastData()?45000:flow.stage==DialFlow.Stage.FILE?30000:flow.stage==DialFlow.Stage.FINISH?60000:flow.stage==DialFlow.Stage.VERIFY?30000:15000);
  if(!link.tg.write(tx,packet))stop("Bluetooth write failed at "+flow.stage+" • reconnect");
 }
 void written(BluetoothGattCharacteristic c,int code){
  if(flow==null||!flow.writing||!c.getUuid().equals(TgSession.uuid(tx)))return;
  if(code!=0){stop("Bluetooth write error "+code);return;}
  flow.written();pump();
 }
 boolean incoming(String id,byte[] b){
  if(flow==null||!flow.receive(id,b))return false;
  pump();return true;
 }
 void stop(String reason){
  if(!active())return;
  link.h.removeCallbacks(timeout);
  if(settle!=null){link.h.removeCallbacks(settle);settle=null;}
  if(flow!=null&&((flow.removeSent&&!flow.removed)||flow.fileChannel()||flow.stage==DialFlow.Stage.FINISH||flow.stage==DialFlow.Stage.FAILED&&fileReady))
   reconnectRequired=true;
  if(completed==null&&flow!=null&&!removing&&flow.finishCode!=1){
   if(flow.removed&&(flow.openCode<0||flow.openCode==1))
    reason+="\nID "+flow.target+" was removed. The slot may be empty. Check the watch before retrying.";
   else if(flow.removeSent&&!flow.removed&&!flow.stillListed)
    reason+="\nRemoval of ID "+flow.target+" is unconfirmed. Check the watch before retrying.";
  }
  if(removing){
   if(flow!=null&&flow.removeSent&&!flow.removed&&!flow.stillListed)
    reason+="\nRemoval unconfirmed. Refresh your watch faces before trying again.";
   status=reason;record(status,-1);
  }else if(completed!=null){
   if(completed.motion&&reason.startsWith("Link lost"))reason="Link lost • motion installation unconfirmed. Check the watch before retrying.";
   status=reason+"\n"+completed.receipt()+" · MTU "+mtu;
   saveReport(status);completed=null;
  }else if(!inspecting&&flow!=null&&(fileReady||flow.target>0||flow.motion)){
   status=reason+"\n"+flow.receipt()+" · MTU "+mtu;
   // A cancelled picker must not erase the previous animation transfer report.
   if(flow.motion&&flow.target==0)record(status,-1);else saveReport(status);
  }else{
   status=reason+(inspecting||flow==null?"":" • "+flow.confirmed+" B confirmed");
   if(!inspecting)saveReport(status);
  }
  releaseReady=removing=automatic=false;selectedFrom=null;selectedKey=0;thumbnail=artwork=null;panel=abandoned=false;
  inspecting=false;prepared=null;flow=null;animation=-1;link.busy=false;
 }
 void disconnected(){stop("Link lost • dial not confirmed");mtu=0;reconnectRequired=false;refused=0;lastRead=null;}
}
