package app.focus.bsearch;
final class Policy {
 static long resume(long ms,long duration){return ms<1000||(duration>0&&ms>=duration-Math.min(4000,duration/20))?0:ms;}
 static boolean ready(long ahead,long left){return ahead>=6000||(left>0&&ahead+120>=left);}
 static boolean steady(long now,long start,long stall,long last,int frames){
   return frames>=2 && now-Math.max(start,stall)>=240 && now-last<=140;
 }
 static double distance(int w,int h,int sw,int sh){
   if(w<=0||h<=0||sw<=0||sh<=0)return Double.POSITIVE_INFINITY;
   double scale=Math.max((double)Math.max(w,h)/Math.max(sw,sh),(double)Math.min(w,h)/Math.min(sw,sh));
   return Math.abs(Math.log(scale));
 }
 static double fps(String s){
   try{String[] v=s.split("/");double n=Double.parseDouble(v[0]);return v.length>1?n/Double.parseDouble(v[1]):n;}catch(Exception e){return 0;}
 }
}
