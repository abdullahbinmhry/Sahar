import java.nio.file.*;
import java.util.*;
public class TimingTest {
 public static void main(String[] args)throws Exception{
  List<String> times=Files.readAllLines(Paths.get("assets/salimi.txt"));
  assert times.size()==114;
  int[] counts=new int[115];
  for(String s:Files.readAllLines(Paths.get("assets/quran.txt")))if(s.matches("^[0-9]+[|].*"))counts[Integer.parseInt(s.split("[|]")[0])]++;
  int total=0;
  for(int i=1;i<=114;i++){
   String[] starts=times.get(i-1).split(" ");assert starts.length==counts[i];
   int prev=-1;for(String v:starts){int n=Integer.parseInt(v);assert n>prev;prev=n;total++;}
  }
  assert total==6236;System.out.println("Checked all 6236 offsets");
 }
}
