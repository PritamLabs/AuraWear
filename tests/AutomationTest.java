package in.aurawear.lab;
class AutomationTest {
 public static void main(String[] args){
  Automation a=new Automation();a.connected(0);
  assert a.due(100000)==0 && a.due(300000)==1;
  a.configure(0,30,true);
  assert a.due(14999)==0 && a.due(15000)==2;
  assert a.delay(20000)==12000 && a.due(30000)==2;
  a.started(2,30000);assert a.due(35000)==3;
  a.started(3,35000);assert a.due(300000)==1;
  a.started(1,300000);a.connected(500000);
  assert a.due(501000)==0 && a.due(1830000)==2;
  assert a.sleep==21635000;
  a.configure(0,0,true); assert !a.includeSleep && a.due(50000)==0;
  a.configure(0,1,true);assert a.interval==0;
  System.out.println("Automation opt-in, reconnect, busy deferral and pacing passed");
 }
}
