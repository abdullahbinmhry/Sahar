package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import java.net.*;
import java.io.*;
import org.json.*;
public class Host extends Service{
 static volatile LocalRoom active;
 static volatile ServerSocket listener;
 static InetAddress wifi(Context c)throws Exception{
  ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);
  for(Network n:cm.getAllNetworks()){
   NetworkCapabilities cap=cm.getNetworkCapabilities(n);LinkProperties lp=cm.getLinkProperties(n);
   if(lp==null||cap==null||!cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))continue;
   for(LinkAddress a:lp.getLinkAddresses())if(a.getAddress() instanceof Inet4Address&&a.getAddress().isSiteLocalAddress())return a.getAddress();
  }
  throw new IOException("wifi");
 }
 static synchronized void bind(LocalRoom room)throws Exception{
  if(listener!=null)listener.close();
  ServerSocket server=new ServerSocket();server.setReuseAddress(true);
  server.bind(new InetSocketAddress(InetAddress.getByAddress(java.util.Arrays.copyOf(room.secret,4)),LocalRoom.PORT),8);
  listener=server;active=room;
 }
 static JSONObject call(Context c,String op,String room,JSONObject q)throws Exception{
  if(op.equals("pair")||op.equals("group")){
   LocalRoom local=LocalRoom.create(wifi(c),op.equals("pair")?2:8);
   JSONObject result=local.process(q.put("op","join"));
   bind(local);
   Team.prefs(c).edit().putString("host",local.data.toString()).putString("hostCode",local.code).apply();
   c.startForegroundService(new Intent(c,Host.class));return result;
  }
  if(room.equals(Team.prefs(c).getString("hostCode",""))){
   if(active==null)resumeHost(c);
   JSONObject response=active.process(q);persist(c,active);return response;
  }
  return LocalRoom.remote(room,q);
 }
 static synchronized void persist(Context c,LocalRoom l){
  if(active!=l)return;
  synchronized(l){Team.prefs(c).edit().putString("host",l.data.toString()).apply();}
 }
 static synchronized void resumeHost(Context c)throws Exception{
  if(active!=null)return;
  SharedPreferences p=Team.prefs(c);
  LocalRoom local=new LocalRoom(p.getString("hostCode",""),new JSONObject(p.getString("host","{}")));
  bind(local);c.startForegroundService(new Intent(c,Host.class));
 }
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent intent,int flags,int id){
  Watch.channels(this);
  startForeground(980,new Notification.Builder(this,Watch.STATUS).setSmallIcon(Shell.statusIcon(this))
   .setContentTitle("استضافة الرفقة عبر الواي فاي").setContentText("افتح المجموعة للمغادرة وإنهاء الاستضافة").setContentIntent(Watch.open(this)).setOngoing(true).build());
  final LocalRoom l=active;final ServerSocket server=listener;
  if(l==null||server==null){stopSelf();return START_NOT_STICKY;}
  new Thread(()->{
   try{
    server.setSoTimeout(30000);
    while(server==listener&&System.currentTimeMillis()<l.data.optLong("expires")){
     try(Socket s=server.accept()){l.serve(s);persist(this,l);}catch(Exception e){if(server.isClosed())break;}
    }
   }catch(Exception ignored){}finally{if(listener==server)stopSelf(id);}
  }).start();
  return START_NOT_STICKY;
 }
 public void onDestroy(){try{if(listener!=null)listener.close();}catch(Exception ignored){}listener=null;active=null;super.onDestroy();}
}
