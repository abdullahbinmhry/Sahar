package app.injaz.musahar;
import android.app.*;
import android.content.*;
import android.database.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.provider.OpenableColumns;
import android.text.*;
import android.widget.*;
import java.io.*;
import java.util.*;
public class Cards extends ContentProvider {
 static final String AUTH="app.injaz.musahar.share";
 public boolean onCreate(){return true;}
 public String getType(Uri u){return "image/png";}
 public Uri insert(Uri u,ContentValues c){throw new UnsupportedOperationException();}
 public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
 public int update(Uri u,ContentValues c,String s,String[] a){throw new UnsupportedOperationException();}
 File file(Uri u){
  String n=u.getLastPathSegment();
  if(!AUTH.equals(u.getAuthority())||n==null||!n.matches("[a-f0-9-]{36}\\.png")||u.getPathSegments().size()!=1)throw new IllegalArgumentException();
  return new File(getContext().getCacheDir(),"cards/"+n);
 }
 public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{
  if(!"r".equals(mode))throw new FileNotFoundException();
  return ParcelFileDescriptor.open(file(u),ParcelFileDescriptor.MODE_READ_ONLY);
 }
 public Cursor query(Uri u,String[] keys,String sel,String[] args,String order){
  File f=file(u);if(keys==null)keys=new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};
  MatrixCursor c=new MatrixCursor(keys);MatrixCursor.RowBuilder row=c.newRow();
  for(String key:keys){if(OpenableColumns.SIZE.equals(key))row.add(f.length());else if(OpenableColumns.DISPLAY_NAME.equals(key))row.add("Sahar.png");else row.add(null);}
  return c;
 }
 static class Card {
  Typeface font;String heading,date;SpannableStringBuilder body=new SpannableStringBuilder();int count,goal;
  Card(Wird w,int n){
   font=w.font;season=w.season.kind;
   if(n==-2){
    count=w.extra.count();goal=w.extra.goal();heading="وِرد اليوم";date=w.day;
    body.append(count>=goal&&count>0?"أتممت وِردي اليوم\nالحمد لله":"وِردي من القرآن الكريم");
   }else{
    List<Book.Verse> vs=w.book.pages.get(w.page);
    heading=n==-1?"القرآن الكريم   •   صفحة "+Reader.ar(w.page):"سورة "+w.book.names[vs.get(n).s]+"   •   الآية "+Reader.ar(vs.get(n).a);
    if(n>=0)Reader.append(body,vs.get(n));
    else for(Book.Verse v:vs){
     if(body.length()>0)body.append(v.a==1?"\n":" ");
     if(v.a==1||body.length()==0)body.append("﴿ سورة "+w.book.names[v.s]+" ﴾\n");
     Reader.append(body,v);
    }
   }
  }
  final int season;
  Card(Wird w,String title,String content){
   font=w.font;season=w.season.kind;heading=title;body.append(content);
  }
  StaticLayout lines(CharSequence text,float size,int width,int color){
   TextPaint p=new TextPaint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);p.setTextSize(size);p.setTypeface(font);
   return StaticLayout.Builder.obtain(text,0,text.length(),p,width).setTextDirection(TextDirectionHeuristics.RTL).setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(true).setLineSpacing(0,.86f).build();
  }
  void center(Canvas c,StaticLayout text,float y){
   c.save();c.translate((1080-text.getWidth())/2f,y-text.getHeight()/2f);text.draw(c);c.restore();
  }
  void star(Canvas c,float x,float y,float r,Paint p){
   Path s=new Path();s.moveTo(x,y-r);s.quadTo(x+r*.12f,y-r*.14f,x+r,y);
   s.quadTo(x+r*.12f,y+r*.14f,x,y+r);s.quadTo(x-r*.12f,y+r*.14f,x-r,y);s.quadTo(x-r*.12f,y-r*.14f,x,y-r);c.drawPath(s,p);
  }
  Bitmap draw(){
   final int h=1920;
   int[] palette=Season.colors[season];int base=palette[0],accent=palette[2],gold=palette[3],muted=palette[4];
   Bitmap b=Bitmap.createBitmap(1080,h,Bitmap.Config.ARGB_8888);
   Canvas c=new Canvas(b);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   c.drawColor(base);
   boolean dense=body.length()>450;
   int top=dense?210:470;
   if(!dense){
    new Landscape.Scene(season).draw(c,1080,432,false);
    p.setShader(new LinearGradient(0,344,0,432,base&0xffffff,base,Shader.TileMode.CLAMP));
    c.drawRect(0,344,1080,432,p);p.setShader(null);
   }else{
    p.setColor(gold);star(c,540,114,15,p);star(c,580,114,5,p);star(c,500,114,5,p);
   }
   p.setShader(new RadialGradient(540,1910,900,Shell.blend(base,palette[1],.85f),base,Shader.TileMode.CLAMP));
   c.drawRect(0,1010,1080,h,p);p.setShader(null);
   StaticLayout title=lines(heading,54,916,accent);
   if(title.getLineCount()>1)title=lines(heading,40,920,accent);
   center(c,title,top);
   p.setColor(Shell.blend(base,accent,.46f));p.setStrokeWidth(2);
   c.drawLine(360,top+94,509,top+94,p);c.drawLine(571,top+94,720,top+94,p);
   p.setColor(gold);star(c,540,top+94,12,p);
   int low=top+133,high=goal>0?1150:1580;
   int lo=8,hi=body.length()<60?98:body.length()<130?81:71;
   StaticLayout text=null;
   while(lo<=hi){
    int size=(lo+hi)/2;
    StaticLayout trial=lines(body,size,dense?946:892,0xfff6f8ff);
    if(trial.getHeight()<=high-low){text=trial;lo=size+1;}else hi=size-1;
   }
   if(text==null)throw new IllegalArgumentException();
   center(c,text,(low+high)/2-10);
   if(goal>0){
    center(c,lines(Reader.ar(count)+" من "+Reader.ar(goal)+" صفحات",56,900,gold),1240);
    p.setColor(Shell.blend(base,muted,.25f));c.drawRoundRect(200,1330,880,1346,8,8,p);
    p.setColor(accent);c.drawRoundRect(880-680f*Math.min(1f,count/(float)goal),1330,880,1346,8,8,p);
   }
   if(date!=null){
    p.setTextAlign(Paint.Align.CENTER);p.setTextSize(30);p.setColor(muted);c.drawText(date,540,1530,p);
   }
   p.setColor(Shell.blend(base,muted,.28f));c.drawLine(225,1634,855,1634,p);
   StaticLayout signature=lines("تطبيق سَحَر",55,650,gold);
   c.save();c.translate(-56,0);center(c,signature,1720);c.restore();
   new Brand().paint(c,540+signature.getLineWidth(0)/2+13,1731,86,1);
   return b;
  }
 }
 static void show(Wird w,int n){
  show(w,new Card(w,n));
 }
 static void branded(Wird w,String title,String text){show(w,new Card(w,title,text));}
 static void show(Wird w,Card data){

  ProgressBar spin=new ProgressBar(w);AlertDialog wait=new AlertDialog.Builder(w).setView(spin).show();
  new Thread(()->{
   try{
    Bitmap b=data.draw();File dir=new File(w.getCacheDir(),"cards");dir.mkdirs();File[] list=dir.listFiles();
    if(list!=null)for(File old:list)if(System.currentTimeMillis()-old.lastModified()>86400000)old.delete();
    File f=new File(dir,UUID.randomUUID()+".png");
    try(OutputStream out=new FileOutputStream(f)){if(!b.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException();}
    w.runOnUiThread(()->{
     if(!wait.isShowing()||w.isFinishing()||w.isDestroyed())return;wait.dismiss();
     ImageView img=new ImageView(w);img.setAdjustViewBounds(true);img.setMaxHeight((int)(w.getResources().getDisplayMetrics().heightPixels*.64));img.setImageBitmap(b);img.setBackgroundColor(Season.colors[data.season][0]);
     new AlertDialog.Builder(w).setView(img).setPositiveButton("مشاركة",(d,k)->{
      Uri u=Uri.parse("content://"+AUTH+"/"+f.getName());
      Intent send=new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM,u).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      send.setClipData(ClipData.newRawUri("Sahar",u));
      try{w.startActivity(Intent.createChooser(send,"مشاركة الصورة"));}catch(Exception e){w.note("تعذّر فتح المشاركة");}
     }).setNeutralButton("حفظ الصورة",(d,k)->{
      w.p.edit().putString("export",f.getName()).apply();
      try{w.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/png").putExtra(Intent.EXTRA_TITLE,"Sahar.png"),721);}catch(Exception e){w.note("تعذّر فتح الحفظ");}
     }).setNegativeButton("رجوع",null).show();
    });
   }catch(Exception e){w.runOnUiThread(()->{if(!w.isDestroyed()){wait.dismiss();w.note("تعذّر إنشاء الصورة");}});}
  }).start();
 }
}
