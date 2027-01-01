package app.focus.bsearch;

// Match common fractional source rates to avoid periodic uneven spacing at 2x.
final class BoostCadence {
 private double step=50000L;
 private double next=Long.MIN_VALUE;
 void reset(){next=Long.MIN_VALUE;}
 boolean skip(long pts,float speed,boolean last,float fps){
   if(speed<1.99f||speed>3.01f||last){reset();return false;}
   double limit=fps>59.90f&&fps<59.98f?60000.0/1001:60;
   double target=speed*1000000.0/limit;
   if(target!=step){step=target;reset();}
   if(next==Long.MIN_VALUE||pts<next-step||pts>=next+step)return false;
   return pts+1000L<next;
 }
 void rendered(long pts){
   if(next==Long.MIN_VALUE||pts<next-step||pts>=next+step)next=pts+step;
   else next+=step;
 }
}
