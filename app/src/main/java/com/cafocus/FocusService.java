package com.cafocus;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

public class FocusService extends Service {

    private static final String CHANNEL_ID = "CA_FOCUS_CHANNEL";
    private static final String ACTION_STOP = "STOP";
    private static final int NOTIFICATION_ID = 101;

    private Handler handler;
    private FocusTimer timer;

    private final Runnable updater = new Runnable() {
        @Override
        public void run() {
            if (timer != null && timer.isRunning()) {
                long today = timer.getTodaySeconds();
                updateNotification("Today's focus: " + timer.formatTime(today));
                handler.postDelayed(this, 1000);
            } else {
                stopServiceNow();
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        timer = new FocusTimer(this);
        handler = new Handler(Looper.getMainLooper());
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            if (timer != null && timer.isRunning()) {
                timer.pause();
            }
            stopServiceNow();
            return START_NOT_STICKY;
        }

        if (!timer.isRunning()) {
            stopServiceNow();
            return START_NOT_STICKY;
        }

        startForeground(NOTIFICATION_ID, buildNotification("Focus session running"));
        handler.removeCallbacks(updater);
        handler.post(updater);
        return START_STICKY;
    }

    private void stopServiceNow() {
        handler.removeCallbacks(updater);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE);
        } else {
            @SuppressWarnings("deprecation")
            boolean ignored = true;
            stopForeground(true);
        }
        stopSelf();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "CA Focus Timer",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Displays your active study timer");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private PendingIntent getStopPendingIntent() {
        Intent stopIntent = new Intent(this, FocusService.class);
        stopIntent.setAction(ACTION_STOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getService(this, 102, stopIntent, flags);
    }

    private PendingIntent getOpenAppPendingIntent() {
        Intent openIntent = new Intent(this, TaskActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getActivity(this, 103, openIntent, flags);
    }

    private Notification buildNotification(String message) {
        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            ? new Notification.Builder(this, CHANNEL_ID)
            : new Notification.Builder(this);

        builder
            .setContentTitle("CA Focus")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentIntent(getOpenAppPendingIntent())
            .setOngoing(true)
            .setOnlyAlertOnce(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Notification.Action stopAction = new Notification.Action.Builder(
                null,
                "Pause",
                getStopPendingIntent()
            ).build();
            builder.addAction(stopAction);
        }

        return builder.build();
    }

    private void updateNotification(String message) {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, buildNotification(message));
        }
    }

    @Override
    public void onDestroy() {
        if (handler != null) {
            handler.removeCallbacks(updater);
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
