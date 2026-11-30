/*
 * RenderPlayerService.java
 * Description:
 * Author: zxt
 */

package com.zxt.dlna.dmr;

import com.zxt.dlna.dmp.GPlayer;
import com.zxt.dlna.dmp.IJKPlayer;
import com.zxt.dlna.util.Action;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import player.XLVideoPlayActivity;

public class RenderPlayerService extends Service {

	public IBinder onBind(Intent intent) {
		return null;
	}

	@Override
	public int onStartCommand(Intent intent, int flags, int startId) {
		// DLNA render target must run as a foreground service
		// (mediaPlayback) on targetSdk 34.
		startForegroundCompat();
		onStart(intent, startId);
		return START_STICKY;
	}

	private void startForegroundCompat() {
		NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		if (nm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			NotificationChannel ch = new NotificationChannel(
					"tvremoteime_fg", "小盒精灵服务", NotificationManager.IMPORTANCE_LOW);
			nm.createNotificationChannel(ch);
		}
		Notification.Builder builder;
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			builder = new Notification.Builder(this, "tvremoteime_fg");
		} else {
			builder = new Notification.Builder(this);
		}
		Notification notification = builder
				.setContentTitle("小盒精灵")
				.setContentText("投屏播放中")
				.setSmallIcon(android.R.drawable.ic_dialog_info)
				.build();
		try {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
				startForeground(1, notification,
						ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
			} else {
				startForeground(1, notification);
			}
		} catch (Exception e) {
			Log.w("RenderPlayerService", "startForeground failed", e);
		}
	}

	public void onStart(Intent intent, int startId) {
		//xgf fix bug null point
		if (null != intent) {
			super.onStart(intent, startId);
			String type = intent.getStringExtra("type");
			Intent intent2;

			if (type.equals("audio") ||  type.equals("video")) {
				IJKPlayer.intentTo(IJKPlayer.class,this, intent.getStringExtra("playURI"),intent.getStringExtra("name"));
				/**
				intent2 = new Intent(this, IJKPlayer.class);
				intent2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				intent2.putExtra("videoTitle", intent.getStringExtra("name"));
				intent2.putExtra("videoPath", intent.getStringExtra("playURI"));
				intent2.putExtra("videoIndex", 0);
				startActivity(intent2);
				 **/
			} else {
				intent2 = new Intent(Action.DMR);
				intent2.putExtra("playpath", intent.getStringExtra("playURI"));
				sendBroadcast(intent2);
			}
		}
	}
}
