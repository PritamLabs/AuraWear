package in.aurawear.lab;

import java.nio.*;
import java.security.*;
import java.util.*;

/** One outstanding GATT write. Notifications may arrive before its callback. */
final class DialFlow {
 enum Stage {PROFILE,LIST,OPEN,FILE,WINDOW,DATA,VERIFY,FINISH,DONE,FAILED}
 Stage stage=Stage.PROFILE;
 boolean extended;
 int installed=-1,slots;
 String detail(){
  return installed<0?"":" • "+(extended?"photo 16":"short 7")+" • listed "+installed+" • slot field "+slots+" • "+file.length+" B";
 }
 final byte[] file,md5;
 final int chunk;
 int offset,sum,inWindow,window=10,confirmed;
 boolean writing,waitReply;
 byte[] early;
 String error;
 DialFlow(byte[] file,int mtu){
  if(mtu<41||file.length==0||file.length>1200000)throw new IllegalArgumentException();
  this.file=file;chunk=Math.min(mtu,247)-6;
  try{md5=MessageDigest.getInstance("MD5").digest(file);}
  catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
 }
 static ByteBuffer frame(int n,int group,int sub){
  return ByteBuffer.allocate(n).order(ByteOrder.LITTLE_ENDIAN).put((byte)group).put((byte)sub);
 }
 boolean fileChannel(){return stage==Stage.FILE||stage==Stage.WINDOW||stage==Stage.DATA||stage==Stage.VERIFY;}
 boolean ended(){return stage==Stage.FAILED||stage==Stage.DONE;}
 void fail(String cause){error=stage+" • "+cause;stage=Stage.FAILED;}
 byte[] next(){
  if(writing||waitReply||ended())return null;
  writing=waitReply=true;
  switch(stage){
   case PROFILE:return new byte[]{2,9};
   case LIST:return new byte[]{14,2};
   case OPEN:case FINISH:
    ByteBuffer dial=frame(extended?16:7,3,228).put((byte)(stage==Stage.OPEN?1:3)).putInt(0);
    // Photo type and file size on capable watches. Never target an installed dial for removal.
    if(extended)dial.put((byte)3).putInt(file.length).putInt(0);
    return dial.array();
   case FILE:return frame(21,209,1).put((byte)19).putInt(file.length).put((byte)0)
     .put("cfg_res.watch".getBytes(java.nio.charset.StandardCharsets.US_ASCII)).array();
   case WINDOW:return new byte[]{(byte)209,5,10};
   case DATA:
    int n=Math.min(chunk,file.length-offset);
    byte[] packet=frame(n+3,209,2).put((byte)0).put(file,offset,n).array();
    for(int j=0;j<n;j++)sum+=file[offset++]&255;
    waitReply=++inWindow>=window||offset==file.length;
    return packet;
   case VERIFY:
    ByteBuffer v=frame(38,209,3).putInt(sum);
    for(byte b:md5)v.put((byte)Character.forDigit((b>>>4)&15,16)).put((byte)Character.forDigit(b&15,16));
    return v.array();
   default:throw new IllegalStateException();
  }
 }
 void written(){
  writing=false;
  if(early!=null){byte[] b=early;early=null;reply(fileChannel(),b);}
 }
 boolean reply(boolean channel,byte[] b){
  if(ended()||b==null||b.length<2||channel!=fileChannel())return false;
  int group=channel?209:stage==Stage.PROFILE?2:stage==Stage.LIST?14:3;
  int cmd=channel?(stage==Stage.FILE?1:stage==Stage.WINDOW?5:stage==Stage.DATA?2:3):stage==Stage.PROFILE?9:stage==Stage.LIST?2:228;
  if((b[0]&255)!=group||(b[1]&255)!=cmd)return false;
  if(!waitReply){fail("unexpected response");return true;}
  if(writing){if(early==null)early=b.clone();else fail("duplicate response");return true;}
  waitReply=false;
  if(b.length<3){fail("short response");return true;}
  int status=b[2]&255;
  switch(stage){
   case PROFILE:
    if(b.length<13){fail("Incomplete capability reply");break;}
    extended=(b[12]&128)!=0;
    slots=status&15;
    stage=Stage.LIST;
    break;
   case LIST:
    installed=status;
    if(status>64||b.length<3+status*5)fail("invalid dial list");else stage=Stage.OPEN;
    break;
   case OPEN:case FINISH:
    if(status!=1)fail("watch code "+status);else stage=stage==Stage.OPEN?Stage.FILE:Stage.DONE;
    break;
   case FILE:case VERIFY:
    if(status!=0)fail("watch code "+status);else stage=stage==Stage.FILE?Stage.WINDOW:Stage.FINISH;
    break;
   case WINDOW:
    window=status==0?10:status;stage=Stage.DATA;break;
   case DATA:
    if(b.length<11||(status!=0&&status!=126)){fail("watch code "+status);break;}
    ByteBuffer ack=ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
    if(ack.getInt(7)!=offset||(status==126?offset!=file.length:ack.getInt(3)!=sum)){
     fail("offset or checksum mismatch");break;
    }
    inWindow=0;confirmed=offset;
    if(offset==file.length)stage=Stage.VERIFY;
    break;
   default:break;
  }
  return true;
 }
}
