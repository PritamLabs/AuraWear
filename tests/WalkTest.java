package in.aurawear.lab;
import java.nio.charset.StandardCharsets;
final class WalkTest {
 public static void main(String[] args){
  Walk x=new Walk(500,0);
  String date="2026-12-29",prefix=date+"  •  ";
  x.accept("2026-12-28  •  320 steps",date,1);
  x.accept(prefix+"N/A",date,2);
  assert x.base==-1;
  x.accept(prefix+"5000 steps\nCalories 80",date,1000);
  assert x.base==5000&&x.steps()==0;
  x.accept(prefix+"5000 steps",date,21000);
  assert x.steps()==0;
  x.accept(prefix+"5500 steps",date,61000);
  assert x.steps()==500&&x.stats().contains("500 steps/min")&&x.stats().contains("✓");
  assert !x.expired(180999)&&x.expired(181000);
  x.accept(prefix+"20 steps",date,81000);
  assert x.ended&&x.steps()==500;
  assert Walk.quiet(22)&&Walk.quiet(6)&&!Walk.quiet(7)&&!Walk.quiet(21);
  assert java.util.Arrays.equals(Alerts.encode(8,null),Alerts.message(8,"Aura Wear","Test alert"));
  String body="💜".repeat(30);
  byte[] b=Alerts.message(5,"Aura Wear",body);
  assert Alerts.clean(body).getBytes(StandardCharsets.UTF_8).length==48;
  assert (Health.le(b).getShort(b.length-2)&65535)==Alerts.crc(b,0,b.length-2);
  assert b.length==87;
 }
}
