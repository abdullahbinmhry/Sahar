package app.injaz.musahar;
import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import android.text.style.*;
import java.util.*;
class Reader {
 static final int ink=0xff1b1b1e,bar=0xff27272a;int teal=0xff04babb;
 final Wird w;
 final List<Book.Verse> verses;
 Passage[] views; int[] tops;
 TextView heading;int selected=-1;boolean quiet;
 TextView label; View play,saveButton;
 Reader(Wird a){w=a;if(a.season.light||a.season.kind!=0)teal=a.season.mint;verses=w.book.pages.get(w.page);views=new Passage[verses.size()];tops=new int[views.length];}
 static String ar(int n){return String.format(new Locale("ar","EG"),"%d",n);}
 static class Seal extends ReplacementSpan{
  String n; Seal(int a){n=ar(a);}
  public int getSize(Paint p,CharSequence t,int i,int j,Paint.FontMetricsInt f){return (int)Math.ceil(p.getTextSize()*1.06);}
  public void draw(Canvas c,CharSequence t,int i,int j,float x,int top,int y,int bottom,Paint source){
   float z=source.getTextSize();Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   c.save();c.translate(x+.53f*z,y-.32f*z);c.scale(z,z);
   p.setColor(0xff94959a);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.016f);
   c.drawCircle(0,0,.364f,p);RectF r=new RectF(-.343f,-.343f,.343f,.343f);
   for(int k=0;k<4;k++){c.drawRoundRect(r,.09f,.09f,p);c.rotate(22.5f);}
   c.restore();p.setStyle(Paint.Style.FILL);p.setColor(source.getColor());p.setTextSize(z*(n.length()>2?.36f:.43f));p.setTextAlign(Paint.Align.CENTER);
   c.drawText(n,x+.53f*z,y-.32f*z-(p.ascent()+p.descent())/2,p);
  }
 }
 static void append(SpannableStringBuilder b,Book.Verse v){
  b.append(v.text).append("\u00a0");int start=b.length();b.append(ar(v.a));b.setSpan(new Seal(v.a),start,b.length(),33);
 }
 int dp(int d){return w.dp(d);}
 View icon(LinearLayout row,String name,int id,Runnable click){
  View v=new View(w){
   protected void onDraw(Canvas c){
    Paint p=new Paint(1);p.setColor(teal);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(1.95f);p.setStyle(Paint.Style.STROKE);
    c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(dp(26)/24f,dp(26)/24f);
    if(id==0){c.drawCircle(0,0,7,p);c.drawCircle(0,0,2.6f,p);p.setStrokeWidth(3.5f);for(int j=0;j<8;j++){c.drawLine(0,7,0,8.6f,p);c.rotate(45);}}
    if(id==1){c.drawRoundRect(-8,-7,8,8,1,1,p);c.drawLine(-8,-3,8,-3,p);for(int j:new int[]{-5,5})c.drawLine(j,-9,j,-6,p);}
    if(id==2){c.drawCircle(-2,-2,6.5f,p);c.drawLine(3,3,9,9,p);}
    if(id==3)for(int j=-6;j<=6;j+=6){c.drawLine(-5,j,9,j,p);c.drawPoint(-9,j,p);}
    if(id==4){for(int j:new int[]{-7,7}){c.drawCircle(6,j,2.5f,p);c.drawLine(-4,j/6f,3.5f,j*.85f,p);}c.drawCircle(-6,0,2.5f,p);}
    if(id==7||id==8){
     if(id==7)c.scale(-1,1);
     c.drawLine(-3,-6,3,0,p);c.drawLine(3,0,-3,6,p);
    }
    if(id==9){
     boolean saved=isSelected();
     p.setStyle(Paint.Style.FILL);p.setColor(saved?teal:((teal&0xffffff)|0x24000000));c.drawCircle(0,0,18,p);
     p.setColor(saved?(w.season.light?w.bg:bar):teal);p.setStyle(Paint.Style.STROKE);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(1.65f);
     Path path=new Path();path.moveTo(-6,8);path.lineTo(-6,-6);path.quadTo(-6,-8,-4,-8);path.lineTo(4,-8);path.quadTo(6,-8,6,-6);path.lineTo(6,8);path.lineTo(0,4);path.close();c.drawPath(path,p);
     if(saved){c.drawLine(-3,-2,-1,0,p);c.drawLine(-1,0,3,-4,p);}
    }
    if(id==10){
     p.setStrokeJoin(Paint.Join.ROUND);Path home=new Path();home.moveTo(-8,-1);home.lineTo(0,-8);home.lineTo(8,-1);home.lineTo(8,8);home.lineTo(2,8);home.lineTo(2,2);home.lineTo(-2,2);home.lineTo(-2,8);home.lineTo(-8,8);home.close();c.drawPath(home,p);
    }
    if(id==6){c.drawLine(-8,0,8,0,p);c.drawLine(1,-7,8,0,p);c.drawLine(1,7,8,0,p);}
    if(id==11){
     c.drawLine(0,-8,0,4,p);c.drawLine(-5,-1,0,4,p);c.drawLine(5,-1,0,4,p);
     c.drawLine(-8,5,-8,8,p);c.drawLine(-8,8,8,8,p);c.drawLine(8,5,8,8,p);
    }
    if(id==5){
     p.setStyle(Paint.Style.FILL);
     if(!w.listen.running()){Path t=new Path();t.moveTo(-5,-8);t.lineTo(8,0);t.lineTo(-5,8);t.close();c.drawPath(t,p);}
     else if(w.listen.loading){p.setStyle(Paint.Style.STROKE);c.drawArc(-8,-8,8,8,-90,270,false,p);p.setStyle(Paint.Style.FILL);c.drawRect(-3,-3,3,3,p);}
     else {c.drawRoundRect(-6,-7,-2,7,1,1,p);c.drawRoundRect(2,-7,6,7,1,1,p);}
    }
    c.restore();
   }
  };
  v.setContentDescription(name);v.setFocusable(true);v.setOnClickListener(x->click.run());if(row==w.bottom){
   v.setTooltipText(name);
   v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x35ffffff),null,new ColorDrawable(Color.WHITE)));
   row.addView(v,new LinearLayout.LayoutParams(0,dp(56),1));
  }else row.addView(v,dp(48),dp(48));
  return v;
 }
 void updateSaved(){
  boolean saved=w.done.contains(String.valueOf(w.page));
  String action=saved?"محفوظة في وِرد اليوم، اضغط للإزالة":"حفظ الصفحة في وِرد اليوم";
  saveButton.setSelected(saved);saveButton.setContentDescription(action);saveButton.setTooltipText(action);saveButton.invalidate();
 }
 void update(){
  if(play==null)return;
  play.invalidate();play.setContentDescription(!w.listen.running()?"تشغيل":"إيقاف مؤقت");
  label.setText((w.listen.loading?"جارٍ التحميل":" "+w.listen.titles[w.listen.selected])+"   ﹀");
 }
 void options(){
  int mark=w.p.getInt("mark",0);
  new AlertDialog.Builder(w).setTitle("خيارات القراءة").setItems(new String[]{"حجم الخط",mark==w.page?"إزالة العلامة":"حفظ علامة هنا","انتقل إلى صفحة","اختر آية للمشاركة أو التفسير"},(d,i)->{
   if(i==0)new AlertDialog.Builder(w).setTitle("حجم الخط").setItems(new String[]{"صغير","متوسط","كبير","كبير جدًا","الأكبر"},(a,k)->{w.size=21+k*3;w.p.edit().putInt("size",w.size).apply();w.render();}).show();
   if(i==1){w.p.edit().putInt("mark",mark==w.page?0:w.page).apply();w.note(mark==w.page?"أزيلت العلامة":"حُفظت الصفحة "+w.page);}
   if(i==2)w.jump();if(i==3)pick();
  }).show();
 }
 void pick(){
  String[] items=new String[views.length];for(int i=0;i<items.length;i++){Book.Verse v=verses.get(i);items[i]=w.book.names[v.s]+"  •  "+ar(v.a);}
  new AlertDialog.Builder(w).setItems(items,(d,i)->menu(i)).show();
 }
 String verseText(int n){
  Book.Verse v=verses.get(n);String t=v.text;
  if(v.a==1&&v.s!=1&&v.s!=9){
   String b=Wird.book.pages.get(1).get(0).text;
   if(t.startsWith(b+" "))t=t.substring(b.length()).trim();
  }
  return "﴿"+t+"﴾\n[سورة "+Wird.book.names[v.s]+"، الآية "+ar(v.a)+"]";
 }
 void send(int n){
  android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT,verseText(n));
  try{w.startActivity(android.content.Intent.createChooser(i,"مشاركة الآية كنص"));}catch(Exception ex){w.note("لا يوجد تطبيق للمشاركة");}
 }
 void pickText(){
  String[] items=new String[views.length];for(int i=0;i<items.length;i++){Book.Verse v=verses.get(i);items[i]=w.book.names[v.s]+"  •  "+ar(v.a)+"\n"+v.text.substring(0,Math.min(70,v.text.length()))+(v.text.length()>70?"…":"");}
  new AlertDialog.Builder(w).setTitle("مشاركة آية كنص").setItems(items,(d,i)->send(i)).show();
 }
 void menu(int n){
  Book.Verse v=verses.get(n);
  new AlertDialog.Builder(w).setTitle("سورة "+w.book.names[v.s]+"  •  "+ar(v.a)).setItems(new String[]{"مشاركة الآية كنص","نسخ الآية","مشاركة الآية كصورة","استمع من هنا","التفسير الميسّر","احفظ موضعي هنا"},(d,k)->{
   if(k==0)send(n);if(k==1){w.getSystemService(android.content.ClipboardManager.class).setPrimaryClip(android.content.ClipData.newPlainText("آية",verseText(n)));w.note("تم نسخ الآية");}
   if(k==2)Cards.show(w,n);if(k==3)w.listen.play(n);if(k==4)w.listen.explain(v);if(k==5){w.listen.stop();save(n);w.note("حُفظ موضع القراءة");}
  }).show();
 }
 void build(){
  w.nav.setBackgroundColor(w.season.light?w.card:bar);w.nav.setLayoutDirection(0);icon(w.nav,"خيارات القراءة",0,this::options);
  TextView daily=w.text(w.nav,"وردي",15,teal);daily.setMinHeight(dp(44));Shell.press(daily,w.season.light?w.bg:0xff343438,()->w.go(0));
  heading=w.text(w.nav,"",17,w.white);heading.setTypeface(Typeface.DEFAULT_BOLD);
  ((LinearLayout.LayoutParams)heading.getLayoutParams()).weight=2.6f;
  heading.setPadding(0,dp(3),0,dp(3));heading.setMinHeight(dp(48));heading.setOnClickListener(x->w.jump());title(w.position());
  icon(w.nav,"البحث في المصحف",2,()->new Finder(w).show(true));
  TextView surahs=w.text(w.nav,"السور",15,teal);surahs.setMinHeight(dp(44));Shell.press(surahs,w.season.light?w.bg:0xff343438,w::index);
  icon(w.nav,"رجوع",6,w::onBackPressed);
  w.bottom.setPadding(0,0,0,0);w.bottom.setBackgroundColor(w.season.light?w.card:bar);w.bottom.setLayoutDirection(0);
  icon(w.bottom,"مشاركة",4,()->new AlertDialog.Builder(w).setTitle("مشاركة").setItems(new String[]{"آية كنص","آية كصورة","صورة الصفحة كاملة","وِرد اليوم"},(d,k)->{if(k==0)pickText();else if(k==1)pick();else Cards.show(w,k==2?-1:-2);}).show());
  View next=icon(w.bottom,"الصفحة التالية",7,()->{if(w.page<604)w.open(w.page+1);});
  saveButton=icon(w.bottom,"حفظ الصفحة في وِرد اليوم",9,w::toggleWird);updateSaved();
  View previous=icon(w.bottom,"الصفحة السابقة",8,()->{if(w.page>1)w.open(w.page-1);});
  icon(w.bottom,"الرئيسية",10,w::alarmHome);
  if(w.page==1){previous.setEnabled(false);previous.setAlpha(.25f);}
  if(w.page==604){next.setEnabled(false);next.setAlpha(.25f);}
  LinearLayout dock=new LinearLayout(w);dock.setLayoutDirection(0);dock.setGravity(17);GradientDrawable fill=new GradientDrawable();fill.setColor(w.season.light?w.card:bar);fill.setCornerRadius(dp(14));dock.setBackground(fill);dock.setElevation(dp(5));dock.setClickable(true);
  LinearLayout outer=(LinearLayout)w.nav.getParent();w.dock=dock;
  LinearLayout.LayoutParams box=new LinearLayout.LayoutParams(-1,-2);box.setMargins(dp(20),dp(4),dp(20),dp(4));
  outer.addView(dock,outer.indexOfChild(w.bottom),box);
  play=icon(dock,"تشغيل",5,w.listen::toggle);play.setOnLongClickListener(v->{w.listen.stop();return true;});
  label=w.text(dock,"",15,teal);label.setOnClickListener(x->w.listen.choose());label.setMinHeight(dp(48));label.setMaxLines(2);
  View download=icon(dock,"تنزيل التلاوات",11,()->new AudioPanel(w,w.listen.selected).show());download.setTooltipText("تنزيل التلاوات");update();
  for(int i=0;i<views.length;){
   int first=i;Book.Verse v=verses.get(i);
   if(v.a==1)w.text(w.root,"﴿  سورة "+w.book.names[v.s]+"  ﴾",19,teal).setTag("s"+v.s);
   while(i<views.length&&verses.get(i).s==v.s)i++;
   Passage t=new Passage(first,i);
   Arrays.fill(views,first,i,t);
   w.root.addView(t,-1,-2);
  }
 }
 int y(int i){return views[i].getTop()+tops[i];}
 void title(int i){
  Book.Verse v=verses.get(i);
  String top=Wird.book.names[v.s],meta="الجزء "+ar(Finder.juz(w,v))+"  •  ص "+ar(w.page);
  SpannableString t=new SpannableString(top+"\n"+meta);
  t.setSpan(new RelativeSizeSpan(.71f),top.length()+1,t.length(),33);
  t.setSpan(new ForegroundColorSpan(w.muted),top.length()+1,t.length(),33);
  heading.setText(t);heading.setContentDescription("سورة "+top+"، "+meta+"، انتقل إلى صفحة");
 }
 void toggle(){
  quiet=!quiet;int show=quiet?View.GONE:View.VISIBLE;
  w.bottom.setVisibility(show);w.dock.setVisibility(show);
  for(int i=0;i<w.nav.getChildCount();i++){View v=w.nav.getChildAt(i);if(v!=heading)v.setVisibility(show);}
  w.nav.setBackgroundColor(quiet?(w.season.light?w.bg:ink):(w.season.light?w.card:bar));
 }
 void save(int i){title(i);w.p.edit().putInt("verse",i).apply();}
 void focus(int i,boolean active){
  if(i<0||i>=views.length)return;
  views[i].active=active?i:-1;views[i].invalidate();
  if(active){
   selected=-1;save(i);
   int top=y(i);if(top<w.scroll.getScrollY()||top>w.scroll.getScrollY()+w.scroll.getHeight()-dp(90))w.scroll.smoothScrollTo(0,Math.max(0,top-dp(50)));
  }
 }
 // Keep each Arabic word intact, including its marks and any attached end seal.
 class Passage extends View {
  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
  final ArrayList<Word> words=new ArrayList<>();
  int active=-1,hit=-1,step,base,previous=-1,rows;
  final float em;
  class Word {
   String text;int verse,row;float width,x,scale=1;Seal seal;
   Word(String s,int v,boolean last){
    text=s;verse=v;width=paint.getRunAdvance(s,0,s.length(),0,s.length(),true,s.length());
    if(last){seal=new Seal(verses.get(v).a);width+=1.18f*em;}
   }
  }
  Passage(int first,int end){
   super(w);paint.setTypeface(w.font);paint.setTextSize(w.size*.765f*w.getResources().getDisplayMetrics().scaledDensity);
   em=paint.getTextSize();step=(int)Math.ceil(em*1.96f);base=Math.round(em*1.32f);
   StringBuilder desc=new StringBuilder();
   for(int k=first;k<end;k++){
    Book.Verse v=verses.get(k);desc.append(v.text).append(" ").append(ar(v.a)).append(" ");
    String[] parts=v.text.trim().split(" +");
    for(int i=0;i<parts.length;i++)words.add(new Word(parts[i],k,i==parts.length-1));
   }
   setContentDescription(desc);setOnClickListener(x->toggle());setOnLongClickListener(x->{if(hit>=0)menu(hit);else pick();return true;});
  }
  public boolean onTouchEvent(MotionEvent e){
   if(e.getActionMasked()==MotionEvent.ACTION_DOWN){
    hit=-1;
    for(Word a:words)if(a.row==(int)(e.getY()/step)&&e.getX()>=a.x&&e.getX()<=a.x+a.width*a.scale){hit=a.verse;break;}
    if(hit<0)return false;
   }
   return super.onTouchEvent(e);
  }
  protected void onMeasure(int spec,int h){
   int width=MeasureSpec.getSize(spec);
   if(width!=previous){layoutWords(Math.max(1,width));previous=width;}
   setMeasuredDimension(width,rows*step);
  }
  // Choose breaks across the whole paragraph to avoid wide gaps and orphan endings.
  void layoutWords(int width){
   int n=words.size();float[] cost=new float[n+1];int[] next=new int[n];
   for(int i=n-1;i>=0;i--){
    float sum=0;cost[i]=Float.MAX_VALUE;
    for(int j=i;j<n;j++){
     sum+=words.get(j).width;
     int gaps=j-i;if(gaps>0&&sum+gaps*.14f*em>width)break;
     float d=(width-sum)/em;
     float err=gaps==0?Math.max(0,d):d/gaps-.29f;
     float penalty=err*err*(err<0?5:1);
     if(j==n-1)penalty=i==0?0:Math.max(0,(width*.52f-sum)/em)*.18f;
     float score=cost[j+1]+penalty+.075f;
     if(score<cost[i]){cost[i]=score;next[i]=j+1;}
    }
   }
   rows=0;
   for(int i=0;i<n;i=next[i]){
    int end=next[i];float sum=0;
    for(int k=i;k<end;k++)sum+=words.get(k).width;
    int gaps=end-i-1;
    float gap=gaps==0?0:(width-sum)/gaps;
    if(end==n)gap=Math.min(gap,.31f*em);
    float right=end==n?(width+Math.min(width,sum+gap*gaps))/2f:width;
    for(int k=i;k<end;k++){
     Word a=words.get(k);a.row=rows;a.scale=Math.min(1,width/a.width);
     a.x=Math.max(0,right-a.width*a.scale);right=a.x-gap;
     if(k==0||words.get(k-1).verse!=a.verse)tops[a.verse]=rows*step;
    }
    rows++;
   }
  }
  protected void onDraw(Canvas c){
   for(Word a:words){
    paint.setColor(a.verse==active||a.verse==selected?w.mint:w.season.light?w.white:0xfff2f1f3);
    c.save();c.translate(a.x,a.row*step);c.scale(a.scale,1);
    if(a.seal!=null)a.seal.draw(c,"",0,0,0,0,base,step,paint);
    String s=a.text;c.drawTextRun(s,0,s.length(),0,s.length(),a.seal==null?0:1.18f*em,base,true,paint);
    c.restore();
   }
  }
 }
 void restore(){
  w.scroll.post(()->{
   if(w.readerUI!=this)return;
   if(w.position()>0)w.scroll.scrollTo(0,y(w.position()));
   w.scroll.setOnScrollChangeListener((v,x,yy,ox,oy)->{
    if(w.listen.current>=0||w.readerUI!=this)return;
    int i=0;while(i+1<views.length&&y(i+1)<=yy+dp(6))i++;
    if(yy>0&&yy+w.scroll.getHeight()>=w.root.getHeight()-dp(3)){
     int end=views.length-1;while(end>i&&verses.get(end-1).s==verses.get(end).s)end--;
     if(end>i)i=end;
    }
    if(i!=w.position())save(i);
   });
  });
 }
}
