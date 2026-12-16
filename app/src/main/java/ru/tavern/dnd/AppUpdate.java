package ru.tavern.dnd;

import android.app.DownloadManager;
import android.content.*;
import android.content.pm.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import org.json.*;
import java.io.*;
import java.net.*;
import java.security.*;
import java.util.Arrays;
import java.util.concurrent.*;

final class AppUpdate {
    static final ExecutorService IO=Executors.newSingleThreadExecutor();
    private static final String API="https://api.github.com/repos/HazelnutushKa/dnd-pocket-handbook-library/releases/latest";
    final String tag,notes,url,digest;
    final long size;
    private AppUpdate(String tag,String notes,String url,long size,String digest)throws IOException{
        if(!UpdateRules.valid(tag,url,size,digest))throw new IOException("Invalid release");
        this.tag=tag;this.notes=notes;this.url=url;this.size=size;this.digest=digest;
    }
    static AppUpdate latest()throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(API).openConnection();
        c.setConnectTimeout(6000);c.setReadTimeout(7000);
        c.setRequestProperty("Accept","application/vnd.github+json");
        c.setRequestProperty("User-Agent","DND-Pocket-Handbook");
        try{
            if(c.getResponseCode()!=200)throw new IOException();
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            try(InputStream in=c.getInputStream()){
                byte[] buffer=new byte[8192];int n;
                while((n=in.read(buffer))!=-1){
                    if(data.size()+n>1024*1024)throw new IOException();
                    data.write(buffer,0,n);
                }
            }
            JSONObject release=new JSONObject(data.toString("UTF-8"));
            JSONArray assets=release.getJSONArray("assets");
            String notes=release.optString("body","").trim();
            for(int i=0;i<assets.length();i++){
                JSONObject asset=assets.getJSONObject(i);
                if(UpdateRules.APK.equals(asset.optString("name")))
                    return new AppUpdate(release.getString("tag_name"),notes.substring(0,Math.min(notes.length(),6000)),
                            asset.getString("browser_download_url"),asset.getLong("size"),asset.getString("digest"));
            }
            throw new IOException("Missing APK");
        }finally{c.disconnect();}
    }

    static SharedPreferences prefs(Context c){return c.getSharedPreferences("updates",Context.MODE_PRIVATE);}
    static long id(Context c){return prefs(c).getLong("id",-1);}
    static AppUpdate pending(Context c)throws IOException{
        SharedPreferences p=prefs(c);
        return new AppUpdate(p.getString("tag",""),p.getString("notes",""),p.getString("url",""),
                p.getLong("size",0),p.getString("digest",""));
    }
    static String installed(Context c)throws PackageManager.NameNotFoundException{
        return c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionName;
    }
    static void clean(Context c,long expected){
        if(expected!=id(c))return;
        if(expected>=0)try{c.getSystemService(DownloadManager.class).remove(expected);}catch(RuntimeException ignored){}
        UpdateProvider.file(c).delete();
        prefs(c).edit().remove("id").remove("tag").remove("size").remove("notes").remove("url").remove("digest").commit();
    }
    long begin(Context c)throws IOException{
        if(id(c)>=0)return id(c);
        DownloadManager.Request request=new DownloadManager.Request(Uri.parse(url))
            .setTitle("D&D Pocket Handbook "+tag)
            .setDescription("Загрузка обновления")
            .setMimeType(UpdateProvider.MIME)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
            .setDestinationInExternalFilesDir(c,null,"updates/"+java.util.UUID.randomUUID()+".apk");
        DownloadManager dm=c.getSystemService(DownloadManager.class);
        long job=dm.enqueue(request);
        if(!prefs(c).edit().putLong("id",job).putLong("size",size).putString("url",url)
                .putString("digest",digest).putString("tag",tag).putString("notes",notes).commit()){
            dm.remove(job);throw new IOException();
        }
        return job;
    }

    static final class Progress {
        final long bytes;
        final boolean complete,paused;
        Progress(long bytes,int status){
            this.bytes=Math.max(0,bytes);
            complete=status==DownloadManager.STATUS_SUCCESSFUL;
            paused=status==DownloadManager.STATUS_PAUSED;
        }
    }
    static Progress progress(Context c,long job)throws IOException{
        DownloadManager dm=c.getSystemService(DownloadManager.class);
        try(Cursor row=dm.query(new DownloadManager.Query().setFilterById(job))){
            if(row==null||!row.moveToFirst())throw new IOException();
            int state=row.getInt(row.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
            if(state==DownloadManager.STATUS_FAILED)throw new IOException();
            return new Progress(row.getLong(row.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),state);
        }
    }

    private static android.content.pm.Signature[] signatures(PackageInfo info){
        if(Build.VERSION.SDK_INT>=28)return info.signingInfo==null?null:info.signingInfo.getApkContentsSigners();
        return info.signatures;
    }
    private static long code(PackageInfo info){
        return Build.VERSION.SDK_INT>=28?info.getLongVersionCode():info.versionCode;
    }

    // Hash the same bytes we will expose to the installer, not a mutable download URI.
    void verify(Context c,long job)throws Exception{
        File temp=File.createTempFile("update-",".apk",c.getCacheDir());
        try{
            DownloadManager dm=c.getSystemService(DownloadManager.class);
            MessageDigest sha=MessageDigest.getInstance("SHA-256");
            long total=0;
            try(InputStream in=new android.os.ParcelFileDescriptor.AutoCloseInputStream(dm.openDownloadedFile(job));
                OutputStream out=new FileOutputStream(temp)){
                byte[] buf=new byte[65536];int n;
                while((n=in.read(buf))!=-1){
                    total+=n;
                    if(total>size)throw new SecurityException();
                    sha.update(buf,0,n);out.write(buf,0,n);
                }
            }
            String actual=String.format(java.util.Locale.ROOT,"sha256:%064x",new java.math.BigInteger(1,sha.digest()));
            if(total!=size||!digest.equals(actual))throw new SecurityException();
            PackageManager pm=c.getPackageManager();
            int flags=Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES;
            PackageInfo app=pm.getPackageInfo(c.getPackageName(),flags);
            PackageInfo next=pm.getPackageArchiveInfo(temp.getAbsolutePath(),flags);
            android.content.pm.Signature[] trusted=signatures(app);
            if(next==null||!app.packageName.equals(next.packageName)||code(next)<=code(app)
                    ||!tag.equals("v"+next.versionName)||trusted==null||trusted.length==0
                    ||!Arrays.equals(trusted,signatures(next)))throw new SecurityException();
            if(!temp.renameTo(UpdateProvider.file(c)))throw new IOException();
        }finally{temp.delete();}
    }
}