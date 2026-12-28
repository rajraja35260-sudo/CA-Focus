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
        d.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) {
            d.setStroke(strokeWidthPx, strokeColor);
        }
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private LinearLayout column() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        return box;
    }

    private LinearLayout card() {
        LinearLayout box = column();
        box.setPadding(28, 30, 28, 30);
        box.setBackground(roundedBox(CARD, BORDER, 28, 2));
        return box;
    }

    private Button makeButton(String label, boolean highlight) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(highlight ? CYAN : WHITE);
        b.setAllCaps(false);
        b.setBackground(
            roundedBox(BUTTON_BG, highlight ? CYAN : BORDER, 20, 2)
        );
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(8, 8, 8, 8);
        b.setLayoutParams(lp);
        return b;
    }

    private void showPage(int page) {
        currentPage = page;

        LinearLayout root = column();
        root.setGravity(Gravity.TOP);
        root.setPadding(28, 36, 28, 24);
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView brand = text("CA FOCUS", 23, CYAN);
        brand.setGravity(Gravity.START);
        brand.setTypeface(null, Typeface.BOLD);

        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(text((page + 1) + " / 4", 13, MUTED));
        root.addView(header);

        TextView date = text(
            new SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(new Date()),
            13, MUTED
        );
        date.setGravity(Gravity.START);
        date.setPadding(0, 8, 0, 24);
        root.addView(date);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = column();
        content.setGravity(Gravity.TOP);

        if (page == 0) {
            buildHome(content);
        } else if (page == 1) {
            buildStats(content);
        } else if (page == 2) {
            buildNotes(content);
        } else {
            buildMore(content);
        }

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, 16, 0, 0);

        String[] labels = {"HOME", "STATS", "NOTES", "MORE"};
        for (int i = 0; i < 4; i++) {
            final int index = i;
            Button button = new Button(this);
            button.setText(labels[i]);
            button.setAllCaps(false);
            button.setBackgroundColor(Color.TRANSPARENT);
            button.setTextColor(i == page ? CYAN : MUTED);
            button.setOnClickListener(v -> showPage(index));
            nav.addView(button, new LinearLayout.LayoutParams(0, -2, 1));
        }

        root.addView(nav);
        setContentView(root);
    }

    private void buildHome(LinearLayout content) {
        content.addView(text("YOUR DAILY FOCUS", 13, MUTED));

        LinearLayout totalCard = card();
        totalCard.addView(text("TOTAL FOCUS TIME TODAY", 13, MUTED));
        totalText = text(timer.formatTime(timer.getTodaySeconds()), 32, CYAN);
        totalText.setTypeface(null, Typeface.BOLD);
        totalCard.addView(totalText);
        content.addView(totalCard, margin());

        LinearLayout timerCard = card();
        timerCard.addView(text("FOCUS TIMER", 15, MUTED));

        timerText = text(timer.formatTime(timer.getSessionSeconds()), 44, WHITE);
        timerText.setTypeface(null, Typeface.BOLD);
        timerText.setPadding(0, 30, 0, 14);
        timerCard.addView(timerText);

        statusText = text(
            timer.isRunning() ? "FOCUS SESSION RUNNING" : "READY TO FOCUS",
            12, CYAN
        );
        statusText.setPadding(0, 0, 0, 20);
        timerCard.addView(statusText);

        Button start = makeButton("START FOCUS", true);
        Button pause = makeButton("PAUSE", false);
        Button reset = makeButton("RESET TODAY", false);

        start.setOnClickListener(v -> {
            timer.start();
            requestNotificationPermissionAndStart();
            updateButtons();
        });

        pause.setOnClickListener(v -> {
            timer.pause();
            stopFocusService();
            updateButtons();
        });

        reset.setOnClickListener(v -> {
            timer.reset();
            stopFocusService();
            updateButtons();
        });

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.addView(start, new LinearLayout.LayoutParams(0, -2, 1));
        controls.addView(pause, new LinearLayout.LayoutParams(0, -2, 1));

        timerCard.addView(controls, new LinearLayout.LayoutParams(-1, -2));
        timerCard.addView(reset, new LinearLayout.LayoutParams(-1, -2));
        content.addView(timerCard, margin());

        LinearLayout tasks = card();
        tasks.addView(text("YOUR STUDY TASKS", 18, WHITE));

        EditText input = new EditText(this);
        input.setHint("Enter your study task");
        input.setHintTextColor(MUTED);
        input.setTextColor(WHITE);
        input.setPadding(24, 20, 24, 20);
        input.setBackground(roundedBox(BG, BORDER, 18, 2));
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(-1, -2);
        inputLp.setMargins(0, 18, 0, 12);
        tasks.addView(input, inputLp);

        Button add = makeButton("ADD TASK", true);
        tasks.addView(add, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout list = column();
        list.setGravity(Gravity.START);
        tasks.addView(list, new LinearLayout.LayoutParams(-1, -2));

        loadTasks(list);

        add.setOnClickListener(v -> {
            String value = input.getText().toString().trim();
            if (!value.isEmpty()) {
                SharedPreferences p = getSharedPreferences("CA_FOCUS", MODE_PRIVATE);
                String day = todayTaskKey();
                String tasksKey = "tasks_" + day;
                String old = p.getString(tasksKey, "");
                String updated = old.isEmpty() ? value : old + "\n" + value;
                p.edit().putString(tasksKey, updated).apply();
                input.setText("");
                loadTasks(list);
            }
        });

        content.addView(tasks, margin());
    }

    private void loadTasks(LinearLayout list) {
        list.removeAllViews();

        SharedPreferences p = getSharedPreferences("CA_FOCUS", MODE_PRIVATE);
        String day = todayTaskKey();
        String tasksKey = "tasks_" + day;
        String saved = p.getString(tasksKey, "");

        if (saved.isEmpty()) {
            list.addView(text("No tasks for today yet", 14, MUTED));
            return;
        }

        String[] tasks = saved.split("\n");
        for (int i = 0; i < tasks.length; i++) {
            final int index = i;
            CheckBox check = new CheckBox(this);
            check.setText(tasks[i]);
            check.setTextColor(WHITE);
            check.setButtonTintList(ColorStateList.valueOf(CYAN));
            check.setChecked(p.getBoolean("done_" + day + "_" + i, false));

            check.setOnCheckedChangeListener((button, checked) ->
                p.edit().putBoolean("done_" + day + "_" + index, checked).apply()
            );

            list.addView(check);
        }
    }

    private void buildStats(LinearLayout content) {
        LinearLayout today = card();
        today.addView(text("TODAY'S FOCUS", 16, MUTED));
        today.addView(text(timer.formatTime(timer.getTodaySeconds()), 32, CYAN));
        content.addView(today, margin());

        LinearLayout week = card();
        week.addView(text("LAST 7 DAYS", 16, MUTED));
        week.addView(text(timer.formatTime(timer.getWeeklySeconds()), 32, WHITE));
        content.addView(week, margin());

        content.addView(text("Your focus history is stored locally.", 13, MUTED));
    }

    private void buildNotes(LinearLayout content) {
        LinearLayout notes = card();
        notes.addView(text("STUDY NOTES", 20, WHITE));

        EditText note = new EditText(this);
        note.setHint("Write your study notes here...");
        note.setHintTextColor(MUTED);
        note.setTextColor(WHITE);
        note.setMinLines(8);
        note.setGravity(Gravity.TOP);
        note.setPadding(24, 24, 24, 24);
        note.setBackground(roundedBox(BG, BORDER, 18, 2));

        SharedPreferences p = getSharedPreferences("CA_FOCUS_NOTES", MODE_PRIVATE);
        note.setText(p.getString("notes", ""));

        Button save = makeButton("SAVE NOTES", true);
        save.setOnClickListener(v -> {
            p.edit().putString("notes", note.getText().toString()).apply();
            Toast.makeText(this, "Notes saved", Toast.LENGTH_SHORT).show();
        });

        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(-1, -2);
        noteLp.setMargins(0, 18, 0, 14);
        notes.addView(note, noteLp);
        notes.addView(save, new LinearLayout.LayoutParams(-1, -2));

        content.addView(notes, margin());
    }

    private void buildMore(LinearLayout content) {
        LinearLayout about = card();
        about.addView(text("CA FOCUS 2.1", 25, CYAN));
        about.addView(text("Your personal study companion.", 15, WHITE));
        about.addView(text("Focus. Learn. Achieve.", 14, MUTED));
        content.addView(about, margin());
    }

    private LinearLayout.LayoutParams margin() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 16, 0, 16);
        return lp;
    }

    private void updateButtons() {
        if (timerText != null) {
            timerText.setText(timer.formatTime(timer.getSessionSeconds()));
        }
        if (statusText != null) {
            statusText.setText(
                timer.isRunning() ? "FOCUS SESSION RUNNING" : "READY TO FOCUS"
            );
        }
        if (totalText != null) {
            totalText.setText(timer.formatTime(timer.getTodaySeconds()));
        }
    }

    @Override
    protected void onDestroy() {
        if (handler != null) {
            handler.removeCallbacks(ticker);
        }
        super.onDestroy();
    }
}
