package in.aurawear.lab;

import java.nio.*;
import java.nio.charset.StandardCharsets;

/** Fixed layout only. External images are rasterized, never sent as binary instructions. */
final class DialFile {
 static final int SIZE=466, THUMB=240, W=62,H=96, COUNT=42;
 static int x(boolean stack,int i){return stack?171+(i%2)*62:95+i*62+(i>=2?28:0);}
 static int y(boolean stack,int i){return stack?135+(i/2)*100:185;}
 interface Pixels {int[] render(int index,int w,int h);}
 static byte[] make(boolean stack,Pixels source){return build(stack,source,false);}
 static byte[] compact(boolean stack,Pixels source){return build(stack,source,true);}
 private static byte[] build(boolean stack,Pixels source,boolean shared){
  int count=shared?12:COUNT;
  String[] parts={"hour_s","hour_g","min_s","min_g"};
  StringBuilder clock=new StringBuilder();
  for(int i=0;i<4;i++){
   clock.append(",\"x_").append(parts[i]).append("\":").append(x(stack,i))
    .append(",\"y_").append(parts[i]).append("\":").append(y(stack,i))
    .append(",\"id").append(i+1).append("_start_time\":").append(shared?2:2+i*10);
  }
  String json="{\"HEAD\":{\"WATCH_NUM\":{\"num\":10},\"PREVIEW_NUM\":{\"num\":1}},"
    +"\"WATCH\":{\"image\":{\"visible\":1,\"x\":0,\"y\":0,\"id\":0},"
    +"\"multiple_image_clock\":{\"visible\":1"+clock+",\"use_sec\":0}},"
    +"\"PREVIEW\":{\"image\":{\"id1\":1,\"id2\":1}}}";
  byte[] meta=json.getBytes(StandardCharsets.US_ASCII);
  int index=28+(meta.length+4)/4*4, bank=index+4+16*count;
  int size=8+2*(SIZE*SIZE+THUMB*THUMB+(count-2)*W*H);
  ByteBuffer b=ByteBuffer.allocate(bank+size).order(ByteOrder.LITTLE_ENDIAN);
  b.putInt(0x00ffaa22).putInt(24).putInt(index-28).putInt(index-4)
   .putInt(bank-index).putInt(bank-4).putInt(size).put(meta);
  b.putInt(index,count);b.putInt(bank,8);b.putInt(bank+4,size);
  int cursor=bank+8;
  for(int i=0;i<count;i++){
   int w=i==0?SIZE:i==1?THUMB:W,h=i<2?w:H;
   b.position(index+4+16*i);
   b.putShort((short)i).putShort((short)w).putShort((short)h).putShort((short)0).putInt(count).putInt(cursor-bank);
   int[] pixels=source.render(i,w,h);
   if(pixels.length!=w*h)throw new IllegalArgumentException("Wrong dial dimensions");
   if(pixels==null||pixels.length!=w*h)throw new IllegalArgumentException("Unexpected image size");
   for(int p:pixels){
    int rgb=((p>>>8)&0xf800)|((p>>>5)&0x7e0)|((p>>>3)&31);
    b.put(cursor++,(byte)(rgb>>>8));b.put(cursor++,(byte)rgb);
   }
  }
  if(cursor!=b.capacity())throw new IllegalStateException("Bank size mismatch");
  return b.array();
 }
}
