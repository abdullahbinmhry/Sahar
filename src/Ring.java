package app.injaz.musahar;
import android.app.*;
import android.os.*;
import android.media.*;
import android.content.*;
public class Ring extends Service {
 static final String CHANNEL="wake";
 static boolean active;
 MediaPlayer player; Vibrator vib;
 public IBinder onBind(Intent i){return null;}
 static void channel(Context c){
  NotificationChannel n=new NotificationChannel(CHANNEL,"منبّه سَحَر",NotificationManager.IMPORTANCE_HIGH);
  n.setSound(null,null);c.getSystemService(NotificationManager.class).createNotificationChannel(n);
 }
 public int onStartCommand(Intent i,int flags,int startId){
  
  if(i==null){if(!active)stopSelf();return START_NOT_STICKY;}
  SharedPreferences p=Clock.pref(this);
  long event=i.getLongExtra("t",-1);
  if("stop".equals(i.getAction())){
   if(!p.getBoolean("insideOnly",false)&&event==p.getLong("t",0))Clock.cancel(this);
   if(!active)stopSelf();return START_NOT_STICKY;
  }
  if("backup".equals(i.getAction())&&(Team.linked(this)!=event||Team.prefs(this).getBoolean("confirmed",false))){if(!active)stopSelf();return START_NOT_STICKY;}
  if(i.getIntExtra("id",2)==5&&event==p.getLong("second",0))Clock.advance(this);
  if(event!=p.getLong("t",0)){if(!active)stopSelf();return START_NOT_STICKY;}
  if(active){if(player!=null){player.release();player=null;}if(vib!=null)vib.cancel();}
  channel(this);
  PendingIntent stop=PendingIntent.getService(this,3,new Intent(this,Ring.class).setAction("stop").putExtra("t",event),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  PendingIntent awake=PendingIntent.getActivity(this,74,new Intent(this,Wird.class).putExtra("screen",3).putExtra("confirm",event),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  Notification.Builder builder=new Notification.Builder(this,CHANNEL).setSmallIcon(Shell.statusIcon(this))
   .setContentTitle(p.getString("title","سَحَر")+"  •  حان وقت الاستيقاظ")
   .setContentText("يستمر الرنين حتى توقفه أو تختار الغفوة").setContentIntent(Clock.open(this))
   .setCategory(Notification.CATEGORY_ALARM).setOngoing(true);
  if(p.getBoolean("insideOnly",false))builder.setContentText("افتح سَحَر لإيقاف المنبّه أو الغفوة");
  else builder.addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"أنا صاحي",awake).build())
   .addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"إيقاف الحالي",stop).build());
  if(Build.VERSION.SDK_INT<34||getSystemService(NotificationManager.class).canUseFullScreenIntent())
   builder.setFullScreenIntent(Clock.open(this),true);
  Notification n=builder.build();
  startForeground(4,n);active=true;if(Playback.live!=null)Playback.live.pause(false);
  if(event==Team.linked(this))Watch.begin(this);
  sound(p);
  vib=getSystemService(Vibrator.class);vib.vibrate(VibrationEffect.createWaveform(new long[]{0,450,850},0));
  return START_REDELIVER_INTENT;
 }
 final Handler retries=new Handler(Looper.getMainLooper());
 void retry(){
  retries.removeCallbacksAndMessages(null);
  retries.postDelayed(()->{if(active&&player==null)sound(Clock.pref(this));},3000);
 }
 void sound(SharedPreferences p){
  String custom=p.getString("audio",null);
  int tone=Tones.selected(p);
  boolean used=tone>0&&Tones.applies(p.getString("title",""))&&play(Tones.uri(this,tone));
  if(!used&&(custom==null||!play(android.net.Uri.parse(custom)))){
   if(!play(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))&&!play(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))&&!play(Tones.uri(this,1)))retry();
  }
 }
 boolean play(android.net.Uri uri){
  try{
   player=new MediaPlayer();player.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
   player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
   player.setOnErrorListener((m,x,y)->{if(player==m){player=null;m.release();retry();}return true;});
   player.setDataSource(this,uri);player.setLooping(true);player.prepare();player.start();return true;
  }catch(Exception e){if(player!=null)player.release();player=null;return false;}
 }
 public void onDestroy(){active=false;retries.removeCallbacksAndMessages(null);if(player!=null)player.release();if(vib!=null)vib.cancel();super.onDestroy();}
}
