package es.elvaulto.agent;
import android.service.notification.*;import android.os.Bundle;
public class AgentNotificationListener extends NotificationListenerService{
 public void onNotificationPosted(StatusBarNotification sbn){Bundle e=sbn.getNotification().extras;String t=e.getCharSequence("android.title")+" | "+e.getCharSequence("android.text");
  synchronized(State.NOTIFS){State.NOTIFS.add(sbn.getPackageName()+": "+t);while(State.NOTIFS.size()>100)State.NOTIFS.remove(0);}}
}
