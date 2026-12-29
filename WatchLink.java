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
 int retries;
 long token;
 boolean busy;
 TgSession tg;
 final PhoneTone ring=new PhoneTone();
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
   if(tg!=null)tg.incoming(id,frame);
   String event=(findKey!=null||(screen!=null&&screen.learning!=null))?Finder.signature(id,frame):null;
   if(screen!=null){
    screen.countEvent(g,ch);
    if(screen.learning!=null&&screen.began>=0)screen.learning.collect(event,t-screen.began);
   }
   if(findKey!=null&&findKey.equals(event)&&t-lastRing>10000){
    lastRing=t;boolean sound=ring.play(8);
    if(screen!=null)screen.finderText.setText(sound?"Watch signal matched • alert started":"Signal matched • audio unavailable");
   }
  });
 }
 static final String CHANNEL="aura_link";
 static final int FLAGS=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;
 public IBinder onBind(Intent i){return null;}
 static void begin(Main a,BluetoothDevice d,String name){
  last="";
  a.startForegroundService(new Intent(a,WatchLink.class).putExtra("device",d).putExtra("name",name).putExtra("token",++generation));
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
  release();token=requested;current=this;retries=0;
  watch=i.getParcelableExtra("device");label=i.getStringExtra("name");
  try{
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
 void connect(){
  if(current!=this||token!=generation)return;
  publish("Connecting to watch…");
  try{
   BluetoothGatt g=watch.connectGatt(getApplicationContext(),false,cb,BluetoothDevice.TRANSPORT_LE);
   gatt=g;
   if(g==null){retry("Connection unavailable");return;}
   h.postDelayed(()->{if(gatt==g&&stats==null)retry("Connection timed out");},20000);
  }catch(RuntimeException e){finishLink("Check Nearby devices and Bluetooth");}
 }
 void release(){
  if(tg!=null){tg.cancel();tg=null;}
  clearFinder();
  h.removeCallbacksAndMessages(null);
  BluetoothGatt old=gatt;gatt=null;stats=null;busy=false;
  if(old!=null)try{old.close();}catch(RuntimeException ignored){}
 }
 void retry(String reason){
  release();
  if(retries>=3){finishLink(reason+" • retries ended");return;}
  int delay=3<<retries++;
  publish(reason+" • retry "+retries+"/3 in "+delay+" s");
  h.postDelayed(this::connect,delay*1000L);
 }
 void finishLink(String reason){
  release();
  if(current==this){
   current=null;last=reason;
   if(screen!=null)screen.ended(reason);
  }
  stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
 }
 public void onDestroy(){release();if(current==this){current=null;last="Service stopped";if(screen!=null)screen.ended(last);}super.onDestroy();}
 final Runnable sample=new Runnable(){
  public void run(){
   if(gatt==null||stats==null)return;
   if(!busy&&(tg==null||!tg.active))try{gatt.readRemoteRssi();}catch(RuntimeException ignored){}
   h.postDelayed(this,screen==null?15000:5000);
  }
 };
 final BluetoothGattCallback cb=new BluetoothGattCallback(){
  public void onConnectionStateChange(BluetoothGatt g,int code,int state){h.post(()->{
   if(gatt!=g)return;
   if(code==0&&state==2)try{if(g.discoverServices())return;}catch(RuntimeException ignored){}
   retry("Link lost ("+code+")");
  });}
  public void onServicesDiscovered(BluetoothGatt g,int code){h.post(()->{
   if(gatt!=g)return;
   if(code!=0){retry("Discovery failed");return;}
   String base="-0000-1000-8000-00805f9b34fb";
   if(g.getService(UUID.fromString("000027f0"+base))==null||g.getService(UUID.fromString("00002760"+base))==null){finishLink("Profile mismatch");return;}
   stats=new LinkStats(SystemClock.elapsedRealtime());
   publish("BLE connected • background active");
   h.postDelayed(sample,1200);
  });}
  public void onReadRemoteRssi(BluetoothGatt g,int r,int c){h.post(()->{if(g==gatt&&stats!=null)stats.sample(SystemClock.elapsedRealtime(),r,c,screen==null);});}
  public void onDescriptorWrite(BluetoothGatt g,BluetoothGattDescriptor d,int c){h.post(()->{if(g==gatt&&tg!=null&&tg.pending==d){tg.descriptor(d,c);return;}if(g==gatt&&screen!=null&&screen.pending==d)screen.callback.onDescriptorWrite(g,d,c);});}
  public void onCharacteristicChanged(BluetoothGatt g,BluetoothGattCharacteristic ch){incoming(g,ch,ch.getValue());}
  public void onCharacteristicChanged(BluetoothGatt g,BluetoothGattCharacteristic ch,byte[] v){incoming(g,ch,v);}
  public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic ch,int c){onCharacteristicRead(g,ch,ch.getValue(),c);}
  public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic ch,byte[] v,int c){h.post(()->{if(g==gatt&&screen!=null)screen.callback.onCharacteristicRead(g,ch,v,c);});}
 };
}
