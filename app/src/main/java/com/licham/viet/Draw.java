package com.licham.viet;
import android.content.Context;
import android.graphics.*;
import java.util.Calendar;
/** Vẽ mọi widget. type: 0=2x1, 1=2x2, 2=tuần 4x2, 3=tháng 4x4, 4=ảnh 4x2 */
class Draw {
 static final int GREEN=0xFF03B535,RED=0xFFB00000,INK=0xFF222222,GRAY=0xFF777777;
 static final String[] WD={"Hai","Ba","Tư","Năm","Sáu","Bảy","CN"};
 static Context ctx;static Canvas c; static Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 static void text(String s,float x,float y,float size,int color,boolean bold,float max){
  p.setColor(color);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create(Typeface.DEFAULT,bold?1:0));p.setTextSize(size);
  float w=p.measureText(s);if(w>max)p.setTextSize(size*max/w);
  c.drawText(s,x,y-(p.ascent()+p.descent())/2,p);}
 static void box(float l,float t,float r,float b,int color){p.setColor(color);c.drawRect(l,t,r,b,p);}
 static int[] lunar(Calendar d){return Lunar.convert(d.get(5),d.get(2)+1,d.get(1));}
 static String title(Calendar d){return "Tháng "+(d.get(2)+1)+" - "+d.get(1);}
 static String wd(Calendar d){int w=d.get(7);return w==1?"Chủ Nhật":"Thứ "+w;}
 static void card(float x,float w,float h){
  Calendar d=Calendar.getInstance();int[] l=lunar(d);float m=x+w/2;
  box(x,0,x+w,h*.2f,RED);
  text(title(d).toUpperCase(),m,h*.1f,h*.11f,-1,true,w*.92f);
  text(wd(d).toUpperCase(),m,h*.29f,h*.11f,INK,true,w*.9f);
  text(""+d.get(5),m,h*.57f,h*.48f,INK,true,w*.9f);
  text("ÂL  "+l[0]+" Tháng "+l[1]+(l[3]==1?"N":""),m,h*.88f,h*.12f,RED,true,w*.92f);}
 static Bitmap render(Context x,int type,int w,int h,int offset){
  ctx=x;Bitmap bm=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);c=new Canvas(bm);
  Path round=new Path();round.addRoundRect(0,0,w,h,w*.04f,w*.04f,Path.Direction.CW);c.clipPath(round);c.drawColor(-1);
  if(type==0){Calendar d=Calendar.getInstance();int[] l=lunar(d);
   box(0,0,w,h*.32f,RED);text(wd(d)+", "+title(d),w/2f,h*.16f,h*.2f,-1,true,w*.92f);
   text(""+d.get(5),w*.28f,h*.66f,h*.55f,INK,true,w*.5f);
   text("ÂL "+l[0]+"/"+l[1],w*.72f,h*.66f,h*.24f,RED,true,w*.46f);
  }else if(type==1){Calendar d=Calendar.getInstance();int[] l=lunar(d);
   text(wd(d),w/2f,h*.17f,h*.13f,INK,true,w*.9f);text(""+d.get(5),w/2f,h*.48f,h*.42f,GREEN,true,w*.9f);
   text(l[0]+" tháng "+l[1]+", "+Lunar.CAN[(l[2]+6)%10]+" "+Lunar.CHI[(l[2]+8)%12],w/2f,h*.82f,h*.11f,INK,false,w*.92f);}
  else if(type==4){
   Bitmap ph=BitmapFactory.decodeFile(x.getFilesDir()+"/photo.jpg");float half=w/2f;
   if(ph==null){box(0,0,half,h,0xFFDDE6F5);text("Chạm để chọn ảnh",half/2,h/2f,h*.1f,INK,false,half*.9f);}
   else{float s=Math.max(half/ph.getWidth(),(float)h/ph.getHeight()),sw=half/s,sh=h/s;
    int l=(int)((ph.getWidth()-sw)/2),t=(int)((ph.getHeight()-sh)/2);
    c.drawBitmap(ph,new Rect(l,t,l+(int)sw,t+(int)sh),new RectF(0,0,half,h),new Paint(2));}
   card(half,half,h);
  }else grid(w,h,type==2,offset);
  return bm;}
 static void grid(int w,int h,boolean week,int offset){
  Calendar now=Calendar.getInstance(),d=(Calendar)now.clone();
  if(!week){d.set(5,1);d.add(2,offset);}
  Calendar shown=(Calendar)d.clone();
  d.add(5,-((d.get(7)+5)%7));
  float head=h*(week?.24f:.13f),cw=w/7f,names=head+h*(week?.12f:.04f);
  box(0,0,w,head,GREEN);
  text(title(shown),w/2f,head/2,head*.48f,-1,true,w*.7f);
  if(!week){text("‹",cw/2,head/2,head*.8f,-1,true,cw);text("›",w-cw/2,head/2,head*.8f,-1,true,cw);}
  for(int i=0;i<7;i++)text(WD[i],cw*(i+.5f),names,w*.038f,i>4?0xFFD50000:INK,true,cw);
  int rows=week?1:6;
  float top=week?h*.42f:head+h*.08f,rh=week?h*.36f:(h-top)/rows,size=Math.min(cw*.4f,rh*(week?.42f:.4f));
  for(int i=0;i<rows*7;i++,d.add(5,1)){
   float cx=cw*(i%7+.5f),y=top+rh*(i/7);int[] l=lunar(d);
   boolean today=d.get(1)==now.get(1)&&d.get(6)==now.get(6),in=week||d.get(2)==shown.get(2);
   if(today){RectF r=new RectF(cx-cw*.46f,y+rh*.03f,cx+cw*.46f,y+rh*.97f);p.setColor(0xFFEAF8EC);c.drawRoundRect(r,12,12,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*.006f);p.setColor(GREEN);c.drawRoundRect(r,12,12,p);p.setStyle(Paint.Style.FILL);}
   text(""+d.get(5),cx,y+rh*.33f,size,today?GREEN:in?INK:0xFFAAAAAA,true,cw);
   if(!Info.events(ctx,d).isEmpty()){box(cx+cw*.24f,y+rh*.06f,cx+cw*.38f,y+rh*.24f,0xFF8A3FFC);}
   boolean special=l[0]==1||l[0]==15;
   text(special?l[0]+"/"+l[1]:""+l[0],cx-cw*.05f,y+rh*.74f,size*.72f,special?0xFFD50000:GRAY,false,cw*.75f);
   p.setColor(Lunar.hoangDao(l)?0xFFF4590E:0xFF999999);c.drawCircle(cx+cw*.33f,y+rh*.74f,w*.006f,p);}
  if(week)text(Lunar.canChi(lunar(now)),w/2f,h*.89f,h*.085f,GRAY,false,w*.92f);
 }
}
