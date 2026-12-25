package app.injaz.musahar;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.widget.TextView;
import android.view.Gravity;

final class Glyph extends Drawable {
 final String type;final Paint p=new Paint(3);
 Glyph(String type,int color,int size){
  this.type=type;p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);setBounds(0,0,size,size);
 }
 public void setAlpha(int a){p.setAlpha(a);}
 public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
 public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 void line(Canvas c,float... pts){Path t=new Path();t.moveTo(pts[0],pts[1]);for(int k=2;k<pts.length;k+=2)t.lineTo(pts[k],pts[k+1]);c.drawPath(t,p);}
 public void draw(Canvas c){
  c.save();Rect b=getBounds();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
  switch(type){
   case "home":line(c,3,10,12,2.5f,21,10,21,21,15,21,15,14,9,14,9,21,3,21,3,10);break;
   case "download":line(c,12,2,12,15);line(c,7,10,12,15,17,10);line(c,3,16,3,21,21,21,21,16);break;
   case "undo":line(c,8,4,3,9,8,14);line(c,3,9,15,9);c.drawArc(9,9,21,21,-90,180,false,p);line(c,15,21,10,21);break;
   case "back":line(c,5,12,20,12);line(c,13,5,20,12,13,19);break;
   case "gear":c.drawCircle(12,12,7.4f,p);c.drawCircle(12,12,3,p);for(int i=0;i<8;i++){line(c,12,2,12,4);c.rotate(45,12,12);}break;
   case "book":for(int i=0;i<2;i++){Path a=new Path();a.moveTo(12,6);a.quadTo(7,3,2,5);a.lineTo(2,19);a.quadTo(7,17,12,20);a.close();c.drawPath(a,p);c.scale(-1,1,12,12);}break;
   case "beads":for(int i=0;i<9;i++){c.save();c.rotate(i*40,12,10);c.drawCircle(12,3,1.7f,p);c.restore();}line(c,12,17,12,20,10,22);line(c,12,20,14,22);break;
   case "mail":c.drawRoundRect(2,5,22,19,3,3,p);line(c,3,7,12,13,21,7);break;
   case "friends":c.drawCircle(9,8,3.5f,p);c.drawArc(2,14,16,24,180,180,false,p);c.drawArc(13,4,20,11,-75,150,false,p);c.drawArc(12,14,22,24,-76,76,false,p);break;
   case "sun":c.drawArc(6,9,18,21,180,180,false,p);line(c,2,15,22,15);line(c,6,19,18,19);line(c,12,3,12,5);line(c,3,7,5,9);line(c,21,7,19,9);break;
   case "moon":Path m=new Path();m.moveTo(10,3);m.cubicTo(-3,6,4,27,17,20);m.quadTo(20,18,21,15);m.cubicTo(13,17,7,11,10,3);c.drawPath(m,p);line(c,17,3,17,9);line(c,14,6,20,6);break;
   case "sleep":line(c,3,6,3,20);line(c,3,16,21,16,21,20);c.drawRoundRect(3,9,10,16,2,2,p);c.drawRoundRect(10,10,21,16,2,2,p);break;
   case "share":for(int y:new int[]{5,19}){c.drawCircle(18,y,3,p);line(c,8,y==5?11:13,15,y==5?6:18);}c.drawCircle(5,12,3,p);break;
   case "plus":line(c,5,12,19,12);line(c,12,5,12,19);break;
   case "check":line(c,3,12,9,18,21,5);break;
   case "close":line(c,5,5,19,19);line(c,19,5,5,19);break;
   case "pen":line(c,4,20,5,15,17,3,21,7,9,19,4,20);line(c,14,6,18,10);break;
   case "list":for(int y:new int[]{5,12,19}){line(c,3,y,15,y);c.drawCircle(20,y,1,p);}break;
   case "sound":line(c,2,9,6,9,11,5,11,19,6,15,2,15,2,9);c.drawArc(10,7,18,17,-55,110,false,p);c.drawArc(6,3,22,21,-55,110,false,p);break;
   case "calendar":c.drawRoundRect(3,5,21,21,3,3,p);line(c,3,10,21,10);for(int x:new int[]{8,16})line(c,x,3,x,7);break;
   case "heart":Path h=new Path();h.moveTo(12,21);h.cubicTo(-9,6,9,0,12,8);h.cubicTo(15,0,33,6,12,21);c.drawPath(h,p);break;
   case "info":c.drawCircle(12,12,9,p);line(c,12,11,12,16);line(c,12,7,12,7.5f);break;
   case "alarm":line(c,2,6,6,2);line(c,18,2,22,6);c.drawCircle(12,13,8,p);line(c,12,9,12,13,15,15);break;
   default:c.drawCircle(12,12,9,p);line(c,12,7,12,12,16,14);
  }c.restore();
 }
 static void add(TextView t,String icon,int color,int size,boolean top){
  Glyph g=new Glyph(icon,color,Shell.px(t,size));
  t.setCompoundDrawablePadding(Shell.px(t,top?3:9));
  t.setCompoundDrawablesRelative(top?null:g,top?g:null,null,null);
 }
 static String action(String s){
  if(s.contains("الرقية"))return "heart";if(s.contains("مواقيت"))return "clock";
  if(s.startsWith("تنزيل")||s.contains("للتنزيل"))return "download";
  if(s.equals("فاتح"))return "sun";if(s.equals("داكن"))return "moon";
  if(s.equals("تراجع")||s.startsWith("تصفير"))return "undo";
  if(s.startsWith("رجوع")||s.startsWith("عودة")||s.startsWith("العودة"))return "back";
  if(s.contains("شارك")||s.startsWith("إرسال"))return "share";
  if(s.contains("الفزعة")||s.contains("فزعة")||s.contains("رفيق")||s.contains("مجموعة")||s.contains("العائلة")||s.contains("مسحراتي")||s.contains("مشتركة"))return "friends";
  if(s.contains("رمز")||s.equals("رسالة اليوم"))return "mail";
  if(s.contains("التاريخ")||s.contains("توزيع"))return "calendar";
  if(s.contains("سورة")||s.contains("التفسير"))return "list";
  if(s.contains("تسجيل")||s.contains("صوت")||s.contains("الرنين"))return "sound";
  if(s.startsWith("حول")||s.equals("عن الرسالة"))return "info";
  if(s.contains("تعديل"))return "pen";
  if(s.startsWith("إلغاء")||s.startsWith("إيقاف")||s.startsWith("حذف")||s.startsWith("مغادرة"))return "close";
  if(s.contains("إشعار")||s.contains("تذكير")||s.contains("المنبّه")||s.contains("أذان"))return "alarm";
  if(s.contains("الاستيقاظ")||s.contains("الصباح")||s.contains("صاحي")||s.contains("الفجر"))return "sun";
  if(s.contains("المساء")||s.contains("السحور"))return "moon";
  if(s.contains("النوم")||s.contains("غفوة"))return "sleep";
  if(s.contains("المسبحة"))return "beads";
  if(s.contains("دعواتي"))return "heart";
  if(s.startsWith("إضافة"))return "plus";
  if(s.startsWith("حفظ"))return "check";
  if(s.contains("المصحف")||s.contains("صفحة")||s.contains("القراءة")||s.contains("ختم")||s.contains("وردي"))return "book";
  if(s.contains("ساعة")||s.contains("الوقت"))return "clock";
  return null;
 }
 static void decorate(TextView v,int tint,boolean compact){
  String icon=action(v.getText().toString());if(icon==null)return;
  if(!compact){v.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);v.setPadding(Shell.px(v,15),Shell.px(v,9),Shell.px(v,15),Shell.px(v,9));}
  add(v,icon,tint,compact?22:21,compact);
 }
}
