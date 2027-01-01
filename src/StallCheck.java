package app.focus.bsearch;
final class StallCheck {
 static String issue(boolean buffering,long bufferMs,long elapsed,long noVideo,long gap,int dropped,boolean early,float fps,float speed){
   if(buffering)return bufferMs<500?"缓冲不足，等待数据":"播放器正在缓冲";
   long limit=fps>0?Math.max(150,Math.round(3500f/(fps*speed))):250;
   if(noVideo>=Math.max(450,limit))return "进度在走，画面未更新";
   if(dropped>=3||early&&dropped>0)return "视频帧未按时显示";
   if(gap>=limit)return "视频出帧间隔过长";
   if(elapsed>=550)return "界面响应延迟";
   return "";
 }
}
