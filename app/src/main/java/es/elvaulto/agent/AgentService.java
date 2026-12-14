package es.elvaulto.agent;
import android.app.*;import android.content.*;import android.os.*;
public class AgentService extends Service{
 HttpServer server;PowerManager.WakeLock wl;
 public int onStartCommand(Intent i,int f,int id){
  NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  nm.createNotificationChannel(new NotificationChannel("agent","Bibi Agent",NotificationManager.IMPORTANCE_LOW));
  Notification n=new Notification.Builder(this,"agent").setContentTitle("Bibi Agent activo").setContentText("Servidor local :8765 (Tailscale)").setSmallIcon(android.R.drawable.ic_dialog_info).build();
  startForeground(1,n);
  if(server==null){server=new HttpServer(this);new Thread(server).start();}
  if(State.prefs(this).getBoolean("wakelock",false)){PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);wl=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"bibi:agent");wl.acquire();}
  return START_STICKY;}
 public IBinder onBind(Intent i){return null;}
}
