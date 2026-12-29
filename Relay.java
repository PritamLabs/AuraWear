package in.aurawear.lab;
import android.service.notification.*;
import android.app.Notification;
import android.os.*;
public final class Relay extends NotificationListenerService {
 static boolean bound;
 public void onListenerConnected(){bound=true;refresh();}
 public void onListenerDisconnected(){bound=false;if(WatchLink.current!=null)WatchLink.current.alerts.pending.clear();refresh();}
 void refresh(){if(WatchLink.screen!=null)WatchLink.screen.refreshAlerts();}
 public void onNotificationPosted(StatusBarNotification item){
  WatchLink w=WatchLink.current;
  if(w==null||item==null||!android.os.Process.myUserHandle().equals(item.getUser())||item.isOngoing()||!item.isClearable())return;
  int flags=item.getNotification().flags;
  if((flags&(Notification.FLAG_GROUP_SUMMARY|Notification.FLAG_FOREGROUND_SERVICE))!=0)return;
  if(!bound||!w.compatible()||!w.alerts.allows(item.getPackageName()))return;
  String pkg=item.getPackageName();
  long now=SystemClock.elapsedRealtime();
  w.alerts.offer(pkg,now);
  String preview=null;
  Notification note=item.getNotification();
  if(!w.alerts.all&&w.syncPrefs.getBoolean("preview",false)&&w.tg.available()
     &&w.alerts.pending.getOrDefault(pkg,-1L)==now&&Notification.CATEGORY_MESSAGE.equals(note.category)
     &&note.visibility!=Notification.VISIBILITY_SECRET&&note.extras!=null){
   try{
    if(!getSystemService(android.app.KeyguardManager.class).isKeyguardLocked()){
     CharSequence line=note.extras.getCharSequence(Notification.EXTRA_TEXT);
     if(line!=null)preview=Alerts.preview(pkg,line.toString());
    }
   }catch(RuntimeException ignored){/* Fall back to the app name. */}
  }
  w.drainAlerts(pkg,preview);
 }
}
