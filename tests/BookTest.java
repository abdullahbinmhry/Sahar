package app.injaz.musahar;
import java.io.*;
import java.util.*;
public class BookTest{
 public static void main(String[] args)throws Exception{
  Book b=new Book(new FileInputStream("assets/quran.txt"),new FileInputStream("assets/pages.txt"),new FileInputStream("assets/names.txt"));
  int total=0,s=0,a=0;
  for(int i=1;i<=604;i++){
   assert !b.pages.get(i).isEmpty();
   for(Book.Verse v:b.pages.get(i)){
    if(v.s!=s){s++;a=0;assert b.first[s]==i;assert !b.names[s].isEmpty();}
    assert v.s==s&&v.a==++a&&!v.text.isEmpty();total++;
   }
  }
  assert s==114&&total==6236;
  for(int j=112;j<=114;j++)assert b.surah(j).chars().filter(c->c=='﴿').count()==j-108;
  Set<String> set=new HashSet<>();set.add("1");set.add("1");assert Book.progress(set,5)==20;
  set.add("2");assert Book.progress(set,1)==100;set.remove("2");assert Book.progress(set,2)==50;
  System.out.println("Book, page counts, three surahs, progress OK");
 }
}
