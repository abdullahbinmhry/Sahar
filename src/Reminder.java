package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.os.*;
public class Reminder extends BroadcastReceiver {
 static SharedPreferences pref(Context c){return c.getSharedPreferences("wird",0);}
 static PendingIntent pi(Context c){return PendingIntent.getBroadcast(c,71,new Intent(c,Reminder.class),PendingIntent.FLAG_IMMUTABLE);}
 static boolean allowed(Context c){
  NotificationManager nm=c.getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("duas","تذكير الدعاء",NotificationManager.IMPORTANCE_DEFAULT));
  return nm.areNotificationsEnabled()&&nm.getNotificationChannel("duas").getImportance()!=0;
 }
 static void set(Context c,long t){
  if(Clock.allowed(c))Clock.mgr(c).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,pi(c));
  else Clock.mgr(c).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,pi(c));
  pref(c).edit().putLong("reminder",t).apply();
 }
 static void restore(Context c){long t=pref(c).getLong("reminder",0);if(t>System.currentTimeMillis())set(c,t);}
 static void cancel(Context c){Clock.mgr(c).cancel(pi(c));pref(c).edit().remove("reminder").apply();}
 public void onReceive(Context c,Intent i){
  long t=pref(c).getLong("reminder",0),now=System.currentTimeMillis();
  if(t==0||now<t)return;
  pref(c).edit().remove("reminder").apply();
  if(now>=t+600000||!allowed(c))return;
  PendingIntent open=PendingIntent.getActivity(c,72,new Intent(c,Wird.class).putExtra("screen",6),PendingIntent.FLAG_IMMUTABLE);
  c.getSystemService(NotificationManager.class).notify(72,new Notification.Builder(c,"duas").setSmallIcon(Shell.statusIcon(c)).setContentTitle("دعواتي").setContentText("اقترب وقت المغرب الذي حدّدته، افتح دعواتك").setAutoCancel(true).setContentIntent(open).build());
 }
}
