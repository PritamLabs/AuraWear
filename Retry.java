package in.aurawear.lab;
final class Retry {
 static int seconds(boolean pairedSession,int failures){
  if(!pairedSession&&failures>=3)return -1;
  return Math.min(60,3<<Math.min(5,failures));
 }
}
