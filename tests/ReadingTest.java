package app.injaz.musahar;
import java.util.*;
public class ReadingTest{
 public static void main(String[] args){
  for(int days=1;days<=365;days++){
   int left=604;
   for(int i=days;i>0;i--){
    int n=Reading.target(left,i);
    assert n>=0&&n<=left;
    if(i==days&&days>1)continue;
    left-=n;
   }
   assert left==0;
  }
  for(int n=0;n<=604;n++){
   int total=0;
   for(int i=0;i<5;i++)total+=Reading.share(n,i);
   assert total==n;
  }
  for(int k=2;k<=30;k++){
   int prev=0;
   for(int i=0;i<k;i++){
    int start=Reading.start(i,k),end=Reading.start(i+1,k)-1;
    assert start==prev+1&&end>=start&&end<=604;prev=end;
   }
   assert prev==604;
  }
  Set<String> f=new HashSet<>();for(int i=1;i<=604;i++){assert Reading.next(f)==i;f.add(""+i);}
  assert Reading.next(f)==0;f.remove("52");assert Reading.next(f)==52;
  assert Reading.target(604,30)==21&&Reading.target(604,28)==22;
  assert Reading.audio("Husary_128kbps",2,255).equals("https://everyayah.com/data/Husary_128kbps/002255.mp3");
  assert Reading.tafsir(114,6).equals("https://api.alquran.cloud/v1/ayah/114:6/ar.muyassar");
  System.out.println("All plans, missed days, family ranges, prayer allocations, endpoints OK");
 }
}
