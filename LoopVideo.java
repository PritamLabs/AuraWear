package in.aurawear.lab;
import android.graphics.*;
import android.media.*;
import java.nio.*;
import java.io.*;
import java.util.function.IntConsumer;

final class LoopVideo {
 static final int N=480,FPS=24,FRAMES=FPS*6;
 static void encode(int id,File file,IntConsumer progress)throws Exception{
  encode(id,file,false,progress);
 }
 static void encode(int id,File file,boolean hands,IntConsumer progress)throws Exception{
  encode(new Signature(id),file,hands,progress);
 }
 static void encode(Signature art,File file,boolean hands,IntConsumer progress)throws Exception{
  java.util.Calendar clock=hands?java.util.Calendar.getInstance():null;
  long start=System.currentTimeMillis();
  Bitmap tile=Bitmap.createBitmap(N,N,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(tile);int[] pixels=new int[N*N];
  MediaFormat fmt=MediaFormat.createVideoFormat("video/avc",N,N);
  fmt.setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible);
  fmt.setInteger(MediaFormat.KEY_BIT_RATE,2500000);
  fmt.setInteger(MediaFormat.KEY_FRAME_RATE,FPS);
  fmt.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,2);
  MediaCodec codec=MediaCodec.createEncoderByType("video/avc");MediaMuxer mux=null;
  try{
   codec.configure(fmt,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE);codec.start();
   mux=new MediaMuxer(file.getAbsolutePath(),MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
   int frame=0,track=-1,timeout=0;
   MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
   while(true){
    if(++timeout>800)throw new IOException("No encoder response");
    int in=frame<=FRAMES?codec.dequeueInputBuffer(10000):-1;
    if(in>=0){
     timeout=0;
     if(frame<FRAMES){
      if(clock!=null)clock.setTimeInMillis(start+frame*1000L/FPS);
      c.drawColor(Color.BLACK);art.draw(c,N,N,(frame*1000f/(FPS*art.period()))%1,clock,true);
      tile.getPixels(pixels,0,N,0,0,N,N);
      Image image=codec.getInputImage(in);if(image==null)throw new IOException("Input format");
      Image.Plane[] planes=image.getPlanes();
      for(int k=0;k<3;k++){
       ByteBuffer dst=planes[k].getBuffer();int row=planes[k].getRowStride(),stride=planes[k].getPixelStride(),step=k==0?1:2;
       for(int y=0;y<N;y+=step)for(int x=0,pos=dst.position()+y/step*row;x<N;x+=step,pos+=stride){
        int col=pixels[y*N+x],r=col>>16&255,g=col>>8&255,b=col&255;
        dst.put(pos,(byte)(k==0?16+((66*r+129*g+25*b+128)>>8):128+((k==1?-38*r-74*g+112*b+128:112*r-94*g-18*b+128)>>8)));
       }
      }
      progress.accept((frame+1)*100/FRAMES);
     }
     codec.queueInputBuffer(in,0,frame==FRAMES?0:N*N*3/2,frame*1000000L/FPS,frame==FRAMES?MediaCodec.BUFFER_FLAG_END_OF_STREAM:0);
     frame++;
    }
    int out=codec.dequeueOutputBuffer(info,10000);
    if(out==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){track=mux.addTrack(codec.getOutputFormat());mux.start();}
    if(out>=0){
     timeout=0;
     if(info.size>0&&(info.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)==0)mux.writeSampleData(track,codec.getOutputBuffer(out),info);
     codec.releaseOutputBuffer(out,false);
     if((info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0)break;
    }
   }
   mux.stop();
  }finally{codec.release();if(mux!=null)mux.release();tile.recycle();}
 }
}
