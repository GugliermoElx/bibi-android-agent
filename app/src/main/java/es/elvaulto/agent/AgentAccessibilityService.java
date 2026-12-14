package es.elvaulto.agent;
import android.accessibilityservice.*;import android.graphics.*;import android.os.*;import android.view.accessibility.*;import java.io.*;import java.util.*;import java.util.concurrent.*;
public class AgentAccessibilityService extends AccessibilityService{
 public static AgentAccessibilityService instance;
 protected void onServiceConnected(){instance=this;State.log("accessibility connected");}
 public void onAccessibilityEvent(AccessibilityEvent e){}
 public void onInterrupt(){}
 public String screenText(){AccessibilityNodeInfo r=getRootInActiveWindow();if(r==null)return "{\"error\":\"no window\"}";StringBuilder s=new StringBuilder();dump(r,s,0);return s.toString();}
 void dump(AccessibilityNodeInfo n,StringBuilder s,int d){if(n==null)return;Rect b=new Rect();n.getBoundsInScreen(b);
  s.append(" ".repeat(d)).append("[").append(b.left).append(",").append(b.top).append("-").append(b.right).append(",").append(b.bottom).append("] ");
  if(n.getText()!=null)s.append(n.getText()); if(n.getContentDescription()!=null)s.append(" (").append(n.getContentDescription()).append(")");
  if(n.isClickable())s.append(" <clickable>"); s.append("\n");
  for(int i=0;i<n.getChildCount();i++)dump(n.getChild(i),s,d+1);}
 public boolean tap(float x,float y){Path p=new Path();p.moveTo(x,y);GestureDescription g=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,80)).build();return dispatchGesture(g,null,null);}
 public boolean swipe(float x1,float y1,float x2,float y2,long ms){Path p=new Path();p.moveTo(x1,y1);p.lineTo(x2,y2);GestureDescription g=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,ms)).build();return dispatchGesture(g,null,null);}
 public boolean type(String text){AccessibilityNodeInfo f=findFocus(AccessibilityNodeInfo.FOCUS_INPUT);if(f==null)return false;Bundle a=new Bundle();a.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,text);return f.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,a);}
 public boolean tapText(String q){AccessibilityNodeInfo r=getRootInActiveWindow();if(r==null)return false;List<AccessibilityNodeInfo> list=r.findAccessibilityNodeInfosByText(q);for(AccessibilityNodeInfo n:list){Rect b=new Rect();n.getBoundsInScreen(b);if(b.width()>0)return tap(b.centerX(),b.centerY());}return false;}
 public byte[] screenshot(){if(Build.VERSION.SDK_INT<30)return null;final CountDownLatch l=new CountDownLatch(1);final byte[][]out=new byte[1][];
  takeScreenshot(android.view.Display.DEFAULT_DISPLAY,getMainExecutor(),new TakeScreenshotCallback(){
   public void onSuccess(ScreenshotResult r){try{Bitmap bm=Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(),r.getColorSpace());ByteArrayOutputStream o=new ByteArrayOutputStream();bm.compress(Bitmap.CompressFormat.JPEG,70,o);out[0]=o.toByteArray();}catch(Exception e){}l.countDown();}
   public void onFailure(int c){l.countDown();}});
  try{l.await(5,TimeUnit.SECONDS);}catch(Exception e){}return out[0];}
}
