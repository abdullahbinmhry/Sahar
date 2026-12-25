package app.injaz.musahar;
import java.time.*;
public class Check {
 public static void main(String[] args){
  verify(Plan.safeDelay(0,3,300000));
  verify(!Plan.safeDelay(0,5,300000));
  verify(!Plan.safeDelay(60000,5,300000));
  verify(Plan.safeDelay(0,5,0));
  verify(Plan.remaining(3600001).equals("01:00:01"));
  verify(Plan.remaining(-3000).equals("00:00:00"));
  test("2026-12-20T22:00",5,10,45,"2026-12-21T04:25");
  test("2026-12-21T04:30",5,10,45,null);
  test("2026-12-21T04:25",5,10,45,null);
  test("2026-12-21T03:30",5,10,0,"2026-12-21T05:10");
  test("2026-12-31T21:00",0,30,90,"2026-12-31T23:00");
  test("2026-12-31T21:00",5,30,90,"2027-01-01T04:00");
  test("2026-12-21T00:01",5,10,30,"2026-12-21T04:40");
  test("2026-12-21T05:11",5,10,15,"2026-12-22T04:55");
 }
 static void verify(boolean b){if(!b)throw new AssertionError();System.out.println("OK");}
 static void test(String from,int h,int m,int lead,String to){
  ZoneId zone=ZoneId.of("Asia/Aden"); long n=Plan.next(LocalDateTime.parse(from).atZone(zone),h,m,lead);
  if(n!=(to==null?-1:LocalDateTime.parse(to).atZone(zone).toInstant().toEpochMilli()))throw new AssertionError(from);
  System.out.println("OK "+from+" -> "+to);
 }
}
