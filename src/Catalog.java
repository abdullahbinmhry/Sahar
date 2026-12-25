package app.injaz.musahar;
import android.app.job.*;
import android.content.*;
import android.net.*;

import java.io.*;
import java.net.*;

import java.util.*;
import org.json.*;

public final class Catalog extends JobService {
 static final int JOB=30301;
 static final int MAX=2000000;
 static boolean watching;
 static void schedule(Context c){
  try{
   JobScheduler js=c.getSystemService(JobScheduler.class);
   if(js.getPendingJob(JOB)==null)js.schedule(new JobInfo.Builder(JOB,new ComponentName(c,Catalog.class))
    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).setPeriodic(12*3600000L).build());
  }catch(RuntimeException ignored){}
 }
 static synchronized void watch(Context ctx){
  if(watching||Daily.next==Long.MAX_VALUE)return;
  Context c=ctx.getApplicationContext();schedule(c);
  try{
   c.getSystemService(ConnectivityManager.class).registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback(){
    boolean connected;
    public void onLost(Network n){connected=false;}
    public void onCapabilitiesChanged(Network n,NetworkCapabilities caps){
     boolean online=caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
     if(online&&!connected)Daily.reconnect(c);
     connected=online;
    }
   });watching=true;
  }catch(RuntimeException ignored){}
 }
 private volatile JobParameters active;
 public boolean onStartJob(JobParameters p){
  active=p;
  new Thread(()->{
   boolean ok=fetch(this);
   new android.os.Handler(getMainLooper()).post(()->{if(active==p){active=null;jobFinished(p,!ok);}});
  },"Sahar-catalog-job").start();return true;
 }
 public boolean onStopJob(JobParameters p){active=null;return true;}
 static SharedPreferences cache(Context c){return c.getSharedPreferences("catalog301",0);}
 static String key(String row){
  return row.startsWith("Q\t")?row:Finder.fold(row.split("\t",-1)[3]);
 }
 static int[] counts;
 static synchronized int[] lengths(Context c)throws Exception{
  if(counts==null){
   int[] a=new int[115];
   try(BufferedReader r=Book.read(c.getAssets().open("quran.txt"))){
    String line;while((line=r.readLine())!=null)if(!line.isEmpty()&&!line.startsWith("#"))a[Integer.parseInt(line.substring(0,line.indexOf('|')))]++;
   }
   counts=a;
  }
  return counts;
 }
 static List<List<String>> decode(Context c,String data)throws Exception{
  JSONObject obj=new JSONObject(data);JSONArray rows=obj.getJSONArray("rows");
  if(rows.length()!=obj.getInt("count")||rows.length()>6000)throw new IOException();
  List<List<String>> out=new ArrayList<>();for(String name:Messages.names)out.add(new ArrayList<>());
  Set<String> seen=new HashSet<>();
  for(int i=0;i<rows.length();i++){
   String row=rows.getString(i);String[] a=row.split("\t",-1);
   if(a.length!=4||a[0].length()!=1||row.length()>2200||row.contains("\n")||row.contains("\r"))throw new IOException();
   int group=Messages.group(row);
   if(group==4||group==8){
    int s=Integer.parseInt(a[1]),v=Integer.parseInt(a[2]);
    if(s<1||s>114||v<1||v>lengths(c)[s]||!a[1].equals(""+s)||!a[2].equals(""+v))throw new IOException();
   }
   if(group==4?!a[3].isEmpty():Finder.fold(a[3]).isEmpty())throw new IOException();
   if(group<=3&&a[1].trim().isEmpty()||group<3&&a[2].trim().isEmpty())throw new IOException();
   if((a[0].equals("A")||group==3)&&Integer.parseInt(a[1])<1)throw new IOException();
   if(seen.add(key(row)))out.get(group).add(row);
  }
  int[] min={30,50,10,100,100,35,28,30,50};
  for(int i=0;i<min.length;i++)if(out.get(i).size()<min[i])throw new IOException();
  if(out.get(4).size()!=100)throw new IOException();
  return out;
 }
 static List<List<String>> saved(Context c){
  try{return decode(c,cache(c).getString("data",""));}catch(Exception e){return null;}
 }
 static void install(Context c,String data)throws Exception{
  List<List<String>> checked=decode(c,data);
  SharedPreferences p=cache(c);
  boolean changed=!data.equals(p.getString("data",""));
  SharedPreferences.Editor edit=p.edit().putLong("time",System.currentTimeMillis());
  if(changed)edit.putString("data",data);
  if(!edit.commit())throw new IOException();
  synchronized(Messages.class){Messages.library=checked;}
  Daily.revision++;
 }
 private static final Object transfer=new Object();
 static boolean fetch(Context c){
  synchronized(transfer){
   long age=System.currentTimeMillis()-cache(c).getLong("time",0);
   if(age>=0&&age<30000)return true;
   HttpURLConnection conn=null;
   try{
    String url=Endpoint.URL.substring(0,Endpoint.URL.lastIndexOf('/')+1)+"sahar_catalog_301";
    conn=(HttpURLConnection)new URL(url).openConnection();
    conn.setRequestProperty("apikey",Endpoint.KEY);conn.setRequestProperty("Content-Type","application/json");
    conn.setConnectTimeout(6500);conn.setReadTimeout(10000);conn.setInstanceFollowRedirects(false);conn.setUseCaches(false);
    conn.setDoOutput(true);conn.setRequestMethod("POST");
    try(OutputStream stream=conn.getOutputStream()){stream.write(new byte[]{123,125});}
    if(conn.getResponseCode()!=200)throw new IOException("HTTP "+conn.getResponseCode());
    try(InputStream in=conn.getInputStream()){
     ByteArrayOutputStream data=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;
     while((n=in.read(buf))!=-1){if(data.size()+n>MAX)return false;data.write(buf,0,n);}
     install(c,data.toString("UTF-8"));return true;
    }
   }catch(Exception ignored){return false;}finally{if(conn!=null)conn.disconnect();}
  }
 }
}
