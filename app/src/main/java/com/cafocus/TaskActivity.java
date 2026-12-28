package com.cafocus;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskActivity extends Activity {

    private FocusTimer timer;
    private Handler handler;

    private TextView timerText;
    private TextView totalText;
    private TextView statusText;

    private int currentPage = 0;
    private String lastShownDay = "";

    private final int BG = 0xFF080D17;
    private final int CARD = 0xFF111C2C;
    private final int BUTTON_BG = 0xFF16263B;
    private final int BORDER = 0xFF1E324D;
    private final int CYAN = 0xFF00D5FF;
    private final int WHITE = Color.WHITE;
    private final int MUTED = 0xFF9BAFC5;

    private boolean permissionRequested = false;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (timer != null && timerText != null) {
                timerText.setText(timer.formatTime(timer.getSessionSeconds()));
                totalText.setText(timer.formatTime(timer.getTodaySeconds()));
                statusText.setText(
                    timer.isRunning()
                        ? "FOCUS SESSION RUNNING"
                        : "READY TO FOCUS"
                );
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        timer = new FocusTimer(this);
        handler = new Handler(Looper.getMainLooper());
        lastShownDay = todayTaskKey();

        showPage(0);
        handler.post(ticker);

        if (timer.isRunning()) {
            requestNotificationPermissionAndStart();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        String today = todayTaskKey();
        if (!today.equals(lastShownDay)) {
            lastShownDay = today;
            showPage(currentPage);
        } else {
            updateButtons();
        }
    }

    private void requestNotificationPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
                if (!permissionRequested) {
                    permissionRequested = true;
                    requestPermissions(
                        new String[]{"android.permission.POST_NOTIFICATIONS"},
                        100
                    );
                }
                return;
            }
        }
        startFocusService();
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (timer.isRunning()) {
                startFocusService();
            } else {
                Toast.makeText(
                    this,
                    "Notification permission is needed for the background notification.",
                    Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void startFocusService() {
        Intent service = new Intent(this, FocusService.class);
        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(service);
        } else {
            startService(service);
        }
    }

    private void stopFocusService() {
        Intent service = new Intent(this, FocusService.class);
        service.setAction("STOP");
        startService(service);
    }

    private String todayTaskKey() {
        return new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date());
    }

    private GradientDrawable roundedBox(int fillColor, int strokeColor, int radiusPx, int strokeWidthPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        
