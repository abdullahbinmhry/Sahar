package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.os.*;
import java.time.*;
public class DailyAlarm extends BroadcastReceiver {
 static final String CHANNEL="daily_message";
 static final int CODE=806;
 static PendingIntent pi(Context c){return PendingIntent.getBroadcast(c,CODE,new Intent(c,DailyAlarm.class),PendingIntent.FLAG_IMMUTABLE);}
 static boolean allowed(Context c){
  NotificationManager n=c.getSystemService(NotificationManager.class);
  n.createNotificationChannel(new NotificationChannel(CHANNEL,"رسالة اليوم",NotificationManager.IMPORTANCE_DEFAULT));
  return (Build.VERSION.SDK_INT<33||c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==0)&&n.areNotificationsEnabled()&&n.getNotificationChannel(CHANNEL).getImportance()!=0;
 }
 static long nextTime(ZonedDateTime now,int m,String last){
  LocalDate d=now.toLocalDate();LocalTime at=LocalTime.of(m/60,m%60);
  ZonedDateTime due=d.atTime(at).atZone(now.getZone());
  if(!due.isAfter(now)||d.toString().equals(last))due=d.plusDays(1).atTime(at).atZone(now.getZone());
  return due.toInstant().toEpochMilli();
 }
 static boolean schedule(Context c,long time){
  AlarmManager am=Clock.mgr(c);
  if(Clock.allowed(c))try{am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,pi(c));return true;}catch(SecurityException ignored){}
  am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,pi(c));return false;
 }
 static boolean restore(Context c){
  SharedPreferences p=Daily.prefs(c);int minute=p.getInt("minute",-1);
  if(minute<0)return false;
  long due=nextTime(ZonedDateTime.now(),minute,p.getString("last",""));
  boolean exact=schedule(c,due);p.edit().putLong("due",due).apply();return exact;
 }
 static void cancel(Context c){
  Clock.mgr(c).cancel(pi(c));Daily.prefs(c).edit().remove("minute").remove("due").apply();
  c.getSystemService(NotificationManager.class).cancel(CODE);
 }
 static void choose(Wird w){
  if(Build.VERSION.SDK_INT>=33&&w.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=0){
   w.requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},CODE);return;
  }
  if(!allowed(w)){
   w.startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,w.getPackageName()));return;
  }
  int minute=Daily.prefs(w).getInt("minute",480);
  TimePickerDialog picker=new TimePickerDialog(w,(v,h,m)->{
   int value=h*60+m;Daily.prefs(w).edit().putInt("minute",value).apply();
   try{boolean exact=restore(w);w.note("تذكير يومي "+Daily.at(value)+(exact?"":" • قد يؤخّره النظام دون إذن المنبّهات الدقيقة"));}
   catch(RuntimeException ex){cancel(w);w.note("تعذّر ضبط التذكير");}
   w.render();
  },minute/60,minute%60,false);picker.setTitle("متى نذكّرك برسالة اليوم؟");picker.show();
 }
 public void onReceive(Context c,Intent i){
  SharedPreferences p=Daily.prefs(c);long due=p.getLong("due",0),now=System.currentTimeMillis();
  if(due==0||p.getInt("minute",-1)<0)return;
  if(now<due){schedule(c,due);return;}
  LocalDate day=LocalDate.now();String today=day.toString();
  boolean send=!today.equals(p.getString("last",""))&&day.equals(Instant.ofEpochMilli(due).atZone(ZoneId.systemDefault()).toLocalDate())&&allowed(c);
  if(send)p.edit().putString("last",today).apply();
  try{restore(c);}catch(RuntimeException ignored){}
  if(!send)return;
  PendingResult pending=goAsync();
  new Thread(()->{
   try{
    try{Daily.sync(c);Thread worker=Daily.worker;if(worker!=null)worker.join(2800);}catch(Exception ignored){}
    Book b=Wird.book;if(b==null)b=new Book(c.getAssets().open("quran.txt"),c.getAssets().open("pages.txt"),c.getAssets().open("names.txt"));
    Daily.Entry e=Daily.selected(c,b,OnlineDate.current());
    if(p.getInt("minute",-1)<0||!day.equals(LocalDate.now()))return;
    PendingIntent tap=PendingIntent.getActivity(c,CODE,new Intent(c,Wird.class).putExtra("screen",10),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(Shell.statusIcon(c)).setContentTitle("رسالة اليوم  •  "+e.title).setContentText(e.body).setStyle(new Notification.BigTextStyle().bigText(e.body)).setAutoCancel(true).setContentIntent(tap).setTimeoutAfter(Math.max(1000,day.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()-System.currentTimeMillis())).build();
    c.getSystemService(NotificationManager.class).notify(CODE,n);
   }catch(Exception ignored){}finally{if(pending!=null)pending.finish();}
  },"Daily-alert").start();
 }
}
