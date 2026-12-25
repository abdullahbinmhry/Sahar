package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import org.json.*;
class Extras {
 final Wird w;final SharedPreferences p;
 Extras(Wird w){this.w=w;p=w.p;}
 void head(String title){w.text(w.root,title,23,w.gold);}
 void hint(String s){w.text(w.root,s,15,w.muted);}
 void button(String s,Runnable r){w.btn(w.root,s,w.card,r);}
 void share(String msg){w.startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,msg),"مشاركة"));}
 void wake(){
  head("الحمد لله على نعمة الاستيقاظ");
  TextView dhikr=w.text(w.root,"الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا، وَإِلَيْهِ النُّشُورُ",25,w.white);
  w.resumeButton();button("أذكار الاستيقاظ",()->{w.group=3;w.go(9);});button("أذكار الصباح",()->{w.group=0;w.go(9);});
  if(Team.joined(w))button(w.season.group()+" • تفقّد رفاقك",()->w.startActivity(new Intent(w,Circle.class)));
  else button("طمّن رفيقك",()->share("صحيت الحمد لله، شكرًا على الفزعة 🤍"));

 }
 Set<String> set(String k){return new HashSet<>(p.getStringSet(k,Collections.emptySet()));}
 boolean active(){return p.contains("end");}
 int goal(){return active()?p.getInt("planGoal",0):p.getInt("goal",5);}
 int count(){return active()?set("added").size():w.done.size();}
 void roll(){
  if(active()&&!w.day.equals(p.getString("planDay",""))){
   int left=604-set("finished").size();long days=p.getLong("end",0)-LocalDate.now().toEpochDay()+1;
   p.edit().putString("planDay",w.day).putInt("planGoal",Reading.target(left,days)).remove("added").apply();
  }
 }
 void progress(String id,boolean add){
  if(!active())return;
  Set<String> f=set("finished"),today=set("added");
  if(add){if(f.add(id))today.add(id);}else if(today.remove(id))f.remove(id);
  p.edit().putStringSet("finished",f).putStringSet("added",today).apply();
 }
 void split(){
  int n=goal(),read=count();if(n==0)return;
  String[] slots={"الفجر","الظهر","العصر","المغرب","العشاء"};
  LinearLayout l=w.row(w.root);
  for(int i=0;i<5;i++){
   int pages=Reading.share(n,i),k=Math.max(0,Math.min(read,pages));read-=pages;
   w.text(l,slots[i]+"\n"+(pages==0?"—":k+" / "+pages),14,pages>0&&k==pages?w.mint:w.white);
  }
  hint("توزيع مقترح بعد الصلوات • يُملأ بالترتيب مع كل صفحة تؤكدها");
 }
 void plan(){
  head("ختمتي");
  if(active()){
   Set<String> f=set("finished");int next=Reading.next(f);
   hint("حتى "+LocalDate.ofEpochDay(p.getLong("end",0))+"  •  "+f.size()+" من 604 صفحات");
   if(next>0){
    w.text(w.root,"هدف اليوم "+count()+" / "+goal(),21,w.mint);split();
    w.btn(w.root,"أول صفحة متبقية   •   "+next,w.mint,()->w.open(next));
    if(p.getLong("end",0)<LocalDate.now().toEpochDay())hint("انتهت المدة، يمكنك تمديدها مع الاحتفاظ بما أنجزت.");
    button("تعديل الأيام المتبقية",()->choose(true));
   }else head("أتممت الختمة، تقبّل الله منك");
   button("إنهاء الخطة والعودة للهدف العادي",()->new AlertDialog.Builder(w).setMessage("سيُحذف تقدّم هذه الختمة فقط.").setPositiveButton("إنهاء",(d,i)->{p.edit().remove("end").remove("planDay").remove("finished").remove("added").apply();w.go(0);}).setNegativeButton("رجوع",null).show());
  }else{
   hint("حدّد عدد الأيام بما فيها اليوم. تُقسّم الصفحات المتبقية من المصحف على الأيام المتبقية كل صباح. إذا فاتك يوم تتوزع صفحاته تلقائيًا.");
   hint("تبدأ الخطة من الفاتحة وتشمل الصفحات التي أكّدتها اليوم. لا تتكرر الصفحة في الختمة.");
   w.btn(w.root,"بدء خطة ختم القرآن",w.mint,()->choose(false));
  }
 }
 void choose(boolean keep){
  NumberPicker n=new NumberPicker(w);n.setMinValue(1);n.setMaxValue(365);n.setValue(30);
  new AlertDialog.Builder(w).setTitle("الأيام المتبقية مع اليوم").setView(n).setPositiveButton("حفظ",(d,i)->{
   n.clearFocus();Set<String> f=keep?set("finished"):new HashSet<>(w.done),added=keep?set("added"):new HashSet<>(w.done);
   p.edit().putLong("end",LocalDate.now().toEpochDay()+n.getValue()-1).putString("planDay",w.day)
    .putStringSet("finished",f).putStringSet("added",added).putInt("planGoal",Reading.target(604-f.size()+added.size(),n.getValue())).apply();w.render();
  }).setNegativeButton("رجوع",null).show();
 }
 void beads(){
  head("المسبحة");String[] choices={"سبحان الله","الحمد لله","الله أكبر","أستغفر الله","ذكر حرّ"};
  int at=p.getInt("beadType",0);String key="beads"+at;
  button(choices[at]+"   •   تغيير",()->new AlertDialog.Builder(w).setItems(choices,(d,i)->{p.edit().putInt("beadType",i).apply();w.render();}).show());
  TextView t=w.btn(w.root,""+p.getInt(key,0),w.mint,()->{});t.setTextSize(44);t.setMinHeight(w.dp(180));
  t.setOnClickListener(v->{int value=p.getInt(key,0)+1;p.edit().putInt(key,value).apply();t.setText(""+value);
   if(p.getBoolean("touch",false)){Vibrator vb=w.getSystemService(Vibrator.class);if(vb!=null&&vb.hasVibrator())vb.vibrate(VibrationEffect.createOneShot(20,VibrationEffect.DEFAULT_AMPLITUDE));}});
  hint("اضغط الرقم للتسبيح. لكل ذكر عدّاد مستقل يبقى محفوظًا.");
  CheckBox b=new CheckBox(w);b.setText("اهتزاز خفيف");b.setChecked(p.getBoolean("touch",false));b.setOnCheckedChangeListener((v,on)->p.edit().putBoolean("touch",on).apply());w.root.addView(b);
  button("تراجع",()->{p.edit().putInt(key,Math.max(0,p.getInt(key,0)-1)).apply();w.render();});
  button("تصفير هذا العدّاد",()->new AlertDialog.Builder(w).setMessage("تصفير العدّاد؟").setPositiveButton("نعم",(d,i)->{p.edit().remove(key).apply();w.render();}).setNegativeButton("رجوع",null).show());
 }
 JSONArray list(){try{return new JSONArray(p.getString("duas","[]"));}catch(Exception e){return new JSONArray();}}
 void edit(int at){
  JSONArray data=list();EditText e=new EditText(w);e.setHint("اكتب دعاءك هنا");e.setMinLines(3);if(at>=0)e.setText(data.optString(at));
  new AlertDialog.Builder(w).setTitle(at<0?"دعاء جديد":"تعديل الدعاء").setView(e).setPositiveButton("حفظ",(d,i)->{
   String s=e.getText().toString().trim();if(s.isEmpty())return;
   try{data.put(at<0?data.length():at,s);store(data);}catch(Exception ex){w.note("تعذّر الحفظ");}
  }).setNegativeButton("رجوع",null).show();
 }
 void store(JSONArray data){p.edit().putString("duas",data.toString()).apply();w.render();}
 void duas(){
  head("دعواتي");hint("تُحفظ على جهازك فقط. نص الدعاء لا يظهر في الإشعار.");
  w.btn(w.root,"إضافة دعاء",w.mint,()->edit(-1));
  long t=p.getLong("reminder",0);
  if(t>System.currentTimeMillis()){
   hint("موعد التذكير  "+Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM  HH:mm")));
   button("إلغاء التذكير",()->{Reminder.cancel(w);w.render();});
  }
  button(w.season.ramadan()?"تذكير قبل الإفطار بعشر دقائق":"تذكير قبل المغرب بعشر دقائق",this::remind);
  hint("لمرة واحدة حسب وقت المغرب الذي تُدخله. راجع توقيت مدينتك كل يوم.");
  JSONArray data=list();
  for(int j=0;j<data.length();j++){
   int at=j;w.text(w.root,data.optString(j),21,w.white);LinearLayout l=w.row(w.root);
   w.btn(l,"تعديل",w.card,()->edit(at));w.btn(l,"حذف",w.card,()->new AlertDialog.Builder(w).setMessage("حذف الدعاء؟").setPositiveButton("حذف",(d,i)->{data.remove(at);store(data);}).setNegativeButton("رجوع",null).show());
  }
 }
 void remind(){
  if(Build.VERSION.SDK_INT>=33&&w.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0){w.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},95);return;}
  if(!Reminder.allowed(w)){w.note("فعّل إشعارات الدعاء من إعدادات التطبيق");return;}
  TimePickerDialog picker=new TimePickerDialog(w,(v,h,m)->{
   long t=Plan.next(ZonedDateTime.now(),h,m,10);
   if(t<=0){w.note("فات موعد التذكير قبل المغرب");return;}
   String when=Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM  HH:mm"));
   new AlertDialog.Builder(w).setMessage("إشعار واحد في "+when+(Clock.allowed(w)?"":"\nقد يتأخر دون إذن المنبّهات الدقيقة")).setPositiveButton("تأكيد",(d,i)->{
    try{Reminder.set(w,t);w.render();}catch(Exception e){w.note("لم يتم ضبط التذكير");}
   }).setNegativeButton("رجوع",null).show();
  },18,0,true);picker.setTitle("حدّد وقت المغرب المحلي");picker.show();
 }
 void family(){
  head("ختمة العائلة");hint("قسّم الصفحات وشارك الخطة. حدّث الإنجاز هنا عند وصول تأكيد كل مشارك. لا توجد مزامنة تلقائية.");
  String raw=p.getString("family","");String[] names=raw.split("\n");Set<String> finished=set("familyDone");
  button(raw.isEmpty()?"إنشاء خطة مشتركة":"إعادة توزيع الصفحات",()->{
   EditText e=new EditText(w);e.setMinLines(4);e.setHint("اسم واحد في كل سطر");e.setText(raw);
   new AlertDialog.Builder(w).setTitle("من ٢ إلى ٣٠ مشاركًا").setMessage("الحفظ يعيد توزيع الصفحات ويصفّر تأكيدات العائلة.").setView(e).setPositiveButton("توزيع",(d,i)->{
    List<String> people=new ArrayList<>();for(String name:e.getText().toString().split("\n"))if(!name.trim().isEmpty())people.add(name.trim());
    if(people.size()<2||people.size()>30){w.note("أدخل من ٢ إلى ٣٠ اسمًا");return;}
    p.edit().putString("family",String.join("\n",people)).remove("familyDone").apply();w.render();
   }).setNegativeButton("رجوع",null).show();
  });
  if(raw.isEmpty())return;
  StringBuilder msg=new StringBuilder("ختمة العائلة • سَحَر\n");
  for(int i=0;i<names.length;i++)msg.append(part(names,i)).append("\n");
  msg.append("أرسل تأكيدك لمنظّم الختمة عند الانتهاء 🤍");
  w.btn(w.root,"مشاركة الخطة",w.mint,()->share(msg.toString()));hint(finished.size()+" من "+names.length+" أكّدوا الإتمام");
  for(int j=0;j<names.length;j++){
   int i=j;String key=""+i;boolean ok=finished.contains(key);
   w.text(w.root,part(names,i),18,ok?w.mint:w.white);LinearLayout l=w.row(w.root);
   w.btn(l,"افتح",w.card,()->w.open(Reading.start(i,names.length)));
   w.btn(l,"شارك",w.card,()->share("ختمة العائلة • "+part(names,i)));
   w.btn(l,ok?"تراجع":"تمّت",ok?w.gold:w.card,()->{if(ok)finished.remove(key);else finished.add(key);p.edit().putStringSet("familyDone",finished).apply();w.render();});
  }
  button("حذف خطة العائلة",()->new AlertDialog.Builder(w).setMessage("حذف الأسماء والتقدّم؟").setPositiveButton("حذف",(d,i)->{p.edit().remove("family").remove("familyDone").apply();w.render();}).setNegativeButton("رجوع",null).show());
 }
 String part(String[] a,int i){return a[i]+"  •  من ص "+Reading.start(i,a.length)+" إلى ص "+(Reading.start(i+1,a.length)-1);}
}
