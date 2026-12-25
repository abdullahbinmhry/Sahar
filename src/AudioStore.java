package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.nio.file.*;
import android.media.MediaMetadataRetriever;

// Only completed files become visible to playback. Each recitation has its own directory.
public class AudioStore extends Service {
 static final String[] ids={"mishary-alafasy","mahmoud-husary","muhammad-minshawi","maher-muaiqly","mansour-salimi","yasser-dosari","abdulbasit-abdulsamad","nasser-qatami","abdulrahman-sudais","saud-shuraim","saad-ghamdi","ahmad-ajmi","ali-jaber","khalid-jalil","hazza-balushi","ayman-rushdi-swaid"};
 static final String[] names={"مشاري العفاسي","محمود خليل الحصري","محمد صديق المنشاوي","ماهر المعيقلي","منصور السالمي","ياسر الدوسري","عبد الباسط عبد الصمد","ناصر القطامي","عبد الرحمن السديس","سعود الشريم","سعد الغامدي","أحمد بن علي العجمي","علي جابر","خالد الجليل","هزاع البلوشي","أيمن رشدي سويد"};
 static final String CHANNEL="sahar_downloads";
 static final int NOTICE=1501;
 static volatile int active=-1,chapter,percent,revision;
 static volatile String message="";
 static volatile boolean cancel,ruqyah;

