package app.injaz.musahar;
import android.app.*;
import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.json.*;
public class Circle extends Activity {
 LinearLayout root;SharedPreferences p;ScrollView scroll;boolean busy,visible;String problem="";
 Season season;int bg,card,mint,gold,muted;int white=0xfff4f7ff;
 void theme(Season value){
  white=value.light?0xff152e3c:0xfff4f7ff;
  getWindow().getDecorView().setSystemUiVisibility(value.light?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
  season=value;bg=value.bg;card=value.card;mint=value.mint;gold=value.gold;muted=value.muted;
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
 }
 Handler h=new Handler(Looper.getMainLooper());
 int dp(int v){return Shell.px(root,v);}
 TextView label(String s,int size,int color){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setGravity(Gravity.CENTER);t.setTextColor(color);t.setPadding(dp(10),dp(8),dp(10),dp(8));
  if(size>=19)t.setTypeface(Typeface.DEFAULT_BOLD);
  LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(-1,-2);a.setMargins(0,dp(4),0,dp(4));root.addView(t,a);return t;
 }
 void btn(String s,int color,Runnable fn){TextView v=label(s,17,color==mint||color==gold?bg:white);v.setMinHeight(dp(54));Glyph.decorate(v,color==mint||color==gold?bg:mint,false);Shell.press(v,color,()->{if(!busy)fn.run();});}
 void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
 long alarm(){return Clock.pref(this).getLong("t",0);}
 String time(long t){return Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("hh:mm a",new Locale("ar","YE")));}
 public void onCreate(Bundle b){
  Season.setup(this);super.onCreate(b);theme(Season.today(this));p=Team.prefs(this);Watch.channels(this);
  root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(8),dp(18),dp(24));scroll=new ScrollView(this);
  scroll.setBackgroundColor(bg);scroll.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
  scroll.setOnApplyWindowInsetsListener((v,in)->{v.setPadding(0,in.getSystemWindowInsetTop(),0,in.getSystemWindowInsetBottom());return in;});
  scroll.addView(root);setContentView(scroll);
 }
 Runnable update=new Runnable(){public void run(){
  if(!visible)return;
  if(!season.local.equals(OnlineDate.current()))draw();
  if(!busy&&Team.joined(Circle.this)){
   Team.refresh(Circle.this,err->{if(visible&&!busy){problem=err;draw();}if(visible){h.removeCallbacks(this);h.postDelayed(this,12000);}});
   return;
  }
  h.postDelayed(this,12000);
 }};
 protected void onResume(){super.onResume();visible=true;draw();update.run();}
 protected void onPause(){visible=false;h.removeCallbacks(update);super.onPause();}
 void send(String op,String code,String name,String peer){
  busy=true;problem="";toast("جارٍ الاتصال…");
  Team.sync(this,op,code,name,peer,err->{
   if(isDestroyed())return;
   busy=false;problem=err;
   if(err.isEmpty()&&op.equals("nudge"))toast("سُجّلت الفزعة، بانتظار تأكيد صديقك");
   if(!err.isEmpty())toast(err);draw();
  });
 }
 void form(String op){
  if(alarm()<=System.currentTimeMillis()||"تجربة".equals(Clock.pref(this).getString("title",""))){toast("اضبط منبّهك القادم أولًا");return;}
  if(!getSystemService(NotificationManager.class).areNotificationsEnabled()||getSystemService(NotificationManager.class).getNotificationChannel(Watch.EVENTS).getImportance()==0){
   toast("فعّل إشعارات فزعات الأصدقاء");startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName()));return;
  }
  boolean join="join".equals(op);LinearLayout box=new LinearLayout(this);box.setPadding(dp(20),0,dp(20),0);box.setOrientation(1);
  EditText name=new EditText(this);name.setHint("اسمك بين أصحابك");name.setSingleLine();box.addView(name);
  EditText code=new EditText(this);code.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);code.setMaxLines(3);code.setHint("الصق رسالة الدعوة أو الرمز");if(join)box.addView(code);
  AlertDialog d=new AlertDialog.Builder(this).setTitle(join?"الانضمام بالرمز":op.endsWith("pair")?"فزعة متبادلة لشخصين":"مجموعة حتى ٨ أشخاص")
   .setMessage("سيظهر اسمك وموعدك ("+time(alarm())+") وحالة التأكيد للأعضاء. عند الموعد نتابع الفزعات لساعة، ونعيد الرنين مرة بعد ٦ دقائق إن لم تستجب.").setView(box)
   .setPositiveButton(join?"انضمام":"إنشاء",null).setNegativeButton("رجوع",null).show();
  d.getButton(-1).setOnClickListener(v->{
   String n=name.getText().toString().trim(),k=code.getText().toString().trim();
   if(k.contains("MSR:")){k=k.substring(k.indexOf("MSR:")+4).trim();java.util.regex.Matcher found=java.util.regex.Pattern.compile("^[A-Za-z0-9_-]{27}|^[A-Fa-f0-9]{12}").matcher(k);if(found.find())k=found.group();}
   if(k.replaceAll("[ -]","").length()==12)k=k.replaceAll("[ -]","").toUpperCase(Locale.US);
   if(n.length()<1||n.length()>24){name.setError("اكتب اسمًا حتى ٢٤ حرفًا");return;}
   if(join&&!k.matches("[A-Za-z0-9_-]{27}")&&!(Endpoint.cloud()&&k.matches("[A-F0-9]{12}"))){code.setError("الصق رمز الدعوة كاملًا");return;}
   d.dismiss();send(op,k,n,null);
  });
 }
 void share(){
  String code=p.getString("room","");
  startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,
   (code.length()==27?"اتصل بنفس شبكة الواي فاي للمضيف. ":"دعوة عبر الإنترنت • سَحَر\n")+"خلّنا نصحّي بعض 🌙\nافتح تطبيق سَحَر واضبط منبّهك، ثم اختر «"+season.group()+"» ← «انضم برمز».\nانسخ الرمز أو الصق هذه الرسالة كاملة\nMSR:"+code+"\nأول واحد يصحى يطمن على الباقين 🤍"),"شارك الرمز مع رفيقك"));
 }
 void draw(){
  theme(Season.today(this));scroll.setBackgroundColor(bg);root.removeAllViews();
  LinearLayout head=new LinearLayout(this);head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);head.setGravity(Gravity.CENTER);root.addView(head,-1,-2);
  Shell.tool(head,"back","رجوع",mint,this::finish);
  TextView title=label(season.group(),22,gold);root.removeView(title);head.addView(title,new LinearLayout.LayoutParams(0,-2,1));head.addView(new Space(this),dp(48),1);
  if(!problem.isEmpty())label(problem,15,gold);
  if(!Team.joined(this)){
   label("أول واحد يصحى يساعد الباقين",19,white);
   label("إذا مرّت ٥ دقائق على موعد أحدكم دون تأكيد، يتنبّه اللي صحوا ويقدرون يرسلون له فزعة.",16,muted);
   if(alarm()<=System.currentTimeMillis()||"تجربة".equals(Clock.pref(this).getString("title",""))){
    label("اضبط منبّهك أولًا، ثم افتح «"+season.group()+"» من شاشة الموعد.",16,mint);
    btn("العودة للمنبّه",mint,this::finish);return;
   }
   label(Endpoint.cloud()?"عبر الإنترنت • حتى لو اختلفت شبكاتكم":"على نفس شبكة الواي فاي",17,gold);
   btn("فزعة متبادلة  •  أنا وصديقي",mint,()->form("pair"));
   btn("إنشاء مجموعة",card,()->form("group"));
   btn("انضم برمز",card,()->form("join"));
   if(Endpoint.cloud())btn("بدون إنترنت • واي فاي مشترك",bg,()->new AlertDialog.Builder(this).setItems(new String[]{"فزعة متبادلة","مجموعة"},(d,i)->form(i==0?"wifi_pair":"wifi_group")).show());
   label(Endpoint.cloud()?"كل واحد يضبط منبّهه. شارك رمز الدعوة مع أصدقائك فقط.":"خلكم على نفس الشبكة، واتركوا جهاز المضيف متصلًا حتى انتهاء الفزعة. لا تشارك الرمز إلا مع أشخاص تثق بهم.",14,muted);
  }else{
   JSONObject data=Team.state(this);JSONArray members=data.optJSONArray("members");if(members==null)return;
   String self=data.optString("self");long now=data.optLong("now");
   boolean awake=false;
   for(int i=0;i<members.length();i++){JSONObject m=members.optJSONObject(i);if(self.equals(m.optString("id")))awake=m.optLong("awake")>0;}
   int seats=data.optInt("seats");
   boolean online=p.getString("room","").length()==12;
   label(online?"عبر الإنترنت":"واي فاي محلي",16,mint);
   if(!online&&Endpoint.cloud())label("للانتقال إلى الإنترنت، غادر الجلسة المحلية وأنشئ دعوة جديدة.",14,muted);
   label(seats==2?"الفزعة المتبادلة":"رفقة الليلة",18,white);
   if(members.length()<seats){
    String code=p.getString("room","");if(code.length()==12){
     TextView t=label(code,23,mint);t.setTextDirection(View.TEXT_DIRECTION_LTR);t.setTextIsSelectable(true);
     btn("نسخ الرمز",bg,()->{getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("سَحَر",code));toast("تم نسخ الرمز");});
    }else label("شبكة محلية • الصق رسالة الدعوة كاملة للانضمام",14,muted);
    btn("مشاركة رمز الدعوة",card,this::share);
   }
   if(p.contains("pending"))label("بانتظار مزامنة التغيير مع الرفقة",16,gold);
   if(members.length()==1)label("بانتظار انضمام رفيقك",16,muted);
   if(awake&&members.length()>1&&self.equals(members.optJSONObject(0).optString("id")))label(season.ramadan()?"أنت مسحراتي اليوم 🌙":"أنت أول من استيقظ اليوم",18,gold);
   if(!awake&&now>=Team.linked(this))btn("أنا صاحي",mint,()->{
    long linked=Team.linked(this);Team.confirmed(this,linked);if(alarm()==linked)Clock.cancel(this);
    startActivity(new Intent(this,Wird.class).putExtra("screen",3));finish();
   });
   if(awake&&!Watch.running)btn("متابعة إشعارات الرفقة لساعة",mint,()->{Watch.begin(this);h.postDelayed(this::draw,900);});
   for(int i=0;i<members.length();i++){
    JSONObject m=members.optJSONObject(i);String id=m.optString("id"),name=m.optString("name");
    boolean own=self.equals(id),ok=m.optLong("awake")>0;
    long elapsed=now-m.optLong("alarm");boolean sent=now-m.optLong("helped")<180000;
    String status=ok?"أكّد الاستيقاظ":elapsed<0?"لم يحن موعده":elapsed>=3600000?"انتهت المهلة":sent?"أُرسلت فزعة":elapsed<300000?"بانتظار التأكيد":"لم يصل تأكيد";
    label((own?"أنت":name)+"   •   "+time(m.optLong("alarm"))+"\n"+status,17,ok?mint:white).setBackgroundColor(card);
    if(!own&&awake&&!ok&&!sent&&elapsed>=300000&&elapsed<3600000)
     btn("أرسل فزعة إلى "+name,gold,()->send("nudge","","",id));
   }
   if(p.contains("host"))label("أنت المضيف. أبقِ الواي فاي متصلًا ولا توقف التطبيق.",14,muted);
   label("الأوقات بتوقيت جهازك. عدم التأكيد قد يعني انقطاع الشبكة. الرمز خاص، وتنتهي الجلسة بعد ٣٠ ساعة من إنشائها.",14,muted);
   btn("مغادرة الرفقة",card,()->new AlertDialog.Builder(this).setMessage(p.contains("host")?"تنتهي الجلسة للجميع وتبقى المنبّهات الشخصية.":"تتوقف الفزعات ويبقى المنبّه الشخصي.").setPositiveButton("مغادرة",(d,i)->send("leave","","",null)).setNegativeButton("رجوع",null).show());
  }
  if(Team.joined(this)&&!problem.isEmpty())btn("فصل هذا الجهاز محليًا",card,()->new AlertDialog.Builder(this).setMessage("لن يصل تأكيد المغادرة إلى الرفقة وقد تبقى حالتك القديمة.").setPositiveButton("فصل",(d,i)->{Team.reset(this);problem="";draw();}).setNegativeButton("رجوع",null).show());

 }
}
