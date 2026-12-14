package es.elvaulto.agent;
import android.app.Activity;import android.content.*;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.widget.*;
public class MainActivity extends Activity{
 TextView status,logView;
 protected void onCreate(Bundle b){super.onCreate(b);
  if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
  startForegroundService(new Intent(this,AgentService.class));
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(40,40,40,40);
  TextView title=new TextView(this);title.setText("Bibi Agent");title.setTextSize(26);root.addView(title);
  status=new TextView(this);root.addView(status);
  Button acc=new Button(this);acc.setText("1. Activar accesibilidad");acc.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));root.addView(acc);
  Button notif=new Button(this);notif.setText("2. Acceso a notificaciones");notif.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));root.addView(notif);
  Button batt=new Button(this);batt.setText("3. Sin restriccion de bateria");batt.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,Uri.parse("package:"+getPackageName()))));root.addView(batt);
  Switch pause=new Switch(this);pause.setText("Pausa (bloquea acciones)");pause.setChecked(State.paused(this));
  pause.setOnCheckedChangeListener((v,c)->{State.prefs(this).edit().putBoolean("paused",c).apply();refresh();});root.addView(pause);
  Switch wake=new Switch(this);wake.setText("Wake lock (gasta bateria)");wake.setChecked(State.prefs(this).getBoolean("wakelock",false));
  wake.setOnCheckedChangeListener((v,c)->State.prefs(this).edit().putBoolean("wakelock",c).apply());root.addView(wake);
  Button regen=new Button(this);regen.setText("Regenerar token");regen.setOnClickListener(v->{State.regen(this);refresh();});root.addView(regen);
  TextView note=new TextView(this);note.setText("Apps permitidas: solo las que inicies sesion en este movil. No instales apps bancarias aqui. Servidor :8765, usar solo via Tailscale/LAN.");root.addView(note);
  logView=new TextView(this);ScrollView sv=new ScrollView(this);sv.addView(logView);root.addView(sv);
  setContentView(root);refresh();}
 protected void onResume(){super.onResume();refresh();}
 void refresh(){status.setText("Token: "+State.token(this)+"\nAccesibilidad: "+(AgentAccessibilityService.instance!=null?"ON":"OFF")+"\nPausa: "+State.paused(this));
  logView.setText(String.join("\n",State.LOG));}
}
