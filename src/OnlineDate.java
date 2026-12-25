package app.injaz.musahar;
import android.content.*;
import android.os.SystemClock;
import java.io.*;
import java.net.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.json.JSONObject;
final class OnlineDate {
 static final DateTimeFormatter format=DateTimeFormatter.ofPattern("dd-MM-uuuu",Locale.US);
 static volatile long anchor,elapsed;
 static volatile int revision;
 static long retryAt;static boolean running;
 static LocalDate current(){
  long age=SystemClock.elapsedRealtime()-elapsed;
  if(anchor>0&&age>=0&&age<172800000L)return Instant.ofEpochMilli(anchor+age).atZone(ZoneId.systemDefault()).toLocalDate();
  return LocalDate.now();
 }
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("onlineCalendar",0);}
 static Season forDay(Context c,LocalDate now,int shift){
  SharedPreferences p=prefs(c);
  if(p.getLong("civil",-1)==now.plusDays(shift).toEpochDay())
   return new Season(now,p.getInt("year",0),p.getInt("month",0),p.getInt("day",0));
  return Season.at(now,shift);
 }
 static boolean cached(Context c){return prefs(c).getLong("civil",-1)==current().toEpochDay();}
 static Season parse(LocalDate civil,String s)throws Exception{
  JSONObject root=new JSONObject(s),data=root.getJSONObject("data"),h=data.getJSONObject("hijri");
  if(root.getInt("code")!=200||!data.getJSONObject("gregorian").getString("date").equals(civil.format(format))||!"UAQ".equals(h.getString("method")))throw new IOException();
  int y=h.getInt("year"),m=h.getJSONObject("month").getInt("number"),d=h.getInt("day");
  Season base=Season.at(civil,0);
  if(m<1||m>12||d<1||d>30||Math.abs(y-base.year)>1)throw new IOException();
  for(int i=-2;i<=2;i++){
   Season check=Season.at(civil,i);
   if(check.year==y&&check.month==m&&check.day==d)return check;
  }
  throw new IOException();
 }
 static void download(Context c)throws Exception{
  LocalDate target=current();
  for(int attempt=0;attempt<2;attempt++){
   HttpURLConnection con=(HttpURLConnection)new URL("https://api.aladhan.com/v1/gToH/"+target.format(format)+"?calendarMethod=UAQ").openConnection();
   con.setConnectTimeout(5000);con.setReadTimeout(6500);con.setUseCaches(false);con.setInstanceFollowRedirects(false);
   try{
    if(con.getResponseCode()!=200)throw new IOException();
    long time=con.getDate(),age=con.getHeaderFieldInt("Age",0);
    if(time<=0||age<0||age>86400)throw new IOException();
    time+=age*1000;
    LocalDate verified=Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDate();
    if(!target.equals(verified)){target=verified;continue;}
    StringBuilder text=new StringBuilder();
    try(BufferedReader r=Book.read(con.getInputStream())){
     String line;while((line=r.readLine())!=null){text.append(line);if(text.length()>32768)throw new IOException();}
    }
    Season s=parse(target,text.toString());
    prefs(c).edit().putLong("civil",target.toEpochDay()).putInt("year",s.year).putInt("month",s.month).putInt("day",s.day).apply();
    elapsed=SystemClock.elapsedRealtime();anchor=time;revision++;return;
   }finally{con.disconnect();}
  }
 }
 static synchronized void refresh(Context context){
  if(running||SystemClock.elapsedRealtime()<retryAt||cached(context)&&anchor>0)return;
  Context c=context.getApplicationContext();running=true;
  new Thread(()->{
   try{download(c);}catch(Exception ignored){}
   finally{synchronized(OnlineDate.class){running=false;retryAt=SystemClock.elapsedRealtime()+300000L;}}
  },"Sahar-calendar").start();
 }
}
