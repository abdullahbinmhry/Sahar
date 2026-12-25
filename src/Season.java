package app.injaz.musahar;
import android.content.Context;
import android.icu.util.IslamicCalendar;
import java.time.*;
class Season {
 static final int NORMAL=0,RAMADAN=1,FITR=2,ADHA=3;
 static final String[] months={"","محرّم","صفر","ربيع الأول","ربيع الآخر","جمادى الأولى","جمادى الآخرة","رجب","شعبان","رمضان","شوّال","ذو القعدة","ذو الحجة"};
 static final String[] greeting={"سَحَر","رمضان مبارك","عيد فطر مبارك","عيد أضحى مبارك"};
 static final int[][] colors={
  {0xff0b1c29,0xff183345,0xff9de2d8,0xfff7d7a4,0xffb7ced8},
  {0xff071f1c,0xff123c34,0xffffd78a,0xff9be4bf,0xffbad9cd},
  {0xff211934,0xff3d3056,0xffffc1d4,0xffffdfae,0xffd7cce6},
  {0xff271a18,0xff49302a,0xfff7ce90,0xffffe2b9,0xffe4cfc1}};
 static final int[][] dayColors={
  {0xfff4f8fa,0xffdfedf1,0xff00665f,0xff835218,0xff405e70},
  {0xfff4faf5,0xffdeefe5,0xff145a46,0xff845314,0xff406255},
  {0xfffaf6fc,0xffeee3f3,0xff743664,0xff80520f,0xff655274},
  {0xfffff8f1,0xfff6e8dc,0xff813d28,0xff805119,0xff71503e}};
 final boolean light;
 static boolean light(Context c){return c.getSharedPreferences("appearance",0).getBoolean("light",false);}
 static void setup(android.app.Activity a){if(light(a))a.setTheme(android.R.style.Theme_Material_Light_NoActionBar);}
 static void switchTo(android.app.Activity a,boolean on){
  if(light(a)==on)return;
  a.getSharedPreferences("appearance",0).edit().putBoolean("light",on).apply();a.recreate();
 }
 final int kind,year,month,day,bg,card,mint,gold,muted;final LocalDate local;
 static int pick(int m,int d){
  if(m==9)return RAMADAN;
  if(m==10&&d>=1&&d<=3)return FITR;
  if(m==12&&d>=10&&d<=13)return ADHA;
  return NORMAL;
 }
 Season(LocalDate now,int y,int m,int d){this(now,y,m,d,false);}
 Season(LocalDate now,int y,int m,int d,boolean dayMode){light=dayMode;
  local=now;year=y;month=m;day=d;kind=pick(m,d);int[] c=(light?dayColors:colors)[kind];bg=c[0];card=c[1];mint=c[2];gold=c[3];muted=c[4];
 }
 static Season at(LocalDate now,int offset){
  IslamicCalendar cal=new IslamicCalendar(android.icu.util.TimeZone.getTimeZone("UTC"));
  cal.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
  cal.setTimeInMillis(now.plusDays(offset).atTime(12,0).toInstant(ZoneOffset.UTC).toEpochMilli());
  return new Season(now,cal.get(IslamicCalendar.YEAR),cal.get(IslamicCalendar.MONTH)+1,cal.get(IslamicCalendar.DAY_OF_MONTH));
 }
 static Season today(Context c){Season s=OnlineDate.forDay(c,OnlineDate.current(),Clock.pref(c).getInt("hijriOffset",0));return light(c)?new Season(s.local,s.year,s.month,s.day,true):s;}
 boolean ramadan(){return kind==RAMADAN;}
 boolean eid(){return kind>=FITR;}
 boolean first(){return kind==FITR&&day==1||kind==ADHA&&day==10;}
 String date(){return Reader.ar(day)+" "+months[month]+" "+Reader.ar(year)+" هـ";}
 String group(){return ramadan()?"كلنا مسحراتي":"الفزعة المتبادلة";}
}
