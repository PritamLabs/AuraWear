package in.aurawear.lab;
import java.util.*;
final class AutoTarget {
 static boolean canStart(boolean enabled,boolean running,boolean starting,boolean pairing,boolean scanning){
  return enabled&&!running&&!starting&&!pairing&&!scanning;
 }
 static String choose(String saved,Set<String> candidates){
  if(saved!=null&&!saved.isEmpty())return candidates.contains(saved)?saved:null;
  return candidates.size()==1?candidates.iterator().next():null;
 }
 static boolean retrySetup(int failures,int pair,boolean requestedPair,boolean blocked){
  return failures<2&&pair==-1&&!requestedPair&&!blocked;
 }
}
