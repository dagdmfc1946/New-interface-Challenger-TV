package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;

/** One public opponent crest, cached atomically with its team ID. Worker thread only. */
final class MillosCrestSource {
    private static final int MAX_BYTES=128*1024;
    static String url(String id){
        return id!=null && id.matches("[1-9]\\d{0,5}")
                ?"https://1287719000.rsc.cdn77.org/escudos/"+id+".gif":null;
    }
    static Bitmap load(Context context,String id){
        String address=url(id);
        if(address==null)return null;
        SharedPreferences prefs=context.getSharedPreferences("millos_crest",Context.MODE_PRIVATE);
        if(id.equals(prefs.getString("id",""))){
            String encoded=prefs.getString("image","");
            if(encoded.length()<=MAX_BYTES*4/3+4){
                try {Bitmap b=decode(Base64.decode(encoded,Base64.NO_WRAP));if(b!=null)return b;}
                catch(IllegalArgumentException ignored){ /* damaged cache: request again within rate limit */ }
            }
        }
        long now=System.currentTimeMillis();
        if(id.equals(prefs.getString("attempt_id",""))&&now-prefs.getLong("attempt",0)<30*60_000L)return null;
        prefs.edit().putString("attempt_id",id).putLong("attempt",now).apply();
        try {
            byte[] bytes=read(address,MAX_BYTES);
            Bitmap bitmap=decode(bytes);
            if(bitmap!=null)prefs.edit().putString("id",id).putString("image",Base64.encodeToString(bytes,Base64.NO_WRAP)).apply();
            return bitmap;
        }catch(IOException|RuntimeException ignored){return null;}
    }
    private static Bitmap decode(byte[] bytes){
        if(bytes.length>MAX_BYTES)return null;
        BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;
        BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
        if(options.outWidth<1||options.outHeight<1||options.outWidth>512||options.outHeight>512)return null;
        options.inSampleSize=1;
        while(Math.max(options.outWidth,options.outHeight)/options.inSampleSize>128)options.inSampleSize*=2;
        options.inJustDecodeBounds=false;
        return BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
    }
    static byte[] read(String address,int limit)throws IOException{
        HttpURLConnection c=(HttpURLConnection)new java.net.URL(address).openConnection();
        try {
            c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setInstanceFollowRedirects(false);
            c.setRequestProperty("User-Agent","ChallengerHome/3.1");
            if(c.getResponseCode()!=200)throw new IOException("public resource unavailable");
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(InputStream in=c.getInputStream()){
                byte[] buffer=new byte[8192];int n;
                while((n=in.read(buffer))!=-1){
                    if(Thread.currentThread().isInterrupted()||bytes.size()+n>limit)throw new IOException("resource limit");
                    bytes.write(buffer,0,n);
                }
            }
            return bytes.toByteArray();
        }finally{c.disconnect();}
    }
}
