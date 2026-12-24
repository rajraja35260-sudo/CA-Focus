package com.cafocus;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.*;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskActivity extends Activity {

    private FocusTimer timer;
    private Handler handler = new Handler();

    private TextView timerText;
    private TextView totalText;
    private TextView statusText;

    private int currentPage = 0;
    private float startX;

    private final int BG = 0xFF080D17;
    private final int CARD = 0xFF111C2C;
    private final int CYAN = 0xFF00D5FF;
    private final int WHITE = Color.WHITE;
    private final int MUTED = 0xFF9BAFC5;

    private boolean permissionRequested = false;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {

            if (timer != null && timerText != null) {

                timerText.setText(
                    timer.formatTime(timer.getSessionSeconds())
                );

                totalText.setText(
                    timer.formatTime(timer.getTodaySeconds())
                );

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

        showPage(0);

        handler.post(ticker);

        if (timer.isRunning()) {
            requestNotificationPermissionAndStart();
        }
    }

    private void requestNotificationPermissionAndStart() {

        if (android.os.Build.VERSION.SDK_INT >= 33) {

            if (checkSelfPermission(
                "android.permission.POST_NOTIFICATIONS"
            ) != PackageManager.PERMISSION_GRANTED) {

                if (!permissionRequested) {
                    permissionRequested = true;

                    requestPermissions(
                        new String[]{
                            "android.permission.POST_NOTIFICATIONS"
                        },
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
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        );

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

        Intent service = new Intent(
            this, FocusService.class
        );

        if (android.os.Build.VERSION.SDK_INT >= 26) {
            startForegroundService(service);
        } else {
            startService(service);
        }
    }

    private void stopFocusService() {

        Intent service = new Intent(
            this, FocusService.class
        );

        service.setAction("STOP");

        startService(service);
    }

    private TextView text(
        String value,
        int size,
        int color
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private LinearLayout column() {

        LinearLayout box = new LinearLayout(this);

        box.setOrientation(
            LinearLayout.VERTICAL
        );

        box.setGravity(Gravity.CENTER);

        return box;
    }

    private LinearLayout card() {

        LinearLayout box = column();

        box.setPadding(20, 22, 20, 22);

        box.setBackgroundColor(CARD);

        return box;
    }

    private Button makeButton(String label) {

        Button b = new Button(this);

        b.setText(label);
        b.setTextColor(WHITE);
        b.setAllCaps(false);

        return b;
    }

    private void showPage(int page) {

        currentPage = page;

        LinearLayout root = column();

        root.setGravity(Gravity.TOP);
        root.setPadding(20, 30, 20, 20);
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);

        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(
            LinearLayout.HORIZONTAL
        );

        TextView brand = text(
            "CA FOCUS", 23, CYAN
        );

        brand.setTypeface(null, Typeface.BOLD);

        header.addView(
            brand,
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        header.addView(
            text((page + 1) + " / 4", 13, MUTED)
        );

        root.addView(header);

        TextView date = text(
            new SimpleDateFormat(
                "EEEE, dd MMMM yyyy",
                Locale.getDefault()
            ).format(new Date()),
            13, MUTED
        );

        date.setPadding(0, 10, 0, 25);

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

        root.addView(
            scroll,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        LinearLayout nav = new LinearLayout(this);

        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, 15, 0, 0);

        String[] labels = {
            "HOME", "STATS", "NOTES", "MORE"
        };

        for (int i = 0; i < 4; i++) {

            final int index = i;

            Button button = makeButton(labels[i]);

            button.setTextColor(
                i == page ? CYAN : MUTED
            );

            button.setOnClickListener(
                v -> showPage(index)
            );

            nav.addView(
                button,
                new LinearLayout.LayoutParams(0, -2, 1)
            );
        }

        root.addView(nav);

        setContentView(root);
    }

    private void buildHome(LinearLayout content) {

        content.addView(
            text("YOUR DAILY FOCUS", 13, MUTED)
        );

        LinearLayout totalCard = card();

        totalCard.addView(
            text("TOTAL FOCUS TIME TODAY", 13, MUTED)
        );

        totalText = text(
            timer.formatTime(timer.getTodaySeconds()),
            30, CYAN
        );

        totalCard.addView(totalText);

        content.addView(totalCard, margin());

        LinearLayout timerCard = card();

        timerCard.addView(
            text("FOCUS TIMER", 15, MUTED)
        );

        timerText = text(
            timer.formatTime(timer.getSessionSeconds()),
            43, WHITE
        );

        timerText.setTypeface(
            null, Typeface.BOLD
        );

        timerText.setPadding(0, 35, 0, 15);

        timerCard.addView(timerText);

        statusText = text(
            timer.isRunning()
                ? "FOCUS SESSION RUNNING"
                : "READY TO FOCUS",
            12, CYAN
        );

        timerCard.addView(statusText);

        Button start = makeButton("START FOCUS");
        Button pause = makeButton("PAUSE");
        Button reset = makeButton("RESET TODAY");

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

        controls.addView(
            start,
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        controls.addView(
            pause,
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        timerCard.addView(controls);

        timerCard.addView(reset);

        content.addView(timerCard, margin());

        LinearLayout tasks = card();

        tasks.addView(
            text("YOUR STUDY TASKS", 18, WHITE)
        );

        EditText input = new EditText(this);

        input.setHint("Enter your study task");
        input.setHintTextColor(MUTED);
        input.setTextColor(WHITE);

        tasks.addView(input);

        Button add = makeButton("ADD TASK");

        tasks.addView(add);

        LinearLayout list = column();

        tasks.addView(list);

        loadTasks(list);

        add.setOnClickListener(v -> {

            String value = input.getText()
                .toString().trim();

            if (!value.isEmpty()) {

                SharedPreferences p =
                    getSharedPreferences(
                        "CA_FOCUS", MODE_PRIVATE
                    );

                String old = p.getString(
                    "tasks", ""
                );

                String updated = old.isEmpty()
                    ? value
                    : old + "\n" + value;

                p.edit()
                    .putString("tasks", updated)
                    .apply();

                input.setText("");

                loadTasks(list);
            }
        });

        content.addView(tasks, margin());
    }

    private void loadTasks(LinearLayout list) {

        list.removeAllViews();

        SharedPreferences p =
            getSharedPreferences(
                "CA_FOCUS", MODE_PRIVATE
            );

        String saved = p.getString(
            "tasks", ""
        );

        if (saved.isEmpty()) {

            list.addView(
                text("No tasks yet", 14, MUTED)
            );

            return;
        }

        String[] tasks = saved.split("\n");

        for (int i = 0; i < tasks.length; i++) {

            final int index = i;

            CheckBox check = new CheckBox(this);

            check.setText(tasks[i]);
            check.setTextColor(WHITE);

            check.setChecked(
                p.getBoolean("done_" + i, false)
            );

            check.setOnCheckedChangeListener(
                (button, checked) -> {

                    p.edit()
                        .putBoolean(
                            "done_" + index,
                            checked
                        )
                        .apply();
                }
            );

            list.addView(check);
        }
    }

    private void buildStats(LinearLayout content) {

        LinearLayout today = card();

        today.addView(
            text("TODAY'S FOCUS", 16, MUTED)
        );

        today.addView(
            text(
                timer.formatTime(
                    timer.getTodaySeconds()
                ),
                32, CYAN
            )
        );

        content.addView(today, margin());

        LinearLayout week = card();

        week.addView(
            text("LAST 7 DAYS", 16, MUTED)
        );

        week.addView(
            text(
                timer.formatTime(
                    timer.getWeeklySeconds()
                ),
                32, WHITE
            )
        );

        content.addView(week, margin());

        content.addView(
            text(
                "Your focus history is stored locally.",
                13, MUTED
            )
        );
    }

    private void buildNotes(LinearLayout content) {

        LinearLayout notes = card();

        notes.addView(
            text("STUDY NOTES", 20, WHITE)
        );

        EditText note = new EditText(this);

        note.setHint(
            "Write your study notes here..."
        );

        note.setHintTextColor(MUTED);
        note.setTextColor(WHITE);
        note.setMinLines(8);
        note.setGravity(Gravity.TOP);

        SharedPreferences p =
            getSharedPreferences(
                "CA_FOCUS_NOTES", MODE_PRIVATE
            );

        note.setText(
            p.getString("notes", "")
        );

        Button save = makeButton("SAVE NOTES");

        save.setOnClickListener(v -> {

            p.edit()
                .putString(
                    "notes",
                    note.getText().toString()
                )
                .apply();

            Toast.makeText(
                this,
                "Notes saved",
                Toast.LENGTH_SHORT
            ).show();
        });

        notes.addView(note);
        notes.addView(save);

        content.addView(notes, margin());
    }

    private void buildMore(LinearLayout content) {

        LinearLayout about = card();

        about.addView(
            text("CA FOCUS 2.0", 25, CYAN)
        );

        about.addView(
            text(
                "Your personal study companion.",
                15, WHITE
            )
        );

        about.addView(
            text(
                "Focus. Learn. Achieve.",
                14, MUTED
            )
        );

        content.addView(about, margin());
    }

    private LinearLayout.LayoutParams margin() {

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);

        lp.setMargins(0, 15, 0, 15);

        return lp;
    }

    private void updateButtons() {

        if (timerText != null) {

            timerText.setText(
                timer.formatTime(
                    timer.getSessionSeconds()
                )
            );
        }

        if (statusText != null) {

            statusText.setText(
                timer.isRunning()
                    ? "FOCUS SESSION RUNNING"
                    : "READY TO FOCUS"
            );
        }

        if (totalText != null) {

            totalText.setText(
                timer.formatTime(
                    timer.getTodaySeconds()
                )
            );
        }
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacks(ticker);

        super.onDestroy();
    }
}
