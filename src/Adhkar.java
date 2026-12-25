package app.injaz.musahar;
import android.app.AlertDialog;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

final class Adhkar {
 static final String[] names={"الصباح","المساء","النوم","الاستيقاظ"};
 final Wird w;
 final int group;
 final ArrayList<Entry> entries=new ArrayList<>();
 TextView status;
 final class Entry {
  int source,goal;String key,title,hint,body;boolean quran;
  ArrayList<String> parts=new ArrayList<>(),titles=new ArrayList<>();
  View card;TextView counter,undo;
  Entry(String[] f){
   key=w.countKey(Integer.parseInt(f[1]));source=Integer.parseInt(f[2]);goal=Integer.parseInt(f[3]);
   title=f[4];body=f[5];hint=f[6];quran=body.startsWith("@");
   if(source==92)goal=w.p.getInt("tahlil"+group,10);
   if(!quran)return;
   StringBuilder full=new StringBuilder();
   for(String range:body.substring(1).split(";")){
    String[] r=range.split(":");int sura=Integer.parseInt(r[0]),start=Integer.parseInt(r[1]),end=Integer.parseInt(r[2]);
    StringBuilder chunk=new StringBuilder();int from=start,last=start;
    for(int page=Wird.book.first[sura];page<=604&&(sura==114||page<=Wird.book.first[sura+1]);page++){
     for(Book.Verse v:Wird.book.pages.get(page)){
      if(v.s!=sura||v.a<start||(end!=0&&v.a>end))continue;
      if(chunk.length()>0&&chunk.length()+v.text.length()>520){
       part(sura,from,last,chunk);from=v.a;chunk.setLength(0);
      }
      String verse=v.text+" ﴿"+Reader.ar(v.a)+"﴾ ";
      chunk.append(verse);full.append(verse);last=v.a;
     }
    }
    part(sura,from,last,chunk);full.append("\n");
   }
   body=full.toString().trim();
  }
  void part(int s,int first,int last,StringBuilder chunk){
   titles.add("سورة "+Wird.book.names[s]+" • "+Reader.ar(first)+(first==last?"":"–"+Reader.ar(last)));parts.add(chunk.toString().trim());
  }
  int count(){return w.p.getInt(key,0);}
  void share(){
   if(!quran){Cards.branded(w,"أذكار "+names[group],body);return;}
   if(parts.size()==1){Cards.branded(w,titles.get(0),body);return;}
   new AlertDialog.Builder(w).setTitle("اختر المقطع للمشاركة").setItems(titles.toArray(new String[0]),(d,i)->Cards.branded(w,titles.get(i),parts.get(i))).show();
  }
  void refresh(){
   int n=count();counter.setEnabled(n<goal);undo.setEnabled(n>0);undo.setAlpha(n>0?1:.35f);
   counter.setText(n>=goal?"اكتمل ✓":goal==1?"قرأتُ الذِّكر":"العدّ   "+Reader.ar(n)+" من "+Reader.ar(goal));
   update();
  }
  void change(int delta){
   int n=count();if(delta>0&&n>=goal)return;
   w.p.edit().putInt(key,Math.max(0,n+delta)).apply();refresh();
  }
  void show(){
   LinearLayout box=new LinearLayout(w);card=box;box.setOrientation(1);box.setBackground(w.panel());box.setPadding(w.dp(7),w.dp(8),w.dp(7),w.dp(8));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(w.dp(3),w.dp(5),w.dp(3),w.dp(5));w.root.addView(box,lp);
   if(!title.isEmpty())w.text(box,title,17,w.gold);
   if(!hint.isEmpty())w.text(box,hint,14,w.muted);
   TextView content=w.text(box,body,quran?w.size:22,w.white);
   if(quran){content.setTypeface(w.font);content.setTextDirection(View.TEXT_DIRECTION_RTL);}
   content.setLineSpacing(w.dp(5),1f);
   if(source==110||source==4){
    content.setVisibility(View.GONE);
    TextView toggle=w.text(box,"عرض الآيات كاملة",16,w.mint);toggle.setMinHeight(w.dp(48));
    Shell.press(toggle,w.card,()->{boolean show=content.getVisibility()==View.GONE;content.setVisibility(show?View.VISIBLE:View.GONE);toggle.setText(show?"طيّ الآيات":"عرض الآيات كاملة");});
    box.removeView(toggle);box.addView(toggle,box.indexOfChild(content));
   }
   if(source==92){
    TextView opt=w.text(box,"اختيار عدد التهليل",15,w.mint);opt.setMinHeight(w.dp(48));
    int[] choices=group==0?new int[]{1,10,100}:new int[]{1,10};
    String[] labels=group==0?new String[]{"مرة واحدة","عشر مرات","مائة مرة"}:new String[]{"مرة واحدة","عشر مرات"};
    Shell.press(opt,w.card,()->new AlertDialog.Builder(w).setTitle("عدد التهليل").setItems(labels,(d,i)->{
     goal=choices[i];w.p.edit().putInt("tahlil"+group,goal).apply();refresh();
    }).show());
   }
   LinearLayout r=w.row(box);counter=w.btn(r,"",w.mint,()->change(1));
   Shell.tool(r,"share","مشاركة",w.mint,this::share);
   undo=Shell.tool(r,"undo","تراجع",w.mint,()->change(-1));refresh();
  }
 }
 Adhkar(Wird activity){
  w=activity;group=w.group;
  try(BufferedReader in=Book.read(w.getAssets().open("adhkar.tsv"))){
   String line;while((line=in.readLine())!=null){String[] f=line.split("\t",-1);if(Integer.parseInt(f[0])==group)entries.add(new Entry(f));}
  }catch(IOException e){w.note("تعذّر فتح الأذكار");}
 }
 void update(){
  int done=0;for(Entry e:entries)if(e.count()>=e.goal)done++;
  status.setText("أذكار "+names[group]+"   •   "+Reader.ar(done)+" من "+Reader.ar(entries.size()));
 }
 void resume(){
  for(Entry e:entries)if(e.count()<e.goal){w.scroll.smoothScrollTo(0,e.card.getTop());return;}
  w.scroll.smoothScrollTo(0,0);
 }
 void build(){
  status=(TextView)w.nav.getChildAt(1);status.setTextSize(16);status.setOnClickListener(v->resume());
  status.setTooltipText("انتقل لأول ذكر متبقٍ");
  boolean started=false;for(Entry e:entries)if(e.count()>0)started=true;
  if(started)w.btn(w.root,"متابعة من أول ذكر متبقٍ",w.card,this::resume);
  for(Entry e:entries)e.show();
 }
}
