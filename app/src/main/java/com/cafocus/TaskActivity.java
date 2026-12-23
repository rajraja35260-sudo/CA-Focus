package com.cafocus;

import android.app.Activity;
import android.os.Bundle;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.widget.*;
import android.graphics.Color;

public class TaskActivity extends Activity {

    LinearLayout taskList;
    EditText taskInput;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("CA_FOCUS", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.rgb(16, 21, 29));

        TextView title = new TextView(this);
        title.setText("CA FOCUS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your daily study tasks");
        subtitle.setTextColor(0xFFA5B4C5);
        root.addView(subtitle);

        taskInput = new EditText(this);
        taskInput.setHint("Enter a study task");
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
            String task = taskInput.getText().toString().trim();

            if (!task.isEmpty()) {
                String old = prefs.getString("tasks", "");
                String updated = old.isEmpty()
                    ? task
                    : old + "\n" + task;

                prefs.edit().putString("tasks", updated).apply();
                taskInput.setText("");
                refreshTasks();
                updateWidget();
            }
        });

        refreshTasks();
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

            check.setOnCheckedChangeListener((button, checked) -> {
                prefs.edit()
                    .putBoolean("done_" + index, checked)
                    .apply();

                updateWidget();
            });

            taskList.addView(check);
        }

        TextView progress = new TextView(this);
        progress.setText(
            "Progress: " + completed + " / " + tasks.length
        );
        progress.setTextColor(0xFF72D5A3);
        taskList.addView(progress);
    }

    private void updateWidget() {
        AppWidgetManager manager =
            AppWidgetManager.getInstance(this);

        ComponentName component =
            new ComponentName(this, StudyWidget.class);

        int[] ids = manager.getAppWidgetIds(component);

        new StudyWidget().onUpdate(this, manager, ids);
    }
}
