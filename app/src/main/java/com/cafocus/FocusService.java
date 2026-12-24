package com.cafocus;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;

public class FocusService extends Service {

    private static final String CHANNEL_ID =
        "CA_FOCUS_CHANNEL";

    private static final int NOTIFICATION_ID = 101;

    private Handler handler;
    private FocusTimer timer;

    private final Runnable updater = new Runnable() {
        @Override
        public void run() {

            if (timer != null && timer.isRunning()) {

                long today = timer.getTodaySeconds();

                updateNotification(
                    "Today's focus: " +
                    timer.formatTime(today)
                );

                handler.postDelayed(this, 1000);

            } else {
                stopForeground(true);
                stopSelf();
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();

        timer = new FocusTimer(this);
        handler = new Handler();

        createNotificationChannel();
    }

    @Override
    public int onStartCommand(
        Intent intent,
        int flags,
        int startId
    ) {

        if (intent != null &&
            "STOP".equals(intent.getAction())) {

            handler.removeCallbacks(updater);
            stopForeground(true);
            stopSelf();

            return START_NOT_STICKY;
        }

        if (!timer.isRunning()) {
            stopSelf();
            return START_NOT_STICKY;
        }

        startForeground(
            NOTIFICATION_ID,
            buildNotification(
                "Focus session running"
            )
        );

        handler.removeCallbacks(updater);
        handler.post(updater);

        return START_STICKY;
    }

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= 26) {

            NotificationChannel channel =
                new NotificationChannel(
                    CHANNEL_ID,
                    "CA Focus Timer",
                    NotificationManager.IMPORTANCE_LOW
                );

            channel.setDescription(
                "Displays your active study timer"
            );

            NotificationManager manager =
                getSystemService(
                    NotificationManager.class
                );

            manager.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification(
        String message
    ) {

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {

            builder = new Notification.Builder(
                this, CHANNEL_ID
            );

        } else {

            builder = new Notification.Builder(this);
        }

        return builder
            .setContentTitle("CA Focus")
            .setContentText(message)
            .setSmallIcon(
                android.R.drawable.ic_lock_idle_alarm
            )
            .setOngoing(true)
            .build();
    }

    private void updateNotification(
        String message
    ) {

        NotificationManager manager =
            (NotificationManager) getSystemService(
                NOTIFICATION_SERVICE
            );

        manager.notify(
            NOTIFICATION_ID,
            buildNotification(message)
        );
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
