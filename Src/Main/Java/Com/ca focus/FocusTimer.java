
package com.cafocus;

import android.content.Context;
import android.content.SharedPreferences;

public class FocusTimer {

    private static final String PREFS = "CA_FOCUS_TIMER";

    private static final String KEY_RUNNING = "running";
    private static final String KEY_START = "start_time";
    private static final String KEY_TOTAL = "total_seconds";

    private final SharedPreferences prefs;

    public FocusTimer(Context context) {
        prefs = context.getSharedPreferences(
            PREFS, Context.MODE_PRIVATE
        );
    }

    public boolean isRunning() {
        return prefs.getBoolean(KEY_RUNNING, false);
    }

    public void start() {
        if (isRunning()) return;

        prefs.edit()
            .putBoolean(KEY_RUNNING, true)
            .putLong(KEY_START, System.currentTimeMillis())
            .apply();
    }

    public void pause() {
        if (!isRunning()) return;

        long elapsed = getSessionSeconds();

        prefs.edit()
            .putBoolean(KEY_RUNNING, false)
            .putLong(
                KEY_TOTAL,
                getSavedTotal() + elapsed
            )
            .remove(KEY_START)
            .apply();
    }

    public void reset() {
        prefs.edit()
            .putBoolean(KEY_RUNNING, false)
            .putLong(KEY_TOTAL, 0)
            .remove(KEY_START)
            .apply();
    }

    public long getSessionSeconds() {
        if (!isRunning()) return 0;

        long start = prefs.getLong(KEY_START, 0);

        if (start == 0) return 0;

        return Math.max(
            0,
            (System.currentTimeMillis() - start) / 1000
        );
    }

    public long getSavedTotal() {
        return prefs.getLong(KEY_TOTAL, 0);
    }

    public long getTodayTotal() {
        return getSavedTotal() + getSessionSeconds();
    }
}
