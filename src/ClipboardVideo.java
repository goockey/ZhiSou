package app.focus.bsearch;
import android.app.Activity;
import android.content.*;
final class ClipboardVideo {
 static void ask(Activity a,Runnable open){
   new android.app.AlertDialog.Builder(a)
     .setTitle("打开剪贴板里的 B 站视频？")
     .setNegativeButton("取消",null)
     .setPositiveButton("打开",(dialog,which)->{
       if(!a.isFinishing()&&!a.isDestroyed())open.run();
     }).show();
 }
 static String read(Activity a,boolean discard){
   if(!a.hasWindowFocus()||a.isFinishing()||a.isDestroyed())return null;
   try{
     ClipboardManager cm=a.getSystemService(ClipboardManager.class);
     ClipDescription d=cm.getPrimaryClipDescription();
     if(d==null||!d.hasMimeType("text/*"))return null;
     long stamp=d.getTimestamp(),age=System.currentTimeMillis()-stamp;
     SharedPreferences prefs=a.getSharedPreferences("clipVideo",0);
     if(age<0||age>300000||stamp==prefs.getLong("seen",-1))return null;
     if(discard){prefs.edit().putLong("seen",stamp).apply();return null;}
     if(d.getExtras()!=null&&d.getExtras().getBoolean("android.content.extra.IS_SENSITIVE",false))return null;
     ClipData data=cm.getPrimaryClip();
     if(data==null||data.getItemCount()==0||data.getDescription().getTimestamp()!=stamp)return null;
     prefs.edit().putLong("seen",stamp).apply();
     CharSequence text=data.getItemAt(0).getText();
     return text!=null&&text.length()<=32768?VideoLink.extract(text.toString()):null;
   }catch(RuntimeException e){return null;}
 }
}
