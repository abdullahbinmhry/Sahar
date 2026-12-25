package app.injaz.musahar;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.provider.Settings;
import android.net.Uri;
import java.time.*;
import java.time.format.*;
import java.util.Locale;
public class Main extends Activity {
 Season season;int bg,card,mint,gold,muted;int white=0xfff4f7ff;
 void theme(Season value){
  white=value.light?0xff152e3c:0xfff4f7ff;
  getWindow().getDecorView().setSystemUiVisibility(value.light?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
  season=value;bg=value.bg;card=value.card;mint=value.mint;gold=value.gold;muted=value.muted;
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
 }
 Prayers.Panel prayer;android.media.MediaPlayer sample;
 void stopSample(){if(sample!=null){sample.release();sample=null;}}
 Runnable waiting;boolean awaitingSettings;
 LinearLayout tabs;ScrollView sc;int stage;boolean editing;long editId;boolean direct;int dh=-1,dm;
 LinearLayout root;SharedPreferences p;int mode,h,m,lead; boolean follow;long seen;boolean ringing;
 String[] names={"السحور","الفجر","القيام","قيلولة","الاستيقاظ","صلاة العيد"};
 Handler handler=new Handler(Looper.getMainLooper());
 TextView countdown;boolean pair;long secondSeen;
 int synced;long checkAt;
 Runnable watch=new Runnable(){public void run(){
  if(SystemClock.elapsedRealtime()>=checkAt||!OnlineDate.current().equals(season.local)){OnlineDate.refresh(Main.this);Daily.sync(Main.this);checkAt=SystemClock.elapsedRealtime()+60000;}
  if(OnlineDate.revision!=synced){synced=OnlineDate.revision;Season today=Season.today(Main.this);if(!today.date().equals(season.date())||stage==2)draw();}
  if(!OnlineDate.current().equals(season.local)||seen!=p.getLong("t",0)||ringing!=Ring.active||secondSeen!=p.getLong("second",0))draw();if(prayer!=null)prayer.update();if(countdown!=null)countdown.setText("باقي على الرنين   "+Plan.remaining(seen-System.currentTimeMillis()));handler.postDelayed(this,500);}};
 int dp(int i){return (int)(i*getResources().getDisplayMetrics().density);}
 GradientDrawable box(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(19));return d;}
 LinearLayout line(LinearLayout parent,boolean row){
  LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);l.setGravity(Gravity.CENTER);
  LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(-1,-2);a.setMargins(0,dp(6),0,dp(6));parent.addView(l,a);return l;
 }
 TextView label(LinearLayout parent,String s,int size,int color){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);v.setPadding(dp(3),dp(6),dp(3),dp(6));
  if(size>=18)v.setTypeface(Typeface.DEFAULT_BOLD);
  LinearLayout.LayoutParams a=parent.getOrientation()==0?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2);
  a.setMargins(dp(2),dp(3),dp(2),dp(3));parent.addView(v,a);return v;
 }
 void btn(LinearLayout l,String s,int color,Runnable action){
  TextView v=label(l,s,16,color==card?white:bg);Shell.press(v,color,action);Glyph.decorate(v,color==card?mint:bg,l.getOrientation()==0);v.setMinHeight(dp(52));v.setTypeface(Typeface.DEFAULT_BOLD);
 }
 void note(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 String hm(){return String.format(Locale.US,"%02d:%02d",h,m);}
 void share(String text){startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,text),"اختر رفيقك"));}
 public void onCreate(Bundle b){
  Season.setup(this);super.onCreate(b);Catalog.watch(this);theme(Season.today(this));Ring.channel(this);p=Clock.pref(this);prayer=new Prayers.Panel(this);if(getIntent().getBooleanExtra("prayers",false))stage=3;
  pair=p.getBoolean("pair",true);mode=p.getInt("mode",0);h=p.getInt("h",-1);m=p.getInt("m",0);lead=p.getInt("lead",45);follow=p.getBoolean("check",true);
  if(b!=null){stage=b.getInt("stage");editing=b.getBoolean("edit");editId=b.getLong("editId");direct=b.getBoolean("direct");dh=b.getInt("dh",-1);dm=b.getInt("dm");}
  LinearLayout outer=new LinearLayout(this);outer.setOrientation(1);outer.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);outer.setBackgroundColor(bg);
  outer.setOnApplyWindowInsetsListener((v,in)->{v.setPadding(0,in.getSystemWindowInsetTop(),0,in.getSystemWindowInsetBottom());return in;});
  sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(11),dp(18),dp(20));sc.addView(root);outer.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  tabs=new LinearLayout(this);outer.addView(tabs,-1,-2);Shell.tabs(tabs,0,i->{if(i==0)backHome();else startActivity(new Intent(this,Wird.class).putExtra("screen",i==1?1:2));});
  setContentView(outer);
  long alarm=p.getLong("t",0);
  if(b==null&&Intent.ACTION_MAIN.equals(getIntent().getAction())&&!Ring.active&&(alarm==0||alarm>System.currentTimeMillis()+1200)&&android.animation.ValueAnimator.areAnimatorsEnabled()){
   intro=new Brand.Intro(this);addContentView(intro,new ViewGroup.LayoutParams(-1,-1));intro.animator.start();
  }
 }
 protected void onNewIntent(Intent intent){super.onNewIntent(intent);stage=intent.getBooleanExtra("prayers",false)?3:0;editing=false;}
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("stage",stage);b.putBoolean("edit",editing);b.putLong("editId",editId);b.putInt("dh",dh);b.putInt("dm",dm);b.putBoolean("direct",direct);}
 public void onBackPressed(){if(stage!=0)backHome();else super.onBackPressed();}
 void backHome(){stage=0;editing=false;draw();}
 public void onResume(){super.onResume();draw();prayer.resume();watch.run();
  if(awaitingSettings){
   awaitingSettings=false;
   if(notifications()&&waiting!=null)continueSetup();else if(waiting==null&&Clock.allowed(this)){Clock.restore(this);draw();}
   else {waiting=null;note("لم يكتمل التفعيل. راجع صلاحيات المنبّه.");}
  }
 }
 boolean notifications(){
  NotificationManager nm=getSystemService(NotificationManager.class);
  return nm.areNotificationsEnabled()&&nm.getNotificationChannel(Ring.CHANNEL).getImportance()!=0;
 }
 void continueSetup(){Runnable r=waiting;waiting=null;if(r!=null&&!Ring.active)r.run();}
 public void onRequestPermissionsResult(int req,String[] permissions,int[] results){
  super.onRequestPermissionsResult(req,permissions,results);
  if(req==Prayers.LOC){
   if(checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)==0)prayer.locate(true);
   else note("يمكنك اختيار مدينتك يدويًا");return;
  }
  if(req==Prayers.NOTIFY){
   if(DhikrAlarm.permission(this))prayer.enable();else note("لم تُفعّل إشعارات الصلاة");return;
  }
  if(req==7){
   if(results.length>0&&results[0]==0)continueSetup();
   else {permissionHelp(false);}
  }
 }
 void permissionHelp(boolean exact){
  new AlertDialog.Builder(this).setTitle(exact?"السماح بالرنين في الموعد":"السماح بإشعارات المنبّه")
   .setMessage(exact?"فعّل المنبّهات والتذكيرات لتطبيق سَحَر ثم ارجع للتطبيق لإكمال التفعيل.":"فعّل الإشعارات حتى تقدر توقف المنبّه أو تختار الغفوة من شاشة القفل.")
   .setPositiveButton("فتح الإعدادات",(d,w)->{
    try{awaitingSettings=true;if(exact&&!Clock.allowed(this)&&waiting!=null){Runnable saved=waiting;waiting=()->{if(Clock.allowed(this))saved.run();else note("لم يكتمل التفعيل");};}startActivity(exact?new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())):new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));}
    catch(Exception e){awaitingSettings=false;waiting=null;note("افتح إعدادات سَحَر من إعدادات جهازك");}
   }).setNegativeButton("لاحقًا",(d,w)->waiting=null).setOnCancelListener(d->waiting=null).show();
 }
 Brand.Intro intro;
 void hideLogo(){if(intro!=null){intro.dismiss();intro=null;}}
 public void onPause(){stopSample();if(prayer!=null)prayer.stop();hideLogo();handler.removeCallbacks(watch);super.onPause();}
 void save(){p.edit().putInt("mode",mode).putInt("h",h).putInt("m",m).putInt("lead",lead).putBoolean("check",follow).apply();}
 boolean ready(){
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0){requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);return false;}
  if(!notifications()){permissionHelp(false);return false;}
  if(!Clock.allowed(this)){permissionHelp(true);return false;}
  return true;
 }
 void arm(long t,String name,boolean again){
  try{
   if(!ready())return;
   if(t<=System.currentTimeMillis()){note("فات الموعد. اختر وقتًا أقرب للفجر أو راجع التوقيت");return;}
   Clock.schedule(this,t,name,again);stopService(new Intent(this,Ring.class));draw();
  }catch(Exception e){note("تعذر ضبط المنبّه. راجع الأذونات واستخدم ساعة الجهاز");}
 }
 void clear(){Clock.cancel(this);draw();}
 long target(){return direct?(dh<0?0:Plan.next(ZonedDateTime.now(),dh,dm,0)):mode==3?System.currentTimeMillis()+lead*60000L:h<0?0:Plan.next(ZonedDateTime.now(),h,m,mode==1?0:lead);}
 void forgetAudio(){
  String prev=p.getString("audio",null);
  if(prev!=null)try{getContentResolver().releasePersistableUriPermission(Uri.parse(prev),Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
  p.edit().remove("audio").apply();
 }
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==73&&result==RESULT_OK&&data!=null&&data.getData()!=null){
   Uri u=data.getData();
   if(!"content".equals(u.getScheme())||u.toString().equals(p.getString("audio",null)))return;
   try{
    getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);
    forgetAudio();p.edit().putString("audio",u.toString()).apply();note("جرّب الرنين للتأكد من الملف");
   }catch(Exception e){note("اختر ملفًا محفوظًا على الجهاز");}
  }
 }
 void delay(int minutes,String title,boolean again){
  long now=System.currentTimeMillis();
  if(seen!=p.getLong("t",0)) {draw();return;}
  if(!Plan.safeDelay(now,minutes,p.getLong("limit",0))){
   new AlertDialog.Builder(this).setTitle("انتبه لموعد الفجر").setMessage("الغفوة أو المتابعة ستصل إلى وقت الفجر المدخل أو تتجاوزه. بقي المنبّه الحالي دون تغيير.").setPositiveButton("فهمت",null).show();return;
  }
  long next=now+minutes*60000L;
  long before=seen;
  arm(next,title,again);
  if(p.getLong("t",0)==next){
   if(title.equals("صاحي ولا رجعت تنام؟"))Team.confirmed(this,before);
   else Team.changed(this,before,next);
  }
  if(!again&&title.equals("صاحي ولا رجعت تنام؟")&&p.getLong("t",0)==next)
   startActivity(new Intent(this,Wird.class).putExtra("screen",3));
 }
 void launchAlarm(long t,String title,boolean withPrayer){
  boolean test=title.equals("تجربة");
  waiting=()->launchAlarm(test?System.currentTimeMillis()+15000:mode==3?target():t,title,withPrayer);
  if(!ready())return;
  waiting=null;
  if(getSystemService(android.media.AudioManager.class).getStreamVolume(android.media.AudioManager.STREAM_ALARM)==0){
   new AlertDialog.Builder(this).setTitle("صوت المنبّه مغلق").setMessage("ارفع صوت المنبّه ثم فعّله من جديد، أو تابع مع احتمال عدم سماعه.").setPositiveButton("إعدادات الصوت",(d,w)->startActivity(new Intent(Settings.ACTION_SOUND_SETTINGS))).setNegativeButton("تفعيل رغم ذلك",(d,w)->commitAlarm(t,title,withPrayer)).show();
  }else commitAlarm(t,title,withPrayer);
 }
 void commitAlarm(long t,String title,boolean withPrayer){
  if(t<=System.currentTimeMillis()||p.getLong("t",0)!=(editing?editId:0)||Ring.active||editing&&editId<=System.currentTimeMillis()){note("راجع الموعد ثم أعد التفعيل");draw();return;}
  try{
   Clock.schedule(this,t,title,follow);
   if(p.contains("second"))Clock.drop(this);
   stage=0;editing=false;
   long limit=withPrayer?t+lead*60000L:0;
   p.edit().putLong("limit",limit).commit();
   if(withPrayer&&pair)Clock.addFajr(this,limit);
   if(editId>0)Team.changed(this,editId,t);editId=0;
  }catch(Exception e){note("تعذّر إكمال الجدولة. راجع المواعيد الظاهرة");}
  draw();
 }
 String hour(long t){return android.text.format.DateFormat.getTimeFormat(this).format(new java.util.Date(t));}
 String when(long t){
  LocalDate d=Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault()).toLocalDate();
  return (d.equals(LocalDate.now())?"اليوم":d.equals(LocalDate.now().plusDays(1))?"غدًا":d.toString())+"   •   "+d.format(DateTimeFormatter.ofPattern("dd/MM"));
 }
 void link(String s,Runnable r){
  TextView v=label(root,s,16,muted);v.setMinHeight(dp(48));Shell.press(v,bg,r);Glyph.decorate(v,mint,false);
 }
 void start(int which){
  mode=which;lead=p.getInt("duration"+mode,mode==3?20:mode==2?90:45);
  stage=1;direct=mode>=4;dh=-1;save();draw();
 }
 void pick(){
  int a=direct?dh:h,b=direct?dm:m;
  TimePickerDialog dialog=new TimePickerDialog(this,(view,hour,minute)->{
   if(direct){dh=hour;dm=minute;}else{h=hour;m=minute;save();}draw();
  },a<0?(direct?4:5):a,b,false);
  dialog.setTitle(direct?"متى تريد أن تستيقظ؟":"متى يؤذّن الفجر في مدينتك؟");dialog.show();
 }
 void openBook(){startActivity(new Intent(this,Wird.class).putExtra("screen",1));}
 void bookLink(){
  SharedPreferences q=getSharedPreferences("wird",0);int page=q.getInt("page",1);
  LinearLayout panel=line(root,true);panel.setPadding(dp(12),dp(7),dp(15),dp(7));
  GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT,new int[]{Shell.blend(card,mint,.17f),card});
  g.setCornerRadius(dp(19));g.setStroke(dp(1),Shell.blend(card,mint,.38f));panel.setBackground(g);
  View book=new View(this){
   protected void onDraw(Canvas c){
    Paint pen=new Paint(1);pen.setColor(mint);pen.setStyle(Paint.Style.STROKE);pen.setStrokeJoin(Paint.Join.ROUND);pen.setStrokeWidth(1.7f);
    c.scale(getWidth()/36f,getHeight()/36f);
    for(int side:new int[]{1,-1}){
     c.save();c.scale(side,1,18,18);Path a=new Path();a.moveTo(18,10);a.quadTo(12,5,3,7);a.lineTo(3,27);a.quadTo(12,25,18,30);a.close();c.drawPath(a,pen);
     for(int i=0;i<3;i++){Path l=new Path();l.moveTo(7,12+i*4);l.quadTo(11,12+i*4,14,14+i*4);c.drawPath(l,pen);}c.restore();
    }
   }
  };
  panel.addView(book,dp(33),dp(33));
  TextView title=label(panel,"افتح المصحف",19,white);title.setMinHeight(dp(46));
  TextView marker=new TextView(this);marker.setText("ص "+Reader.ar(page)+"   ‹");marker.setTextSize(16);marker.setTextColor(mint);panel.addView(marker);
  panel.setOnClickListener(v->openBook());title.setOnClickListener(v->openBook());
 }
 void brandHeader(){
  LinearLayout head=line(root,true);
  head.addView(new Brand.Mark(this),dp(36),dp(36));
  TextView name=label(head,"سَحَر",25,gold);
  name.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);name.setPadding(dp(3),0,dp(8),0);
  TextView date=label(head,season.date(),14,muted);date.setLayoutParams(new LinearLayout.LayoutParams(-2,dp(48)));
  Shell.press(date,bg,this::calendar);Shell.tool(head,"gear","الإعدادات",mint,()->{stage=2;draw();});
 }
 void tile(LinearLayout row,String s,String icon,Runnable fn){
  TextView v=label(row,s,14,white);v.setMinHeight(dp(82));v.setTypeface(Typeface.DEFAULT_BOLD);
  Glyph.add(v,icon,mint,25,true);Shell.press(v,card,fn);
 }
 void shortcuts(){
  LinearLayout links=line(root,true);
  tile(links,"رسالة اليوم","mail",()->startActivity(new Intent(this,Wird.class).putExtra("screen",10)));
  tile(links,season.group(),"friends",()->startActivity(new Intent(this,Circle.class)));
 }
 void heading(String title){
  LinearLayout head=line(root,true);Shell.tool(head,"back","رجوع",mint,this::backHome);
  label(head,title,21,gold);head.addView(new Space(this),dp(48),1);
 }
 void home(){
  brandHeader();
  root.addView(new Landscape(this,season.kind),-1,dp(90));
  prayer.card();
  bookLink();
  TextView heading=label(root,season.kind==0?"اضبط منبّهك":Season.greeting[season.kind],18,gold);
  heading.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
  int primary=season.ramadan()?0:season.first()?5:1;
  TextView alarm=label(root,primary==0?"صحّيني للسحور":primary==5?"منبّه صلاة العيد":"صحّيني للفجر",18,bg);
  alarm.setPadding(dp(16),dp(10),dp(16),dp(10));alarm.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
  alarm.setMinHeight(dp(56));Glyph.add(alarm,"alarm",bg,25,false);Shell.press(alarm,mint,()->start(primary));
  LinearLayout other=line(root,true);
  if(primary!=1)tile(other,"الفجر","sun",()->start(1));
  tile(other,"وقت محدد","clock",()->start(4));
  tile(other,"القيام","moon",()->start(2));tile(other,"قيلولة","sleep",()->start(3));
  if(primary==1)tile(other,"السحور","sun",()->start(0));
  View divider=new View(this);divider.setBackgroundColor(Shell.blend(bg,muted,.18f));LinearLayout.LayoutParams margins=new LinearLayout.LayoutParams(-1,dp(1));margins.setMargins(dp(6),dp(7),dp(6),dp(7));root.addView(divider,margins);
  shortcuts();
 }
 void calendar(){
  String[] options=new String[3];
  for(int i=0;i<3;i++)options[i]=OnlineDate.forDay(this,OnlineDate.current(),i-1).date()+"   •   "+new String[]{"تأخير يوم","أم القرى","تقديم يوم"}[i];
  int[] selected={p.getInt("hijriOffset",0)+1};
  new AlertDialog.Builder(this).setTitle("التاريخ الهجري").setSingleChoiceItems(options,selected[0],(d,i)->selected[0]=i)
   .setPositiveButton("حفظ",(d,i)->{p.edit().putInt("hijriOffset",selected[0]-1).apply();draw();note("يتغيّر المظهر تلقائيًا دون تغيير مواعيد المنبّه");})
   .setNegativeButton("رجوع",null).show();
 }
 void wizard(){
  heading((editing?"تعديل منبّه ":"منبّه ")+names[mode]);
  if(mode==5)label(root,"اختر وقت الاستيقاظ المناسب لصلاة العيد في منطقتك.",15,muted);
  boolean relative=mode==0||mode==2;
  if(relative){
   LinearLayout row=line(root,true);
   btn(row,"قبل الفجر",direct?card:mint,()->{direct=false;draw();});
   btn(row,"ساعة محددة",direct?mint:card,()->{direct=true;draw();});
  }
  if(mode==1)btn(root,"صوت الفجر • "+Tones.names[Tones.selected(p)],card,()->Tones.show(this));
  if(mode!=3){
   boolean missing=direct?dh<0:h<0;
   label(root,direct?"متى تريد أن تستيقظ؟":"متى يؤذّن الفجر في مدينتك؟",17,white);
   String selected=missing?"":LocalTime.of(direct?dh:h,direct?dm:m).format(DateTimeFormatter.ofPattern("hh:mm a",new Locale("ar","YE")));
   btn(root,missing?(direct?"اختر ساعة الاستيقاظ":"أدخل وقت أذان الفجر"):selected+"   •   تغيير الوقت",missing?mint:card,this::pick);
   if(!direct)label(root,"خذ وقت الفجر القادم من تقويم مدينتك.",14,muted);
   if(missing){return;}
  }
  if(!direct&&mode!=1){
   label(root,mode==3?"كم دقيقة تحب تنام؟":"قبل الفجر بكم دقيقة؟",17,white);
   LinearLayout row=line(root,true);
   for(int n:mode==3?new int[]{15,20,30,60}:mode==2?new int[]{45,60,90,120}:new int[]{15,30,45,60})
    btn(row,""+n,n==lead?gold:card,()->{lead=n;p.edit().putInt("duration"+mode,n).apply();save();draw();});
  }
  long time=target();
  if(time>0){
   if(relative&&!direct){
    CheckBox both=new CheckBox(this);both.setText("نبّهني مرة ثانية عند الفجر");both.setTextColor(white);both.setMinHeight(dp(48));both.setChecked(pair);
    both.setOnCheckedChangeListener((v,on)->{pair=on;p.edit().putBoolean("pair",on).apply();});root.addView(both);
   }
   label(root,"موعد الرنين   •   "+when(time),15,muted);
   label(root,hour(time),29,white);
   btn(root,editing?"حفظ الموعد الجديد":"تفعيل المنبّه",mint,()->{
    long newTime=target();if(mode!=3&&newTime!=time){draw();note("تغيّر الموعد، راجعه قبل التفعيل");return;}
    launchAlarm(newTime,names[mode],relative&&!direct);
   });
   label(root,"لمرة واحدة حسب توقيت جهازك",14,muted);
  }else label(root,"فات الموعد. اختر مدة أقصر أو غيّر الساعة.",17,gold);
  
 }
 static final String DEVELOPER_PHONE="+967 778 942 923";
 void contactDeveloper(){
  Uri chat=Uri.parse("https://wa.me/"+DEVELOPER_PHONE.replaceAll("[^0-9]",""));
  for(String app:new String[]{"com.whatsapp","com.whatsapp.w4b",null}){
   try{
    startActivity(new Intent(Intent.ACTION_VIEW,chat).setPackage(app));return;
   }catch(ActivityNotFoundException|SecurityException ignored){}
  }
  note("تعذّر فتح واتساب. اضغط مطوّلًا على الرقم لنسخه.");
 }
 void about(){
  LinearLayout sheet=new LinearLayout(this);sheet.setOrientation(1);sheet.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
  sheet.setGravity(Gravity.CENTER);sheet.setPadding(dp(18),dp(18),dp(18),dp(12));sheet.setBackgroundColor(bg);
  sheet.addView(new Landscape(this,season.kind),-1,dp(91));
  label(sheet,"سَحَر  •  V.0.30.1",21,gold);
  label(sheet,"تم تطوير التطبيق بواسطة",15,muted);
  label(sheet,"Eng. Abdullah Bin Mahry",19,white).setTextDirection(View.TEXT_DIRECTION_LTR);
  TextView phone=label(sheet,DEVELOPER_PHONE,19,mint);
  phone.setTextDirection(View.TEXT_DIRECTION_LTR);phone.setMinHeight(dp(48));
  phone.setContentDescription("فتح محادثة واتساب مع المطوّر "+DEVELOPER_PHONE);
  Shell.press(phone,card,this::contactDeveloper);
  phone.setOnLongClickListener(v->{
   getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("سَحَر",DEVELOPER_PHONE));
   if(Build.VERSION.SDK_INT<33)note("تم نسخ الرقم");return true;
  });
  TextView hint=label(sheet,"اضغط على الرقم للتواصل عبر واتساب",14,mint);
  hint.setOnClickListener(v->contactDeveloper());
  label(sheet,"مواقيت المنبّه حسب ساعة الجهاز. التاريخ الهجري حسب أم القرى مع إمكانية تصحيح يوم واحد.",14,muted);
  ScrollView holder=new ScrollView(this);holder.addView(sheet);
  new AlertDialog.Builder(this).setView(holder).setNeutralButton("المصادر والتراخيص",(d,i)->sources()).setPositiveButton("إغلاق",null).show();
 }
 void sources(){new AlertDialog.Builder(this).setTitle("مصادر المصحف").setMessage("النص العثماني 1.1 • © 2007–2026 Tanzil Project • CC BY 3.0\nhttps://tanzil.net\nترقيم الصفحات والتفسير الميسّر من Al Quran Cloud\nالتلاوة من EveryAyah وMP3Quran\nخط أميري قرآن • OFL\nالتقويم الهجري • AlAdhan / Umm al-Qura\nرسالة اليوم • صحيح البخاري والآثار الواردة فيه. تظهر مراجع الأقوال في «عن الرسالة».").setPositiveButton("فتح تنزيل",(d,i)->{try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://tanzil.net")));}catch(Exception ignored){}}).setNegativeButton("إغلاق",null).show();
 }
 void settings(){
  heading("إعدادات سَحَر");
  label(root,"مظهر التطبيق",17,white);
  LinearLayout modes=line(root,true);
  btn(modes,"فاتح",season.light?mint:card,()->Season.switchTo(this,true));
  btn(modes,"داكن",season.light?card:mint,()->Season.switchTo(this,false));
  btn(root,"مواقيت الصلاة وإشعاراتها",card,()->{stage=3;draw();});
  btn(root,"تذكيرات الأذكار",card,()->startActivity(new Intent(this,Wird.class).putExtra("screen",11)));
  btn(root,season.date()+"   •   تعديل التاريخ",card,this::calendar);
  label(root,OnlineDate.cached(this)?"تمت مزامنة تاريخ اليوم عبر الإنترنت":"تقويم الجهاز مؤقتًا • المزامنة تلقائية عند الاتصال",14,muted);
  btn(root,"صوت منبّه الفجر • "+Tones.names[Tones.selected(p)],card,()->Tones.show(this));
  CheckBox inside=new CheckBox(this);inside.setText("إيقاف المنبّه من داخل التطبيق فقط");inside.setTextColor(white);inside.setMinHeight(dp(52));inside.setChecked(p.getBoolean("insideOnly",false));inside.setOnCheckedChangeListener((v,on)->p.edit().putBoolean("insideOnly",on).apply());root.addView(inside);
  label(root,p.contains("audio")?"الصوت الحالي من ملفاتك":"نغمة المنبّه الافتراضية",17,white);
  btn(root,"اختيار تسجيل صوتي",card,()->{
   try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION),73);}
   catch(Exception e){note("تعذّر فتح الملفات");}
  });
  if(p.contains("audio"))link("استعادة صوت الجهاز",()->{forgetAudio();draw();});
  CheckBox cb=new CheckBox(this);cb.setText("إظهار خيار تأكيد ثانٍ بعد ٥ دقائق");cb.setTextColor(white);cb.setChecked(follow);cb.setMinHeight(dp(55));cb.setOnCheckedChangeListener((v,b)->{follow=b;save();p.edit().putBoolean("follow",b).apply();});root.addView(cb);
  if(Build.VERSION.SDK_INT>=34&&!getSystemService(NotificationManager.class).canUseFullScreenIntent()){
   btn(root,"السماح بعرض المنبّه على شاشة القفل",card,()->{
    try{startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,android.net.Uri.parse("package:"+getPackageName())));}
    catch(Exception e){note("راجع إذن إشعارات ملء الشاشة في إعدادات الجهاز");}
   });
  }
  if(seen==0){
   btn(root,"جرّب الرنين بعد ١٥ ثانية",mint,()->launchAlarm(System.currentTimeMillis()+15000,"تجربة",false));
   label(root,"التجربة لمرة واحدة. ارفع الصوت واختبر الرنين والشاشة مقفلة.",15,muted);
  }
  link("حول سَحَر",this::about);
  
 }
 void active(String name){
  brandHeader();prayer.card();
  if(season.kind!=0){root.addView(new Landscape(this,season.kind),-1,dp(88));label(root,Season.greeting[season.kind],19,gold);}
  label(root,Clock.allowed(this)?"منبّه "+name+" مفعّل":"فعّل إذن المنبّهات",22,mint);
  LinearLayout hero=line(root,false);hero.setBackground(box(card));
  label(hero,when(seen),16,muted);label(hero,hour(seen),38,gold);
  countdown=label(hero,"باقي على الرنين   "+Plan.remaining(seen-System.currentTimeMillis()),17,white);
  bookLink();
  if(secondSeen>0)label(root,"منبّه آخر للفجر   •   "+hour(secondSeen),17,white);
  if(!Clock.allowed(this))btn(root,"استعادة التفعيل",gold,()->{if(ready()){Clock.restore(this);draw();}});
  if(!name.equals("تجربة"))btn(root,season.group(),mint,()->startActivity(new Intent(this,Circle.class)));
  if(!name.equals("تجربة"))label(root,Team.joined(this)?"عرض الرفقة والفزعات":"فزعة متبادلة أو مجموعة أصدقاء",14,muted);
  if(!name.equals("تجربة")&&!Team.joined(this))link("إرسال رسالة عادية لصديق",()->share(FriendMessage.make(name,seen,ZoneId.systemDefault())));

  LinearLayout r=line(root,true);
  if(!name.equals("تجربة"))btn(r,"تعديل الموعد",card,()->{
   editing=true;editId=seen;mode=0;for(int i=0;i<names.length;i++)if(names[i].equals(name))mode=i;
   stage=1;direct=mode>=4||(mode==0||mode==2)&&p.getLong("limit",0)==0;
   ZonedDateTime z=Instant.ofEpochMilli(seen).atZone(ZoneId.systemDefault());
   dh=z.getHour();dm=z.getMinute();if(mode==1){h=dh;m=dm;}
   if(!direct&&(mode==0||mode==2)){pair=secondSeen>0;long limit=p.getLong("limit",0);ZonedDateTime f=Instant.ofEpochMilli(limit).atZone(ZoneId.systemDefault());h=f.getHour();m=f.getMinute();lead=(int)((limit-seen)/60000);if(lead<=0||lead%15!=0)lead=mode==0?45:90;}
   draw();
  });
  btn(r,"إلغاء المنبّه",card,()->{
   if(secondSeen==0){Team.cancel(this,seen);clear();return;}
   new AlertDialog.Builder(this).setTitle("أي موعد تريد إلغاءه؟").setItems(new String[]{name+" فقط","الفجر فقط","الموعدان معًا"},(d,i)->{
    if(i!=0)Clock.drop(this);if(i!=1){Team.cancel(this,seen);clear();}else draw();
   }).setNegativeButton("رجوع",null).show();
  });
  tile(line(root,true),"رسالة اليوم","mail",()->startActivity(new Intent(this,Wird.class).putExtra("screen",10)));
 }
 void wake(String name){
  label(root,ringing?"حان وقت الاستيقاظ":"انتهى الموعد دون تأكيد",22,gold);
  label(root,name,24,white);label(root,hour(seen),38,white);
  if(ringing)label(root,"يستمر الرنين حتى تؤكّد استيقاظك أو تختار الغفوة",15,muted);
  btn(root,"أنا صاحي",mint,()->{
   if(p.getLong("t",0)!=seen)return;Team.confirmed(this,seen);clear();startActivity(new Intent(this,Wird.class).putExtra("screen",3));
  });
  label(root,"ينتقل بك إلى ذِكر الاستيقاظ ووردك",14,muted);
  btn(root,"غفوة",card,()->new AlertDialog.Builder(this).setTitle("مدة الغفوة").setItems(new String[]{"دقيقة واحدة","٣ دقائق","٥ دقائق"},(d,i)->delay(1+i*2,name,p.getBoolean("follow",false))).show());
  if(p.getBoolean("follow",false))link("صحيت، ذكّرني بعد ٥ دقائق",()->delay(5,"صاحي ولا رجعت تنام؟",false));
  if(!ringing)link("تجاوز هذا الموعد",()->{Team.cancel(this,seen);clear();});
  if(secondSeen>0)label(root,"منبّه الفجر باقٍ عند "+hour(secondSeen),15,gold);
 }
 void draw(){
  theme(Season.today(this));((View)sc.getParent()).setBackgroundColor(bg);
  Shell.tabs(tabs,0,i->{if(i==0)backHome();else startActivity(new Intent(this,Wird.class).putExtra("screen",i==1?1:2));});
  prayer.timer=null;prayer.refreshAt=0;countdown=null;secondSeen=p.getLong("second",0);seen=p.getLong("t",0);ringing=Ring.active;
  boolean due=seen!=0&&seen<=System.currentTimeMillis();
  int wakeFlags=android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON;
  if(due&&ringing)getWindow().addFlags(wakeFlags);else getWindow().clearFlags(wakeFlags);
  if(due||ringing)hideLogo();
  if(due||editing&&editId!=seen){stage=0;editing=false;}
  root.removeAllViews();sc.scrollTo(0,0);tabs.setVisibility(due?View.GONE:View.VISIBLE);
  String name=p.getString("title","");
  if(due)wake(name);else if(stage==3)prayer.screen();else if(stage==2)settings();else if(stage==1)wizard();else if(seen!=0)active(name);else home();
 }
}
