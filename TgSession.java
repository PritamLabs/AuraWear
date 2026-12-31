package in.aurawear.lab;
import android.bluetooth.*;
import android.os.*;
import java.util.*;
import static in.aurawear.lab.TgFrames.Request;
final class TgSession {
 final WatchLink owner;
 final BluetoothGatt g;
 final Handler ui=new Handler(Looper.getMainLooper());
 final ArrayDeque<BluetoothGattDescriptor> queue=new ArrayDeque<>();
 BluetoothGattDescriptor pending;
 BluetoothGattCharacteristic tx;
 Request waiting;
 int serial,pair=-1,level=-1,model=-1,protocol=-1,bt=-1;
 boolean active,canBind,ready,blocked,find,afterBind;
 String address,phase="Ready",notes="";
 TgSession(WatchLink w){owner=w;g=w.gatt;}
 static UUID uuid(int code){return UUID.fromString("0000"+Integer.toHexString(code)+"-0000-1000-8000-00805f9b34fb");}
 boolean live(){return owner.tg==this&&owner.gatt==g;}
 void render(){
  if(live()&&!active){
   if(change!=null&&owner.frame==null)dispatchChange();
   else if(resumeMetric>=0&&change==null)resumeHealth();
  }
  if(live()&&WatchLink.screen!=null)WatchLink.screen.showTg();}
 void cancel(){change=null;resumeMetric=-1;ui.removeCallbacksAndMessages(null);active=false;find=false;waiting=null;pending=null;serial++;}
 void finish(String status){
  active=false;phase=status;waiting=null;pending=null;serial++;ui.removeCallbacksAndMessages(null);owner.setupResult(this);render();
 }
 String summary(){
  return phase+"\nBattery  "+(level<0?"Unavailable":level+"%")+"    Watch pairing  "+(pair==1?"Yes":pair==0?"No":"Unknown")+
   (model<0?"":"\nDevice ID "+model+"  •  Protocol "+(protocol<0?"?":protocol)+"  •  BT flag "+(bt<0?"?":bt))+
   (address==null?"":"\nCalling address ends "+address.substring(12)+(address.equals(owner.watch.getAddress())?" • same":" • separate"))+
   (find?"\nFind Phone listener on":"")+notes;
 }
 void begin(){
  if(!live()||active||owner.busy||blocked)return;
  try{
   if(owner.watch.getBondState()!=BluetoothDevice.BOND_BONDED||!Fastrack.matches(owner.watch.getName())){finish("Pair the named watch in Android first");return;}
   active=true;phase="Enabling notifications…";render();
   BluetoothGattService s=g.getService(uuid(0x27f0));
   tx=s==null?null:s.getCharacteristic(uuid(0x27f1));
   if(tx==null||(tx.getProperties()&4)==0){finish("No compatible command channel");return;}
   for(int id:new int[]{0x27f2,0x27f7,0x2762,0x2763,0x2764}){
    BluetoothGattService svc=id>=0x27f0?s:g.getService(uuid(0x2760));
    BluetoothGattCharacteristic ch=svc==null?null:svc.getCharacteristic(uuid(id));
    BluetoothGattDescriptor d=ch==null?null:ch.getDescriptor(uuid(0x2902));
    if(d!=null&&(ch.getProperties()&16)!=0)queue.add(d);
    else if(id==0x27f2){finish("Missing response channel");return;}
   }
   next();
  }catch(RuntimeException ex){finish("Bluetooth permission or link unavailable");}
 }
 void next(){
  while(!queue.isEmpty()){
   BluetoothGattDescriptor d=queue.remove();boolean ok=false;
   try{
    if(g.setCharacteristicNotification(d.getCharacteristic(),true)){
     byte[] value=BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE;
     ok=Build.VERSION.SDK_INT>=33?g.writeDescriptor(d,value)==0:d.setValue(value)&&g.writeDescriptor(d);
    }
   }catch(RuntimeException ignored){}
   if(ok){pending=d;ui.postDelayed(()->{if(live()&&pending==d)finish("Subscription timeout");},7000);return;}
   if(d.getCharacteristic().getUuid().equals(uuid(0x27f2))){finish("Could not subscribe to replies");return;}
  }
  ready=true;send(Request.INFO);
 }
 boolean fileSubscribed;
 void descriptor(BluetoothGattDescriptor d,int status){
  if(pending!=d)return;
  pending=null;
  if(d.getCharacteristic().getUuid().equals(uuid(0x27f7)))fileSubscribed=status==0;
  if(status!=0&&d.getCharacteristic().getUuid().equals(uuid(0x27f2))){finish("Response channel error "+status);return;}
  next();
 }
 void bind(){
  if(WatchProfiles.route(model,protocol)!=WatchProfiles.Route.OPTIMUS||!live()||!canBind||pair!=0||active||owner.busy||blocked)return;
  canBind=false;afterBind=true;active=true;send(Request.PAIR);
 }
 void send(Request request){
  if(!live()||!active)return;
  waiting=request;int stamp=++serial;
  phase=request==Request.PAIR?"Confirm on the watch if prompted":"Reading "+request.name().toLowerCase(Locale.ROOT).replace('_',' ')+"…";render();
  byte[] data=request.bytes();
  boolean sent=false;
  try{
   if(owner.watch.getBondState()!=BluetoothDevice.BOND_BONDED){finish("Android pairing required");return;}
   if(Build.VERSION.SDK_INT>=33)sent=g.writeCharacteristic(tx,data,BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE)==0;
   else{tx.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);sent=tx.setValue(data)&&g.writeCharacteristic(tx);}
  }catch(RuntimeException ignored){}
  if(!sent){finish("Request unavailable • "+request);return;}
  ui.postDelayed(()->{
   if(!live()||stamp!=serial||waiting!=request)return;
   if(request==Request.BATTERY){notes+="\nNo battery reply";completeReads();}
   else finish("No reply • "+request);
  },request==Request.PAIR?30000:8000);
 }
 void later(Request req){
  waiting=null;serial++;ui.postDelayed(()->send(req),400);
 }
 void completeReads(){
  if(pair==1)later(Request.CALL_ADDRESS);
  else finish(canBind?"Watch pairing required":"Status read • pairing unconfirmed");
 }
 final Health data=new Health();
 boolean syncing,locating,polling;
 String syncStatus="Stored readings • tap Sync health",locateStatus="Watch may vibrate or ring";
 // Only store explicit, confirmed edits. They belong to this GATT session.
 static final class Change {
  final WatchSettings option;
  final boolean on;
  final int start,end;
  final long expires=SystemClock.elapsedRealtime()+45000;
  Change(WatchSettings option,boolean on,int start,int end){
   this.option=option;this.on=on;this.start=start;this.end=end;
  }
  String label(){return option==null?"Date & time":option.label;}
 }
 Change change;
 int resumeMetric=-1;
 long manualUntil;
 void editing(){manualUntil=SystemClock.elapsedRealtime()+20000;}
 boolean canEdit(){
  return live()&&ready&&!blocked&&!owner.busy&&change==null&&WatchProfiles.controls(model,protocol,pair)
   &&(!active||syncing||polling||locating||pendingSetting!=null||clockPending);
 }
 boolean requestChange(WatchSettings option,boolean on,int start,int end){
  if(!canEdit())return false;
  editing();
  Change c=change=new Change(option,on,start,end);
  if(!active&&owner.frame==null)dispatchChange();
  else{
   ui.postDelayed(()->{if(change==c)dropChange("Wait expired • not sent");},45000);
   render();
  }
  return true;
 }
 String waitNote(){
  if(change==null)return "";
  String task=syncing?Health.names[data.index]:polling?"battery":locating?"Find My Watch":owner.frame!=null?"alert":"previous command";
  return change.label()+" queued • waiting for "+task;
 }
 void dropChange(String reason){
  if(change==null)return;
  if(change.option==null)clockStatus=reason;else settingStatus=change.label()+" • "+reason;
  change=null;render();
 }
 void dispatchChange(){
  if(change==null||active||owner.frame!=null)return;
  Change c=change;
  if(!live()||blocked||!ready||owner.busy||!WatchProfiles.controls(model,protocol,pair)
    ||SystemClock.elapsedRealtime()>=c.expires){dropChange("Watch unavailable • not sent");return;}
  change=null;editing();
  if(c.option==null)syncClock();else configure(c.option,c.on,c.start,c.end);
 }
 void resumeHealth(){
  int part=resumeMetric;resumeMetric=-1;
  active=syncing=gap=true;int tag=++serial;
  ui.postDelayed(()->{if(live()&&syncing&&tag==serial){gap=false;readPart(part);}},500);
 }
 boolean available(){
  return change==null&&live()&&ready&&!blocked&&!active&&!owner.busy&&owner.frame==null&&WatchProfiles.controls(model,protocol,pair);
 }
 boolean write(int channel,byte[] bytes){
  try{
   if(owner.watch.getBondState()!=BluetoothDevice.BOND_BONDED)return false;
   BluetoothGattCharacteristic dest=g.getService(uuid(0x27f0)).getCharacteristic(uuid(channel));
   if(dest==null||(dest.getProperties()&4)==0)return false;
   if(Build.VERSION.SDK_INT>=33)return g.writeCharacteristic(dest,bytes,1)==0;
   dest.setWriteType(1);return dest.setValue(bytes)&&g.writeCharacteristic(dest);
  }catch(RuntimeException e){return false;}
 }
 void locate(boolean start){
  if(start?!available():!locating||!live())return;
  if(!write(0x27f1,Health.locate(start))){
   locateStatus="Could not send • try again";render();return;
  }
  locating=start;active=start;int tag=++serial;
  locateStatus=start?"Find request sent • check watch":"Stop request sent";
  render();
  if(start)ui.postDelayed(()->{
   if(!live()||serial!=tag||!locating)return;
   boolean sent=write(0x27f1,Health.locate(false));
   locating=active=false;locateStatus=sent?"8 s elapsed • stop sent":"8 s elapsed • stop unconfirmed";render();
  },8000);
 }
 void poll(){
  if(!available())return;
  polling=active=true;int tag=++serial;
  if(!write(0x27f1,Request.BATTERY.bytes())){polling=active=false;return;}
  render();
  ui.postDelayed(()->{if(live()&&tag==serial&&polling){polling=active=false;render();}},6000);
 }
 boolean clockPending;
 String clockStatus="Manual sync • no automatic clock changes";
 void syncClock(){
  if(!available()||locating)return;
  byte[] frame;
  try{frame=WatchClock.encode(java.time.ZonedDateTime.now());}
  catch(IllegalArgumentException e){clockStatus="Check phone date and time zone";render();return;}
  if(!write(0x27f1,frame)){clockStatus="Clock request unavailable";render();return;}
  clockPending=active=true;int token=++serial;
  clockStatus="Waiting for clock reply…";render();
  ui.postDelayed(()->{
   if(!live()||serial!=token||!clockPending)return;
   clockPending=active=false;
   clockStatus="No clock reply • check the watch before retrying";render();
  },6000);
 }
 WatchSettings pendingSetting;
 String settingStatus="Choose a setting to send to the watch";
 void configure(WatchSettings setting,boolean on,int start,int end){
  if(!available())return;
  if(!write(0x27f1,setting.encode(on,start,end))){settingStatus="Could not send • try again";render();return;}
  pendingSetting=setting;active=true;int tag=++serial;
  settingStatus=setting.label+" • waiting for watch";render();
  ui.postDelayed(()->{
   if(!live()||tag!=serial)return;
   settingStatus=setting.label+" • no reply. Check the watch before retrying.";
   pendingSetting=null;active=false;render();
  },6000);
 }
 boolean history,single;
 String channel;
 int fragments,firstFragments;
 void stressHistory(){
  if(!available())return;
  automatic=false;received=firstFragments=0;active=syncing=single=history=true;repeated=false;readPart(4);
 }
 void one(int part){
  if(!available()||part<0||part>=Health.names.length)return;
  automatic=false;received=0;active=syncing=single=true;history=false;readPart(part);
 }
 boolean automatic;
 boolean repeated;
 String fullReport="No full sync in this session";
 final String[] results=new String[Health.names.length];
 int received;
 static final int FULL=(1<<0)|(1<<1)|(1<<2)|(1<<4);
 int requested,missing,readState;
 int nextMetric(int start){
  for(int i=start;i<Health.names.length;i++)if((requested&(1<<i))!=0)return i;
  return -1;
 }
 String missingNames(){
  StringJoiner names=new StringJoiner(", ");
  for(int i=0;i<Health.names.length;i++)if((missing&(1<<i))!=0)names.add(i==0?"Steps":Health.names[i]);
  return names.toString();
 }
 void sync(){sync(false);}
 void sync(boolean fromTimer){sync(fromTimer,FULL);}
 void sync(boolean fromTimer,int mask){
  if(!available()||(mask&FULL)==0)return;
  requested=missing=mask&FULL;
  automatic=fromTimer;received=0;active=syncing=true;history=single=false;
  for(int i=0;i<Health.names.length;i++)if((requested&(1<<i))!=0){
   data.success[i]=false;data.values[i]="Waiting";
  }
  readPart(nextMetric(0));
 }
 void readPart(int part){
  if(!live()||!syncing)return;
  if(part<0){
   active=syncing=false;
   int total=single?1:Integer.bitCount(requested);
   readState=received==total?2:3;
   syncStatus=(single?Health.names[data.index]+" • ":"")+(automatic?"Auto • ":"")+(received==total?"Read complete":received==0?"No valid reply":"Partial read")+" · "+received+"/"+total+" · "+androidTime();
   if(!single){
    fullReport=syncStatus+(missing==0?"":"\nUnavailable · "+missingNames());
    if(automatic)owner.autoFinished(received);
   }
   automatic=false;render();return;
  }
  int tag=++serial;
  syncStatus="Reading "+Health.names[part]+" • "+Integer.bitCount(requested&((1<<(part+1))-1))+"/"+Integer.bitCount(requested);
  if(single)syncStatus="Reading "+Health.names[part]+"…";
  if(history)syncStatus=Health.names[part]+" • checking saved history";
  if(!history){firstFragments=0;repeated=false;}else if(part==4)repeated=false;
  if(repeated)syncStatus="Retrying "+Health.names[part]+"…";
  channel=null;fragments=0;
  owner.seq=owner.seq%65534+1;
  byte[] request=data.request(part,owner.seq,history);
  render();
  if(!write(0x27f6,request)){
   if(part==4&&!repeated){
    repeated=true;gap=true;syncStatus="Stress • waiting for Bluetooth";
    ui.postDelayed(()->{if(live()&&syncing&&serial==tag){gap=false;
     if(!write(0x27f6,request)){data.done("Request unavailable");advance();}
     else waitStored(part,tag);
    }},850);
    return;
   }
   data.done("Request unavailable");advance();return;
  }
  waitStored(part,tag);
 }
 void waitStored(int part,int tag){
  ui.postDelayed(()->{
   if(live()&&syncing&&serial==tag){if((part==2||part==4)&&!history){
    firstFragments=fragments;history=true;gap=true;serial++;ui.postDelayed(()->{if(live()&&syncing&&serial==tag+1){gap=false;readPart(part);}},650);return;
   }
   data.done((part==2||part==4)?Health.names[part]+" • "+(data.packets>0?"incomplete reply":fragments+firstFragments>0?"unmatched or incomplete reply":"no reply on either request")+" • current "+firstFragments+" / history "+fragments+" packets"+(channel==null?"":" on "+channel):data.packets==0?"No matching reply within 12 s":"Incomplete • "+data.packets+" packets");advance();}
  },12000);
 }
 String androidTime(){return new java.text.SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date());}
 boolean gap;
 void advance(){
  if(!data.valid&&!repeated&&(data.index==1||data.index==3)&&
     (data.values[data.index].startsWith("No usable record")||data.values[data.index].startsWith("Incomplete")||
      data.values[data.index].startsWith("No matching reply"))){
   int part=data.index,guard=++serial;
   repeated=true;history=true;gap=true;syncStatus="Empty or partial reply • waiting to retry";render();
   ui.postDelayed(()->{if(live()&&syncing&&serial==guard){gap=false;readPart(part);}},900);
   return;
  }
  if(!data.valid&&!history&&(data.index==2||data.index==4)&&!data.values[data.index].equals("Request unavailable")){
   int part=data.index,guard=++serial;
   firstFragments=fragments;history=true;gap=true;syncStatus="Checking saved "+Health.names[part];render();
   ui.postDelayed(()->{if(live()&&syncing&&serial==guard){gap=false;readPart(part);}},650);
   return;
  }
  results[data.index]=androidTime()+" · "+(data.valid?"Record received":data.values[data.index])+(history?" · retry":"");
  if(data.valid){missing&=~(1<<data.index);received++;owner.saveReading(data.index,data.values[data.index]);}
  gap=true;int tag=++serial;render();
  ui.postDelayed(()->{if(live()&&syncing&&tag==serial){gap=false;history=false;
   int next=single?-1:nextMetric(data.index+1);
   // Yield only between completed metrics, never in the middle of a response.
   if(next>=0&&change!=null){
    resumeMetric=next;active=syncing=false;syncStatus="Paused for "+change.label();render();
   }else readPart(next);}},500);
 }
 void incoming(String id,byte[] b){
  if(!live()||!ready)return;
  if(syncing&&!gap&&(data.index==2||data.index==4)&&b!=null&&b.length>1&&b[0]==51){
   fragments++;
   if(channel==null||channel.equals(id)){
    if(data.accept(b)){advance();return;}
    if(data.frame!=null)channel=id;else channel=null;
   }
   return;
  }
  if(id.equals("2762"))return;
  if(clockPending&&id.equals("27F2")&&b!=null&&b.length>=2&&b[0]==3&&b[1]==1){
   clockPending=active=false;serial++;
   clockStatus="Clock reply at "+androidTime()+" • verify date and time on watch";render();return;
  }
  if(pendingSetting!=null&&id.equals("27F2")&&b!=null&&b.length>=2&&b[0]==3&&(b[1]&255)==pendingSetting.code){
   settingStatus=pendingSetting.label+" • reply received. Verify on the watch.";
   pendingSetting=null;active=false;serial++;render();return;
  }
  if(find&&TgFrames.phone(b)>=0){
   if(b[2]==1){owner.ring.stop();owner.lastRing=-10000;}
   else if(SystemClock.elapsedRealtime()-owner.lastRing>9000){
    owner.lastRing=SystemClock.elapsedRealtime();boolean played=owner.ring.play(8);
    if(WatchLink.screen!=null)WatchLink.screen.finderText.setText("Find Phone received • "+owner.ring.result);
   }
   return;
  }
  if(syncing&&!gap&&data.index!=2&&data.index!=4&&id.equals("27F7")&&data.accept(b)){advance();return;}
  if(locating&&id.equals("27F2")&&b!=null&&b.length>=2&&b[0]==3&&b[1]==18){
   locateStatus="Watch replied • check vibration";render();return;
  }
  if(polling&&id.equals("27F2")&&TgFrames.battery(b)>=0){
   level=TgFrames.battery(b);polling=active=false;serial++;render();return;
  }
  if(waiting==null||!waiting.matches(b))return;
  switch(waiting){
   case INFO:
    if(!TgFrames.info(b)){finish("Short device reply • pairing skipped");return;}
    model=(b[2]&255)|((b[3]&255)<<8);
    pair=b[8]&255;
    protocol=-1;
    if(b.length>=16)protocol=(b[14]&255)|((b[15]&255)<<8);
    if(b.length>=17)bt=b[16]&255;
    if(WatchProfiles.route(model,protocol)!=WatchProfiles.Route.OPTIMUS){
     blocked=true;canBind=find=false;address=null;pair=-1;
     finish("Unsupported model or protocol • use Explore watches in Connect");return;
    }
    canBind=pair==0&&!afterBind&&b[5]==0;
    if(pair==1){owner.restore=true;find=!owner.finderOff;owner.clearFinder();}
    later(Request.BATTERY);break;
   case BATTERY:
    level=TgFrames.battery(b);
    if(level<0)notes+="\nUnrecognized battery reply";
    completeReads();break;
   case PAIR:
    if(b.length<4||b[2]!=0){finish("Watch pairing not confirmed");return;}
    if(b[3]!=0){blocked=true;finish("Additional vendor verification required • stopped");return;}
    pair=-1;later(Request.INFO);break;
   case CALL_ADDRESS:
    address=TgFrames.address(b);
    finish(address==null?"No usable calling address":"Calling address received • check Android audio");break;
  }
 }
}
