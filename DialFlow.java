package in.aurawear.lab;

import java.nio.*;
import java.security.*;
import java.util.*;

/** One outstanding GATT write. Notifications may arrive before its callback. */
final class DialFlow {
 enum Stage {PROFILE,LIST,REMOVE,CHOOSE,OPEN,FILE,WINDOW,DATA,VERIFY,FINISH,DONE,FAILED}
 Stage stage=Stage.PROFILE;
 boolean extended;
 final boolean motion;
 // Protocol 801 uses the low bit for motion and the next for a custom slot.
 // An ordinary WF photo is custom only. Marking it dynamic as well
 // can consume the watch's animation slot. Leave the legacy non-WF path alone.
 int requestType(){return motion?1:file!=null&&file.length>=52&&file[0]==87&&file[1]==70?2:3;}
 boolean photoReplacement(){return !motion&&hasPhoto();}
 int installed=-1,slots,replacement;
 byte[] inventory;
 boolean checking33,stillListed;
 boolean confirmedChoice,freeOnly,removeSent,removed;
 int target;
 // A motion upload must target a vacant ID. Switching faces only changes
 // the active bit. It never makes an occupied slot free or authorises removal.
 int removeCode=-1,unchangedReads;
 byte[] vacancy,firstMotionList;
 int motionPin,revision,retryVacancy,declinedId;
 private int selectedEmpty;
 // A separate, user-initiated review after OPEN 6. It may only add a
 // face to a specific empty ID. It can never inherit removal consent.
 boolean reviewing;
 private int confirmedPhoto;
 int indexOf(int key){
  for(int i=0;i<installed;i++)if(id(i)==key)return i;
  return -1;
 }
 boolean validMotionList(){
  if(!extended||inventory==null||slots<1||installed<0||installed>slots)return false;
  int seen=0,active=0;
  for(int i=0;i<installed;i++){
   int n=id(i),f=flags(i);
   if(n<=0||n>slots||(seen&(1<<n))!=0||(f&~15)!=0)return false;
   seen|=1<<n;
   if((f&2)!=0)active++;
  }
  return active==(installed==0?0:1);
 }
 // Protocol 801 has independent dynamic (4) and custom (8) flags.
 // A custom photo with both bits can count towards the dynamic limit.
 // It must never become an automatic animation replacement candidate.
 boolean animationAt(int i){return (flags(i)&12)==4;}
 boolean dynamicPhoto(int i){return (flags(i)&12)==12;}
 String dynamicWarning(){
  StringBuilder ids=new StringBuilder();
  for(int i=0;i<installed;i++)if(dynamicPhoto(i)){
   if(ids.length()>0)ids.append(", ");
   ids.append(id(i));
  }
  return ids.length()==0?"":"Photo ID "+ids+" has an animation flag. The watch may allow only one animated face.";
 }
 // A normal install may offer an independent review of a single flagged
 // photo after a refusal. A Compact recovery can never enter this path.
 int flaggedPhotoId(){
  if(!motion||reviewing||freeOnly||motionPin!=0||slots-installed!=1||
     !emptyMotionId(declinedId))return 0;
  int i=photoIndex();
  return i>=0&&flags(i)==13?id(i):0;
 }
 boolean confirmFlaggedPhoto(int key){
  if(key<=0||stage!=Stage.CHOOSE||confirmedChoice||removeSent||writing||waitReply||
     key!=flaggedPhotoId())return false;
  confirmedPhoto=target=replacement=key;confirmedChoice=true;stage=Stage.LIST;
  return true;
 }
 boolean hasAnimation(){
  for(int i=0;i<installed;i++)if(animationAt(i))return true;
  return false;
 }
 // Called once per transfer. Never infer a new target from the face the
 // user switches TO. Multiple inactive animations have no unambiguous target.
 int initialMotionTarget(){
  int active=activeFace(),only=0;
  if(active>=0&&animationAt(active))return id(active);
  for(int i=0;i<installed;i++)if(animationAt(i)){
   if(only!=0)return -1;
   only=id(i);
  }
  if(only!=0)return only;
  return room()||active<0?0:id(active);
 }
 boolean removableMotionTarget(int i){
  if(!motion||freeOnly||reviewing||!validMotionList()||i<0||i>=installed||motionPin<=0||id(i)!=motionPin)return false;
  // Bit 0 permits removal. Bit 1 means active. A first install with
  // available space has no destructive path at all.
  return (flags(i)&3)==1&&(animationAt(i)||(!hasAnimation()&&!room()));
 }
 // All picker actions use IDs from a fresh list, never the row number.
 int activeFace(){
  if(!motion||!validMotionList())return -1;
  for(int i=0;i<installed;i++)if((flags(i)&2)!=0)return i;
  return -1;
 }
 String kind(int i){
  return new String[]{"Face","Animation","Custom","Photo"}[flags(i)>>2&3];
 }
 int currentTarget(){
  int i=activeFace();
  return i<0?0:id(i);
 }
 String slotTrace(){return slotTrace(inventory);}
 static String slotTrace(byte[] snapshot){
  if(snapshot==null)return "No slot list received";
  ByteBuffer b=A9504.buffer(snapshot);
  StringBuilder text=new StringBuilder("IDs / flags");
  for(int i=0;i<(snapshot[2]&255);i++)text.append("  ").append(b.getInt(3+5*i)).append('/').append(snapshot[7+5*i]&255);
  return text.toString();
 }
 // Only the explicit, ID-specific delete confirmation can enter this path.
 boolean confirmMotionReplacement(int key){
  if(stage!=Stage.CHOOSE||confirmedChoice||removeSent||writing||waitReply||
     key<=0||!removableMotionTarget(indexOf(key)))return false;
  target=replacement=key;confirmedChoice=true;stage=Stage.LIST;return true;
 }
 boolean validReplacement(){
  if(!confirmedChoice||target<=0||target!=replacement)return false;
  return confirmedPhoto==0?removableMotionTarget(indexOf(target)):
    target==confirmedPhoto&&target==flaggedPhotoId();
 }
 boolean vacantTarget(){
  if(!motion||!extended||!confirmedChoice||target<=0||!validMotionList())return false;
  if(replacement==0)return !removeSent&&target==selectedEmpty&&emptyMotionId(target);
  return validReplacement()&&removeSent&&removeCode==1&&removed&&vacancy!=null&&!checking33;
 }
 boolean refreshMotion(int pin){
  if(!motion||stage!=Stage.CHOOSE||confirmedChoice||removeSent||!validMotionList())return false;
  if(pin<=0||pin!=motionPin||!motionSwitch())return false;
  stage=Stage.LIST;return true;
 }
 // The custom photo screen presents IDs. Never treat the carousel index as a watch ID.
 boolean photoPanel,deleteOnly;
 boolean disposable(int key){
  int i=indexOf(key);
  if(!photoPanel||motion||inspecting()||freeOnly||!validMotionList()||i<0||photoIndex()==-2)return false;
  int f=flags(i);
  return f==5||f==9||f==13; // Inactive, removable, non-stock faces only.
 }
 boolean photoTarget(int key){
  if(!photoPanel||freeOnly||motion||inspecting()||!validMotionList()||key<=0)return false;
  if(indexOf(key)<0)return !hasPhoto()&&key==unusedId();
  return disposable(key)&&eligible(indexOf(key));
 }
 boolean choosePhoto(int key,boolean erase){
  if(stage!=Stage.CHOOSE||confirmedChoice||removeSent||waiting())return false;
  if(erase?!disposable(key):!photoTarget(key))return false;
  if(indexOf(key)<0)return add();
  deleteOnly=erase;target=replacement=key;confirmedChoice=true;
  stage=Stage.LIST;return true;
 }
 boolean motionSwitch(){
  int i=activeFace();return motionPin>0&&i>=0&&id(i)==motionPin;
 }
 int motionAddition(){
  if(!motion||motionPin!=0||!room()||!validMotionList()||hasAnimation())return 0;
  // A failed replacement may leave two holes. Prefer this watch's last
  // released ID only when it is still absent. A hint never permits removal.
  if(retryVacancy>0&&retryVacancy<=slots&&indexOf(retryVacancy)<0)return retryVacancy;
  return unusedId();
 }
 boolean emptyMotionId(int key){
  return motion&&motionPin==0&&room()&&key>0&&key<=slots&&validMotionList()&&
    !hasAnimation()&&indexOf(key)<0;
 }
 // Keep the last refusal visible. It is a hint only, never a source of IDs.
 int suggestedId(){
  int preferred=motionAddition();
  if(preferred!=0&&preferred==declinedId){
   for(int n=1;n<=slots;n++)if(n!=declinedId&&emptyMotionId(n))return n;
  }
  return preferred;
 }
 boolean chooseEmpty(int key){
  if(stage!=Stage.CHOOSE||writing||waitReply||confirmedChoice||removeSent||waiting()||
     !emptyMotionId(key))return false;
  selectedEmpty=target=key;confirmedChoice=true;stage=Stage.LIST;return true;
 }

