package app.injaz.musahar;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
import java.util.*;
import java.time.LocalDate;
import org.json.*;
@ConscryptMode(ConscryptMode.Mode.OFF)
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34,manifest=Config.NONE)
public class SyncTest {
 android.app.Application app;
 String data;
 @Before public void setup()throws Exception{
  app=RuntimeEnvironment.getApplication();
  app.getAssets().getClass().getMethod("addAssetPath",String.class).invoke(app.getAssets(),new File("Musahar.apk").getCanonicalPath());
  data=new String(java.nio.file.Files.readAllBytes(new File("ui-tests/catalog.json").toPath()),"UTF-8");
  Catalog.cache(app).edit().clear().commit();Messages.library=null;
 }
 @Test public void cacheAndReplay()throws Exception{
  Catalog.schedule(app);
  Assert.assertNotNull(app.getSystemService(android.app.job.JobScheduler.class).getPendingJob(Catalog.JOB));
  Catalog.install(app,data);Catalog.install(app,data);
  Messages.library=null;
  int[] n={30,50,10,100,100,35,30,30,50};
  Book book=new Book(app.getAssets().open("quran.txt"),app.getAssets().open("pages.txt"),app.getAssets().open("names.txt"));
  for(int i=0;i<9;i++){
   List<String> rows=Messages.library(app).get(i);
   Assert.assertEquals(n[i],rows.size());
   for(String row:rows)Assert.assertFalse(new Daily.Entry(row,book).body.isEmpty());
  }
  JSONObject obj=new JSONObject(data);JSONArray rows=obj.getJSONArray("rows");
  rows.put(rows.getString(0)+" !");obj.put("count",rows.length());
  Assert.assertEquals(Messages.library(app),Catalog.decode(app,obj.toString()));
  for(String bad:new String[]{data.substring(0,data.length()/2),data.replace("Q\\t2\\t45\\t","Q\\t2\\t999\\t"),data.replace("Q\\t2\\t45\\t","Q\\t2\\t152\\t")}){
   try{Catalog.install(app,bad);Assert.fail();}catch(Exception expected){}
   Assert.assertEquals(data,Catalog.cache(app).getString("data",""));
  }
  rows.put("R\t\t\tرسالة تجريبية لاختبار وصول محتوى جديد");obj.put("count",rows.length());
  Catalog.install(app,obj.toString());Messages.library=null;
  Assert.assertEquals(31,Messages.library(app).get(7).size());
 }
 @Test public void rotation()throws Exception{
  Catalog.install(app,data);
  LocalDate date=LocalDate.of(2026,12,25);
  String last="";
  for(int i=0;i<1461;i++){
   Season s=Season.at(date.plusDays(i),0);
   String current=Messages.today(app,s);
   Assert.assertEquals(current,Messages.today(app,s));Assert.assertNotEquals("day "+i,last,current);last=current;
  }
 }
 @Test public void live()throws Exception{
  Assume.assumeTrue(Boolean.getBoolean("live"));
  Assert.assertTrue(Catalog.fetch(app));
  Assert.assertEquals(100,Messages.library(app).get(4).size());
 }
}
