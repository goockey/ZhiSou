package app.focus.bsearch;
import java.net.*;
import java.util.regex.*;
final class VideoLink {
 static final Pattern link=Pattern.compile("(?i)(?:https?://(?:(?:(?:www|m)\\.)?bilibili\\.com/video/|(?:b23\\.tv|bili2233\\.cn)/)|bilibili://video/)[a-z0-9_-]+/?(?:\\?[a-z0-9%&_=.+~-]+)?");
 static String extract(String s){
   if(s==null||s.length()>32768)return null;
   Matcher m=link.matcher(s);return m.find()?m.group():null;
 }
 static String resolve(String raw,String ua)throws Exception{
   for(int i=0;raw!=null&&i<4;i++){
     if(!link.matcher(raw).matches())return null;
     URI u=new URI(raw);
     String[] parts=u.getPath().split("/");String id=parts[parts.length-1];
     if(u.getHost().equalsIgnoreCase("b23.tv")||u.getHost().equalsIgnoreCase("bili2233.cn")){
       URL url=new URL("https",u.getHost(),"/"+id);
       HttpURLConnection c=(HttpURLConnection)url.openConnection();
       c.setConnectTimeout(4000);c.setReadTimeout(5000);c.setInstanceFollowRedirects(false);
       c.setRequestProperty("User-Agent",ua);
       try{
         int code=c.getResponseCode();String loc=c.getHeaderField("Location");
         if(code<300||code>=400||loc==null)return null;
         URI dest=url.toURI().resolve(loc);
         if(dest.getHost()==null||dest.getUserInfo()!=null||dest.getPort()!=-1)return null;
         raw=dest.getScheme()+"://"+dest.getHost()+dest.getRawPath();
         if(dest.getRawQuery()!=null)raw+="?"+params(dest);
         continue;
       }finally{c.disconnect();}
     }
     if(id.matches("[0-9]{1,18}"))id="av"+id;
     if(!id.matches("BV[A-Za-z0-9]{10}|av[0-9]{1,18}"))return null;
     return "https://www.bilibili.com/video/"+id+"/?"+params(u);
   }
   return null;
 }
 static String params(URI u){
   String q=u.getRawQuery(),out="";
   if(q!=null)for(String p:q.split("&"))if(p.matches("[pt]=[0-9]{1,7}"))out+=p+"&";
   return out+"from=share";
 }
}
