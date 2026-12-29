package in.aurawear.lab;
final class AudioState {
 static String label(int state){
  switch(state){
   case 0:return "Disconnected";
   case 1:return "Connecting";
   case 2:return "Connected";
   case 3:return "Disconnecting";
   default:return "Unknown";
  }
 }
 static boolean candidate(String name){
  if(name==null)return false;
  String normal=name.trim().replaceFirst("(?i)^(?:BT|CALL|AUDIO)[ _-]+","").replaceFirst("(?i)[ _-]+(?:BT|CALL|AUDIO)$","");
  return Fastrack.matches(normal);
 }
 static String roles(boolean calls,boolean media){
  if(calls&&media)return "Calls + media";
  if(calls)return "Calls";
  if(media)return "Media";
  return "No audio profile listed in cache";
 }
}
