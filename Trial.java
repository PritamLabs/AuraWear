package in.aurawear.lab;
import java.util.*;
final class Trial {
 static final String[] prompts={"Leave watch untouched","Short press side button twice, spaced apart","Turn crown both ways","Find Phone on watch if available"};
 static final int duration=prompts.length*10000;
 static final String[] ids={"27F7","27F2","2762","2763","2764"};
 static boolean supported(String service,String id){
  return ("27F0".equals(service)&&("27F7".equals(id)||"27F2".equals(id)))||
         ("2760".equals(service)&&("2762".equals(id)||"2763".equals(id)||"2764".equals(id)));
 }
 final Map<String,String> state=new LinkedHashMap<>();
 final Map<String,int[]> counts=new HashMap<>();
 Trial(){for(String id:ids){state.put(id,"absent");counts.put(id,new int[prompts.length]);}}
 void record(String id,long ms){
  if(ms>=0&&ms<duration&&"on".equals(state.get(id)))counts.get(id)[(int)(ms/10000)]++;
 }
 String render(){
  StringBuilder s=new StringBuilder("Idle / Button / Crown / Find Phone");
  for(String id:ids)s.append("\n").append(id).append("  ").append(state.get(id)).append("  ").append(Arrays.toString(counts.get(id)));
  int[] totals=new int[prompts.length];
  for(int[] row:counts.values())for(int i=0;i<row.length;i++)totals[i]+=row[i];
  s.append("\nTotal ").append(Arrays.toString(totals));
  return s.toString();
 }
}
