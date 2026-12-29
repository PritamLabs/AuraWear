package in.aurawear.lab;
enum WatchSettings {
 WAKE("Raise to wake",40), QUIET("Do not disturb",41), OXYGEN("Hourly SpO₂",4), HEART("Hourly heart rate",37);
 final String label;
 final int code;
 WatchSettings(String name,int code){label=name;this.code=code;}
 byte[] encode(boolean on,int start,int end){
  if(start<0||end<0||start>=1440||end>=1440||on&&this!=WAKE&&start==end)throw new IllegalArgumentException();
  byte flag=(byte)(on?170:85);
  if(this==WAKE)return new byte[]{3,40,flag,0,0,0,0,0,0};
  if(!on)start=end=0;
  byte a=(byte)(start/60),b=(byte)(start%60),c=(byte)(end/60),d=(byte)(end%60);
  if(this==QUIET)return new byte[]{3,41,flag,a,b,c,d};
  return new byte[]{3,(byte)code,(byte)(on?136:this==HEART?85:0),(byte)(on?1:0),a,b,c,d,60};
 }
}
