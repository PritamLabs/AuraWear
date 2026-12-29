package in.aurawear.lab;
import java.nio.*;
import java.time.*;
import java.util.*;
final class Health {
 static final String[] names={"Activity","Heart rate","SpO₂","Sleep","Stress"};
 final String[] values={"Not read","Not read","Not read","Not read","Not read"};
 final boolean[] success=new boolean[names.length];
 final String[] lastValid=new String[names.length];
 boolean valid;
 int index,seq,received,expected,hr,count,packets;
 byte[] frame;
 LocalDate day;
 String totals;
 static ByteBuffer le(byte[] b){return ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);}
 static byte[] locate(boolean start){
  byte[] b=new byte[20];b[0]=3;b[1]=18;b[2]=(byte)(start?170:85);b[3]=8;return b;
 }
 byte[] request(int part,int serial){
  return request(part,serial,false);
 }
 byte[] request(int part,int serial,boolean history){
  valid=success[part]=false;index=part;seq=serial;received=expected=hr=count=packets=0;frame=null;day=null;totals=null;
  values[index]="Reading…";
  if(part==3)return new byte[]{8,4,1};
  if(part<2)return new byte[]{8,(byte)(part==0?3:7),1};
  byte[] raw=new byte[18];
  le(raw).putInt(0xaddaadda).put((byte)1).putShort((short)16).putShort((short)4).putShort((short)seq)
   .put(new byte[]{0,(byte)(part==4?16:1),(byte)(history?0:1),0,0}).putShort((short)Alerts.crc(raw,0,16));
  return Alerts.chunk(raw,0);
 }
 static LocalDate date(ByteBuffer b,int i){
  int year=b.getShort(i)&65535;
  if(year<2000||year>2100)return null;
  try{return LocalDate.of(year,b.get(i+2)&255,b.get(i+3)&255);}catch(DateTimeException e){return null;}
 }
 boolean reading(String value){
  if(lastValid[index]==null||value.substring(0,10).compareTo(lastValid[index].substring(0,10))>=0)lastValid[index]=value;
  valid=success[index]=true;return done(value);}
 boolean done(String value){values[index]=value;frame=null;return true;}
 boolean accept(byte[] b){
  if(b==null||b.length<2)return false;
  if(index==2||index==4)return storedPart(b);
  if(b[0]!=8)return false;
  if((b[1]&255)==238){
   if((index==3||index==0)&&totals!=null)return reading(totals);
   if(index==1&&day!=null&&count<expected)return done("Incomplete pulse record");
   if(index==1&&hr>0)return reading(day+"  •  "+hr+" bpm (last stored)");
   if(index==1&&day!=null&&expected==0)return done(day+"  •  No saved samples reported");
   if(index==1&&day!=null)return done("No usable sample • "+count+"/"+expected+" received");
   return done("No usable record • "+packets+" data packets");
  }
  if(b[1]!=(index==0?3:index==3?4:7)||b.length<4)return false;
  packets++;
  ByteBuffer r=le(b);
  int kind=b[2]&255;
  if(kind==1){
   day=null;totals=null;hr=count=expected=0;
   if(b.length>=(index==0?13:14)){
    day=date(r,4);
    if(index==3&&day!=null){
     int minutes=r.getShort(10)&65535;
     if(minutes>0&&minutes<=1440)totals=day+"  •  "+minutes/60+" h "+minutes%60+" min";
    }
    if(index==1)expected=r.getShort(11)&65535;
   }
  }else if(day!=null&&index==0&&kind==2&&b.length>=20){
   int steps=r.getInt(4),cal=r.getInt(8),distance=r.getInt(12),minutes=r.getInt(16);
   if(steps>=0&&cal>=0&&distance>=0&&minutes>=0)
    totals=day+"  •  "+steps+" steps\nCalories "+cal+"  •  Distance "+distance+"\nActive time "+minutes+" min";
  }else if(day!=null&&index==1&&kind>=3){
   int end=4+(b[3]&255);
   if(end>b.length||(end&1)!=0)return done("Incomplete pulse packet");
   for(int p=5;p<end&&count<expected;p+=2){
    int n=b[p]&255;
    if(n>0){count++;hr=n==255?0:n;}
   }
  }
  return false;
 }
 boolean storedPart(byte[] b){
  if(b[0]!=51)return false;
  if(frame==null){
   if((b[1]&255)!=218)return false;
   frame=new byte[11];received=0;
  }
  int pos=1;
  if(received<11){
   int take=Math.min(11-received,b.length-1);
   System.arraycopy(b,1,frame,received,take);received+=take;pos+=take;
   if(received<11)return false;
   ByteBuffer header=le(frame);
   if(header.getInt(0)!=0xaddaadda||frame[4]!=1||header.getShort(7)!=4||(header.getShort(9)&65535)!=seq){
    frame=null;received=0;return false;
   }
   int len=(header.getShort(5)&65535)+2;
   if(len<14||len>16384)return done("Invalid length");
   frame=Arrays.copyOf(frame,len);
  }
  int take=Math.min(b.length-pos,frame.length-received);
  for(int j=pos+take;j<b.length;j++)if(b[j]!=0)return done("Unexpected packet size");
  System.arraycopy(b,pos,frame,received,take);
  received+=take;packets++;
  if(received<frame.length)return false;
  ByteBuffer r=le(frame);
  if(Alerts.crc(frame,0,received-2)!=(r.getShort(received-2)&65535))return done("Incomplete record • check failed");
  if(index==2&&received>=14&&r.get(12)==16)return done("Wrong record type");
  if(index==4&&received>=14&&(r.get(11)!=0||r.get(12)!=16))return done("Unexpected stress reply");
  if(received<25)return done("Short reply • no sample decoded");
  int n=r.getShort(16)&65535;
  if(index==4&&n>0){
   long declared=r.getInt(20)&0xffffffffL;
   // Some saved pages omit the length. Only accept an exact, CRC-checked payload then.
   if(declared==0?received!=40+6*n:declared<6L*n)return done("Incomplete stress data");
  }
  if(n==0)return done("No stored reading");
  if(received<46)return done("Incomplete sample");
  LocalDate d=date(r,25);
  if(d==null||n>(received-40)/6)return done("Incomplete or invalid stored record");
  long latest=-1;int level=0;
  for(int p=38,i=0;i<n;i++,p+=6){
   long time=r.getInt(p)&0xffffffffL;
   int value=r.get(p+4)&255;
   if(value>0&&value<=100&&time>=latest){latest=time;level=value;}
  }
  return level>0?reading(d+"  •  "+level+(index==4?" stress (last stored)":"% (last stored)")):done("No stored reading");
 }
}
