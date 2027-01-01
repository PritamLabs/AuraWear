package in.aurawear.lab;

import java.io.*;
import java.nio.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;

/** On-device layouts, with optional support for the previously verified local pack. */
final class A9504 {
 static final String HASH="cedbb74f1438a0e0b115e65bfc5f560917534016159b335b7f7dc0d12e9193f3";
 final byte[][] faces=new byte[7][],styles=new byte[7][];
 byte[] background;
 private final Raster fallback;
 private A9504(Raster digits){fallback=Objects.requireNonNull(digits);}
 static A9504 local(File previous,Raster digits){
  if(previous!=null&&previous.isFile()){
   try(InputStream in=new FileInputStream(previous)){
    return new A9504(read(in,1600000));
   }catch(Exception invalid){
    // An interrupted or stale import must never block a fresh install.
   }
  }
  return new A9504(digits);
 }
 boolean builtIn(){return fallback!=null;}
 static byte[] read(InputStream in,int limit)throws IOException{
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  byte[] buf=new byte[8192];
  for(int n;(n=in.read(buf))!=-1;){
   if(n+out.size()>limit)throw new IOException("File too large");
   out.write(buf,0,n);
  }
  return out.toByteArray();
 }
 A9504(byte[] archive)throws Exception{
  fallback=null;
  StringBuilder hex=new StringBuilder();
  for(byte v:MessageDigest.getInstance("SHA-256").digest(archive))hex.append(String.format(Locale.ROOT,"%02x",v&255));
  if(!HASH.equals(hex.toString()))throw new IOException("Unknown pack");
  try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(archive))){
   for(ZipEntry e;(e=zip.getNextEntry())!=null;){
    String name=e.getName();
    if(name.equals("bg.png"))background=read(zip,200000);
    for(int k=0;k<7;k++){
     if(name.equals((k+1)+"_style.png"))styles[k]=read(zip,100000);
     if(name.equals("cfg_res"+(k+1)+".watch"))faces[k]=read(zip,260000);
    }
   }
  }
  for(byte[] file:faces)check(file);
 }
 static ByteBuffer buffer(byte[] data){return ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);}
 static int sum(byte[] data){
  int total=0;
  for(int i=8;i<data.length;i++)total+=data[i]&255;
  return total;
 }
 static boolean isMotion(byte[] data){
  return data.length>=52&&buffer(data).getInt(0)==0x02e84657&&(data[14]&2)!=0;
 }
 static void check(byte[] data){check(data,null);}
 static void check(byte[] data,CrownFace crown){
  if(data==null||data.length<52||(data[14]!=1&&data[14]!=3))throw new IllegalArgumentException("WF type");
  if(isMotion(data))checkMotion(data,buffer(data).getInt(48),crown);
  else if(crown!=null){if(buffer(data).getInt(4)!=sum(data))throw new IllegalArgumentException("Checksum");crown.verify(data,data.length);}
  else checkBanks(data,data.length);
 }
 // Byte 48 ends the base resource banks. Only a still WF ends there.
 // A motion WF has a second, independently sized section at that offset.
 static void checkBanks(byte[] data,int bankEnd){
  if(bankEnd<112||bankEnd>data.length||bankEnd>260000)throw new IllegalArgumentException("WF bounds");
  ByteBuffer b=buffer(data);
  if(b.getInt(0)!=0x02e84657||b.getInt(4)!=sum(data)||b.getInt(48)!=bankEnd||
     b.getShort(42)!=466||b.getShort(44)!=466||b.getShort(10)!=262||b.getShort(12)!=262)
   throw new IllegalArgumentException("Bad WF header");
  // A stacked layout shares a digit bank between the two time records.
  int count=b.getShort(46),first=52+20*count;
  if((count!=4&&count!=5)||first>bankEnd||b.getInt(52)!=first)
   throw new IllegalArgumentException("WF directory");
  int digits=b.getInt(92),dates=b.getInt(first-20);
  if(digits<first||digits>bankEnd-16||dates<digits+8||dates>bankEnd-8||
     (count==5&&b.getInt(112)!=digits)||b.getInt(digits)!=0x544e4f46||
     b.getInt(digits+4)!=dates-digits||b.getInt(dates)!=0x544e4f46||b.getInt(dates+4)!=bankEnd-dates)
   throw new IllegalArgumentException("WF font bounds");
  for(int i=0;i<2;i++){
   int p=b.getInt(52+i*20),end=b.getInt(72+i*20),w=i==0?466:262;
   if(p<112||end>bankEnd||end<=p)throw new IllegalArgumentException("Image bank bounds");
   checkImage(data,b,p,end,w);
  }
 }
 static void checkImage(byte[] data,ByteBuffer b,int p,int end,int w){
   checkImage(data,b,p,end,w,w);
 }
 static void checkImage(byte[] data,ByteBuffer b,int p,int end,int w,int h){
   if(p<0||end>data.length||p>end-18-2*h)throw new IllegalArgumentException("Image bounds");
   if(b.getShort(p)!=0x4150||b.getShort(p+4)!=w||b.getShort(p+6)!=h)throw new IllegalArgumentException("Bad image");
   int stride=b.getShort(p+10),base=p+18+2*h,cursor=base;
   for(int y=0;y<h;y++){
    if(cursor!=base+y*stride+b.getShort(p+16+2*y))throw new IllegalArgumentException("Bad row");
    int x=0;
    while(x<w){
     if(cursor>=end)throw new IllegalArgumentException("Truncated row");
     int tag=data[cursor++]&255;
     if(tag<128){x++;continue;}
     int n=tag&63;
     if(n==0)throw new IllegalArgumentException("Empty run");
     x+=n;cursor+=tag<192?2:n*2;
    }
    if(x!=w||cursor>end)throw new IllegalArgumentException("Bad width");
   }
   if(cursor!=end||end!=base+h*stride+b.getShort(p+16+2*h))throw new IllegalArgumentException("Bad image length");
 }
 static final int FRAMES=10, INTERVAL=200, STRIDE=198;
 static final int FRAME_SIZE=18+466*(2+STRIDE);
 static final int TABLE=16+4*FRAMES, TRAILER=8+TABLE+FRAMES*FRAME_SIZE;
 // Compact keeps Original's cadence but uses the shorter Smooth rows.
 // Append choices so that saved indices from earlier versions stay valid.
 enum Timing {
  ORIGINAL(FRAMES,INTERVAL,STRIDE), FLOW(16,100,123), FLUID(20,80,98), COMPACT(10,200,123);
  final int count,period,stride,bytes,first,length;
  Timing(int count,int period,int stride){
   this.count=count;this.period=period;this.stride=stride;
   bytes=18+466*(2+stride);first=24+4*count;length=first+count*bytes;
  }
 }
 static Timing timing(byte[] data){
  if(data==null||data.length<52)throw new IllegalArgumentException("Motion length");
  int n=data.length-buffer(data).getInt(48);
  if(n==Timing.COMPACT.length)return Timing.COMPACT;
  if(n==Timing.FLUID.length)return Timing.FLUID;
  if(n==Timing.FLOW.length)return Timing.FLOW;
  if(n==Timing.ORIGINAL.length)return Timing.ORIGINAL;
  throw new IllegalArgumentException("Unknown sample table");
 }
 // A9504 motion section. Frame pointers are relative to the length word.
 static byte[] motion(byte[] still,java.util.function.IntFunction<int[]> render){
  return motion(still,render,null);
 }
 static byte[] motion(byte[] still,java.util.function.IntFunction<int[]> render,CrownFace crown){
  return motion(still,render,crown,Timing.ORIGINAL);
 }
 static byte[] motion(byte[] still,java.util.function.IntFunction<int[]> render,CrownFace crown,Timing spec){
  check(still,crown);
  int base=still.length,total=base+spec.length;
  if(total>1200000||total>(buffer(still).getShort(8)&65535)*1024||still[14]!=1)
   throw new IllegalArgumentException("Motion budget");
  byte[] data=Arrays.copyOf(still,total);
  ByteBuffer b=buffer(data);
  data[14]|=2;
  // Retain the original end-of-banks pointer at +48. The transport
  // announces the complete size, and the WF checksum covers both parts.
  b.putInt(base,spec.length);b.putInt(base+4,0x2468);
  b.putInt(base+8,(spec.count<<15)|1);
  b.putInt(base+12,(spec.count-1)*spec.period);
  int image=b.getInt(52);
  for(int k=0;k<spec.count;k++){
   int pos=base+spec.first+k*spec.bytes;
   b.putInt(base+24+4*k,pos-base);
   System.arraycopy(still,image,data,pos,16);
   b.putShort(pos+10,(short)spec.stride);
   paint(b,pos,pos+spec.bytes,render.apply(k));
  }
  b.putInt(4,sum(data));checkMotion(data,base,crown);
  return data;
 }
 static boolean samePixels(byte[] data,int start,int end,int gap){
  for(int i=start;i<end;i++)if(data[i]!=data[i-gap])return false;
  return true;
 }
 static void checkMotion(byte[] data,int base){checkMotion(data,base,null);}
 static void checkMotion(byte[] data,int base,CrownFace crown){
  Timing spec=timing(data);
  if(base<112||base!=data.length-spec.length||data.length>1200000)
   throw new IllegalArgumentException("Motion bounds");
  if(crown==null)checkBanks(data,base);
  else{
   if(buffer(data).getInt(4)!=sum(data))throw new IllegalArgumentException("Crown checksum");
   crown.verify(data,base);
  }
  ByteBuffer b=buffer(data);
  if(data[14]!=3||data.length>(b.getShort(8)&65535)*1024||b.getInt(base+8)!=((spec.count<<15)|1)
   ||b.getInt(base+12)!=(spec.count-1)*spec.period||b.getLong(base+16)!=0
   ||b.getInt(base)!=spec.length||b.getInt(base+4)!=0x2468)
   throw new IllegalArgumentException("Motion header");
  // Check encoded pixels rather than a moving preview clock or packet metadata.
  int[] seen=new int[spec.count];
  for(int i=0;i<spec.count;i++){
   int off=base+b.getInt(base+24+4*i);
   if(off!=base+spec.first+i*spec.bytes)throw new IllegalArgumentException("Frame pointer");
   if(b.getShort(off+10)!=spec.stride)throw new IllegalArgumentException("Frame stride");
   checkImage(data,b,off,off+spec.bytes,466);
   int start=off+18+466*2;
   int hash=1;
   for(int j=start;j<off+spec.bytes;j++)hash=hash*31+data[j];
   for(int j=0;j<i;j++)if(seen[j]==hash&&samePixels(data,start,off+spec.bytes,(i-j)*spec.bytes))
     throw new IllegalArgumentException("Duplicate animation frames");
   seen[i]=hash;
  }
 }
 byte[] custom(int index,int[] full,int[] thumbnail){
  if(builtIn())return OfflineFace.make(index,full,thumbnail,fallback);
  byte[] out=faces[index].clone();
  ByteBuffer b=buffer(out);
  paint(b,b.getInt(52),b.getInt(72),full);
  paint(b,b.getInt(72),b.getInt(92),thumbnail);
  b.putInt(4,sum(out));check(out);return out;
 }
 // The allowlisted archive stores one 4-bit coverage plane per numeric glyph.
 interface Raster {int[] pixels(int digit,int width,int height);}
 static int record(byte[] data,int digit){
  ByteBuffer b=buffer(data);
  int bank=b.getInt(92),end=bank+b.getInt(bank+4);
  if(b.getInt(bank)!=0x544e4f46||end>data.length||digit<0||digit>9||b.getShort(bank+64)!=46)
   throw new IllegalArgumentException("Clock font");
  int table=bank+86+digit*3;
  int r=bank+(b.getInt(table)&0xffffff);
  if(r<bank+300||r+6>=end)throw new IllegalArgumentException("Digit");
  int w=data[r+2]&255,h=data[r+3]&255,next=r+6+(w*h+1)/2;
  if(w<10||w>90||h<50||h>120||next>end||
    (digit<9&&next!=bank+(b.getInt(table+3)&0xffffff)))throw new IllegalArgumentException("Digit size");
  return r;
 }
 // WF stores the clock as A,R,G,B bytes even though the integer fields are little endian.
 static void writeClockColor(byte[] out,int argb){
  if((argb>>>24)!=255)throw new IllegalArgumentException("Opaque clock required");
  for(int i=0;i<4;i++)out[15+i]=(byte)(argb>>>(24-i*8));
 }
 static byte[] clock(byte[] source,int tint,Raster raster){
  check(source);
  byte[] out=source.clone();
  ByteBuffer b=buffer(out);
  if(b.getInt(15)!=-1||(tint>>>24)!=255)throw new IllegalArgumentException("Clock colour");
  writeClockColor(out,tint);
  if(raster!=null)for(int d=0;d<10;d++){
   int r=record(source,d),w=source[r+2]&255,h=source[r+3]&255;
   int[] px=raster.pixels(d,w,h);
   if(px.length!=w*h)throw new IllegalArgumentException("Clock pixels");
   for(int i=0;i<px.length;i+=2){
    int lo=((px[i]>>>24)*14+127)/255;
    int hi=i+1<px.length?((px[i+1]>>>24)*14+127)/255:0;
    out[r+6+i/2]=(byte)(lo|(hi<<4));
   }
  }
  b.putInt(4,sum(out));check(out);return out;
 }
 // Hide the calendar by clearing coverage only. Preserve all offsets, metrics,
 // record count and time glyphs. Reject unexpected tables before changing bytes.
 static void numbersOnly(byte[] data){
  check(data);
  if(isMotion(data))throw new IllegalArgumentException("Expected still banks");
  ByteBuffer b=buffer(data);
  int bank=b.getInt(b.getInt(52)-20),length=data.length-bank;
  if(length<371||b.getShort(bank+64)!=32||b.getShort(bank+66)!=127||
     b.getInt(bank+68)!=80||b.getInt(bank+76)!=368||data[bank+16]!=4)
   throw new IllegalArgumentException("Calendar font layout");
  int cursor=371;
  for(int at=80;at<=368;at+=3){
   int p=b.getInt(bank+at)&0xffffff;
   if(p==0)continue;
   if(p!=cursor||p>length-6)throw new IllegalArgumentException("Calendar position");
   int area=(data[bank+p+2]&255)*(data[bank+p+3]&255);
   cursor=p+6+(area+1)/2;
   if(area==0||cursor>length)throw new IllegalArgumentException("Calendar size");
  }
  if(cursor!=length)throw new IllegalArgumentException("Calendar end");
  for(int at=80;at<=368;at+=3){
   int p=b.getInt(bank+at)&0xffffff;
   if(p==0)continue;
   int area=(data[bank+p+2]&255)*(data[bank+p+3]&255);
   Arrays.fill(data,bank+p+6,bank+p+6+(area+1)/2,(byte)0);
  }
  b.putInt(4,sum(data));
 }
 static int rgb(int p){return ((p>>>8)&0xf800)|((p>>>5)&0x7e0)|((p>>>3)&31);}
 // Allocate image bytes where there is detail. No change to the PA size,
 // the declared stride, or the selected frame table. All row deltas fit int16.
 private static int contrast(int a,int b){
  int r=Math.abs((a>>16&255)-(b>>16&255)),g=Math.abs((a>>8&255)-(b>>8&255)),v=Math.abs((a&255)-(b&255));
  return r+2*g+v;
 }
 private static int[] rowBudget(int[] pixels,int w,int groups){
  int[] n=new int[w];
  for(int y=0;y<w;y++){
   int detail=0;
   for(int i=y*w+1,end=i+w-1;i<end;i++)detail+=Math.min(128,contrast(pixels[i-1],pixels[i]));
   n[y]=6+(int)Math.sqrt(detail);
  }
  // A band contains at most 128 rows. Fix the total at each boundary,
  // sharing the free budget between remaining rows after capping dense ones.
  int bands=(w+127)/128;
  for(int band=0;band<bands;band++){
   int start=band*w/bands,end=(band+1)*w/bands;
   int weight=0,spare=end*groups/w-start*groups/w-14*(end-start);
   for(int y=start;y<end;y++)weight+=n[y];
   boolean capped;
   do{
    capped=false;
    for(int y=start;y<end;y++)if(n[y]>0&&n[y]*spare>136*weight){
     weight-=n[y];spare-=136;n[y]=-150;capped=true;
    }
   }while(capped);
   int sum=0;
   for(int y=start;y<end;y++){
    if(n[y]<0){n[y]=-n[y];continue;}
    int spent=sum*spare/weight;
    sum+=n[y];n[y]=14+sum*spare/weight-spent;
   }
  }
  return n;
 }
 // Choose hard contours first. Subdivide smooth areas by accumulated
 // RGB change, with a small bias toward dyadic positions for frame stability.
 private static void choose(int[] px,int off,int w,int start,int count,boolean[] cut,int[] score,int[] hist){
  Arrays.fill(cut,false);cut[w]=true;
  Arrays.fill(hist,0);
  int left=count-1;
  for(int x=start+1;x<w;x++){
   if(x%60==0){cut[x]=true;left--;continue;}
   int delta=contrast(px[off+x-1],px[off+x]);
   int v=Math.min(511,delta+Integer.numberOfTrailingZeros(x));
   score[x]=v;hist[v]++;
  }
  int keep=left,threshold=511;
  while(threshold>=20&&hist[threshold]<keep)keep-=hist[threshold--];
  int mass=0,acc=0;
  for(int x=start+1;x<w;x++)if(!cut[x]){
   int v=score[x];
   if(v>threshold||(threshold>=20&&v==threshold&&(acc+=keep)>=hist[v])){
    if(v==threshold)acc-=hist[v];
    cut[x]=true;left--;
   }else mass+=(score[x]=v*3+1);
  }
  if(left<=0)return;
  // A pixel can get at most one cut. Carry any outstanding quota forward.
  int total=left,pending=mass/2,available=w-start-count+left;
  for(int x=start+1;x<w&&left>0;x++)if(!cut[x]){
   pending+=total*score[x];
   if(pending>=mass||available==left){cut[x]=true;pending-=mass;left--;}
   available--;
  }
  if(left!=0)throw new IllegalArgumentException("Run allocation");
 }
 // Each animation row has an exact byte budget. Form a second partition
 // by merging adjacent runs with the least increase in squared error.
 // All arrays are reused for the whole image, including the minimisation tree.
 private static final class Row {
  static final int SIDE=512,INF=Integer.MAX_VALUE;
  final int[] left=new int[SIDE+1],right=new int[SIDE],cost=new int[2*SIDE],winner=new int[2*SIDE];
  final int[] r=new int[SIDE],g=new int[SIDE],b=new int[SIDE];
  final int[] cuts=new int[SIDE+1],candidate=new int[SIDE+1];
  final int w;
  Row(int width){
   w=width;
   if(w<=0||w>SIDE)throw new IllegalArgumentException("Panel width");
   Arrays.fill(cost,INF);
   for(int i=0;i<SIDE;i++)winner[SIDE+i]=i;
  }
  int join(int i){
   int j=right[i];
   if(j==w||right[j]-i>63)return INF;
   int a=j-i,n=right[j]-j;
   // For means A and B, merge cost = |A-B|^2 * a*n/(a+n).
   long x=r[i]*n-r[j]*a,y=g[i]*n-g[j]*a,z=b[i]*n-b[j]*a;
   return (int)(16*(x*x+y*y+z*z)/(a*n*(a+n)));
  }
  void best(int i){
   int c=i*2;
   if(cost[c+1]<cost[c])c++;
   cost[i]=cost[c];winner[i]=winner[c];
  }
  void update(int i,int v){
   int p=i+SIDE;cost[p]=v;
   while((p>>=1)>0)best(p);
  }
  int[] improve(int[] px,int offset,int start,int count,boolean[] original){
   int q=0;
   for(int i=start;i<=w;i++)if(i==start||original[i])cuts[q++]=i;
   if(q!=count+1)throw new IllegalArgumentException("Row size");
   // Pre-merge flat areas. The 63 pixel maximum is encoded in six bits.
   int runs=0,prev=-1;
   for(int x=start;x<w;){
    int c=px[offset+x],end=x+1;
    while(end<w&&end-x<63&&px[offset+end]==c)end++;
    r[x]=(end-x)*(c>>16&255);g[x]=(end-x)*(c>>8&255);b[x]=(end-x)*(c&255);
    left[x]=prev;right[x]=end;prev=x;x=end;runs++;
   }
   if(runs<=count)return cuts;
   Arrays.fill(cost,SIDE,SIDE+w,INF);
   for(int x=start;x<w;x=right[x])cost[SIDE+x]=join(x);
   for(int i=SIDE-1;i>0;i--)best(i);
   while(runs>count){
    if(cost[1]==INF)return cuts;
    int i=winner[1],j=right[i];
    r[i]+=r[j];g[i]+=g[j];b[i]+=b[j];
    right[i]=right[j];left[right[i]]=i;
    update(j,INF);update(i,join(i));
    if(left[i]>=0)update(left[i],join(left[i]));
    runs--;
   }
   q=0;
   for(int x=start;x<w;x=right[x])candidate[q++]=x;
   candidate[q]=w;
   // Check actual 565 output, including rounding. Keep the previous
   // partition on ties so a flat colour does not shimmer between frames.
   return error(px,offset,candidate,count)<error(px,offset,cuts,count)?candidate:cuts;
  }
  static int quantize(int r,int g,int b,int n){
   int den=255*n;
   return ((r*31+den/2)/den<<11)|((g*63+den/2)/den<<5)|(b*31+den/2)/den;
  }
  static int error(int[] px,int offset,int[] boundaries,int count){
   int total=0;
   for(int i=0;i<count;i++){
    int x=offset+boundaries[i],end=offset+boundaries[i+1],sr=0,sg=0,sb=0;
    for(int j=x;j<end;j++){
     int c=px[j];sr+=c>>16&255;sg+=c>>8&255;sb+=c&255;
    }
    int v=quantize(sr,sg,sb,end-x),a=v>>>11,d=v>>>5&63,f=v&31;
    a=a*8+(a>>>2);d=d*4+(d>>>4);f=f*8+(f>>>2);
    for(int j=x;j<end;j++){
     int c=px[j],r=(c>>16&255)-a,g=(c>>8&255)-d,b=(c&255)-f;
     total+=r*r+g*g+b*b;
    }
   }
   return total;
  }
 }
 static void paint(ByteBuffer b,int p,int end,int[] pixels){
  int w=b.getShort(p+4),base=p+18+w*2,stride=b.getShort(p+10);
  int bytes=end-base,groups=bytes/3,extra=bytes%3;
  if(pixels==null||pixels.length!=w*w||extra==1)throw new IllegalArgumentException("Image dimensions");
  b.position(base);
  int[] counts=rowBudget(pixels,w,groups),score=new int[w],hist=new int[512];
  boolean[] cut=new boolean[w+1];
  Row optimizer=new Row(w);
  for(int y=0;y<=w;y++){
   int delta=b.position()-base-y*stride;
   if((short)delta!=delta)throw new IllegalArgumentException("Row offset");
   b.putShort(p+16+y*2,(short)delta);
   if(y==w)break;
   int count=counts[y],row=y*w,start=0;
   if(y==0&&extra==2){
    b.put((byte)194).putShort((short)rgb(pixels[0])).putShort((short)rgb(pixels[1]));
    count--;start=2;
   }
   choose(pixels,row,w,start,count,cut,score,hist);
   int[] boundaries=optimizer.improve(pixels,row,start,count,cut);
   for(int i=0,x=start;i<count;i++){
    int left=x,r=0,g=0,blue=0;
    do{int c=pixels[row+x++];r+=c>>16&255;g+=c>>8&255;blue+=c&255;}while(x<boundaries[i+1]);
    int n=x-left;
    if(n>63)throw new IllegalArgumentException("Run length");
    // Nearest RGB565 level, using the original full precision sum.
    int col=Row.quantize(r,g,blue,n);
    b.put((byte)(n==1?193:128+n)).putShort((short)col);
   }
  }
  if(b.position()!=end)throw new IllegalArgumentException("Image length");
 }
}
