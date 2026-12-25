package app.injaz.musahar;
import java.io.*;
import java.util.*;
public class Book {
 final String[] names=new String[115]; final int[] first=new int[115];
 final List<List<Verse>> pages=new ArrayList<>();
 static class Verse {
  int s,a;String text;
  Verse(int s,int a,String text){this.s=s;this.a=a;this.text=text;}
 }
 static BufferedReader read(InputStream stream)throws IOException{return new BufferedReader(new InputStreamReader(stream,"UTF-8"));}
 public Book(InputStream q,InputStream idx,InputStream n)throws IOException{
  for(int i=0;i<=604;i++)pages.add(new ArrayList<>());
  try(BufferedReader in=read(q);BufferedReader map=read(idx);BufferedReader titles=read(n)){
   for(int i=1;i<=114;i++)names[i]=titles.readLine();
   int total=0;String line;
   while((line=in.readLine())!=null){
    if(line.isEmpty()||line.startsWith("#"))continue;
    String[] parts=line.split("[|]",3);
    int s=Integer.parseInt(parts[0]),a=Integer.parseInt(parts[1]),page=Integer.parseInt(map.readLine());
    if(a==1)first[s]=page;
    pages.get(page).add(new Verse(s,a,parts[2]));total++;
   }
   if(total!=6236||names[114]==null||map.readLine()!=null)throw new IOException("Incomplete");
  }
 }
 String surah(int s){
  StringBuilder b=new StringBuilder();
  for(int i=first[s];i<=604;i++)for(Verse v:pages.get(i)){
   if(v.s>s)return b.toString();
   if(v.s==s)b.append(v.text).append(" ﴿").append(v.a).append("﴾ ");
  }
  return b.toString();
 }
 static String key(String date,int position){return date+"-"+position;}
 static int progress(Set<String> read,int goal){return Math.min(100,100*read.size()/goal);}
}
