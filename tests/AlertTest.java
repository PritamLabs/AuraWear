package in.aurawear.lab;
import java.util.*;
class AlertTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  check(Retry.seconds(false,3)==-1&&Retry.seconds(true,3)==24&&Retry.seconds(true,0)==3&&Retry.seconds(true,100)==60);
  check(Alerts.crc("123456789".getBytes(),0,9)==0x29b1);
  for(int app=-1;app<Alerts.labels.length;app++){
   byte[] b=Alerts.encode(10,app<0?null:Alerts.labels[app]);
   check(b[7]==11&&b[9]==10&&b.length==2+b[5]);
   for(int pos=0;pos<b.length;pos+=19){
    byte[] a=Alerts.chunk(b,pos);
    check(a.length<=20&&a[0]==51&&Arrays.equals(Arrays.copyOfRange(a,1,a.length),Arrays.copyOfRange(b,pos,Math.min(pos+19,b.length))));
   }
  }
  byte[] ack=Alerts.chunk(Alerts.encode(10,null),0);
  ack=Arrays.copyOf(ack,15);ack[6]=12;
  int c=Alerts.crc(ack,1,13);ack[13]=(byte)c;ack[14]=(byte)(c>>8);
  check(Alerts.reply(ack,10)==0&&Alerts.reply(ack,11)==-1);
  Alerts.Ack parser=new Alerts.Ack();
  for(int split=2;split<ack.length;split++){
   check(parser.accept(Arrays.copyOf(ack,split),10)==-1);
   byte[] rest=Arrays.copyOfRange(ack,split-1,ack.length);
   rest[0]=51;check(parser.accept(rest,10)==0);
  }
  check(parser.accept(Arrays.copyOf(ack,20),10)==0&&parser.accept(ack,11)==-1);
  byte[] extra=Arrays.copyOf(ack,16);extra[15]=1;check(parser.accept(extra,10)==-1);
  check(Alerts.chunk(new byte[400],0,517).length==244);
  check(Alerts.chunk(new byte[400],0,0).length==20);
  Alerts.Pending p=new Alerts.Pending("Test",12);
  check(!p.expired(60011)&&p.expired(60012));
  ack[12]=1;check(parser.accept(ack,10)==-1);check(Alerts.reply(ack,10)==-1);
  AlertQueue q=new AlertQueue();
  check(!q.allows("example.app"));q.picks[0]=true;check(q.allows("com.whatsapp"));
  q.all=true;check(q.allows("example.app")&&!q.allows("in.aurawear.lab"));
  q.offer("example.app",100);q.offer("example.app",200);q.offer("other",250);
  check("example.app".equals(q.poll(300)));q.mark("example.app",300);
  q.offer("example.app",500);check("other".equals(q.poll(600))&&q.poll(610)==null);
  q.offer("other",700);q.all=false;check(q.poll(800)==null);
  q.all=true;for(int i=0;i<25;i++)q.offer("new"+i,900);
  check(q.pending.size()==12&&q.poll(31000)==null);
  q.reset();check(!q.allows("com.whatsapp"));
  check(Alerts.clean("फ़ोन🔥".repeat(20)).getBytes("UTF-8").length<=48);
  check(Alerts.clean("A\nB").equals("AB"));
  check(new String(Alerts.encode(11,"Signal"),"UTF-8").contains("Signal"));
  System.out.println("All apps, opt-in, queue and Unicode tests passed");
  System.out.println("Alert framing, checksum, response tests passed");
 }
}
