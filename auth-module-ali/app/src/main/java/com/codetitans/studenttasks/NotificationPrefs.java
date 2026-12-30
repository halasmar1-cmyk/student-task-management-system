package com.codetitans.studenttasks;

import android.content.Context;

public final class NotificationPrefs {

    private static final String PREFS = "code_titans_settings";
    private static final String KEY_ENABLED = "notifications_enabled";

    private NotificationPrefs() { }

    public static boolean isEnabled(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_ENABLED, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ENABLED, enabled)
                .apply();
    }
}