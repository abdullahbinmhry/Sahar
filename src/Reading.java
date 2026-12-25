package app.injaz.musahar;
import java.util.*;
class Reading {
 static int target(int left,long days){return (int)Math.ceil(left/(double)Math.max(1,days));}
 static int start(int index,int people){return 1+604*index/people;}
 static int share(int pages,int i){return pages/5+(i<pages%5?1:0);}
 static int next(Set<String> finished){
  for(int i=1;i<=604;i++)if(!finished.contains(""+i))return i;
  return 0;
 }
 static String audio(String reader,int s,int a){
  return String.format(Locale.US,"https://everyayah.com/data/%s/%03d%03d.mp3",reader,s,a);
 }
 static String tafsir(int s,int a){return "https://api.alquran.cloud/v1/ayah/"+s+":"+a+"/ar.muyassar";}
}
