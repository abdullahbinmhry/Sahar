package app.injaz.musahar;
import android.animation.*;
import android.content.*;
import android.view.*;
import android.graphics.*;
class Brand {
 boolean lightTheme;
 final Path[] paths={new Path(),new Path(),new Path()};
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 Brand(){
  paths[0].moveTo(317,760);
  paths[0].lineTo(385,690);
  paths[0].cubicTo(482,675,606,720,626,822);
  paths[0].cubicTo(642,728,754,672,858,691);
  paths[0].lineTo(908,741);
  paths[0].lineTo(867,750);
  paths[0].cubicTo(762,746,645,793,626,847);
  paths[0].cubicTo(595,782,442,730,317,760);
  paths[0].close();
  paths[1].moveTo(760,283);
  paths[1].cubicTo(902,331,992,465,992,618);
  paths[1].cubicTo(992,822,830,991,626,991);
  paths[1].cubicTo(443,991,291,860,266,679);
  paths[1].cubicTo(331,818,450,895,583,895);
  paths[1].cubicTo(768,895,909,741,909,565);
  paths[1].cubicTo(909,449,855,346,760,283);
  paths[1].close();
  paths[2].moveTo(626,378);
  paths[2].cubicTo(649,508,637,497,768,522);
  paths[2].cubicTo(638,545,649,533,626,665);
  paths[2].cubicTo(603,533,614,545,485,522);
  paths[2].cubicTo(614,497,603,508,626,378);
  paths[2].close();
 }
 void paint(Canvas c,float x,float y,float width,float light){
  c.save();c.translate(x,y);c.scale(width/726f,width/726f);c.translate(-627,-636);
  p.setColor(lightTheme?0xff00665f:0xff96e0cb);c.drawPath(paths[0],p);
  p.setColor(lightTheme?0xff945f1b:0xffffda8c);c.drawPath(paths[1],p);
  c.scale(light,light,626,522);p.setAlpha(Math.round(255*Math.min(1,light)));
  c.drawPath(paths[2],p);c.restore();
 }
 static class Mark extends View {
  final Brand logo=new Brand();
  Mark(Context c){super(c);logo.lightTheme=Season.light(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  protected void onDraw(Canvas c){logo.paint(c,getWidth()/2f,getHeight()/2f,getWidth()*.95f,1);}
 }
 static class Intro extends View {
  final Brand logo=new Brand();
  final ValueAnimator animator=ValueAnimator.ofFloat(0,1);
  float progress;
  Intro(Context c){
   super(c);logo.lightTheme=Season.light(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
   setOnClickListener(v->dismiss());
   animator.setDuration(890);animator.setInterpolator(new android.view.animation.LinearInterpolator());
   animator.addUpdateListener(a->frame((float)a.getAnimatedValue()));
   animator.addListener(new AnimatorListenerAdapter(){public void onAnimationEnd(Animator a){remove();}});
  }
  void remove(){if(getParent() instanceof ViewGroup)((ViewGroup)getParent()).removeView(this);}
  void dismiss(){animator.cancel();remove();}
  static float smooth(float x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
  void frame(float f){progress=f;setAlpha(1-smooth((f-.72f)/.28f));invalidate();}
  protected void onDraw(Canvas c){
   int w=getWidth(),h=getHeight();float x=w*.5f,y=h*.49f;
   float size=Math.min(Math.min(w,h)*.31f,getResources().getDisplayMetrics().density*130);
   c.drawColor(logo.lightTheme?0xfff4f8fa:0xff071a28);
   float enter=smooth(progress/.57f),light=smooth((progress-.09f)/.39f);
   Paint glow=new Paint(1);glow.setShader(new RadialGradient(x,y,size*1.65f,logo.lightTheme?0xffdfedf1:0xff18394a,logo.lightTheme?0xfff4f8fa:0xff071a28,Shader.TileMode.CLAMP));
   c.drawCircle(x,y,size*1.65f,glow);
   logo.paint(c,x,y+size*.08f*(1-enter),size*(.87f+.13f*enter),light+.07f*(float)Math.sin(Math.PI*light));
  }
 }
}
