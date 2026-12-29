package in.aurawear.lab;

import android.app.AlertDialog;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.os.*;
import android.widget.*;
import java.util.*;
import in.aurawear.lab.WatchProfiles.Field;

/** Foreground, one-shot standard GATT reader. No writes or persistent device selection. */
final class WatchExplorer {
 final Main host;
 final Handler ui=new Handler(Looper.getMainLooper());
 final Set<BluetoothDevice> devices=new HashSet<>();
 final EnumMap<Field,String> values=new EnumMap<>(Field.class);
 AlertDialog dialog;
 TextView status,report;
 LinearLayout list;
 BluetoothLeScanner scanner;
 ScanCallback scan;
 BluetoothGatt link;
 BluetoothGattCharacteristic pending;
 int index;
 String selected;
 WatchExplorer(Main a){host=a;}
 void open(){
  if(dialog!=null)return;
  LinearLayout box=new LinearLayout(host);box.setOrientation(1);
  int pad=host.dp(20);box.setPadding(pad,pad/2,pad,pad);
  host.txt(box,"Standard Bluetooth • read only",17,host.accent);
  host.txt(box,"Choose your own watch. Nearby results may include other devices. This check never enables watch controls or replaces your saved watch.",14,host.gray);
  host.button(box,"Find BLE devices",this::start);
  status=host.txt(box,"Paired devices and nearby BLE results appear here.",15,host.paper);
  report=host.txt(box,"",15,host.accent);
  list=new LinearLayout(host);list.setOrientation(1);
  ScrollView scroll=new ScrollView(host);scroll.addView(list);
  box.addView(scroll,-1,host.dp(235));
  dialog=new AlertDialog.Builder(host).setTitle("Explore watches").setView(box).setNegativeButton("Close",null).show();
  dialog.setOnDismissListener(d->close());
 }
 void close(){
  AlertDialog old=dialog;dialog=null;stopScan();release();devices.clear();values.clear();
  if(old!=null&&old.isShowing())old.dismiss();
 }
 void stopScan(){
  ScanCallback old=scan;scan=null;
  if(old!=null&&scanner!=null)try{scanner.stopScan(old);}catch(RuntimeException ignored){}
  scanner=null;
 }
 void release(){
  ui.removeCallbacksAndMessages(null);pending=null;
  BluetoothGatt g=link;link=null;
  if(g!=null){
   try{g.disconnect();}catch(RuntimeException ignored){}
   try{g.close();}catch(RuntimeException ignored){}
  }
 }
 void start(){
  stopScan();release();list.removeAllViews();devices.clear();report.setText("");
  try{
   if(!host.allowed()){status.setText("Allow Nearby devices for Aura Wear in Android settings.");return;}
   BluetoothAdapter adapter=host.adapter;
   if(adapter==null||!adapter.isEnabled()){status.setText("Turn on Bluetooth and try again.");return;}
   for(BluetoothDevice d:adapter.getBondedDevices())
    if(d.getType()!=BluetoothDevice.DEVICE_TYPE_CLASSIC)add(d,null,true);
   scanner=adapter.getBluetoothLeScanner();
   if(scanner==null){status.setText("Scan unavailable • "+devices.size()+" paired");return;}
   ScanCallback cb=new ScanCallback(){
    public void onScanResult(int type,ScanResult r){
     if(scan!=this||!r.isConnectable())return;
     try{add(r.getDevice(),r.getScanRecord()==null?null:r.getScanRecord().getDeviceName(),false);}
     catch(RuntimeException ex){stopScan();status.setText("Check Nearby devices permission.");}
    }
    public void onScanFailed(int code){
     if(scan==this){stopScan();status.setText("Scan stopped • Android code "+code);}
    }
   };
   scan=cb;status.setText("Scanning for 15 seconds…");scanner.startScan(cb);
   ui.postDelayed(()->{if(scan==cb){stopScan();status.setText(devices.isEmpty()?"No devices found. Wake your watch and retry.":devices.size()+" devices • choose your watch");}},15000);
  }catch(RuntimeException ex){stopScan();status.setText("Bluetooth unavailable • check permissions.");}
 }
 void add(BluetoothDevice device,String advertised,boolean paired){
  if(devices.size()>=48||!devices.add(device))return;
  String name=WatchProfiles.clean(advertised);
  if(name.isEmpty())name=WatchProfiles.clean(device.getName());
  String address=device.getAddress().replace(":","");
  String label=(name.isEmpty()?"Unnamed BLE device":name)+" · …"+address.substring(address.length()-4);
  host.button(list,label+(paired?" · Paired":" · Nearby"),()->inspect(device,label));
 }
 void inspect(BluetoothDevice device,String label){
  stopScan();release();values.clear();selected=label;index=0;report.setText("");
  if(WatchLink.current!=null&&device.equals(WatchLink.current.watch)){
   status.setText("Already managed by Aura • use the Watch tab.");return;
  }
  status.setText("Connecting • "+label);
  try{
   BluetoothGatt g=device.connectGatt(host,false,callback,BluetoothDevice.TRANSPORT_LE);
   if(g==null){status.setText("Could not start connection.");return;}
   link=g;
   ui.postDelayed(()->{if(link==g)finish("Check timed out");},22000);
  }catch(RuntimeException ex){finish("Connection unavailable");}
 }
 void finish(String message){
  release();status.setText(selected+"\n"+message+" • link closed");
  if(values.isEmpty())report.setText("No standard values read. Vendor features remain unavailable.");
 }
 void next(){
  while(link!=null&&index<Field.values().length){
   Field f=Field.values()[index++];
   try{
    BluetoothGattService s=link.getService(f.service);
    BluetoothGattCharacteristic c=s==null?null:s.getCharacteristic(f.id);
    if(c==null||(c.getProperties()&BluetoothGattCharacteristic.PROPERTY_READ)==0)continue;
    pending=c;
    if(link.readCharacteristic(c))return;
    pending=null;
   }catch(RuntimeException ex){finish("Read interrupted");return;}
  }
  finish(values.size()+"/4 standard fields");
 }
 void received(BluetoothGatt g,BluetoothGattCharacteristic c,byte[] data,int result){
  byte[] copy=data==null?null:data.clone();
  ui.post(()->{
   if(g!=link||pending!=c||pending==null)return;
   pending=null;
   Field f=Field.values()[index-1];
   String value=result==BluetoothGatt.GATT_SUCCESS?f.decode(copy):null;
   if(value!=null){values.put(f,value);report.append(f.label+"   "+value+"\n");}
   next();
  });
 }
 final BluetoothGattCallback callback=new BluetoothGattCallback(){
  public void onConnectionStateChange(BluetoothGatt g,int code,int state){
   ui.post(()->{
    if(g!=link)return;
    if(code!=0||state==BluetoothProfile.STATE_DISCONNECTED){finish("Connection ended • "+code);return;}
    if(state!=BluetoothProfile.STATE_CONNECTED)return;
    status.setText("Reading standard services…");
    try{if(!g.discoverServices())finish("Discovery unavailable");}catch(RuntimeException ex){finish("Discovery interrupted");}
   });
  }
  public void onServicesDiscovered(BluetoothGatt g,int code){
   ui.post(()->{if(g!=link||pending!=null||index!=0)return;if(code==0)next();else finish("Discovery failed");});
  }
  public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic c,byte[] b,int code){received(g,c,b,code);}
  @SuppressWarnings("deprecation")
  public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic c,int code){
   if(Build.VERSION.SDK_INT<33)received(g,c,c.getValue(),code);
  }
 };
}
