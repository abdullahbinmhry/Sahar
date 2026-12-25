package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.widget.*;
import android.view.*;
import android.text.*;
import java.util.*;
import java.io.*;
import java.time.*;
final class Messages extends Dialog {
 static final String[] names={"أقوال الصحابة","أقوال السلف","أقوال العلماء","أحاديث نبوية","آيات قرآنية","أدعية","حِكم ومواعظ","رسائل طمأنينة","تأملات قرآنية"};
 static final int[] cycle={0,8,1,3,5,2,8,0,6,1,4,7,1};
 static int group(String line){
  switch(line.charAt(0)){
   case 'A':case 'C':return 0;
   case 'T':return 1;
   case 'S':return line.contains("\tعبد الله بن المبارك\t")?1:2;
   case 'H':return 3;case 'Q':return 4;case 'D':return 5;case 'W':return 6;case 'R':return 7;case 'F':return 8;
   default:throw new IllegalArgumentException();
  }
 }
 static List<List<String>> library;
 static synchronized List<List<String>> library(Context c){
  if(library!=null)return library;
  library=Catalog.saved(c);if(library!=null)return library;
  List<List<String>> groups=new ArrayList<>();
  for(String name:names)groups.add(new ArrayList<>());
  for(String row:Daily.load(c))if(group(row)!=4)groups.get(group(row)).add(row);
  for(String file:new String[]{"sayings.tsv","curated.tsv"})try(BufferedReader in=Book.read(c.getAssets().open(file))){
   String row;while((row=in.readLine())!=null)if(!row.isEmpty())groups.get(group(row)).add(row);
  }catch(IOException ex){throw new IllegalStateException(ex);}
  library=groups;return groups;
 }
 static boolean special(Season s){
  return s.local.getDayOfWeek()==DayOfWeek.FRIDAY||s.eid()||s.month==9&&(s.day==1||s.day==27)||s.month==12&&s.day==9;
 }
 static List<String> seasonal(Context c,Season s){
  List<String> rows=Daily.suggestions(s);
  rows.removeIf(row->group(row)==4&&!library(c).get(4).contains(row));
  return rows;
 }
 static synchronized String today(Context c,Season s){
  SharedPreferences p=c.getSharedPreferences("rotation301",0);
  String date=s.local.toString(),old=p.getString("row","");
  List<String> hints=seasonal(c,s);
  if(date.equals(p.getString("date",""))&&!old.isEmpty()&&(hints.contains(old)||library(c).get(group(old)).contains(old)))return old;
  String preferred=auto(c,s);
  int k=group(preferred);
  List<String> pool=library(c).get(k);
  String bucket="seen";
  if(!hints.isEmpty()&&preferred.equals(hints.get(0))){
   boolean friday=s.local.getDayOfWeek()==DayOfWeek.FRIDAY;
   int limit=library(c).get(4).contains("Q\t33\t56\t")?6:5;
   pool=friday?hints.subList(0,Math.min(limit,hints.size())):hints;
  }
  Set<String> seen=new HashSet<>(p.getStringSet(bucket,Collections.emptySet()));
  int start=pool.indexOf(preferred);
  String pick=preferred;
  for(int i=0;i<pool.size();i++){
   String candidate=pool.get((start+i)%pool.size());
   if(!seen.contains(Catalog.key(candidate))){pick=candidate;break;}
   if(i==pool.size()-1){for(String line:pool)seen.remove(Catalog.key(line));if(pick.equals(old)&&pool.size()>1)pick=pool.get((start+1)%pool.size());}
  }
  seen.add(Catalog.key(pick));
  p.edit().putStringSet(bucket,seen).putString("date",date).putString("row",pick).apply();
  return pick;
 }
 static String auto(Context c,Season s){
  List<String> seasonal=seasonal(c,s);
  long day=s.local.toEpochDay();int dow=s.local.getDayOfWeek().getValue();
  if(!seasonal.isEmpty()&&(special(s)||dow==2||dow==7))return seasonal.get(0);
  long week=Math.floorDiv(day+3,7);
  int n=(int)(week*6+(dow>5?dow-2:dow-1));
  int pos=Math.floorMod(n,cycle.length),category=cycle[pos];
  int count=0,offset=0;
  for(int i=0;i<cycle.length;i++)if(cycle[i]==category){count++;if(i<pos)offset++;}
  List<String> group=library(c).get(category);
  int idx=Math.floorMod(Math.floorDiv(n,cycle.length)*count+offset,group.size());
  return group.get(idx);
 }
 final Wird w;final Season season;final List<List<String>> groups;
 LinearLayout root;int category=-1;ListView list;
 final ArrayList<String> visible=new ArrayList<>();
 Messages(Wird w,Season s){
  super(w,android.R.style.Theme_Material_NoActionBar);this.w=w;season=s;groups=new ArrayList<>();
  for(List<String> base:library(w))groups.add(new ArrayList<>(base));
  List<String> seasonal=seasonal(w,s);
  for(int i=seasonal.size()-1;i>=0;i--){
   String line=seasonal.get(i);List<String> g=groups.get(group(line));if(group(line)==4&&!g.contains(line))continue;g.removeIf(r->Catalog.key(r).equals(Catalog.key(line)));g.add(0,line);
  }
  root=new LinearLayout(w);root.setOrientation(1);root.setLayoutDirection(1);root.setBackgroundColor(w.bg);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(w.dp(14),i.getSystemWindowInsetTop()+w.dp(6),w.dp(14),i.getSystemWindowInsetBottom()+w.dp(6));return i;});
  setContentView(root);getWindow().setStatusBarColor(w.bg);getWindow().setNavigationBarColor(w.bg);
  getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  if(w.season.light)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  home();
 }
 void head(String title){
  root.removeAllViews();LinearLayout h=w.row(root);h.setLayoutDirection(1);
  Shell.tool(h,"back","رجوع",w.mint,this::onBackPressed);
  TextView t=w.text(h,title,21,w.white);t.setTypeface(Typeface.DEFAULT_BOLD);
  h.addView(new Space(w),w.dp(48),1);
 }
 void home(){
  category=-1;head("اختر فئة الرسالة");
  ScrollView sc=new ScrollView(w);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout box=new LinearLayout(w);box.setOrientation(1);sc.addView(box,-1,-2);
  w.text(box,season.date(),14,w.gold);
  int[] order={8,0,1,2,3,4,5,6,7};
  for(int i=0;i<order.length;){
   LinearLayout line=w.row(box);line.setLayoutDirection(1);
   int end=i==0?1:i+2;
   for(;i<end;i++){
    final int k=order[i];
    LinearLayout cell=new LinearLayout(w);cell.setOrientation(1);cell.setBackground(w.panel());
    cell.setGravity(Gravity.CENTER_VERTICAL);cell.setMinimumHeight(w.dp(83));cell.setPadding(w.dp(9),w.dp(6),w.dp(9),w.dp(6));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(w.dp(4),w.dp(5),w.dp(4),w.dp(5));line.addView(cell,lp);
    LinearLayout stripe=w.row(cell);stripe.setLayoutDirection(1);
    TextView count=w.text(stripe,Reader.ar(groups.get(k).size()),17,w.mint);count.setGravity(Gravity.RIGHT);count.setTypeface(Typeface.DEFAULT_BOLD);
    TextView arrow=w.text(stripe,"‹",22,w.muted);arrow.setGravity(Gravity.LEFT);arrow.setTextDirection(View.TEXT_DIRECTION_LTR);
    TextView title=w.text(cell,names[k],16,w.white);title.setTypeface(Typeface.DEFAULT_BOLD);title.setGravity(Gravity.RIGHT);
    cell.setContentDescription(names[k]+"، "+groups.get(k).size());cell.setFocusable(true);cell.setOnClickListener(v->open(k));
   }
  }
  TextView reset=w.text(box,"العودة للاختيار التلقائي",16,w.mint);reset.setMinHeight(w.dp(50));Shell.press(reset,w.bg,()->{
   Daily.prefs(w).edit().remove("choiceDay").remove("choice").apply();dismiss();w.render();
  });
 }
 void open(int k){
  category=k;head(names[k]);
  EditText input=new EditText(w);input.setHint(k<=2?"ابحث باسم القائل أو بكلمة":"ابحث في "+names[k]);
  input.setTextSize(16);input.setHintTextColor(w.muted);input.setTextColor(w.white);input.setSingleLine();input.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
  LinearLayout search=w.row(root);search.setLayoutDirection(1);search.setBackground(w.panel());
  TextView action=w.text(search,"بحث",15,w.mint);action.setLayoutParams(new LinearLayout.LayoutParams(w.dp(54),w.dp(48)));action.setOnClickListener(v->{input.requestFocus();w.getSystemService(android.view.inputmethod.InputMethodManager.class).showSoftInput(input,0);});
  input.setTextDirection(View.TEXT_DIRECTION_RTL);input.setLayoutDirection(1);input.setPadding(w.dp(4),0,w.dp(6),0);input.setBackground(null);
  search.addView(input,new LinearLayout.LayoutParams(0,w.dp(52),1));
  TextView erase=w.text(search,"×",22,w.muted);erase.setLayoutParams(new LinearLayout.LayoutParams(w.dp(42),w.dp(48)));erase.setContentDescription("مسح البحث");erase.setOnClickListener(v->input.setText(""));
  int[] offset=new int[115];if(k==4)for(int i=2;i<=114;i++)offset[i]=offset[i-1]+Finder.data(w).counts[i-1];
  TextView info=w.text(root,"",14,w.muted);
  list=new ListView(w);list.setDivider(new ColorDrawable(w.bg));list.setDividerHeight(w.dp(12));list.setVerticalScrollBarEnabled(false);
  list.setAdapter(adapter);root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  Runnable refresh=()->{
   visible.clear();String q=Finder.fold(input.getText().toString());
   for(String line:groups.get(k)){
    if(q.isEmpty()){visible.add(line);continue;}
    if(k==4){
     String[] a=line.split("\t");int surah=Integer.parseInt(a[1]);String[] span=a[2].split("-");
     Finder.Index ix=Finder.data(w);
     if(ix.names[surah].contains(q)){visible.add(line);continue;}
     int start=offset[surah];
     for(int v=Integer.parseInt(span[0]);v<=Integer.parseInt(span[span.length-1]);v++){
      Finder.Item r=ix.all.get(start+v-1);
      if(r.key.replace(" ","").contains(q)||r.uthmani.replace(" ","").contains(q)){visible.add(line);break;}
     }
    }else if(Finder.fold(line).contains(q)||k==8&&Finder.data(w).names[Integer.parseInt(line.split("\t")[1])].contains(q))visible.add(line);
   }
   info.setText(visible.isEmpty()?"لا توجد نتائج، جرّب كلمة أخرى":"عدد الرسائل  "+Reader.ar(visible.size()));
   adapter.notifyDataSetChanged();list.setSelectionFromTop(0,0);
  };
  input.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable s){refresh.run();}
  });refresh.run();
 }
 final BaseAdapter adapter=new BaseAdapter(){
  public int getCount(){return visible.size();}
  public String getItem(int i){return visible.get(i);}
  public long getItemId(int i){return i;}

  public View getView(int i,View old,ViewGroup parent){
   String line=getItem(i);Daily.Entry e=new Daily.Entry(line,w.book);
   LinearLayout card=new LinearLayout(w);card.setOrientation(1);card.setBackground(w.panel());card.setPadding(w.dp(12),w.dp(9),w.dp(12),w.dp(11));
   TextView title=w.text(card,e.title,16,w.mint);title.setGravity(Gravity.RIGHT);title.setTypeface(Typeface.DEFAULT_BOLD);
   TextView body=w.text(card,e.body,e.verse==null?19:23,w.white);body.setGravity(Gravity.RIGHT);body.setLineSpacing(w.dp(4),1);body.setTextDirection(View.TEXT_DIRECTION_RTL);
   if(e.verse!=null)body.setTypeface(w.font);
   if(e.verse==null){TextView ref=w.text(card,e.ref,13,w.muted);ref.setGravity(Gravity.RIGHT);}
   TextView use=w.text(card,"اختيار لليوم",15,w.bg);use.setMinHeight(w.dp(45));use.setTypeface(Typeface.DEFAULT_BOLD);
   Shell.press(use,w.mint,()->{Daily.pick(w,season.local,line);dismiss();w.render();});
   return card;
  }
 };
 public void onBackPressed(){if(category<0)dismiss();else {w.getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(root.getWindowToken(),0);home();}}
}
