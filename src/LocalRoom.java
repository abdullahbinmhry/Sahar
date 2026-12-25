package app.injaz.musahar;
import java.net.*;
import java.io.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import org.json.*;
import java.security.SecureRandom;

final class LocalRoom {
 static final int PORT=37941;
 static final SecureRandom RNG=new SecureRandom();
 static byte[] decode(String code)throws Exception{
  byte[] buf=Base64.getUrlDecoder().decode(code);
  if(buf.length!=20||!InetAddress.getByAddress(Arrays.copyOf(buf,4)).isSiteLocalAddress())throw new IOException("invalid_code");
  return buf;
 }
 static String invite(InetAddress addr)throws Exception{
  if(!(addr instanceof Inet4Address)||!addr.isSiteLocalAddress())throw new IOException("wifi");
  byte[] buf=new byte[20];RNG.nextBytes(buf);System.arraycopy(addr.getAddress(),0,buf,0,4);
  return Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
 }
 static Cipher cipher(byte[] code,byte[] iv,int mode)throws Exception{
  Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
  c.init(mode,new SecretKeySpec(code,4,16,"AES"),new GCMParameterSpec(128,iv));return c;
 }
 static void write(Socket socket,byte[] code,JSONObject value)throws Exception{
  byte[] iv=new byte[12];RNG.nextBytes(iv);
  byte[] payload=cipher(code,iv,Cipher.ENCRYPT_MODE).doFinal(value.toString().getBytes("UTF-8"));
  DataOutputStream out=new DataOutputStream(socket.getOutputStream());
  out.write(iv);out.writeInt(payload.length);out.write(payload);out.flush();
 }
 static JSONObject read(Socket socket,byte[] code)throws Exception{
  DataInputStream in=new DataInputStream(socket.getInputStream());byte[] iv=new byte[12];in.readFully(iv);
  int n=in.readInt();if(n<16||n>16000)throw new IOException();
  byte[] buf=new byte[n];in.readFully(buf);
  return new JSONObject(new String(cipher(code,iv,Cipher.DECRYPT_MODE).doFinal(buf),"UTF-8"));
 }
 static JSONObject remote(String code,JSONObject payload)throws Exception{
  byte[] buf=decode(code);
  return transport(buf,payload,InetAddress.getByAddress(Arrays.copyOf(buf,4)));
 }
 static JSONObject transport(byte[] buf,JSONObject payload,InetAddress address)throws Exception{
  try(Socket s=new Socket()){
   s.connect(new InetSocketAddress(address,PORT),3000);s.setSoTimeout(4500);
   String nonce=UUID.randomUUID().toString();
   write(s,buf,payload.put("nonce",nonce).put("sent",System.currentTimeMillis()));
   JSONObject response=read(s,buf);
   if(!nonce.equals(response.optString("nonce")))throw new IOException();
   if(response.has("error"))throw new IOException(response.optString("error"));
   return response;
  }
 }
 final String code;final byte[] secret;final JSONObject data;
 final LinkedHashMap<String,Long> used=new LinkedHashMap<>();
 LocalRoom(String invite,JSONObject table)throws Exception{code=invite;secret=decode(code);data=table;}
 static LocalRoom create(InetAddress ip,int seats)throws Exception{
  return new LocalRoom(invite(ip),new JSONObject().put("seats",seats).put("expires",System.currentTimeMillis()+108000000L).put("people",new JSONObject()));
 }
 void serve(Socket s)throws Exception{
  s.setSoTimeout(3000);
  JSONObject q=read(s,secret);String nonce=q.getString("nonce");
  if(Math.abs(q.getLong("sent")-System.currentTimeMillis())>120000||used.containsKey(nonce))return;
  used.put(nonce,System.currentTimeMillis());if(used.size()>1024)used.remove(used.keySet().iterator().next());
  JSONObject out;
  try{out=process(q);}catch(Exception e){out=new JSONObject().put("error",String.valueOf(e.getMessage()));}
  write(s,secret,out.put("nonce",nonce));
 }
 synchronized JSONObject process(JSONObject q)throws Exception{
  long now=System.currentTimeMillis(),wake=q.optLong("wake"),expires=data.getLong("expires");
  String op=q.getString("op"),token=UUID.fromString(q.getString("device")).toString();
  JSONObject all=data.getJSONObject("people"),me=all.optJSONObject(token);
  if(now>=expires)throw new IOException("invalid_code");
  int seats=data.getInt("seats");
  if(op.equals("join")&&me==null){
   String name=q.optString("nickname_in").trim();
   if(all.length()>=seats)throw new IOException("room_full");
   if(name.length()<1||name.length()>24||name.matches(".*[\\p{Cntrl}].*")||wake<now-60000||wake>expires)throw new IOException("invalid_input");
   for(Iterator<String> it=all.keys();it.hasNext();)if(name.equals(all.getJSONObject(it.next()).optString("name")))throw new IOException("name_used");
   me=new JSONObject().put("name",name).put("alarm",wake).put("id",UUID.randomUUID().toString());all.put(token,me);
  }
  if(me==null)throw new IOException("not_member");
  if(op.equals("leave")){all.remove(token);return new JSONObject().put("left",true);}
  if(op.equals("confirm")&&!me.has("awake")){me.put("awake",now);me.remove("helped");me.remove("helper");}
  if(op.equals("reschedule")&&me.getLong("alarm")!=wake){
   if(wake<now-3600000||wake>expires)throw new IOException("invalid_input");
   me.put("alarm",wake);me.remove("awake");me.remove("helped");me.remove("helper");
  }
  List<JSONObject> members=new ArrayList<>();
  JSONObject other=null;
  for(Iterator<String> it=all.keys();it.hasNext();){
   JSONObject m=all.getJSONObject(it.next());members.add(m);
   if(m.getString("id").equals(q.optString("peer")))other=m;
  }
  if(op.equals("nudge")){
   if(other==null||other==me||!me.has("awake")||other.has("awake")||now-other.getLong("alarm")<300000||now-other.getLong("alarm")>=3600000)throw new IOException("not_due");
   if(now-other.optLong("helped")<180000)throw new IOException("already_sent");
   other.put("helped",now).put("helper",me.getString("id"));
  }
  Collections.sort(members,(a,b)->Long.compare(a.optLong("awake",Long.MAX_VALUE),b.optLong("awake",Long.MAX_VALUE)));
  return new JSONObject(new JSONObject().put("members",new JSONArray(members)).put("seats",seats).put("self",me.getString("id")).put("expires",expires).put("room",code).put("now",now).toString());
 }
}
