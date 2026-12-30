package in.aurawear.lab;
import java.nio.*;
import java.util.*;
import java.security.*;
public final class DialTest {
 static void ok(DialFlow f,int group,int cmd,int code){
  f.written();
  assert f.reply(group==209,new byte[]{(byte)group,(byte)cmd,(byte)code});
 }
 static void profile(DialFlow f,boolean extended){
  assert Arrays.equals(f.next(),new byte[]{2,9});
  byte[] response=new byte[13];response[0]=2;response[1]=9;response[2]=5;
  if(extended)response[12]=(byte)128;
  assert f.reply(false,response);
  f.written();
  assert f.extended==extended&&f.slots==5;
 }
 static void command(DialFlow f,int mode){
  byte[] packet=f.next();
  ByteBuffer d=ByteBuffer.wrap(packet).order(ByteOrder.LITTLE_ENDIAN);
  assert packet.length==(f.extended?16:7)&&packet[0]==3&&(packet[1]&255)==228&&packet[2]==mode&&d.getInt(3)==f.target&&f.target>0;
  if(f.extended)assert packet[7]==3&&d.getInt(8)==f.file.length&&d.getInt(12)==0;
 }
 static byte[] inventory(){
  ByteBuffer list=DialFlow.frame(28,14,2).put((byte)5);
  for(int i=0;i<5;i++)list.putInt(1+i).put((byte)(i==0?6:i==4?9:4));
  return list.array();
 }
 static DialFlow full(byte[] list,boolean ext){
  DialFlow f=new DialFlow(new byte[]{1,2,3},247);
  profile(f,ext);f.next();f.written();assert f.reply(false,list);return f;
 }
 static void paddedList(){
  byte[] packet=DialFlow.frame(40,14,2).put((byte)5).putInt(5).put((byte)6)
   .putInt(1).put((byte)1).putInt(4).put((byte)9).putInt(2).put((byte)1).putInt(3).put((byte)5).array();
  byte[] after=DialFlow.frame(32,14,2).put((byte)4).put(packet,3,15).put(packet,23,5).put((byte)77).array();
  for(int scenario=0;scenario<6;scenario++){
   DialFlow f=full(packet,true);assert f.choose(3);assert Arrays.equals(f.next(),new byte[]{14,2});
   byte[] second=Arrays.copyOf(packet,scenario==1?27:33);second[second.length-1]=99;
   if(scenario==2)second[22]=3;
   if(scenario==3)second[18]=4;
   f.written();assert f.reply(false,second);
   if(scenario>0&&scenario<4){assert f.ended()&&!f.removeSent&&f.next()==null;continue;}
   assert Arrays.equals(f.next(),new byte[]{3,(byte)228,2,2,0,0,0});
   ok(f,3,228,1);assert Arrays.equals(f.next(),new byte[]{14,2});
   byte[] check=Arrays.copyOf(after,scenario==4?22:32);
   if(scenario==5)check[18]=2;
   f.written();assert f.reply(false,check);
   if(scenario!=0){assert f.ended()&&f.next()==null&&!f.removed;continue;}
   assert f.removed&&f.target==2;command(f,1);
  }
  System.out.println("Padded 5/5 and 4/5 lists, ID 2, changed and truncated records passed");
 }
 static void reorder(){
  byte[] list=DialFlow.frame(28,14,2).put((byte)4).putInt(1).put((byte)1).putInt(2).put((byte)1)
    .putInt(5).put((byte)2).putInt(3).put((byte)13).array();
  int tests=0;
  for(int a=0;a<4;a++)for(int b=0;b<4;b++)for(int c=0;c<4;c++)for(int d=0;d<4;d++){
   if(a==b||a==c||a==d||b==c||b==d||c==d)continue;
   ByteBuffer out=DialFlow.frame(23,14,2).put((byte)4);
   for(int row:new int[]{a,b,c,d})out.put(list,3+5*row,5);
   DialFlow f=full(list,true);assert f.choose(3);
   f.next();f.written();assert f.reply(false,out.array());
   assert Arrays.equals(f.next(),new byte[]{3,(byte)228,2,3,0,0,0});tests++;
   DialFlow read=new DialFlow();read.doubleCheck=true;profile(read,true);
   for(byte[] data:new byte[][]{list,out.array()}){
    assert Arrays.equals(read.next(),new byte[]{14,2});read.written();assert read.reply(false,data);
   }
   assert read.ended()&&read.next()==null&&!read.removeSent;
   assert read.checkResult.contains(a==0&&b==1&&c==2?"match":"order changed");
   for(int pos=0;pos<4;pos++)for(int bit=1;bit<=128;bit*=2){
    byte[] changed=out.array().clone();changed[7+pos*5]^=bit;
    f=full(list,true);assert f.choose(3);f.next();f.written();assert f.reply(false,changed);
    assert f.ended()&&!f.removeSent&&f.next()==null;
   }
  }
  assert tests==24;System.out.println("24 reordered checks, read-only checks and 768 flag changes passed");
 }
 static void removal33(){
  for(int state=0;state<5;state++){
   byte[] list=DialFlow.frame(40,14,2).put((byte)4).putInt(1).put((byte)1).putInt(2).put((byte)1).putInt(5).put((byte)2).putInt(3).put((byte)13).array();
   DialFlow f=full(list,true);assert f.choose(3);f.next();f.written();assert f.reply(false,list);
   assert f.next()[2]==2;ok(f,3,228,33);
   assert f.checking33&&Arrays.equals(f.next(),new byte[]{14,2})&&f.next()==null;
   byte[] reply=list.clone();
   if(state==1||state==2)reply[2]=3;
   if(state==2)reply[3]=3;
   if(state==3)reply=Arrays.copyOf(reply,20);
   if(state==4)reply[8]=1;
   f.written();assert f.reply(false,reply);
   assert f.stillListed==(state==0)&&f.removed==(state==1);
   assert f.ended()&&f.offset==0&&f.next()==null&&f.receipt().contains("REMOVE 33");
  }
  System.out.println("REMOVE 33 read-only, unchanged, absent, malformed and unexpected lists passed");
 }
 static void photoUpdate(){
  for(int count:new int[]{4,5}){
   byte[] list=DialFlow.frame(40,14,2).put((byte)count).putInt(5).put((byte)2)
    .putInt(1).put((byte)1).putInt(2).put((byte)1).putInt(3).put((byte)13).putInt(4).put((byte)9).array();
   for(int scenario=0;scenario<6;scenario++){
    DialFlow f=full(list,true);
    assert !f.add()&&!f.choose(1)&&f.choose(3)&&f.target==3;
    assert Arrays.equals(f.next(),new byte[]{14,2});f.written();
    byte[] fresh=list.clone();if(scenario==0)fresh[22]=15;
    assert f.reply(false,fresh)&&!f.removeSent;
    if(scenario==0){assert f.ended()&&f.next()==null;continue;}
    assert Arrays.equals(f.next(),new byte[]{3,(byte)228,2,3,0,0,0});
    ok(f,3,228,scenario==3?3:1);
    if(scenario==3){assert f.ended()&&f.next()==null;continue;}
    assert Arrays.equals(f.next(),new byte[]{14,2});
    byte[] after=list.clone();after[2]=(byte)(count-1);
    if(count==5)System.arraycopy(list,23,after,18,5);
    if(scenario==4)after[3]=3;
    f.written();assert f.reply(false,scenario==5?list:after);
    if(scenario>=4){assert !f.removed&&f.ended()&&f.next()==null;continue;}
    assert f.removed&&f.target==3;
    command(f,1);ok(f,3,228,scenario==1?6:1);
    if(scenario==1)assert f.ended()&&f.next()==null&&f.offset==0;
    else assert f.stage==DialFlow.Stage.FILE;
    assert f.removeSent&&f.removed;
   }
   for(int flag:new int[]{12,15}){byte[] bad=list.clone();bad[22]=(byte)flag;assert full(bad,true).ended();}
   byte[] active=list.clone();active[7]=0;active[22]=15;
   DialFlow watch=full(active,true);
   assert watch.waiting()&&!watch.add()&&!watch.choose(3)&&watch.next()==null;
   for(int n=0;n<2;n++){
    assert watch.refreshPhoto()&&Arrays.equals(watch.next(),new byte[]{14,2});
    watch.written();assert watch.reply(false,n==0?active:list);
   }
   assert !watch.waiting()&&watch.next()==null&&!watch.removeSent&&watch.choose(3);
   watch=full(active,true);
   for(int n=0;n<20;n++){
    assert watch.refreshPhoto()&&Arrays.equals(watch.next(),new byte[]{14,2});
    watch.written();assert watch.reply(false,active);
   }
   assert !watch.refreshPhoto()&&!watch.removeSent&&!watch.choose(3);
   list[12]=13;assert full(list,true).ended();
  }
  System.out.println("4/5 and 5/5 Photo ID 3, confirmed removal, no fallback after rejection passed");
 }
 static void slots(){
  byte[] list=inventory();
  DialFlow f=full(list,true);
  assert f.stage==DialFlow.Stage.CHOOSE&&f.next()==null&&f.offset==0;
  assert !f.choose(0)&&!f.choose(1)&&!f.choose(-1)&&!f.choose(5)&&f.choose(4);
  assert Arrays.equals(f.next(),new byte[]{14,2});
  assert f.reply(false,list);f.written();
  assert Arrays.equals(f.next(),new byte[]{3,(byte)228,2,5,0,0,0});
  ok(f,3,228,1);assert Arrays.equals(f.next(),new byte[]{14,2});
  byte[] after=Arrays.copyOf(list,23);after[2]=4;
  f.written();assert f.reply(false,after)&&f.removed;
  ByteBuffer open=ByteBuffer.wrap(f.next()).order(ByteOrder.LITTLE_ENDIAN);
  assert open.get(2)==1&&open.getInt(3)==5&&open.get(7)==3&&open.getInt(8)==3&&open.getInt(12)==0;
  ok(f,3,228,1);f.next();ok(f,209,1,0);f.next();ok(f,209,5,10);
  f.next();f.written();
  assert f.reply(true,DialFlow.frame(11,209,2).put((byte)0).putInt(6).putInt(3).array());
  f.next();ok(f,209,3,0);
  ByteBuffer finish=ByteBuffer.wrap(f.next()).order(ByteOrder.LITTLE_ENDIAN);
  assert finish.get(2)==3&&finish.getInt(3)==5&&finish.getInt(12)==0;
  ok(f,3,228,1);assert f.stage==DialFlow.Stage.DONE;
  assert full(list,false).ended();
  f=full(list,true);assert f.choose(4);f.next();f.written();
  list[27]=15;list[7]=4;
  assert f.reply(false,list)&&f.ended()&&f.next()==null&&f.offset==0;
  assert full(list,true).waiting();
  for(int flags:new int[]{1,5,9}){
   list=inventory();list[27]=(byte)flags;
   for(int error:new int[]{0,1,2}){
    f=full(list,true);assert f.choose(4);f.next();f.written();assert f.reply(false,list);
    assert f.next()[2]==2;ok(f,3,228,error==0?3:1);
    if(error!=0){
     f.next();f.written();byte[] wrong=after.clone();wrong[3]=5;
     assert f.reply(false,error==1?list:wrong);
    }
    assert f.ended()&&f.next()==null&&!f.removed;
   }
  }
  list=inventory();list[27]=13;list[3]=7;assert full(list,true).ended();
  list=inventory();list[27]=12;assert full(list,true).ended();
  list=inventory();list[23]=1;assert full(list,true).ended();
  list=inventory();list[7]=4;assert full(list,true).ended();
  System.out.println("Full list, confirmed ID, changed list and protected faces passed");
 }
 static void add(DialFlow f){
  assert f.stage==DialFlow.Stage.CHOOSE&&f.next()==null&&f.add();
  assert Arrays.equals(f.next(),new byte[]{14,2});ok(f,14,2,0);
 }
 static void inspect(){
  for(int n:new int[]{0,4,5}){
   byte[] list=Arrays.copyOf(inventory(),3+5*n);list[2]=(byte)n;
   DialFlow f=new DialFlow();profile(f,true);
   assert Arrays.equals(f.next(),new byte[]{14,2});
   f.written();assert f.reply(false,list);
   assert f.stage==DialFlow.Stage.DONE&&f.next()==null&&!f.add()&&!f.choose(4);
   assert f.report().contains(n+" / 5");
  }
  byte[] four=Arrays.copyOf(inventory(),23);four[2]=4;four[22]=9;
  DialFlow f=full(four,true);
  assert f.room()&&!f.choose(3)&&f.next()==null&&f.add();
  f.next();f.written();assert f.reply(false,inventory())&&f.ended()&&f.next()==null;
  f=full(four,true);assert f.add();f.next();f.written();assert f.reply(false,four);
  command(f,1);
  System.out.println("Read-only inventory, 4/5 free-slot confirmation and changed count passed");
 }
 static DialFlow start(byte[] data,int mtu){
  DialFlow f=new DialFlow(data,mtu);
  profile(f,mtu>64);
  assert Arrays.equals(f.next(),new byte[]{14,2});
  assert !f.reply(true,new byte[]{14,2,0});
  ok(f,14,2,0);add(f);
  command(f,1);
  ok(f,3,228,1);
  byte[] file=f.next();
  assert file.length==21&&file[2]==19&&new String(file,8,13).equals("cfg_res.watch");
  ok(f,209,1,0);
  assert f.next()[1]==5;ok(f,209,5,10);
  return f;
 }
 static void motion(){
  int start=112,thumb=start+140294,end=thumb+46468;
  ByteBuffer b=ByteBuffer.allocate(end).order(ByteOrder.LITTLE_ENDIAN);
  b.putInt(0,0x02e84657).putShort(8,(short)1200).put(14,(byte)1).putInt(48,end);
  b.putInt(52,start).putInt(72,thumb).putInt(92,end);
  for(int w:new int[]{466,262}){
   int p=w==466?start:thumb,q=w==466?42:10;
   b.putShort(q,(short)w).putShort(q+2,(short)w);
   b.putShort(p,(short)0x4150).putShort(p+4,(short)w).putShort(p+6,(short)w).putShort(p+10,(short)(w==466?298:174));
   A9504.paint(b,p,w==466?thumb:end,new int[w*w]);
  }
  b.putInt(4,A9504.sum(b.array()));
  byte[] out=A9504.motion(b.array(),k->{int[] a=new int[466*466];Arrays.fill(a,k<<20);return a;});
  ByteBuffer d=A9504.buffer(out);
  assert out[14]==3&&d.getInt(end)==out.length-end&&d.getInt(end+4)==0x2468;
  assert d.getInt(end+24)==64&&d.getInt(end+60)+A9504.FRAME_SIZE==out.length-end;
  d.putInt(end+24,65).putInt(4,A9504.sum(out));
  try{A9504.checkMotion(out,end);throw new AssertionError();}catch(IllegalArgumentException expected){}
  try{A9504.motion(b.array(),k->new int[466*466]);throw new AssertionError();}catch(IllegalArgumentException expected){}
 }
 public static void main(String[] args)throws Exception{
  motion();
  byte[] colorBytes=new byte[22];
  for(int color:new int[]{-1,0xffd5baff,0xffa7f3d0,0xffffbe96,0xff99dcff,0xffffb3cd}){
   A9504.writeClockColor(colorBytes,color);
   assert ByteBuffer.wrap(colorBytes).order(ByteOrder.BIG_ENDIAN).getInt(15)==color;
   assert colorBytes[14]==0&&colorBytes[19]==0;
  }
  assert Arrays.equals(Arrays.copyOfRange(colorBytes,15,19),new byte[]{-1,-1,(byte)0xb3,(byte)0xcd});
  System.out.println("WF clock ARGB and pink regression passed");
  reorder();removal33();inspect();slots();paddedList();photoUpdate();
  assert DialFlow.payload(219730,241,10)==239;
  assert DialFlow.payload(254008,241,10)==231;
  try{new A9504(new byte[]{1,2});throw new AssertionError();}catch(java.io.IOException expected){}
  for(int width:new int[]{262,466}){
   int size=width==262?46468:140294;
   ByteBuffer pa=ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
   pa.putShort(4,(short)width);pa.putShort(10,(short)(width==262?174:298));
   int[] solid=new int[width*width];Arrays.fill(solid,0xff00ff00);
   A9504.paint(pa,0,size,solid);
   for(int y=0;y<width;y++){
    int p=18+2*width+y*pa.getShort(10)+pa.getShort(16+2*y);
    int total=0;
    while(total<width){
     int tag=pa.get(p++)&255;
     assert tag>=129&&(tag&63)!=0;
     total+=tag&63;
     for(int j=0;j<(tag<192?1:tag&63);j++){assert pa.getShort(p)==0x07e0;p+=2;}
    }
    assert total==width&&p==18+2*width+(y+1)*pa.getShort(10)+pa.getShort(18+2*y);
   }
   assert pa.position()==size;
  }
  System.out.println("WF image boundaries, RGB565, archive rejection and transfer windows passed");
  assert DialFlow.payload(669172,241,10)==239;
  assert DialFlow.payload(2410,241,10)==241;
  assert DialFlow.payload(2411,241,10)==241;
  byte[] compact=DialFile.compact(true,(id,w,h)->new int[w*h]);
  assert compact.length==669172;
  DialFlow trial=start(compact,247);
  int packets=0,pos=0,checksum=0;
  while(trial.stage==DialFlow.Stage.DATA){
   byte[] packet=trial.next();
   packets++;
   for(int j=3;j<packet.length;j++){
    assert packet[j]==compact[pos++];checksum+=packet[j]&255;
   }
   trial.written();
   assert trial.waitReply==(packets%10==0);
   if(trial.waitReply){
    if(pos==compact.length){
     assert trial.lastData()&&trial.next()==null&&trial.confirmed==666810;
     assert trial.verifyCode<0&&trial.finishCode<0;
    }
    assert trial.receive("27F2",DialFlow.frame(11,209,2).put((byte)0).putInt(checksum).putInt(pos).array());
   }
  }
  assert packets==2800&&trial.confirmed==669172&&trial.stage==DialFlow.Stage.VERIFY;
  System.out.println("280 complete windows with mandatory final acknowledgement passed");
  int[] ids={5,1,4,2};
  byte[] live=Arrays.copyOf(inventory(),23);live[2]=4;
  for(int n=0;n<4;n++)live[3+n*5]=(byte)ids[n];
  live[7]=2;live[12]=1;live[17]=9;live[22]=1;
  DialFlow candidate=full(live,true);
  assert candidate.unusedId()==3&&candidate.add();
  candidate.next();candidate.written();assert candidate.reply(false,live);
  assert candidate.target==3;command(candidate,1);ok(candidate,3,228,1);
  candidate.next();ok(candidate,209,1,0);candidate.next();ok(candidate,209,5,10);
  candidate.next();candidate.written();
  assert candidate.reply(true,DialFlow.frame(11,209,2).put((byte)0).putInt(6).putInt(3).array());
  candidate.next();ok(candidate,209,3,0);command(candidate,3);ok(candidate,3,228,1);
  assert candidate.receipt().contains("ID 3");
  for(int bad:new int[]{0,1,6}){
   byte[] invalid=live.clone();invalid[18]=(byte)bad;assert full(invalid,true).ended();
  }
  candidate=full(live,true);assert candidate.add();candidate.next();candidate.written();
  live[18]=3;assert candidate.reply(false,live)&&candidate.ended()&&candidate.next()==null;
  System.out.println("ID 3 in both commands, ambiguous IDs and occupied ID race passed");
  byte[] four=Arrays.copyOf(inventory(),23);four[2]=4;
  DialFlow before=full(four,true);
  for(int n=0;n<3;n++){
   DialFlow after=new DialFlow();profile(after,true);after.next();after.written();
   byte[] list=n==0?inventory():four.clone();if(n==2)list[3]=9;
   assert after.reply(false,list);
   assert after.compare(before).contains(n==0?"New listing":n==1?"No new":"missing");
  }
  DialFlow guarded=new DialFlow(new byte[]{1},247);guarded.freeOnly=true;profile(guarded,true);
  guarded.next();guarded.written();guarded.reply(false,inventory());
  assert guarded.ended()&&!guarded.choose(4)&&guarded.next()==null;
  for(boolean stack:new boolean[]{true,false}){
   byte[] file=DialFile.compact(stack,(id,w,h)->new int[w*h]);
   ByteBuffer b=ByteBuffer.wrap(file).order(ByteOrder.LITTLE_ENDIAN);
   int idx=b.getInt(12)+4,base=b.getInt(20)+4;
   assert file.length<700000&&b.getInt(idx)==12&&base+b.getInt(24)==file.length;
   String meta=new String(file,28,b.getInt(8),java.nio.charset.StandardCharsets.US_ASCII);
   for(int i=1;i<=4;i++)assert meta.contains("id"+i+"_start_time\":2,");
   for(int i=0;i<12;i++){
    int row=idx+4+16*i;
    assert b.getShort(row)==i&&base+b.getInt(row+12)+2*b.getShort(row+2)*b.getShort(row+4)==(i==11?file.length:base+b.getInt(row+28));
   }
   System.out.println("Compact "+file.length+" bytes • inventory checks passed");
  }
  for(String rx:new String[]{"27F7","27F2","2762","2763","2764"}){
   DialFlow f=new DialFlow(new byte[]{1,2,3},247);
   profile(f,true);f.next();ok(f,14,2,0);add(f);command(f,1);ok(f,3,228,1);
   byte[] ack={(byte)209,1,0};
   assert !f.receive(rx,ack);
   byte[] header=f.next();
   assert header.length==21&&header[2]==19&&header[3]==3&&header[7]==0;
   assert !f.receive("FFFF",ack)&&!f.receive(rx,new byte[]{51,1,0});
   assert !f.receive(rx,new byte[]{(byte)209,5,10});
   assert f.receive(rx,ack)&&f.stage==DialFlow.Stage.FILE;
   f.written();assert f.stage==DialFlow.Stage.WINDOW;
   f.next();f.written();assert f.receive(rx,new byte[]{(byte)209,5,10});
   assert f.stage==DialFlow.Stage.DATA&&f.offset==0;
  }
  System.out.println("File routing, early responses and unrelated notifications passed");
  for(boolean stack:new boolean[]{true,false}){
   byte[] file=DialFile.make(stack,(id,w,h)->{int[] p=new int[w*h];p[0]=0xff0000;return p;});
   ByteBuffer b=ByteBuffer.wrap(file).order(ByteOrder.LITTLE_ENDIAN);
   int bank=b.getInt(20)+4,index=b.getInt(12)+4;
   assert b.getInt(0)==0xffaa22&&b.getInt(index)==42&&bank+b.getInt(24)==file.length;
   for(int i=0;i<42;i++){
    int entry=index+4+i*16;
    assert b.getShort(entry)==i;
    int off=bank+b.getInt(entry+12);
    assert file[off]==(byte)248&&file[off+1]==0;
    assert off+2*b.getShort(entry+2)*b.getShort(entry+4)==(i==41?file.length:bank+b.getInt(entry+28));
   }
   DialFlow f=start(file,stack?517:64);
   int offset=0,sum=0;
   while(f.stage==DialFlow.Stage.DATA){
    byte[] frame=f.next();
    assert frame.length<=(stack?244:61)&&f.next()==null;
    for(int j=3;j<frame.length;j++){
     assert frame[j]==file[offset++];sum+=frame[j]&255;
    }
    if(f.waitReply){
     byte[] ack=DialFlow.frame(11,209,2).put((byte)0).putInt(sum).putInt(offset).array();
     assert f.reply(true,ack);
    }
    f.written();
   }
   assert f.confirmed==file.length;
   byte[] verify=f.next();
   StringBuilder hex=new StringBuilder();
   for(byte x:MessageDigest.getInstance("MD5").digest(file))hex.append(String.format("%02x",x));
   assert verify.length==38&&hex.toString().equals(new String(verify,6,32));
   ok(f,209,3,0);
   command(f,3);ok(f,3,228,1);
   assert f.stage==DialFlow.Stage.DONE&&f.next()==null;
   System.out.println("Digital face "+file.length+" bytes transferred in simulation");
  }
  for(int i=0;i<4;i++){
   DialFlow f=start(new byte[]{1,2},247);
   byte[] data=f.next();f.written();
   byte[] bad=DialFlow.frame(11,209,2).put((byte)(i==2?127:0)).putInt(i==1?4:3).putInt(i==0?1:2).array();
   assert f.reply(true,i==3?Arrays.copyOf(bad,3):bad);
   assert f.stage==DialFlow.Stage.FAILED&&f.next()==null;
  }
  DialFlow rejected=new DialFlow(new byte[]{1},64);
  profile(rejected,false);
  for(boolean ext:new boolean[]{true,false}){
   DialFlow decline=new DialFlow(new byte[]{42},64);
   profile(decline,ext);decline.next();ok(decline,14,2,0);add(decline);
   command(decline,1);ok(decline,3,228,2);
   assert decline.ended()&&decline.next()==null&&decline.offset==0&&decline.error.contains("code 2");
  }
  DialFlow badProfile=new DialFlow(new byte[]{42},64);
  badProfile.next();ok(badProfile,2,9,1);
  assert badProfile.ended()&&badProfile.next()==null;
  assert rejected.next()!=null;ok(rejected,14,2,3);
  assert rejected.ended()&&rejected.next()==null;
  System.out.println("Dial rejection, offset, partial reply and checksum tests passed");
 }
}
