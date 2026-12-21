package com.licham.viet;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
public class Main extends Activity {
 int offset;ImageView img;
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(24,48,24,24);
  img=new ImageView(this);img.setAdjustViewBounds(true);l.addView(img);
  button(l,"‹ Tháng trước",()->{offset--;show();});
  button(l,"Hôm nay",()->{offset=0;show();});
  button(l,"Tháng sau ›",()->{offset++;show();});
  button(l,"Chọn ảnh cho widget",()->startActivity(new Intent(this,Photo.class)));
  ScrollView s=new ScrollView(this);s.addView(l);setContentView(s);}
 void button(LinearLayout l,String t,Runnable r){Button v=new Button(this);v.setText(t);v.setOnClickListener(a->r.run());l.addView(v);}
 void show(){img.setImageBitmap(Draw.render(this,3,1000,1100,offset));}
 @Override protected void onResume(){super.onResume();show();Base.updateAll(this);}
}
