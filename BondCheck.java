package in.aurawear.lab;
final class BondCheck {
 boolean started;
 String update(int state,long elapsed){
  if(state==12)return "Android paired";
  if(state==11)started=true;
  if(state==10&&started)return "Pairing ended without a bond";
  if(elapsed>=60000)return "Pairing unconfirmed after 60 s • check Android Bluetooth";
  return null;
 }
}
