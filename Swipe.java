package in.aurawear.lab;
final class Swipe {
 static int axis(float x,float y,int slop){
  float dx=Math.abs(x),dy=Math.abs(y);
  if(Math.max(dx,dy)<=slop)return 0;
  return dx>1.35f*dy?1:-1;
 }
 static float progress(int tab,int count,float dx,int width){
  return Math.max(0,Math.min(count-1,tab-Math.max(-1f,Math.min(1f,dx/Math.max(1,width)))));
 }
 static int destination(int tab,float position,long elapsed){
  float delta=position-tab;
  return Math.abs(delta)>=(elapsed<240?.115f:.28f)?tab+(delta>0?1:-1):tab;
 }
}
