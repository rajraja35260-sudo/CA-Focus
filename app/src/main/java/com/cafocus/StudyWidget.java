package com.cafocus;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.app.PendingIntent;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StudyWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(
        Context context,
        AppWidgetManager manager,
        int[] ids
    ) {

        for (int id : ids) {

            RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.study_widget
            );

            String time = new SimpleDateFormat(
                "hh:mm a",
                Locale.getDefault()
            ).format(new Date());

            String date = new SimpleDateFormat(
                "EEEE, dd MMMM",
                Locale.getDefault()
            ).format(new Date());

            views.setTextViewText(R.id.widget_clock, time);
            views.setTextViewText(R.id.widget_date, date);

            Intent intent = new Intent(context, TaskActivity.class);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

            views.setOnClickPendingIntent(
                R.id.widget_title,
                pendingIntent
            );

            views.setOnClickPendingIntent(
                R.id.widget_tasks,
                pendingIntent
            );

            manager.updateAppWidget(id, views);
        }
    }
}
