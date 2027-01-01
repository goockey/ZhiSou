package app.focus.bsearch;
import android.app.*;
import android.content.*;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import java.util.*;

public final class Playback extends Service implements Player.Listener {
 final class Local extends Binder {Playback service(){return Playback.this;}}
 private final Set<ExoPlayer> players=new HashSet<>();
 private final Handler handler=new Handler(Looper.getMainLooper());
 private ExoPlayer current;
 private final Map<ExoPlayer,BoostFactory> factories=new HashMap<>();
 private android.graphics.Bitmap cover,postedCover;
 private String postedTitle;
 private long postedDuration=-1;
 private int postedState=-1;
 BoostFactory factory(ExoPlayer p){return factories.get(p);}
 void prime(ExoPlayer p,boolean enable){
   BoostFactory factory=factories.get(p);
   if(factory!=null)factory.prime(p,enable);
 }
 void artwork(ExoPlayer p,android.graphics.Bitmap image){
   if(p!=current||cover==image)return;
   cover=image;
   if(running)publish();
 }
 private MediaSession session;
 private boolean running;
 private String title="纯净b站";
 private static final String CHANNEL="watch";
 private static final int ID=26;
 private final Runnable idle=()->{if(current==null||!current.getPlayWhenReady())dismiss();};
 @Override public IBinder onBind(Intent i){return new Local();}
 @Override public void onCreate(){
   super.onCreate();
   getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"视频播放",NotificationManager.IMPORTANCE_LOW));
   session=new MediaSession(this,"纯净b站");
   session.setCallback(new MediaSession.Callback(){
     public void onCustomAction(String action,Bundle args){if("stop".equals(action))command(action);}
     public void onPlay(){command("play");}
     public void onPause(){command("pause");}
     public void onStop(){command("stop");}
     public void onSeekTo(long ms){if(current!=null)current.seekTo(Math.max(0,ms));}
   });
   Intent open=new Intent(this,Main.class).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
   session.setSessionActivity(PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
 }
 ExoPlayer create(){
   BoostFactory factory=new BoostFactory(this);
   DefaultLoadControl load=new DefaultLoadControl(
      new androidx.media3.exoplayer.upstream.DefaultAllocator(true,C.DEFAULT_BUFFER_SEGMENT_SIZE),
      45000,90000,2200,3500,96*1024*1024,false,0,false){
     @Override public boolean shouldContinueLoading(LoadControl.Parameters p){
       return super.shouldContinueLoading(p) || (factory.preparing && p.playWhenReady
         && p.bufferedDurationUs<12000000L && getAllocator().getTotalBytesAllocated()<112*1024*1024);
     }
   };
   ExoPlayer p=new ExoPlayer.Builder(this,factory).setVideoChangeFrameRateStrategy(C.VIDEO_CHANGE_FRAME_RATE_STRATEGY_OFF).setLoadControl(load).setWakeMode(C.WAKE_MODE_LOCAL).build();
   p.setAudioAttributes(AudioAttributes.DEFAULT,true);p.setHandleAudioBecomingNoisy(true);
   factories.put(p,factory);players.add(p);return p;
 }
 void select(ExoPlayer p,String name,android.graphics.Bitmap image){
   if(current!=p){
     if(current!=null){current.removeListener(this);current.pause();}
     current=p;current.addListener(this);
   }
   title=name;cover=image;
   if(current.getPlayWhenReady())start();
   else if(running)publish();
 }
 void release(ExoPlayer p){
   if(p==current){p.removeListener(this);current=null;dismiss();}
   factories.remove(p);if(players.remove(p))p.release();
 }
 private PendingIntent action(String verb){
   return PendingIntent.getService(this,0,new Intent(this,Playback.class).setAction(verb),PendingIntent.FLAG_IMMUTABLE);
 }
 private void start(){
   if(!running){
     try{
       startForegroundService(new Intent(this,Playback.class).setAction("start"));
       running=true;session.setActive(true);
     }catch(RuntimeException denied){return;}
   }
   publish();
 }
 private void publish(){
   if(!running||current==null)return;
   handler.removeCallbacks(idle);
   boolean play=current.getPlayWhenReady()&&current.getPlaybackState()!=Player.STATE_ENDED;
   if(!play)handler.postDelayed(idle,180000);
   int state=!play?PlaybackState.STATE_PAUSED:current.isPlaying()?PlaybackState.STATE_PLAYING:PlaybackState.STATE_BUFFERING;
   long duration=Math.max(0,current.getDuration());
   boolean changed=postedCover!=cover||!title.equals(postedTitle)||postedDuration!=duration;
   if(changed){
     MediaMetadata.Builder metadata=new MediaMetadata.Builder()
       .putString(MediaMetadata.METADATA_KEY_TITLE,title)
       .putString(MediaMetadata.METADATA_KEY_ARTIST,"纯净b站")
       .putLong(MediaMetadata.METADATA_KEY_DURATION,duration);
     if(cover!=null)metadata.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART,cover);
     session.setMetadata(metadata.build());
     postedCover=cover;postedTitle=title;postedDuration=duration;
   }
   session.setPlaybackState(new PlaybackState.Builder().setActions(PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_STOP|PlaybackState.ACTION_SEEK_TO)
     .addCustomAction("stop","关闭",android.R.drawable.ic_menu_close_clear_cancel)
     .setState(state,current.getCurrentPosition(),current.isPlaying()?current.getPlaybackParameters().speed:0f).build());
   // Speed-only changes update the playback clock without reposting the image.
   if(!changed&&postedState==state)return;
   postedState=state;
   Notification notification=new Notification.Builder(this,CHANNEL)
     .setLargeIcon(cover).setContentTitle(title).setContentText("纯净b站").setSmallIcon(android.R.drawable.ic_media_play)
     .setContentIntent(session.getController().getSessionActivity()).setOnlyAlertOnce(true)
     .setOngoing(play).setDeleteIntent(action("stop"))
     .addAction(play?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,play?"暂停":"播放",action(play?"pause":"play"))
     .addAction(android.R.drawable.ic_menu_close_clear_cancel,"关闭",action("stop"))
     .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1)).build();
   startForeground(ID,notification);
 }
 private void dismiss(){
   handler.removeCallbacks(idle);session.setActive(false);postedState=-1;postedCover=null;postedTitle=null;if(current==null)cover=null;
   if(running){running=false;stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
 }
 private void command(String what){
   if(current==null)return;
   if("play".equals(what)){if(current.getPlaybackState()==Player.STATE_ENDED)current.seekTo(0);current.play();}
   if("pause".equals(what))current.pause();
   if("stop".equals(what)){current.pause();dismiss();}
 }
 @Override public int onStartCommand(Intent intent,int flags,int id){
   if(intent!=null)command(intent.getAction());
   if(!running)stopSelf(id);
   return START_NOT_STICKY;
 }
 @Override public void onEvents(Player p,Player.Events events){
   if(p!=current)return;
   if(p.getPlaybackState()==Player.STATE_ENDED||p.getPlayerError()!=null){dismiss();return;}
   if(p.getPlayWhenReady())start();else if(running)publish();
 }
 @Override public void onTaskRemoved(Intent root){command("stop");stopSelf();}
 @Override public void onDestroy(){
   dismiss();session.release();current=null;
   for(ExoPlayer p:players)p.release();players.clear();
   super.onDestroy();
 }
}
