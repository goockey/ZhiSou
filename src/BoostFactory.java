package app.focus.bsearch;
import android.content.Context;
import android.os.Handler;
import androidx.media3.common.Format;
import androidx.media3.exoplayer.*;
import androidx.media3.exoplayer.video.*;
import androidx.media3.exoplayer.mediacodec.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;

final class BoostFactory extends DefaultRenderersFactory {
 volatile long latestFrame,unstableAt;
 volatile int intentional;
 volatile float sourceFps,peakRequest;
 volatile boolean preparing;
 volatile long longestGap;
 final java.util.concurrent.atomic.AtomicLong gap=new java.util.concurrent.atomic.AtomicLong();
 private volatile PlayerMessage.Target primer;
 void prime(ExoPlayer player,boolean enable){
   preparing=enable;PlayerMessage.Target target=primer;
   if(target!=null)player.createMessage(target).setType(enable?1:0).send();
 }
 BoostFactory(Context c){super(c);setEnableDecoderFallback(true);
   if(c.getSharedPreferences("engine",0).getBoolean("systemSpeed13",false))setEnableAudioTrackPlaybackParams(true);}
 @Override protected void buildVideoRenderers(Context context,int extensions,MediaCodecSelector selector,
     boolean fallback,Handler handler,VideoRendererEventListener listener,long joinMs,ArrayList<Renderer> out){
   out.add(new MediaCodecVideoRenderer(context,getCodecAdapterFactory(),selector,joinMs,fallback,
        handler,listener,MAX_DROPPED_VIDEO_FRAME_COUNT_TO_NOTIFY){
     private long previousRelease;
     @Override protected float getCodecOperatingRateV23(float speed,Format format,Format[] formats){
       float request=super.getCodecOperatingRateV23(speed,format,formats);
       float fps=sourceFps;
       if(request<=0 && fps>=1 && fps<=120)request=speed*fps;
       if(speed>=1.99f)peakRequest=request;
       return request;
     }
     private final BoostCadence cadence=new BoostCadence();
     {
       // Runs on the playback looper. Only the decoder operating rate changes.
       primer=(type,payload)->{
         if(getState()!=Renderer.STATE_STARTED)return;
         float current=getPlaybackSpeed();
         if(current<1.99f)setPlaybackSpeed(current,type==1?2f:current);
       };
     }
     @Override protected void onStopped(){
       previousRelease=0;super.onStopped();
     }
     @Override protected void onPositionReset(long pos,boolean joining)throws ExoPlaybackException{
       previousRelease=0;cadence.reset();super.onPositionReset(pos,joining);
     }
     @Override public void setPlaybackSpeed(float current,float target)throws ExoPlaybackException{
       if(current!=getPlaybackSpeed())cadence.reset();
       super.setPlaybackSpeed(current,preparing?2f:target);
     }
     @Override protected boolean processOutputBuffer(long position,long elapsed,MediaCodecAdapter codec,
         ByteBuffer data,int index,int flags,int count,long pts,boolean decodeOnly,boolean last,Format format)
         throws ExoPlaybackException{
       // Let Media3 schedule retained frames against the original audio clock.
       long time=pts-getOutputStreamOffsetUs();
       if(codec!=null&&!decodeOnly&&getState()==Renderer.STATE_STARTED&&cadence.skip(time,getPlaybackSpeed(),last,sourceFps>0?sourceFps:format.frameRate)){
         intentional++;skipOutputBuffer(codec,index,time);
         return true;
       }
       return super.processOutputBuffer(position,elapsed,codec,data,index,flags,count,pts,decodeOnly,last,format);
     }
     @Override protected void renderOutputBufferV21(MediaCodecAdapter codec,int index,long time,long release){
       super.renderOutputBufferV21(codec,index,time,release);
       long now=android.os.SystemClock.elapsedRealtime();
       if(now-latestFrame>140)unstableAt=now;
       latestFrame=now;
       if(previousRelease!=0&&release>previousRelease){
         long delta=release-previousRelease;
         if(delta>longestGap)longestGap=delta;
         if(delta>=140000000L)gap.set(Math.max(delta,gap.get()));
       }
       previousRelease=release;
       if(getPlaybackSpeed()>=1.99f)cadence.rendered(time);
     }
   });
 }
}
