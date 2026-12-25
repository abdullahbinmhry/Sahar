package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.widget.*;
final class Tones {
 static String[] names={"نفس صوت المنبّه العام","قم يا أخي لصلاة الفجر","يناديك سحيرًا","للمتّقين","قم وحيدًا"};
 static String[] raw={"","wake3","wake0","wake1","wake2"};
 static Uri uri(Context c,int index){return Uri.parse("android.resource://"+c.getPackageName()+"/raw/"+raw[index]);}
 static int selected(SharedPreferences p){int i=p.getInt("wakeTone25",p.contains("fajrSound")&&p.getInt("fajrSound",1)==0?0:1);return i>=0&&i<names.length?i:1;}
 static boolean applies(String name){return name.equals("الفجر")||name.equals("تجربة");}
 static void show(Main a){
  int[] choice={selected(a.p)};
  AlertDialog dialog=new AlertDialog.Builder(a).setTitle("صوت منبّه الفجر").setSingleChoiceItems(names,choice[0],(d,n)->{
   choice[0]=n;a.stopSample();
   if(n>0&&!Ring.active){
    try{
     if(Playback.live!=null)Playback.live.pause(false);
     MediaPlayer player=new MediaPlayer();a.sample=player;player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build());player.setDataSource(a,uri(a,n));player.prepare();player.start();
     a.handler.postDelayed(()->{if(a.sample==player)a.stopSample();},12000);
    }catch(Exception e){a.stopSample();a.note("تعذّرت المعاينة");}
   }
  }).setPositiveButton("اعتماد",(d,i)->{a.p.edit().putInt("wakeTone25",choice[0]).apply();a.draw();}).setNegativeButton("إلغاء",null)
    .setNeutralButton("التراخيص",(d,i)->credits(a)).create();
  dialog.setOnDismissListener(d->a.stopSample());dialog.show();
 }
 static void credits(Main a){
  String msg="نغمات الفجر الأربع من ملفات صاحب التطبيق.\n\n";
  try{java.io.BufferedReader in=Book.read(a.getAssets().open("adhan-license.txt"));String line;while((line=in.readLine())!=null)msg+=line+"\n";in.close();}catch(Exception ignored){}
  new AlertDialog.Builder(a).setTitle("تراخيص الصوت وحساب المواقيت").setMessage(msg).setPositiveButton("إغلاق",null).show();
 }
}
