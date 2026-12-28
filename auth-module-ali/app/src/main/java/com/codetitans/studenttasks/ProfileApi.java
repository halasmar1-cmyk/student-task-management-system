package com.codetitans.studenttasks;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ProfileApi {
    // true = بيانات تجريبية لحد ما يجهز الـ API
    public static final boolean USE_MOCK = true;

    public static void get(SessionManager s, ApiClient.Callback cb) {
        send("get", new LinkedHashMap<>(), s, cb);
    }

    public static void update(String name, String email, SessionManager s, ApiClient.Callback cb) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("name", name);
        data.put("email", email);
        send("update", data, s, cb);
    }

    public static void changePassword(String current, String next, SessionManager s, ApiClient.Callback cb) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("currentPassword", current);
        data.put("newPassword", next);
        send("changePassword", data, s, cb);
    }

    private static void send(String action, Map<String, String> data,
                             SessionManager s, ApiClient.Callback cb) {
        data.put("action", action);
        if (!USE_MOCK) {
            ApiClient.post("/api/profile", data, cb);
            return;
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            JSONObject json = new JSONObject();
            try {
                json.put("name", data.containsKey("name") ? data.get("name") : s.getName());
                json.put("email", data.containsKey("email") ? data.get("email") : s.getEmail());
            } catch (JSONException ignored) { }
            cb.onSuccess(json, s.getCookie());
        }, 600);
    }
}