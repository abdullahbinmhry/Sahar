package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.os.*;
import android.widget.Toast;
import java.io.*;
import java.util.*;

public class Playback extends Service {
 static Playback live;
 static final int ID=2141;
 static final String CHANNEL="sahar_recital";
 static final String[] commands={"prev","play","pause","next","stop"};
 final Handler handler=new Handler(Looper.getMainLooper());
 final AudioAttributes attrs=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
 MediaPlayer player;MediaSession session;AudioManager audio;AudioFocusRequest focus;
 int reader,sura,ayah,loaded=-1;int[][] times;
 boolean full; int startMark,clip;
 boolean ruqyah,localOnly,local,ready,playing,wants,resumeAfterFocus,hasFocus,closing;
 String[] titles=new String[115];
 final BroadcastReceiver unplug=new BroadcastReceiver(){public void onReceive(Context c,Intent i){pause(false);}};
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){
  super.onCreate();live=this;
  try(BufferedReader in=Book.read(getAssets().open("names.txt"))){for(int n=1;n<=114;n++)titles[n]=in.readLine();}catch(Exception ignored){}
  NotificationChannel ch=new NotificationChannel(CHANNEL,"مشغّل التلاوة",NotificationManager.IMPORTANCE_LOW);ch.setSound(null,null);
  getSystemService(NotificationManager.class).createNotificationChannel(ch);
  audio=getSystemService(AudioManager.class);
  focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attrs).setWillPauseWhenDucked(true).setOnAudioFocusChangeListener(change->{
   if(change==AudioManager.AUDIOFOCUS_GAIN){if(resumeAfterFocus&&!Ring.active){resumeAfterFocus=false;resume();}}
   else if(change==AudioManager.AUDIOFOCUS_LOSS)pause(false);
   else if(wants)pause(true);
  },handler).build();
  session=new MediaSession(this,"Sahar");
  session.setCallback(new MediaSession.Callback(){
   public void onPlay(){resume();}
   public void onPause(){pause(false);}
   public void onSkipToNext(){step(1);}
   public void onSkipToPrevious(){step(-1);}
   public void onStop(){end();}
   public void onSeekTo(long ms){if(ready&&player!=null)try{player.seekTo(Math.max(0,Math.min(ms,player.getDuration())),MediaPlayer.SEEK_CLOSEST);}catch(Exception ignored){}}
  },handler);
  IntentFilter filter=new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
  if(Build.VERSION.SDK_INT>=33)registerReceiver(unplug,filter,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(unplug,filter);
 }
 public int onStartCommand(Intent i,int flags,int startId){
  if(i==null||closing){end();return START_NOT_STICKY;}
  String action=i.getAction();
  if("open".equals(action)){
   clip=i.getIntExtra("clip",0);full=i.getBooleanExtra("full",false);startMark=i.getIntExtra("mark",0);ruqyah=i.getBooleanExtra("ruqyah",false);reader=i.getIntExtra("reader",-1);localOnly=i.getBooleanExtra("local",false);
   load(i.getIntExtra("surah",1),i.getIntExtra("verse",1));
  }else if(player==null||"stop".equals(action))end();
  else if("prev".equals(action))step(-1);
  else if("next".equals(action))step(1);
  else if("pause".equals(action))pause(false);
  else if("play".equals(action))resume();
  return START_NOT_STICKY;
 }
 PendingIntent control(int k){return PendingIntent.getService(this,ID+k,new Intent(this,Playback.class).setAction(commands[k]),PendingIntent.FLAG_IMMUTABLE);}
 PendingIntent screen(){return PendingIntent.getActivity(this,ID,new Intent(this,Wird.class).putExtra("screen",ruqyah?12:1).putExtra("nowPlaying",true),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 void publish(){
  if(closing||sura<1)return;
  String title=full?(clip>=17?Ruqyah.track(clip):"الرقية الشرعية"):(ruqyah?"الرقية • ":"سورة ")+titles[sura],artist=full?(clip<17?"مشاري العفاسي":clip==21?"ابن باز":"حمد الدريهم"):AudioStore.names[reader];
  long duration=ready?player.getDuration():0,pos=ready?player.getCurrentPosition():0;
  long actions=PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_STOP;
  if(ready)actions|=PlaybackState.ACTION_SEEK_TO;
  if(full?clip<17:sura>1)actions|=PlaybackState.ACTION_SKIP_TO_PREVIOUS;
  if(full?clip<17:sura<114)actions|=PlaybackState.ACTION_SKIP_TO_NEXT;
  session.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,title).putString(MediaMetadata.METADATA_KEY_ARTIST,artist).putLong(MediaMetadata.METADATA_KEY_DURATION,duration).build());
  session.setPlaybackState(new PlaybackState.Builder().setActions(actions).setState(!ready&&wants?PlaybackState.STATE_BUFFERING:playing?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,pos,playing?1f:0f).build());
  session.setSessionActivity(screen());session.setActive(true);
  Notification n=new Notification.Builder(this,CHANNEL).setSmallIcon(Shell.statusIcon(this)).setContentTitle(title).setContentText(artist+(local?" • من الجهاز":""))
    .setContentIntent(screen()).setCategory(Notification.CATEGORY_TRANSPORT).setVisibility(Notification.VISIBILITY_PUBLIC).setOnlyAlertOnce(true).setOngoing(true)
    .addAction(android.R.drawable.ic_media_previous,"السابقة",control(0))
    .addAction(wants?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,wants?"إيقاف مؤقت":"تشغيل",control(wants?2:1))
    .addAction(android.R.drawable.ic_media_next,"التالية",control(3))
    .addAction(android.R.drawable.ic_menu_close_clear_cancel,"إنهاء",control(4))
    .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1,2)).build();
  startForeground(ID,n);
 }
 void release(){
  handler.removeCallbacks(timeout);handler.removeCallbacks(poll);ready=playing=false;
  if(player!=null){MediaPlayer old=player;player=null;old.release();}
 }
 void fail(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();end();}
 void end(){if(closing)return;closing=true;if(live==this)live=null;release();abandon();session.setActive(false);stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
 void abandon(){if(hasFocus)audio.abandonAudioFocusRequest(focus);hasFocus=false;}
 void pause(boolean transientLoss){
  if(closing||player==null)return;
  resumeAfterFocus=transientLoss&&wants;wants=false;
  if(playing)player.pause();playing=false;handler.removeCallbacks(poll);
  if(!transientLoss)abandon();publish();
 }
 void resume(){
  if(closing||player==null||Ring.active)return;
  wants=true;resumeAfterFocus=false;
  try{
   if(!hasFocus)hasFocus=audio.requestAudioFocus(focus)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
   if(!hasFocus){pause(false);return;}
   if(ready&&!playing){player.start();playing=true;handler.removeCallbacks(poll);handler.post(poll);}
   publish();
  }catch(Exception e){fail("تعذّر تشغيل التلاوة");}
 }
 void step(int delta){
  if(full){if(clip>=17)return;if(ready){int n=Ruqyah.index(player.getCurrentPosition())+delta;if(n>=Ruqyah.marks.length){end();return;}player.seekTo(Ruqyah.marks[Math.max(0,n)],MediaPlayer.SEEK_CLOSEST);}return;}
  int next=ruqyah?Ruqyah.step(sura,delta):sura+delta;if(next<1||next>114)return;
  load(next,1);
 }
 void complete(){
  if(full||sura>=114)end();else step(1);
 }
 final Runnable timeout=()->{if(!ready)fail("تعذّر تحميل التلاوة، تحقّق من الاتصال");};
 void load(int s,int a){
  if(closing)return;
  if(!full&&!AudioStore.has(reader,s)){fail("السورة غير متاحة بصوت هذا القارئ");return;}
  release();sura=s;ayah=a;wants=true;resumeAfterFocus=false;
  String path=full?"":AudioStore.source(this,reader,s);local=full||path.startsWith("/");
  if(localOnly&&!local){fail("سورة "+titles[s]+" غير محفوظة على الجهاز");return;}
  try{
   publish();
   if(!full&&loaded!=reader){times=AudioStore.timing(this,reader);loaded=reader;}
   int offset=full?startMark:a==1?0:times[s][a-1];
   MediaPlayer m=new MediaPlayer();player=m;m.setAudioAttributes(attrs);m.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
   m.setOnErrorListener((o,x,y)->{if(o==player)fail(local?"تعذّر فتح التسجيل المحفوظ. أعد تنزيل السورة.":"تعذّر تشغيل التلاوة. تحقّق من الإنترنت");return true;});
   m.setOnCompletionListener(o->{if(o==player)complete();});
   m.setOnSeekCompleteListener(o->{if(o==player){if(!ready)prepared();else{position();publish();}}});
   m.setOnPreparedListener(o->{if(o!=player)return;
    try{if(offset>0&&offset<o.getDuration())o.seekTo(offset,MediaPlayer.SEEK_CLOSEST);
    else if(offset==0)prepared();else fail("تعذّر تحديد بداية الآية");}catch(Exception e){fail("تعذّر بدء التلاوة");}
   });
   if(full)m.setDataSource(this,android.net.Uri.parse("android.resource://"+getPackageName()+"/raw/"+Ruqyah.raw(clip)));else if(local){try(FileInputStream in=new FileInputStream(path)){m.setDataSource(in.getFD());}}else m.setDataSource(path);
   handler.postDelayed(timeout,35000);m.prepareAsync();
  }catch(Exception ex){fail("تعذّر فتح التلاوة");}
 }
 void prepared(){ready=true;handler.removeCallbacks(timeout);if(wants)resume();else publish();}
 static int verseAt(int[] marks,int ms){int i=Arrays.binarySearch(marks,ms);return Math.max(1,i>=0?i+1:-i-1);}
 void position(){if(ready&&!full)ayah=verseAt(times[sura],player.getCurrentPosition());}
 final Runnable poll=new Runnable(){public void run(){if(!playing)return;position();handler.postDelayed(this,250);}};
 public void onDestroy(){
  if(live==this)live=null;closing=true;release();abandon();session.release();unregisterReceiver(unplug);super.onDestroy();
 }
}
