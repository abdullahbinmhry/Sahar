package app.injaz.musahar;
import android.app.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import android.graphics.*;
import java.util.*;
import java.io.*;
final class Finder {
 static final class Item {
  Book.Verse v;int page,pos,juz,quarter;String plain,key,uthmani;boolean makki;
  Item(Book.Verse v,int page,int pos,String line){
   this.v=v;this.page=page;this.pos=pos;
   String[] x=line.split("\t",4);juz=Integer.parseInt(x[0]);quarter=Integer.parseInt(x[1]);makki=x[2].equals("1");
   plain=x[3];key=words(plain);
   String text=v.text;if(v.a==1&&v.s!=1&&v.s!=9){String b=Wird.book.pages.get(1).get(0).text;if(text.startsWith(b+" "))text=text.substring(b.length()+1);}
   uthmani=words(text);
  }
 }
 static String words(String t){return normalize(t,true);}
 static String fold(String t){return normalize(t,false);}
 static String normalize(String t,boolean space){
  StringBuilder b=new StringBuilder();
  for(int i=0;i<t.length();i++){
   char c=t.charAt(i);
   if("أإآٱ".indexOf(c)>=0)c='ا';else if(c=='ى'||c=='ئ')c='ي';else if(c=='ؤ')c='و';else if(c=='ة')c='ه';
   if(space&&Character.isWhitespace(c)&&b.length()>0&&b.charAt(b.length()-1)!=' ')b.append(' ');
   else if(Character.isDigit(c))b.append(Character.digit(c,10));
   else if(c>='ء'&&c<='ي'&&c!='ـ')b.append(c);
  }
  return b.toString().trim();
 }
 static class Index {
  ArrayList<Item> all=new ArrayList<>(),surahs=new ArrayList<>(),parts=new ArrayList<>(),quarters=new ArrayList<>();
  int[] counts=new int[115];String[] names=new String[115];
  Index(Wird w){
   try(BufferedReader in=Book.read(w.getAssets().open("lookup.tsv"))){
    for(int page=1;page<=604;page++){
     int pos=0;for(Book.Verse v:Wird.book.pages.get(page)){
      Item r=new Item(v,page,pos++,in.readLine());all.add(r);counts[v.s]++;
      if(v.a==1){surahs.add(r);names[v.s]=fold(Wird.book.names[v.s]);}
      if(r.juz>parts.size())parts.add(r);
      if(r.quarter>quarters.size())quarters.add(r);
     }
    }
   }catch(IOException e){throw new IllegalStateException(e);}
  }
 }
 static Index cached;
 static Index data(Wird w){if(cached==null)cached=new Index(w);return cached;}
 static final int[] firstVerse={1001,2142,2253,3093,4024,4148,5082,6111,7088,8041,9093,11006,12053,15001,17001,18075,21001,23001,25021,27056,29046,33031,36028,39032,41047,46001,51031,58001,67001,78001};
 static int juz(Wird w,Book.Verse v){
  int id=v.s*1000+v.a,j=1;while(j<firstVerse.length&&firstVerse[j]<=id)j++;return j;
 }
 static String ref(Item r){return Wird.book.names[r.v.s]+"  •  "+Reader.ar(r.v.a);}
 final Wird w;final Index d;int mode=0,accent,background;
 Dialog dialog;ListView list;EditText input;TextView[] tabs=new TextView[3];TextView count;
 final ArrayList<Item> rows=new ArrayList<>();int chapterHits;boolean searching;
 Finder(Wird w){this.w=w;d=data(w);accent=w.season.light?w.mint:0xff29c7c4;background=w.season.light?w.bg:Reader.ink;}
 void filter(String raw){
  rows.clear();String q=fold(raw);String phrase=words(raw);searching=!raw.trim().isEmpty();
  if(!searching){rows.addAll(mode==0?d.surahs:mode==1?d.parts:d.quarters);chapterHits=0;return;}
  if(q.startsWith("سوره"))q=q.substring(4);
  boolean numbers=q.matches("[0-9]+");
  String[] pair=raw.trim().split("[:：،/\\s]+");
  String a=pair.length>1?fold(pair[pair.length-1]):"";
  String name=pair.length>1?fold(raw.substring(0,raw.lastIndexOf(pair[pair.length-1]))):"";
  if(name.startsWith("سوره"))name=name.substring(4);
  boolean exact=!name.isEmpty()&&a.matches("[0-9]+");
  if(!q.isEmpty()&&!exact)for(Item r:d.surahs)if(numbers?(""+r.v.s).equals(q):d.names[r.v.s].contains(q))rows.add(r);
  chapterHits=rows.size();
  for(Item r:d.all){
   if(exact?(((""+r.v.s).equals(name)||d.names[r.v.s].equals(name)||("ال"+name).equals(d.names[r.v.s]))&&(""+r.v.a).equals(a)):
    !numbers&&!phrase.isEmpty()&&(r.key.contains(phrase)||r.uthmani.contains(phrase)))rows.add(r);
  }
 }
 void jump(Item r){
  if(dialog!=null)dialog.dismiss();w.listen.stop();w.page=r.page;
  w.p.edit().putInt("page",r.page).putInt("verse",r.pos).apply();w.go(1);
  Reader reader=w.readerUI;reader.selected=r.pos;
  w.scroll.post(()->{if(reader!=w.readerUI)return;
   w.scroll.scrollTo(0,Math.max(0,reader.y(r.pos)-w.dp(r.v.a==1?60:14)));
   reader.save(r.pos);reader.views[r.pos].invalidate();
  });
 }
 BaseAdapter adapter=new BaseAdapter(){
  public int getCount(){return rows.size();}
  public Item getItem(int i){return rows.get(i);}
  public long getItemId(int i){return i;}
  public View getView(int i,View old,ViewGroup parent){
   Item r=rows.get(i);boolean chapter=searching?i<chapterHits:mode==0;
   LinearLayout panel=new LinearLayout(w);panel.setOrientation(1);panel.setLayoutDirection(1);panel.setPadding(w.dp(10),w.dp(5),w.dp(10),w.dp(5));
   if(searching&&(i==0||i==chapterHits)){
    TextView title=w.text(panel,chapter?"السور  ("+Reader.ar(chapterHits)+")":"الآيات  ("+Reader.ar(rows.size()-chapterHits)+")",14,accent);title.setGravity(Gravity.RIGHT);
   }
   LinearLayout line=w.row(panel);line.setLayoutDirection(1);
   String heading=chapter?Reader.ar(r.v.s)+"    "+Wird.book.names[r.v.s]:searching?ref(r):(mode==1?"الجزء "+Reader.ar(r.juz):"الربع "+Reader.ar(r.quarter))+"    •    "+ref(r);
   TextView name=w.text(line,heading,18,w.white);name.setGravity(Gravity.RIGHT);
   TextView page=w.text(line,"ص "+Reader.ar(r.page),14,w.muted);page.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
   String details=chapter?(r.makki?"مكية":"مدنية")+"   •   "+Reader.ar(d.counts[r.v.s])+" آية   •   الجزء "+Reader.ar(r.juz):r.v.text;
   TextView body=w.text(panel,details,chapter?14:19,w.muted);body.setGravity(Gravity.RIGHT);body.setTextDirection(View.TEXT_DIRECTION_RTL);
   if(searching&&!chapter){
    String q=words(input.getText().toString());int k=r.key.indexOf(q);
    if(k>=0&&!q.isEmpty()){
     int from=Math.max(0,r.plain.lastIndexOf(' ',Math.max(0,k-24))+1);
     String prefix=from==0?"":"… ";
     int offset=prefix.length()+k-from;
     SpannableString sample=new SpannableString(prefix+r.plain.substring(from));
     if(offset>=0&&offset+q.length()<=sample.length()){
      sample.setSpan(new android.text.style.ForegroundColorSpan(accent),offset,offset+q.length(),33);
      sample.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),offset,offset+q.length(),33);
     }
     body.setText(sample);body.setTextSize(17);body.setMaxLines(3);body.setEllipsize(TextUtils.TruncateAt.END);return panel;
    }
   }
   if(!chapter){body.setTypeface(w.font);body.setMaxLines(3);body.setEllipsize(TextUtils.TruncateAt.END);
    if(searching&&r.v.text.length()>105){
     String query=words(input.getText().toString());int k=r.key.indexOf(query);if(k<0)k=r.uthmani.indexOf(query);
     if(k>22){int start=0,letters=0;while(start<r.v.text.length()&&letters<k-18)letters+=fold(r.v.text.substring(start,++start)).length();
      int cut=r.v.text.lastIndexOf(' ',start);if(cut>0)body.setText("… "+r.v.text.substring(cut+1));}
    }
   }
   if(!searching&&chapter&&r.v.s==Wird.book.pages.get(w.page).get(w.position()).s){name.setTextColor(accent);panel.setBackgroundColor(0x1809b5b7);}
   return panel;
  }
 };
 void refresh(){
  filter(input.getText().toString());
  for(int i=0;i<3;i++){tabs[i].setVisibility(searching?8:0);tabs[i].setTextColor(i==mode?accent:w.muted);tabs[i].setBackgroundColor(i==mode?0x2215bbba:0);}
  count.setVisibility(rows.isEmpty()?0:8);adapter.notifyDataSetChanged();
  int pos=0;if(!searching)for(int i=0;i<rows.size();i++){Item x=rows.get(i);if(x.page>w.page||x.page==w.page&&x.pos>w.position())break;pos=i;}
  list.setSelectionFromTop(pos,0);if(searching)list.post(()->{if(searching)list.setSelectionFromTop(0,0);});
 }
 void show(boolean focus){
  dialog=new Dialog(w,android.R.style.Theme_Material_NoActionBar);
  LinearLayout root=new LinearLayout(w);root.setLayoutDirection(1);root.setOrientation(1);root.setBackgroundColor(background);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;});
  LinearLayout head=w.row(root);head.setLayoutDirection(1);
  Shell.tool(head,"back","رجوع",accent,dialog::dismiss);
  input=new EditText(w);input.setTextDirection(4);input.setLayoutDirection(1);input.setTextSize(16);input.setHint("اسم السورة، نص الآية أو ١٨:١٠");input.setSingleLine();input.setTextColor(w.white);input.setHintTextColor(w.muted);input.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
  head.addView(input,new LinearLayout.LayoutParams(0,w.dp(62),1));
  TextView clear=w.text(head,"×",24,accent);clear.setContentDescription("مسح البحث");clear.setLayoutParams(new LinearLayout.LayoutParams(w.dp(46),w.dp(48)));clear.setOnClickListener(v->input.setText(""));
  LinearLayout bar=w.row(root);bar.setLayoutDirection(1);String[] names={"السور","الأجزاء","الأرباع"};
  for(int i=0;i<3;i++){final int n=i;tabs[i]=w.text(bar,names[i],16,accent);tabs[i].setMinHeight(w.dp(46));tabs[i].setOnClickListener(v->{mode=n;refresh();});}
  count=w.text(root,"لا توجد نتائج. جرّب كلمة أقصر أو اكتب الكهف ١٠.",16,w.muted);
  list=new ListView(w);list.setAdapter(adapter);list.setDivider(new android.graphics.drawable.ColorDrawable(0x207f9696));list.setDividerHeight(1);
  list.setOnItemClickListener((p,v,i,id)->jump(rows.get(i)));root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence t,int a,int b,int c){}public void onTextChanged(CharSequence t,int a,int b,int c){}public void afterTextChanged(Editable s){refresh();}});
  dialog.setContentView(root);dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|(focus?WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE:WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN));
  dialog.show();if(focus)input.requestFocus();refresh();
 }
}
