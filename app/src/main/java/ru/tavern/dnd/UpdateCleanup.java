package ru.tavern.dnd;

import android.content.*;

public final class UpdateCleanup extends BroadcastReceiver {
    @Override public void onReceive(Context context,Intent intent){
        if(!Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction()))return;
        PendingResult result=goAsync();
        AppUpdate.IO.execute(()->{
            try{
                long id=AppUpdate.id(context);
                if(id>=0&&!UpdateRules.newer(AppUpdate.pending(context).tag,AppUpdate.installed(context)))
                    AppUpdate.clean(context,id);
            }catch(Exception ignored){}finally{result.finish();}
        });
    }
}
