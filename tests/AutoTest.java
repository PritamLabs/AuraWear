package in.aurawear.lab;
import java.util.*;
class AutoTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  Set<String> candidates=new HashSet<>();
  check(AutoTarget.choose("",candidates)==null);
  candidates.add("BLE");
  check("BLE".equals(AutoTarget.choose("",candidates)));
  check(AutoTarget.choose("OLD",candidates)==null);
  candidates.add("CALLS");
  check(AutoTarget.choose("",candidates)==null);
  check("BLE".equals(AutoTarget.choose("BLE",candidates)));
  for(int n=0;n<32;n++)check(AutoTarget.canStart((n&1)>0,(n&2)>0,(n&4)>0,(n&8)>0,(n&16)>0)==(n==1));
  for(int n=0;n<4;n++)check(AutoTarget.retrySetup(n,-1,false,false)==(n<2));
  check(!AutoTarget.retrySetup(0,0,false,false)&&!AutoTarget.retrySetup(0,1,false,false));
  check(!AutoTarget.retrySetup(0,-1,true,false)&&!AutoTarget.retrySetup(0,-1,false,true));
  System.out.println("Saved BLE target, ambiguity, busy guards, setup retries and pairing exclusions passed");
 }
}
