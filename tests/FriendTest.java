package app.injaz.musahar;
import java.time.*;
public class FriendTest {
 public static void main(String[] args){
  ZoneId zone=ZoneId.of("Asia/Aden");
  long time=LocalDateTime.of(2026,12,22,4,25).atZone(zone).toInstant().toEpochMilli();
  String s=FriendMessage.make("السحور",time,zone);
  System.out.println(s);
  assert s.contains("للسحور")&&s.contains("4:25 صباحًا")&&s.contains("4:30 صباحًا")&&!s.contains("توقيت")&&!s.contains("اليمن");
  assert FriendMessage.make("الفجر",time,zone).contains("لصلاة الفجر");
  assert FriendMessage.make("القيام",time,zone).contains("لقيام الليل");
  assert !FriendMessage.make("صاحي ولا رجعت تنام؟",time,zone).contains("رجعت");
  String late=FriendMessage.make("قيلولة",LocalDateTime.of(2026,12,31,23,58).atZone(zone).toInstant().toEpochMilli(),zone);
  System.out.println(late);assert late.contains("12:03 صباحًا يوم")&&late.contains("يناير");
 }
}
