package in.aurawear.lab;
class SwipeTest{
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  check(Swipe.axis(4,5,10)==0&&Swipe.axis(3,24,10)==-1&&Swipe.axis(20,22,10)==-1);
  for(int i=0;i<5;i++)for(int sign:new int[]{1,-1}){
   check(Swipe.axis(sign*60,10,10)==1);
   int goal=Math.max(0,Math.min(4,i-sign));
   check(Swipe.destination(i,Swipe.progress(i,5,sign*150,400),500)==goal);
   check(Swipe.destination(i,Swipe.progress(i,5,sign*60,400),110)==goal);
   check(Swipe.destination(i,Swipe.progress(i,5,sign*60,400),500)==i);
   check(Swipe.destination(i,Swipe.progress(i,5,sign*950,400),400)==goal);
  }
  System.out.println("All five tabs, flicks, drags, axis locks and edge limits passed");
 }
}
