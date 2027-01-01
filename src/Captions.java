package app.focus.bsearch;
import android.view.*;
import android.widget.*;
import android.content.SharedPreferences;
import java.util.*;
import org.json.JSONObject;

final class Captions implements Runnable {
 final Cinema host;
 final TextView button,label;
 final SharedPreferences prefs;
 final ArrayList<Subtitle> options=new ArrayList<>();
 Subtitle.Timeline timeline;
 Subtitle selected;
 Bili api;long aid,cid;
 int request,offset;
 boolean querying,showAfter,loading;
 Captions(Cinema c){
   host=c;prefs=c.getSharedPreferences("subtitles",0);
   label=c.text("");label.setTextSize(15);label.setMaxLines(3);label.setVisibility(8);
   label.setBackground(c.rounded(0x99000000,5));label.setShadowLayer(3,0,1,0xff000000);
   label.setPadding(c.dp(7),c.dp(2),c.dp(7),c.dp(2));
   FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,81);
   lp.leftMargin=lp.rightMargin=c.dp(10);c.root.addView(label,lp);
   button=c.text("字幕");button.setContentDescription("字幕语言和开关");
   button.setBackground(c.rounded(0x85000000,14));button.setOnClickListener(v->menu());
   FrameLayout.LayoutParams corner=new FrameLayout.LayoutParams(c.dp(50),c.dp(32),Gravity.TOP|Gravity.END);
   corner.topMargin=c.dp(8);corner.rightMargin=c.dp(10);c.root.addView(button,corner);
   layout();
 }
 void layout(){
   boolean open=host.controls.getVisibility()==0;
   button.setVisibility(open?0:8);
   FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)label.getLayoutParams();
   lp.bottomMargin=host.dp(open?59:12);label.setLayoutParams(lp);
   label.setTextSize(host.full?21:15);
 }
 void reset(){
   request++;options.clear();selected=null;timeline=null;api=null;querying=loading=showAfter=false;
   label.setVisibility(8);button.setTextColor(-1);host.root.removeCallbacks(this);
 }
 void bind(Bili client,long av,long part){
   api=client;aid=av;cid=part;
   if(!prefs.getString("language","").isEmpty())query(false);
 }
 void message(String s){Toast.makeText(host,s,Toast.LENGTH_SHORT).show();}
 void query(boolean interactive){
   showAfter|=interactive;
   if(querying)return;
   querying=true;
   final int id=++request;final Bili client=api;final long av=aid,part=cid;
   host.pool.execute(()->{
     ArrayList<Subtitle> found=new ArrayList<>();boolean ok=false;
     for(String endpoint:new String[]{"player/v2","player/wbi/v2"}){
       try{
         JSONObject response=client.api(endpoint+"?aid="+av+"&cid="+part);
         if(response.optLong("cid",part)!=part||response.optLong("aid",av)!=av)continue;
         found.addAll(Subtitle.list(response));ok=true;
         if(!found.isEmpty())break;
       }catch(Exception ignored){}
     }
     final boolean success=ok;
     host.runOnUiThread(()->{
       if(id!=request)return;
       querying=false;options.addAll(found);
       boolean open=showAfter;showAfter=false;
       if(options.isEmpty()){
         if(open)message(success?"当前分 P 暂无可用字幕，请确认已登录":"字幕列表读取失败，请重试");
         return;
       }
       if(open&&host.foreground){menu();return;}
       String code=prefs.getString("language","");
       for(Subtitle sub:options)if(code.equals(sub.code)){choose(sub,false);break;}
     });
   });
 }
 void menu(){
   host.show();
   if(api==null){message("视频信息加载中");return;}
   if(options.isEmpty()){message("正在读取字幕…");query(true);return;}
   if(host.sheet!=null)return;
   ScrollView sheet=host.sheet=new ScrollView(host);sheet.setClickable(true);sheet.setBackgroundColor(0xeb11141b);
   LinearLayout box=new LinearLayout(host);box.setOrientation(1);box.setPadding(host.dp(14),host.dp(8),host.dp(14),host.dp(10));sheet.addView(box);
   TextView close=host.text("完成");close.setGravity(21);close.setTextColor(0xffff9bb6);close.setOnClickListener(v->host.dismissSheet());box.addView(close,-1,host.dp(38));
   if(selected!=null){
     LinearLayout sync=new LinearLayout(host);box.addView(sync,-1,host.dp(42));
     TextView value=host.text("");
     for(int step:new int[]{-500,0,500}){
       TextView b=step==0?value:host.text(step<0?"提前 0.5 秒":"延后 0.5 秒");
       sync.addView(b,new LinearLayout.LayoutParams(0,-1,1));
       b.setOnClickListener(v->{offset=step==0?0:Math.max(-60000,Math.min(60000,offset+step));
         prefs.edit().putInt("delay"+cid+selected.code,offset).apply();
         value.setText(String.format(Locale.US,"%+.1fs · 复位",offset/1000f));run();});
     }
     value.setText(String.format(Locale.US,"%+.1fs · 复位",offset/1000f));
   }
   for(int i=-1;i<options.size();i++){
     Subtitle sub=i<0?null:options.get(i);
     TextView line=host.text(sub==null?"关闭字幕":sub.name);
     line.setGravity(19);line.setPadding(host.dp(12),0,0,0);
     if(sub==selected){line.setTextColor(0xffff99b5);line.setBackground(host.rounded(0x1cffffff,10));}
     line.setOnClickListener(v->{host.dismissSheet();choose(sub,true);});box.addView(line,-1,host.dp(42));
   }
   host.root.addView(sheet,-1,-1);
 }
 void choose(Subtitle sub,boolean interactive){
   final int id=++request;loading=false;
   if(sub==null){
     selected=null;timeline=null;button.setTextColor(-1);label.setVisibility(8);
     prefs.edit().remove("language").apply();host.root.removeCallbacks(this);return;
   }
   if(sub==selected)return;
   final Bili client=api;loading=true;
   if(interactive)message("正在加载"+sub.name+"字幕");
   host.pool.execute(()->{
     try{
       Subtitle.Timeline loaded=new Subtitle.Timeline(new JSONObject(new String(client.get(sub.url,false),"UTF-8")));
       if(loaded.lines.isEmpty())throw new IllegalArgumentException();
       host.runOnUiThread(()->{
         if(id!=request)return;
         loading=false;selected=sub;offset=prefs.getInt("delay"+cid+sub.code,0);timeline=loaded;button.setTextColor(0xffff99b5);
         prefs.edit().putString("language",sub.code).apply();run();
       });
     }catch(Exception e){host.runOnUiThread(()->{
       if(id!=request)return;
       loading=false;if(interactive)message("字幕加载失败，请重新选择");
     });}
   });
 }
 @Override public void run(){
   host.root.removeCallbacks(this);
   if(!host.visible||host.player==null||timeline==null)return;
   if(host.failed||host.player.getPlaybackState()==androidx.media3.common.Player.STATE_ENDED){label.setVisibility(8);return;}
   long ms=host.player.getContentPosition()-offset;
   String text=timeline.at(ms);
   host.setLabel(label,text);label.setVisibility(text.isEmpty()?8:0);
   if(host.player.isPlaying()){
     long next=timeline.next(ms);
     if(next!=Long.MAX_VALUE)host.root.postDelayed(this,Math.max(12,Math.min(120,(long)((next-ms)/host.player.getPlaybackParameters().speed))));
   }
 }
}
