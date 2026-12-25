package app.injaz.musahar;
import java.time.*;
public class Plan {
 public static boolean safeDelay(long now,int minutes,long limit){
  return limit==0||now+minutes*60000L<limit;
 }
 public static String remaining(long millis){
  long t=Math.max(0,(millis+999)/1000);
  return String.format(java.util.Locale.US,"%02d:%02d:%02d",t/3600,(t/60)%60,t%60);
 }
 public static long next(ZonedDateTime now,int h,int m,int lead){
   ZonedDateTime prayer=now.toLocalDate().atTime(h,m).atZone(now.getZone());
   if(!prayer.isAfter(now)) prayer=prayer.plusDays(1);
   ZonedDateTime ring=prayer.minusMinutes(lead);
   return ring.isAfter(now)?ring.toInstant().toEpochMilli():-1;
 }
}
