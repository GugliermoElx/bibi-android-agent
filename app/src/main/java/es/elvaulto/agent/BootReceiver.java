package es.elvaulto.agent;
import android.content.*;
public class BootReceiver extends BroadcastReceiver{public void onReceive(Context c,Intent i){try{c.startForegroundService(new Intent(c,AgentService.class));}catch(Exception e){}}}
