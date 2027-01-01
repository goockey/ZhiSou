package app.focus.bsearch;
import android.view.View;
import android.graphics.*;
import android.widget.*;
import android.content.SharedPreferences;
import java.util.*;
class Danmaku extends View{
 final Cinema host;final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 ArrayList<Bili.Line> lines=new ArrayList<>(),shown=new ArrayList<>();
 final SharedPreferences prefs;
 boolean enabled,animating;int small,large,alpha,area;
 Danmaku(Cinema c){
   super(c);host=c;prefs=c.getSharedPreferences("danmaku",0);enabled=prefs.getBoolean("on",true);
   small=prefs.getInt("small",12);large=prefs.getInt("large",18);alpha=prefs.getInt("alpha",85);area=prefs.getInt("area",100);
 }
 void toggle(){enabled=!enabled;prefs.edit().putBoolean("on",enabled).apply();invalidate();}
 void settings(){
   LinearLayout box=new LinearLayout(host);box.setOrientation(1);box.setPadding(host.dp(22),0,host.dp(22),0);
   String[] names={"小窗字号","全屏字号","不透明度","显示区域"};
   int[] val={small,large,alpha,area},min={9,10,15,15},max={23,36,100,100};
   for(int i=0;i<4;i++){
     final int k=i;TextView label=new TextView(host);box.addView(label);
     SeekBar range=new SeekBar(host);box.addView(range,-1,host.dp(40));range.setMin(min[i]);range.setMax(max[i]);
     range.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
       public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}
       public void onProgressChanged(SeekBar s,int n,boolean user){
         val[k]=n;label.setText(names[k]+"   "+n+(k>=2?"%":""));
         small=val[0];large=val[1];alpha=val[2];area=val[3];arrange();
       }
     });range.setProgress(val[i]);label.setText(names[i]+"   "+val[i]+(i>=2?"%":""));
   }
   ScrollView scroll=new ScrollView(host);scroll.addView(box);
   new android.app.AlertDialog.Builder(host).setTitle("弹幕设置").setView(scroll).setPositiveButton("完成",null).setOnDismissListener(d->prefs.edit().putInt("small",small).putInt("large",large).putInt("alpha",alpha).putInt("area",area).apply()).show();
 }
 void set(ArrayList<Bili.Line> list){lines=list;arrange();}
 protected void onSizeChanged(int w,int h,int oldW,int oldH){arrange();}
 float step;
 void arrange(){
   shown.clear();invalidate();if(getWidth()==0||lines.isEmpty())return;
   pen.setTextSize(host.dp(host.full?large:small));step=pen.getTextSize()*1.34f;
   int count=Math.max(1,(int)((getHeight()-host.dp(6))*area/100f/step));
   int[] free=new int[count];
   for(Bili.Line l:lines){
     for(int i=0;i<count;i++){
       int lane=l.mode==4?count-i-1:i;
       if(free[lane]>l.ms)continue;
       l.lane=lane;free[lane]=l.ms+((l.mode==4||l.mode==5)?3500:6000);
       shown.add(l);break;
     }
   }
 }
 protected void onDraw(Canvas c){
   animating=false;
   if(!host.visible||!enabled||host.player==null||shown.isEmpty())return;
   long now=host.player.getCurrentPosition();
   int lo=0,hi=shown.size();
   while(lo<hi){int mid=(lo+hi)>>>1;if(shown.get(mid).ms<now-6000)lo=mid+1;else hi=mid;}
   for(int i=lo;i<shown.size();i++){
     Bili.Line l=shown.get(i);long age=now-l.ms;if(age<0)break;
     boolean still=l.mode==4||l.mode==5;if(still&&age>=3500)continue;
     if(!still)animating=true;
     if(l.width<0||l.size!=pen.getTextSize()){l.size=pen.getTextSize();l.width=pen.measureText(l.text);}
     float w=l.width,x=still?(getWidth()-w)/2:getWidth()-(getWidth()+w)*age/6000f;
     if(l.mode==6)x=getWidth()-w-x;
     float y=step*(l.lane+1);
     pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(host.dp(2));pen.setColor(Color.BLACK);pen.setAlpha(alpha*2);c.drawText(l.text,x,y,pen);
     pen.setStyle(Paint.Style.FILL);pen.setColor(l.color);pen.setAlpha(alpha*255/100);c.drawText(l.text,x,y,pen);
   }
   if(lo<shown.size()&&shown.get(lo).ms<=now+350)animating=true;
   if(host.player.isPlaying()&&animating)postInvalidateOnAnimation();
 }
}
