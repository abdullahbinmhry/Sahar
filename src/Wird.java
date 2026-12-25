package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.time.LocalDate;
public class Wird extends Activity {
 Season season;int bg,card,mint,gold,muted;int white=0xfff4f7ff;
 void theme(Season value){
  white=value.light?0xff152e3c:0xfff4f7ff;
  getWindow().getDecorView().setSystemUiVisibility(value.light?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
  season=value;bg=value.bg;card=value.card;mint=value.mint;gold=value.gold;muted=value.muted;
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
 }
 boolean fromWake;boolean dailyDirect; int readerFrom=-1; View dock; FrameLayout stage; Reader readerUI;
 LinearLayout root,nav,bottom;ScrollView scroll;SharedPreferences p;Typeface font;static Book book;
 Extras extra;Listen listen;boolean restoring;long initialAlarm;
 int page,size,tab,group;String day;Set<String> done;Handler h=new Handler(Looper.getMainLooper());
 int dailyRevision;long nextSync;int revision;
 Runnable tick=new Runnable(){public void run(){
  if(Ring.active&&Clock.pref(Wird.this).getLong("t",0)!=initialAlarm){startActivity(new Intent(Wird.this,Main.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));finish();return;}if(!Ring.active)initialAlarm=-1;
  if(SystemClock.elapsedRealtime()>=nextSync||!season.local.equals(OnlineDate.current())){OnlineDate.refresh(Wird.this);Daily.sync(Wird.this);nextSync=SystemClock.elapsedRealtime()+60000;}
  if(!LocalDate.now().toString().equals(day)){resetDay();render();}
  else if(!season.local.equals(OnlineDate.current())||revision!=OnlineDate.revision){revision=OnlineDate.revision;Season update=Season.today(Wird.this);if(update.kind!=season.kind||tab==10)render();else season=update;}
  if(dailyRevision!=Daily.revision){dailyRevision=Daily.revision;if(tab==10)render();}
  h.postDelayed(this,800);
 }};
 int dp(int x){return (int)(getResources().getDisplayMetrics().density*x);}
 LinearLayout row(LinearLayout parent){
  LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER);parent.addView(l,-1,-2);return l;
 }
 TextView text(LinearLayout l,String s,int size,int color){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);
  t.setPadding(dp(5),dp(7),dp(5),dp(7));LinearLayout.LayoutParams a=l.getOrientation()==0?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2);
  a.setMargins(dp(3),dp(3),dp(3),dp(3));l.addView(t,a);return t;
 }
 TextView btn(LinearLayout l,String s,int color,Runnable r){
  TextView v=text(l,s,16,color==card?white:bg);GradientDrawable d=new GradientDrawable();d.setCornerRadius(dp(15));d.setColor(color);v.setBackground(d);v.setMinHeight(dp(48));v.setTypeface(Typeface.DEFAULT_BOLD);Shell.press(v,color,r);Glyph.decorate(v,color==card?mint:bg,l.getOrientation()==0);return v;
 }
 GradientDrawable panel(){GradientDrawable g=new GradientDrawable();g.setColor(Shell.blend(bg,card,.65f));g.setCornerRadius(dp(20));return g;}
 void quran(String s){
  TextView v=text(root,s,size,white);v.setTypeface(font);v.setTextDirection(View.TEXT_DIRECTION_RTL);v.setLineSpacing(dp(6),1f);v.setTextIsSelectable(true);
 }
 void resetDay(){
  day=LocalDate.now().toString();
  if(!day.equals(p.getString("day",""))){
   SharedPreferences.Editor e=p.edit().putString("day",day).remove("done");
   for(String k:p.getAll().keySet())if(k.startsWith("count-"))e.remove(k);e.apply();
  }
  done=new HashSet<>(p.getStringSet("done",Collections.emptySet()));extra.roll();
 }
 public void onCreate(Bundle b){
  Season.setup(this);super.onCreate(b);Catalog.watch(this);theme(Season.today(this));p=getSharedPreferences("wird",0);page=p.getInt("page",1);size=p.getInt("size",27);
  if(b==null&&getIntent().hasExtra("confirm")){
   long expected=getIntent().getLongExtra("confirm",-1);
   if(Clock.pref(this).getBoolean("insideOnly",false)||expected<=0||expected!=Clock.pref(this).getLong("t",0)||expected>System.currentTimeMillis()){finish();return;}
   Team.confirmed(this,expected);Clock.cancel(this);
  }
  extra=new Extras(this);listen=new Listen(this);tab=getIntent().getIntExtra("screen",1);if(tab==9)group=Math.max(0,Math.min(3,getIntent().getIntExtra("group",0)));dailyDirect=tab==10;initialAlarm=tab==3&&Ring.active?Clock.pref(this).getLong("t",0):-1;
  if(b!=null){fromWake=b.getBoolean("fromWake");dailyDirect=b.getBoolean("dailyDirect");readerFrom=b.getInt("origin",-1);tab=b.getInt("tab");group=b.getInt("group");}
  resetDay();
  try{
   if(book==null)book=new Book(getAssets().open("quran.txt"),getAssets().open("pages.txt"),getAssets().open("names.txt"));
   font=Typeface.createFromAsset(getAssets(),"AmiriQuran.ttf");
  }catch(Exception e){Toast.makeText(this,"تعذّر تحميل المصحف",Toast.LENGTH_LONG).show();finish();return;}
  LinearLayout outer=new LinearLayout(this);outer.setOrientation(1);outer.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);outer.setBackgroundColor(bg);
  outer.setOnApplyWindowInsetsListener((v,in)->{int x=tab==1?0:dp(9);v.setPadding(x+in.getSystemWindowInsetLeft(),in.getSystemWindowInsetTop()+dp(6),x+in.getSystemWindowInsetRight(),in.getSystemWindowInsetBottom()+dp(6));return in;});
  nav=row(outer);scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);
  scroll.addView(root);stage=new FrameLayout(this);stage.addView(scroll,-1,-1);outer.addView(stage,new LinearLayout.LayoutParams(-1,0,1));bottom=row(outer);setContentView(outer);render();
  int offline=getIntent().getIntExtra("downloads",-1);
  if(b==null&&offline>=0&&offline<AudioStore.names.length)new AudioPanel(this,offline).show();
 }
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putBoolean("fromWake",fromWake);b.putBoolean("dailyDirect",dailyDirect);b.putInt("origin",readerFrom);b.putInt("tab",tab);b.putInt("group",group);}
 protected void onResume(){super.onResume();if(book!=null){Season now=Season.today(this);if(tab==11||now.kind!=season.kind||now.light!=season.light)render();listen.attach();tick.run();}}
 protected void onPause(){if(listen!=null)listen.detach();h.removeCallbacks(tick);super.onPause();}
 protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);if((code==725||code==726||code>=817&&code<=821)&&result==RESULT_OK&&data!=null&&data.getData()!=null){Ruqyah.save(this,data.getData(),code!=726,code>=817?code-800:0);return;}if(code!=721||result!=RESULT_OK||data==null||data.getData()==null)return;
  java.io.File file=new java.io.File(getCacheDir(),"cards/"+p.getString("export",""));
  new Thread(()->{try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData())){java.nio.file.Files.copy(file.toPath(),out);runOnUiThread(()->note("تم حفظ الصورة"));}catch(Exception e){runOnUiThread(()->note("تعذّر حفظ الصورة"));}}).start();
 }
 void alarmHome(){startActivity(new Intent(this,Main.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));finish();}
 public void onBackPressed(){
  if(tab==12){go(2);return;}
  if(tab==11){if(getIntent().getIntExtra("screen",-1)==11)finish();else go(2);return;}
  if(tab==9&&fromWake){go(3);return;}
  if(tab==10&&dailyDirect){alarmHome();return;}
  if(tab==1){if(readerFrom<0)finish();else go(readerFrom);return;}
  if(tab==4||tab==7||tab==8)go(0);
  else if(tab==5||tab==6||tab==9||tab==10)go(2);
  else alarmHome();
 }
 void go(int to){if(to==9)fromWake=tab==3;if(to==10&&tab!=1)dailyDirect=false;if(to==1&&tab!=1)readerFrom=tab;tab=to;render();}
 void open(int to){if(Playback.live!=null)listen.stop();page=to;p.edit().putInt("page",page).putInt("verse",0).apply();go(1);}
 void note(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 public void onRequestPermissionsResult(int req,String[] permissions,int[] results){
  super.onRequestPermissionsResult(req,permissions,results);
  if(req>=DhikrAlarm.BASE&&req<DhikrAlarm.BASE+3){
   if(results.length>0&&results[0]==0)DhikrAlarm.choose(this,req-DhikrAlarm.BASE);
   else note("لم يتم تفعيل التذكير. يمكنك السماح بالإشعارات من إعدادات الهاتف.");
   return;
  }
  if(req==DailyAlarm.CODE){
   if(results.length>0&&results[0]==0)DailyAlarm.choose(this);
   else new AlertDialog.Builder(this).setMessage("يمكنك قراءة رسالة اليوم دون إشعارات، أو تفعيلها من إعدادات الهاتف.").setPositiveButton("الإعدادات",(d,i)->{try{startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName()));}catch(Exception ex){note("افتح إعدادات إشعارات سَحَر");}}).setNegativeButton("لاحقًا",null).show();
  }
  if(req==95&&results.length>0&&results[0]==0)extra.remind();
 }
 int position(){return Math.min(book.pages.get(page).size()-1,p.getInt("verse",0));}
 void resumeButton(){
  Book.Verse verse=book.pages.get(page).get(position());
  btn(root,(page==1&&position()==0&&tab!=3?"ابدأ القراءة":"أكمل وردي")+"  •  "+book.names[verse.s]+"   |   ص "+page,mint,()->go(1));
 }
 void render(){render(false);}
 void render(boolean keepAudio){
  nav.setBackgroundColor(android.graphics.Color.TRANSPARENT);nav.setVisibility(View.VISIBLE);theme(Season.today(this));if(!keepAudio)listen.detachPage();scroll.setOnScrollChangeListener(null);restoring=true;
  if(dock!=null){((LinearLayout)nav.getParent()).removeView(dock);dock=null;}
  readerUI=null;list=null;
  scroll.setVerticalScrollBarEnabled(tab!=1);((View)nav.getParent()).requestApplyInsets();
  stage.setBackgroundColor(tab==1&&!season.light?Reader.ink:bg);
  ((View)nav.getParent()).setBackgroundColor(tab==1?(season.light?card:Reader.bar):bg);
  int pad=tab==1?dp(16):0;root.setPadding(pad,pad/2,pad,pad/2);
  nav.removeAllViews();root.removeAllViews();bottom.removeAllViews();
  nav.setLayoutDirection(View.LAYOUT_DIRECTION_INHERIT);
  bottom.setLayoutDirection(View.LAYOUT_DIRECTION_INHERIT);
  boolean dhikr=tab==12||tab==11||tab==2||tab==5||tab==6||tab==9||tab==10;
  if(tab!=1)Shell.tabs(bottom,tab==3?0:dhikr?2:1,i->{if(i==0)alarmHome();else go(i==1?1:2);});
  if(tab!=1&&tab!=3){
   Shell.tool(nav,"back","رجوع",mint,this::onBackPressed);
   if(tab==0||tab==2||tab==10||tab==11||tab==12){
    TextView title=text(nav,tab==0?"وردي وختمتي":tab==2?"الأذكار":tab==12?"الرقية الشرعية":tab==11?"تذكيرات الأذكار":"رسالة اليوم",22,gold);title.setTypeface(Typeface.DEFAULT_BOLD);
   }else{text(nav,dhikr?"الأذكار":"وردي وختمتي",17,mint).setOnClickListener(v->onBackPressed());}
   nav.addView(new Space(this),dp(48),1);
  }
  switch(tab){
   case 1:reader();break;
   case 2:dhikrHome();break;
   case 12:Ruqyah.show(this);break;
   case 11:DhikrAlarm.show(this);break;
   case 10:Daily.show(this);break;
   case 9:azkar();break;
   case 8:targets();break;
   case 3:extra.wake();break;
   case 4:extra.plan();break;
   case 5:extra.beads();break;
   case 6:extra.duas();break;
   case 7:extra.family();break;
   default:home();
  }
  scroll.scrollTo(0,0);
  if(tab==1)readerUI.restore();
 }
 void dhikrHome(){

  btn(root,"رسالة اليوم",mint,()->go(10));

  String[] title={"الصباح","المساء","النوم","الاستيقاظ"};
  for(int i=0;i<4;i+=2){LinearLayout pair=row(root);for(int j=i;j<i+2;j++){int n=j;btn(pair,"أذكار "+title[n],card,()->{group=n;go(9);}).setMinHeight(dp(90));}}
  btn(root,"الرقية الشرعية",card,()->go(12));
  btn(root,"تذكيرات الأذكار",card,()->go(11));
  text(root,"التسبيح والدعاء",18,gold);
  LinearLayout l=row(root);btn(l,"المسبحة",card,()->go(5));btn(l,"دعواتي",card,()->go(6));

 }
 void home(){
  int goal=extra.goal(),count=extra.count();

  resumeButton();btn(root,"اختر سورة",card,this::index);
  int mark=p.getInt("mark",0);if(mark>0)btn(root,"علامتي   •   ص "+mark,card,()->open(mark));
  text(root,"تقدّم اليوم",19,white);
  text(root,count>=goal?"أتممت وِردك اليوم، تقبّل الله منك":"قرأت "+count+" من "+goal+" صفحات",16,mint);
  ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setProgress(goal==0?100:Math.min(100,100*count/goal));bar.setProgressTintList(android.content.res.ColorStateList.valueOf(mint));root.addView(bar,-1,dp(22));
  LinearLayout goals=row(root);btn(goals,"توزيع الورد",card,()->go(8));btn(goals,"شارك وِردك",card,()->Cards.show(this,-2));
  LinearLayout a=row(root);btn(a,"ختمتي",card,()->go(4));btn(a,"ختمة العائلة",card,()->go(7));
 }
 void targets(){
  text(root,"هدف القراءة اليومي",22,gold);
  int goal=extra.goal();
  if(!extra.active()){
   text(root,"كم صفحة تريد أن تقرأ كل يوم؟",16,white);LinearLayout opts=row(root);
   for(int n:new int[]{1,2,5,10,20})btn(opts,""+n,n==goal?gold:card,()->{p.edit().putInt("goal",n).apply();render();});
  }else extra.hint("هدفك مرتبط بالختمة، ولا تُحتسب الصفحة مرتين.");
  extra.split();
  text(root,"اضغط «أتممت الصفحة» بعد قراءتها. يتجدّد العدّ عند منتصف الليل.",15,muted);
  resumeButton();
 }
 void index(){new Finder(this).show(false);}
 void jump(){
  EditText e=new EditText(this);e.setInputType(2);e.setHint("١ – ٦٠٤");
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(20),0,dp(20),dp(8));panel.addView(e,-1,-2);
  SeekBar slider=new SeekBar(this);slider.setLayoutDirection(1);slider.setContentDescription("رقم الصفحة");slider.setMax(603);slider.setProgress(page-1);panel.addView(slider,-1,dp(48));
  e.setText(Reader.ar(page));e.setSelectAllOnFocus(true);
  slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){}
   public void onProgressChanged(SeekBar s,int n,boolean user){if(user)e.setText(Reader.ar(n+1));}
  });
  e.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence t,int a,int b,int c){}
   public void onTextChanged(CharSequence t,int a,int b,int c){}
   public void afterTextChanged(android.text.Editable t){try{int n=Integer.parseInt(t.toString());if(n>=1&&n<=604)slider.setProgress(n-1);}catch(NumberFormatException ignored){}}
  });
  new AlertDialog.Builder(this).setTitle("رقم الصفحة").setView(panel).setPositiveButton("انتقال",(d,w)->{
   try{int n=Integer.parseInt(e.getText().toString().trim());if(n>=1&&n<=604){open(n);return;}}catch(Exception ignored){}
   Toast.makeText(this,"اختر صفحة من ١ إلى ٦٠٤",Toast.LENGTH_SHORT).show();
  }).setNegativeButton("إلغاء",null).show();
 }
 void reader(){
  readerUI=new Reader(this);readerUI.build();
 }
 void toggleWird(){
  if(!LocalDate.now().toString().equals(day))resetDay();
  String id=String.valueOf(page);
  boolean add=done.add(id);
  if(!add)done.remove(id);
  p.edit().putStringSet("done",new HashSet<>(done)).apply();
  extra.progress(id,add);
  readerUI.updateSaved();
  if(add&&extra.count()==extra.goal())note("أتممت وِرد اليوم، تقبّل الله منك");
  else Toast.makeText(this,add?"حُفظت الصفحة ضمن وِرد اليوم":"أُزيلت الصفحة من وِرد اليوم",Toast.LENGTH_SHORT).show();
 }
 String countKey(int i){return "count-"+group+"-"+i;}
 Adhkar list;
 void azkar(){
  String[] groups=Adhkar.names;
  list=new Adhkar(this);list.build();
  btn(root,"تصفير عدّادات هذا القسم",card,()->new AlertDialog.Builder(this).setMessage("بدء أذكار "+groups[group]+" من جديد؟").setPositiveButton("تصفير",(d,w)->{
   SharedPreferences.Editor e=p.edit();for(String k:p.getAll().keySet())if(k.startsWith("count-"+group+"-"))e.remove(k);e.apply();render();
  }).setNegativeButton("إلغاء",null).show());
 }
}
