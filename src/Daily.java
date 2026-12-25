package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.time.*;
import java.util.*;
import org.json.*;
class Daily {
 static final LocalDate START=LocalDate.of(2026,12,24);
 static int slot(LocalDate d){return (int)Math.floorMod(d.toEpochDay()-START.toEpochDay(),1000L);}
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("daily16",0);}
 static class Entry {
  int surah,ayah;
  void openReflection(Wird w){
   Finder.Index ix=Finder.data(w);
   new Finder(w).jump(ix.all.get(ix.all.indexOf(ix.surahs.get(surah-1))+ayah-1));
  }
  String title,body,ref,kind; Book.Verse verse;int page;final ArrayList<Book.Verse> verses=new ArrayList<>();
  Entry(String line,Book book){
   String[] a=line.split("\t",-1);kind=a[0];body=a[3];ref="صياغة من سَحَر";
   switch(kind){
    case "F":
     surah=Integer.parseInt(a[1]);ayah=Integer.parseInt(a[2]);
     title="تأمّل في سورة "+book.names[surah]+"  •  "+Reader.ar(ayah);
     ref="تأمّل من سَحَر";break;
    case "Q":
     int s=Integer.parseInt(a[1]);String[] range=a[2].split("-");
     int from=Integer.parseInt(range[0]),to=Integer.parseInt(range[range.length-1]);
     title="سورة "+book.names[s]+"  •  "+Reader.ar(from)+(to==from?"":" – "+Reader.ar(to));
     StringBuilder b=new StringBuilder();
     for(int i=book.first[s];i<=604;i++){
      boolean last=false;
      for(Book.Verse v:book.pages.get(i)){
       if(v.s!=s||v.a<from||v.a>to)continue;
       verses.add(v);if(verse==null){verse=v;page=i;}
       if(b.length()>0)b.append("  ");
       b.append(v.text);if(from!=to)b.append(" ﴿").append(Reader.ar(v.a)).append("﴾");
       if(v.a==to){last=true;break;}
      }
      if(last)break;
     }
     body=b.toString();ref="القرآن الكريم • "+title;break;
    case "H":title="قال رسول الله ﷺ";ref="صحيح البخاري • حديث "+Reader.ar(Integer.parseInt(a[1]));break;
    case "A":title="من كلام "+a[2]+" رضي الله عنه";ref="أثر صحابي  •  صحيح البخاري، رقم "+Reader.ar(Integer.parseInt(a[1]));break;
    case "C":title="نُقل عن "+a[2]+(a[2].startsWith("عائشة")?" رضي الله عنها":" رضي الله عنه");ref=a[1];break;
    case "T":title="نُقل عن "+a[2];ref=a[1];break;
    case "S":title=(a[2].startsWith("عبد")?"نُقل عن ":"من كلام ")+a[2];ref=a[1];break;
    case "W":title="حكمة اليوم";break;
    case "R":title="رسالة طمأنينة";break;
    case "D":title="دعاء اليوم";ref="دعاء عام من صياغة سَحَر، لا يُنسب إلى النبي ﷺ.";break;
    default:throw new IllegalArgumentException();
   }
   if(body.trim().isEmpty())throw new IllegalArgumentException();
  }
 }
 static volatile String[] lines;
 static synchronized String[] load(Context c){
  if(lines==null){
   try(BufferedReader in=Book.read(c.getAssets().open("daily.tsv"))){
    String[] all=new String[1000];for(int i=0;i<1000;i++)if((all[i]=in.readLine())==null)throw new IOException();
    if(in.readLine()!=null)throw new IOException();lines=all;
   }catch(Exception ex){throw new IllegalStateException(ex);}
  }return lines;
 }
 static Entry get(Context c,Book book,LocalDate date){
  int slot=slot(date);SharedPreferences p=prefs(c);String[] all=load(c);
  int id=p.getInt("id"+slot,slot);if(id<0||id>=1000)id=slot;
  Entry e=new Entry(all[id],book);
  String extra=p.getString("new"+slot,"");
  if(!extra.isEmpty()&&e.kind.equals("W"))e.body=extra;
  return e;
 }
 static void install(Context c,JSONArray rows,LocalDate date)throws Exception{
  if(rows.length()!=1000)throw new IOException();
  boolean[] used=new boolean[1000];SharedPreferences.Editor edit=prefs(c).edit();
  String[] all=load(c);
  for(int i=0;i<1000;i++){
   JSONObject row=rows.getJSONObject(i);int id=row.getInt("message_id");
   if(row.getInt("slot")!=i||id<0||id>=1000||used[id])throw new IOException();
   used[id]=true;
   String custom=row.isNull("reflection")?"":row.getString("reflection").trim();
   if(!custom.isEmpty()&&(!all[id].startsWith("W\t")||custom.length()>330||custom.length()<12||custom.contains("http")||custom.contains("ﷺ")||custom.contains("قال رسول")))throw new IOException();
   edit.putInt("id"+i,id);
   if(custom.isEmpty())edit.remove("new"+i);else edit.putString("new"+i,custom);
  }
  edit.putString("fetched",date.toString()).apply();
 }
 static volatile Thread worker;static boolean busy;static long next;
 static volatile int revision;
 static synchronized void reconnect(Context c){
  if(next!=Long.MAX_VALUE){next=0;sync(c);}
 }
 static synchronized void sync(Context ctx){
  if(busy||SystemClock.elapsedRealtime()<next)return;
  Context c=ctx.getApplicationContext();busy=true;
  worker=new Thread(()->{
   boolean ok=false;
   try{ok=Catalog.fetch(c);}
   finally{synchronized(Daily.class){busy=false;next=SystemClock.elapsedRealtime()+(ok?3600000L:60000L);}}
  },"Sahar-daily");worker.start();
 }
 static String at(int minute){return LocalTime.of(minute/60,minute%60).format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a",new Locale("ar","YE")));}
 static List<String> suggestions(Season s){
  ArrayList<String> out=new ArrayList<>();
  if(s.local.getDayOfWeek()==DayOfWeek.FRIDAY){
   String[] friday={"W\t\t\tفي يوم الجمعة، أكثر من الصلاة والسلام على النبي ﷺ.","W\t\t\tبعد صلاة الجمعة، سل عن صديق غاب عنك واطمئن عليه.","Q\t33\t56\t",
    "W\t\t\tفي زحمة الجمعة، اجعل لك وقتًا هادئًا للدعاء، واذكر فيه من تحب.",
    "W\t\t\tجمعتك فرصة لصلة الرحم. ابدأ باتصالٍ بمن طال غياب صوته عنك.",
    "W\t\t\tمن أجمل ما تهديه اليوم لمن حولك أن تُنصت لهم. ضع هاتفك جانبًا في مجلس الجمعة."};
   Collections.addAll(out,friday);Collections.rotate(out,-Math.floorMod(s.local.toEpochDay()/7,friday.length));
  }
  int base=out.size();
  if(s.eid())Collections.addAll(out,"W\t\t\tالعيد فرحة تتّسع بالمشاركة. اسأل عمّن يمرّ عليه العيد بعيدًا عن أهله.","W\t\t\tفي هذا العيد، بادر بالسلام على من طال بينكما العتاب.","D\t\t\tاللهم تقبّل منا واجمع أهلنا وأحبابنا على خير.");
  else if(s.month==7||s.month==1||s.month==11||s.month==12){
   String m=Season.months[s.month];
   Collections.addAll(out,"W\t\t\t"+m+" من الأشهر الحُرم. هل بقي لأحدٍ عندك حقّ؟ ابدأ اليوم بردّه إليه.",
    "W\t\t\tفي "+m+"، اجعل مراقبة اللسان عملًا يوميًا. اترك الغيبة واذكر الغائب بخير.",
    "Q\t4\t110\t","Q\t41\t34\t","Q\t24\t22\t","Q\t3\t134\t","Q\t42\t43\t","Q\t5\t8\t",
    "W\t\t\tفي هذا الشهر الحرام، راجع خلافًا قديمًا بهدوء. إن أخطأت فبادر باعتذار صادق.",
    "D\t\t\tاللهم أعنّي على العدل في الرضا والغضب، واحفظني من أن أظلم أو أُظلم.");
   if(s.month==12&&s.day<10)Collections.addAll(out,"Q\t14\t7\t","W\t\t\tفي عشر ذي الحجة، اختر عملًا يسيرًا من الخير وداوم عليه.");
  }else if(s.month==9){
   Collections.addAll(out,"Q\t2\t153\t","Q\t2\t152\t","Q\t2\t186\t","W\t\t\tادعُ إلى إفطارك من يقضي رمضان بعيدًا عن أهله.","W\t\t\tفي رمضان، اختر وقتًا ثابتًا لمصحفك ولو لصفحة واحدة.","W\t\t\tعند تجهيز الإفطار، تذكّر جارًا قد يفرحه طبق من مائدتك.");
   if(s.day>=21)out.add("W\t\t\tفي العشر الأواخر، خصّص من ليلك وقتًا للدعاء وطلب العفو.");
  }else if(s.month==8)Collections.addAll(out,"W\t\t\tفي شعبان، هيّئ وقتًا للقرآن تستطيع المحافظة عليه حين يأتي رمضان.","Q\t3\t8\t","W\t\t\tقبل رمضان، اسأل أهل بيتك كيف تتقاسمون المسؤوليات ليتّسع وقت الجميع للعبادة.");
  if(out.size()>base)Collections.rotate(out.subList(base,out.size()),-(s.day-1));
  return out;
 }
 static String topic(Season s){
  String m=s.eid()?Season.greeting[s.kind]:Season.months[s.month];
  return (s.local.getDayOfWeek()==DayOfWeek.FRIDAY?"الجمعة  •  ":"")+m;
 }
 static Entry selected(Context c,Book book,LocalDate date){
  SharedPreferences p=prefs(c);
  if(date.toString().equals(p.getString("choiceDay",""))){
   try{String line=p.getString("choice","");if(!line.startsWith("Q")||Messages.library(c).get(4).contains(line))return new Entry(line,book);}catch(RuntimeException ignored){}
  }
  Season s=OnlineDate.forDay(c,date,Clock.pref(c).getInt("hijriOffset",0));
  return new Entry(Messages.today(c,s),book);
 }
 static void pick(Context c,LocalDate date,String line){
  prefs(c).edit().putString("choiceDay",date.toString()).putString("choice",line).apply();
 }
 static void change(Wird w,Entry current,Season s){
  new Messages(w,s).show();
 }
 static void show(Wird w){
  Season s=Season.today(w);Entry e=selected(w,w.book,s.local);
  w.text(w.root,topic(s),16,w.gold);

  w.text(w.root,e.title,18,w.mint);
  TextView t=w.text(w.root,e.body,e.verse!=null?25:22,w.white);
  t.setBackground(w.panel());t.setPadding(w.dp(17),w.dp(20),w.dp(17),w.dp(20));
  if(e.verse!=null){t.setTypeface(w.font);t.setLineSpacing(0,.9f);}
  else t.setLineSpacing(w.dp(5),1);
  if("ACTSHF".contains(e.kind))w.text(w.root,e.ref,14,w.muted);
  w.btn(w.root,"تغيير الرسالة",w.card,()->change(w,e,s));
  w.btn(w.root,"مشاركة كصورة",w.mint,()->Cards.branded(w,e.title,e.body));
  LinearLayout row=w.row(w.root);
  if(e.verse!=null){
   w.btn(row,"التفسير الميسّر",w.card,()->{
    if(e.verses.size()==1)w.listen.explain(e.verse);
    else{ArrayList<Book.Verse> verses=e.verses;ArrayList<String> labels=new ArrayList<>();
     for(Book.Verse v:verses)labels.add("الآية "+Reader.ar(v.a));
     new AlertDialog.Builder(w).setTitle("اختر آية للتفسير").setItems(labels.toArray(new String[0]),(d,i)->w.listen.explain(verses.get(i))).show();}
   });
   w.btn(row,"في المصحف",w.card,()->{w.page=e.page;w.p.edit().putInt("page",e.page).putInt("verse",w.book.pages.get(e.page).indexOf(e.verse)).apply();w.go(1);});
  }else if(e.kind.equals("F"))w.btn(row,"اقرأ الآية في المصحف",w.card,()->e.openReflection(w));
  else if(!"ACTSH".contains(e.kind))w.btn(row,"عن الرسالة",w.card,()->new AlertDialog.Builder(w).setTitle(e.title).setMessage(e.ref).setPositiveButton("إغلاق",null).show());
  int m=prefs(w).getInt("minute",-1);
  boolean enabled=m>=0&&DailyAlarm.allowed(w);
  w.btn(w.root,m<0?"حدّد وقت إشعار يومي":!enabled?"السماح بالإشعارات":"تغيير التذكير  •  "+at(m),w.card,()->DailyAlarm.choose(w));
  if(m>=0)w.btn(w.root,"إيقاف التذكير",w.card,()->{DailyAlarm.cancel(w);w.render();});
  w.text(w.root,Catalog.cache(w).getLong("time",0)>0?"آخر مزامنة  •  "+java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").format(Instant.ofEpochMilli(Catalog.cache(w).getLong("time",0)).atZone(ZoneId.systemDefault())):"الرسائل متاحة دون إنترنت",13,w.muted);
 }
}
