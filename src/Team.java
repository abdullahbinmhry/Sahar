package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.os.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

final class Team {
 static final ExecutorService serial=Executors.newSingleThreadExecutor();
 static final Handler main=new Handler(Looper.getMainLooper());
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("circle",0);}
 static boolean joined(Context c){return prefs(c).contains("room")&&prefs(c).getLong("expires",0)>System.currentTimeMillis();}
 static long linked(Context c){return joined(c)?prefs(c).getLong("alarm",0):0;}
 static JSONObject state(Context c){
  try{return new JSONObject(prefs(c).getString("data","{}"));}catch(Exception e){return new JSONObject();}
 }
 static String error(String s){
  if(s.contains("wifi"))return "اتصل بشبكة واي فاي أولًا.";
  if(s.contains("room_full"))return "اكتمل عدد المشاركين.";
  if(s.contains("name_used"))return "الاسم مستخدم، اختر اسمًا آخر.";
  if(s.contains("invalid_code")||s.contains("not_member"))return "الرمز غير صالح أو انتهت الجلسة.";
  if(s.contains("already_sent"))return "سبقك أحد الأصدقاء بالفزعة.";
  if(s.contains("invalid_input"))return "راجع اسمك وموعد المنبّه القادم.";
  if(s.contains("not_due"))return "تغيّرت حالة صديقك، حدّث القائمة.";
  return Endpoint.cloud()?"تعذّرت المزامنة. تحقّق من الاتصال وأعد المحاولة.":"تعذّر الوصول للمضيف. تأكد من الشبكة والرمز.";
 }
 static JSONObject exchange(String op,String room,String token,String name,long wake,String peer)throws Exception{

  JSONObject req=new JSONObject().put("op",op).put("invite",room).put("device",token)
    .put("nickname_in",name).put("wake",wake).put("peer",peer==null?JSONObject.NULL:peer);
  return post(req);
 }
 static JSONObject post(JSONObject req)throws Exception{
  HttpURLConnection h=(HttpURLConnection)new URL(Endpoint.URL).openConnection();
  try{
   h.setRequestMethod("POST");h.setConnectTimeout(10000);h.setReadTimeout(16000);h.setInstanceFollowRedirects(false);
   h.setRequestProperty("apikey",Endpoint.KEY);h.setRequestProperty("Content-Type","application/json");h.setDoOutput(true);
   try(OutputStream out=h.getOutputStream()){out.write(req.toString().getBytes("UTF-8"));}
   int code=h.getResponseCode();StringBuilder b=new StringBuilder();
   try(BufferedReader in=Book.read(code==200?h.getInputStream():h.getErrorStream())){
    String line;while((line=in.readLine())!=null){b.append(line);if(b.length()>64000)throw new IOException();}
   }
   if(code!=200)throw new IOException(b.toString());
   return new JSONObject(b.toString());
  }finally{h.disconnect();}
 }
 interface Result{void finish(String error);}
 static void sync(Context context,String action,String code,String nickname,String peer,Result cb){
  Context c=context.getApplicationContext();SharedPreferences p=prefs(c);
  long expected=Clock.pref(c).getLong("t",0);
  serial.execute(()->{
   String fault="";
   try{
    boolean create=action.startsWith("wifi_")||action.equals("group")||action.equals("pair")||action.equals("join");
    String token=p.getString("token",UUID.randomUUID().toString());
    p.edit().putString("token",token).apply();
    String room=create?code:p.getString("room","");
    if(!create&&room.isEmpty())throw new IOException("invalid_code");
    String op=action;
    long t=create?expected:p.getLong("alarm",0);
    if(create&&!joined(c)&&p.contains("room")){reset(c);token=UUID.randomUUID().toString();p.edit().putString("token",token).apply();}
    if(create&&joined(c))throw new IOException("room_full");
    if(action.equals("sync"))op=p.getString("pending","sync");
    boolean local=room.length()==27||(!Endpoint.cloud()&&room.isEmpty())||op.startsWith("wifi_");
    op=op.replace("wifi_","");
    JSONObject data=local?Host.call(c,op,room,new JSONObject().put("op",op).put("device",token).put("nickname_in",nickname).put("wake",t).put("peer",peer==null?JSONObject.NULL:peer)):exchange(op,room,token,nickname,t,peer);
    if(op.equals("leave")){
     reset(c);
    }else{
     String key=data.getString("room");
     if(!create&&!key.equals(p.getString("room","")))throw new IOException("invalid_code");
     SharedPreferences.Editor e=p.edit().putString("room",key).putLong("expires",data.getLong("expires"))
      .putString("data",data.toString()).putLong("updated",System.currentTimeMillis());
     if(create)e.putString("name",nickname).putLong("alarm",expected).remove("confirmed").remove("pending");
     if(op.equals(p.getString("pending",""))&&t==p.getLong("alarm",0))e.remove("pending");
     e.apply();
     if(create){
      if(Clock.pref(c).getLong("t",0)!=expected)queue(c,"leave",0);
      else backup(c);
     }
     if(!p.contains("pending"))Watch.show(c,data);
    }
   }catch(Exception ex){
    String reason=String.valueOf(ex.getMessage());fault=error(reason);
    if(!action.equals("join")&&(reason.contains("invalid_code")||reason.contains("not_member")))reset(c);
   }
   String result=fault;if(cb!=null)main.post(()->cb.finish(result));
  });
 }
 static void refresh(Context c,Result cb){sync(c,"sync","","",null,cb);}
 static void reset(Context c){
  c.stopService(new Intent(c,Host.class));clearBackup(c);prefs(c).edit().clear().apply();c.stopService(new Intent(c,Watch.class));Watch.clear(c);
 }
 static void queue(Context c,String action,long time){
  if(!joined(c))return;
  SharedPreferences.Editor e=prefs(c).edit().putString("pending",action);
  if(time>0)e.putLong("alarm",time);
  if(action.equals("confirm"))e.putBoolean("confirmed",true);
  if(action.equals("reschedule"))e.remove("confirmed");
  e.apply();clearBackup(c);
  if(action.equals("reschedule"))backup(c);
  refresh(c,null);
 }
 static void confirmed(Context c,long event){
  if(event!=0&&linked(c)==event){queue(c,"confirm",0);Watch.begin(c);}
 }
 static void cancel(Context c,long event){if(event>0&&linked(c)==event&&!prefs(c).getBoolean("confirmed",false))queue(c,"leave",0);}
 static void changed(Context c,long old,long time){if(old>0&&linked(c)==old&&!prefs(c).getBoolean("confirmed",false))queue(c,"reschedule",time);}
 static void clearBackup(Context c){
  PendingIntent pi=PendingIntent.getForegroundService(c,88,new Intent(c,Ring.class).setAction("backup"),PendingIntent.FLAG_NO_CREATE|PendingIntent.FLAG_IMMUTABLE);
  if(pi!=null)Clock.mgr(c).cancel(pi);
 }
 static void backup(Context c){
  long alarm=linked(c),t=alarm+360000L;
  if(alarm==0||t<=System.currentTimeMillis()||prefs(c).getBoolean("confirmed",false)||!Clock.allowed(c)||"leave".equals(prefs(c).getString("pending","")))return;
  long next=Clock.pref(c).getLong("second",0);
  if(next>0&&next<=t)return;
  PendingIntent pi=PendingIntent.getForegroundService(c,88,new Intent(c,Ring.class).setAction("backup").putExtra("t",alarm),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  try{Clock.mgr(c).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,pi);}catch(SecurityException ignored){}
 }
}
