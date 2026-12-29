package in.aurawear.lab;
import android.app.*;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.*;
import android.os.SystemClock;
import android.widget.Toast;
import java.util.*;

final class QrSetup {
 static final int CAMERA=721,IMAGE=722;
 final Main a;
 boolean pending,scanning;
 String target;
 long deadline;
 AlertDialog search;
 ScanCallback callback;
 BluetoothLeScanner scanner;
 final Map<String,BluetoothDevice> devices=new LinkedHashMap<>();
 QrSetup(Main host){a=host;}
 void note(String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
 void open(){
  if(a.launching||a.checking!=null||a.scan!=null||scanning||WatchLink.current!=null&&WatchLink.current.busy){
   note("Finish the current watch task first");return;
  }
  if(a.adapter==null){note("Bluetooth unavailable");return;}
  if(!a.allowed()||!a.adapter.isEnabled()){pending=true;a.requestPower(false);return;}
  pending=false;
  new AlertDialog.Builder(a).setTitle("Set up from QR")
   .setMessage("Use the code shown on your watch. Aura reads it on this phone and looks for a matching nearby watch. No links open.")
   .setPositiveButton("Camera",(d,i)->camera()).setNeutralButton("QR image",(d,i)->a.startActivityForResult(
      new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),IMAGE))
   .setNegativeButton("Cancel",null).show();
 }
 void camera(){
  if(a.checkSelfPermission(android.Manifest.permission.CAMERA)!=0){a.requestPermissions(new String[]{android.Manifest.permission.CAMERA},CAMERA);return;}
  a.startActivityForResult(new Intent(a,ScanCamera.class),CAMERA);
 }
 void result(int code,Intent data){
  if(code==CAMERA){a.ui.post(()->read(data.getStringExtra("code")));return;}
  new Thread(()->{
   try{String value=ScanCamera.fromImage(a,data.getData());a.ui.post(()->read(value));}
   catch(Exception ex){a.ui.post(()->note("Cannot read image. Try the camera."));}
  },"Aura-QR").start();
 }
 void read(String raw){
  if(a.isDestroyed()||a.isFinishing()||WatchLink.screen!=a||!a.foreground)return;
  if(raw==null){note("No readable QR. Try a closer, sharper image.");return;}
  WatchCode code=WatchCode.parse(raw);
  if(!a.allowed()||a.adapter==null||!a.adapter.isEnabled()){note("Enable Bluetooth and scan again");return;}
  if(a.checking!=null||a.launching||a.scan!=null||scanning)return;
  a.ui.removeCallbacks(a.openWatch);devices.clear();
  search=new AlertDialog.Builder(a).setTitle("Looking for your watch")
   .setMessage(code==null?"No unique device ID in this QR. Choose your watch from the nearby list.":"Checking the QR against live Bluetooth signals…")
   .setNegativeButton("Cancel",null).show();
  search.setOnDismissListener(d->cancel());
  try{
   scanner=a.adapter.getBluetoothLeScanner();
   scanning=true;
   ScanCallback cb=new ScanCallback(){
    public void onScanResult(int t,ScanResult r){
     if(this!=callback)return;
     try{
      BluetoothDevice d=r.getDevice();
      String name=r.getScanRecord()==null?null:r.getScanRecord().getDeviceName();
      if(name==null)name=d.getName();
      if(!r.isConnectable()||!Fastrack.matches(name)||code!=null&&!code.matches(d.getAddress(),name))return;
      devices.put(d.getAddress(),d);
      if(code!=null&&code.mac!=null)finish();
     }catch(SecurityException e){cancel();}
    }
    public void onScanFailed(int error){if(callback==this){cancel();note("Scan failed • "+error);}}
   };
   callback=cb;
   scanner.startScan(null,new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),cb);
   a.ui.postDelayed(()->{if(callback==cb)finish();},code!=null&&code.mac!=null?16000:9000);
  }catch(RuntimeException ex){cancel();note("Bluetooth scan unavailable");}
 }
 void cancel(){
  ScanCallback old=callback;callback=null;scanning=false;
  if(old!=null)try{scanner.stopScan(old);}catch(RuntimeException ignored){}
  if(search!=null&&search.isShowing())search.dismiss();
 }
 void finish(){
  cancel();if(a.isDestroyed()||!a.foreground)return;
  if(devices.isEmpty()){
   new AlertDialog.Builder(a).setTitle("No matching watch nearby").setMessage("Keep the QR screen open. If the watch uses a different Bluetooth address, try manual scan.")
    .setPositiveButton("Scan nearby",(d,i)->{a.select(4);a.start();}).setNegativeButton("Close",null).show();return;
  }
  ArrayList<BluetoothDevice> picks=new ArrayList<>(devices.values());
  if(picks.size()==1){confirm(picks.get(0));return;}
  String[] labels=new String[picks.size()];
  for(int i=0;i<labels.length;i++)labels[i]="Optimus • "+picks.get(i).getAddress().substring(12);
  new AlertDialog.Builder(a).setTitle("Choose your watch").setItems(labels,(d,i)->confirm(picks.get(i))).show();
 }
 void confirm(BluetoothDevice device){
  String id=device.getAddress();
  new AlertDialog.Builder(a).setTitle("Set up Optimus 2 Pro?")
   .setMessage("Bluetooth address ends "+id.substring(12)+". Confirm this is your watch. Aura will connect, request Android pairing and bind the verified watch. Approve system and watch prompts. This replaces the active data connection.")
   .setNegativeButton("Cancel",null).setPositiveButton("Set up",(d,i)->{
    if(!a.allowed()||a.checking!=null||a.launching||WatchLink.current!=null&&WatchLink.current.busy){note("Watch busy. Try again.");return;}
    a.close();a.select(0);
    a.connect(device,1,"Optimus 2 Pro");
    if(a.launching){target=id;deadline=SystemClock.elapsedRealtime()+90000;note("Connecting • accept any pairing prompts");}
   }).show();
 }
 boolean selected(BluetoothDevice d){
  return target!=null&&SystemClock.elapsedRealtime()<deadline&&target.equals(d.getAddress());
 }
 void advance(TgSession s){
  if(target==null||s==null||s.active||WatchLink.screen!=a||!a.foreground)return;
  if(!selected(s.owner.watch)||s.blocked){target=null;return;}
  if(s.canBind&&WatchProfiles.route(s.model,s.protocol)==WatchProfiles.Route.OPTIMUS){
   target=null;s.bind();
  }else if(s.owner.compatible()){target=null;note("Watch connected • calling setup is separate");}
 }
}