 static final String HAZZA="0100001010001111011111100100011110111111111111110111111111000101000111111111111111111111111111111111111111111111111";
 static boolean has(int r,int s){return r>=0&&r<ids.length&&s>0&&s<=114&&(r!=14||HAZZA.charAt(s)=='1');}
 static int total(int r){return r==14?91:114;}
 static String edition(int r){return r==6?"r3":"r1";}
 static File folder(Context c,int r){return new File(c.getFilesDir(),"recitations/"+ids[r]+"/"+edition(r));}
 static File file(Context c,int r,int s){return new File(folder(c,r),s+".mp3");}
 static String url(int r,int s){return String.format(Locale.US,"https://cdn.mp3quran.net/audio/%s/%s/%03d.mp3",ids[r],edition(r),s);}
 static String source(Context c,int r,int s){File f=file(c,r,s);return f.isFile()&&f.length()>4096?f.getAbsolutePath():url(r,s);}
 static int[][] timing(Context c,int r)throws IOException{
  int[][] out=new int[115][];
  try(BufferedReader in=Book.read(c.getAssets().open(r==4?"salimi.txt":"reader"+r+".txt"))){
   for(int i=1;i<=114;i++){String row=in.readLine();if(!has(r,i)){out[i]=new int[0];continue;}String[] line=row.split(" ");out[i]=new int[line.length];for(int j=0;j<line.length;j++)out[i][j]=Integer.parseInt(line[j]);}
  }return out;
 }
 static boolean header(byte[] b){
  return b.length>=3&&((b[0]=='I'&&b[1]=='D'&&b[2]=='3')||((b[0]&255)==255&&(b[1]&224)==224));
 }
 static int count(Context c,int r){int n=0;for(int s=1;s<=114;s++)if(file(c,r,s).isFile())n++;return n;}
 static long bytes(Context c,int r){long n=0;for(int s=1;s<=114;s++)n+=file(c,r,s).length();return n;}
 static String mb(long n){return String.format(Locale.US,"%.1f",n/1048576d)+" م.ب";}
 public IBinder onBind(Intent i){return null;}
 Notification status(String text,boolean ongoing){
  Notification.Builder b=new Notification.Builder(this,CHANNEL).setSmallIcon(Shell.statusIcon(this))
    .setContentTitle("تلاوات سَحَر • "+names[active]).setContentText(text).setOnlyAlertOnce(true).setOngoing(ongoing).setAutoCancel(!ongoing)
    .setContentIntent(PendingIntent.getActivity(this,NOTICE,ruqyah?new Intent(this,Wird.class).putExtra("screen",12):new Intent(this,Wird.class).putExtra("downloads",active),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
  if(ongoing)b.setProgress(100,percent,percent==0).addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,"إيقاف",PendingIntent.getService(this,NOTICE,new Intent(this,AudioStore.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE)).build());
  return b.build();
 }
 public int onStartCommand(Intent i,int flags,int startId){
  if(i==null||"stop".equals(i.getAction())){cancel=true;if(active<0)stopSelf();return START_NOT_STICKY;}
  int r=i.getIntExtra("reader",-1),single=i.getIntExtra("surah",-1);
  if(active>=0)return START_NOT_STICKY;
  if(r<0||r>=ids.length||single<0||single>114){stopSelf();return START_NOT_STICKY;}
  ruqyah=i.getBooleanExtra("ruqyah",false);active=r;chapter=single==0?1:single;percent=0;message="";cancel=false;revision++;
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel(CHANNEL,"تنزيل التلاوات",NotificationManager.IMPORTANCE_LOW));
  try{startForeground(NOTICE,status("تجهيز التنزيل",true));}catch(RuntimeException e){active=-1;message="تعذّر بدء التنزيل";revision++;stopSelf();return START_NOT_STICKY;}
  new Thread(()->{
   String result;
   try{
    int[][] times=timing(this,r);
    for(int s=single==0?1:single;s<=(single==0?114:single);s++){
     if(cancel)break;
     if(ruqyah&&!Ruqyah.contains(s))continue;
     if(!has(r,s)||file(this,r,s).isFile())continue;
     chapter=s;percent=0;
     try{download(r,s,times[s][times[s].length-1]);}
     catch(IOException ex){
      if(cancel||ex instanceof NoSpace)throw ex;
      Thread.sleep(1300);if(cancel)break;
      download(r,s,times[s][times[s].length-1]);
     }
     revision++;
    }
    result=cancel?"توقّف التنزيل وحُفظت السور المكتملة":"اكتمل التنزيل • "+names[r];
   }catch(Exception ex){result=cancel?"توقّف التنزيل وحُفظت السور المكتملة":ex instanceof NoSpace?"المساحة غير كافية":"تعذّر تنزيل السورة "+Reader.ar(chapter)+"، أعد المحاولة لإكمال السور المتبقية";}
   String end=result;
   new Handler(Looper.getMainLooper()).post(()->{
    if(active!=r)return;
    stopForeground(STOP_FOREGROUND_REMOVE);
    try{nm.notify(NOTICE+1,status(end,false));}catch(RuntimeException ignored){}
    message=end;active=-1;revision++;stopSelf();
   });
  },"Sahar-Surah").start();
  return START_NOT_STICKY;
 }
 HttpURLConnection openAudio(String url)throws IOException{return (HttpURLConnection)new URL(url).openConnection();}
 void verifyDuration(File tmp,int last)throws Exception{
   MediaMetadataRetriever meta=new MediaMetadataRetriever();
   try{meta.setDataSource(tmp.getAbsolutePath());if(Long.parseLong(meta.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION))<=last)throw new IOException();}
   finally{meta.release();}
 }
 static class NoSpace extends IOException{}
 void download(int r,int s,int last)throws Exception{
  File dest=file(this,r,s),dir=dest.getParentFile();dir.mkdirs();
  File tmp=new File(dir,"current.part");
  HttpURLConnection http=openAudio(url(r,s));
  http.setConnectTimeout(15000);http.setReadTimeout(23000);http.setRequestProperty("Accept-Encoding","identity");
  try{
   if(http.getResponseCode()!=200)throw new IOException();
   long size=http.getContentLengthLong();
   if(size>0&&dir.getUsableSpace()<size+16777216)throw new NoSpace();
   long done=0,next=0;
   try(InputStream input=new BufferedInputStream(http.getInputStream());FileOutputStream output=new FileOutputStream(tmp)){
    byte[] b=new byte[65536];int n;
    while((n=input.read(b))!=-1){
     if(cancel)throw new InterruptedIOException();
     output.write(b,0,n);done+=n;
     if(SystemClock.elapsedRealtime()>=next){
      next=SystemClock.elapsedRealtime()+1000;
      if(dir.getUsableSpace()<8388608)throw new NoSpace();
      percent=size>0?(int)(100*done/size):0;
      getSystemService(NotificationManager.class).notify(NOTICE,status("سورة "+Reader.ar(s)+" • "+mb(done),true));
     }
    }
    output.getFD().sync();
   }
   if(done<=4096||size>=0&&done!=size)throw new IOException();
   try(DataInputStream f=new DataInputStream(new FileInputStream(tmp))){byte[] b=new byte[3];f.readFully(b);if(!header(b))throw new IOException();}
   verifyDuration(tmp,last);
   if(!cancel)Files.move(tmp.toPath(),dest.toPath(),StandardCopyOption.ATOMIC_MOVE);
  }finally{http.disconnect();tmp.delete();}
 }
 public void onTimeout(int id,int type){cancel=true;stopSelf();}
 public void onDestroy(){cancel=true;super.onDestroy();}
}
