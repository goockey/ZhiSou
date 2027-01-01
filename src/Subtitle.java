package app.focus.bsearch;
import java.net.URI;
import java.util.*;
import org.json.*;

final class Subtitle {
 final String name,code,url;
 Subtitle(String name,String code,String url){this.name=name;this.code=code;this.url=url;}
 static String safeUrl(String s){
   try{
     if(s.startsWith("//"))s="https:"+s;
     URI u=new URI(s.replaceFirst("^http:","https:"));
     String h=u.getHost();
     if(!"https".equals(u.getScheme())||u.getUserInfo()!=null||h==null||(u.getPort()!=-1&&u.getPort()!=443))return "";
     if(h.endsWith(".hdslb.com")||h.endsWith(".bilibili.com")||h.endsWith(".bilivideo.com")||h.endsWith(".bilivideo.cn"))return u.toASCIIString();
   }catch(Exception ignored){}
   return "";
 }
 static ArrayList<Subtitle> list(JSONObject data){
   ArrayList<Subtitle> result=new ArrayList<>();
   JSONObject group=data.optJSONObject("subtitle");
   if(group==null)return result;
   JSONArray a=group.optJSONArray("subtitles");if(a==null)a=group.optJSONArray("list");
   HashSet<String> seen=new HashSet<>();
   for(int i=0;a!=null&&i<a.length();i++){
     JSONObject o=a.optJSONObject(i);if(o==null)continue;
     String url=safeUrl(o.optString("subtitle_url","").trim());
     if(url.isEmpty()||!seen.add(url))continue;
     String code=o.optString("lan",""),name=o.optString("lan_doc",code);
     if(name.isEmpty())name="字幕 "+(i+1);
     if((code.startsWith("ai-")||o.optInt("ai_status")==2)&&!name.contains("自动")&&!name.contains("AI"))name+=" · AI";
     result.add(new Subtitle(name,code.isEmpty()?name:code,url));
   }
   return result;
 }
 static final class Cue {
   long from,to;String text;
   Cue(long a,long b,String t){from=a;to=b;text=t;}
 }
 static final class Timeline {
   final ArrayList<Cue> lines=new ArrayList<>();
   Timeline(JSONObject data)throws JSONException{
     JSONArray a=data.getJSONArray("body");
     for(int i=0;i<a.length();i++){
       JSONObject o=a.optJSONObject(i);if(o==null||o.isNull("content"))continue;
       double start=o.optDouble("from",-1),end=o.optDouble("to",-1);
       String t=o.optString("content","").trim();
       if(!(start>=0&&end>start&&end<1e9)||t.isEmpty())continue;
       lines.add(new Cue(Math.round(start*1000),Math.round(end*1000),t));
     }
     lines.sort((x,y)->Long.compare(x.from,y.from));
   }
   int index(long ms){
     int lo=0,hi=lines.size();
     while(lo<hi){int mid=(lo+hi)>>>1;if(lines.get(mid).from>ms)hi=mid;else lo=mid+1;}
     return lo-1;
   }
   String at(long ms){
     int n=index(ms);
     return n<0||ms>=lines.get(n).to?"":lines.get(n).text;
   }
   long next(long ms){
     int n=index(ms);
     long time=n+1<lines.size()?lines.get(n+1).from:Long.MAX_VALUE;
     if(n>=0&&lines.get(n).to>ms)time=Math.min(time,lines.get(n).to);
     return time;
   }
 }
}
