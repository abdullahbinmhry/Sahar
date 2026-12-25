package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.os.Build;
import android.provider.Settings;
import android.widget.*;
import java.time.*;

public class DhikrAlarm extends BroadcastReceiver {
 static final int BASE=910;
 static final String CHANNEL="sahar_adhkar";
 static final int[] DEFAULT={360,1020,1320};
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("adhkar_alerts",0);}
 static String title(int g){return "أذكار "+Adhkar.names[g];}
 static int minute(Context c,int g){return prefs(c).getInt("time"+g,-1);}
 static PendingIntent alarm(Context c,int g){
  return PendingIntent.getBroadcast(c,BASE+g,new Intent(c,DhikrAlarm.class).putExtra("group",g),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 }
 static boolean permission(Context c){return Build.VERSION.SDK_INT<33||c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==0;}
 static boolean allowed(Context c){
  NotificationManager nm=c.getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel(CHANNEL,"تذكيرات الأذكار",NotificationManager.IMPORTANCE_DEFAULT));
  return permission(c)&&nm.areNotificationsEnabled()&&nm.getNotificationChannel(CHANNEL).getImportance()!=0;
 }
 static boolean schedule(Context c,int g,long due){
  AlarmManager am=Clock.mgr(c);
  if(Clock.allowed(c))try{am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,due,alarm(c,g));return true;}catch(SecurityException ignored){}
  am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,due,alarm(c,g));return false;
 }
 static boolean restore(Context c,int g){
  int m=minute(c,g);if(m<0)return false;
  long due=DailyAlarm.nextTime(ZonedDateTime.now(),m,prefs(c).getString("last"+g,""));
  boolean exact=schedule(c,g,due);prefs(c).edit().putLong("due"+g,due).apply();return exact;
 }
 static void restoreAll(Context c){for(int g=0;g<3;g++)try{restore(c,g);}catch(RuntimeException ignored){}}
 static void cancel(Context c,int g){
  prefs(c).edit().remove("time"+g).remove("due"+g).apply();
  Clock.mgr(c).cancel(alarm(c,g));c.getSystemService(NotificationManager.class).cancel(BASE+g);
 }
 static void save(Wird w,int g,int value){
  prefs(w).edit().putInt("time"+g,value).apply();
  try{boolean exact=restore(w,g);w.note(title(g)+" يوميًا • "+Daily.at(value)+(exact?"":" • قد يتأخر التنبيه دون إذن المنبّهات الدقيقة"));}
  catch(RuntimeException ex){cancel(w,g);w.note("تعذّر ضبط التذكير");}
  w.render();
 }
 static void settings(Wird w){
  boolean app=w.getSystemService(NotificationManager.class).areNotificationsEnabled()&&permission(w);
  Intent i=new Intent(app?Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS:Settings.ACTION_APP_NOTIFICATION_SETTINGS)
   .putExtra(Settings.EXTRA_APP_PACKAGE,w.getPackageName()).putExtra(Settings.EXTRA_CHANNEL_ID,CHANNEL);
  try{w.startActivity(i);}catch(Exception ex){w.note("افتح إشعارات سَحَر من إعدادات الهاتف");}
 }
 static void choose(Wird w,int g){
  if(!permission(w)){w.requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},BASE+g);return;}
  if(!allowed(w)){settings(w);return;}
  int m=minute(w,g);if(m<0)m=DEFAULT[g];
  TimePickerDialog dialog=new TimePickerDialog(w,(picker,hour,min)->save(w,g,hour*60+min),m/60,m%60,false);
  dialog.setTitle(title(g));dialog.show();
 }
 static void show(Wird w){
  boolean ok=allowed(w);
  w.text(w.root,"اختر وقت كل تذكير حسب توقيت هاتفك",16,w.muted);
  for(int g=0;g<3;g++){
   final int id=g;int m=minute(w,g);
   LinearLayout row=w.row(w.root);row.setBackground(w.panel());row.setPadding(w.dp(8),w.dp(6),w.dp(8),w.dp(6));
   TextView t=w.text(row,title(g)+"\n"+(m<0?"اختيار الوقت":Daily.at(m)),17,w.white);
   t.setGravity(android.view.Gravity.RIGHT|android.view.Gravity.CENTER_VERTICAL);
   Glyph.add(t,new String[]{"sun","moon","sleep"}[g],w.mint,25,false);
   Shell.press(t,android.graphics.Color.TRANSPARENT,()->choose(w,id));
   Switch sw=new Switch(w);sw.setLayoutDirection(1);sw.setChecked(m>=0);sw.setMinHeight(w.dp(52));sw.setMinWidth(w.dp(54));sw.setContentDescription("تفعيل "+title(g));
   sw.setOnClickListener(v->{sw.setChecked(m>=0);if(m<0)choose(w,id);else{cancel(w,id);w.render();}});
   row.addView(sw,-2,-2);w.root.addView(new android.widget.Space(w),1,w.dp(10));
  }
  if(!ok){
   w.text(w.root,"تحتاج التذكيرات إلى السماح بالإشعارات.",15,w.gold);
   w.btn(w.root,"إعدادات الإشعارات",w.card,()->settings(w));
  }
  w.text(w.root,"اضغط على الوقت لتعديله. يفتح كل إشعار أذكاره مباشرة.",15,w.muted);
 }
 public void onReceive(Context c,Intent i){
  int g=i.getIntExtra("group",-1);if(g<0||g>2||minute(c,g)<0)return;
  SharedPreferences p=prefs(c);long due=p.getLong("due"+g,0);if(due<=0)return;
  long now=System.currentTimeMillis();if(now<due)return;
  LocalDate day=LocalDate.now();
  boolean send=!day.toString().equals(p.getString("last"+g,""))&&day.equals(Instant.ofEpochMilli(due).atZone(ZoneId.systemDefault()).toLocalDate())&&allowed(c);
  if(send)p.edit().putString("last"+g,day.toString()).apply();
  try{restore(c,g);}catch(RuntimeException ignored){}
  if(!send)return;
  Intent target=new Intent(c,Wird.class).putExtra("screen",9).putExtra("group",g);
  PendingIntent tap=PendingIntent.getActivity(c,BASE+g,target,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification notification=new Notification.Builder(c,CHANNEL).setSmallIcon(Shell.statusIcon(c)).setContentTitle(title(g))
    .setContentText("حان وقت "+title(g)+" • اضغط للقراءة").setAutoCancel(true).setContentIntent(tap).setTimeoutAfter(4*60*60*1000L).build();
  try{c.getSystemService(NotificationManager.class).notify(BASE+g,notification);}catch(SecurityException ignored){}
 }
}
