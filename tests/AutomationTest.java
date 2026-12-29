package in.aurawear.lab;
class AutomationTest {
 public static void main(String[] args){
  Automation a=new Automation();a.connected(0);
  assert a.due(100000)==0 && a.due(300000)==1;
  a.configure(0,30,true);
  assert a.due(14999)==0 && a.due(15000)==2;
  assert a.delay(20000)==3000 && a.due(30000)==2;
  a.started(2,30000);assert a.due(35000)==3;
  a.started(3,35000);assert a.due(300000)==1;
  a.started(1,300000);a.connected(500000);
  assert a.due(501000)==0 && a.due(1830000)==2;
  assert a.sleep==21635000;
  a.configure(0,0,true); assert !a.includeSleep && a.due(50000)==0;
  a.configure(0,1,true);assert a.interval==0;
  a.configure(0,15,false);long first=a.health;
  a.configure(4000,15,true);assert a.health==first;
  assert a.due(15000)==2;
  a.started(2,15000);a.completed(16000,0);
  assert a.health==76000&&a.retrying;
  a.started(2,76000);a.completed(77000,0);
  assert a.health==915000&&!a.retrying&&a.attempts==2;
  a.configure(80000,0,false);assert a.due(80000)!=2;
  for(int n=1;n<=4;n++){
   Automation partial=new Automation();partial.connected(0);partial.configure(0,60,false);
   partial.started(2,15000);partial.completed(20000,n);
   assert partial.retrying==(n<4);
   if(n<4){
    assert partial.due(79999)==0&&partial.due(80000)==2;
    partial.started(2,80000);partial.completed(81000,0);
   }
   assert !partial.retrying&&partial.health==3615000;
  }
  Automation q=new Automation();q.connected(0);q.tracking(0,true,true);
  assert q.due(0)==4;q.started(4,0);assert q.due(500)==5;q.started(5,500);
  assert q.due(19999)==0&&q.due(20000)==4;
  q.tracking(21000,true,false);assert q.due(119999)==0&&q.due(120000)==4;
  q.tracking(30000,true,true);assert q.due(30000)==4;q.started(4,30000);
  assert q.due(30001)==5;q.started(5,30001);q.tracking(31000,true,true);
  assert q.due(31000)==0;
  q.configure(32000,15,false);assert q.due(47000)==2;
  q.started(2,47000);assert q.due(47001)==0;
  q.tracking(48000,false,true);assert q.due(80000)==0;
  q.configure(90000,15,false);q.started(2,105000);q.pending=16;q.completed(130000,3);
  q.started(4,163000);assert q.due(166000)==0&&q.delay(166000)>3000;
  assert q.due(190000)==2;
  q.connected(200000);
  assert !q.retrying&&q.pending==0&&q.health==215000;
  q.tracking(200000,true,true);q.started(Automation.STEPS,200000);q.tracking(201000,true,true);
  assert q.steps==220000;
  System.out.println("Automation opt-in, reconnect, busy deferral and pacing passed");
 }
}
