package ru.tavern.dnd;

import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

// Only the verified private APK is readable, via a temporary read grant.
public final class UpdateProvider extends ContentProvider {
    static final String MIME="application/vnd.android.package-archive";
    static Uri uri(Context c){return Uri.parse("content://"+c.getPackageName()+".update/update.apk");}
    static File file(Context c){return new File(c.getCacheDir(),"verified-update.apk");}
    @Override public boolean onCreate(){return true;}
    @Override public String getType(Uri uri){return uri(getContext()).equals(uri)?MIME:null;}
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
        if(!"r".equals(mode)||getType(uri)==null)throw new FileNotFoundException();
        return ParcelFileDescriptor.open(file(getContext()),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Cursor query(Uri uri,String[] columns,String where,String[] args,String sort){
        if(getType(uri)==null)return null;
        if(columns==null)columns=new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};
        MatrixCursor cursor=new MatrixCursor(columns);
        MatrixCursor.RowBuilder row=cursor.newRow();
        for(String col:columns){
            if(OpenableColumns.DISPLAY_NAME.equals(col))row.add("update.apk");
            else if(OpenableColumns.SIZE.equals(col))row.add(file(getContext()).length());
            else row.add(null);
        }
        return cursor;
    }
    @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException();}
    @Override public int update(Uri uri,ContentValues v,String s,String[] args){throw new UnsupportedOperationException();}
    @Override public int delete(Uri uri,String s,String[] args){throw new UnsupportedOperationException();}
}
