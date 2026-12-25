package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.os.*;
class Clock {
 static SharedPreferences pref(Context c){return c.getSharedPreferences("local",0);}
 static AlarmManager mgr(Context c){return c.getSystemService(AlarmManager.class);}
 static boolean allowed(Context c){return Build.VERSION.SDK_INT<31||mgr(c).canScheduleExactAlarms();}
 static PendingIntent open(Context c){return PendingIntent.getActivity(c,1,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE);}
 static PendingIntent alarm(Context c,long t,int id){return PendingIntent.getForegroundService(c,id,new Intent(c,Ring.class).putExtra("t",t).putExtra("id",id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static void set(Context c,long t,int id){mgr(c).setAlarmClock(new AlarmManager.AlarmClockInfo(t,open(c)),alarm(c,t,id));}
 static void schedule(Context c,long t,String title,boolean follow){
  set(c,t,2);
  if(pref(c).getInt("id",2)==5)mgr(c).cancel(alarm(c,0,5));
  pref(c).edit().putInt("id",2).putLong("t",t).putString("title",title).putBoolean("follow",follow).commit();
 }
 static void addFajr(Context c,long t){
  set(c,t,5);pref(c).edit().putLong("second",t).commit();
 }
 static void drop(Context c){
  mgr(c).cancel(alarm(c,0,5));pref(c).edit().remove("second").commit();
 }
 static void advance(Context c){
  SharedPreferences p=pref(c);long second=p.getLong("second",0);
  mgr(c).cancel(alarm(c,0,p.getInt("id",2)));
  SharedPreferences.Editor edit=p.edit().remove("second").remove("limit").remove("t").remove("id");
  if(second>0)edit.putLong("t",second).putInt("id",5).putString("title","الفجر");
  edit.commit();
 }
 static void cancel(Context c){advance(c);c.stopService(new Intent(c,Ring.class));}
 static void restore(Context c){
  SharedPreferences p=pref(c);long now=System.currentTimeMillis();
  if(p.getLong("t",0)>now)set(c,p.getLong("t",0),p.getInt("id",2));
  if(p.getLong("second",0)>now)set(c,p.getLong("second",0),5);
 }
}
