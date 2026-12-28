private String todayTaskKey() {
    return new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date());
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
        check.setButtonTintList(android.content.res.ColorStateList.valueOf(CYAN));
        check.setChecked(p.getBoolean("done_" + day + "_" + i, false));

        check.setOnCheckedChangeListener((button, checked) ->
            p.edit().putBoolean("done_" + day + "_" + index, checked).apply()
        );

        list.addView(check);
    }
}
