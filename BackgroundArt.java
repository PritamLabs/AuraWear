package in.aurawear.lab;

import java.io.*;
import java.util.Locale;
import java.util.zip.*;

/** Reads a single raster image. Archive entries never become filesystem paths. */
final class BackgroundArt {
 static byte[] extract(InputStream in)throws IOException{
  byte[] archive=A9504.read(in,12*1024*1024);
  int remaining=20*1024*1024;
  try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(archive))){
   for(int i=0;i<128;i++){
    ZipEntry e=zip.getNextEntry();
    if(e==null)break;
    String path=e.getName().toLowerCase(Locale.ROOT);
    if(path.contains("..")||path.startsWith("/")||path.contains("\\"))throw new IOException();
    boolean image=path.matches("(.*/)?(background|bg|wallpaper|watchface_bg)([_-]?[0-9]+)?[.](png|jpe?g|webp)");
    if(image)return A9504.read(zip,Math.min(remaining,5*1024*1024));
    byte[] chunk=new byte[8192];
    for(int n;(n=zip.read(chunk))!=-1;)if((remaining-=n)<0)throw new IOException();
   }
  }
  throw new IOException("No background");
 }
}
