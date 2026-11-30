package com.android.tvremoteime;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.android.tvremoteime.adb.AdbHelper;

/**
 * Created by kingt on 2018/3/5.
 */

public class IMEServiceBroadCastReceiver extends BroadcastReceiver {
    private final String TAG = "IMEServiceBCR";
    private final String ACTION_BOOT = "android.intent.action.BOOT_COMPLETED";
    private final String MEDIA_MOUNTED = "android.intent.action.MEDIA_MOUNTED";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "receive msg:" + intent.getAction());
       if (ACTION_BOOT.equals(intent.getAction()) ||
               MEDIA_MOUNTED.equals(intent.getAction())) {
           if(!Environment.isDefaultIME(context)) {
               Log.d(TAG, "startService.....");
               // Implicit service intents are banned since API 21 and
               // background starts since API 26: explicit intent +
               // startForegroundService. May still be rejected if the
               // system considers the app backgrounded; never crash the
               // receiver on that.
               try {
                   Intent serviceIntent = new Intent(context, IMEService.class);
                   if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                       context.startForegroundService(serviceIntent);
                   } else {
                       context.startService(serviceIntent);
                   }
               } catch (Exception e) {
                   Log.w(TAG, "start IMEService failed", e);
               }
               if(AdbHelper.getInstance() == null) AdbHelper.createInstance();
           }
       }
    }
}
