package in.aurawear.lab;
import android.content.*;
import java.util.*;
final class AlertStore {
 private final SharedPreferences prefs;
 private final String key;
 AlertStore(Context c,String address){
  prefs=c.getSharedPreferences("watch_alerts",Context.MODE_PRIVATE);
  key=address==null?prefs.getString("last",""):"ble."+address.toUpperCase(Locale.ROOT);
 }
 void load(AlertQueue q){
  q.reset();
  if(key.isEmpty())return;
  Set<String> saved=prefs.getStringSet(key,Collections.emptySet());
  q.all=saved.contains("*");
  for(int i=0;i<q.picks.length;i++)q.picks[i]=saved.contains(Alerts.packages[i]);
 }
 void save(AlertQueue q){
  if(key.isEmpty())return;
  Set<String> saved=new HashSet<>();
  if(q.all)saved.add("*");
  for(int i=0;i<q.picks.length;i++)if(q.picks[i])saved.add(Alerts.packages[i]);
  SharedPreferences.Editor e=prefs.edit();
  if(saved.isEmpty())e.remove(key);else e.putStringSet(key,saved);
  e.putString("last",key).apply();
 }
}
