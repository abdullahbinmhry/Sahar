package app.injaz.musahar;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class FriendMessage {
 static String day(ZonedDateTime t){
  return t.format(DateTimeFormatter.ofPattern("EEEE d MMMM",new Locale("ar","YE")));
 }
 static String hour(ZonedDateTime t){
  int h=t.getHour();
  return t.format(DateTimeFormatter.ofPattern("h:mm",Locale.US))+
    (h<12?" صباحًا":h<13?" ظهرًا":" مساءً");
 }
 static String make(String alarm,long millis,ZoneId zone){
  ZonedDateTime wake=Instant.ofEpochMilli(millis).atZone(zone), call=wake.plusMinutes(5);
  String purpose;
  switch(alarm){
   case "السحور":purpose=" للسحور";break;
   case "الفجر":purpose=" لصلاة الفجر";break;
   case "صلاة العيد":purpose=" لصلاة العيد";break;
   case "القيام":purpose=" لقيام الليل";break;
   case "قيلولة":purpose=" من القيلولة";break;
   default:purpose="";
  }
  String date=call.toLocalDate().equals(wake.toLocalDate())?"":" يوم "+day(call);
  return "يا صاحبي، ممكن تصحّيني"+purpose+"؟ 🤍\n"+
    "ضبطت المنبّه ليوم "+day(wake)+" الساعة "+hour(wake)+".\n"+
    "إذا ما أرسلت لك «صحيت» قبل الساعة "+hour(call)+date+"، اتصل بي، الله يسعدك.";
 }
}
