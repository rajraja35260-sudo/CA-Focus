
package com.cafocus;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.app.PendingIntent;
import android.widget.RemoteViews;
import android.content.SharedPreferences;

public class StudyWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(
        Context context,
        AppWidgetManager manager,
        int[] ids
    ) {

        SharedPreferences prefs =
            context.getSharedPreferences(
                "CA_FOCUS",
                Context.MODE_PRIVATE
            );

        String saved = prefs.getString("tasks", "");

        String[] tasks = saved.isEmpty()
            ? new String[0]
            : saved.split("\n");

        for (int id : ids) {

            RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.study_widget
            );

            StringBuilder display = new StringBuilder();

            int completed = 0;

            for (int i = 0; i < tasks.length; i++) {

                boolean done = prefs.getBoolean(
                    "done_" + i,
                    false
                );

                if (done) {
                    completed++;
                }

                display.append(done ? "✓ " : "○ ");
                display.append(tasks[i]);
                display.append("\n");
            }

            if (tasks.length == 0) {
                display.append("No tasks added yet");
            }

            display.append("\n\nProgress: ");
            display.append(completed);
            display.append(" / ");
            display.append(tasks.length);

            views.setTextViewText(
                R.id.widget_tasks,
                display.toString().trim()
            );

            Intent intent = new Intent(
                context,
                TaskActivity.class
            );

            PendingIntent pending = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

            views.setOnClickPendingIntent(
                R.id.widget_title,
                pending
            );

            views.setOnClickPendingIntent(
                R.id.widget_tasks,
                pending
            );

            manager.updateAppWidget(id, views);
        }
    }
}
