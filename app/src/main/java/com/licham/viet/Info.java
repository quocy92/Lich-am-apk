package com.licham.viet;
import android.content.*;
import java.util.Calendar;
/** Thông tin ngày và sự kiện */
class Info {
 static String[] sp(String s){return s.split(",");}
 static final String[] SAO=sp("Giác,Cang,Đê,Phòng,Tâm,Vĩ,Cơ,Đẩu,Ngưu,Nữ,Hư,Nguy,Thất,Bích,Khuê,Lâu,Vị,Mão,Tất,Chủy,Sâm,Tỉnh,Quỷ,Liễu,Tinh,Trương,Dực,Chẩn");
 static final String[] TRUC=sp("Kiến,Trừ,Mãn,Bình,Định,Chấp,Phá,Nguy,Thành,Thu,Khai,Bế");
 static final String[] THAN=sp("Thanh Long,Minh Đường,Thiên Hình,Chu Tước,Kim Quỹ,Kim Đường,Bạch Hổ,Ngọc Đường,Thiên Lao,Nguyên Vũ,Tư Mệnh,Câu Trận");
 static final String[] NAPAM=sp("Hải Trung Kim,Lư Trung Hỏa,Đại Lâm Mộc,Lộ Bàng Thổ,Kiếm Phong Kim,Sơn Đầu Hỏa,Giản Hạ Thủy,Thành Đầu Thổ,Bạch Lạp Kim,Dương Liễu Mộc,Tuyền Trung Thủy,Ốc Thượng Thổ,Tích Lịch Hỏa,Tùng Bách Mộc,Trường Lưu Thủy,Sa Trung Kim,Sơn Hạ Hỏa,Bình Địa Mộc,Bích Thượng Thổ,Kim Bạch Kim,Phú Đăng Hỏa,Thiên Hà Thủy,Đại Trạch Thổ,Thoa Xuyến Kim,Tang Đố Mộc,Đại Khê Thủy,Sa Trung Thổ,Thiên Thượng Hỏa,Thạch Lựu Mộc,Đại Hải Thủy");
 static final String[] TIET=sp("Xuân Phân,Thanh Minh,Cốc Vũ,Lập Hạ,Tiểu Mãn,Mang Chủng,Hạ Chí,Tiểu Thử,Đại Thử,Lập Thu,Xử Thử,Bạch Lộ,Thu Phân,Hàn Lộ,Sương Giáng,Lập Đông,Tiểu Tuyết,Đại Tuyết,Đông Chí,Tiểu Hàn,Đại Hàn,Lập Xuân,Vũ Thủy,Kinh Trập");
 static double sunDeg(double jd){double T=(jd-2451545.5-7/24.0)/36525,M=357.5291+35999.0503*T;
  double L=280.46645+36000.76983*T+(1.9146-0.004817*T)*Lunar.sin(M)+0.019993*Lunar.sin(2*M);return (L%360+360)%360;}
 static int dayCan(int[] l){return (l[4]+9)%10;}
 static int dayChi(int[] l){return (l[4]+1)%12;}
 static String than(int[] l){int k=(dayChi(l)-((l[1]-1)%6*2)+12)%12;return (Lunar.hoangDao(l)?"Hoàng Đạo":"Hắc Đạo")+": Sao "+THAN[k];}
 static String hanh(int[] l){return NAPAM[(l[4]+49)%60/2];}
 static String sao(int[] l){return SAO[(l[4]+11)%28];}
 static String truc(int[] l){int month=((int)(((sunDeg(l[4]+1)+45)%360)/30)+2)%12;return TRUC[(dayChi(l)-month+12)%12];}
 static String gio(int[] l){StringBuilder s=new StringBuilder();int start=(dayChi(l)%6*2+8)%12;
  for(int h=0;h<12;h++){int k=(h-start+12)%12;if(k==0||k==1||k==4||k==5||k==7||k==10)s.append(s.length()>0?", ":"").append(Lunar.CHI[h]).append(" (").append((h*2+23)%24).append("-").append(h*2+1).append(")");}
  return s.toString();}
 static String detail(int[] l){int can=dayCan(l),xung=(dayChi(l)+6)%12;
  return Lunar.canChi(l)+"\n\nTiết khí: "+TIET[(int)(sunDeg(l[4])/15)]+"\n\nNgũ hành: "+hanh(l)+"\n\nSao: "+sao(l)+"   Trực: "+truc(l)+"\n\n"+than(l)
   +"\n\nTuổi xung: "+Lunar.CAN[(can+2)%10]+" "+Lunar.CHI[xung]+", "+Lunar.CAN[(can+8)%10]+" "+Lunar.CHI[xung]+"\n\nGiờ hoàng đạo: "+gio(l);}
 static String key(Calendar d){return d.get(1)+"-"+d.get(2)+"-"+d.get(5);}
 static SharedPreferences store(Context x){return x.getSharedPreferences("ev",0);}
 static String holiday(Calendar d,int[] l){
  String s=d.get(5)+"/"+(d.get(2)+1),a=l[3]==1?"":l[0]+"/"+l[1];
  String[][] sun={{"1/1","Tết Dương lịch"},{"14/2","Lễ Tình nhân"},{"8/3","Quốc tế Phụ nữ"},{"30/4","Giải phóng miền Nam"},{"1/5","Quốc tế Lao động"},{"1/6","Quốc tế Thiếu nhi"},{"2/9","Quốc khánh"},{"20/10","Phụ nữ Việt Nam"},{"20/11","Nhà giáo Việt Nam"},{"22/12","Thành lập QĐND Việt Nam"},{"25/12","Giáng sinh"}};
  String[][] moon={{"1/1","Tết Nguyên Đán"},{"15/1","Rằm tháng Giêng"},{"10/3","Giỗ Tổ Hùng Vương"},{"15/4","Lễ Phật Đản"},{"5/5","Tết Đoan Ngọ"},{"15/7","Vu Lan"},{"15/8","Tết Trung Thu"},{"23/12","Ông Công Ông Táo"}};
  String r="";for(String[] e:sun)if(e[0].equals(s))r=e[1];
  for(String[] e:moon)if(e[0].equals(a))r+=(r.isEmpty()?"":", ")+e[1];return r;}
 static String events(Context x,Calendar d){
  String h=holiday(d,Draw.lunar(d)),u=store(x).getString(key(d),"");
  return h.isEmpty()?u:u.isEmpty()?h:h+"\n"+u;}
}
