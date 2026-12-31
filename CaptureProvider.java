package in.aurawear.lab;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

/** Expose one pre-created, randomly named camera target via a temporary URI grant. */
public final class CaptureProvider extends ContentProvider {
 static final String AUTHORITY="in.aurawear.lab.capture";
 static Uri create(Context context)throws IOException{
  File dir=new File(context.getCacheDir(),"capture");
  if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException();
  File[] old=dir.listFiles();
  if(old!=null)for(File file:old)if(System.currentTimeMillis()-file.lastModified()>3600000L)file.delete();
  File file=new File(dir,java.util.UUID.randomUUID()+".jpg");
  if(!file.createNewFile())throw new IOException();
  return new Uri.Builder().scheme("content").authority(AUTHORITY).appendPath(file.getName()).build();
 }
 static File resolve(Context context,Uri uri){
  if(!AUTHORITY.equals(uri.getAuthority())||uri.getPath()==null||!uri.getPath().matches("/[a-f0-9-]{36}\\.jpg"))throw new IllegalArgumentException();
  return new File(new File(context.getCacheDir(),"capture"),uri.getLastPathSegment());
 }
 public boolean onCreate(){return true;}
 public String getType(Uri uri){return "image/jpeg";}
 public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
  File file=resolve(getContext(),uri);
  if(!file.isFile())throw new FileNotFoundException();
  return ParcelFileDescriptor.open(file,ParcelFileDescriptor.parseMode(mode)&~ParcelFileDescriptor.MODE_CREATE);
 }
 public Cursor query(Uri uri,String[] cols,String s,String[] args,String order){
  File f=resolve(getContext(),uri);
  if(cols==null)cols=new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};
  MatrixCursor c=new MatrixCursor(cols);MatrixCursor.RowBuilder row=c.newRow();
  for(String key:cols)row.add(OpenableColumns.DISPLAY_NAME.equals(key)?f.getName():OpenableColumns.SIZE.equals(key)?Long.valueOf(f.length()):null);
  return c;
 }
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
 public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}
