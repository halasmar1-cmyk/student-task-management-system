package com.codetitans.studenttaskmanagement;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ApiClient {

    public static final String BASE_URL =
            "http://10.0.2.2:8080/StudentTaskAPI";

    private static final ExecutorService EXECUTOR =
            Executors.newSingleThreadExecutor();

    private static final Handler MAIN =
            new Handler(Looper.getMainLooper());

    private static volatile String sessionCookie = "";

    private ApiClient() { }

    public interface Callback {
        void onSuccess(JSONObject response, String cookie);
        void onError(String message);
    }

    public static void setSessionCookie(String cookie) {
        sessionCookie = cookie == null ? "" : cookie.trim();
    }

    public static String getSessionCookie() {
        return sessionCookie;
    }

    public static void clearSession() {
        sessionCookie = "";
    }

    // Register
    public static void register(
            String name,
            String email,
            String password,
            Callback callback) {

        Map<String, String> data = new LinkedHashMap<>();

        data.put("action", "register");
        data.put("name", name);
        data.put("email", email);
        data.put("password", password);

        post("/api/auth", data, callback);
    }

    // Login
    public static void login(
            String email,
            String password,
            Callback callback) {

        Map<String, String> data = new LinkedHashMap<>();

        data.put("action", "login");
        data.put("email", email);
        data.put("password", password);

        post("/api/auth", data, callback);
    }

    // Logout
    public static void logout(Callback callback) {

        Map<String, String> data = new LinkedHashMap<>();

        data.put("action", "logout");

        post("/api/auth", data, new Callback() {

            @Override
            public void onSuccess(JSONObject response, String cookie) {
                clearSession();
                callback.onSuccess(response, "");
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    // General POST request
    public static void post(
            String endpoint,
            Map<String, String> values,
            Callback callback) {

        if (callback == null) {
            throw new IllegalArgumentException(
                    "Callback is required.");
        }

        EXECUTOR.execute(() -> {

            HttpURLConnection connection = null;

            try {

                String normalizedEndpoint =
                        endpoint.startsWith("/")
                                ? endpoint
                                : "/" + endpoint;

                URL url = new URL(
                        BASE_URL + normalizedEndpoint);

                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/x-www-form-urlencoded; charset=UTF-8");

                connection.setRequestProperty(
                        "Accept",
                        "application/json");

                String cookieBeforeRequest = sessionCookie;

                if (!cookieBeforeRequest.isEmpty()) {
                    connection.setRequestProperty(
                            "Cookie",
                            cookieBeforeRequest);
                }

                StringBuilder form = new StringBuilder();

                for (Map.Entry<String, String> entry
                        : values.entrySet()) {

                    if (form.length() > 0) {
                        form.append('&');
                    }

                    form.append(URLEncoder.encode(
                            entry.getKey(),
                            StandardCharsets.UTF_8.name()));

                    form.append('=');

                    form.append(URLEncoder.encode(
                            entry.getValue() == null
                                    ? ""
                                    : entry.getValue(),
                            StandardCharsets.UTF_8.name()));
                }

                byte[] body = form.toString().getBytes(
                        StandardCharsets.UTF_8);

                try (OutputStream output =
                             connection.getOutputStream()) {

                    output.write(body);
                    output.flush();
                }

                int statusCode =
                        connection.getResponseCode();

                InputStream stream =
                        (statusCode >= 200 && statusCode < 400)
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                String responseText = readStream(stream);

                JSONObject json =
                        new JSONObject(responseText);

                String responseCookie =
                        extractJSessionId(
                                connection.getHeaderField("Set-Cookie"));

                String effectiveCookie =
                        responseCookie.isEmpty()
                                ? cookieBeforeRequest
                                : responseCookie;

                if (statusCode < 200 || statusCode >= 300) {

                    String message = json.optString(
                            "message",
                            "HTTP error: " + statusCode);

                    postError(callback, message);

                } else if (!"success".equalsIgnoreCase(
                        json.optString("status"))) {

                    postError(
                            callback,
                            json.optString(
                                    "message",
                                    "The server rejected the request."));

                } else {

                    if (!effectiveCookie.isEmpty()) {
                        sessionCookie = effectiveCookie;
                    }

                    JSONObject result = json;
                    String resultCookie = effectiveCookie;

                    MAIN.post(() ->
                            callback.onSuccess(
                                    result,
                                    resultCookie));
                }

            } catch (Exception e) {

                String message = e.getMessage();

                if (message == null || message.trim().isEmpty()) {
                    message =
                            "Could not connect to server. Check Tomcat and the API URL.";
                }

                postError(callback, message);

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private static void postError(
            Callback callback,
            String message) {

        final String safeMessage =
                (message == null || message.trim().isEmpty())
                        ? "Request failed."
                        : message;

        MAIN.post(() ->
                callback.onError(safeMessage));
    }

    private static String extractJSessionId(
            String setCookieHeader) {

        if (setCookieHeader == null) {
            return "";
        }

        String[] parts = setCookieHeader.split(";");

        for (String part : parts) {

            String value = part.trim();

            if (value.startsWith("JSESSIONID=")) {
                return value;
            }
        }

        return "";
    }

    private static String readStream(
            InputStream stream) throws Exception {

        if (stream == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(
                                     stream,
                                     StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }

        return result.toString();
    }
}
