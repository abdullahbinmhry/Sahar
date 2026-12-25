package app.injaz.musahar;
import android.content.*;
public class Restore extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
  Catalog.schedule(c);
  SharedPreferences p=Clock.pref(c); long t=p.getLong("t",0);
  Prayers.restore(c);DhikrAlarm.restoreAll(c);try{DailyAlarm.restore(c);}catch(RuntimeException ignored){}
  try{Reminder.restore(c);}catch(SecurityException ignored){}
  if(Clock.allowed(c))
   try{Clock.restore(c);Team.backup(c);}catch(SecurityException ignored){}
 }
}
