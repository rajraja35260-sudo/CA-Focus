
package com.cafocus;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FocusStats {

    private final SharedPreferences prefs;

    public FocusStats(Context context) {
        prefs = context.getSharedPreferences(
            "CA_FOCUS_STATS",
            Context.MODE_PRIVATE
        );
    }

    private String getDateKey(long time) {
        return new SimpleDateFormat(
            "yyyyMMdd",
            Locale.getDefault()
        ).format(new Date(time));
    }

    public void addFocusTime(long seconds) {
        if (seconds <= 0) return;

        String key = "day_" +
            getDateKey(System.currentTimeMillis());

        long old = prefs.getLong(key, 0);

        prefs.edit()
            .putLong(key, old + seconds)
            .apply();
    }

    public long getTodaySeconds() {
        String key = "day_" +
            getDateKey(System.currentTimeMillis());

        return prefs.getLong(key, 0);
    }

    public long getWeeklySeconds() {
        Calendar calendar = Calendar.getInstance();

        long total = 0;

        for (int i = 0; i < 7; i++) {
            String key = "day_" +
                getDateKey(calendar.getTimeInMillis());

            total += prefs.getLong(key, 0);

            calendar.add(Calendar.DAY_OF_YEAR, -1);
        }

        return total;
    }

    public String formatTime(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;

        return String.format(
            Locale.getDefault(),
            "%02d:%02d",
            hours,
            minutes
        );
    }
}
