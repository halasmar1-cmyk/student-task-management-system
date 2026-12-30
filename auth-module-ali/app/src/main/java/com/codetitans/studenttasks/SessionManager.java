package com.codetitans.studenttasks;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS =
            "code_titans_session";

    private static final String KEY_COOKIE =
            "session_cookie";

    private static final String KEY_NAME =
            "user_name";

    private static final String KEY_USER_ID =
            "user_id";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {

        preferences = context.getApplicationContext()
                .getSharedPreferences(
                        PREFS,
                        Context.MODE_PRIVATE
                );
    }

    public void save(
            String name,
            int userId,
            String cookie
    ) {

        preferences.edit()
                .putString(KEY_NAME,
                        name == null ? "" : name)
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_COOKIE,
                        cookie == null ? "" : cookie)
                .apply();

        ApiClient.setSessionCookie(cookie);
    }
    public void saveProfile(String name, String email) {
        preferences.edit().putString(KEY_NAME, name).putString("user_email", email).apply();
    }

    public String getEmail() {
        return preferences.getString("user_email", "");
    }
    public String getCookie() {
        return preferences.getString(KEY_COOKIE, "");
    }

    public String getName() {
        return preferences.getString(KEY_NAME, "Student");
    }

    public int getUserId() {
        return preferences.getInt(KEY_USER_ID, -1);
    }

    public boolean isLoggedIn() {
        return !getCookie().isEmpty();
    }

    public void restoreSession() {
        ApiClient.setSessionCookie(getCookie());
    }

    public void clear() {

        preferences.edit()
                .clear()
                .apply();

        ApiClient.clearSession();
    }
}
