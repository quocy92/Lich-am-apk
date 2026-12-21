package com.licham.viet;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.os.*;
import android.widget.RemoteViews;
import java.util.Calendar;
public abstract class Base extends AppWidgetProvider {
 static final Class<?>[] ALL={W21.class,W22.class,W42.class,W44.class,WPhoto.class};
 public static class W21 extends Base{} public static class W22 extends Base{} public static class W42 extends Base{}
 public static class W44 extends Base{} public static class WPhoto extends Base{}
 @Override public void onReceive(Context x,Intent i){
  super.onReceive(x,i);
  String a=i.getAction();SharedPreferences s=x.getSharedPreferences("w",0);
  if("PREV".equals(a)||"NEXT".equals(a)){String k="o"+i.getIntExtra("id",0);s.edit().putInt(k,s.getInt(k,0)+(a.equals("NEXT")?1:-1)).apply();}
  else s.edit().clear().apply();
  updateAll(x);}
 static void updateAll(Context x){
  AppWidgetManager m=AppWidgetManager.getInstance(x);boolean any=false;
  for(int t=0;t<ALL.length;t++)for(int id:m.getAppWidgetIds(new ComponentName(x,ALL[t]))){update(x,m,id,t);any=true;}
  if(any)schedule(x);}
 static void update(Context x,AppWidgetManager m,int id,int t){
  Bundle o=m.getAppWidgetOptions(id);
  int[][] def={{150,70},{150,150},{320,150},{320,320},{320,150}};
  int w=o.getInt("appWidgetMinWidth",def[t][0]),h=o.getInt("appWidgetMaxHeight",def[t][1]);
  if(w<=0)w=def[t][0];if(h<=0)h=def[t][1];
  float k=Math.min(x.getResources().getDisplayMetrics().density,800f/Math.max(w,h));
  RemoteViews v=new RemoteViews(x.getPackageName(),R.layout.widget);
  v.setImageViewBitmap(R.id.img,Draw.render(x,t,(int)(w*k),(int)(h*k),x.getSharedPreferences("w",0).getInt("o"+id,0)));
  Class<?> open=t==4?Photo.class:Main.class;
  v.setOnClickPendingIntent(R.id.img,PendingIntent.getActivity(x,t,new Intent(x,open),PendingIntent.FLAG_IMMUTABLE));
  v.setViewVisibility(R.id.arrows,t==3?0:8);
  if(t==3){v.setOnClickPendingIntent(R.id.prev,arrow(x,"PREV",id));v.setOnClickPendingIntent(R.id.next,arrow(x,"NEXT",id));}
  m.updateAppWidget(id,v);}
 static PendingIntent arrow(Context x,String a,int id){
  return PendingIntent.getBroadcast(x,id,new Intent(x,W44.class).setAction(a).putExtra("id",id),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 static void schedule(Context x){
  Calendar c=Calendar.getInstance();c.add(5,1);c.set(11,0);c.set(12,0);c.set(13,1);
  AlarmManager am=x.getSystemService(AlarmManager.class);
  PendingIntent pi=PendingIntent.getBroadcast(x,99,new Intent(x,W21.class).setAction("MIDNIGHT"),PendingIntent.FLAG_IMMUTABLE);
  if(Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms())am.setExactAndAllowWhileIdle(0,c.getTimeInMillis(),pi);
  else am.setAndAllowWhileIdle(0,c.getTimeInMillis(),pi);}
 @Override public void onAppWidgetOptionsChanged(Context x,AppWidgetManager m,int id,Bundle b){updateAll(x);}
}
