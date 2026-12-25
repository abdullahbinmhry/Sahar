package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

final class AudioPanel {
 final Wird w;final int reader,surah;
 AlertDialog dialog;LinearLayout box;TextView status;ProgressBar progress;int revision=-1;
 AudioPanel(Wird w,int r){this.w=w;reader=r;surah=w.readerUI.verses.get(w.position()).s;}
 void show(){
  ScrollView scroll=new ScrollView(w);
  box=new LinearLayout(w);box.setOrientation(1);box.setLayoutDirection(1);box.setBackgroundColor(w.bg);int pad=w.dp(13);box.setPadding(pad,pad,pad,pad);
  scroll.addView(box);
  dialog=new AlertDialog.Builder(w).setView(scroll).setPositiveButton("إغلاق",null).create();
  dialog.setOnDismissListener(d->w.h.removeCallbacks(poll));dialog.show();poll.run();
 }
 final Runnable poll=new Runnable(){public void run(){
  if(!dialog.isShowing()||w.isDestroyed())return;
  if(revision!=AudioStore.revision)build();
  int r=AudioStore.active;
  if(r>=0&&progress!=null){
   progress.setProgress(AudioStore.percent);progress.setIndeterminate(AudioStore.percent==0);
   status.setText((AudioStore.cancel?"جارٍ الإيقاف":"جارٍ التنزيل")+" • "+AudioStore.names[r]+"\nسورة "+Wird.book.names[Math.max(1,AudioStore.chapter)]+"   "+Reader.ar(AudioStore.percent)+"٪");
  }
  w.h.postDelayed(this,600);
 }};
 void build(){
  revision=AudioStore.revision;box.removeAllViews();progress=null;
  int n=AudioStore.count(w,reader),total=AudioStore.total(reader);
  w.text(box,"تلاوات بدون إنترنت",21,w.gold);
  w.text(box,AudioStore.names[reader],19,w.white);
  w.text(box,Reader.ar(n)+" من "+Reader.ar(total)+" سورة   •   "+AudioStore.mb(AudioStore.bytes(w,reader)),15,w.mint);
  if(AudioStore.active>=0){
   status=w.text(box,"جارٍ التحضير",16,w.white);progress=new ProgressBar(w,null,android.R.attr.progressBarStyleHorizontal);box.addView(progress,-1,w.dp(20));
   w.btn(box,"إيقاف التنزيل",w.card,()->AudioStore.cancel=true);
  }else{
   if(!AudioStore.message.isEmpty())w.text(box,AudioStore.message,14,w.gold);
   if(!AudioStore.has(reader,surah))w.text(box,"هذه السورة غير متاحة لهذا القارئ",15,w.gold);
   else if(!AudioStore.file(w,reader,surah).isFile())w.btn(box,"تنزيل سورة "+Wird.book.names[surah],w.mint,()->start(surah));
   else w.text(box,"سورة "+Wird.book.names[surah]+" محفوظة ✓",16,w.mint);
   if(n<total){
    w.btn(box,"اختيار سورة للتنزيل",w.card,()->pick(false));
    w.btn(box,n==0?(total==114?"تنزيل المصحف كاملًا":"تنزيل كل السور المتاحة"):"تنزيل السور المتبقية",w.card,()->new AlertDialog.Builder(w).setTitle("تنزيل بصوت "+AudioStore.names[reader]).setMessage("سيتم تنزيل "+Reader.ar(total-n)+" سورة. قد يتجاوز الحجم ١ جيجابايت. يُفضّل استخدام واي فاي.\nالمتاح على الجهاز "+AudioStore.mb(w.getFilesDir().getUsableSpace())).setPositiveButton("تنزيل",(d,i)->start(0)).setNegativeButton("إلغاء",null).show());
   }
  }
  CheckBox offline=new CheckBox(w);offline.setText("التشغيل من التنزيلات فقط");offline.setTextColor(w.white);offline.setMinHeight(w.dp(48));offline.setChecked(w.p.getBoolean("audioLocal",false));offline.setOnCheckedChangeListener((v,on)->{
   w.p.edit().putBoolean("audioLocal",on).apply();
   Playback service=Playback.live;
   if(service!=null){service.localOnly=on;if(on&&!service.local)service.end();}
  });box.addView(offline);
  if(n>0)w.btn(box,"السور المحفوظة",w.card,()->pick(true));
  w.text(box,"السور المحفوظة تعمل من الجهاز دائمًا. فعّل هذا الخيار لمنع استخدام الإنترنت للتلاوة.",14,w.muted);
  if(n>0&&AudioStore.active<0)w.btn(box,"حذف تنزيلات هذا القارئ",w.card,()->remove(0));
 }
 void pick(boolean local){
  ArrayList<Integer> ids=new ArrayList<>();ArrayList<String> names=new ArrayList<>();
  for(int s=1;s<=114;s++)if(AudioStore.has(reader,s)&&AudioStore.file(w,reader,s).isFile()==local){
   ids.add(s);names.add(Reader.ar(s)+"   "+Wird.book.names[s]+(local?"  •  "+AudioStore.mb(AudioStore.file(w,reader,s).length()):""));
  }
  new AlertDialog.Builder(w).setTitle(local?"السور المحفوظة":"تنزيل سورة").setItems(names.toArray(new String[0]),(d,i)->{
   int s=ids.get(i);if(!local){start(s);return;}
   AlertDialog.Builder b=new AlertDialog.Builder(w).setTitle("سورة "+Wird.book.names[s]).setPositiveButton("استمع",(x,k)->{
    dialog.dismiss();w.listen.stop();w.listen.selected=reader;w.p.edit().putInt("reciter",reader).apply();w.open(Wird.book.first[s]);
    for(int j=0;j<w.readerUI.verses.size();j++)if(w.readerUI.verses.get(j).s==s){w.listen.play(j,true);break;}
   });
   if(AudioStore.active<0)b.setNegativeButton("حذف",(x,k)->remove(s));b.show();
  }).show();
 }
 void remove(int s){
  new AlertDialog.Builder(w).setMessage(s==0?"حذف كل السور المحفوظة بصوت "+AudioStore.names[reader]+"؟":"حذف سورة "+Wird.book.names[s]+" من الجهاز؟").setNegativeButton("إلغاء",null).setPositiveButton("حذف",(d,i)->{
   if(AudioStore.active>=0)return;
   if(w.listen.selected==reader)w.listen.stop();boolean ok=true;
   for(int k=1;k<=114;k++)if(s==0||k==s){File f=AudioStore.file(w,reader,k);if(f.exists()&&!f.delete())ok=false;}
   AudioStore.message=ok?"":"تعذّر حذف بعض الملفات";AudioStore.revision++;build();
  }).show();
 }
 void start(int s){
  if(AudioStore.active>=0)return;
  try{w.startForegroundService(new Intent(w,AudioStore.class).putExtra("reader",reader).putExtra("surah",s));}
  catch(RuntimeException e){w.note("تعذّر بدء التنزيل، أعد المحاولة");}
 }
}
