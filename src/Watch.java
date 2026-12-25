package app.injaz.musahar;
import android.app.*;
import android.os.*;
import android.content.*;
import org.json.*;
import java.util.*;
public class Watch extends Service{
 static final String EVENTS="friends",STATUS="sync";
 static final int ONGOING=910;
 static boolean running;
 Handler handler=new Handler(Looper.getMainLooper());
 static void channels(Context c){
  NotificationManager n=c.getSystemService(NotificationManager.class);
  NotificationChannel ch=new NotificationChannel(EVENTS,"فزعات الأصدقاء",NotificationManager.IMPORTANCE_HIGH);
  ch.enableVibration(true);n.createNotificationChannel(ch);
  n.createNotificationChannel(new NotificationChannel(STATUS,"متابعة الرفقة",NotificationManager.IMPORTANCE_LOW));
 }
 static PendingIntent open(Context c){return PendingIntent.getActivity(c,91,new Intent(c,Circle.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE);}
 static void begin(Context c){
  if(!Team.joined(c))return;
  try{c.startForegroundService(new Intent(c,Watch.class));}catch(Exception ignored){}
 }
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){
  channels(this);
  if(i!=null&&"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
  PendingIntent stop=PendingIntent.getService(this,95,new Intent(this,Watch.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
  startForeground(ONGOING,new Notification.Builder(this,STATUS).setSmallIcon(Shell.statusIcon(this)).setOngoing(true)
   .setContentTitle(Season.today(this).group()).setContentText("نتابع فزعات الرفقة لمدة ساعة").setContentIntent(open(this))
   .addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"إيقاف المتابعة",stop).build()).build());
  if(!running){running=true;handler.post(loop);}handler.removeCallbacks(end);handler.postDelayed(end,3600000);
  return START_NOT_STICKY;
 }
 Runnable end=()->stopSelf();
 Runnable loop=new Runnable(){public void run(){
  if(!running)return;
  if(!Team.joined(Watch.this)){stopSelf();return;}
  Team.refresh(Watch.this,err->{if(running)handler.postDelayed(this,err.isEmpty()?15000:25000);});
 }};
 public void onTimeout(int startId,int fgsType){stopSelf();}
 public void onDestroy(){running=false;handler.removeCallbacksAndMessages(null);super.onDestroy();}
 static void clear(Context c){
  NotificationManager n=c.getSystemService(NotificationManager.class);
  for(int i=920;i<=928;i++)n.cancel(i);
 }
 static void show(Context c,JSONObject data)throws JSONException{
  channels(c);NotificationManager nm=c.getSystemService(NotificationManager.class);
  SharedPreferences prefs=Team.prefs(c);
  long now=data.getLong("now");String self=data.getString("self");
  JSONArray list=data.getJSONArray("members");JSONObject me=null;
  Map<String,String> names=new HashMap<>();
  for(int i=0;i<list.length();i++){JSONObject m=list.getJSONObject(i);names.put(m.getString("id"),m.getString("name"));if(self.equals(m.getString("id")))me=m;}
  if(me==null)return;
  Set<String> alive=new HashSet<>();
  boolean awake=me.optLong("awake")>0;
  for(int i=0;i<list.length();i++){
   JSONObject m=list.getJSONObject(i);String id=m.getString("id"),name=m.getString("name");long alarm=m.getLong("alarm");
   boolean own=self.equals(id);
   long helped=m.optLong("helped");
   String key="",title="",message="";
   if(!own&&awake&&m.optLong("awake")>me.optLong("awake")&&data.optInt("seats")==2&&now-m.optLong("awake")<180000&&!prefs.contains("late"+id+alarm)){
    key="ok"+id+alarm;title="أنتما صاحيان الآن";message=name+" أكّد استيقاظه";
   }else if(own&&!awake&&helped>0&&now-helped<180000){
    key="nudge"+helped;title="فزعة من "+names.getOrDefault(m.optString("helper"),"رفيقك");message="حان وقت الاستيقاظ، افتح لتأكيد صحوتك";
   }else if(!own&&awake&&m.optLong("awake")==0&&now-alarm>=300000&&now-alarm<3600000&&now-helped>=180000){
    key="late"+id+alarm;title="حان وقت الفزعة";message="ما وصلنا تأكيد من "+name+"، اضغط لإرسال فزعة";
   }else if(!own&&awake&&m.optLong("awake")>0&&prefs.contains("late"+id+alarm)&&now-m.optLong("awake")<180000){
    key="ok"+id+alarm;title="اطمئن على رفيقك";message=name+" أكّد استيقاظه";
   }
   if(key.isEmpty())continue;
   alive.add(key);
   if(prefs.contains(key))continue;
   int slot=prefs.getInt("slot",0)%9;
   nm.notify(920+slot,new Notification.Builder(c,EVENTS).setSmallIcon(Shell.statusIcon(c))
    .setContentTitle(title).setContentText(message).setAutoCancel(true).setTimeoutAfter(180000)
    .setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(open(c)).build());
   prefs.edit().putBoolean(key,true).putInt("slot",slot+1).putString("s"+slot,key).apply();
  }
  for(int i=0;i<9;i++){String k=prefs.getString("s"+i,"");if(!k.isEmpty()&&!alive.contains(k)){nm.cancel(920+i);prefs.edit().remove("s"+i).apply();}}
 }
}
