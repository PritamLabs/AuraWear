package in.aurawear.lab;
class PowerTest{
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  BluetoothPrompt p=new BluetoothPrompt();
  check(p.next(false,false)==71);p.leave();check(p.next(false,false)==0);
  p.result(true);check(p.next(true,false)==72);
  p.leave();check(p.next(true,false)==0);
  p.result(false);check(p.next(true,false)==0);
  p.leave();check(p.next(true,false)==72);p.result(true);
  check(p.next(true,true)==1);check(p.next(true,true)==0);
  p.leave();check(p.next(true,true)==1);
  p=new BluetoothPrompt();p.scan=true;check(p.next(false,false)==71);p.result(false);
  check(!p.scan&&p.next(false,false)==0);p.leave();check(p.next(false,false)==0);
  System.out.println("Bluetooth prompt, permission, cancellation, reopen and enabled paths passed");
 }
}
