package in.aurawear.lab;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
final class Alerts {
 static final String[] packages={"com.whatsapp","com.instagram.android","org.telegram.messenger","com.google.android.gm"};
 static final String[] labels={"WhatsApp","Instagram","Telegram","Gmail"};
 static int crc(byte[] data,int start,int end){
  int n=65535;
  for(int i=start;i<end;i++){
   n^=(data[i]&255)<<8;
   for(int bit=0;bit<8;bit++)n=((n<<1)^((n&32768)!=0?0x1021:0))&65535;
  }
  return n;
 }
 static String clean(String label){
  StringBuilder out=new StringBuilder();
  int bytes=0;
  for(int i=0;i<label.length();){
   int cp=label.codePointAt(i);i+=Character.charCount(cp);
   if(Character.isISOControl(cp)||Character.getType(cp)==Character.FORMAT)continue;
   bytes+=cp<128?1:cp<2048?2:cp<65536?3:4;
   if(bytes>48)break;
   out.appendCodePoint(cp);
  }
  String name=out.toString().trim();
  return name.isEmpty()?"App":name;
 }
 static String preview(String pkg,String text){
  if(!Arrays.asList(packages).contains(pkg)||text==null||text.trim().isEmpty())return null;
  if(text.matches("(?is).*(?:[0-9]|otp|passcode|password|verification|https?://).*"))return null;
  return clean(text);
 }
 static byte[] encode(int seq,String app){return encode(seq,app,null);}
 static byte[] encode(int seq,String app,String body){
  String title=app==null?"Aura Wear":clean(app);
  byte[] a=title.getBytes(StandardCharsets.UTF_8);
  byte[] b=(app==null?"Test alert":body==null?"New notification":clean(body)).getBytes(StandardCharsets.UTF_8);
  int size=17+a.length+b.length;
  ByteBuffer buf=ByteBuffer.allocate(13+size).order(ByteOrder.LITTLE_ENDIAN);
  buf.putInt(0xaddaadda).put((byte)1).putShort((short)(11+size)).putShort((short)11).putShort((short)seq);
  buf.put(new byte[]{0,0,1,0,1,(byte)128,0});
  for(byte[] part:new byte[][]{a,b})buf.put((byte)0).putInt(part.length).put(part);
  buf.putShort((short)crc(buf.array(),0,buf.position()));
  return buf.array();
 }
 static byte[] chunk(byte[] frame,int pos){
  byte[] packet=new byte[1+Math.min(19,frame.length-pos)];
  packet[0]=51;System.arraycopy(frame,pos,packet,1,packet.length-1);return packet;
 }
 static int reply(byte[] b,int seq){
  if(b==null||b.length<15||b[0]!=51)return -1;
  ByteBuffer r=ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
  if(r.getInt(1)!=0xaddaadda||r.getShort(6)!=b.length-3||r.getShort(8)!=11||(r.getShort(10)&65535)!=seq)return -1;
  return crc(b,1,b.length-2)==(r.getShort(b.length-2)&65535)?b[12]&255:-1;
 }
}
