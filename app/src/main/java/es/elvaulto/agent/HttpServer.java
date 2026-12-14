package es.elvaulto.agent;
import android.content.*;import org.json.*;import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;import java.util.*;
public class HttpServer implements Runnable{
 Context ctx;ServerSocket ss;volatile boolean run=true;long lastReq=0;
 HttpServer(Context c){ctx=c;}
 public void run(){try{ss=new ServerSocket(8765);State.log("server on 8765");
  while(run){Socket s=ss.accept();new Thread(()->handle(s)).start();}}catch(Exception e){State.log("server error "+e);}}
 void handle(Socket s){try{BufferedReader r=new BufferedReader(new InputStreamReader(s.getInputStream()));
  String line=r.readLine();if(line==null){s.close();return;}String[]parts=line.split(" ");String method=parts[0],path=parts[1];
  Map<String,String>h=new HashMap<>();int len=0;String l;while((l=r.readLine())!=null&&!l.isEmpty()){int i=l.indexOf(':');if(i>0)h.put(l.substring(0,i).trim().toLowerCase(),l.substring(i+1).trim());}
  if(h.containsKey("content-length"))len=Integer.parseInt(h.get("content-length"));
  char[]buf=new char[len];int read=0;while(read<len){int n=r.read(buf,read,len-read);if(n<0)break;read+=n;}
  String body=new String(buf,0,read);
  OutputStream out=s.getOutputStream();
  long now=System.currentTimeMillis();if(now-lastReq<100){send(out,429,"text/plain","rate limit");s.close();return;}lastReq=now;
  if(!State.token(ctx).equals(h.get("x-token"))){send(out,401,"text/plain","bad token");s.close();return;}
  if(State.paused(ctx)&&!path.equals("/status")){send(out,423,"text/plain","paused");s.close();return;}
  State.log(method+" "+path+" "+body);
  AgentAccessibilityService a=AgentAccessibilityService.instance;
  JSONObject j=body.isEmpty()?new JSONObject():new JSONObject(body);
  switch(path){
   case "/status": send(out,200,"application/json","{\"ok\":true,\"paused\":"+State.paused(ctx)+",\"accessibility\":"+(a!=null)+"}");break;
   case "/screen": send(out,200,"text/plain",a==null?"accessibility off":a.screenText());break;
   case "/notifications": send(out,200,"text/plain",String.join("\n",State.NOTIFS));break;
   case "/log": send(out,200,"text/plain",String.join("\n",State.LOG));break;
   case "/screenshot": byte[]img=a==null?null:a.screenshot();if(img==null)send(out,500,"text/plain","no screenshot (needs Android 11+ and accessibility)");else sendBytes(out,200,"image/jpeg",img);break;
   case "/tap": send(out,200,"text/plain",""+(a!=null&&a.tap((float)j.getDouble("x"),(float)j.getDouble("y"))));break;
   case "/tap-text": send(out,200,"text/plain",""+(a!=null&&a.tapText(j.getString("text"))));break;
   case "/type": send(out,200,"text/plain",""+(a!=null&&a.type(j.getString("text"))));break;
   case "/swipe": send(out,200,"text/plain",""+(a!=null&&a.swipe((float)j.getDouble("x1"),(float)j.getDouble("y1"),(float)j.getDouble("x2"),(float)j.getDouble("y2"),j.optLong("ms",300))));break;
   case "/global": int act=j.getString("action").equals("back")?1:j.getString("action").equals("home")?2:3;send(out,200,"text/plain",""+(a!=null&&a.performGlobalAction(act)));break;
   case "/open": Intent i=ctx.getPackageManager().getLaunchIntentForPackage(j.getString("package"));if(i!=null){i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);ctx.startActivity(i);}send(out,200,"text/plain",""+(i!=null));break;
   default: send(out,404,"text/plain","not found");
  }s.close();}catch(Exception e){try{s.close();}catch(Exception x){}}}
 void send(OutputStream o,int code,String ct,String body)throws Exception{sendBytes(o,code,ct,body.getBytes(StandardCharsets.UTF_8));}
 void sendBytes(OutputStream o,int code,String ct,byte[]b)throws Exception{o.write(("HTTP/1.1 "+code+" OK\r\nContent-Type: "+ct+"\r\nContent-Length: "+b.length+"\r\nConnection: close\r\n\r\n").getBytes());o.write(b);o.flush();}
}
