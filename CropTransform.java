package in.aurawear.lab;

/** Screen-space translation in a 466px destination. A turn keeps the same subject centred. */
final class CropTransform {
 static final int SIZE=466;
 final int width,height;
 int turns;
 float zoom=1,x,y;
 CropTransform(int w,int h){
  if(w<=0||h<=0)throw new IllegalArgumentException();
  width=w;height=h;
 }
 float scale(){return SIZE*zoom/Math.min(width,height);}
 float extent(boolean horizontal){
  int side=(turns%2==0)==horizontal?width:height;
  return Math.max(0,(side*scale()-SIZE)*.5f);
 }
 float bound(float v,float limit){return Math.max(-limit,Math.min(limit,v));}
 void move(float dx,float dy){
  x=bound(x+dx,extent(true));y=bound(y+dy,extent(false));
 }
 void pinch(float factor,float fx,float fy,float dx,float dy){
  if(!Float.isFinite(factor)||factor<=0)return;
  float next=Math.max(1,Math.min(6,zoom*factor)),r=next/zoom;
  zoom=next;
  move((x-fx)*(r-1)+dx,(y-fy)*(r-1)+dy);
 }
 void rotate(){
  turns=(turns+1)%4;float old=x;x=-y;y=old;move(0,0);
 }
 void reset(){turns=0;zoom=1;x=y=0;}
}
