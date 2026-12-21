package com.licham.viet;
import android.app.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.Calendar;
public class Main extends Activity {
 static final int DARK=0xFF0F6B28,GREEN=0xFF03B535,ORANGE=0xFFF25C12,INK=0xFF222222;
 Calendar day=Calendar.getInstance();int page;LinearLayout root,body;
 @Override protected void onResume(){super.onResume();show();Base.updateAll(this);}
 @Override public void onBackPressed(){if(page!=0){page=0;show();}else super.onBackPressed();}
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 LinearLayout box(LinearLayout parent,boolean row,int color){LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);l.setBackgroundColor(color);parent.addView(l,-1,-2);return l;}
 TextView text(LinearLayout p,String s,int size,int color,boolean bold,Runnable r){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(17);t.setPadding(dp(6),dp(5),dp(6),dp(5));
  if(bold)t.setTypeface(null,1);if(r!=null)t.setOnClickListener(v->r.run());
  p.addView(t,p.getOrientation()==0?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2));return t;}
 void go(int days){day.add(5,days);show();}
 void show(){
  root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xFFF4F6F4);
  LinearLayout top=box(root,true,DARK);top.setPadding(0,dp(8),0,dp(8));
  text(top,page==0?"Hôm nay":"‹ Trang chủ",14,-1,false,()->{if(page==0)day=Calendar.getInstance();page=0;show();});
  text(top,page==1?"Sự kiện":"Xin chào: Bạn",17,-1,true,null);
  text(top,"＋ Sự kiện",14,-1,false,this::add);
  if(page!=1)strip();
  ScrollView s=new ScrollView(this);body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(12),dp(12),dp(12),dp(12));
  s.addView(body);root.addView(s,new LinearLayout.LayoutParams(-1,0,1));
  if(page==0)home();else if(page==1)list();else{
   int[] l=Draw.lunar(day);Calendar n=Calendar.getInstance();int chi=(n.get(11)+1)/2%12;
   text(body,day.get(5)+" (DL)   •   "+l[0]+"/"+l[1]+" (ÂL)",24,ORANGE,true,null);
   text(body,"Giờ hiện tại: "+Lunar.CAN[(Info.dayCan(Draw.lunar(n))%5*2+chi)%10]+" "+Lunar.CHI[chi]+"\n\n"+Info.detail(l),16,INK,false,null).setGravity(3);}
  LinearLayout nav=box(root,true,-1);
  text(nav,"⌂\nTrang chủ",13,page==0?GREEN:0xFF777777,true,()->{page=0;show();});
  text(nav,"☑\nSự kiện",13,page==1?GREEN:0xFF777777,true,()->{page=1;show();});
  setContentView(root);}
 void strip(){
  LinearLayout row=box(root,true,DARK);Calendar d=(Calendar)day.clone();d.add(5,-((d.get(7)+5)%7));
  for(int i=0;i<7;i++,d.add(5,1)){Calendar c=(Calendar)d.clone();int[] l=Draw.lunar(c);boolean on=Info.key(c).equals(Info.key(day));
   TextView t=text(row,Draw.WD[i]+"\n"+c.get(5)+"\n"+(l[0]==1||l[0]==15?l[0]+"/"+l[1]:""+l[0])+(Info.events(this,c).isEmpty()?"":"\n▪"),14,on?DARK:i>4?0xFFFF8A50:-1,true,()->{day=c;show();});
   t.setGravity(49);if(on)t.setBackgroundColor(0xFFDDF8DD);}}
 void home(){
  int[] l=Draw.lunar(day);LinearLayout card=box(body,false,-1);
  GradientDrawable g=new GradientDrawable();g.setColor(-1);g.setCornerRadius(dp(16));card.setBackground(g);card.setClipToOutline(true);
  text(box(card,false,GREEN),"Tháng "+(day.get(2)+1)+" năm "+day.get(1)+" ▾",18,-1,true,()->new DatePickerDialog(this,(v,y,m,dd)->{day.set(y,m,dd);show();},day.get(1),day.get(2),day.get(5)).show());
  LinearLayout big=box(card,true,0);big.setGravity(16);
  text(big,"‹",36,GREEN,false,()->go(-1));
  text(big,""+day.get(5),96,GREEN,true,null).setLayoutParams(new LinearLayout.LayoutParams(0,-2,4));
  text(big,"›",36,GREEN,false,()->go(1));
  text(card,Draw.wd(day),22,INK,true,null);
  LinearLayout two=box(card,true,0);two.setGravity(16);
  text(two,Lunar.canChi(l).replace(", tháng","\nTháng").replace(", năm","\nNăm"),16,INK,false,null);
  text(two,l[0]+" Âm lịch\nTháng "+l[1]+(l[3]==1?" nhuận":""),22,ORANGE,true,null);
  text(card,"● "+Info.than(l),16,INK,false,null);
  text(card,"Hành "+Info.hanh(l)+" | Sao "+Info.sao(l)+" | Trực "+Info.truc(l),15,INK,false,null);
  text(card,"Giờ Hoàng Đạo: "+Info.gio(l),15,INK,false,null);
  String e=Info.events(this,day);if(!e.isEmpty())text(card,"▪ "+e,15,0xFF8A3FFC,true,null);
  text(card,"Xem chi tiết",16,ORANGE,true,()->{page=2;show();});}
 void list(){
  Calendar d=Calendar.getInstance();
  for(int i=0;i<366;i++,d.add(5,1)){String e=Info.events(this,d);if(e.isEmpty())continue;Calendar c=(Calendar)d.clone();int[] l=Draw.lunar(c);
   TextView t=text(body,c.get(5)+"/"+(c.get(2)+1)+"/"+c.get(1)+"  (ÂL "+l[0]+"/"+l[1]+")\n"+e,16,INK,false,()->{day=c;page=0;show();});
   t.setGravity(3);t.setBackgroundColor(-1);((LinearLayout.LayoutParams)t.getLayoutParams()).bottomMargin=dp(8);}}
 void add(){
  EditText in=new EditText(this);String k=Info.key(day);in.setText(Info.store(this).getString(k,""));in.setHint("Nội dung (để trống để xóa)");
  new AlertDialog.Builder(this).setTitle("Sự kiện ngày "+day.get(5)+"/"+(day.get(2)+1)).setView(in).setNegativeButton("Hủy",null)
   .setPositiveButton("Lưu",(q,w)->{String v=in.getText().toString().trim();
    if(v.isEmpty())Info.store(this).edit().remove(k).apply();else Info.store(this).edit().putString(k,v).apply();
    Base.updateAll(this);show();}).show();}
}