 // The Optimus allocates positive IDs independently of list order.
 int unusedId(){
  if(!room()||inventory==null)return 0;
  boolean[] seen=new boolean[slots+1];
  int active=0;
  for(int i=0;i<installed;i++){
   if(motion&&(flags(i)&~15)!=0)return 0;
   int value=id(i);
   if(value<1||value>slots||seen[value])return 0;
   seen[value]=true;
   if((flags(i)&2)!=0)active++;
  }
  if(installed>0&&active!=1)return 0;
  for(int n=1;n<=slots;n++)if(!seen[n])return n;
  return 0;
 }
 int openCode=-1,verifyCode=-1,finishCode=-1;
 String receipt(){
  String lock=motion&&firstMotionList!=null?"First • "+slotTrace(firstMotionList)+"\n"+
   (confirmedPhoto>0?"Confirmed photo ID "+confirmedPhoto:motionPin>0?"Locked ID "+motionPin:"No replacement selected")+"\n":"";
  if(motion&&target==0)return "Animation • no transfer started • 0 bytes sent\n"+lock+slotTrace();
  if(deleteOnly)return "Delete ID "+target+(removed?" · removal confirmed":stillListed?" · still listed":removeSent?" · check watch":" · stopped before removal");
  String mode=motion?"Motion · "+A9504.timing(file).count+" frames · type "+requestType()+" · WF "+A9504.buffer(file).getInt(48)+" + "+A9504.timing(file).length+" B\n":"";
  if(motion&&A9504.timing(file)==A9504.Timing.COMPACT)mode+="Compact · "+file.length+" B\n";
  if(reviewing)mode+="Empty-slot review · previous refusal ID "+declinedId+"\n";
  if(motion)mode+=lock+"Confirmed ID "+target+" • "+slotTrace()+"\nWF sum "+Integer.toHexString(A9504.buffer(file).getInt(4))+" · "+(replacement==0?"new slot":"existing slot")+"\n";
  if(motion&&replacement>0){
   mode+="Replace ID "+target+" · REMOVE "+(removeCode<0?"—":removeCode)+" · vacant "+(vacancy==null?"unconfirmed":"verified")+"\n";
   if(vacancy!=null)mode+="Vacant • "+slotTrace(vacancy)+"\n";
  }
  return mode+(checking33?"REMOVE 33 • ":"")+(removeSent?(stillListed?"Face still listed • ":removed?"Removal confirmed • ":"Removal uncertain • check faces before retrying • "):"")+"Target ID "+target+" · Transfer "+confirmed+" / "+file.length+" B · packet "+chunk+" B · batch "+inWindow+"/"+window+" · OPEN "+(openCode<0?"—":openCode)+" · VERIFY "+(verifyCode<0?"—":verifyCode)+" · FINISH "+(finishCode<0?"—":finishCode);
 }
 String compare(DialFlow before){
  if(!inspecting()||stage!=Stage.DONE||before.inventory==null)throw new IllegalStateException();
  String state="No new face confirmed";
  int added=0,newIndex=-1,missing=0;
  Set<Integer> known=new HashSet<>(),now=new HashSet<>();
  for(int i=0;i<before.installed;i++)known.add(before.id(i));
  for(int i=0;i<installed;i++){
   now.add(id(i));
   if(!known.contains(id(i))){added++;newIndex=i;}
  }
  for(int id:known)if(!now.contains(id))missing++;
  if(known.size()!=before.installed||now.size()!=installed)state="Duplicate IDs • result uncertain";
  else if(missing!=0)state="Previously listed IDs missing • do not retry";
  else if(before.motion){
   if(!validMotionList()||slots!=before.slots||checkResult.startsWith("Changed"))
    state="Face list changed during checks • installation unconfirmed";
   else if(before.replacement>0){
    int slot=indexOf(before.target);
    if(added!=0||slot<0||installed!=before.installed)state="Unexpected slot change • check watch before retrying";
    else if(unrelatedChange(before))state="Another slot changed • installation unconfirmed. Check your watch.";
    else state=motionResult(before.target,flags(slot),true);
   }
   else if(added==0)state="Motion ID "+before.target+" absent • install not confirmed. Do not retry.";
   else if(added!=1||id(newIndex)!=before.target)state="Unexpected ID • motion install not confirmed";
   else{
    state=unrelatedChange(before)?"Another slot changed • installation unconfirmed. Check your watch.":motionResult(before.target,flags(newIndex),false);
   }
  }
  else if(before.replacement>0&&before.hasPhoto())state=added==0&&photoIndex()>=0&&id(photoIndex())==before.target?"Photo ID "+before.target+" listed again • verify artwork on watch":"Photo update uncertain • check watch";
  else if(before.replacement>0&&added==0)state="ID "+before.target+" listed again • check the new artwork on the watch";
  else if(added==1&&before.target>0&&id(newIndex)!=before.target)
   state="Unexpected ID "+Integer.toUnsignedString(id(newIndex))+" • target not confirmed";
  else if(added==1&&installed==before.installed+1)state="New listing · "+slotLabel(newIndex)+"\nCheck the actual clock on the watch";
  else if(added!=0)state="List changed • result uncertain";
  return state+"\nFaces "+before.installed+" → "+installed+" / "+slots;
 }
 // The watch may activate the new face during FINISH. Changing another
 // slot's kind is never evidence of a successful replacement.
 boolean unrelatedChange(DialFlow before){
  for(int i=0;i<before.installed;i++){
   int key=before.id(i),j=indexOf(key);
   if(key!=before.target&&(j<0||((flags(j)^before.flags(i))&12)!=0))return true;
  }
  return false;
 }
 static String motionResult(int id,int flags,boolean same){
  String tag=(same?"Same ID ":"ID ")+id+" listed · flags "+flags;
  if((flags&12)!=4||(flags&~15)!=0)
   return "Animation not confirmed. "+tag+" • motion type unconfirmed"+((flags&12)==12?" • watch lists a photo":"")+". No still retry.";
  return tag+((flags&2)==0?" • inactive. Select this face on the watch":" • active")+
   " • check playback and verify the artwork on your wrist.";
 }
 // Delete is an independent operation with no upload buffer. A read-only
 // flow itself can never reach REMOVE, even when its list is still fresh.
 private int deletionCapacity;
 boolean inspecting(){return file==null&&deletionCapacity==0;}
 boolean canManage(int key){
  if(!inspecting()||!doubleCheck||stage!=Stage.DONE||!validMotionList()||
     !(checkResult.equals("Both reads match")||checkResult.equals("Same IDs and status • order changed"))||
     photoIndex()==-2)return false;
  int i=indexOf(key);
  return i>=0&&(flags(i)==5||flags(i)==9||flags(i)==13);
 }
 static DialFlow deletion(DialFlow prior,int key){
  if(prior==null||!prior.canManage(key))throw new IllegalArgumentException("No removable face");
  DialFlow f=new DialFlow();
  f.photoPanel=f.deleteOnly=f.confirmedChoice=true;
  f.deletionCapacity=f.slots=prior.slots;f.installed=prior.installed;
  f.inventory=prior.inventory.clone();f.replacement=f.target=key;
  return f;
 }
 DialFlow(){motion=false;file=null;md5=null;chunk=0;}
 boolean room(){return installed>=0&&slots>installed;}
 // Protocol 801 marks both static and dynamic custom faces with bit 3.
 // Older non-WF files have only the original combined photo marker.
 int photoIndex(){
  int found=-1;
  for(int i=0;i<installed;i++)if(dynamicPhoto(i)||((flags(i)&12)==8&&(inspecting()||motion||deleteOnly||requestType()==2))){
   if(found!=-1)return -2;
   found=i;
  }
  return found;
 }
 int awaitingPhoto,checks;
 boolean waiting(){return awaitingPhoto>0;}
 boolean refreshPhoto(){
  if(!waiting()||stage!=Stage.CHOOSE||confirmedChoice||removeSent||checks>=20)return false;
  checks++;stage=Stage.LIST;return true;
 }
 boolean hasPhoto(){return photoIndex()!=-1;}
 boolean add(){
  if(motion)return !reviewing&&chooseEmpty(motionAddition());
  if(motionPin!=0||waiting()||inspecting()||stage!=Stage.CHOOSE||photoReplacement()||!room())return false;
  target=unusedId();if(target==0)return false;
  confirmedChoice=true;stage=Stage.LIST;return true;
 }
 String summary(){
  if(slots==0||installed>slots)return "Capacity unclear • sending blocked";
  if(photoReplacement()){
   int i=photoIndex();
   if(i<0)return "Multiple photos • sending blocked";
   if((flags(i)&2)!=0)return "Photo active • switch to a built-in face on the watch first";
   return eligible(i)&&(!freeOnly||inspecting())?"Photo ID "+id(i)+" • replacement requires deletion":"Photo unavailable • sending blocked";
  }
  if(motion){
   if(!validMotionList())return "Unclear face IDs or permissions • stopped";
   if(motionPin>0)return kind(indexOf(motionPin))+" ID "+motionPin+(motionSwitch()?" • active":" • ready to review");
   if(suggestedId()>0)return (reviewing?"Both checks match • ":"")+"Choose an empty ID • no deletion";
   if(!room())return "No available slot";
  }
  if(room())return unusedId()==0?"Unclear slot IDs • sending blocked":"Available ID "+unusedId()+" • no replacement needed";
  if(freeOnly&&!inspecting())return "Full • this test requires a free slot";
  for(int i=0;i<installed;i++)if(eligible(i))return "Full • choose a removable face";
  return "Full • no eligible face";
 }
 int id(int index){
  return ByteBuffer.wrap(inventory).order(ByteOrder.LITTLE_ENDIAN).getInt(3+index*5);
 }
 int flags(int index){return inventory[7+index*5]&255;}
 boolean eligible(int index){
  if(motion||!extended||inventory==null||index<0||index>=installed||id(index)<=0||(flags(index)&3)!=1)return false;
  if((flags(index)&~15)!=0||installed>slots||slots==0)return false;
  if(hasPhoto()?photoIndex()!=index:installed!=slots)return false;
  boolean[] seen=new boolean[slots+1];
  int current=0;
  for(int i=0;i<installed;i++){
   if((flags(i)&2)!=0)current++;
   int n=id(i);
   if(n<1||n>slots||seen[n])return false;
   seen[n]=true;
  }
  return current==1;
 }
 String slotLabel(int index){
  int f=flags(index);
  String type=new String[]{"Face","Dynamic","Custom","Photo"}[(f>>2)&3];
  if(motion)return kind(index)+" · ID "+id(index)+(removableMotionTarget(index)?" · removable":" · unavailable");
  return "#"+(index+1)+" · "+type+" · ID "+Integer.toUnsignedString(id(index))+
   ((f&2)!=0?" · active":(f&1)==0?" · protected":eligible(index)?" · removable":" · unavailable");
 }
 String report(){
  StringBuilder out=new StringBuilder("Watch faces · "+installed+" / "+slots);
  if(inspecting()&&validMotionList()&&!checkResult.startsWith("Changed")){
   for(int i=0;i<installed;i++)if(animationAt(i))
    out.append("\nAnimation ID ").append(id(i)).append((flags(i)&2)!=0?" • active":" • inactive");
   for(int key=1;key<=slots;key++)if(indexOf(key)<0)out.append("\nEmpty ID ").append(key);
   for(int i=0;i<installed;i++)if(!animationAt(i))
    out.append("\n").append(kind(i)).append(" ID ").append(id(i)).append((flags(i)&2)!=0?" • active":"");
   if(!dynamicWarning().isEmpty())out.append("\n\n").append(dynamicWarning());
   return out.toString();
  }
  for(int i=0;i<installed;i++)out.append("\n").append(slotLabel(i));
  return out.append("\n\n").append(checkResult.startsWith("Changed")?"Check again before sending":summary()).toString();
 }
 boolean choose(int index){
  if(photoPanel||waiting()||freeOnly||inspecting()||stage!=Stage.CHOOSE||!eligible(index))return false;
  confirmedChoice=true;target=replacement=id(index);
  stage=Stage.LIST; // Read again after the user confirms.
  return true;
 }
 boolean doubleCheck;
 String checkResult="";
 String difference(byte[] fresh,int count){
  if(count!=installed)return "Face count changed from "+installed+" to "+count;
  ByteBuffer b=ByteBuffer.wrap(fresh).order(ByteOrder.LITTLE_ENDIAN);
  boolean[] seen=new boolean[slots+1];
  for(int j=0;j<count;j++){
   int n=b.getInt(3+5*j);
   if(n<1||n>slots||seen[n])return "Invalid or duplicate face ID "+n;
   seen[n]=true;
   int i=0;
   while(i<installed&&id(i)!=n)i++;
   if(i==installed)return "Unexpected face ID "+n;
   int old=flags(i),now=fresh[7+5*j]&255;
   if(now!=old){
    int diff=old^now;
    String why=(diff&2)!=0?((now&2)!=0?"became active":"became inactive"):
      (diff&1)!=0?"removal permission changed":(diff&12)!=0?"type changed":"status changed";
    return "ID "+n+" • "+why+" ("+old+" → "+now+")";
   }
  }
  return null;
 }
 void list(byte[] packet,int count){
  if(count>64||packet.length<3+5*count){fail("invalid dial list");return;}
  // Only the declared five-byte records describe faces. Transport tails may differ between reads.
  byte[] fresh=Arrays.copyOf(packet,3+count*5);
  if(removeSent){
   if(checking33&&count==installed){
    ByteBuffer result=ByteBuffer.wrap(fresh).order(ByteOrder.LITTLE_ENDIAN);
    for(int i=0;i<installed;i++){
     boolean match=false;
     for(int j=0;j<count;j++)if(result.getInt(3+j*5)==id(i)&&(fresh[7+j*5]&255)==flags(i))match=true;
     if(!match){fail("List changed • check watch faces before sending");return;}
    }
    stillListed=true;
    fail("ID "+target+" is still on the watch • "+count+"/"+slots+" faces. No upload. Do not delete another face.");return;
   }
   // A busy watch can still report the old list after acknowledging removal.
   // Only read again when the complete inventory is unchanged. Never re-delete.
   if((motion||deletionCapacity!=0)&&removeCode==1&&!removed&&count==installed&&difference(fresh,count)==null){
    if(++unchangedReads<3){stage=Stage.LIST;return;}
    stillListed=true;fail("ID "+target+" is still listed. Upload stopped. No other face will be removed.");return;
   }
   if(removed||count!=installed-1){fail("Removal not confirmed • check faces");return;}
   ByteBuffer list=ByteBuffer.wrap(fresh).order(ByteOrder.LITTLE_ENDIAN);
   for(int i=0;i<installed;i++){
    if(id(i)==replacement)continue;
    boolean found=false;
    for(int j=0;j<count;j++)
     if(list.getInt(3+j*5)==id(i)&&(fresh[7+j*5]&255)==flags(i))found=true;
    if(!found){fail("Unexpected list after removal • check faces");return;}
   }
   removed=true;
   if(deleteOnly){
    if(removeCode!=1||checking33){fail("Delete not confirmed. Refresh your faces.");return;}
    installed=count;inventory=fresh;revision++;
    if(!validMotionList()||indexOf(target)>=0){fail("Unexpected delete result • inspect watch");return;}
    stage=Stage.DONE;return;
   }
   if(checking33){fail("ID "+target+" is no longer listed • "+count+"/"+slots+" faces. Upload stopped. Check faces before adding without replacement.");return;}
   // Count is exactly one lower and every non-target ID and flag above
   // matched. Keep the original inventory for the post-install comparison.
   if(motion){
    if(removeCode!=1||!validReplacement()){fail("Slot release not confirmed");return;}
    vacancy=fresh;
   }
   stage=Stage.OPEN;return;
  }
  if(confirmedChoice){
   String change=difference(fresh,count);
   if(change!=null){fail(change+" • select again");return;}
   inventory=fresh;
   if(photoPanel&&(deleteOnly?!disposable(target):!photoTarget(target))){fail("Target unavailable");return;}
   if(replacement==0&&(target==0||(motion?!vacantTarget():target!=unusedId()))){fail("Free ID changed • select again");return;}
   if(replacement!=0){
    if(freeOnly||target!=replacement){fail("Selection mismatch • nothing removed");return;}
    if(photoPanel){stage=Stage.REMOVE;return;}
    if(motion){
     if(!validReplacement()){fail("Animation no longer writable • stopped");return;}
     stage=Stage.REMOVE;return;
    }
    for(int i=0;i<installed;i++)if(id(i)==replacement&&eligible(i)){stage=Stage.REMOVE;return;}
    fail("Selection unavailable");return;
   }
   stage=Stage.OPEN;return;
  }
  if(waiting()&&count!=installed){fail("Face count changed • reopen Studio");return;}
  if((inspecting()||reviewing)&&doubleCheck){
   if(inventory==null){installed=count;inventory=fresh;stage=Stage.LIST;return;}
   String change=difference(fresh,count);
   if(reviewing&&change!=null){fail("Slots changed during review. Check watch faces again.");return;}
   checkResult=change!=null?"Changed • "+change:Arrays.equals(inventory,fresh)?"Both reads match":"Same IDs and status • order changed";
  }
  if(motion&&motionPin>0){
   // While waiting, only a change of the active face is expected. Removability
   // can become available on the selected face after it stops being active.
   if(count!=installed){fail("Selection changed • nothing sent");return;}
   ByteBuffer items=ByteBuffer.wrap(fresh).order(ByteOrder.LITTLE_ENDIAN);
   for(int j=0;j<count;j++){
    int key=items.getInt(3+5*j),i=indexOf(key),f=fresh[7+5*j]&255;
    if(i<0||((flags(i)^f)&~(key==motionPin?3:2))!=0){fail("Watch list changed • nothing sent");return;}
   }
  }
  installed=count;inventory=fresh;revision++;
  if(inspecting()){stage=Stage.DONE;return;}
  if(slots==0||count>slots){fail(report());return;}
  if(photoPanel){
   if(motion||freeOnly||!validMotionList()||photoIndex()==-2){fail("Unclear watch face list • nothing changed");return;}
   stage=Stage.CHOOSE;return;
  }
  if(motion){
   if(!validMotionList()){fail(summary());return;}
   if(reviewing&&(!doubleCheck||!room()||hasAnimation())){
    fail("No safe empty slot for this review. Check watch faces. No replacement requested.");return;
   }
   if(firstMotionList==null){
    firstMotionList=fresh;
    int pin=initialMotionTarget();
    if(pin<0){fail("Several animations found. Select the animation on your watch, then start again.");return;}
    if(freeOnly&&pin>0){fail("No available animation slot");return;}
    motionPin=pin;
   }
   if(motionPin>0&&!motionSwitch()&&!removableMotionTarget(indexOf(motionPin))){
    fail("ID "+motionPin+" is protected. No other face will be used.");return;
   }
   stage=Stage.CHOOSE;return;
  }
  if(waiting()&&(photoIndex()<0||id(photoIndex())!=awaitingPhoto)){fail("Photo changed • reopen Studio");return;}
  if(photoReplacement()){
   int photo=photoIndex();
   if(!freeOnly&&extended&&photo>=0&&(flags(photo)&2)!=0&&id(photo)>0&&id(photo)<=slots){
    boolean[] seen=new boolean[slots+1];
    for(int j=0;j<installed;j++){
     int n=id(j);
     if(n<1||n>slots||seen[n]||(j!=photo&&(flags(j)&2)!=0)){fail("Ambiguous watch list");return;}
     seen[n]=true;
    }
    awaitingPhoto=id(photo);stage=Stage.CHOOSE;return;
   }
   if(!freeOnly&&eligible(photo)){awaitingPhoto=0;stage=Stage.CHOOSE;}
   else fail(report());
   return;
  }
  if(room()){if(unusedId()==0)fail(report());else stage=Stage.CHOOSE;return;}
  if(freeOnly){fail("No free slot • no changes made");return;}
  if(count==slots&&extended){
   for(int i=0;i<count;i++)if(eligible(i)){stage=Stage.CHOOSE;return;}
  }
  fail(report()+"\nNo eligible removable face. Switch to a built-in face on the watch before checking again.");
 }
 String detail(){
  return file==null||installed<0?"":" • "+(motion?"motion 16":extended?"photo 16":"short 7")+(replacement==0?"":" • replace ID "+replacement)+" • listed "+installed+" • slot field "+slots+" • "+file.length+" B";
 }
 final byte[] file,md5;
 int chunk;
 // Avoid a partial final ACK window without changing any file bytes.
 // Limit the throughput cost to at most ten bytes per packet.
 static int payload(int length,int max,int packets){
  if(packets<=1||length<=max*packets)return max;
  for(int n=max;n>=Math.max(35,max-10);n--)
   if(((length+n-1)/n)%packets==0)return n;
  return max;
 }
 boolean lastData(){return stage==Stage.DATA&&offset==file.length&&waitReply;}
 int offset,sum,inWindow,window=10,confirmed,tailPackets;
 boolean writing,waitReply;
 byte[] early;
 String error;
 DialFlow(byte[] file,int mtu){this(file,mtu,null);}
 DialFlow(byte[] file,int mtu,CrownFace crown){
  if(mtu<41||file.length==0||file.length>1200000)throw new IllegalArgumentException();
  motion=A9504.isMotion(file);
  if(crown!=null&&!motion)throw new IllegalArgumentException("No Crown stills");
  if(file.length>=2&&file[0]==87&&file[1]==70)A9504.check(file,crown);
  this.file=file;chunk=Math.min(mtu,247)-6;
  try{md5=MessageDigest.getInstance("MD5").digest(file);}
  catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
 }
 static ByteBuffer frame(int n,int group,int sub){
  return ByteBuffer.allocate(n).order(ByteOrder.LITTLE_ENDIAN).put((byte)group).put((byte)sub);
 }
 boolean fileChannel(){return stage==Stage.FILE||stage==Stage.WINDOW||stage==Stage.DATA||stage==Stage.VERIFY;}
 boolean ended(){return stage==Stage.FAILED||stage==Stage.DONE;}
 void fail(String cause){error=stage+" • "+cause;stage=Stage.FAILED;}
 byte[] next(){
  if(writing||waitReply||ended()||stage==Stage.CHOOSE)return null;
  writing=waitReply=true;
  switch(stage){
   case PROFILE:return new byte[]{2,9};
   case LIST:return new byte[]{14,2};
   case REMOVE:
    if(photoPanel&&(!confirmedChoice||replacement!=target||!disposable(target)||(!deleteOnly&&!photoTarget(target)))){
     fail("Photo removal blocked");writing=waitReply=false;return null;
    }
    if(motion&&(removeSent||removed||!validReplacement())){
     fail("Animation removal blocked");writing=waitReply=false;return null;
    }
    removeSent=true;
    return frame(7,3,228).put((byte)2).putInt(replacement).array();
   case OPEN:case FINISH:
    if(motion&&(!vacantTarget()||!A9504.isMotion(file))){
     fail("Animation target not verified");writing=waitReply=false;return null;
    }
    ByteBuffer dial=frame(extended?16:7,3,228).put((byte)(stage==Stage.FINISH?3:1)).putInt(target);
    // A verified vacant ID follows the same add flow as a free slot.
    if(extended)dial.put((byte)requestType()).putInt(file.length).putInt(0);
    return dial.array();
   case FILE:return frame(21,209,1).put((byte)19).putInt(file.length).put((byte)0)
     .put("cfg_res.watch".getBytes(java.nio.charset.StandardCharsets.US_ASCII)).array();
   case WINDOW:return new byte[]{(byte)209,5,10};
   case DATA:
    int remaining=file.length-offset,n=Math.min(chunk,remaining);
    // With an awkward MTU a fixed payload may leave a partial last batch.
    // Spread only that tail over two full windows. Never append padding.
    if(motion&&tailPackets==0&&inWindow==0&&remaining<=2*chunk*window){
     int packets=(remaining+chunk-1)/chunk;
     if(packets%window!=0)tailPackets=((packets+window-1)/window)*window;
    }
    if(tailPackets>0){
     n=(remaining+tailPackets-1)/tailPackets;
     tailPackets--;
    }
    byte[] packet=frame(n+3,209,2).put((byte)0).put(file,offset,n).array();
    for(int j=0;j<n;j++)sum+=file[offset++]&255;
    waitReply=++inWindow>=window||offset==file.length;
    return packet;
   case VERIFY:
    ByteBuffer v=frame(38,209,3).putInt(sum);
    for(byte b:md5)v.put((byte)Character.forDigit((b>>>4)&15,16)).put((byte)Character.forDigit(b&15,16));
    return v.array();
   default:throw new IllegalStateException();
  }
 }
 void written(){
  writing=false;
  if(early!=null){byte[] b=early;early=null;reply(fileChannel(),b);}
 }
 // The file opcode identifies the transfer. Some devices may notify on a
 // different characteristic from the one paired with the write.
 int notifications;
 String lastRx="none",fileRx="none";
 boolean receive(String id,byte[] packet){
  if(!"27F7".equals(id)&&!"27F2".equals(id)&&!"2762".equals(id)&&!"2763".equals(id)&&!"2764".equals(id))return false;
  if(!fileChannel())return "27F2".equals(id)&&reply(false,packet);
  if((stage==Stage.FILE&&!waitReply)||packet==null||packet.length<2)return false;
  notifications++;
  lastRx=id+" ("+packet.length+" B)";
  if((packet[0]&255)!=209)return false;
  fileRx=id+" D1/"+(packet[1]&255);
  return reply(true,packet);
 }
 boolean reply(boolean channel,byte[] b){
  if(ended()||stage==Stage.CHOOSE||b==null||b.length<2||channel!=fileChannel())return false;
  int group=channel?209:stage==Stage.PROFILE?2:stage==Stage.LIST?14:3;
  int cmd=channel?(stage==Stage.FILE?1:stage==Stage.WINDOW?5:stage==Stage.DATA?2:3):stage==Stage.PROFILE?9:stage==Stage.LIST?2:228;
  if((b[0]&255)!=group||(b[1]&255)!=cmd)return false;
  if(!waitReply){fail("unexpected response");return true;}
  if(writing){if(early==null)early=b.clone();else fail("duplicate response");return true;}
  waitReply=false;
  if(b.length<3){fail("short response");return true;}
  int status=b[2]&255;
  switch(stage){
   case PROFILE:
    if(b.length<13){fail("Incomplete capability reply");break;}
    extended=(b[12]&128)!=0;
    slots=status&15;
    if(deletionCapacity!=0&&(!extended||slots!=deletionCapacity)){
     fail("Watch capacity changed. Refresh your faces.");break;
    }
    if(motion&&!extended){fail("Watch did not report extended dial support • nothing sent");break;}
    stage=Stage.LIST;
    break;
   case LIST:
    list(b,status);
    break;
   case REMOVE:
    removeCode=status;
    if(status==33){checking33=true;stage=Stage.LIST;}
    else if(status!=1)fail("watch code "+status+" • stopped before upload");
    else stage=Stage.LIST;
    break;
   case OPEN:case FINISH:
    if(stage==Stage.OPEN)openCode=status;
    if(stage==Stage.FINISH)finishCode=status;
    if(stage==Stage.OPEN&&status!=1&&motion){
     fail("Watch declined empty ID "+target+" (code "+status+"). No animation data sent. "+
       (removed?"ID "+target+" was removed. Check watch faces before retrying. Do not delete another face.":"No face was removed.")+
       (status==6?"\n\n"+(dynamicWarning().isEmpty()?"The watch gave no reason.":dynamicWarning())+
         " Review empty slots before trying again.":""));
    }
    else if(stage==Stage.OPEN&&status!=1&&removed)fail("watch code "+status+" • ID "+target+" removed, upload declined • do not delete another face");
    else if(status!=1)fail("watch code "+status);else stage=stage==Stage.OPEN?Stage.FILE:Stage.DONE;
    break;
   case FILE:case VERIFY:
    if(stage==Stage.VERIFY)verifyCode=status;
    if(status!=0)fail("watch code "+status);else stage=stage==Stage.FILE?Stage.WINDOW:Stage.FINISH;
    break;
   case WINDOW:
    window=status==0?10:status;chunk=payload(file.length,chunk,window);stage=Stage.DATA;break;
   case DATA:
    if(b.length<11||(status!=0&&status!=126)){fail("watch code "+status);break;}
    ByteBuffer ack=ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
    if(ack.getInt(7)!=offset||(status==126?offset!=file.length:ack.getInt(3)!=sum)){
     fail("offset or checksum mismatch");break;
    }
    inWindow=0;confirmed=offset;
    if(offset==file.length)stage=Stage.VERIFY;
    break;
   default:break;
  }
  return true;
 }
}
