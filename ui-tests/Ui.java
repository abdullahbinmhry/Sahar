package app.injaz.musahar;
import org.junit.*;import org.junit.runner.RunWith;
import org.robolectric.*;import org.robolectric.annotation.*;
import android.widget.*;import android.view.*;
import android.graphics.*;import java.io.*;
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,manifest=Config.NONE,qualifiers="ar-rSA-w360dp-h760dp-xhdpi")
public class Ui{
 @Test public void finder28()throws Exception{
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Wird w=Robolectric.buildActivity(Wird.class).setup().get();
  Finder f=new Finder(w);Assert.assertEquals(6236,f.d.all.size());Assert.assertEquals(240,f.d.quarters.size());Assert.assertEquals(30,f.d.parts.size());
  f.filter("الك");Assert.assertEquals(3,f.chapterHits);
  f.filter("سورة الكهف");Assert.assertEquals(1,f.chapterHits);Finder.Item kahf=f.rows.get(0);Assert.assertEquals(293,kahf.page);
  f.jump(kahf);View body=(View)w.nav.getParent();shot(body,"reader293");Assert.assertTrue(w.readerUI.heading.getText().toString().contains("الكهف"));
  String shared=w.readerUI.verseText(kahf.pos);Assert.assertTrue(shared.contains("الكهف"));Assert.assertFalse(shared.contains("بِسْمِ"));
  w.readerUI.send(kahf.pos);android.content.Intent chooser=Shadows.shadowOf(w).getNextStartedActivity();
  android.content.Intent msg=chooser.getParcelableExtra(android.content.Intent.EXTRA_INTENT);Assert.assertEquals("text/plain",msg.getType());Assert.assertEquals(shared,msg.getStringExtra(android.content.Intent.EXTRA_TEXT));
  f.filter("١٨:١٠");Assert.assertEquals(1,f.rows.size());Assert.assertEquals(294,f.rows.get(0).page);
  f.filter("الكهف 10");Assert.assertEquals(10,f.rows.get(0).v.a);
  f.filter("إذْ أَوَى الْفِتْيَةُ");Assert.assertEquals(10,f.rows.get(0).v.a);
  f.jump(f.rows.get(0));shot(body,"reader294");w.readerUI.toggle();shot(body,"quiet28");Assert.assertEquals(View.GONE,w.dock.getVisibility());w.readerUI.toggle();
  f.show(false);shot((View)f.list.getParent(),"index28");f.input.setText("الك");Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();shot((View)f.list.getParent(),"search28");Assert.assertEquals(0,f.list.getFirstVisiblePosition());f.dialog.dismiss();
  for(Finder.Item r:f.d.all)Assert.assertEquals(r.juz,Finder.juz(w,r.v));
  f.filter("ذلك الكتاب لا ريب فيه");Assert.assertEquals(2,f.rows.get(0).v.s);
  f.filter("الْكِتَٰبَ");Assert.assertFalse(f.rows.isEmpty());
  w.open(293);shot(body,"before293");Assert.assertTrue(w.readerUI.heading.getText().toString().contains("الإسراء"));w.scroll.fullScroll(View.FOCUS_DOWN);w.scroll.scrollTo(0,100000);
  Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();w.scroll.scrollTo(0,0);w.scroll.scrollTo(0,100000);shot(body,"transition28");Assert.assertTrue(w.readerUI.heading.getText().toString().contains("الكهف"));
 }
 @Test public void balanced29()throws Exception{
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  int[] freq=new int[9];java.time.LocalDate day=java.time.LocalDate.of(2026,12,25);
  java.util.List<java.util.List<String>> groups=Messages.library(app);
  Assert.assertEquals(30,groups.get(0).size());Assert.assertEquals(50,groups.get(1).size());Assert.assertEquals(10,groups.get(2).size());
  Assert.assertEquals(100,groups.get(4).size());
  Assert.assertEquals(100,new java.util.HashSet<>(groups.get(4)).size());
  Assert.assertEquals(50,groups.get(8).size());
  for(int i=0;i<365;i++){
   Season s=Season.at(day.plusDays(i),0);String line=Messages.auto(app,s);
   freq[Messages.group(line)]++;
   if(s.local.getDayOfWeek()==java.time.DayOfWeek.FRIDAY)Assert.assertTrue(Daily.suggestions(s).contains(line));
  }
  System.out.println("365 days "+java.util.Arrays.toString(freq));
  for(int f:freq)Assert.assertTrue(f>15&&f<130);
 }
 @Test public void contextual27()throws Exception{
  RuntimeEnvironment.getApplication().getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Wird w=Robolectric.buildActivity(Wird.class).setup().get();
  java.time.LocalDate friday=java.time.LocalDate.of(2026,12,25);
  Season both=new Season(friday,1448,7,15);
  Assert.assertTrue(Daily.topic(both).contains("الجمعة"));Assert.assertTrue(Daily.topic(both).contains("رجب"));
  Assert.assertTrue(Daily.suggestions(both).size()>=16);
  for(int m=1;m<=12;m++)for(int d=1;d<=30;d++)for(String l:Daily.suggestions(new Season(friday.plusDays(d),1448,m,d))){
   if(l.startsWith("Q"))Assert.assertTrue(Messages.library(w).get(4).contains(l));Daily.Entry e=new Daily.Entry(l,w.book);Assert.assertFalse(e.body.isEmpty());
  }
  java.time.LocalDate date=OnlineDate.current();
  Daily.pick(w,date,"W\t\t\tاختيار المستخدم");
  Assert.assertEquals("اختيار المستخدم",Daily.selected(w,w.book,date).body);
  Assert.assertNotEquals("اختيار المستخدم",Daily.selected(w,w.book,date.plusDays(1)).body);
  w.go(10);find(w.root,"تغيير الرسالة").performClick();
  Messages dialog=(Messages)org.robolectric.shadows.ShadowDialog.getLatestDialog();
  Assert.assertNotNull(dialog);shot(dialog.root,"categories29");
  Assert.assertEquals(100,new Messages(w,both).groups.get(4).size());
  for(int i=0;i<9;i++){
   dialog.open(i);Assert.assertTrue(dialog.visible.size()>=8);
   for(String line:dialog.visible){Assert.assertEquals(i,Messages.group(line));Daily.Entry e=new Daily.Entry(line,w.book);
    if(i==4)Assert.assertEquals(1,e.verses.size());
    if(i==8)Assert.assertTrue(dialog.groups.get(4).contains("Q\t"+e.surah+"\t"+e.ayah+"\t"));
   }
   if(i==8)shot(dialog.root,"reflections30");
   if(i<3)shot(dialog.root,"quotes29"+i);
   if(i==2){
    EditText field=(EditText)((ViewGroup)dialog.root.getChildAt(1)).getChildAt(1);
    field.setText("النووي");Assert.assertTrue(dialog.visible.size()>0);for(String row:dialog.visible)Assert.assertTrue(row.contains("النووي"));
   }
   dialog.onBackPressed();
  }
  dialog.open(0);View item=dialog.adapter.getView(0,null,dialog.list);
  find(item,"اختيار لليوم").performClick();shot((View)w.nav.getParent(),"daily29");
  Assert.assertNotEquals("اختيار المستخدم",Daily.selected(w,w.book,date).body);
  Daily.pick(w,date,"Q\t62\t9\t");
  Assert.assertFalse(Daily.selected(w,w.book,date).title.contains("الجمعة"));
  Daily.pick(w,date,dialog.groups.get(8).get(49));w.render();
  find(w.root,"اقرأ الآية في المصحف").performClick();
  Book.Verse target=w.book.pages.get(w.page).get(w.readerUI.selected);
  Assert.assertEquals(94,target.s);Assert.assertEquals(5,target.a);
  Assert.assertFalse(Ruqyah.document().contains("عيادة المريض"));
  for(int i=0;i<22;i++)Assert.assertEquals(i<17?"ruqya":"supp"+i,Ruqyah.raw(i));
 }
 @Test public void prayers24()throws Exception{
  android.app.Application app=RuntimeEnvironment.getApplication();app.getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  Main a=Robolectric.buildActivity(Main.class).setup().get();
  android.location.Location l=new android.location.Location("gps");l.setLatitude(15.944);l.setLongitude(48.788);
  Prayers.prefs(a).edit().putInt("method",0).apply();a.prayer.onLocationChanged(l);
  Assert.assertEquals("اليمن • سيئون",a.prayer.displayArea());Assert.assertEquals(5,Tones.names.length);Assert.assertEquals(1,Tones.selected(a.p));
  java.time.LocalDate date=java.time.LocalDate.of(2026,12,24);
  long[] t=Prayers.times(a,date);int[] expected={292,704,896,1040,1112};
  for(int i=0;i<5;i++){
   java.time.LocalTime h=java.time.Instant.ofEpochMilli(t[i]).atZone(java.time.ZoneId.of("Asia/Aden")).toLocalTime();
   System.out.println(Prayers.names[i]+" "+h);
   Assert.assertTrue(Math.abs(h.toSecondOfDay()/60-expected[i])<=2);
   Assert.assertEquals(i,Prayers.next(a,t[i]-1000).i);
   Assert.assertEquals((i+1)%5,Prayers.next(a,t[i]).i);
  }
  Assert.assertEquals(Prayers.times(a,date.plusDays(1))[0],Prayers.next(a,t[4]).at);
  Shadows.shadowOf(app).grantPermissions("android.permission.POST_NOTIFICATIONS");
  org.robolectric.shadows.ShadowNotificationManager nm=Shadows.shadowOf(a.getSystemService(android.app.NotificationManager.class));nm.setNotificationsEnabled(true);
  Shadows.shadowOf(Clock.mgr(a)).setCanScheduleExactAlarms(true);a.prayer.enable();
  Assert.assertTrue(Prayers.prefs(a).getLong("due",0)>System.currentTimeMillis());
  Prayers.prefs(a).edit().putLong("due",System.currentTimeMillis()-500).putInt("index",1).apply();
  new Prayers().onReceive(a,new android.content.Intent());Assert.assertNotNull(nm.getNotification(Prayers.ID));
  Assert.assertTrue(Prayers.prefs(a).getLong("due",0)>System.currentTimeMillis());
  Assert.assertEquals(android.text.format.DateFormat.getTimeFormat(a).format(new java.util.Date(t[0])),a.hour(t[0]));
  Assert.assertTrue(a.prayer.deviceTime.getText().toString().contains("الآن"));
  View body=(View)a.sc.getParent();shot(body,"home24");a.stage=3;a.draw();shot(body,"prayers25");a.stage=2;a.draw();shot(body,"settings24");
 }
 public static class SilentRing extends Ring{boolean play(android.net.Uri uri){return true;}}
 @Test public void continuousRing26(){
  SilentRing r=Robolectric.buildService(SilentRing.class).create().get();
  long t=System.currentTimeMillis()-100,second=t+3600000;
  Clock.pref(r).edit().putLong("t",t).putLong("second",second).putString("title","السحور").putBoolean("insideOnly",false).commit();
  android.content.Intent alarm=new android.content.Intent().putExtra("t",t);
  Assert.assertEquals(android.app.Service.START_REDELIVER_INTENT,r.onStartCommand(alarm,0,1));
  Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(15,java.util.concurrent.TimeUnit.MINUTES);
  Assert.assertFalse(Shadows.shadowOf(r).isStoppedBySelf());
  Assert.assertTrue(Ring.active);
  Assert.assertEquals(t,Clock.pref(r).getLong("t",0));
  r.onStartCommand(new android.content.Intent().setAction("stop").putExtra("t",t),0,2);
  Assert.assertEquals(second,Clock.pref(r).getLong("t",0));r.onDestroy();
  Assert.assertFalse(Ring.active);
  SilentRing old=Robolectric.buildService(SilentRing.class).create().get();
  old.onStartCommand(alarm,0,3);Assert.assertFalse(Ring.active);old.onDestroy();
 }
 @Test public void ring24()throws Exception{
  SilentRing r=Robolectric.buildService(SilentRing.class).create().get();long t=System.currentTimeMillis()-50;
  for(boolean inside:new boolean[]{false,true}){
   Clock.pref(r).edit().putLong("t",t).putString("title","الفجر").putBoolean("insideOnly",inside).apply();
   r.onStartCommand(new android.content.Intent().putExtra("t",t),0,1);
   android.app.Notification n=Shadows.shadowOf(r).getLastForegroundNotification();Assert.assertNotNull(n.contentIntent);
   Assert.assertEquals(inside?0:2,n.actions==null?0:n.actions.length);
  }
  r.onStartCommand(new android.content.Intent().setAction("stop").putExtra("t",t),0,2);Assert.assertEquals(t,Clock.pref(r).getLong("t",0));r.onDestroy();
 }
 @Test public void ruqyah24()throws Exception{
  android.app.Application app=RuntimeEnvironment.getApplication();app.getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  Wird w=Robolectric.buildActivity(Wird.class).setup().get();w.go(2);find(w.root,"الرقية الشرعية").performClick();Assert.assertEquals(12,w.tab);shot((View)w.nav.getParent(),"ruqyah25");
  Assert.assertEquals(60,Ruqyah.document().split("﴿",-1).length-1);Assert.assertEquals(17,Ruqyah.marks.length);find(w.root,"تشغيل الرقية").performClick();Assert.assertTrue(Shadows.shadowOf(w).getNextStartedService().getBooleanExtra("full",false));find(w.root,"الأدعية").performClick();shot((View)w.nav.getParent(),"duas25");find(w.root,"▶  الاستماع للشرح والدعاءين").performClick();Assert.assertEquals(21,Shadows.shadowOf(w).getNextStartedService().getIntExtra("clip",0));
  find(w.root,"حفظ صوت الآيات").performClick();Assert.assertEquals("audio/mpeg",Shadows.shadowOf(w).getNextStartedActivity().getType());
  find(w.root,"حفظ نص الآيات").performClick();Assert.assertEquals("text/plain",Shadows.shadowOf(w).getNextStartedActivity().getType());
  find(w.root,"قرّاء آخرون").performClick();
  int prev=1;for(int s:Ruqyah.chapters){
   if(s!=1){Assert.assertEquals(s,Ruqyah.step(prev,1));Assert.assertEquals(prev,Ruqyah.step(s,-1));}prev=s;
   for(int r=0;r<16;r++)Assert.assertTrue(AudioStore.has(r,s));
   AudioStore.folder(w,0).mkdirs();try(FileOutputStream out=new FileOutputStream(AudioStore.file(w,0,s))){out.write(new byte[8192]);}
  }
  Assert.assertEquals(4,Ruqyah.saved(w,0));find(w.root,"استمع للرقية").performClick();
  android.content.Intent i=Shadows.shadowOf(w).getNextStartedService();Assert.assertTrue(i.getBooleanExtra("local",false));Assert.assertTrue(i.getBooleanExtra("ruqyah",false));
  w.onBackPressed();Assert.assertEquals(2,w.tab);
 }
 @Test public void catalog23()throws Exception{
  android.app.Application app=RuntimeEnvironment.getApplication();app.getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  Wird w=Robolectric.buildActivity(Wird.class).setup().get();int[] lengths=new int[115];
  for(java.util.List<Book.Verse> page:Wird.book.pages)for(Book.Verse v:page)lengths[v.s]++;
  Assert.assertEquals(16,AudioStore.names.length);
  for(int r=0;r<16;r++){
   int[][] times=AudioStore.timing(w,r);int included=0;
   for(int s=1;s<=114;s++){
    if(!AudioStore.has(r,s)){Assert.assertEquals(0,times[s].length);continue;}
    included++;Assert.assertEquals(lengths[s],times[s].length);
    for(int k=0;k<times[s].length;k++)Assert.assertEquals(k+1,Playback.verseAt(times[s],times[s][k]));
   }
   Assert.assertEquals(AudioStore.total(r),included);
  }
  Assert.assertFalse(AudioStore.has(14,2));Assert.assertTrue(AudioStore.url(6,1).contains("/r3/"));
  w.open(1);w.listen.selected=6;w.listen.play(0,true);Assert.assertEquals(null,Shadows.shadowOf(w).getNextStartedService());
  w.listen.play(0);android.content.Intent play=Shadows.shadowOf(w).getNextStartedService();Assert.assertEquals(6,play.getIntExtra("reader",-1));
  w.listen.choose();android.app.AlertDialog choices=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();Assert.assertEquals(16,choices.getListView().getCount());choices.dismiss();
  AudioPanel panel=new AudioPanel(w,14);panel.show();shot(panel.box,"panel23");panel.dialog.dismiss();
  w.open(118);shot((View)w.nav.getParent(),"reader23");
 }
 @Test public void service23()throws Exception{
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  org.robolectric.android.controller.ActivityController<Wird> ctrl=Robolectric.buildActivity(Wird.class).setup();
  for(int s:new int[]{1,2,114}){
   org.robolectric.shadows.ShadowMediaPlayer.addMediaInfo(org.robolectric.shadows.util.DataSource.toDataSource(AudioStore.url(6,s)),new org.robolectric.shadows.ShadowMediaPlayer.MediaInfo(95000,1));
  }
  Playback p=Robolectric.buildService(Playback.class).create().get();
  p.onStartCommand(new android.content.Intent().setAction("open").putExtra("reader",6).putExtra("surah",1),0,1);
  Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50));
  Assert.assertFalse(p.closing);Assert.assertTrue(p.playing);Assert.assertTrue(p.session.isActive());
  android.app.Notification posted=Shadows.shadowOf(p).getLastForegroundNotification();Assert.assertEquals(4,posted.actions.length);
  ctrl.pause().stop();Assert.assertTrue(p.playing);
  p.onStartCommand(Shadows.shadowOf(posted.actions[1].actionIntent).getSavedIntent(),0,2);Assert.assertFalse(p.playing);
  p.onStartCommand(new android.content.Intent().setAction("play"),0,3);Assert.assertTrue(p.playing);
  p.complete();Assert.assertEquals(2,p.sura);Assert.assertEquals(6,p.reader);
  p.step(-1);Assert.assertEquals(1,p.sura);
  p.load(114,1);p.complete();Assert.assertTrue(p.closing);Assert.assertNull(Playback.live);
  p.onDestroy();
 }
 public static class FixtureService extends AudioStore{
  byte[] clip;int extra;
  java.net.HttpURLConnection openAudio(String url)throws IOException{
   return new java.net.HttpURLConnection(new java.net.URL(url)){
    public void connect(){}public void disconnect(){}public boolean usingProxy(){return false;}
    public int getResponseCode(){return 200;}public long getContentLengthLong(){return clip.length+extra;}
    public InputStream getInputStream(){return new ByteArrayInputStream(clip);}
   };
  }
  void verifyDuration(File tmp,int last)throws Exception{Assert.assertEquals(clip.length,tmp.length());}
 }
 @Test public void download22()throws Exception{
  FixtureService a=Robolectric.buildService(FixtureService.class).create().get();
  AudioStore.active=0;AudioStore.cancel=false;
  try{
   a.getSystemService(android.app.NotificationManager.class).createNotificationChannel(new android.app.NotificationChannel(AudioStore.CHANNEL,"Audio",2));
   for(int r=0;r<6;r++){
    File sample=new File(System.getProperty("audioDir","ui-tests"),AudioStore.ids[r]+".mp3");
    if(sample.isFile())a.clip=java.nio.file.Files.readAllBytes(sample.toPath());
    else{a.clip=new byte[10000];a.clip[0]='I';a.clip[1]='D';a.clip[2]='3';}
    a.extra=2500;
    try{a.download(r,1,0);Assert.fail("truncated");}catch(IOException expected){}
    Assert.assertEquals(0,AudioStore.count(a,r));Assert.assertFalse(new File(AudioStore.folder(a,r),"current.part").exists());
    a.extra=0;a.download(r,1,0);
    Assert.assertArrayEquals(a.clip,java.nio.file.Files.readAllBytes(new File(AudioStore.source(a,r,1)).toPath()));
    Assert.assertTrue(AudioStore.file(a,r,1).delete());
   }
  }finally{AudioStore.active=-1;}
 }
 @Test public void continuous22()throws Exception{
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();app.getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Wird w=Robolectric.buildActivity(Wird.class).setup().get();
  int[] lengths=new int[115];for(java.util.List<Book.Verse> page:Wird.book.pages)for(Book.Verse v:page)lengths[v.s]++;
  for(int r=0;r<6;r++){
   int[][] times=AudioStore.timing(w,r);int total=0;
   for(int s=1;s<=114;s++){
    Assert.assertEquals(lengths[s],times[s].length);total+=times[s].length;
    for(int j=1;j<times[s].length;j++)Assert.assertTrue(times[s][j]>times[s][j-1]);
   }
   Assert.assertEquals(6236,total);
   w.open(2);w.listen.selected=r;
   w.listen.followVerse(2,Playback.verseAt(times[2],times[2][1]));Assert.assertEquals(1,w.listen.current);
   w.listen.followVerse(2,Playback.verseAt(times[2],times[2][5]));Assert.assertEquals(3,w.page);Assert.assertEquals(6,w.listen.verse(w.listen.current).a);
   w.listen.stop();
  }
  w.open(118);shot((View)w.nav.getParent(),"audio22");
  AudioPanel panel=new AudioPanel(w,5);panel.show();shot(panel.box,"panel22");panel.dialog.dismiss();
  Assert.assertTrue(AudioStore.source(w,5,1).startsWith("https:"));
  Assert.assertFalse(AudioStore.header("<html>".getBytes()));Assert.assertTrue(AudioStore.header("ID3".getBytes()));
  File dir=AudioStore.folder(w,5);dir.mkdirs();
  File part=new File(dir,"current.part");
  try(FileOutputStream out=new FileOutputStream(part)){out.write(new byte[8192]);}
  Assert.assertEquals(0,AudioStore.count(w,5));Assert.assertTrue(part.renameTo(AudioStore.file(w,5,1)));
  Assert.assertTrue(AudioStore.source(w,5,1).startsWith("/"));Assert.assertTrue(AudioStore.source(w,4,1).startsWith("https:"));
  Assert.assertEquals(1,AudioStore.count(w,5));Assert.assertTrue(AudioStore.file(w,5,1).delete());
 }
 @Test public void alerts21() throws Exception{
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Shadows.shadowOf(app).grantPermissions("android.permission.POST_NOTIFICATIONS");
  org.robolectric.shadows.ShadowNotificationManager nm=Shadows.shadowOf(app.getSystemService(android.app.NotificationManager.class));nm.setNotificationsEnabled(true);
  Wird w=Robolectric.buildActivity(Wird.class).setup().get();w.go(2);find(w.root,"تذكيرات الأذكار").performClick();Assert.assertEquals(11,w.tab);
  Shadows.shadowOf(Clock.mgr(w)).setCanScheduleExactAlarms(true);
  for(int g=0;g<3;g++){Assert.assertEquals(-1,DhikrAlarm.minute(w,g));DhikrAlarm.save(w,g,DhikrAlarm.DEFAULT[g]);}
  DhikrAlarm.save(w,1,1070);Assert.assertEquals(360,DhikrAlarm.minute(w,0));Assert.assertEquals(1320,DhikrAlarm.minute(w,2));
  new DailyRestore().onReceive(w,new android.content.Intent());shot((View)w.nav.getParent(),"alerts21");
  for(int g=0;g<3;g++){
   Assert.assertTrue(DhikrAlarm.prefs(w).getLong("due"+g,0)>System.currentTimeMillis());
   DhikrAlarm.prefs(w).edit().putLong("due"+g,System.currentTimeMillis()-1).apply();
   new DhikrAlarm().onReceive(w,Shadows.shadowOf(DhikrAlarm.alarm(w,g)).getSavedIntent());
   Assert.assertTrue(DhikrAlarm.prefs(w).getLong("due"+g,0)>System.currentTimeMillis());
  }
  for(int g=0;g<3;g++){
   android.app.Notification posted=nm.getNotification(DhikrAlarm.BASE+g);Assert.assertNotNull(posted);
   android.content.Intent tap=Shadows.shadowOf(posted.contentIntent).getSavedIntent();
   Wird dest=Robolectric.buildActivity(Wird.class,tap).setup().get();Assert.assertEquals(9,dest.tab);Assert.assertEquals(g,dest.list.group);
   DhikrAlarm.cancel(w,g);Assert.assertNull(nm.getNotification(DhikrAlarm.BASE+g));Assert.assertEquals(-1,DhikrAlarm.minute(w,g));
  }
  Shadows.shadowOf(Clock.mgr(w)).setCanScheduleExactAlarms(false);DhikrAlarm.save(w,0,375);Assert.assertFalse(DhikrAlarm.restore(w,0));
  Shadows.shadowOf(app).denyPermissions("android.permission.POST_NOTIFICATIONS");Assert.assertFalse(DhikrAlarm.allowed(w));
 }
 @Test public void appearance21()throws Exception{
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();app.getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Main first=Robolectric.buildActivity(Main.class).setup().get();first.stage=2;first.draw();Assert.assertFalse(first.season.light);
  find(first.root,"فاتح").performClick();Assert.assertTrue(Season.light(app));
  Main a=Robolectric.buildActivity(Main.class).setup().get();Assert.assertTrue(a.season.light);View body=(View)a.sc.getParent();
  shot(body,"lightHome");a.stage=2;a.draw();shot(body,"lightSettings");
  Wird w=Robolectric.buildActivity(Wird.class).setup().get();View frame=(View)w.nav.getParent();w.open(118);shot(frame,"lightReader");w.go(2);shot(frame,"lightAzkar");
  w.go(11);for(int i=0;i<3;i++)DhikrAlarm.save(w,i,DhikrAlarm.DEFAULT[i]);shot(frame,"lightAlerts");
  find(a.root,"داكن").performClick();Assert.assertFalse(Season.light(app));
 }
 @Test public void adhkar20() throws Exception{
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Wird a=Robolectric.buildActivity(Wird.class).setup().get();View body=(View)a.nav.getParent();
  int[] totals={24,22,16,4};a.p.edit().putInt("count-0-0",17).apply();
  for(int g=0;g<4;g++){
   a.group=g;a.go(9);shot(body,"adhkar"+g);
   Assert.assertEquals(totals[g],a.list.entries.size());
   java.util.Set<String> ids=new java.util.HashSet<>();
   for(Adhkar.Entry e:a.list.entries){
    Assert.assertTrue(ids.add(e.key));Assert.assertFalse(e.body.isEmpty());Assert.assertTrue(e.goal>0);
    if(e.source==91)Assert.assertEquals(g==0?17:0,e.count());
    if(e.source==77)Assert.assertTrue(e.body.startsWith(g==0?"أَصْبَحْنَا":"أَمْسَيْنَا"));
    if(e.source==104)Assert.assertEquals(1,e.goal);
    if(e.source==110||e.source==4||e.source==101||e.source==99){
     Assert.assertEquals(e.source==110?30:e.source==4?11:e.source==101?2:15,e.body.chars().filter(v->v=='﴿').count());
     Assert.assertEquals(e.body.replaceAll("\\s",""),String.join("",e.parts).replaceAll("\\s",""));
     for(int k=0;k<e.parts.size();k++){
      Bitmap pic=new Cards.Card(a,e.titles.get(k),e.parts.get(k)).draw();Assert.assertEquals(1920,pic.getHeight());pic.recycle();
     }
    }
   }
   Adhkar.Entry first=a.list.entries.get(0);first.counter.performClick();Assert.assertEquals(1,first.count());first.undo.performClick();Assert.assertEquals(0,first.count());
   if(g==2){first.share();Assert.assertTrue(org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().isShowing());org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().dismiss();}
  }
  a.go(3);find(a.root,"أذكار الاستيقاظ").performClick();Assert.assertEquals(3,a.group);a.onBackPressed();Assert.assertEquals(3,a.tab);
 }
 @Test public void nav19()throws Exception{
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Wird a=Robolectric.buildActivity(Wird.class).setup().get();View body=(View)a.nav.getParent();
  a.open(118);a.readerUI.label.performClick();android.app.AlertDialog menu=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
  ListView list=menu.getListView();Assert.assertEquals("ياسر الدوسري",list.getItemAtPosition(5));list.performItemClick(null,5,5);
  Assert.assertEquals(5,a.p.getInt("reciter",-1));Assert.assertEquals(5,new Listen(a).selected);
  Assert.assertEquals("https://cdn.mp3quran.net/audio/yasser-dosari/r1/005.mp3",AudioStore.url(5,5));
  Assert.assertTrue(a.readerUI.label.getText().toString().contains("ياسر الدوسري"));shot(body,"yasser");
  for(int n:new int[]{4,5,6,7,8,9,10}){a.go(n);shot(body,"other"+n);a.nav.getChildAt(0).performClick();Assert.assertEquals(n==4||n==7||n==8?0:2,a.tab);}
 }
 @Test public void toolbar18() throws Exception{
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Wird a=Robolectric.buildActivity(Wird.class).setup().get();
  View body=(View)a.nav.getParent();a.size=33;a.open(118);shot(body,"toolbar18");
  Assert.assertEquals(5,a.bottom.getChildCount());Assert.assertEquals(1,a.root.getChildCount());
  a.scroll.scrollTo(0,420);int y=a.scroll.getScrollY();Assert.assertTrue(y>0);
  a.bottom.getChildAt(2).performClick();Assert.assertEquals(118,a.page);Assert.assertEquals(y,a.scroll.getScrollY());
  Assert.assertTrue(a.bottom.getChildAt(2).isSelected());Assert.assertTrue(a.p.getStringSet("done",null).contains("118"));
  shot(body,"saved18");
  a.bottom.getChildAt(1).performClick();Assert.assertEquals(119,a.page);Assert.assertFalse(a.readerUI.saveButton.isSelected());
  a.bottom.getChildAt(3).performClick();Assert.assertEquals(118,a.page);Assert.assertTrue(a.readerUI.saveButton.isSelected());
  a.bottom.getChildAt(2).performClick();Assert.assertFalse(a.done.contains("118"));
  a.open(1);Assert.assertFalse(a.bottom.getChildAt(3).isEnabled());
  a.open(604);Assert.assertFalse(a.bottom.getChildAt(1).isEnabled());
  a.size=21;a.open(118);shot(body,"clean18");a.bottom.getChildAt(2).performClick();shot(body,"checked18");
 }
 @Test public void reader17()throws Exception{
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Wird a=Robolectric.buildActivity(Wird.class).setup().get();View body=(View)a.nav.getParent();
  for(int size=21;size<=33;size+=3){
   a.size=size;a.open(118);shot(body,"page118-"+size);
   Reader.Passage t=a.readerUI.views[0];
   for(int width:new int[]{576,656,760}){
    t.measure(View.MeasureSpec.makeMeasureSpec(width,1073741824),0);
    float right=width;int row=-1;
    for(Reader.Passage.Word word:t.words){
     if(row!=word.row){row=word.row;right=width;}
     Assert.assertTrue(word.x>=0&&word.x+word.width*word.scale<=right+.1);right=word.x;
    }
   }
  }
  a.open(118);shot(body,"big17");
  Reader.Passage t=a.readerUI.views[0];Assert.assertTrue(t.isClickable());
  float x=t.words.get(0).x+2;
  t.dispatchTouchEvent(MotionEvent.obtain(1,1,0,x,30,0));
  t.dispatchTouchEvent(MotionEvent.obtain(1,50,1,x,30,0));
  Assert.assertNull(org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog());
  Assert.assertTrue(t.performLongClick());org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().dismiss();
  a.go(2);a.go(1);a.open(119);a.nav.getChildAt(a.nav.getChildCount()-1).performClick();Assert.assertEquals(2,a.tab);
  a.readerFrom=-1;a.tab=1;a.render();a.nav.getChildAt(a.nav.getChildCount()-1).performClick();Assert.assertTrue(a.isFinishing());
 }
 @Test public void daily16() throws Exception{
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  android.app.Application app=RuntimeEnvironment.getApplication();
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  Wird a=Robolectric.buildActivity(Wird.class).setup().get();
  java.util.HashSet<String> seen=new java.util.HashSet<>();
  for(int i=0;i<1000;i++){
   Daily.Entry entry=Daily.get(a,a.book,Daily.START.plusDays(i));Assert.assertTrue(seen.add(entry.body));Assert.assertFalse(entry.body.isEmpty());
   if(entry.verse!=null)Assert.assertFalse(entry.verses.isEmpty());
  }
  Assert.assertEquals(0,Daily.slot(Daily.START.plusDays(1000)));
  for(int index:new int[]{0,1,3,5,7,9,73,379}){
   Daily.Entry sample=Daily.get(a,a.book,Daily.START.plusDays(index));
   Bitmap img=new Cards.Card(a,sample.title,sample.body).draw();
   Assert.assertEquals(1920,img.getHeight());
   if(index==1)try(FileOutputStream out=new FileOutputStream("hadith16.png")){img.compress(Bitmap.CompressFormat.PNG,100,out);}
   img.recycle();
  }
  org.json.JSONArray rows=new org.json.JSONArray(new String(java.nio.file.Files.readAllBytes(new File("ui-tests/daily.json").toPath()),"UTF-8"));
  Daily.install(a,rows,java.time.LocalDate.now());
  Assert.assertEquals(rows.getJSONObject(5).getString("reflection"),Daily.get(a,a.book,Daily.START.plusDays(5)).body);
  rows.getJSONObject(1).put("reflection","هذا نص بديل لا يجوز أن يحل محل الحديث");
  try{Daily.install(a,rows,Daily.START);Assert.fail();}catch(IOException ok){}
  Assert.assertTrue(Daily.get(a,a.book,Daily.START.plusDays(1)).body.contains("يُؤْمِنُ"));
  java.time.ZonedDateTime now=java.time.ZonedDateTime.parse("2026-12-24T08:10:00+03:00");
  Assert.assertEquals(now.plusMinutes(5).toInstant().toEpochMilli(),DailyAlarm.nextTime(now,495,""));
  Assert.assertEquals(now.plusDays(1).minusMinutes(10).toInstant().toEpochMilli(),DailyAlarm.nextTime(now,480,""));
  Shadows.shadowOf(Clock.mgr(a)).setCanScheduleExactAlarms(true);
  Shadows.shadowOf(app).grantPermissions("android.permission.POST_NOTIFICATIONS");
  Shadows.shadowOf(a.getSystemService(android.app.NotificationManager.class)).setNotificationsEnabled(true);
  Daily.prefs(a).edit().putInt("minute",495).apply();Assert.assertTrue(DailyAlarm.restore(a));
  long t=Daily.prefs(a).getLong("due",0);Assert.assertTrue(t>System.currentTimeMillis());
  Daily.prefs(a).edit().putLong("due",System.currentTimeMillis()-1).apply();
  new DailyAlarm().onReceive(a,new android.content.Intent());
  org.robolectric.shadows.ShadowNotificationManager nm=Shadows.shadowOf(a.getSystemService(android.app.NotificationManager.class));
  for(int i=0;i<60&&nm.getNotification(DailyAlarm.CODE)==null;i++)Thread.sleep(25);
  android.app.Notification posted=nm.getNotification(DailyAlarm.CODE);Assert.assertNotNull(posted);
  Assert.assertEquals(Daily.selected(a,a.book,OnlineDate.current()).body,posted.extras.getCharSequence(android.app.Notification.EXTRA_TEXT).toString());
  Assert.assertEquals(10,Shadows.shadowOf(posted.contentIntent).getSavedIntent().getIntExtra("screen",-1));
  Assert.assertTrue(Daily.prefs(a).getLong("due",0)>System.currentTimeMillis());
  a.go(10);shot((View)a.nav.getParent(),"dailyEnabled");DailyAlarm.cancel(a);Assert.assertFalse(Daily.prefs(a).contains("minute"));
 }
 static void shot(View v,String name)throws Exception{
  v.measure(View.MeasureSpec.makeMeasureSpec(720,1073741824),View.MeasureSpec.makeMeasureSpec(1440,1073741824));v.layout(0,0,720,1440);
  Bitmap b=Bitmap.createBitmap(720,1440,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
  try(FileOutputStream os=new FileOutputStream(name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,os);}
 }
 static TextView find(View v,String s){
  if(v instanceof TextView&&((TextView)v).getText().toString().equals(s))return (TextView)v;
  if(v instanceof ViewGroup){ViewGroup l=(ViewGroup)v;for(int i=0;i<l.getChildCount();i++){TextView a=find(l.getChildAt(i),s);if(a!=null)return a;}}
  return null;
 }
 @Test public void home() throws Exception{
  RuntimeEnvironment.getApplication().getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  Main a=Robolectric.buildActivity(Main.class).setup().get();
  View body=(View)a.sc.getParent();shot(body,"home");
  ((ViewGroup)a.root.getChildAt(0)).getChildAt(3).performClick();Assert.assertEquals(2,a.stage);shot(body,"settings");a.onBackPressed();Assert.assertEquals(0,a.stage);
  Brand.Intro intro=new Brand.Intro(a);intro.frame(.15f);shot(intro,"start15");intro.frame(.65f);shot(intro,"intro15");
  intro.frame(1f);Assert.assertEquals(0f,intro.getAlpha(),0.001f);
  a.about();android.app.AlertDialog info=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
  View infoView=info.getWindow().getDecorView();Assert.assertNotNull(find(infoView,"Eng. Abdullah Bin Mahry"));
  Assert.assertNotNull(find(infoView,"+967 778 942 923"));shot(infoView,"about13");
  TextView phone=find(infoView,"+967 778 942 923");
  Assert.assertTrue(phone.performClick());
  android.content.Intent chat=Shadows.shadowOf(a).getNextStartedActivity();
  Assert.assertEquals(android.content.Intent.ACTION_VIEW,chat.getAction());
  Assert.assertEquals("com.whatsapp",chat.getPackage());
  Assert.assertEquals("https://wa.me/967778942923",chat.getDataString());
  Assert.assertTrue(phone.performLongClick());
  Assert.assertEquals("+967 778 942 923",a.getSystemService(android.content.ClipboardManager.class).getPrimaryClip().getItemAt(0).getText().toString());
  info.dismiss();
  find(a.root,"افتح المصحف").performClick();Assert.assertEquals(1,Shadows.shadowOf(a).getNextStartedActivity().getIntExtra("screen",-1));
  find(a.tabs,"القرآن").performClick();Assert.assertEquals(1,Shadows.shadowOf(a).getNextStartedActivity().getIntExtra("screen",-1));
  a.start(0);Assert.assertEquals(1,a.stage);Assert.assertNotNull(find(a.root,"أدخل وقت أذان الفجر"));
  a.h=5;a.m=10;a.draw();shot(body,"setup");
  find(a.root,"ساعة محددة").performClick();Assert.assertTrue(a.direct);a.dh=4;a.dm=32;a.draw();shot(body,"specific");
  a.backHome();find(a.root,"قيلولة").performClick();Assert.assertNotNull(find(a.root,"تفعيل المنبّه"));a.onBackPressed();
  find(a.root,"القيام").performClick();Assert.assertFalse(a.direct);a.onBackPressed();
  a.start(0);
  Shadows.shadowOf(Clock.mgr(a)).setCanScheduleExactAlarms(true);
  Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions("android.permission.POST_NOTIFICATIONS");
  a.getSystemService(android.media.AudioManager.class).setStreamVolume(android.media.AudioManager.STREAM_ALARM,4,0);
  Shadows.shadowOf(a.getSystemService(android.app.NotificationManager.class)).setNotificationsEnabled(true);
  System.out.println("perm="+a.checkSelfPermission("android.permission.POST_NOTIFICATIONS")+" enabled="+a.notifications()+" exact="+Clock.allowed(a));
  a.h=java.time.LocalTime.now().plusHours(3).getHour();a.m=10;a.draw();
  find(a.root,"تفعيل المنبّه").performClick();System.out.println("seen="+a.seen+" second="+a.secondSeen+" toast="+org.robolectric.shadows.ShadowToast.getTextOfLatestToast());Assert.assertTrue(a.seen>0);Assert.assertTrue(a.secondSeen>a.seen);
  shot(body,"active");find(a.root,"تعديل الموعد").performClick();a.onBackPressed();Assert.assertTrue(a.seen>0);
  a.intro=new Brand.Intro(a);a.addContentView(a.intro,new ViewGroup.LayoutParams(-1,-1));
  a.p.edit().putLong("t",System.currentTimeMillis()-1000).apply();a.draw();shot(body,"wake");Assert.assertNull(a.intro);
  find(a.root,"أنا صاحي").performClick();Assert.assertEquals("الفجر",a.p.getString("title",""));
 }

 @Test public void online()throws Exception{
  String response=new String(java.nio.file.Files.readAllBytes(new File("ui-tests/calendar.json").toPath()),"UTF-8");
  java.time.LocalDate at=java.time.LocalDate.of(2026,12,24);
  Season parsed=OnlineDate.parse(at,response);
  Assert.assertEquals(1448,parsed.year);Assert.assertEquals(7,parsed.month);Assert.assertEquals(15,parsed.day);
  try{OnlineDate.parse(at.plusDays(1),response);Assert.fail();}catch(IOException expected){}
  try{OnlineDate.parse(at,response.replace("UAQ","other"));Assert.fail();}catch(IOException expected){}
  Assert.assertEquals(Season.at(at,0).date(),OnlineDate.forDay(RuntimeEnvironment.getApplication(),at,0).date());
 }
 @Test public void seasonal() throws Exception{
  RuntimeEnvironment.getApplication().getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  Main a=Robolectric.buildActivity(Main.class).setup().get();
  View body=(View)a.sc.getParent();
  int[] counts=new int[4];boolean[] seen=new boolean[4];
  for(int i=0;i<365;i++){
   java.time.LocalDate date=java.time.LocalDate.of(2026,1,1).plusDays(i);
   Season s=Season.at(date,0);counts[s.kind]++;
   if(seen[s.kind])continue;seen[s.kind]=true;
   a.theme(s);body.setBackgroundColor(s.bg);a.root.removeAllViews();a.home();
   Assert.assertNotNull(find(a.root,s.first()?"منبّه صلاة العيد":s.ramadan()?"صحّيني للسحور":"صحّيني للفجر"));
   shot(body,"season"+s.kind);
   if(s.kind!=0)Assert.assertNotEquals(s.kind,Season.at(date,-1).kind);
   if(s.first()){find(a.root,"منبّه صلاة العيد").performClick();Assert.assertEquals(5,a.mode);Assert.assertTrue(a.direct);a.backHome();}
  }
  Assert.assertTrue(counts[1]==29||counts[1]==30);Assert.assertEquals(3,counts[2]);Assert.assertEquals(4,counts[3]);
  Assert.assertEquals(0,Season.pick(10,4));Assert.assertEquals(0,Season.pick(12,14));
  a.start(4);a.dh=7;a.dm=15;Assert.assertTrue(a.target()>System.currentTimeMillis());
 }
 @Test public void reading() throws Exception{
  RuntimeEnvironment.getApplication().getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  RuntimeEnvironment.getApplication().getAssets().getClass().getMethod("addAssetPath",String.class).invoke(RuntimeEnvironment.getApplication().getAssets(),new File("Musahar.apk").getCanonicalPath());
  OnlineDate.retryAt=Long.MAX_VALUE;Daily.next=Long.MAX_VALUE;
  Wird a=Robolectric.buildActivity(Wird.class).setup().get();Assert.assertNotNull(a.root);
  View body=(View)a.nav.getParent();shot(body,"quran");Assert.assertEquals(1,a.tab);Assert.assertNotNull(find(a.nav,"السور"));find(a.nav,"وردي").performClick();Assert.assertEquals(0,a.tab);shot(body,"goals");
  find(a.bottom,"القرآن").performClick();Assert.assertEquals(1,a.tab);
  a.open(596);
  int index=0;for(Book.Verse v:a.book.pages.get(596)){if(v.s==94&&v.a==5)break;index++;}
  for(int k=0;k<4;k++){
   a.theme(new Season(java.time.LocalDate.now(),1448,new int[]{7,9,10,12}[k],k==3?10:1));
   Bitmap sample=new Cards.Card(a,index).draw();
   Assert.assertEquals(Season.colors[k][0],sample.getPixel(50,600));
   try(FileOutputStream out=new FileOutputStream("ayah15-"+k+".png")){sample.compress(Bitmap.CompressFormat.PNG,100,out);}sample.recycle();
  }
  a.listen.selected=4;a.open(294);shot(body,"kahf");
  for(int n:new int[]{-1,-2,0}){Bitmap card=new Cards.Card(a,n).draw();try(FileOutputStream out=new FileOutputStream("card"+n+".png")){card.compress(Bitmap.CompressFormat.PNG,100,out);}card.recycle();}
  a.open(48); Assert.assertEquals(282,a.book.pages.get(48).get(0).a);Bitmap longVerse=new Cards.Card(a,0).draw();Assert.assertEquals(1920,longVerse.getHeight());longVerse.recycle();
  a.open(604);shot(body,"last");Assert.assertEquals(a.readerUI.views.length,a.book.pages.get(604).size());
  String[] titles={"حكمة اليوم","أذكار الصباح","تفسير سورة الشرح  •  الآية ٥","تفسير سورة البقرة  •  الآية ٢٨٢"};
  String[] texts={"من جميل الشكر أن تشرك غيرك في نعمة رزقك الله إياها.","سُبْحَانَ اللَّهِ وَبِحَمْدِهِ","فلا يثنك أذى أعدائك عن نشر الرسالة؛ فإن مع الضيق فرجًا، إن مع الضيق فرجًا.",new String(new char[160]).replace("\0","مثال طويل ")};
  for(int i=0;i<4;i++){
   Bitmap pic=new Cards.Card(a,titles[i],texts[i]).draw();
   Assert.assertTrue(pic.getHeight()==1920);Assert.assertEquals(1080,pic.getWidth());
   try(FileOutputStream out=new FileOutputStream("branded15-"+i+".png")){pic.compress(Bitmap.CompressFormat.PNG,100,out);}pic.recycle();
  }
  a.open(2);shot(body,"page");a.onBackPressed();Assert.assertEquals(0,a.tab);
  find(a.bottom,"الأذكار").performClick();find(a.bottom,"القرآن").performClick();Assert.assertEquals(1,a.tab);Assert.assertEquals(2,a.page);a.onBackPressed();
  find(a.bottom,"الأذكار").performClick();shot(body,"azkar");find(a.root,"رسالة اليوم").performClick();Assert.assertEquals(10,a.tab);shot(body,"message16");Assert.assertNotNull(find(a.root,"مشاركة كصورة"));a.onBackPressed();find(a.root,"أذكار النوم").performClick();Assert.assertEquals(9,a.tab);Assert.assertNotNull(a.root.findViewWithTag("share"));shot(body,"dhikr");
  a.onBackPressed();Assert.assertEquals(2,a.tab);a.go(3);shot(body,"woken");
 }


 org.json.JSONObject invoke(LocalRoom room,String op,String user,String name,long wake,String peer)throws Exception{
  org.json.JSONObject q=new org.json.JSONObject().put("op",op).put("device",user).put("nickname_in",name).put("wake",wake).put("peer",peer);
  return LocalRoom.transport(room.secret,q,java.net.InetAddress.getLoopbackAddress());
 }
 @Test public void notification()throws Exception{
  RuntimeEnvironment.getApplication().getApplicationInfo().flags|=android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
  android.app.Application c=RuntimeEnvironment.getApplication();
  Shadows.shadowOf(c).grantPermissions("android.permission.POST_NOTIFICATIONS");
  long t=System.currentTimeMillis()+60000;
  String a=java.util.UUID.randomUUID().toString(),b=java.util.UUID.randomUUID().toString();
  LocalRoom l=LocalRoom.create(java.net.InetAddress.getByName("192.168.0.17"),2);
  try(java.net.ServerSocket server=new java.net.ServerSocket(LocalRoom.PORT,5,java.net.InetAddress.getLoopbackAddress())){
   Thread host=new Thread(()->{while(!server.isClosed()){try(java.net.Socket sock=server.accept()){l.serve(sock);}catch(Exception ignored){}}});host.setDaemon(true);host.start();
   org.json.JSONObject r=invoke(l,"join",a,"عبدالله",t,null);
   org.json.JSONObject join=invoke(l,"join",b,"أحمد",t,null);
   Assert.assertEquals(2,join.getJSONArray("members").length());
   String id=join.getString("self");
   try{invoke(l,"join",java.util.UUID.randomUUID().toString(),"خالد",t,null);Assert.fail();}catch(IOException expected){Assert.assertEquals("room_full",expected.getMessage());}
   invoke(l,"confirm",a,"",t,null);
   try{invoke(l,"nudge",a,"",t,id);Assert.fail();}catch(IOException expected){Assert.assertEquals("not_due",expected.getMessage());}
   l.data.getJSONObject("people").getJSONObject(b).put("alarm",System.currentTimeMillis()-310000);
   org.json.JSONObject awake=invoke(l,"sync",a,"",t,null);
   android.app.NotificationManager nm=c.getSystemService(android.app.NotificationManager.class);
   Shadows.shadowOf(nm).setNotificationsEnabled(true);
   Watch.show(c,awake);
   Assert.assertEquals(1,nm.getActiveNotifications().length);
   System.out.println(nm.getActiveNotifications()[0].getNotification().extras.getString("android.text"));
   Watch.show(c,awake);Assert.assertEquals(1,nm.getActiveNotifications().length);
   invoke(l,"nudge",a,"",t,id);
   try{invoke(l,"nudge",a,"",t,id);Assert.fail();}catch(IOException expected){Assert.assertEquals("already_sent",expected.getMessage());}
   Team.reset(c);
   Watch.show(c,invoke(l,"sync",b,"",t,null));
   Assert.assertEquals(1,nm.getActiveNotifications().length);
   System.out.println(nm.getActiveNotifications()[0].getNotification().extras.getString("android.title"));
   Watch.show(c,invoke(l,"confirm",b,"",t,null));
   Assert.assertEquals(0,nm.getActiveNotifications().length);
   Team.reset(c);
   Clock.pref(c).edit().putLong("t",t).apply();
   Circle screen=Robolectric.buildActivity(Circle.class).setup().get();
   shot(screen.scroll,"circle");Assert.assertNotNull(find(screen.root,"انضم برمز"));
   Team.prefs(c).edit().putString("room",l.code).putLong("expires",t+60000).putString("data",awake.toString()).apply();
   screen.draw();shot(screen.scroll,"members");
  }
 }
}
