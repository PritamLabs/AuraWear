package in.aurawear.lab;
import android.bluetooth.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import java.util.*;
import static android.bluetooth.BluetoothProfile.*;
final class AudioPanel {
 final Main a;
 final TextView output,note;
 final LinearLayout options;
 final Handler h=new Handler(Looper.getMainLooper());
 final Map<Integer,BluetoothProfile> profiles=new HashMap<>();
 BluetoothProfile.ServiceListener listener;
 BluetoothDevice selected;
 String optionKey="";
 AudioPanel(Main activity){
  a=activity;
  LinearLayout connection=a.section(Main.dusk);
  a.txt(connection,"Connection",20,-1);
  a.autoPanel(connection);
  LinearLayout card=a.disclosure(connection,"Bluetooth audio details");
  output=a.txt(card,"Checking paired watches…",15,-1);
  options=new LinearLayout(a);options.setOrientation(1);card.addView(options);
  note=a.txt(card,"Enable BT calling on the watch. In Android Bluetooth settings, tap your watch and check Phone calls.",14,a.gray);
  a.button(card,"Open Bluetooth settings",()->{
   try{a.startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));}
   catch(ActivityNotFoundException ex){note.setText("Open Bluetooth in your phone settings.");}
  });
  a.button(card,"Refresh audio services",this::refresh);
 }
 void refresh(){
  if(!a.allowed()){a.requestPermissions(new String[]{android.Manifest.permission.BLUETOOTH_SCAN,android.Manifest.permission.BLUETOOTH_CONNECT},19);return;}
  stop();start();
  try{
   if(selected==null){note.setText("Select your paired watch first.");return;}
   note.setText(selected.fetchUuidsWithSdp()?"Requested service list. Check again in a few seconds. This does not connect audio.":"Service lookup unavailable. Check the watch calling switch.");
  }catch(RuntimeException e){note.setText("Could not refresh. Check Bluetooth settings.");}
 }
 void release(int id,BluetoothProfile proxy){
  try{a.adapter.closeProfileProxy(id,proxy);}catch(RuntimeException ignored){}
 }
 void stop(){
  listener=null;h.removeCallbacksAndMessages(null);
  for(Map.Entry<Integer,BluetoothProfile> entry:profiles.entrySet())release(entry.getKey(),entry.getValue());
  profiles.clear();
 }
 void start(){
  if(listener!=null)stop();
  listener=new BluetoothProfile.ServiceListener(){
   public void onServiceConnected(int id,BluetoothProfile p){
    if(listener!=this){release(id,p);return;}
    profiles.put(id,p);render();
   }
   public void onServiceDisconnected(int id){if(listener==this){profiles.remove(id);render();}}
  };
  if(a.adapter!=null&&a.allowed())for(int id:new int[]{HEADSET,A2DP})try{a.adapter.getProfileProxy(a,listener,id);}catch(RuntimeException ignored){}
  poll.run();
 }
 final Runnable poll=new Runnable(){public void run(){if(listener==null)return;render();h.postDelayed(this,3000);}};
 int state(int id,BluetoothDevice d){
  BluetoothProfile profile=profiles.get(id);
  if(profile!=null)try{return profile.getConnectionState(d);}catch(RuntimeException ignored){}
  return -1;
 }
 void reset(String msg){a.callingState.setText(msg);selected=null;options.removeAllViews();optionKey="";output.setText(msg);}
 void render(){
  try{
   if(!a.allowed()){reset("Allow Nearby devices to check call audio.");return;}
   if(a.adapter==null||!a.adapter.isEnabled()){reset("Bluetooth off");return;}
   List<BluetoothDevice> devices=new ArrayList<>();
   TgSession session=a.session();
   String target=session==null?null:session.address;
   for(BluetoothDevice d:a.adapter.getBondedDevices())
    if(target!=null?target.equals(d.getAddress()):((a.link!=null&&a.link.getDevice().equals(d))||AudioState.candidate(d.getName())))devices.add(d);
   if(target!=null&&devices.isEmpty()){reset("Calling device not paired • use Set up calling");return;}
   if(devices.isEmpty()){reset("No paired Fastrack watch found. Check Android Bluetooth settings.");return;}
   devices.sort(Comparator.comparing(BluetoothDevice::getAddress));
   if(!devices.contains(selected))selected=devices.size()==1?devices.get(0):null;
   String key=devices.toString();
   if(!key.equals(optionKey)){
    options.removeAllViews();optionKey=key;
    if(devices.size()>1)for(BluetoothDevice d:devices)a.button(options,"Check "+d.getName()+" • "+d.getAddress().substring(12),()->{selected=d;render();});
   }
   if(selected==null){a.callingState.setText("Waiting for watch calling address");output.setText("Choose your watch below.");return;}
   int calls=state(HEADSET,selected),media=state(A2DP,selected);
   a.callingState.setText(target==null?"Checking call audio…":"Phone calls • "+AudioState.label(calls));
   if(target!=null)a.callTg.setVisibility(calls==STATE_CONNECTED||session.active?android.view.View.GONE:android.view.View.VISIBLE);
   ParcelUuid[] ids=selected.getUuids();
   boolean voice=false,music=false;
   if(ids!=null)for(ParcelUuid id:ids){
    String code=Report.id(id.getUuid());
    voice|=code.equals("111E")||code.equals("1108")||code.equals("1131");
    music|=code.equals("110B");
   }
   String type;
   switch(selected.getType()){
    case BluetoothDevice.DEVICE_TYPE_LE:type="LE";break;
    case BluetoothDevice.DEVICE_TYPE_CLASSIC:type="Classic";break;
    case BluetoothDevice.DEVICE_TYPE_DUAL:type="Dual";break;
    default:type="Unknown";
   }
   output.setText(selected.getName()+"  •  "+type+"\nPhone calls (HFP/HSP)   "+AudioState.label(calls)+"\nMedia (A2DP)   "+AudioState.label(media)+"\n"+(ids==null?"Services unknown":"Cached: "+AudioState.roles(voice,music)));
  }catch(RuntimeException ex){reset("Audio status unavailable. Refresh after connecting.");}
 }
}
