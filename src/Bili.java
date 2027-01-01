package app.focus.bsearch;
import java.util.*;
import java.io.*;
import java.net.*;
import org.json.*;
import java.util.zip.*;
import android.util.Xml;
import org.xmlpull.v1.XmlPullParser;
final class Bili {
 final String ua,cookie;
 Bili(String ua,String cookie){this.ua=ua;this.cookie=cookie;}
 byte[] get(String url,boolean login)throws Exception{
   HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
   c.setConnectTimeout(7000);c.setReadTimeout(10000);c.setInstanceFollowRedirects(false);
   c.setRequestProperty("User-Agent",ua);c.setRequestProperty("Referer","https://www.bilibili.com/");
   if(login&&cookie!=null)c.setRequestProperty("Cookie",cookie);
   try(InputStream in=c.getInputStream();ByteArrayOutputStream b=new ByteArrayOutputStream()){
     byte[] buf=new byte[16384];int n;
     while((n=in.read(buf))!=-1){if(Thread.interrupted()||b.size()+n>8388608)throw new IOException();b.write(buf,0,n);}
     return b.toByteArray();
   }finally{c.disconnect();}
 }
 android.graphics.Bitmap artwork(String source){
   try{
     if(source.startsWith("//"))source="https:"+source;
     URI uri=new URI(source.replaceFirst("^http:","https:"));
     if(!"https".equals(uri.getScheme())||uri.getHost()==null||!uri.getHost().endsWith(".hdslb.com")||uri.getUserInfo()!=null)return null;
     byte[] bytes=get(uri.toASCIIString(),false);
     android.graphics.BitmapFactory.Options opts=new android.graphics.BitmapFactory.Options();
     opts.inJustDecodeBounds=true;
     android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.length,opts);
     int size=Math.max(opts.outWidth,opts.outHeight);
     if(size<=0||size>32768)return null;
     opts.inSampleSize=1;
     while(size/opts.inSampleSize>512)opts.inSampleSize*=2;
     opts.inJustDecodeBounds=false;
     android.graphics.Bitmap decoded=android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.length,opts);
     if(decoded==null)return null;
     int w=decoded.getWidth(),h=decoded.getHeight();
     float scale=Math.min(1f,320f/Math.max(w,h));
     return android.graphics.Bitmap.createScaledBitmap(decoded,Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)),true);
   }catch(Exception ignored){return null;}
 }
 JSONObject api(String path)throws Exception{
   JSONObject json=new JSONObject(new String(get("https://api.bilibili.com/x/"+path,true),"UTF-8"));
   if(json.optInt("code",-1)!=0)throw new IOException();
   return json.getJSONObject("data");
 }
 static class Track {
   String video,audio,label,codec="";int id,w,h,bps;double fps;
   final ArrayList<String> urls=new ArrayList<>(),sounds=new ArrayList<>();
   final ArrayList<Track> alternatives=new ArrayList<>();
   void route(String v,String a){
     for(int i=0;i<urls.size();i++)if(urls.get(i).equals(v)&&sounds.get(i).equals(a))return;
     urls.add(v);sounds.add(a);
   }
   void routes(){
     for(Track t:alternatives){
       for(int i=0;i<t.urls.size();i++)route(t.urls.get(i),t.sounds.get(i));
     }
   }
   Track(int i,String v,String a){id=i;video=v;audio=a;label=i==127?"8K":i==126?"杜比视界":i==125?"HDR":i==120?"4K":i==116?"1080P60":i==112?"1080P+":i==80?"1080P":i==74?"720P60":i==64?"720P":i==32?"480P":i==16?"360P":"原画";}
 }
 static String link(JSONObject o){
   String s=o.optString("baseUrl",o.optString("base_url",o.optString("url",""))).replaceFirst("^http:","https:");
   try{
     URI u=new URI(s);String h=u.getHost();
     if("https".equals(u.getScheme())&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443)&&h!=null&&(h.endsWith(".bilivideo.com")||h.endsWith(".bilivideo.cn")||h.endsWith(".bilibili.com")))return s;
   }catch(Exception e){}
   return "";
 }
 static ArrayList<String> sources(JSONObject o)throws Exception{
   LinkedHashSet<String> set=new LinkedHashSet<>();set.add(link(o));
   for(String key:new String[]{"backupUrl","backup_url"}){
     JSONArray a=o.optJSONArray(key);
     for(int i=0;a!=null&&i<a.length();i++)set.add(link(new JSONObject().put("url",a.optString(i))));
   }
   set.remove("");return new ArrayList<>(set);
 }
 ArrayList<Track> tracks(long aid,long cid)throws Exception{
   JSONObject data=api("player/playurl?avid="+aid+"&cid="+cid+"&qn=127&fnver=0&fnval=4048&fourk=1");
   if(data.optBoolean("is_drm")||data.optInt("is_drm")!=0||data.optInt("drm_tech_type")>0)throw new IOException();
   TreeMap<Integer,Track> list=new TreeMap<>(Collections.reverseOrder());
   JSONObject d=data.optJSONObject("dash");
   if(d!=null){
     JSONArray audio=d.optJSONArray("audio"),video=d.getJSONArray("video");
     String sound="";int best=-1;ArrayList<String> sounds=new ArrayList<>();
     for(int i=0;audio!=null&&i<audio.length();i++){
       JSONObject o=audio.getJSONObject(i);ArrayList<String> paths=sources(o);String url=paths.isEmpty()?"":paths.get(0);
       if(!url.isEmpty()&&o.optInt("bandwidth")>best){sounds=paths;sound=url;best=o.optInt("bandwidth");}
     }
     if(sound.isEmpty())throw new IOException();
     for(int i=0;i<video.length();i++){
       JSONObject o=video.getJSONObject(i);int id=o.getInt("id");ArrayList<String> paths=sources(o);String url=paths.isEmpty()?"":paths.get(0);
       if(url.isEmpty()||o.optBoolean("drm"))continue;
       Track t=new Track(id,url,sound),old=list.get(id);
       t.w=o.optInt("width");t.h=o.optInt("height");t.bps=o.optInt("bandwidth");t.codec=o.optString("codecs");
       t.fps=Policy.fps(o.optString("frameRate",o.optString("frame_rate")));
       t.route(url,sound);
       for(int k=1;k<Math.max(paths.size(),sounds.size())&&k<4;k++)
         t.route(paths.get(k%paths.size()),sounds.get(k%sounds.size()));
       if(paths.size()>1)t.route(paths.get(1),sound);
       if(sounds.size()>1)t.route(url,sounds.get(1));
       if(old==null)list.put(id,t);
       else if(t.codec.startsWith("avc")&&!old.codec.startsWith("avc")){
         t.alternatives.add(old);t.alternatives.addAll(old.alternatives);list.put(id,t);
       }else old.alternatives.add(t);
     }
   }else if(data.optJSONArray("durl")!=null&&data.getJSONArray("durl").length()==1&&data.optString("format").contains("mp4")){
     String url=link(data.getJSONArray("durl").getJSONObject(0));if(!url.isEmpty())list.put(0,new Track(data.optInt("quality"),url,""));
   }
   for(Track t:list.values()){if(t.urls.isEmpty())t.route(t.video,t.audio);t.routes();}
   if(list.isEmpty())throw new IOException();
   return new ArrayList<>(list.values());
 }
 static class Line{int ms,mode,color,lane;String text;float width=-1,size;}
 ArrayList<Line> comments(long cid)throws Exception{
   try{
     ArrayList<Line> rows=parse(get("https://comment.bilibili.com/"+cid+".xml",false));
     if(!rows.isEmpty())return rows;
   }catch(Exception first){if(first instanceof InterruptedException)throw first;}
   return parse(get("https://api.bilibili.com/x/v1/dm/list.so?oid="+cid,true));
 }
 static ArrayList<Line> parse(byte[] data)throws Exception{
   if(data.length<2)throw new IOException();
   InputStream raw=new ByteArrayInputStream(data);
   if((data[0]&255)==31&&(data[1]&255)==139)raw=new GZIPInputStream(raw);
   else if(data[0]!='<'&&(data[0]&255)!=239&&!Character.isWhitespace((char)data[0])){
     boolean zlib=(data[0]&255)==120&&((120*256+(data[1]&255))%31)==0;
     raw=zlib?new InflaterInputStream(raw):new InflaterInputStream(new ByteArrayInputStream(Arrays.copyOf(data,data.length+1)),new Inflater(true));
   }
   ArrayList<Line> all=new ArrayList<>();
   try(InputStream stream=raw){
     XmlPullParser parser=Xml.newPullParser();parser.setInput(stream,"UTF-8");
     while(parser.next()!=XmlPullParser.END_DOCUMENT&&all.size()<30000){
       if(Thread.interrupted())throw new IOException();
       if(parser.getEventType()!=2||!"d".equals(parser.getName()))continue;
       String attr=parser.getAttributeValue(null,"p");String text=parser.nextText();
       if(attr==null||text.length()>150)continue;
       String[] p=attr.split(",",5);if(p.length<4)continue;
       try{
         Line l=new Line();l.ms=(int)(Double.parseDouble(p[0])*1000);l.mode=Integer.parseInt(p[1]);l.color=0xff000000|Integer.parseInt(p[3]);l.text=text;
         if(l.mode>=1&&l.mode<=6&&l.ms>=0)all.add(l);
       }catch(NumberFormatException ignored){}
     }
   }
   all.sort((x,y)->Integer.compare(x.ms,y.ms));return all;
 }
}
