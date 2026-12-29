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
  w.alerts.offer(item.getPackageName(),SystemClock.elapsedRealtime());
  w.drainAlerts();
 }
}
