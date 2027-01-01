package app.focus.bsearch;
import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.*;
import androidx.media3.exoplayer.source.*;
import java.util.*;

public class Cinema extends Activity {
 ExoPlayer player;
 FrameLayout root;
 SurfaceView picture;
 LinearLayout controls;
 TextView toggle,time,info,speed,quality;
 SeekBar seek;
 boolean holding,scrubbing;
 float rate=1,aspect=16f/9;
 long start,preview;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView text(String s){
   TextView t=new TextView(this);t.setText(s);t.setTextColor(-1);t.setTextSize(13);t.setGravity(17);t.setPadding(dp(1),0,dp(1),0);return t;
 }
 void conceal(){controls.setVisibility(8);if(captions!=null)captions.layout();}
 final Runnable hide=()->{if(player!=null&&player.isPlaying()&&!scrubbing)conceal();};
 void show(){controls.setVisibility(0);if(captions!=null)captions.layout();root.removeCallbacks(hide);root.postDelayed(hide,2600);}
 void fit(){
   int w=root.getWidth(),h=root.getHeight();
   if(w*h==0)return;
   if(controls!=null){controls.getLayoutParams().height=Math.max(dp(64),Math.round(h*(full?.35f:.46f)));controls.requestLayout();}
   picture.setLayoutParams(new FrameLayout.LayoutParams(Math.min(w,Math.round(h*aspect)),Math.min(h,Math.round(w/aspect)),17));
 }
 String fmt(long ms){return String.format(Locale.US,"%d:%02d",ms/60000,ms/1000%60);}
 android.graphics.Bitmap cover;
 boolean primed;
 long sampleStart;
 int initialFrames,initialDrops;
 void sample(){
   sampleStart=android.os.SystemClock.elapsedRealtime();
   androidx.media3.exoplayer.DecoderCounters c=player.getVideoDecoderCounters();
   if(c!=null){c.ensureUpdated();initialFrames=c.renderedOutputBufferCount;initialDrops=c.droppedBufferCount;}
   else {initialFrames=initialDrops=0;}
 }
 boolean steady(){
   BoostFactory f=background.factory(player);
   androidx.media3.exoplayer.DecoderCounters c=player.getVideoDecoderCounters();
   if(c==null||f==null)return false;
   c.ensureUpdated();
   if(c.droppedBufferCount!=initialDrops||c.renderedOutputBufferCount<initialFrames){sample();return false;}
   return Policy.steady(android.os.SystemClock.elapsedRealtime(),sampleStart,f.unstableAt,f.latestFrame,c.renderedOutputBufferCount-initialFrames);
 }
 final Runnable preheat=()->{
   if(!holding&&!scrubbing&&this.foreground&&player!=null&&player.isPlaying()&&this.background!=null){
     sample();this.background.prime(player,true);primed=true;
   }
 };
 void cancelPrime(){
   root.removeCallbacks(preheat);
   if(primed&&background!=null&&player!=null)background.prime(player,false);
   primed=false;
 }
 Watch watch;
 boolean pendingBoost;
 final Runnable tryBoost=new Runnable(){
   public void run(){
     if(!pendingBoost||player==null)return;
     if(!foreground||scrubbing||!player.getPlayWhenReady()||player.getPlaybackState()==Player.STATE_ENDED){endHold();return;}
     if(!player.isPlaying()||!Policy.ready(player.getTotalBufferedDuration(),player.getDuration()-player.getCurrentPosition())){
       info.setText("2× 等待缓冲 · 松手取消");info.setVisibility(0);
       root.postDelayed(this,160);return;
     }
     if(!primed)preheat.run();
     if(!steady()){
       info.setText("2× 等待画面稳定 · 松手取消");info.setVisibility(0);
       root.postDelayed(this,60);return;
     }
     pendingBoost=false;holding=true;

     player.setPlaybackSpeed(2f);
     info.setTranslationY(-root.getHeight()*.33f);info.setText("▶▶  2×");info.setVisibility(0);
     root.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
   }
 };
 int screenChoice(){
   android.util.DisplayMetrics dm=new android.util.DisplayMetrics();
   getWindowManager().getDefaultDisplay().getRealMetrics(dm);
   int index=0;double best=Double.POSITIVE_INFINITY;
   for(int i=0;i<tracks.size();i++){
     Bili.Track t=tracks.get(i);
     if(requestedQuality>0&&t.id==requestedQuality)return i;
     double dist=Policy.distance(t.w,t.h,dm.widthPixels,dm.heightPixels);
     if(dist<best){best=dist;index=i;}
   }
   return index;
 }
 void endHold(){
   root.removeCallbacks(tryBoost);if(pendingBoost){pendingBoost=false;info.setText("");info.setVisibility(8);}
   cancelPrime();
   if(holding){holding=false;player.setPlaybackSpeed(rate);info.setText("");info.setVisibility(8);}
 }
 void playPause(){
   if(failed){load(link);return;}if(tracks.isEmpty())return;
   if(player.getPlaybackState()==Player.STATE_ENDED)player.seekTo(0);
   if(player.getPlayWhenReady()&&player.getPlaybackState()!=Player.STATE_ENDED)player.pause();else player.play();
   show();
 }
 LinearLayout column,buttons;
 android.webkit.WebView details;TextView dm,expand,back;
 Danmaku comments;Captions captions;
 boolean full,foreground,failed;
 int generation,choice,requestedQuality;
 String ua,script,link;
 long initial;
 ArrayList<Bili.Track> tracks=new ArrayList<>();
 java.util.concurrent.ExecutorService pool=java.util.concurrent.Executors.newFixedThreadPool(3);
 static String videoId(android.net.Uri u){
   String h=u.getHost();
   if(!"https".equals(u.getScheme())||!("www.bilibili.com".equals(h)||"m.bilibili.com".equals(h)||"activity.bilibili.com".equals(h)||"bilibili.com".equals(h)))return null;
   String id=null;
   if(u.getPathSegments().size()>=2&&"video".equals(u.getPathSegments().get(0)))id=u.getPathSegments().get(1);
   if(id==null)id=u.getQueryParameter("bvid");
   if(id==null)id=u.getQueryParameter("bv_id");
   if(id==null&&u.getQueryParameter("aid")!=null)id="av"+u.getQueryParameter("aid");
   return id!=null&&id.matches("BV[a-zA-Z0-9]+|av[0-9]+")?id:null;
 }
 int number(String s,int fallback){try{return Math.max(fallback,Integer.parseInt(s));}catch(Exception e){return fallback;}}
 void layout(){
   root.setLayoutParams(new LinearLayout.LayoutParams(-1,full?0:Math.round(column.getWidth()*9f/16),full?1:0));
   details.setVisibility(full?8:0);header.setVisibility(full?8:0);expand.setContentDescription(full?"退出全屏":"全屏");comments.arrange();
 }
 void fullscreen(boolean on){
   full=on;column.setBackgroundColor(on?0xff000000:-1);setRequestedOrientation(on?6:1);
   getWindow().getDecorView().setSystemUiVisibility(on?5894:0);
   column.requestApplyInsets();layout();show();
 }
 void load(String url){
   if(watch!=null){watch.close();watch=null;}
   final int ticket=++generation;captions.reset();
   android.net.Uri u=android.net.Uri.parse(url);String id=videoId(u);
   if(id==null){finish();return;}
   int part=number(u.getQueryParameter("p"),1);
   initial=number(u.getQueryParameter("t"),0)*1000L;
   link="https://www.bilibili.com/video/"+id+"/?p="+part;
   cover=null;videoTitle="纯净b站";
   if(background!=null&&foreground)background.select(player,videoTitle,null);
   failed=false;awaitPlay=false;endHold();updateDm();player.stop();player.clearMediaItems();tracks.clear();comments.set(new ArrayList<>());
   seek.setProgress(0);seek.setSecondaryProgress(0);quality.setText("画质");time.setText("");info.setText("正在加载…");controls.setVisibility(0);captions.layout();
   details.loadDataWithBaseURL(link,"<body style='font:15px sans-serif;padding:12px;color:#888'>正在读取视频信息…</body>","text/html","UTF-8",link);
   Bili api=new Bili(ua,android.webkit.CookieManager.getInstance().getCookie("https://api.bilibili.com/"));
   pool.execute(()->{
     try{
       org.json.JSONObject data=api.api("web-interface/view?"+(id.startsWith("av")?"aid="+id.substring(2):"bvid="+id));
       long aid=data.getLong("aid"),cid=data.getJSONArray("pages").getJSONObject(part-1).getLong("cid");
       String json=android.util.Base64.encodeToString(data.toString().getBytes("UTF-8"),android.util.Base64.NO_WRAP);
       runOnUiThread(()->{
         if(ticket!=generation)return;
         String html="<!doctype html><meta charset=utf-8><meta name=viewport content='width=device-width,initial-scale=1'><body><script>window.zsDefaults=["+comments.small*5+","+Math.round(comments.large/0.18f)+","+comments.alpha+","+comments.area+"];window.__INITIAL_STATE__={videoData:JSON.parse(new TextDecoder().decode(Uint8Array.from(atob('"+json+"'),c=>c.charCodeAt(0))))};"+script+"</script></body>";
         details.loadDataWithBaseURL(link,html,"text/html","UTF-8",link);
       });
       pool.execute(()->{try{
         ArrayList<Bili.Line> lines=api.comments(cid);
         runOnUiThread(()->{if(ticket==generation){comments.set(lines);}});
       }catch(Exception ignored){runOnUiThread(()->{if(ticket==generation)updateDm();});}});
       ArrayList<Bili.Track> available=api.tracks(aid,cid);
       String pic=data.optString("pic","");
       org.json.JSONObject page=data.getJSONArray("pages").getJSONObject(part-1);
       if(pic.isEmpty()&&!page.optString("first_frame","").isEmpty())pic=page.optString("first_frame");
       final String image=pic;
       pool.execute(()->{
         try{
           android.graphics.Bitmap art=api.artwork(image);
           if(art==null&&!image.equals(data.optString("pic")))art=api.artwork(data.optString("pic"));
           final android.graphics.Bitmap result=art;
           runOnUiThread(()->{
             if(ticket!=generation||result==null)return;
             cover=result;if(background!=null)background.artwork(player,result);
           });
         }catch(Exception ignored){}
       });
       runOnUiThread(()->{
         if(ticket!=generation)return;
         tracks=available;videoTitle=data.optString("title","纯净b站");if(foreground)background.select(player,videoTitle,cover);
         int index=screenChoice();
         watch=new Watch(this,api,aid,cid);
         initial=watch.resume(initial,page.optLong("duration",0)*1000L);
         if(initial>0)Toast.makeText(this,"从 "+fmt(initial)+" 继续播放",Toast.LENGTH_SHORT).show();
         select(index,initial,true);captions.bind(api,aid,cid);
       });
     }catch(Exception e){runOnUiThread(()->{if(ticket==generation){fail();if(tracks.isEmpty())details.evaluateJavascript("if(!document.getElementById('zsPanel'))document.body.textContent='暂时无法读取视频，请点击上方重试'",null);}});}
   });
 }
 int route,sourceTicket;
 void select(int index,long pos,boolean play){openRoute(index,pos,play,0);}
 void openRoute(int index,long pos,boolean play,int path){
   sourceTicket++;route=path;
   try{
     endHold();choice=index;failed=false;
     Bili.Track track=tracks.get(index);quality.setText(track.label);
     background.factory(player).sourceFps=(float)track.fps;
     DefaultHttpDataSource.Factory http=new DefaultHttpDataSource.Factory().setConnectTimeoutMs(5000).setReadTimeoutMs(8000).setUserAgent(ua).setDefaultRequestProperties(Collections.singletonMap("Referer","https://www.bilibili.com/"));
     ProgressiveMediaSource.Factory factory=new ProgressiveMediaSource.Factory(http).setLoadErrorHandlingPolicy(new androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy(1));
     MediaSource source=factory.createMediaSource(MediaItem.fromUri(track.urls.get(path)));
     if(!track.audio.isEmpty())source=new MergingMediaSource(false,false,source,factory.createMediaSource(MediaItem.fromUri(track.sounds.get(path))));
     player.setMediaSource(source,pos);player.setPlaybackSpeed(rate);player.prepare();
     awaitPlay=play&&!foreground;player.setPlayWhenReady(play&&foreground);show();
   }catch(RuntimeException e){fail();}
 }
 TextView center,position;
 ScrollView sheet;
 LinearLayout header;
 android.graphics.drawable.GradientDrawable rounded(int color,int radius){
   android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
   d.setColor(color);d.setCornerRadius(dp(radius));return d;
 }
 void choose(){
   if(sheet!=null)return;
   sheet=new ScrollView(this);sheet.setBackgroundColor(0xeb11141b);sheet.setClickable(true);
   LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(14),dp(10),dp(14),dp(10));sheet.addView(box);
   LinearLayout top=new LinearLayout(this);box.addView(top,-1,dp(40));
   TextView caption=text("清晰度 · 适配屏幕");caption.setGravity(19);top.addView(caption,new LinearLayout.LayoutParams(0,-1,1));
   TextView retry=text("刷新"),close=text("完成");close.setTextColor(0xffff9bb6);
   retry.setOnClickListener(v->{dismissSheet();load(link);});close.setOnClickListener(v->dismissSheet());
   top.addView(retry,dp(46),-1);top.addView(close,dp(46),-1);
   LinearLayout row=null;int per=Math.max(1,(root.getWidth()-dp(28))/dp(86));
   for(int i=0;i<tracks.size();i++){
     if(i%per==0){row=new LinearLayout(this);box.addView(row,-1,dp(48));}
     final int j=i;
     TextView t=text(tracks.get(i).label);t.setBackground(rounded(0x1cffffff,10));if(i==choice)t.setTextColor(0xffff99b5);
     LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(79),dp(40));lp.setMargins(0,dp(7),dp(7),0);row.addView(t,lp);
     t.setOnClickListener(v->{dismissSheet();requestedQuality=tracks.get(j).id;if(j!=choice||failed)select(j,player.getCurrentPosition(),failed||player.getPlayWhenReady());});
   }
   if(!tracks.isEmpty()){
     Bili.Track t=tracks.get(choice);
     if(t.w>0&&t.h>0)box.addView(text("当前 "+t.w+" × "+t.h+"  ·  "+(requestedQuality>0?"手动选择":"按屏幕选择")),-1,dp(34));
   }
   if(tracks.isEmpty())box.addView(text("当前视频未提供可切换的清晰度"),-1,dp(42));
   root.addView(sheet,-1,-1);
 }
 void dismissSheet(){if(sheet!=null){root.removeView(sheet);sheet=null;show();}}
 void updateDm(){
   dm.setText(comments.enabled?"弹幕":"弹幕关");dm.setTextColor(comments.enabled?0xffff99b5:-1);
 }
 class Symbol extends TextView {
   final boolean zoom,largeIcon;
   final android.graphics.Paint paint=new android.graphics.Paint(1);
   Symbol(boolean z,boolean large){super(Cinema.this);zoom=z;largeIcon=large;paint.setColor(-1);setGravity(17);setTextSize(12);setTextColor(-1);}
   protected void onDraw(android.graphics.Canvas canvas){
     if(!zoom&&failed&&!largeIcon){super.onDraw(canvas);return;}
     canvas.save();canvas.translate(getWidth()/2f,getHeight()/2f);float unit=dp(largeIcon?27:21)/24f;canvas.scale(unit,unit);
     if(zoom){
       paint.setStrokeWidth(2);
       for(int i=0;i<4;i++){canvas.drawRect(-9,-9,-2,-7,paint);canvas.drawRect(-9,-9,-7,-2,paint);canvas.rotate(90);}
     }else if(!largeIcon&&player!=null&&player.getPlayWhenReady()&&player.getPlaybackState()!=Player.STATE_ENDED){
       canvas.drawRect(-7,-8,-2,8,paint);canvas.drawRect(2,-8,7,8,paint);
     }else{
       android.graphics.Path path=new android.graphics.Path();path.moveTo(-6,-9);path.lineTo(9,0);path.lineTo(-6,9);path.close();canvas.drawPath(path,paint);
     }
     canvas.restore();
   }
 }
 void ui(){
   header=new LinearLayout(this);header.setBackgroundColor(-1);column.addView(header,0,new LinearLayout.LayoutParams(-1,dp(42)));
   back=text("‹  返回");back.setTextColor(0xff252737);back.setTextSize(15);back.setOnClickListener(v->onBackPressed());header.addView(back,dp(72),-1);
   header.addView(new View(this),new LinearLayout.LayoutParams(0,-1,1));
   String cookies=android.webkit.CookieManager.getInstance().getCookie("https://www.bilibili.com/");
   if(cookies==null||!cookies.contains("DedeUserID=")){
     TextView login=text("登录");login.setTextColor(0xffd33866);login.setTextSize(15);
     login.setOnClickListener(v->{setResult(RESULT_FIRST_USER);finish();});header.addView(login,dp(58),-1);
   }
   controls=new LinearLayout(this);controls.setOrientation(1);
   controls.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0,0xbb000000}));
   root.addView(controls,new FrameLayout.LayoutParams(-1,dp(100),80));
   controls.setGravity(80);controls.setPadding(dp(10),0,dp(10),dp(17));
   buttons=new LinearLayout(this);buttons.setGravity(17);controls.addView(buttons,-1,dp(40));
   toggle=new Symbol(false,false);toggle.setContentDescription("播放");toggle.setOnClickListener(v->playPause());buttons.addView(toggle,dp(38),-1);
   time=text("");time.setGravity(19);time.setSingleLine();time.setAutoSizeTextTypeUniformWithConfiguration(8,12,1,2);buttons.addView(time,new LinearLayout.LayoutParams(0,-1,1));
   dm=text("");updateDm();dm.setOnClickListener(v->{comments.toggle();updateDm();if(comments.enabled&&comments.lines.isEmpty())Toast.makeText(this,"当前暂无可用弹幕",0).show();show();});
   buttons.addView(dm,dp(51),-1);
   quality=text("画质");quality.setOnClickListener(v->choose());quality.setSingleLine();quality.setAutoSizeTextTypeUniformWithConfiguration(9,13,1,2);buttons.addView(quality,dp(57),-1);
   speed=text("1×");buttons.addView(speed,dp(44),-1);
   expand=new Symbol(true,false);expand.setContentDescription("全屏");expand.setOnClickListener(v->fullscreen(!full));buttons.addView(expand,dp(38),-1);
   center=new Symbol(false,true);center.setBackground(rounded(0x80111419,24));center.setVisibility(8);root.addView(center,new FrameLayout.LayoutParams(dp(48),dp(48),17));
   info=text("");info.setBackground(rounded(0xb0111111,10));info.setPadding(dp(12),dp(3),dp(12),dp(3));root.addView(info,new FrameLayout.LayoutParams(-2,-2,17));
   position=text("");position.setTextSize(16);position.setBackground(rounded(0xd910111a,12));position.setPadding(dp(17),dp(11),dp(17),dp(11));position.setVisibility(8);
   root.addView(position,new FrameLayout.LayoutParams(-2,-2,17));
   seek=new SeekBar(this){
     final android.graphics.Paint p=new android.graphics.Paint(1);
     protected synchronized void onDraw(android.graphics.Canvas c){
       float x=getWidth()*(float)getProgress()/getMax(),h=getHeight();
       p.setColor(0x60ffffff);c.drawRect(0,h-dp(3),getWidth(),h,p);
       p.setColor(0xffff6994);c.drawRect(0,h-dp(3),x,h,p);
       if(isPressed()){p.setColor(-1);c.drawCircle(x,h-dp(5),dp(5),p);}
     }
   };
   seek.setPadding(0,0,0,0);seek.setThumb(null);seek.setBackground(null);seek.setMax(10000);
   root.addView(seek,new FrameLayout.LayoutParams(-1,dp(20),80));
 }
 void previewAt(long pos){
   String stamp=fmt(pos)+" / "+fmt(player.getDuration());time.setText(stamp);position.setText(stamp);position.setVisibility(0);
 }
 void fail(){
   failed=true;awaitPlay=false;info.setText("暂时无法播放 · 点此重试");show();
 }
 void setup(){
   ua=getIntent().getStringExtra("ua");
   try(Scanner s=new Scanner(getAssets().open("focus.js"),"UTF-8")){script=s.useDelimiter("\\A").next();}catch(Exception e){throw new RuntimeException(e);}
   column=new LinearLayout(this);column.setOrientation(1);column.setBackgroundColor(-1);setContentView(column);
   column.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),full?0:i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),full?0:i.getSystemWindowInsetBottom());return i;});
   root=new FrameLayout(this);root.setBackgroundColor(0xff000000);column.addView(root,-1,dp(200));
   details=new android.webkit.WebView(this);column.addView(details,new LinearLayout.LayoutParams(-1,0,1));
   android.webkit.WebSettings settings=details.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setUserAgentString(ua);
   details.addJavascriptInterface(new Object(){
     @android.webkit.JavascriptInterface public void settings(int a,int b,int c,int d){
       if(a<30||a>120||b<40||b>150||c<10||c>100||d<20||d>100)return;
       runOnUiThread(()->{
         if(isDestroyed())return;
         comments.small=Math.round(a*.2f);comments.large=Math.round(b*.18f);comments.alpha=c;comments.area=d;
         comments.arrange();comments.prefs.edit().putInt("small",comments.small).putInt("large",comments.large).putInt("alpha",c).putInt("area",d).apply();
       });
     }
   },"ZsOptions");
   details.setWebViewClient(new android.webkit.WebViewClient(){
     public boolean shouldOverrideUrlLoading(android.webkit.WebView v,android.webkit.WebResourceRequest request){
       android.net.Uri u=request.getUrl();
       if(request.isForMainFrame()){
         if("passport.bilibili.com".equals(u.getHost())){setResult(RESULT_FIRST_USER);finish();}
         else if(videoId(u)!=null){
           if("1".equals(u.getQueryParameter("zs_season"))||videoId(u).equals(videoId(android.net.Uri.parse(link))))load(u.toString());
           else {player.pause();startActivity(new android.content.Intent(Cinema.this,Cinema.class).putExtra("link",u.toString()).putExtra("ua",ua));}
         }
       }
       return true;
     }
   });
   column.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(r-l!=or-ol)layout();});
   picture=new SurfaceView(this);root.addView(picture,-1,-1);
   root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(r-l!=or-ol||b-t!=ob-ot)fit();});
   comments=new Danmaku(this);root.addView(comments,-1,-1);
   ui();
 }
 public void onCreate(Bundle state){
   super.onCreate(state);setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
   setup();captions=new Captions(this);conceal();
   speed.setOnLongClickListener(v->{
     android.content.SharedPreferences prefs=getSharedPreferences("engine",0);
     new android.app.AlertDialog.Builder(this).setTitle("倍速处理方式 · 下次打开视频生效")
       .setSingleChoiceItems(new String[]{"系统变速（低延迟）","播放器变速（默认）"},prefs.getBoolean("systemSpeed13",false)?0:1,(dialog,index)->{
         prefs.edit().putBoolean("systemSpeed13",index==0).apply();dialog.dismiss();
       }).setNegativeButton("取消",null).show();return true;
   });
   speed.setOnClickListener(v->{endHold();rate=rate==1?1.25f:rate==1.25f?1.5f:rate==1.5f?2f:rate==2f?.75f:1f;player.setPlaybackSpeed(rate);speed.setText((rate==1?"1":rate==2?"2":String.valueOf(rate))+"×");show();});
   seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
     public void onStartTrackingTouch(SeekBar s){scrubbing=true;show();}
     public void onProgressChanged(SeekBar s,int p,boolean user){if(user&&player!=null&&player.getDuration()>0){preview=player.getDuration()*p/10000;previewAt(preview);}}
     public void onStopTrackingTouch(SeekBar s){if(player!=null&&player.getDuration()>0)player.seekTo(player.getDuration()*s.getProgress()/10000);scrubbing=false;position.setVisibility(8);show();}
   });
   GestureDetector detector=new GestureDetector(this,new GestureDetector.SimpleOnGestureListener(){
     public boolean onDown(MotionEvent e){if(player==null)return false;start=player.getCurrentPosition();
       preheat.run();return true;}
     public void onLongPress(MotionEvent e){if(!holding&&!scrubbing&&player!=null&&player.isPlaying()){
       root.removeCallbacks(preheat);pendingBoost=true;tryBoost.run();
     }}
     public boolean onSingleTapConfirmed(MotionEvent e){if(failed)load(link);else if(controls.isShown())conceal();else show();return true;}
     public boolean onDoubleTap(MotionEvent e){endHold();playPause();return true;}
     public boolean onScroll(MotionEvent a,MotionEvent b,float x,float y){
       if(!holding)endHold();if(a==null||holding||player.getDuration()<=0)return false;
       float dx=b.getX()-a.getX();
       if(!scrubbing&&Math.abs(dx)<=Math.abs(b.getY()-a.getY()))return false;
       scrubbing=true;show();
       preview=Math.max(0,Math.min(player.getDuration(),start+(long)(dx/root.getWidth()*Math.min(player.getDuration(),120000))));
       previewAt(preview);seek.setProgress((int)(10000*preview/player.getDuration()));return true;
     }
   });
   root.setOnTouchListener((v,e)->{
     if(player==null)return true;
     detector.onTouchEvent(e);
     if(e.getActionMasked()==1||e.getActionMasked()==3){
       endHold();
       if(scrubbing&&e.getActionMasked()==1)player.seekTo(preview);
       scrubbing=false;position.setVisibility(8);
     }
     return true;
   });
   try{
     bound=bindService(new android.content.Intent(this,Playback.class),connection,BIND_AUTO_CREATE);
     if(!bound)finish();
   }catch(RuntimeException e){finish();}
 }
 Playback background;boolean bound,visible,awaitPlay;
 String videoTitle="纯净b站";
 final android.content.ServiceConnection connection=new android.content.ServiceConnection(){
   public void onServiceConnected(android.content.ComponentName name,android.os.IBinder binder){
     if(isDestroyed()||isFinishing())return;
     background=((Playback.Local)binder).service();
     connect();
   }
   public void onServiceDisconnected(android.content.ComponentName name){background=null;finish();}
 };
 void connect(){
   try{
     player=background.create();
     if(foreground)background.select(player,videoTitle,cover);
     player.setVideoSurfaceView(picture);
     player.addListener(new Player.Listener(){
       public void onPlayerError(PlaybackException error){
         if(tracks.isEmpty()||route+1>=Math.min(8,tracks.get(choice).urls.size())){fail();return;}
         int ticket=sourceTicket,g=generation,next=route+1;
         long pos=Math.max(0,player.getCurrentPosition());
         boolean resume=player.getPlayWhenReady();
         root.post(()->{
           if(!isFinishing()&&!isDestroyed()&&player!=null&&ticket==sourceTicket&&g==generation){
             info.setText("切换同画质线路…");
             openRoute(choice,pos,resume,next);
           }
         });
       }
       public void onEvents(Player p,Player.Events events){
         if(player==p&&events.containsAny(Player.EVENT_POSITION_DISCONTINUITY,Player.EVENT_PLAYBACK_PARAMETERS_CHANGED,Player.EVENT_IS_PLAYING_CHANGED,Player.EVENT_PLAYBACK_STATE_CHANGED,Player.EVENT_PLAYER_ERROR))captions.run();
       }
       public void onVideoSizeChanged(VideoSize s){if(s.height>0){aspect=s.width*s.pixelWidthHeightRatio/s.height;fit();}}
       public void onPlayWhenReadyChanged(boolean ready,int reason){if(!ready)endHold();}
       public void onIsPlayingChanged(boolean on){comments.invalidate();root.setKeepScreenOn(on);if(!holding)show();}
     });
     load(getIntent().getStringExtra("link"));
     root.removeCallbacks(tick);root.post(tick);
   }catch(RuntimeException|LinkageError e){Toast.makeText(this,"无法初始化原生播放器",Toast.LENGTH_LONG).show();finish();}
 }
 void setLabel(TextView t,String s){if(!s.contentEquals(t.getText()))t.setText(s);}
 final Runnable tick=new Runnable(){public void run(){
   if(player==null||!visible)return;
   long d=player.getDuration(),pos=player.getCurrentPosition();
   boolean buffer=player.getPlaybackState()==Player.STATE_BUFFERING;
   if(!pendingBoost&&!failed&&!tracks.isEmpty())setLabel(info,buffer?"正在缓冲…":holding?"▶▶  2×":"");
   setLabel(toggle,failed?"重试":player.getPlaybackState()==Player.STATE_ENDED?"↻":player.getPlayWhenReady()?"Ⅱ":"▶");
   if(comments.enabled&&(!player.isPlaying()||!comments.animating))comments.invalidate();
      info.setVisibility(info.length()==0?8:0);
   info.setTranslationY(holding?-root.getHeight()*.33f:0);
   center.setVisibility(!failed&&!buffer&&!scrubbing&&controls.isShown()&&d>0&&(!player.getPlayWhenReady()||player.getPlaybackState()==Player.STATE_ENDED)?0:8);
   toggle.setContentDescription(toggle.getText().toString().equals("Ⅱ")?"暂停":"播放");
   if(!scrubbing&&d>0){
     setLabel(time,fmt(pos)+" / "+fmt(d));seek.setProgress((int)(pos*10000/d));seek.setSecondaryProgress((int)(player.getBufferedPosition()*10000/d));
   }
   root.postDelayed(this,300);
 }};
 public void onBackPressed(){
   if(sheet!=null){dismissSheet();return;}if(full){fullscreen(false);return;}
   details.evaluateJavascript("window.zsCloseUploads?.()",x->{if(!"true".equals(x))finish();});
 }
 protected void onStart(){
   super.onStart();visible=true;
   if(player!=null){
     player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_VIDEO,false).build());
     root.removeCallbacks(tick);root.post(tick);comments.invalidate();captions.run();
   }
 }
 protected void onResume(){
   super.onResume();checkClip=true;foreground=true;details.onResume();
   if(player!=null&&background!=null){
     background.select(player,videoTitle,cover);
     if(awaitPlay){awaitPlay=false;player.play();}
   }
 }
 protected void onStop(){
   visible=false;root.removeCallbacks(captions);root.removeCallbacks(tick);root.removeCallbacks(hide);
   if(player!=null&&!isFinishing())player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_VIDEO,true).build());
   super.onStop();
 }
 boolean checkClip,firstFocus=true;
 public void onWindowFocusChanged(boolean focus){
   super.onWindowFocusChanged(focus);
   if(!focus&&root!=null)endHold();
   if(!focus||!checkClip)return;
   checkClip=false;
   String clip=ClipboardVideo.read(this,firstFocus);
   firstFocus=false;
   if(clip==null||player==null||pool.isShutdown())return;
   ClipboardVideo.ask(this,()->openCopiedVideo(clip));
 }
 void openCopiedVideo(String clip){
   if(player==null||pool.isShutdown()||!foreground)return;
   int token=generation;
   pool.execute(()->{
     String url=null;
     try{url=VideoLink.resolve(clip,ua);}catch(Exception ignored){}
     final String dest=url;
     runOnUiThread(()->{
       if(token!=generation||!foreground||isFinishing()||isDestroyed())return;
       if(dest!=null)load(dest);
       else Toast.makeText(this,"视频链接解析失败",Toast.LENGTH_SHORT).show();
     });
   });
 }
 protected void onPause(){foreground=false;details.onPause();if(player!=null){endHold();if(isFinishing())player.pause();}super.onPause();}
 protected void onDestroy(){
   
   if(watch!=null)watch.close();root.removeCallbacks(tryBoost);
   captions.reset();root.removeCallbacks(preheat);generation++;pool.shutdownNow();root.removeCallbacks(tick);root.removeCallbacks(hide);
   if(player!=null&&background!=null){player.clearVideoSurfaceView(picture);background.release(player);player=null;}
   if(bound)unbindService(connection);
   column.removeView(details);details.destroy();super.onDestroy();
 }
}
