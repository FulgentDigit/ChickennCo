package com.chickennco.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;
import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class ApiClient {

    public static final String BASE_URL =
            "https://uhd.com.ng/chickennco/api/";

    private static final String PREFS = "chickennco_auth";

    private ApiClient() {}

    public static String token(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString("token", "");
    }

    public static void saveAuth(
            Context context,
            String token,
            JSONObject customer
    ) {
        SharedPreferences.Editor editor =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit();

        editor.putString("token", token);

        if (customer != null) {
            editor.putString("customer", customer.toString());
        }

        editor.apply();
    }

    public static void logout(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }

    public static JSONObject request(
            Context context, String endpoint, String method, JSONObject body, boolean auth
    ) throws Exception {
        return requestWithToken(context, endpoint, method, body, auth ? token(context) : "");
    }

    public static JSONObject requestWithToken(
            Context context, String endpoint, String method, JSONObject body, String bearerToken
    ) throws Exception {

        HttpURLConnection conn = null;

        try {
            URL url = new URL(BASE_URL + endpoint);

            conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod(method);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(20000);
            conn.setUseCaches(false);

            conn.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            if (body != null) {
                conn.setDoOutput(true);

                conn.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                byte[] requestBytes =
                        body.toString().getBytes(StandardCharsets.UTF_8);

                try (OutputStream outputStream = conn.getOutputStream()) {
                    outputStream.write(requestBytes);
                    outputStream.flush();
                }
            }

            if (bearerToken != null && !bearerToken.isEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer " + bearerToken);
            }

            int responseCode = conn.getResponseCode();

            InputStream inputStream;

            if (responseCode >= 200 && responseCode < 400) {
                inputStream = conn.getInputStream();
            } else {
                inputStream = conn.getErrorStream();
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream();

            if (inputStream != null) {
                try (InputStream stream = inputStream) {
                    byte[] buffer = new byte[4096];
                    int length;

                    while ((length = stream.read(buffer)) != -1) {
                        output.write(buffer, 0, length);
                    }
                }
            }

            String responseText =
                    output.toString(StandardCharsets.UTF_8.name()).trim();

            if (responseText.isEmpty()) {
                throw new Exception(
                        "Server returned an empty response. HTTP "
                                + responseCode
                );
            }

            JSONObject result;

            try {
                result = new JSONObject(responseText);
            } catch (JSONException e) {
                String preview = responseText;

                if (preview.length() > 500) {
                    preview = preview.substring(0, 500);
                }

                throw new Exception(
                        "Invalid API response. HTTP "
                                + responseCode
                                + ". Server response: "
                                + preview
                );
            }

            boolean success = result.optBoolean(
                    "success",
                    result.optBoolean("ok", false)
            );

            if (responseCode < 200
                    || responseCode >= 300
                    || !success) {

                String message = result.optString(
                        "message",
                        result.optString(
                                "error",
                                "Request failed (HTTP "
                                        + responseCode
                                        + ")"
                        )
                );

                throw new Exception(message);
            }

            return result;

        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static JSONObject object(
            String key,
            String value
    ) throws Exception {

        JSONObject object = new JSONObject();
        object.put(key, value);

        return object;
    }
}
