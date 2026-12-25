package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.widget.*;
final class Ruqyah {
 static final int[] chapters={1,112,113,114};
 static boolean contains(int s){return s==1||s>=112&&s<=114;}
 static int step(int s,int delta){if(s==1&&delta==1)return 112;if(s==112&&delta==-1)return 1;return s+delta;}
 static int saved(Context c,int reader){int n=0;for(int s:chapters)if(AudioStore.file(c,reader,s).length()>4096)n++;return n;}
 static final int[] marks={0,48372,105126,216593,303361,356005,414432,484362,507001,534366,568017,584726,590432,633599,679819,694443,719759};
 static final int[][] ranges={{1,1,7},{2,1,5},{2,255,257},{2,285,286},{7,117,122},{10,79,82},{20,65,70},{9,14,14},{10,57,57},{16,69,69},{17,82,82},{26,80,80},{41,44,44},{109,1,6},{112,1,4},{113,1,5},{114,1,6}};
 static final String[] titles={"تعويذ الصغار • البخاري ٣٣٧١","عيادة المريض • البخاري ٥٦٥٦","دعاء الشفاء • أبو داود ٣١٠٦","عند الألم • مسلم ٢٢٠٢","رقية المريض • البخاري ٥٧٤٣","رقية جبريل • مسلم ٢١٨٦"};
 static final String[] duas={
 "أعيذكما بكلمات الله التامة، من كل شيطان وهامّة، ومن كل عين لامّة.",
 "لا بأس، طَهورٌ إن شاء الله.",
 "أسأل الله العظيم ربّ العرش العظيم أن يشفيك. (سبع مرات)",
 "ضع يدك على موضع الألم وقل «بسم الله» ثلاث مرات، ثم قل سبع مرات «أعوذ بالله وقدرته من شرّ ما أجد وأحاذر».",
 "اللهم ربّ الناس، أذهب البأس، اشفِ أنت الشافي، لا شفاء إلا شفاؤك، شفاءً لا يغادر سقمًا.",
 "باسم الله أرقيك، من كل شيء يؤذيك، من شر كل نفس أو عين حاسد، الله يشفيك، باسم الله أرقيك."};
 static final String info="اختيارات من القرآن والسنّة، وللقارئ أن يقرأ ما تيسّر. ترتيب المقاطع للتيسير.\nالمراجع • فتاوى ابن باز ١٨٧٧١ و٦٨٦٥، وحصن المسلم ١٤٦–١٤٨ و٢٤٣.\nالنص العثماني © Tanzil Project • https://tanzil.net • CC BY 3.0\nالتلاوة • مشاري العفاسي من EveryAyah، والأدعية • حمد الدريهم من حصن المسلم. شرح صفة الرقية • نور على الدرب، الشيخ ابن باز.\nhttps://binbaz.org.sa/fatwas/18771";
 static int index(int ms){int i=0;while(i+1<marks.length&&marks[i+1]<=ms)i++;return i;}
 static String label(int n){
  if(n>=ranges.length)return titles[n-ranges.length];
  int[] r=ranges[n];return Wird.book.names[r[0]]+"  •  "+Reader.ar(r[1])+(r[1]==r[2]?"":"–"+Reader.ar(r[2]));
 }
 static String body(int n){
  if(n>=ranges.length)return duas[n-ranges.length];
  int[] r=ranges[n];StringBuilder b=new StringBuilder();
  for(int page=Wird.book.first[r[0]];page<=604;page++)for(Book.Verse v:Wird.book.pages.get(page)){
   if(v.s!=r[0]||v.a<r[1])continue;
   b.append(v.text).append(" ﴿").append(Reader.ar(v.a)).append("﴾ ");
   if(v.a==r[2])return b.toString();
  }throw new IllegalStateException();
 }
 static String document(){
  StringBuilder out=new StringBuilder("سَحَر • الرقية الشرعية\n\n");
  for(int i=0;i<ranges.length;i++)out.append(label(i)).append("\n").append(body(i)).append("\n\n");
  return out.append(info).toString();
 }
 static String raw(int n){return n<17?"ruqya":"supp"+n;}
 static void choose(Wird w,boolean audio){choose(w,audio,0);}
 static void choose(Wird w,boolean audio,int n){
  try{w.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(audio?"audio/mpeg":"text/plain").putExtra(Intent.EXTRA_TITLE,(n==0?"Sahar-Ruqyah":"Sahar-"+raw(n))+"."+(audio?"mp3":"txt")),n==0?(audio?725:726):800+n);}
  catch(Exception e){w.note("تعذّر فتح مدير الملفات");}
 }
 static void save(Wird w,android.net.Uri uri,boolean audio,int n){
  new Thread(()->{
   try{
    try(java.io.OutputStream out=w.getContentResolver().openOutputStream(uri,"wt")){
     if(audio)try(java.io.InputStream in=w.getResources().openRawResource(w.getResources().getIdentifier(raw(n),"raw",w.getPackageName()))){
      byte[] b=new byte[32768];int len;while((len=in.read(b))!=-1)out.write(b,0,len);
     }else out.write(document().getBytes("UTF-8"));
    }
    w.h.post(()->w.note("تم حفظ الملف"));
   }catch(Exception e){w.h.post(()->w.note("تعذّر الحفظ، راجع المساحة المتاحة"));}
  }).start();
 }
 static String track(int i){return i==21?"شرح ابن باز • رقية المريض ورقية جبريل":label(i);}
 static void play(Wird w,int n){
  if(Ring.active){w.note("أوقف المنبّه أولًا");return;}
  try{w.startForegroundService(new Intent(w,Playback.class).setAction("open").putExtra("ruqyah",true).putExtra("full",true).putExtra("reader",0).putExtra("clip",n).putExtra("mark",n<17?marks[n]:0));}
  catch(Exception ex){w.note("تعذّر تشغيل الرقية");}
 }
 static void show(Wird w){
  w.text(w.root,"٦٠ آية  •  ٦ أدعية مأثورة",20,w.mint);
  w.text(w.root,"التلاوة مستقلة عن الأدعية والشرح",15,w.muted);
  TextView now=w.text(w.root,"",16,w.gold);
  TextView start=w.btn(w.root,"تشغيل الرقية",w.mint,()->{
   Playback p=Playback.live;if(p==null||!p.full||p.clip>=17)play(w,0);else if(p.wants)p.pause(false);else p.resume();
  });
  TextView control=w.btn(w.root,"إيقاف الدعاء",w.card,()->{Playback p=Playback.live;if(p!=null&&p.full&&p.clip>=17)p.end();});
  LinearLayout row=w.row(w.root);
  w.btn(row,"حفظ صوت الآيات",w.card,()->choose(w,true));w.btn(row,"حفظ نص الآيات",w.card,()->choose(w,false));
  String[] options=new String[marks.length];for(int i=0;i<options.length;i++)options[i]=track(i);
  w.btn(w.root,"الاستماع من مقطع محدد",w.card,()->new AlertDialog.Builder(w).setTitle("ابدأ من").setItems(options,(d,i)->play(w,i)).show());
  w.btn(w.root,"المصادر وطريقة القراءة",w.card,()->new AlertDialog.Builder(w).setTitle("الرقية الشرعية").setMessage(info).setPositiveButton("إغلاق",null).show());
  LinearLayout nav=w.row(w.root);LinearLayout section=new LinearLayout(w);section.setOrientation(1);w.root.addView(section,-1,-2);
  class Panel{
   void open(int group){
    section.removeAllViews();nav.removeAllViews();
    String[] names={"الآيات","الأدعية","قرّاء آخرون"};
    for(int j=0;j<3;j++){final int k=j;w.btn(nav,names[j],group==j?w.mint:w.card,()->open(k));}
    if(group==2){more(w,section);return;}
    for(int i=group==0?0:ranges.length;i<(group==0?ranges.length:ranges.length+duas.length);i++){
     final int n=i;
     if(i<21){
      w.btn(section,"▶  "+label(i),w.card,()->play(w,n));
      if(i>=17)w.btn(section,"حفظ الدعاء صوتيًا",w.card,()->choose(w,true,n));
     }
     else {
      if(i==21){
       w.text(section,"الدعاءان التاليان ضمن شرح الشيخ ابن باز لصفة الرقية، مع اختلاف يسير في اللفظ.",16,w.muted);
       w.btn(section,"▶  الاستماع للشرح والدعاءين",w.card,()->play(w,21));w.btn(section,"حفظ الشرح صوتيًا",w.card,()->choose(w,true,21));
      }
      w.text(section,label(i),16,w.gold);
     }
     TextView t=w.text(section,body(i),group==0?w.size:21,w.white);
     if(group==0)t.setTypeface(w.font);t.setLineSpacing(w.dp(7),1f);t.setTextIsSelectable(true);t.setTextDirection(android.view.View.TEXT_DIRECTION_RTL);
    }
   }
  }
  new Panel().open(0);
  new Runnable(){public void run(){
   if(w.tab!=12||w.isDestroyed()||start.getParent()!=w.root)return;
   Playback p=Playback.live;boolean active=p!=null&&p.full&&p.clip<17;
   boolean other=p!=null&&p.full&&p.clip>=17;
   control.setVisibility(other?0:8);
   if(other)control.setText(p.clip==21?"إيقاف الشرح":"إيقاف الدعاء");
   start.setText(!active?"تشغيل الرقية":p.wants?"إيقاف مؤقت":"متابعة الرقية");
   now.setText(other?track(p.clip):active&&p.ready?track(index(p.player.getCurrentPosition())):"تلاوة مشاري العفاسي  •  ١٢ د و٤٢ ث");
   w.h.postDelayed(this,600);
  }}.run();
 }
 static void more(Wird w,LinearLayout section){
  int reader=w.p.getInt("ruqyahReader",w.listen.selected);
  w.text(section,"رقية بالقرآن الكريم",20,w.mint);
  w.text(section,"الفاتحة  •  الإخلاص  •  الفلق  •  الناس",18,w.white);
  w.btn(section,"القارئ • "+AudioStore.names[reader],w.card,()->new AlertDialog.Builder(w).setTitle("صوت الرقية").setSingleChoiceItems(AudioStore.names,reader,(d,i)->{
   d.dismiss();w.p.edit().putInt("ruqyahReader",i).apply();w.render();
  }).show());
  TextView now=w.text(section,"",16,w.gold);
  TextView play=w.btn(section,"استمع للرقية",w.mint,()->{
   Playback service=Playback.live;
   if(service!=null&&service.ruqyah&&!service.full&&service.reader==reader){if(service.wants)service.pause(false);else service.resume();return;}
   boolean complete=saved(w,reader)==4;
   if(!complete&&w.p.getBoolean("audioLocal",false)){w.note("نزّل الرقية أولًا، وضع التنزيلات فقط مفعّل");return;}
   w.startForegroundService(new Intent(w,Playback.class).setAction("open").putExtra("ruqyah",true).putExtra("reader",reader).putExtra("surah",1).putExtra("local",complete));
  });
  TextView download=w.btn(section,"تنزيل الرقية",w.card,()->{
   if(AudioStore.active==reader&&AudioStore.ruqyah){AudioStore.cancel=true;return;}
   if(AudioStore.active>=0||saved(w,reader)==4)return;
   try{w.startForegroundService(new Intent(w,AudioStore.class).putExtra("reader",reader).putExtra("surah",0).putExtra("ruqyah",true));}catch(RuntimeException e){w.note("تعذّر بدء التنزيل");}
  });
  TextView state=w.text(section,"",15,w.muted);
  w.text(section,"تُحفظ السور الأربع على جهازك وتعمل دون إنترنت. إذا سبق تنزيلها بصوت القارئ نفسه فلن تتكرر الملفات.",15,w.muted);
  new Runnable(){public void run(){
   if(play.getParent()==null||section.getChildCount()==0||section.getParent()!=w.root||w.tab!=12||w.isDestroyed()||play.getParent()!=section||section.indexOfChild(play)<0)return;
   Playback service=Playback.live;boolean active=service!=null&&service.ruqyah&&!service.full&&service.reader==reader;
   now.setText(active?"سورة "+Wird.book.names[service.sura]:"");
   play.setText(!active?"استمع للرقية":service.wants?"إيقاف مؤقت":"متابعة الرقية");
   int n=saved(w,reader);
   boolean busy=AudioStore.active>=0,own=AudioStore.active==reader&&AudioStore.ruqyah;
   download.setEnabled(own||!busy&&n<4);
   download.setText(own?"إيقاف التنزيل":n==4?"محفوظة على الجهاز ✓":busy?"تنزيل آخر جارٍ":n==0?"تنزيل الرقية":"إكمال التنزيل");
   state.setText("المحفوظ • "+Reader.ar(n)+" من ٤"+(own?"   |   "+AudioStore.percent+"٪":n<4&&AudioStore.ruqyah&&!busy?"\n"+AudioStore.message:""));
   w.h.postDelayed(this,650);
  }}.run();
 }
}
