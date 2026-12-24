
package com.cafocus;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Calendar;

public class FocusTimer {

    private final SharedPreferences prefs;

    private static final String PREFS = "CA_FOCUS_TIMER";

    public FocusTimer(Context context) {
        prefs = context.getSharedPreferences(
            PREFS, Context.MODE_PRIVATE
        );
    }

    private String dateKey(long time) {
        return new SimpleDateFormat(
            "yyyyMMdd", Locale.getDefault()
        ).format(new Date(time));
    }

    public boolean isRunning() {
        return prefs.getBoolean("running", false);
    }

    public void start() {
        if (isRunning()) return;

        long now = System.currentTimeMillis();

        prefs.edit()
            .putBoolean("running", true)
            .putLong("start_time", now)
            .putLong("last_update", now)
            .apply();
    }

    private void syncTime() {
        if (!isRunning()) return;

        long last = prefs.getLong("last_update", 0);
        long now = System.currentTimeMillis();

        if (last <= 0 || now <= last) return;

        SharedPreferences.Editor editor = prefs.edit();

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(last);

        while (calendar.getTimeInMillis() < now) {

            long segmentStart = calendar.getTimeInMillis();

            Calendar nextDay = (Calendar) calendar.clone();
            nextDay.add(Calendar.DAY_OF_YEAR, 1);
            nextDay.set(Calendar.HOUR_OF_DAY, 0);
            nextDay.set(Calendar.MINUTE, 0);
            nextDay.set(Calendar.SECOND, 0);
            nextDay.set(Calendar.MILLISECOND, 0);

            long segmentEnd = Math.min(
                now, nextDay.getTimeInMillis()
            );

            long seconds =
                (segmentEnd - segmentStart) / 1000;

            String key = "day_" + dateKey(segmentStart);

            long old = prefs.getLong(key, 0);

            editor.putLong(key, old + seconds);

            if (segmentEnd >= now) break;

            calendar.setTimeInMillis(segmentEnd);
        }

        editor.putLong("last_update", now);
        editor.apply();
    }

    public void pause() {
        if (!isRunning()) return;

        syncTime();

        prefs.edit()
            .putBoolean("running", false)
            .remove("start_time")
            .remove("last_update")
            .apply();
    }

    public void reset() {
        if (isRunning()) pause();

        prefs.edit()
            .putLong(
                "day_" + dateKey(System.currentTimeMillis()),
                0
            )
            .apply();
    }

    public long getSessionSeconds() {
        if (!isRunning()) return 0;

        long start = prefs.getLong("start_time", 0);

        return Math.max(
            0,
            (System.currentTimeMillis() - start) / 1000
        );
    }

    public long getTodaySeconds() {
        syncTime();

        return prefs.getLong(
            "day_" + dateKey(System.currentTimeMillis()),
            0
        );
    }

    public long getWeeklySeconds() {
        syncTime();

        Calendar calendar = Calendar.getInstance();
        long total = 0;

        for (int i = 0; i < 7; i++) {

            String key = "day_" +
                dateKey(calendar.getTimeInMillis());

            total += prefs.getLong(key, 0);

            calendar.add(Calendar.DAY_OF_YEAR, -1);
        }

        return total;
    }

    public String formatTime(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remaining = seconds % 60;

        return String.format(
            Locale.getDefault(),
            "%02d:%02d:%02d",
            hours, minutes, remaining
        );
    }
}
