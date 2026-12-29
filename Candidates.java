package in.aurawear.lab;
import java.util.*;
final class Candidates<T> {
 final Map<String,Map<T,Integer>> groups=new LinkedHashMap<>();
 boolean add(String name,T device,int rank){
  if((!Fastrack.matches(name)&&!"Suffix match".equals(name))||rank<1)return false;
  String key=name.trim().toUpperCase(Locale.ROOT);
  for(Map<T,Integer> m:groups.values())if(m.containsKey(device)){
   if(m.get(device)>=rank)return false;
   m.put(device,rank);return true;
  }
  groups.computeIfAbsent(key,k->new LinkedHashMap<>()).put(device,rank);
  return true;
 }
 List<T> ordered(String name){
  Map<T,Integer> m=groups.get(name);
  List<T> result=new ArrayList<>(m.keySet());
  result.sort((a,b)->Integer.compare(m.get(b),m.get(a)));
  return result;
 }
}
