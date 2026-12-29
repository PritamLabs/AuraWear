package in.aurawear.lab;
import android.media.*;
import android.os.*;
final class PhoneTone {
 final Handler handler=new Handler(Looper.getMainLooper());
 ToneGenerator tone;
 boolean play(int seconds){
  stop();
  try{
   tone=new ToneGenerator(AudioManager.STREAM_ALARM,70);
   if(!tone.startTone(ToneGenerator.TONE_PROP_BEEP,250)){stop();return false;}
   for(int i=1;i<seconds*2;i++)handler.postDelayed(()->{if(tone!=null)tone.startTone(ToneGenerator.TONE_PROP_BEEP,250);},500L*i);
   handler.postDelayed(this::stop,seconds*1000L);return true;
  }catch(RuntimeException ex){stop();return false;}
 }
 void stop(){
  handler.removeCallbacksAndMessages(null);
  if(tone!=null){tone.release();tone=null;}
 }
}
