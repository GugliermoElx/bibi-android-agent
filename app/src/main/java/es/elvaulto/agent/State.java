package es.elvaulto.agent;
import android.content.*;import java.security.SecureRandom;import java.util.*;
public class State{
 public static final List<String> LOG=Collections.synchronizedList(new ArrayList<>());
 public static final List<String> NOTIFS=Collections.synchronizedList(new ArrayList<>());
 public static void log(String s){synchronized(LOG){LOG.add(new Date()+" "+s);while(LOG.size()>100)LOG.remove(0);}}
 public static SharedPreferences prefs(Context c){return c.getSharedPreferences("agent",Context.MODE_PRIVATE);}
 public static String token(Context c){String t=prefs(c).getString("token",null);if(t==null){t=gen();prefs(c).edit().putString("token",t).apply();}return t;}
 public static String regen(Context c){String t=gen();prefs(c).edit().putString("token",t).apply();return t;}
 static String gen(){byte[]b=new byte[16];new SecureRandom().nextBytes(b);StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format("%02x",x));return s.toString();}
 public static boolean paused(Context c){return prefs(c).getBoolean("paused",false);}
}
