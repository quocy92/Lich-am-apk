package com.licham.viet;
import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.os.Bundle;
import android.widget.Toast;
public class Photo extends Activity {
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  if(b==null)startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),1);}
 @Override protected void onActivityResult(int q,int r,Intent d){
  if(r==RESULT_OK&&d!=null)try(java.io.OutputStream o=openFileOutput("photo.jpg",0)){
   Bitmap m=ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(),d.getData()),(dec,info,src)->{
    dec.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
    int w=info.getSize().getWidth(),h=info.getSize().getHeight();float s=Math.min(1f,1000f/Math.max(w,h));
    dec.setTargetSize(Math.max(1,(int)(w*s)),Math.max(1,(int)(h*s)));});
   m.compress(Bitmap.CompressFormat.JPEG,90,o);
  }catch(Exception e){Toast.makeText(this,"Không đọc được ảnh",1).show();}
  Base.updateAll(this);finish();}
}
