package com.cafocus;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StudyWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(
        Context context,
        AppWidgetManager manager,
        int[] appWidgetIds
    ) {
        for (int id : appWidgetIds) {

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

            views.setTextViewText(
                R.id.widget_clock, time
            );

            views.setTextViewText(
                R.id.widget_date, date
            );

            manager.updateAppWidget(id, views);
        }
    }
}
