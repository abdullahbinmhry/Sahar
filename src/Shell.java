package app.injaz.musahar;
import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
class Shell {
 static int statusIcon(Context c){int id=c.getResources().getIdentifier("sahar_status","drawable",c.getPackageName());return id!=0?id:c.getApplicationInfo().icon;}
 static int blend(int a,int b,float f){return Color.rgb((int)(Color.red(a)*(1-f)+Color.red(b)*f),(int)(Color.green(a)*(1-f)+Color.green(b)*f),(int)(Color.blue(a)*(1-f)+Color.blue(b)*f));}
 static int px(View v,int d){return Math.round(d*v.getResources().getDisplayMetrics().density);}
 static void press(TextView v,int color,Runnable action){
  GradientDrawable fill=new GradientDrawable();fill.setColor(color);fill.setCornerRadius(px(v,16));
  v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x32ffffff),fill,null));
  v.setFocusable(true);v.setOnClickListener(x->action.run());
 }
 static TextView tool(LinearLayout bar,String type,String name,int color,Runnable fn){
  TextView t=new TextView(bar.getContext());t.setGravity(Gravity.CENTER);t.setTag(type);t.setContentDescription(name);t.setTooltipText(name);
  Glyph.add(t,type,color,24,true);t.setPadding(px(t,12),px(t,12),px(t,12),px(t,12));
  press(t,Color.TRANSPARENT,fn);bar.addView(t,px(t,48),px(t,48));return t;
 }
 static void tabs(LinearLayout bar,int selected,java.util.function.IntConsumer click){
  Season season=Season.today(bar.getContext());bar.removeAllViews();bar.setBackgroundColor(season.bg);bar.setPadding(px(bar,6),px(bar,5),px(bar,6),px(bar,5));
  String[] labels={"الرئيسية","القرآن","الأذكار"};
  for(int i=0;i<3;i++){
   int j=i;TextView t=new TextView(bar.getContext());t.setText(labels[i]);t.setTextSize(13);t.setGravity(Gravity.CENTER);
   t.setTextColor(i==selected?season.mint:season.light?season.muted:0xffc0d3e1);t.setTypeface(Typeface.DEFAULT_BOLD);t.setMinHeight(px(t,51));
   Glyph.add(t,new String[]{"home","book","beads"}[i],t.getCurrentTextColor(),22,true);t.setMinHeight(px(t,56));t.setSelected(i==selected);press(t,i==selected?season.card:season.bg,()->click.accept(j));
   bar.addView(t,new LinearLayout.LayoutParams(0,-2,1));
  }
 }
}
