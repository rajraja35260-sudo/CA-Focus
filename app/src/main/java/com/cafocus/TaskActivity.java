
package com.cafocus;

import android.app.Activity;
import android.os.Bundle;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.Intent;
import android.widget.*;
import android.graphics.Color;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskActivity extends Activity {

    LinearLayout taskList;
    EditText taskInput;
    SharedPreferences prefs;

    private String today() {
        return new SimpleDateFormat(
            "yyyyMMdd",
            Locale.getDefault()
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
            "CA_FOCUS",
            MODE_PRIVATE
        );

        checkNewDay();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(0xFF10151D);

        TextView title = new TextView(this);
        title.setText("CA FOCUS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your daily study tasks");
        subtitle.setTextColor(0xFFA5B4C5);
        root.addView(subtitle);

        taskInput = new EditText(this);
        taskInput.setHint("Enter study task");
        taskInput.setTextColor(Color.WHITE);
        taskInput.setHintTextColor(0xFFA5B4C5);
        root.addView(taskInput);

        Button add = new Button(this);
        add.setText("ADD TASK");
        root.addView(add);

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
                updateWidget();
            }
        });

        refreshTasks();
        updateWidget();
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
                        .putBoolean(
                            "done_" + index,
                            checked
                        )
                        .apply();

                    refreshTasks();
                    updateWidget();
                }
            );

            taskList.addView(check);
        }

        TextView progress = new TextView(this);

        progress.setText(
            "DAILY PROGRESS: " +
            completed + " / " + tasks.length
        );

        progress.setTextColor(0xFF72D5A3);
        progress.setTextSize(16);

        taskList.addView(progress);
    }

    private void updateWidget() {

        AppWidgetManager manager =
            AppWidgetManager.getInstance(this);

        ComponentName component =
            new ComponentName(this, StudyWidget.class);

        int[] ids = manager.getAppWidgetIds(component);

        Intent intent = new Intent(this, StudyWidget.class);

        intent.setAction(
            AppWidgetManager.ACTION_APPWIDGET_UPDATE
        );

        intent.putExtra(
            AppWidgetManager.EXTRA_APPWIDGET_IDS,
            ids
        );

        sendBroadcast(intent);
    }
}
