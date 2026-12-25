package app.injaz.musahar;
import android.app.*;
import android.media.*;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;
class Listen {
 final Wird w;
 final String[] titles=AudioStore.names;
 int selected,current=-1,lastS,lastA; boolean loading,follow=true,wasPlaying;
 Listen(Wird w){this.w=w;selected=w.p.getInt("reciter",0);}
 boolean running(){return Playback.live!=null&&!Playback.live.ruqyah&&Playback.live.wants;}
 void choose(){
  String[] labels=titles.clone();labels[6]+=" • مرتّل";labels[14]+=" • ٩١ سورة";labels[15]+=" • المعلّم";
  new AlertDialog.Builder(w).setTitle("اختر القارئ").setSingleChoiceItems(labels,selected,(d,n)->{
   Playback service=Playback.live;boolean resume=running();
   int s=service==null?0:service.sura,a=service==null?0:service.ayah;
   if(!resume&&service!=null)stop();
   selected=n;w.p.edit().putInt("reciter",n).apply();update();d.dismiss();
   if(resume)launch(s,a,false);
  }).show();
 }
 void update(){if(w.readerUI!=null)w.readerUI.update();}
 void detachPage(){current=-1;lastS=lastA=0;follow=true;}
 void detach(){w.h.removeCallbacks(sync);}
 void attach(){detach();sync.run();}
 void stop(){
  if(Playback.live!=null)Playback.live.end();
  if(w.readerUI!=null)w.readerUI.focus(current,false);
  current=-1;loading=false;lastS=lastA=0;update();
 }
 void toggle(){
  Playback service=Playback.live;
  if(service==null||service.ruqyah){play(w.position());return;}
  if(service.wants)service.pause(false);else{follow=true;service.resume();}
  update();
 }
 Book.Verse verse(int i){return w.readerUI.verses.get(i);}
 void play(int n){play(n,false);}
 void play(int n,boolean local){
  if(w.readerUI==null||n<0||n>=w.readerUI.verses.size())return;
  Book.Verse v=verse(n);launch(v.s,v.a,local);
 }
 void launch(int s,int a,boolean local){
  if(Ring.active)return;
  boolean offline=local||w.p.getBoolean("audioLocal",false);
  if(!AudioStore.has(selected,s)||offline&&!AudioStore.file(w,selected,s).isFile()){
   stop();w.note(!AudioStore.has(selected,s)?"السورة غير متاحة لهذا القارئ. اختر سورة أخرى":"السورة غير محفوظة. افتح التنزيلات لاختيار سورة أو تغيير وضع الاستماع");return;
  }
  follow=true;lastS=lastA=0;
  try{w.startForegroundService(new android.content.Intent(w,Playback.class).setAction("open").putExtra("reader",selected).putExtra("surah",s).putExtra("verse",a).putExtra("local",offline));}
  catch(RuntimeException ex){w.note("تعذّر بدء التلاوة");}
 }
 void followVerse(int s,int a){
  if(s==lastS&&a==lastA)return;
  lastS=s;lastA=a;
  for(int page=Wird.book.first[s];page<=604;page++){
   List<Book.Verse> verses=Wird.book.pages.get(page);
   Book.Verse last=verses.get(verses.size()-1);
   if(last.s==s&&last.a<a)continue;
   for(int i=0;i<verses.size();i++)if(verses.get(i).s==s&&verses.get(i).a==a){
    if(w.page!=page){
     w.page=page;current=-1;w.p.edit().putInt("page",page).putInt("verse",i).apply();w.render(true);
    }
    w.readerUI.focus(current,false);current=i;w.readerUI.focus(i,true);return;
   }
   return;
  }
 }
 final Runnable sync=new Runnable(){public void run(){
  if(w.isDestroyed()||w.isFinishing())return;
  Playback service=Playback.live;
  if(w.readerUI!=null){
   boolean buffering=service!=null&&!service.ruqyah&&!service.ready&&service.wants;
   if(service!=null&&!service.ruqyah&&service.sura>0){
    if(selected!=service.reader){selected=service.reader;update();}
    if(follow)followVerse(service.sura,service.ayah);
   }else if(current>=0){w.readerUI.focus(current,false);current=-1;lastS=lastA=0;}
   if(wasPlaying!=running()||loading!=buffering){wasPlaying=running();loading=buffering;update();}
  }
  w.h.postDelayed(this,service==null?350:200);
 }};
 void explain(Book.Verse v){
  String key="tafsir-"+v.s+"-"+v.a;
  File f=new File(w.getCacheDir(),key);
  AlertDialog dialog=new AlertDialog.Builder(w).setTitle("التفسير الميسّر • "+w.book.names[v.s]+" "+v.a).setMessage("جارٍ فتح التفسير…").setNeutralButton("مشاركة التفسير",null).setPositiveButton("إغلاق",null).show();
  android.widget.Button share=dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
  share.setEnabled(false);
  new Thread(()->{
   String result;boolean success=false;
   try{
    if(f.exists())result=new String(java.nio.file.Files.readAllBytes(f.toPath()),"UTF-8");
    else{
     HttpURLConnection c=(HttpURLConnection)new URL(Reading.tafsir(v.s,v.a)).openConnection();
     c.setConnectTimeout(9000);c.setReadTimeout(12000);
     StringBuilder b=new StringBuilder();
     try(BufferedReader in=Book.read(c.getInputStream())){String s;while((s=in.readLine())!=null){b.append(s);if(b.length()>100000)throw new IOException();}}finally{c.disconnect();}
     JSONObject d=new JSONObject(b.toString()).getJSONObject("data");
     if(d.getJSONObject("surah").getInt("number")!=v.s||d.getInt("numberInSurah")!=v.a||!"ar.muyassar".equals(d.getJSONObject("edition").getString("identifier")))throw new IOException();
     result=d.getString("text");if(result.trim().isEmpty())throw new IOException();
     try{java.nio.file.Files.write(f.toPath(),result.getBytes("UTF-8"));}catch(IOException ignored){}
    }
    success=!result.trim().isEmpty();
   }catch(Exception e){result="تعذّر تحميل التفسير، تحقّق من اتصالك وحاول مرة أخرى.";}
   String msg=result;boolean ok=success;
   w.runOnUiThread(()->{
    if(w.isDestroyed()||!dialog.isShowing())return;
    dialog.setMessage(msg);
    if(ok){
     share.setEnabled(true);
     share.setOnClickListener(x->Cards.branded(w,"تفسير سورة "+w.book.names[v.s]+"  •  الآية "+Reader.ar(v.a),msg));
    }
   });
  }).start();
 }
}
