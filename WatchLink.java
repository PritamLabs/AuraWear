package in.aurawear.lab;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.os.*;
import java.util.UUID;

public final class WatchLink extends Service {
 static WatchLink current;
 static Main screen;
 static String last="";
 static long generation;
 final Handler h=new Handler(Looper.getMainLooper());
 BluetoothGatt gatt;
 BluetoothDevice watch;
 LinkStats stats;
 String label, message;
 int setupFailures;boolean remembered,requireBond;
 int retries; boolean restore, finderOff;
 long token;
 boolean busy;
 final DialUpload dial=new DialUpload(this);
 ButtonLab probe;
 TgSession tg;
 final PhoneTone ring=new PhoneTone(this);
 String findKey;
 long lastRing=-10000;
 void clearFinder(){findKey=null;ring.stop();lastRing=-10000;}
 void incoming(BluetoothGatt g,BluetoothGattCharacteristic ch,byte[] value){
  long t=SystemClock.elapsedRealtime();
  String id=Report.id(ch.getUuid());
  if(!Trial.supported(Report.id(ch.getService().getUuid()),id))return;
  byte[] frame=value==null?null:value.clone();
  h.post(()->{
   if(g!=gatt)return;
   if(dial.incoming(id,frame))return;
   if(probe!=null)probe.event(id,frame,t);
   if(this.frame!=null&&offset==this.frame.length&&(id.equals("27F7")||id.equals("27F2"))){
    int result=(id.equals("27F7")?fileAck:controlAck).accept(frame,seq);
    if(result>=0)endAlert("Watch replied • code "+result+" • check display");
   }
   if(tg!=null)tg.incoming(id,frame);
   String event=(findKey!=null||(screen!=null&&screen.learning!=null))?Finder.signature(id,frame):null;
   if(screen!=null){
    screen.countEvent(g,ch);
    if(screen.learning!=null&&screen.began>=0)screen.learning.collect(event,t-screen.began);
   }
   if(findKey!=null&&findKey.equals(event)&&t-lastRing>10000){
    lastRing=t;boolean sound=ring.play(8);
    if(screen!=null)screen.finderText.setText("Watch signal matched • "+ring.result);
   }
  });
 }
 byte[] frame;
 int seq=2,offset;
 BluetoothGattCharacteristic alertTx;
 String alertStatus="Send a test first. Check the watch display.";
 void alertNote(String text){alertStatus=text;if(screen!=null)screen.refreshAlerts();}
 void endAlert(String text){frame=null;alertTx=null;if(tg!=null)tg.dispatchChange();alertNote(text);}
 boolean compatible(){return tg!=null&&WatchProfiles.controls(tg.model,tg.protocol,tg.pair)&&!tg.blocked&&tg.ready&&gatt!=null;}
 final Wrist wrist=new Wrist(this);
 final WristSchedule alarms=new WristSchedule(this);
 Alerts.Ack fileAck,controlAck;
 Alerts.Pending pendingReminder;
 boolean canRemind(){
  if(!compatible()||current!=this||token!=generation||dial.active()||tg.locating||probe!=null)return false;
  try{return watch.getBondState()==BluetoothDevice.BOND_BONDED;}catch(RuntimeException e){return false;}
 }
 void manualReminder(String body){
  if(pendingReminder!=null){pendingReminder=null;alertNote("Reminder cancelled");return;}
  if(!canRemind()){alertNote("Check pairing and finish any watch transfer first");return;}
  pendingReminder=new Alerts.Pending(body,SystemClock.elapsedRealtime());
  drainReminder(pendingReminder);
 }
 void drainReminder(Alerts.Pending task){
  if(pendingReminder!=task)return;
  if(!canRemind()||task.expired(SystemClock.elapsedRealtime())){
   pendingReminder=null;alertNote("Reminder expired or connection changed • not sent");return;
  }
  if(!tg.available()){
   if(screen!=null)screen.refreshAlerts();
   h.postDelayed(()->drainReminder(task),500);return;
  }
  pendingReminder=null;
  sendMessage(task.body);
 }
 boolean sendTestAlert(){return sendMessage("Test alert");}
 boolean sendMessage(String body){return sendMessage("Aura Wear",body);}
 boolean sendMessage(String title,String body){
  if(!compatible()||!tg.available()||tg.locating||token!=generation||current!=this)return false;
  try{
   if(watch.getBondState()!=BluetoothDevice.BOND_BONDED)return false;
   alertTx=gatt.getService(TgSession.uuid(0x27f0)).getCharacteristic(TgSession.uuid(0x27f6));
   if(alertTx==null||(alertTx.getProperties()&4)==0){alertNote("Alert channel unavailable");return false;}
  }catch(RuntimeException e){alertNote("Check Bluetooth access");return false;}
  seq=seq%65534+1;offset=0;
  fileAck=new Alerts.Ack();controlAck=new Alerts.Ack();
  byte[] currentFrame=frame=Alerts.message(seq,Alerts.clean(title),body);
  alertNote("Sending alert…");
  h.postDelayed(()->{if(frame==currentFrame)endAlert(offset==frame.length?"Bluetooth accepted the alert • watch did not confirm. Check display":"Transfer timed out");},5000);
  part();return frame!=null;
 }
 void part(){
  if(frame==null)return;
  if(offset==frame.length){alertNote("Sent • waiting for watch reply");return;}
  byte[] packet=Alerts.chunk(frame,offset,dial.mtu);
  try{
   boolean ok;
   if(Build.VERSION.SDK_INT>=33)ok=gatt.writeCharacteristic(alertTx,packet,1)==0;
   else{alertTx.setWriteType(1);ok=alertTx.setValue(packet)&&gatt.writeCharacteristic(alertTx);}
   if(ok){offset+=packet.length-1;return;}
  }catch(RuntimeException ignored){}
  endAlert("Alert write unavailable");
 }
 static final String CHANNEL="aura_link";
 static final int FLAGS=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;
 public IBinder onBind(Intent i){return null;}
 static void begin(Main a,BluetoothDevice d,String name,boolean automatic){
  last="";
  a.startForegroundService(new Intent(a,WatchLink.class).putExtra("device",d).putExtra("automatic",automatic).putExtra("name",name).putExtra("token",++generation));
 }
 static void cancel(){
  generation++;
  if(current!=null)current.finishLink("Disconnected");
 }
 Notification notice(String msg){
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Main.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),FLAGS);
  PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,WatchLink.class).setAction("stop").putExtra("token",token),FLAGS);
  return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
   .setContentTitle("Aura Wear • Optimus 2 Pro").setContentText(msg).setOngoing(true).setOnlyAlertOnce(true)
   .setContentIntent(open).addAction(new Notification.Action.Builder(null,"Disconnect",stop).build()).build();
 }
 public int onStartCommand(Intent i,int flags,int id){
  if(i==null||"stop".equals(i.getAction())){
   if(i==null||i.getLongExtra("token",-1)==token)finishLink("Disconnected");
   else if(current==null)stopSelf(id);
   return START_NOT_STICKY;
  }
  long requested=i.getLongExtra("token",-1);
  if(requested!=generation){if(current==null)stopSelf(id);return START_NOT_STICKY;}
  release();token=requested;current=this;retries=0;restore=finderOff=false;
  watch=i.getParcelableExtra("device");label=i.getStringExtra("name");
  try{
   setupFailures=0;requireBond=i.getBooleanExtra("automatic",false);
   remembered=watch.getAddress().equals(getSharedPreferences("link",0).getString("device",""));
   automation=new Automation();
   syncPrefs=getSharedPreferences("automation."+watch.getAddress(),0);
   applySchedule();
   getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"Watch connection",NotificationManager.IMPORTANCE_LOW));
   startForeground(18,notice("Connecting…"),android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
   connect();
  }catch(RuntimeException e){finishLink("Background service unavailable • "+e.getClass().getSimpleName());}
  return START_NOT_STICKY;
 }
 void publish(String s){
  message=s;
  try{getSystemService(NotificationManager.class).notify(18,notice(s));}catch(RuntimeException ignored){}
  if(screen!=null)screen.present(this);
 }
 void setup(BluetoothGatt expected){
  if(gatt!=expected||expected==null||stats==null||tg!=null||current!=this)return;
  if(busy){h.postDelayed(()->setup(expected),1000);return;}
  try{
   if(watch.getBondState()==BluetoothDevice.BOND_BONDED&&Fastrack.matches(watch.getName())){
    tg=new TgSession(this);tg.begin();
   }
  }catch(SecurityException ex){finishLink("Nearby devices access required");}
 }
 void saveReading(int metric,String result){
  if(metric==0&&wrist.walk!=null)wrist.walk.accept(result,wrist.day,SystemClock.elapsedRealtime());
  HealthLog.get(this).append(watch.getAddress(),metric,result);
 }
 void setupResult(TgSession s){
  if(s!=tg||gatt!=s.g)return;
  if(compatible()){
   alarms.arm();if(wrist.reminder==0)wrist.reset();setupFailures=0;remembered=true;requireBond=true;
   getSharedPreferences("link",0).edit().putString("device",watch.getAddress()).apply();
   trackVisible(screen!=null&&screen.foreground);
   h.removeCallbacks(readFaces);faceChecks=0;
   h.postDelayed(readFaces,3500);
   return;
  }
  if(!AutoTarget.retrySetup(setupFailures,s.pair,s.afterBind,s.blocked))return;
  int attempt=++setupFailures;
  s.phase+=" • retry "+attempt+"/2";
  h.postDelayed(()->{
   if(s!=tg||gatt!=s.g||s.active||busy)return;
   if(attempt==2||!s.ready){retry("Watch setup incomplete");return;}
   s.cancel();tg=null;setup(s.g);
  },1500);
 }
 // One read-only inventory per connection. Pairing and health tasks go first.
 int faceChecks;
 final Runnable readFaces=new Runnable(){
  public void run(){
   if(current!=WatchLink.this||token!=generation||!compatible()||dial.lastRead!=null||
      dial.active()||dial.reconnectRequired)return;
   if(!tg.available()||tg.locating||probe!=null||pendingReminder!=null||SystemClock.elapsedRealtime()<tg.manualUntil){
    if(++faceChecks<20)h.postDelayed(this,3000);
    return;
   }
   if(dial.check(true)==null)dial.inspect();
  }
 };
 final Runnable retryConnect=this::connect;
 void radioReady(){
  if(current==this&&gatt==null&&token==generation&&watch!=null){
   h.removeCallbacks(retryConnect);connect();
  }
 }
 void connect(){
  if(current!=this||token!=generation||gatt!=null)return;
  if(checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT)!=0){finishLink("Nearby devices access required");return;}
  try{
   if(!getSystemService(BluetoothManager.class).getAdapter().isEnabled()){retry("Bluetooth off");return;}
  }catch(RuntimeException e){finishLink("Bluetooth unavailable");return;}
  publish("Connecting to watch…");
  try{
   if(requireBond&&watch.getBondState()!=BluetoothDevice.BOND_BONDED){finishLink("Watch unpaired • use BLE scan to pair again");return;}
   BluetoothGatt g=watch.connectGatt(getApplicationContext(),false,cb,BluetoothDevice.TRANSPORT_LE);
   gatt=g;
   if(g==null){retry("Connection unavailable");return;}
   h.postDelayed(()->{if(gatt==g&&stats==null)retry("Connection timed out");},retries==0?12000:18000);
  }catch(RuntimeException e){finishLink("Check Nearby devices and Bluetooth");}
 }
 void release(){
  if(Relay.instance!=null&&Relay.instance.owner==this)Relay.instance.reset();
  pendingReminder=null;
  dial.disconnected();
  probe=null;
  wrist.disconnected();
  frame=null;alertTx=null;alertStatus="Send a test first. Check the watch display.";
  if(tg!=null){tg.cancel();tg=null;}
  clearFinder();
  h.removeCallbacksAndMessages(null);
  BluetoothGatt old=gatt;gatt=null;stats=null;busy=false;
  if(old!=null)try{old.close();}catch(RuntimeException ignored){}
 }
 void retry(String reason){
  release();
  int delay=Retry.seconds(restore,retries);if(delay<0){finishLink(reason+" • retries ended");return;}
  retries++;
  publish(reason+" • retry "+retries+(restore?" in ":"/3 in ")+delay+" s");
  h.postDelayed(retryConnect,delay*1000L);
 }
 void finishLink(String reason){
  release();
  if(current==this){
   current=null;last=reason;
   if(screen!=null)screen.ended(reason);
  }
  stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
 }
 public void onDestroy(){if(watchingRadio)unregisterReceiver(radio);release();if(current==this){current=null;last="Service stopped";if(screen!=null)screen.ended(last);}super.onDestroy();}
 Automation automation;
 SharedPreferences syncPrefs;
 void trackVisible(boolean front){
  if(automation==null||syncPrefs==null)return;
  automation.tracking(SystemClock.elapsedRealtime(),syncPrefs.getBoolean("quick",false),front);
  schedule();
  if(front)checkDue();
 }
 void applySchedule(){
  automation.configure(SystemClock.elapsedRealtime(),syncPrefs.getInt("minutes",0),syncPrefs.getBoolean("sleep",false));
  schedule();
 }
 void schedule(){
  h.removeCallbacks(autoTask);
  if(current==this&&token==generation&&compatible()&&!tg.blocked)
   h.postDelayed(autoTask,automation.delay(SystemClock.elapsedRealtime()));
 }
 void autoFinished(int count){
  if(automation.interval==0||automation.attempts==0)return;
  boolean retry=automation.retrying;
  automation.pending=tg.missing;
  automation.completed(SystemClock.elapsedRealtime(),count);
  automation.last=(retry?"Retry":"Auto")+" at "+tg.androidTime()+" • "+count+"/"+Integer.bitCount(tg.requested)+" received"
    +(tg.missing==0?"":"\nMissing · "+tg.missingNames());
  schedule();
 }
 void checkDue(){
  if(current==this&&token==generation&&compatible()&&!tg.blocked&&tg.available()&&automation.due(SystemClock.elapsedRealtime())!=0)
   runAutomation();
 }
 final Runnable autoTask=this::runAutomation;
 void runAutomation(){
  if(probe!=null)return;
  if(current!=this||token!=generation||!compatible()||tg.blocked)return;
  long now=SystemClock.elapsedRealtime();
  int task=automation.due(now);
  if(task!=0&&now>=tg.manualUntil&&pendingReminder==null&&tg.available()&&!tg.locating){
   if(task==Automation.HEALTH&&automation.retrying){
    automation.pending&=tg.missing;
    if(automation.pending==0){automation.retrying=false;automation.health=automation.regular;schedule();return;}
   }
   automation.started(task,now);
   if(task==Automation.HEALTH){
    automation.last="Auto #"+automation.attempts+" started at "+tg.androidTime();
    tg.sync(true,automation.retrying?automation.pending:TgSession.FULL);
   }
   else if(task==Automation.STEPS)tg.one(0);
   else if(task==Automation.STRESS)tg.one(4);
   else if(task==Automation.SLEEP)tg.one(3);
   else tg.poll();
  }
  schedule();
 }
 private final BroadcastReceiver radio=new BroadcastReceiver(){
  public void onReceive(Context c,Intent intent){
   if(BluetoothAdapter.ACTION_STATE_CHANGED.equals(intent.getAction())&&
      intent.getIntExtra(BluetoothAdapter.EXTRA_STATE,-1)==BluetoothAdapter.STATE_ON&&restore)radioReady();
  }
 };
 boolean watchingRadio;
 @Override public void onCreate(){
  super.onCreate();
  IntentFilter f=new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED);
  try{
   if(Build.VERSION.SDK_INT>=33)registerReceiver(radio,f,android.Manifest.permission.BLUETOOTH_CONNECT,null,Context.RECEIVER_EXPORTED);
   else registerReceiver(radio,f,android.Manifest.permission.BLUETOOTH_CONNECT,null);
   watchingRadio=true;
  }catch(RuntimeException ignored){/* Delay-based retry remains active. */}
 }
 final Runnable sample=new Runnable(){
  public void run(){
   if(gatt==null||stats==null||current!=WatchLink.this||token!=generation)return;
   checkDue();
   if(probe==null&&frame==null&&!busy&&(tg==null||!tg.active))try{gatt.readRemoteRssi();}catch(RuntimeException ignored){}
   h.postDelayed(this,screen==null||!screen.foreground?30000:screen.tab==4?5000:15000);
  }
 };
 final BluetoothGattCallback cb=new BluetoothGattCallback(){
  public void onConnectionStateChange(BluetoothGatt g,int code,int state){h.post(()->{
   if(gatt!=g)return;
   if(code==0&&state==2){
    h.postDelayed(()->{
     if(gatt!=g||stats!=null)return;
     try{if(g.discoverServices())return;}catch(RuntimeException ignored){}
     retry("Discovery unavailable");
    },450);
    return;
   }
   if(code==0&&(state==1||state==3))return;
   retry("Link lost ("+code+")");
  });}
  public void onServicesDiscovered(BluetoothGatt g,int code){h.post(()->{
   if(gatt!=g)return;
   if(stats!=null)return;
   if(code!=0){retry("Discovery failed");return;}
   String base="-0000-1000-8000-00805f9b34fb";
   if(g.getService(UUID.fromString("000027f0"+base))==null||g.getService(UUID.fromString("00002760"+base))==null){if(remembered&&retries<2)retry("Services incomplete");else finishLink("Profile mismatch");return;}
   stats=new LinkStats(SystemClock.elapsedRealtime());
   publish("BLE connected • background active");
   h.postDelayed(sample,3000);automation.connected(SystemClock.elapsedRealtime());
   h.postDelayed(()->{if(gatt==g)retries=0;},30000);
   h.postDelayed(()->setup(g),900);
  });}
  public void onReadRemoteRssi(BluetoothGatt g,int r,int c){h.post(()->{if(g==gatt&&stats!=null)stats.sample(SystemClock.elapsedRealtime(),r,c,screen==null);});}
  public void onDescriptorWrite(BluetoothGatt g,BluetoothGattDescriptor d,int c){h.post(()->{if(g==gatt&&tg!=null&&tg.pending==d){tg.descriptor(d,c);return;}if(g==gatt&&screen!=null&&screen.pending==d)screen.callback.onDescriptorWrite(g,d,c);});}
  public void onMtuChanged(BluetoothGatt g,int mtu,int code){
   h.post(()->{if(g==gatt)dial.negotiated(mtu,code);});
  }
  public void onCharacteristicWrite(BluetoothGatt g,BluetoothGattCharacteristic ch,int status){h.post(()->{
   if(g==gatt&&dial.active()){dial.written(ch,status);return;}
   if(g!=gatt||frame==null||ch!=alertTx)return;
   if(status!=0){endAlert("Watch write error "+status);return;}
   byte[] sent=frame;h.postDelayed(()->{if(frame==sent)part();},70);
  });}
  public void onCharacteristicChanged(BluetoothGatt g,BluetoothGattCharacteristic ch){incoming(g,ch,ch.getValue());}
  public void onCharacteristicChanged(BluetoothGatt g,BluetoothGattCharacteristic ch,byte[] v){incoming(g,ch,v);}
  public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic ch,int c){onCharacteristicRead(g,ch,ch.getValue(),c);}
  public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic ch,byte[] v,int c){h.post(()->{if(g==gatt&&screen!=null)screen.callback.onCharacteristicRead(g,ch,v,c);});}
 };
}
