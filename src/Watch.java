package app.focus.bsearch;
import android.content.SharedPreferences;
import android.os.*;
import androidx.media3.common.Player;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

final class Watch implements Player.Listener,Runnable {
 static final ExecutorService sender=Executors.newSingleThreadExecutor();
 final Handler handler=new Handler(Looper.getMainLooper());
 final Player player;final SharedPreferences prefs;
 final Bili api;final long aid,cid;
 final String key,user;
 boolean started,closed;
 long last=-1;
 volatile String status;
 Watch(Cinema host,Bili client,long aid,long cid){
   player=host.player;api=client;this.aid=aid;this.cid=cid;
   user=token(api.cookie,"DedeUserID");key=(user.isEmpty()?"local":user)+"-"+aid+"-"+cid;
   prefs=host.getSharedPreferences("positions",0);
   status=user.isEmpty()?"未登录，仅本机保存":"等待播放";
   player.addListener(this);
 }
 static String token(String cookies,String name){
   if(cookies!=null)for(String s:cookies.split(";")){s=s.trim();if(s.startsWith(name+"="))return s.substring(name.length()+1);}
   return "";
 }
 long resume(long explicit,long duration){
   long ms=explicit>0?explicit:prefs.getLong(key,0);
   return Policy.resume(ms,duration);
 }
 public void onIsPlayingChanged(boolean on){
   if(closed)return;
   handler.removeCallbacks(this);
   if(on){started=true;handler.postDelayed(this,last<0?2000:15000);}
   else if(started&&(!player.getPlayWhenReady()||player.getPlaybackState()==Player.STATE_ENDED))save();
 }
 public void onPlayWhenReadyChanged(boolean on,int reason){if(!on&&started&&!closed)save();}
 public void onPlaybackStateChanged(int state){if(state==Player.STATE_ENDED&&started)save();}
 public void run(){if(!closed&&player.isPlaying()){save();handler.postDelayed(this,15000);}}
 void close(){
   if(closed)return;
   if(started)save();
   closed=true;handler.removeCallbacks(this);player.removeListener(this);
 }
 void save(){
   long ms=player.getCurrentPosition(),duration=player.getDuration();
   boolean done=player.getPlaybackState()==Player.STATE_ENDED;
   if(done&&duration>0)ms=duration;
   if(!done&&ms<500)return;
   long seconds=ms/1000;
   if(done)prefs.edit().remove(key).apply();else prefs.edit().putLong(key,ms).apply();
   if(seconds==last||user.isEmpty())return;
   last=seconds;
   String csrf=token(api.cookie,"bili_jct");
   if(csrf.isEmpty()||token(api.cookie,"SESSDATA").isEmpty()){status="登录信息不完整，仅本机保存";return;}
   status="正在同步";
   sender.execute(()->{
     try{
       String current=android.webkit.CookieManager.getInstance().getCookie("https://api.bilibili.com/");
       if(!user.equals(token(current,"DedeUserID"))||!csrf.equals(token(current,"bili_jct"))){status="登录已变化，同步已停止";return;}
       int code=report(seconds,csrf);
       status=code==0?"B 站已接收进度 "+seconds+" 秒":"同步失败，返回码 "+code;
     }catch(Exception e){status="同步失败，仅本机保存";}
   });
 }
 int report(long sec,String csrf)throws Exception{
   HttpURLConnection c=(HttpURLConnection)new URL("https://api.bilibili.com/x/v2/history/report").openConnection();
   try{
     c.setInstanceFollowRedirects(false);c.setConnectTimeout(4000);c.setReadTimeout(5000);
     c.setRequestMethod("POST");c.setDoOutput(true);
     c.setRequestProperty("User-Agent",api.ua);c.setRequestProperty("Referer","https://www.bilibili.com/");
     c.setRequestProperty("Cookie",api.cookie);c.setRequestProperty("Content-Type","application/x-www-form-urlencoded");
     byte[] body=("aid="+aid+"&cid="+cid+"&progress="+sec+"&platform=android&csrf="+URLEncoder.encode(csrf,"UTF-8")).getBytes("UTF-8");
     c.setFixedLengthStreamingMode(body.length);
     try(OutputStream out=c.getOutputStream()){out.write(body);}
     if(c.getResponseCode()!=200)return c.getResponseCode();
     try(java.util.Scanner in=new java.util.Scanner(c.getInputStream(),"UTF-8")){
       return new JSONObject(in.useDelimiter("\\A").next()).getInt("code");
     }
   }finally{c.disconnect();}
 }
}
