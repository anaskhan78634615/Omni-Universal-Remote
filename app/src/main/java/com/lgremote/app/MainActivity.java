package com.lgremote.app;
import android.app.Activity;
import android.os.Bundle;
import android.hardware.ConsumerIrManager;
import android.webkit.*;
import java.util.*;
public class MainActivity extends Activity {
 private WebView view; private ConsumerIrManager ir;
 private static final Map<String,Integer> CODES=new HashMap<>();
 static {
 String[] keys={"OFF","ON","HOME","MENU","BACK","UP","DOWN","LEFT","RIGHT","ENTER","CHUP","CHDOWN","VOLUP","VOLDOWN","MUTE","INFO","PLAY","PAUSE"};
 int[] codes={0xC5,0xC4,0x7C,0x43,0x28,0x40,0x41,0x07,0x06,0x44,0x00,0x01,0x02,0x03,0x09,0xAA,0xB0,0xBA};
 for(int i=0;i<keys.length;i++) CODES.put(keys[i],codes[i]);
 for(int i=0;i<10;i++) CODES.put(Integer.toString(i),0x10+i);
 }
 @Override public void onCreate(Bundle b){super.onCreate(b);ir=(ConsumerIrManager)getSystemService(CONSUMER_IR_SERVICE);view=new WebView(this);setContentView(view);view.setFitsSystemWindows(true);view.getSettings().setJavaScriptEnabled(true);view.getSettings().setDomStorageEnabled(true);view.setWebChromeClient(new WebChromeClient());view.getSettings().setAllowFileAccess(false);view.getSettings().setAllowContentAccess(false);view.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});view.addJavascriptInterface(new Bridge(),"NativeRemote");view.loadUrl("file:///android_asset/index.html");}
 static int[] pattern(int command){int[] p=new int[67];p[0]=9000;p[1]=4500;int[] bytes={0x04,0xFB,command,command^255};int j=2;for(int x:bytes)for(int bit=0;bit<8;bit++){p[j++]=560;p[j++]=((x>>bit)&1)==1?1690:560;}p[j]=560;return p;}
 private static final Map<String,Integer> SAM=new HashMap<>(), SONY=new HashMap<>();
 static {
 String[] k={"POWER","VOLUP","VOLDOWN","MUTE","CHUP","CHDOWN","HOME","MENU","BACK","UP","DOWN","LEFT","RIGHT","ENTER","INFO","PLAY","PAUSE"};
 int[] v={2,7,11,15,18,16,121,26,88,96,97,101,98,104,31,71,74};
 for(int i=0;i<k.length;i++)SAM.put(k[i],v[i]);
 int[] nums={17,4,5,6,8,9,10,12,13,14};for(int i=0;i<10;i++)SAM.put(""+i,nums[i]);
 String[] sk={"POWER","VOLUP","VOLDOWN","MUTE","CHUP","CHDOWN","HOME","MENU","UP","DOWN","LEFT","RIGHT","ENTER","INFO"};
 int[] sv={21,18,19,20,16,17,96,96,116,117,52,51,101,58};for(int i=0;i<sk.length;i++)SONY.put(sk[i],sv[i]);for(int i=0;i<10;i++)SONY.put(""+i,(i+9)%10);
 }
 static int[] samsung(int c){int[] p=pattern(c);p[0]=4500;p[1]=4500;int[] bytes={7,7,c,c^255};int j=2;for(int x:bytes)for(int b=0;b<8;b++){p[j++]=560;p[j++]=((x>>b)&1)==1?1690:560;}return p;}
 static int[] sony(int c){int[] p=new int[77];int j=0;int value=c|(1<<7);for(int r=0;r<3;r++){p[j++]=2400;p[j++]=600;int duration=3000;for(int b=0;b<12;b++){int mark=((value>>b)&1)==1?1200:600;p[j++]=mark;duration+=mark;if(b!=11){p[j++]=600;duration+=600;}}if(r!=2)p[j++]=45000-duration;}return p;}
 public class Bridge {
 @JavascriptInterface public boolean hasIr(){return ir!=null&&ir.hasIrEmitter();}
 @JavascriptInterface public String command(String profile,String key){if(!hasIr())return "No built-in IR blaster detected";Map<String,Integer> map;switch(profile){case "LG":map=CODES;break;case "Samsung":map=SAM;break;case "Sony":map=SONY;break;default:return "No IR profile available";}Integer c=map.get(key);if(c==null)return "Unsupported button for this profile";try{ir.transmit(profile.equals("Sony")?40000:38000,profile.equals("Sony")?sony(c):profile.equals("Samsung")?samsung(c):pattern(c));return "IR sent: "+key+" (TV response not confirmed)";}catch(RuntimeException e){return "IR transmission failed: "+e.getMessage();}}
 }
 @Override protected void onDestroy(){view.removeJavascriptInterface("NativeRemote");view.destroy();super.onDestroy();}
}
