package in.aurawear.lab;
final class BluetoothPrompt {
 static final int NEARBY=71, ENABLE=72;
 int pending;
 boolean handled,asked,scan;
 int next(boolean allowed,boolean enabled){
  if(pending!=0||handled)return 0;
  if(!allowed){
   if(asked){handled=true;return 0;}
   asked=true;return pending=NEARBY;
  }
  if(!enabled)return pending=ENABLE;
  handled=true;return 1;
 }
 void result(boolean ok){
  pending=0;
  if(!ok){handled=true;scan=false;}
 }
 void leave(){if(pending==0)handled=false;}
}
