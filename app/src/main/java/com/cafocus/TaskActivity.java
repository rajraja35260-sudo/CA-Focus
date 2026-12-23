package com.cafocus;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskActivity extends Activity {

    LinearLayout taskList;
    EditText taskInput;
    TextView progress;
    SharedPreferences prefs;

    private String today() {
        return new SimpleDateFormat(
            "yyyyMMdd", Locale.getDefault()
        ).format(new Date());
    }

    private void checkNewDay() {
        String savedDay = prefs.getString("day", "");

        if (!savedDay.equals(today())) {
            prefs.edit().clear()
                .putString("day", today())
                .apply();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
            "CA_FOCUS", MODE_PRIVATE
        );

        checkNewDay();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        root.setBackgroundColor(0xFF10151D);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("CA FOCUS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR DAILY STUDY DASHBOARD");
        subtitle.setTextColor(0xFFA5B4C5);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextSize(12);
        root.addView(subtitle);

        TextView clock = new TextView(this);
        clock.setTextSize(34);
        clock.setTextColor(Color.WHITE);
        clock.setGravity(Gravity.CENTER);
        clock.setPadding(0, 25, 0, 0);
        root.addView(clock);

        TextView date = new TextView(this);
        date.setTextColor(0xFFA5B4C5);
        date.setGravity(Gravity.CENTER);
        root.addView(date);

        SimpleDateFormat timeFormat =
            new SimpleDateFormat("hh:mm a", Locale.getDefault());

        SimpleDateFormat dateFormat =
            new SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault());

        clock.setText(timeFormat.format(new Date()));
        date.setText(dateFormat.format(new Date()));

        TextView heading = new TextView(this);
        heading.setText("TODAY'S STUDY TASKS");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(18);
        heading.setPadding(0, 35, 0, 15);
        root.addView(heading);

        taskInput = new EditText(this);
        taskInput.setHint("Enter study task");
        taskInput.setTextColor(Color.WHITE);
        taskInput.setHintTextColor(0xFFA5B4C5);
        root.addView(taskInput);

        Button add = new Button(this);
        add.setText("ADD TASK");
        root.addView(add);

        progress = new TextView(this);
        progress.setTextColor(0xFF72D5A3);
        progress.setTextSize(17);
        progress.setPadding(0, 20, 0, 20);
        root.addView(progress);

        taskList = new LinearLayout(this);
        taskList.setOrientation(LinearLayout.VERTICAL);
        root.addView(taskList);

        add.setOnClickListener(v -> {

            String task = taskInput.getText()
                .toString().trim();

            if (!task.isEmpty()) {

                String old = prefs.getString("tasks", "");

                String updated = old.isEmpty()
                    ? task
                    : old + "\n" + task;

                prefs.edit()
                    .putString("tasks", updated)
                    .apply();

                taskInput.setText("");
                refreshTasks();
            }
        });

        refreshTasks();

        setContentView(scroll);
    }

    private void refreshTasks() {

        taskList.removeAllViews();

        String saved = prefs.getString("tasks", "");

        String[] tasks = saved.isEmpty()
            ? new String[0]
            : saved.split("\n");

        int completed = 0;

        for (int i = 0; i < tasks.length; i++) {

            final int index = i;

            CheckBox check = new CheckBox(this);
            check.setText(tasks[i]);
            check.setTextColor(Color.WHITE);

            check.setChecked(
                prefs.getBoolean("done_" + i, false)
            );

            if (check.isChecked()) completed++;

            check.setOnCheckedChangeListener(
                (button, checked) -> {

                    prefs.edit()
                        .putBoolean("done_" + index, checked)
                        .apply();

                    refreshTasks();
                }
            );

            taskList.addView(check);
        }

        progress.setText(
            "DAILY PROGRESS: " +
            completed + " / " + tasks.length
        );
    }
}
