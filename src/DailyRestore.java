package app.injaz.musahar;
import android.content.*;
public class DailyRestore extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){Prayers.restore(c);DhikrAlarm.restoreAll(c);try{DailyAlarm.restore(c);}catch(RuntimeException ignored){}}
}
