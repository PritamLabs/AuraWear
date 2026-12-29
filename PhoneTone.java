package in.aurawear.lab;
import android.media.*;
import android.os.*;
import android.content.Context;
final class PhoneTone {
 final Context context;
 PhoneTone(Context c){context=c;}
 final Handler handler=new Handler(Looper.getMainLooper());
 ToneGenerator tone;
 Vibrator motor;
 String result="";
 boolean play(int seconds){
  stop();
  boolean muted=false;
  try{
   muted=context.getSystemService(AudioManager.class).getStreamVolume(AudioManager.STREAM_ALARM)==0;
   if(!muted){
    tone=new ToneGenerator(AudioManager.STREAM_ALARM,70);
    if(tone.startTone(ToneGenerator.TONE_PROP_BEEP,250)){
     for(int i=1;i<seconds*2;i++)handler.postDelayed(()->{if(tone!=null)tone.startTone(ToneGenerator.TONE_PROP_BEEP,250);},500L*i);
     handler.postDelayed(this::stop,seconds*1000L);result="Alarm tone started";return true;
    }
   }
  }catch(RuntimeException ignored){}
  stop();result=muted?"Alarm muted":"Audio unavailable";
  try{
   motor=context.getSystemService(VibratorManager.class).getDefaultVibrator();
   if(motor.hasVibrator()){
    motor.vibrate(VibrationEffect.createWaveform(new long[]{0,300,300,300,300,300,500},0));
    handler.postDelayed(this::stop,seconds*1000L); result+=" • vibration requested";return true;
   }
  }catch(RuntimeException ignored){}
  return false;
 }
 void stop(){
  handler.removeCallbacksAndMessages(null);
  if(tone!=null){tone.release();tone=null;}
  if(motor!=null){motor.cancel();motor=null;}
 }
}
