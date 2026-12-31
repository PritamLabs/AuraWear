package in.aurawear.lab;
import android.graphics.*;
import static java.lang.Math.*;
import static in.aurawear.lab.Signature.*;
import static in.aurawear.lab.Signature.TAU;

/** Original scenes in a 480-unit dial. All trajectories close at one turn. */
final class KineticArt {
 final Signature art;
 final int id,n,hot,cool,glint;
 final boolean analog;
 final Paint p;
 final Path path=new Path();
 final Shader sky,lightPool;
 float offset;
 static final int[] accents={0xffff9c6b,0xff8b92ff,0xffff69ac,0xff4effbf,0xff63eaff,0xffff7d50,0xffffcf59,0xffdd68ff,0xff56e6fc,0xffff4a88};
 KineticArt(Signature face){
  art=face;id=face.id;analog=id<50;n=id%50;hot=art.a;cool=art.b;p=art.p;
  glint=accents[(n*7+n/5+(analog?1:4))%10];
  offset=analog?0:(face.layout()==6?0:face.layout()%2==0?93:-93);
  sky=new LinearGradient(-206,-190,144,238,new int[]{cool,0xff111328,0xff050710,alpha(glint,186)},new float[]{0,.34f,.68f,1},Shader.TileMode.CLAMP);
  lightPool=new RadialGradient(0,0,113+8*face.v,new int[]{alpha(glint,126),alpha(glint,53),alpha(cool,0)},
    new float[]{0,.48f,1},Shader.TileMode.CLAMP);
 }
 void pen(int color,float width){art.pen(color,width);}
 void jewel(Canvas c,float x,float y,float r,int col){
  pen(alpha(col,30),0);c.drawCircle(x,y,r*1.9f,p);
  pen(col,0);c.drawCircle(x,y,r,p);pen(0xd0ffffff,0);c.drawCircle(x-r*.28f,y-r*.32f,r*.25f,p);
 }
 void arc(Canvas c,float r,float start,float len,int col,float stroke){
  pen(col,stroke);c.drawArc(-r,-r,r,r,start,len,false,p);
 }
 void polygon(Canvas c,int sides,float r,float turn,int col,float stroke){
  path.rewind();
  for(int i=0;i<sides;i++){
   float k=turn+TAU*i/sides,x=s(k)*r,y=-q(k)*r;
   if(i==0)path.moveTo(x,y);else path.lineTo(x,y);
  }
  path.close();pen(col,stroke);c.drawPath(path,p);
 }
 void stars(Canvas c,float t,int count){
  for(int i=0;i<count;i++){
   float x=(i*179+32)%474-237,y=(i*251+57)%470-235;
   pen(alpha(i%5==0?glint:hot,(int)(147+86*s(i+t))),0);
   c.drawCircle(x,y,1+(i%4)*.55f,p);
  }
 }
 void sun(Canvas c,float x,float y,float r){
  for(int i=4;i>=1;i--){pen(alpha(glint,34),0);c.drawCircle(x,y,r+10*i,p);}
  pen(hot,0);c.drawCircle(x,y,r,p);
 }
 void draw(Canvas c,float t){
  float u=(analog?-1:1)*t+n*.319f;
  pen(-1,0);p.setShader(sky);c.drawCircle(0,0,240,p);
  c.save();
  if(analog)c.rotate((n%3-1)*8);else if(n%2==0)c.scale(-1,1);
  switch(n){
   case 0:case 1:case 2:case 3:case 4:space(c,u);break;
   case 5:case 6:case 7:case 8:case 9:land(c,u);break;
   case 10:case 11:case 12:case 13:case 14:cloth(c,u);break;
   case 15:case 16:case 17:case 18:case 19:garden(c,u);break;
   case 20:case 21:case 22:case 23:case 24:machine(c,u);break;
   case 25:case 26:case 27:case 28:case 29:glass(c,u);break;
   case 30:case 31:case 32:case 33:case 34:tide(c,u);break;
   case 35:case 36:case 37:case 38:case 39:lights(c,u);break;
   case 40:case 41:case 42:case 43:case 44:eclipse(c,u);break;
   default:audio(c,u);
  }
  c.restore();
  // Move the reflected light with the scene. A half-turn of a symmetric
  // wheel or ring should not repeat exactly at the ten on-watch samples.
  c.save();float radius=138+28*s(u*(1+n%3)+n);
  c.translate(radius*q(u),radius*s(u));
  pen(-1,0);p.setShader(lightPool);c.drawCircle(0,0,155,p);p.setShader(null);c.restore();
 }
 void space(Canvas c,float t){
  stars(c,t,52);
  if(n==0&&!analog){
   // The arms rotate around the luminous core at different speeds.
   c.translate(-12,offset*.74f);c.rotate(-23);c.scale(1.16f,.72f);
   for(int arm=0;arm<4;arm++)for(int j=0;j<43;j++){
    float r=24+4.7f*j,a=arm*TAU/4+4.5f*q(.035f*j)+t+.19f*s(t+arm+j);
    float x=r*q(a),y=r*s(a);
    pen(alpha(arm%2==0?hot:glint,245-4*j),0);c.drawCircle(x,y,10-j*.18f,p);
   }
   sun(c,0,0,18);return;
  }
  if(n==0){
   c.rotate(analog?35:-20);sun(c,0,0,analog?80:53);
   for(int i=0;i<4;i++){
    float r=105+32*i,k=t*(i%2+1)+i*1.4f;
    pen(alpha(hot,136),2);c.drawCircle(0,0,r,p);
    jewel(c,r*s(k),r*q(k),6+i*2,i%2==0?glint:hot);
   }
  }else if(n==1){
   if(analog){
    sun(c,14,14,147);pen(0xff090e23,0);c.drawCircle(57+21*s(t),-15+14*q(t),142,p);
    arc(c,185,180+30*s(t),68,glint,3);
   }else{
    // Two ships follow separate tracks. Hulls follow the tangent to each orbit.
    c.rotate(-18);c.scale(1,.97f);
    for(int k=0;k<3;k++){
     float r=162+k*27,a=t*(k==1?-1:1)+k*2.1f;
     arc(c,r,0,360,alpha(hot,65),2);arc(c,r,57.29578f*a-46,44,k==1?hot:glint,4);
     c.save();c.rotate(a*57.29578f);c.translate(r,0);if(k==1)c.scale(1,-1);
     path.rewind();path.moveTo(0,17);path.lineTo(-11,-10);path.lineTo(0,-5);path.lineTo(11,-10);path.close();
     pen(k==1?hot:Color.WHITE,0);c.drawPath(path,p);pen(glint,4);c.drawLine(0,-9,0,-18-6*q(t*3+k),p);c.restore();
    }
   }
  }else if(n==2){
   c.rotate(analog?25:-27);c.translate(0,offset*.65f);
   sun(c,0,0,86);pen(0xff16132b,0);c.drawCircle(15,-9,81,p);
   for(int i=0;i<6;i++){int r=144+i*12;pen(i%3==1?glint:hot,1+i%3);c.drawArc(-r,-39-i*5,r,39+i*5,-22,224,false,p);}
   jewel(c,180*q(t),56*s(t),12,hot);
  }else if(n==3){
   for(int i=0;i<2;i++){
    c.save();c.rotate(i*180);float x=95+32*s(t);
    for(int k=0;k<5;k++)arc(c,x+16*k,t*57.29578f+14*k,117,k%2==0?hot:glint,4+k%2);
    jewel(c,x*q(t),x*s(t),19,i==0?glint:hot);c.restore();
   }
  }else{
   for(int j=0;j<6;j++){c.rotate(60);pen(alpha(j%2==0?hot:glint,146),0);
    path.rewind();path.moveTo(0,0);path.lineTo(175+65*s(t+j),-14);path.lineTo(212,16);path.close();c.drawPath(path,p);}
   for(int j=0;j<5;j++){float r=42+((j*42+t*210/TAU+10000*210)%210);pen(alpha(hot,(int)(255-r)),4);c.drawCircle(0,0,r,p);}
  }
 }
 void land(Canvas c,float t){
  stars(c,t,n==8?9:26);
  float sy=analog?-83:offset-42;
  if(n==5||n==7||n==9)sun(c,(n==7?-112:66)+24*s(t),sy+14*q(t),n==9?60:38);
  if(n==8){
   for(int i=0;i<52;i++){
    float y=(i*97+500*(t/TAU+2))%500-250,x=i*171%490-242;
    pen(alpha(i%3==0?glint:hot,154),1+i%2);c.drawLine(x,y,x-12,y+32+i%18,p);
   }
   for(int i=0;i<5;i++){pen(alpha(hot,105),2);c.drawOval(-93-i*15,80+i*7,93+i*15,110+i*7+10*s(t+i),p);}
   return;
  }
  if(n==6){
   c.rotate(analog?38:0);
   for(int i=0;i<31;i++){
    float x=-245+i*16,y=offset-72+52*s(t+i*.29f)+19*s(3*t-i*.53f);
    pen(i%3==1?glint:i%2==0?cool:hot,9);
    c.drawLine(x,y,x+11,y+96+50*s(t+i*.55f),p);
   }
   return;
  }
  if(n==9){
   float y=offset+15*s(t);
   for(int i=0;i<16;i++){
    float k=12+i*12;pen(alpha(i%2==0?glint:cool,170),4);
    c.drawLine(-215+k*.38f,y+k,215-k*.38f,y+k,p);
    c.drawLine(-12,y,(i-8)*60,y+235,p);
   }
   return;
  }
  for(int j=0;j<5;j++){
   float base=offset-28+j*47,shift=17*s(t+j*.25f)*(j+1);
   path.rewind();path.moveTo(-260,260);
   for(int i=-260;i<=260;i+=n==7?31:7){
    float x=i+shift,y=base+27*s(x*.017f+j)+18*q(x*.046f+j*3);
    if(n==7)y-=max(0,1-abs(i-30-shift*.16f)/114)*105;
    path.lineTo(i,y);
   }
   path.lineTo(260,260);path.close();pen(0xff0d0f20,0);c.drawPath(path,p);
   pen(alpha(j==0?glint:cool,175-j*27),0);c.drawPath(path,p);
   pen(alpha(hot,j==0?225:96),j==0?4:1.6f);c.drawPath(path,p);
  }
 }
 void cloth(Canvas c,float t){
  if(n==10){c.rotate(analog?-40:37);art.scene(c,t);return;}
  if(n==11){
   c.rotate(t*57.29578f);for(int i=0;i<26;i++){
    c.rotate(360f/26);pen(alpha(i%3==0?glint:hot,95),3);
    c.drawOval(-42,-224+22*q(t),65,-30,p);
   }return;
  }
  if(n==12){
   for(int i=0;i<12;i++){
    float u=i*TAU/12,x=105*s(t+u),y=120*q(t-u);
    pen(alpha(i%3==0?glint:hot,180),3);path.rewind();path.moveTo(-240,180*s(u));
    path.cubicTo(x,-310,y,310,240,184*q(u));c.drawPath(path,p);
   }return;
  }
  c.rotate(n==13?-39:22);
  for(int j=0;j<28;j++){
   path.rewind();
   for(int i=0;i<=60;i++){
    float x=i*9-270,y=n==13?68*s(t+x*.02f+j*.13f)+13*j-175:175*s(x*.013f+t+j*.1f)*s(j*.12f);
    if(i==0)path.moveTo(x,y);else path.lineTo(x,y);
   }
   pen(alpha(j%7==0?glint:hot,86+j*5),j%7==0?6:1.6f);c.drawPath(path,p);
  }
 }
 void garden(Canvas c,float t){
  int petals=5+((n*3)%7)+(analog?1:0);
  c.translate(0,offset*.58f);
  if(n==17&&!analog)petals=4;
  for(int layer=0;layer<(n==16?4:2);layer++){
   c.save();c.rotate(22*layer+16*s(t+layer));
   for(int i=0;i<petals;i++){
    c.rotate(360f/petals);
    float r=204-layer*41+(n==19?28*s(t+i):18*q(t+layer)),w=(n==18?91:48)-layer*5;
    path.rewind();path.moveTo(0,0);
    if(n==15){path.lineTo(w,-r*.62f);path.lineTo(0,-r);path.lineTo(-w,-r*.65f);}
    else if(n==17){path.cubicTo(-w*2,-r*.54f,-w,-r*1.33f,0,-r*.8f);path.cubicTo(w,-r*1.33f,w*2,-r*.54f,0,0);}
    else{path.cubicTo(-w,-77,-w,-r,0,-r);path.cubicTo(w,-r,w,-78,0,0);}
    path.close();pen(alpha((i+layer)%3==0?glint:cool,128),0);c.drawPath(path,p);
    pen(alpha(hot,180),2);c.drawPath(path,p);
    if(layer==0&&n!=17)jewel(c,0,-r+15,4+2*s(t+i),hot);
   }
   c.restore();
  }
  jewel(c,0,0,23+7*q(t),glint);
 }
 void machine(Canvas c,float t){
  if(n==20){
   art.scene(c,t);
   arc(c,101,t*57.29578f-65,65,glint,9);
   jewel(c,101*q(t),101*s(t),12,hot);return;
  }
  if(n==21){
   for(int i=0;i<12;i++){
    c.rotate(30);path.rewind();path.moveTo(0,-42);path.quadTo(166,-111,63,-207);path.lineTo(-15,-191);path.close();
    pen(i%3==0?glint:cool,0);c.drawPath(path,p);pen(hot,2);c.drawPath(path,p);
   }
   for(int i=0;i<4;i++)arc(c,89+31*i,t*57.29578f+i*65,86,hot,7);return;
  }
  if(n==22){
   c.rotate(analog?0:45);
   for(int i=0;i<18;i++){
    float x=i*25-219,k=t+i,y=85*s(k);
    pen(alpha(hot,165),2);c.drawLine(x,-230,x,y,p);c.drawLine(x,y,x+18,y+18,p);c.drawLine(x+18,y+18,x+18,240,p);
    jewel(c,x,y,4+i%4,i%3==0?glint:hot);
   }return;
  }
  for(int i=0;i<7;i++){
   float r=68+24*i,a=t*(i%2==0?1:-1)*57.29578f+43*i;
   if(n==23){arc(c,r,a,55+i*15,i%2==0?hot:glint,8);arc(c,r,a+180,24,cool,6);}
   else{
    polygon(c,i+3,r,t*(i%2==0?1:-1)+i*.11f,i%2==0?glint:hot,3);
    jewel(c,r*s(t+i),r*q(t+i),5,hot);
   }
  }
 }
 void glass(Canvas c,float t){
  if(n==25){art.scene(c,t);return;}
  if(n==26||n==29){
   c.rotate(n==26?-38:23);
   for(int i=0;i<19;i++){
    float x=i*28-255,y=offset+29*s(t+i),h=65+34*q(t+i*.64f);
    pen(i%3==0?glint:hot,0);
    path.rewind();path.moveTo(x,y);path.lineTo(x+17,y-h);path.lineTo(x+7,y-2*h);path.close();c.drawPath(path,p);
    pen(cool,0);path.rewind();path.moveTo(x,y);path.lineTo(x+30,y-h);path.lineTo(x+17,y-h);path.close();c.drawPath(path,p);
    if(n==29){pen(alpha(hot,137),3);c.drawLine(x,y+24,x,y+h+36,p);}
   }return;
  }
  int sides=n==27?6:3;
  for(int i=0;i<11;i++){
   float r=46+19*i+10*s(i+t);polygon(c,sides,r,t+i*(n==27?.084f:.2f),i%3==0?glint:hot,i%4==0?7:2);
  }
 }
 void tide(Canvas c,float t){
  if(n==30){
   c.translate(0,offset*.58f);sun(c,-75,-36+8*s(t),34);
   c.save();c.translate(60+39*s(t),-3+11*q(2*t));c.rotate(8*q(t));
   path.rewind();path.moveTo(-35,-9);path.lineTo(-6,-71);path.lineTo(-6,-9);path.close();
   path.moveTo(2,-8);path.lineTo(2,-56);path.lineTo(35,-8);path.close();
   pen(0xfff3f7ff,0);c.drawPath(path,p);pen(glint,9);c.drawLine(-36,1,36,1,p);c.restore();
   for(int j=0;j<9;j++){
    path.rewind();path.moveTo(-250,260);
    for(int x=-250;x<=250;x+=8)path.lineTo(x,14+j*22+12*q(t*2+x*.041f+j*.26f)+5*s(x*.021f-t*3));
    path.lineTo(250,260);path.close();pen(0xff0d1535,0);c.drawPath(path,p);
    pen(alpha(cool,160-13*j),0);c.drawPath(path,p);pen(j%3==0?hot:glint,2.3f);c.drawPath(path,p);
   }
   return;
  }
  if(n==31){
   c.rotate(analog?-24:28);
   for(int i=0;i<120;i++){
    float x=i*113%476-238,y=(i*17+t*480/TAU+960)%480-240;
    float r=4+i%11;pen(alpha(i%7==0?glint:hot,108),1.75f);c.drawCircle(x+6*s(t+i),y,r,p);
   }return;
  }
  if(n==32){
   for(int i=0;i<19;i++){
    float x=i*28-242;
    path.rewind();path.moveTo(x,248);path.cubicTo(x-92,115,x+91*s(t+i),70,x+32*s(t),-57+72*q(t+i));
    pen(i%3==0?glint:cool,10);c.drawPath(path,p);pen(hot,2);c.drawPath(path,p);
   }return;
  }
  if(n==33){
   for(int i=0;i<7;i++){
    c.rotate(360f/7);path.rewind();
    for(int j=0;j<50;j++){float k=t+j*.11f,r=j*5;if(j==0)path.moveTo(0,0);else path.lineTo(r*q(k),r*s(k));}
    pen(i%2==0?hot:glint,3+i);c.drawPath(path,p);
   }return;
  }
  for(int i=0;i<11;i++){
   float k=t+TAU*i/11,r=68+i*15;
   pen(alpha(i%2==0?hot:glint,137),4);c.drawCircle(66*q(k),70*s(k),r,p);
  }
 }
 void lights(Canvas c,float t){
  if(n==35||n==36){
   if(n==36){art.scene(c,t);return;}
   c.rotate(35);stars(c,t,70);
   for(int i=0;i<14;i++){
    float x=i*191%480-240,y=(i*33+480*(t/TAU+2))%480-240;
    pen(i%3==0?glint:hot,3);c.drawLine(x,y-80,x,y,p);jewel(c,x,y,5,i%3==0?glint:hot);
   }return;
  }
  stars(c,t,33);
  if(n==37){
   for(int j=0;j<3;j++)for(int i=0;i<98;i++){
    float x=5*i-242,y=offset*.7f+60*q(t+x*.021f+j*.68f)+18*s(x*.055f-2*t)+28*j;
    pen(alpha(j==0?0xff57ffd1:j==1?0xff78b6ff:0xffdc7aff,116),5);
    c.drawLine(x,y,x+13,y-91+48*s(t+x*.019f+j*.7f),p);
   }
   for(int i=0;i<18;i++){
    float x=30*i-245,y=130+31*s(i*73);
    path.rewind();path.moveTo(x,y);path.lineTo(x+48,250);path.lineTo(x-52,250);path.close();
    pen(i%2==0?0xff0e1430:0xff050a20,0);c.drawPath(path,p);
   }return;
  }
  if(n==38){
   for(int i=1;i<12;i++){
    // A complete cycle maps every layer to itself, including the loop seam.
    float r=((i+11*t/TAU+22)%11)*23;
    polygon(c,4,r,t*.5f+i*.2f,alpha(i%2==0?glint:hot,(int)min(255,5*min(r,253-r))),1+r*.023f);
   }return;
  }
  for(int i=0;i<140;i++){
   float k=i*2.39996f+t,r=(float)sqrt(i)*18;
   jewel(c,r*q(k),r*s(k),2+2*s(i+t),i%6==0?glint:hot);
  }
 }
 void eclipse(Canvas c,float t){
  if(n==40){art.scene(c,t);return;}
  if(n==41){
   sun(c,0,0,165);pen(0xff0b0b1e,0);c.drawCircle(36*q(t),26*s(t),161,p);jewel(c,-160*q(t),-160*s(t),10,hot);return;
  }
  if(n==42){
   c.translate(23*q(t),16*s(t));
   for(int j=0;j<14;j++){
    float r=66+j*13;
    pen(alpha(j%3==0?glint:hot,180),4);c.drawOval(-r,-30-108*abs(s(t+j*.12f)),r,35+105*abs(s(t+j*.12f)),p);c.rotate(12);
   }return;
  }
  if(n==43){
   float y=offset*.7f+18*q(t);
   sun(c,0,y,135);pen(0xff111126,0);
   for(int j=0;j<8;j++)c.drawRect(-140,y+j*18,140,y+j*18+3+j,p);
   for(int j=0;j<5;j++)arc(c,150+j*14,185,165,cool,5);
   return;
  }
  for(int i=0;i<2;i++){
   float k=t+i*3.14159f;sun(c,107*q(k),107*s(k),49);arc(c,120,k*57.29578f+41,97,glint,3);
  }
 }
 void audio(Canvas c,float t){
  if(n==45){art.scene(c,t);return;}
  if(n==46){
   for(int i=0;i<7;i++){
    float r=52+i*24+14*q(t-i*.52f);
    pen(alpha(i%2==0?hot:glint,234-23*i),7);c.drawCircle(0,0,r,p);
   }return;
  }
  c.translate(0,offset*.6f);
  if(n==47){
   for(int i=0;i<10;i++){
    path.rewind();
    for(int j=0;j<92;j++){
     float x=j*6-266,y=9*i-45+(62-i*3)*s(x*.044f+t+i*.3f)*q(x*.017f-t);
     if(j==0)path.moveTo(x,y);else path.lineTo(x,y);
    }
    pen(i==0||i==9?glint:alpha(hot,110),i==0?5:2);c.drawPath(path,p);
   }return;
  }
  for(int i=0;i<35;i++){
   float x=i*14-238,h=29+21*q(t*2-i*.37f)+75*abs(s(t+i*.15f));
   if(n==48){pen(i%6==0?hot:glint,8);c.drawLine(x,-h,x,h,p);}
   else for(int j=-9;j<=9;j++){
    pen(abs(j)*14<h?(abs(j)>6?glint:hot):0x446a60a1,0);
    c.drawRoundRect(x-5,j*14-4,x+5,j*14+4,3,3,p);
   }
  }
 }
}
