package com.cafocus;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.*;
import android.view.View;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;

public class TaskActivity extends Activity {

    LinearLayout taskList;
    EditText taskInput;
    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences("CA_FOCUS", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(0xFF10151D);

        TextView title = new TextView(this);
        title.setText("CA FOCUS — DAILY TASKS");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(20);
        root.addView(title);

        taskInput = new EditText(this);
        taskInput.setHint("Enter study task");
        taskInput.setTextColor(0xFFFFFFFF);
        taskInput.setHintTextColor(0xFFAAAAAA);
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
                String old = preferences.getString("tasks", "");
                String updated = old.isEmpty() ? task : old + "\n" + task;

                preferences.edit().putString("tasks", updated).apply();
                taskInput.setText("");
                refreshTasks();
            }
        });

        refreshTasks();
    }

    private void refreshTasks() {
        taskList.removeAllViews();

        String saved = preferences.getString("tasks", "");
        String[] tasks = saved.isEmpty() ? new String[0] : saved.split("\n");

        for (int i = 0; i < tasks.length; i++) {
            CheckBox check = new CheckBox(this);
            check.setText(tasks[i]);
            check.setTextColor(0xFFFFFFFF);
            taskList.addView(check);
        }
    }
}
