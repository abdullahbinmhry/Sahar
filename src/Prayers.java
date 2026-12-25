package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.location.*;
import android.os.*;
import android.provider.Settings;
import android.widget.*;
import android.view.*;
import java.time.*;
import java.util.Date;
import com.batoulapps.adhan.*;
import com.batoulapps.adhan.data.DateComponents;

public class Prayers extends BroadcastReceiver {
 static final String[] names={"الفجر","الظهر","العصر","المغرب","العشاء"};
 static final String[] methods={"رابطة العالم الإسلامي","أم القرى","الهيئة المصرية للمساحة","كراتشي","دبي","أمريكا الشمالية"};
 static final CalculationMethod[] presets={CalculationMethod.MUSLIM_WORLD_LEAGUE,CalculationMethod.UMM_AL_QURA,CalculationMethod.EGYPTIAN,CalculationMethod.KARACHI,CalculationMethod.DUBAI,CalculationMethod.NORTH_AMERICA};
 static final int LOC=611,NOTIFY=612,ID=1610;
 static final String CHANNEL="prayer_times";
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("prayer_settings",0);}
 static int method(Context c){
  String z=ZoneId.systemDefault().getId();
  int m=z.equals("Asia/Riyadh")?1:z.equals("Africa/Cairo")?2:z.equals("Asia/Karachi")?3:z.equals("Asia/Dubai")?4:0;
  return prefs(c).getInt("method",m);
 }
 static long[] times(Context c,LocalDate day){
  SharedPreferences p=prefs(c);
  if(!p.contains("lat"))return null;
  try{
   Coordinates loc=new Coordinates(p.getFloat("lat",0),p.getFloat("lon",0));
   int m=method(c);CalculationParameters params=presets[m].getParameters();
   if(m==1&&Season.at(day,Clock.pref(c).getInt("hijriOffset",0)).ramadan())params.ishaInterval=120;
   if(p.getBoolean("hanafi",false))params.madhab=Madhab.HANAFI;
   PrayerTimes t=new PrayerTimes(loc,new DateComponents(day.getYear(),day.getMonthValue(),day.getDayOfMonth()),params);
   Date[] list={t.fajr,t.dhuhr,t.asr,t.maghrib,t.isha};long[] out=new long[5];
   for(int i=0;i<5;i++){if(list[i]==null)return null;out[i]=Math.floorDiv(list[i].getTime(),60000L)*60000L;}
   return out;
  }catch(RuntimeException ex){return null;}
 }
 static class Event{int i;long at;Event(int i,long at){this.i=i;this.at=at;}}
 static Event next(Context c,long now){
  LocalDate d=Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate();
  for(int n=-1;n<=1;n++){
   long[] a=times(c,d.plusDays(n));if(a!=null)for(int i=0;i<5;i++)if(a[i]>now)return new Event(i,a[i]);
  }return null;
 }
 static boolean allowed(Context c){
  NotificationManager nm=c.getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel(CHANNEL,"دخول وقت الصلاة",NotificationManager.IMPORTANCE_HIGH));
  return DhikrAlarm.permission(c)&&nm.areNotificationsEnabled()&&nm.getNotificationChannel(CHANNEL).getImportance()!=0;
 }
 static PendingIntent pi(Context c){return PendingIntent.getBroadcast(c,ID,new Intent(c,Prayers.class),PendingIntent.FLAG_IMMUTABLE);}
 static void restore(Context c){
  SharedPreferences p=prefs(c);AlarmManager am=Clock.mgr(c);
  Event e=p.getBoolean("enabled",false)?next(c,System.currentTimeMillis()):null;
  if(e==null){am.cancel(pi(c));p.edit().remove("due").apply();return;}
  p.edit().putLong("due",e.at).putInt("index",e.i).apply();
  if(Clock.allowed(c))try{am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,e.at,pi(c));return;}catch(SecurityException ignored){}
  am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,e.at,pi(c));
 }
 public void onReceive(Context c,Intent intent){
  SharedPreferences p=prefs(c);long due=p.getLong("due",0),now=System.currentTimeMillis();int index=p.getInt("index",0);
  if(due==0||!p.getBoolean("enabled",false))return;
  restore(c);
  if(now<due||now-due>1800000||p.getLong("last",0)==due||!allowed(c))return;
  p.edit().putLong("last",due).apply();
  PendingIntent open=PendingIntent.getActivity(c,ID,new Intent(c,Main.class).putExtra("prayers",true).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(Shell.statusIcon(c)).setContentTitle("حان وقت صلاة "+names[index])
   .setContentText("تقبّل الله صلاتك • عرض المواقيت").setContentIntent(open).setAutoCancel(true).setTimeoutAfter(1800000L).build();
  try{c.getSystemService(NotificationManager.class).notify(ID,n);}catch(SecurityException ignored){}
 }
 static class Panel implements LocationListener {
  final Main a;final SharedPreferences p;final LocationManager lm;
  TextView label,timer,deviceTime;long lastMinute=-1;String zone="";Event event;boolean locating;
  Panel(Main a){this.a=a;p=prefs(a);lm=a.getSystemService(LocationManager.class);}
  void card(){
   deviceTime=a.label(a.root,"",15,a.muted);lastMinute=-1;
   LinearLayout row=a.line(a.root,true);row.setBackground(a.box(a.card));row.setPadding(a.dp(9),a.dp(3),a.dp(9),a.dp(3));
   label=a.label(row,"مواقيت الصلاة",16,a.white);label.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
   Glyph.add(label,"moon",a.gold,21,false);timer=a.label(row,"",17,a.mint);timer.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
   timer.setTextDirection(View.TEXT_DIRECTION_LTR);
   row.setOnClickListener(v->{a.stage=3;a.draw();});event=null;update();
  }
  long refreshAt;
  void update(){
   if(timer==null)return;
   long now=System.currentTimeMillis();
   String z=java.util.TimeZone.getDefault().getID();
   if(lastMinute!=now/60000||!zone.equals(z)){
    lastMinute=now/60000;zone=z;deviceTime.setText("الآن  "+a.hour(now)+"   •   بتوقيت الهاتف");refreshAt=0;
   }
   if(now>=refreshAt||event!=null&&now>=event.at){event=next(a,now);refreshAt=now+60000;}
   if(event==null){timer.setText(p.contains("lat")?"راجع الموقع":"تحديد الموقع");return;}
   label.setText("الصلاة القادمة\n"+names[event.i]+"  "+a.hour(event.at));timer.setText("المتبقّي\n"+Plan.remaining(event.at-now));
   timer.setContentDescription("باقي على صلاة "+names[event.i]+" "+timer.getText());
  }
  void screen(){
   a.heading("مواقيت الصلاة");
   if(p.contains("lat")){
    card();long[] today=times(a,LocalDate.now());
    if(today!=null)for(int i=0;i<5;i++){
     LinearLayout row=a.line(a.root,true);int color=event!=null&&event.at==today[i]?a.mint:a.white;
     a.label(row,names[i],17,color);a.label(row,a.hour(today[i]),17,color);
    }else a.label(a.root,"تعذّر حساب المواقيت لهذا الموقع والتاريخ.",16,a.gold);
    boolean enabled=p.getBoolean("enabled",false);
    a.btn(a.root,enabled?"إيقاف إشعارات الصلاة":"تفعيل إشعارات الصلاة",enabled?a.card:a.mint,()->{
     if(enabled){p.edit().putBoolean("enabled",false).apply();restore(a);a.draw();}else enable();
    });
    if(enabled&&!allowed(a))a.btn(a.root,"السماح بالإشعارات",a.card,()->DhikrAlarmSettings());
    if(enabled&&!Clock.allowed(a))a.btn(a.root,"السماح بتنبيهات دقيقة",a.card,()->{
     try{a.startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,android.net.Uri.parse("package:"+a.getPackageName())));}catch(Exception e){a.note("قد يؤخّر النظام بعض الإشعارات");}
    });
    a.btn(a.root,"طريقة الحساب • "+methods[method(a)],a.card,()->new AlertDialog.Builder(a).setTitle("طريقة حساب المواقيت").setSingleChoiceItems(methods,method(a),(d,i)->{p.edit().putInt("method",i).apply();d.dismiss();changed();}).show());
    CheckBox hanafi=new CheckBox(a);hanafi.setText("العصر حسب المذهب الحنفي");hanafi.setTextColor(a.white);hanafi.setMinHeight(a.dp(48));hanafi.setChecked(p.getBoolean("hanafi",false));hanafi.setOnCheckedChangeListener((v,on)->{p.edit().putBoolean("hanafi",on).apply();changed();});a.root.addView(hanafi);
    a.label(a.root,displayArea(),14,a.muted);
   }
   a.label(a.root,"تُحسب المواقيت على جهازك. يتحدّث الموقع عند فتح التطبيق، وتُستخدم آخر منطقة محفوظة عند إغلاقه.",15,a.muted);
   a.btn(a.root,locating?"جارٍ تحديد الموقع…":"تحديد موقعي تلقائيًا",a.card,()->locate(true));
   a.link("اختيار مدينة يدويًا",this::manual);
  }
  void changed(){refreshAt=0;restore(a);a.draw();}
  void enable(){
   if(!DhikrAlarm.permission(a)){a.requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},NOTIFY);return;}
   if(!allowed(a)){DhikrAlarmSettings();return;}
   p.edit().putBoolean("enabled",true).apply();changed();
  }
  void DhikrAlarmSettings(){
   try{a.startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,a.getPackageName()));}catch(Exception e){a.note("راجع إذن الإشعارات");}
  }
  void manual(){
   String[] cities={"سيئون","المكلا","تريم","صنعاء","عدن","الرياض","مكة المكرمة","المدينة المنورة","جدة","إحداثيات أخرى"};
   double[][] coords={{15.944,48.788},{14.54,49.13},{16.06,49.0},{15.37,44.19},{12.79,45.02},{24.71,46.68},{21.42,39.83},{24.47,39.61},{21.54,39.17}};
   new AlertDialog.Builder(a).setTitle("المدينة • بتوقيت هاتفك").setItems(cities,(d,i)->{
    if(i<coords.length){save(coords[i][0],coords[i][1],cities[i]);return;}
    EditText input=new EditText(a);input.setHint("15.94, 48.79");input.setTextDirection(View.TEXT_DIRECTION_LTR);
    new AlertDialog.Builder(a).setTitle("خط العرض، خط الطول").setView(input).setPositiveButton("حفظ",(x,k)->{
     try{String[] f=input.getText().toString().split("[,،]");double lat=Double.parseDouble(f[0]),lon=Double.parseDouble(f[1]);if(Math.abs(lat)<=90&&Math.abs(lon)<=180){save(lat,lon,"موقع يدوي");return;}}catch(Exception ignored){}a.note("تحقّق من الإحداثيات");
    }).show();
   }).show();
  }
  String known(double lat,double lon){
   String[] cities={"سيئون","المكلا","تريم","صنعاء","عدن","الرياض","مكة المكرمة","المدينة المنورة","جدة"};
   double[][] pts={{15.944,48.788},{14.54,49.13},{16.06,49.0},{15.37,44.19},{12.79,45.02},{24.71,46.68},{21.42,39.83},{24.47,39.61},{21.54,39.17}};
   for(int i=0;i<pts.length;i++){
    double x=lat-pts[i][0],y=lon-pts[i][1];
    if(x*x+y*y<0.0064)return (i<5?"اليمن":"السعودية")+" • "+cities[i];
   }return null;
  }
  String displayArea(){
   String area=p.getString("area","");
   if(area.contains(" • "))return area;
   String city=known(p.getFloat("lat",0),p.getFloat("lon",0));
   return city!=null?city:"تعذّر تحديد اسم المدينة • اخترها يدويًا";
  }
  void resolve(double lat,double lon){
   new Thread(()->{
    try{
     java.util.List<Address> list=new Geocoder(a,new java.util.Locale("ar")).getFromLocation(lat,lon,3);
     if(list==null)return;
     for(Address item:list){
      String city=item.getLocality(),country=item.getCountryName();
      if(city==null||country==null||city.trim().isEmpty()||country.trim().isEmpty())continue;
      a.handler.post(()->{
       if(p.getFloat("lat",0)==(float)lat&&p.getFloat("lon",0)==(float)lon){
        p.edit().putString("area",country+" • "+city).apply();
        if(!a.isDestroyed()&&a.stage==3)a.draw();
       }
      });return;
     }
    }catch(Exception ignored){}
   }).start();
  }
  void save(double lat,double lon,String area){
   String city=known(lat,lon);stop();p.edit().putFloat("lat",(float)lat).putFloat("lon",(float)lon).putBoolean("auto",area==null).putString("area",city==null?"":city).apply();changed();if(city==null)resolve(lat,lon);
  }
  void resume(){
   if(p.getBoolean("auto",false))locate(false);
   if(p.getBoolean("enabled",false)&&p.getLong("due",0)==0)restore(a);
  }
  final Runnable expired=()->timeout();
  void timeout(){stop();if(a.stage==3){a.draw();a.note("تعذّر تحديث الموقع. شغّل خدمة الموقع أو اختر المدينة");}}
  void stop(){a.handler.removeCallbacks(expired);if(locating)try{lm.removeUpdates(this);}catch(Exception ignored){}locating=false;}
  void locate(boolean user){
   if(a.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)!=0){
    if(user)a.requestPermissions(new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION,android.Manifest.permission.ACCESS_FINE_LOCATION},LOC);return;
   }
   stop();Location recent=null;
   for(String provider:new String[]{"network","gps","fused"})try{
    if(!lm.isProviderEnabled(provider))continue;
    Location l=lm.getLastKnownLocation(provider);
    if(l!=null&&(recent==null||l.getElapsedRealtimeNanos()>recent.getElapsedRealtimeNanos()))recent=l;
    lm.requestLocationUpdates(provider,0,0,this,Looper.getMainLooper());locating=true;
   }catch(Exception ignored){}
   if(recent!=null&&SystemClock.elapsedRealtimeNanos()-recent.getElapsedRealtimeNanos()<300000000000L){onLocationChanged(recent);return;}
   if(locating){a.handler.postDelayed(expired,25000);if(user)a.draw();}
   else if(user)a.note("شغّل خدمة الموقع أو اختر المدينة يدويًا");
  }
  public void onLocationChanged(Location l){save(l.getLatitude(),l.getLongitude(),null);}
  public void onStatusChanged(String s,int status,Bundle b){}
  public void onProviderEnabled(String s){}
  public void onProviderDisabled(String s){}
 }
}
