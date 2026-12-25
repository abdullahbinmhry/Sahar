package app.injaz.musahar;
import android.content.*;
import android.graphics.*;
import android.view.*;
class Landscape extends View{
 final int k;
 Landscape(Context c,int kind){super(c);k=kind;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 protected void onDraw(Canvas c){
  super.onDraw(c);new Scene(k).draw(c,getWidth(),getHeight(),true);
 }
 static class Scene {
 final int k;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 Scene(int kind){k=kind;}
 void color(int n){p.setShader(null);p.setColor(n);p.setStyle(Paint.Style.FILL);}
 void star(Canvas c,float x,float y,float r){
  Path a=new Path();a.moveTo(x,y-r);a.quadTo(x,y,x+r*.75f,y);a.quadTo(x,y,x,y+r);a.quadTo(x,y,x-r*.75f,y);a.quadTo(x,y,x,y-r);c.drawPath(a,p);
 }
 void hill(Canvas c,int shade,float first,float a,float b,float last){
  color(shade);Path s=new Path();s.moveTo(0,first);s.cubicTo(90,a,220,b,330,last);s.lineTo(330,132);s.lineTo(0,132);s.close();c.drawPath(s,p);
 }
 void lantern(Canvas c,float x,float y,float r){
  c.save();c.translate(x,y);c.scale(r,r);color(0xffeabd70);p.setStrokeWidth(.8f);c.drawLine(0,-100,0,-13,p);
  c.drawCircle(0,-12,1.7f,p);c.drawRoundRect(-8,-7,8,10,2,2,p);c.drawCircle(0,-6,6,p);c.drawRect(-6,10,6,12,p);
  color(0xff155047);c.drawRect(-7,-5,7,9,p);color(0xffffea9a);for(int i=-4;i<=4;i+=4)c.drawRoundRect(i-1.5f,-4,i+1.5f,8,2,2,p);
  star(c,0,15,3);c.restore();
 }
 void draw(Canvas c,int width,int height,boolean rounded){
  c.save();c.scale(width/330f,height/132f);
  if(rounded){Path mask=new Path();mask.addRoundRect(new RectF(0,0,330,132),20,20,Path.Direction.CW);c.clipPath(mask);}else c.clipRect(0,0,330,132);
  int[][] sky={{0xff10283d,0xff507f93,0xfff8cca0},{0xff062e30,0xff12605a,0xff86ba92},{0xff463564,0xffb26891,0xffffbc99},{0xff402533,0xffb26140,0xfffac279}};
  p.setShader(new LinearGradient(0,0,0,112,sky[k],null,Shader.TileMode.CLAMP));c.drawPaint(p);
  color(0xffffebbb);for(int i=0;i<37;i++){float x=(i*73+i*i*11+13)%326,y=6+(i*41+i*i*3)%62;if(i%5==0)star(c,x,y,3);else c.drawCircle(x,y,.7f,p);}
  float x=k==1?165:224,y=k==1?42:54;
  p.setShader(new RadialGradient(x,y,64,0x65ffd47e,0x00ffbd8a,Shader.TileMode.CLAMP));c.drawCircle(x,y,64,p);
  color(0xffffe8ad);
  if(k==1||k==2){
   Path disc=new Path(),hole=new Path();disc.addCircle(x,y,22,Path.Direction.CW);hole.addCircle(x+9,y-7,21,Path.Direction.CW);disc.op(hole,Path.Op.DIFFERENCE);c.drawPath(disc,p);star(c,x+9,y-3,6);
  }else c.drawCircle(x,y,20,p);
  if(k==1){lantern(c,32,49,1.25f);lantern(c,62,25,.8f);lantern(c,283,35,1.15f);}
  if(k==2){
   for(int j=0;j<=21;j++){
    float u=j*16,v=6+19*(float)Math.sin(j*Math.PI/21);color(0xffffdc94);
    c.drawLine(u,v,u+16,6+19*(float)Math.sin((j+1)*Math.PI/21),p);
    color(new int[]{0xffffdd93,0xfff4a8c6,0xffa0e6d9}[j%3]);Path flag=new Path();flag.moveTo(u,v);flag.lineTo(u+11,v);flag.lineTo(u+6,v+10);flag.close();c.drawPath(flag,p);
   }
  }
  hill(c,0x64342942,66,125,45,79);
  hill(c,0x77352c41,98,42,115,66);
  int shade=Season.colors[k][0];color(shade);
  if(k==3){
   c.save();c.translate(101,85);
   Path a=new Path();a.moveTo(-33,-24);a.lineTo(4,-35);a.lineTo(31,-25);a.lineTo(31,26);a.lineTo(-33,26);a.close();c.drawPath(a,p);
   color(0xff171822);Path b=new Path();b.moveTo(4,-35);b.lineTo(31,-25);b.lineTo(31,26);b.lineTo(4,26);b.close();c.drawPath(b,p);
   color(0xffffd185);p.setStrokeWidth(4);c.drawLine(-33,-14,4,-24,p);c.drawLine(4,-24,31,-14,p);c.drawRect(-10,-13,0,5,p);c.restore();
  }else{
   float a=k==1?165:90;
   c.drawCircle(a,88,19,p);c.drawRect(a-22,88,a+22,119,p);c.drawRect(a-1,63,a+1,73,p);c.drawCircle(a,63,2,p);
   for(int i:new int[]{-1,1}){float q=a+i*31,t=i<0?59:68;c.drawRect(q-3,t,q+3,115,p);c.drawRect(q-5,t+6,q+5,t+8,p);c.drawCircle(q,t,3,p);c.drawLine(q,t-8,q,t,p);}
   color(0xffedbe81);for(int i=-2;i<=2;i++)c.drawRoundRect(a+i*7-1.6f,92,a+i*7+1.6f,100,2,2,p);
  }
  hill(c,shade,93,123,85,107);hill(c,0x5522222a,119,95,132,97);c.restore();
 }
}
}
