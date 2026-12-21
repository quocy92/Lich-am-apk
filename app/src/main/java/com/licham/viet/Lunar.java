package com.licham.viet;
/** Âm lịch Việt Nam (GMT+7), thuật toán Hồ Ngọc Đức */
public class Lunar {
 static final String[] CAN={"Giáp","Ất","Bính","Đinh","Mậu","Kỷ","Canh","Tân","Nhâm","Quý"};
 static final String[] CHI={"Tý","Sửu","Dần","Mão","Thìn","Tỵ","Ngọ","Mùi","Thân","Dậu","Tuất","Hợi"};
 static int jd(int d,int m,int y){int a=(14-m)/12,Y=y+4800-a,M=m+12*a-3;return d+(153*M+2)/5+365*Y+Y/4-Y/100+Y/400-32045;}
 static double sin(double x){return Math.sin(x*Math.PI/180);}
 static int newMoon(int k){double T=k/1236.85,T2=T*T,T3=T2*T;
  double J=2415020.75933+29.53058868*k+0.0001178*T2-0.000000155*T3+0.00033*sin(166.56+132.87*T-0.009173*T2);
  double M=359.2242+29.10535608*k-0.0000333*T2,P=306.0253+385.81691806*k+0.0107306*T2,F=21.2964+390.67050646*k-0.0016528*T2;
  double c=(0.1734-0.000393*T)*sin(M)+0.0021*sin(2*M)-0.4068*sin(P)+0.0161*sin(2*P)-0.0004*sin(3*P)+0.0104*sin(2*F)-0.0051*sin(M+P)
   -0.0074*sin(M-P)+0.0004*sin(2*F+M)-0.0004*sin(2*F-M)-0.0006*sin(2*F+P)+0.001*sin(2*F-P)+0.0005*sin(2*P+M);
  double dt=-0.000278+0.000265*T+0.000262*T2;
  return (int)Math.floor(J+c-dt+0.5+7/24.0);}
 static int sun(int day){double T=(day-2451545.5-7/24.0)/36525,T2=T*T,M=357.5291+35999.0503*T-0.0001559*T2;
  double L=280.46645+36000.76983*T+0.0003032*T2+(1.9146-0.004817*T)*sin(M)+(0.019993-0.000101*T)*sin(2*M)+0.00029*sin(3*M);
  L%=360;if(L<0)L+=360;return (int)(L/30);}
 static int month11(int y){int k=(int)((jd(31,12,y)-2415021)/29.530588853),n=newMoon(k);return sun(n)>=9?newMoon(k-1):n;}
 /** trả về {ngày, tháng, năm, nhuận, jd} */
 static int[] convert(int d,int m,int y){
  int n=jd(d,m,y),k=(int)((n-2415021.076998695)/29.530588853),start=newMoon(k+1);
  if(start>n)start=newMoon(k);
  int a=month11(y),b=a,ly;
  if(a>=start){ly=y;a=month11(y-1);}else{ly=y+1;b=month11(y+1);}
  int diff=(start-a)/29,lm=diff+11,leap=0;
  if(b-a>365){int lk=(int)Math.floor((a-2415021.076998695)/29.530588853+0.5),i=1,last,arc=sun(newMoon(lk+1));
   do{last=arc;i++;arc=sun(newMoon(lk+i));}while(arc!=last&&i<14);
   int off=i-1;if(diff>=off){lm=diff+10;if(diff==off)leap=1;}}
  if(lm>12)lm-=12;
  if(lm>=11&&diff<4)ly--;
  return new int[]{n-start+1,lm,ly,leap,n};}
 static boolean hoangDao(int[] l){int k=((l[4]+1)%12-((l[1]-1)%6*2)+12)%12;return k==0||k==1||k==4||k==5||k==7||k==10;}
 static String canChi(int[] l){return "Ngày "+CAN[(l[4]+9)%10]+" "+CHI[(l[4]+1)%12]+", tháng "+CAN[(l[2]*12+l[1]+3)%10]+" "+CHI[(l[1]+1)%12]+", năm "+CAN[(l[2]+6)%10]+" "+CHI[(l[2]+8)%12];}
}
