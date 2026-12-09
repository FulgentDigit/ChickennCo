package com.fulgentbridge.chickennco;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class ApiClient {

    private static final String BASE_URL =
            "https://uhd.com.ng/chickennco/api/";

    private static final Handler MAIN =
            new Handler(Looper.getMainLooper());

    public interface MenuCallback {
        void onSuccess(List<Dish> dishes);
        void onError(String message);
    }

    private ApiClient() {}

    public static void getMenu(MenuCallback callback) {
        new Thread(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(BASE_URL + "menu.php");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(20000);
                connection.setRequestProperty(
                        "Accept", "application/json"
                );

                int status = connection.getResponseCode();

                InputStream stream = status >= 200 && status < 300
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                String response = readStream(stream);

                if (status < 200 || status >= 300) {
                    throw new Exception("Server returned HTTP " + status);
                }

                JSONObject root = new JSONObject(response);

                if (!root.optBoolean("success", false)) {
                    throw new Exception(
                            root.optString("message", "Unable to load menu")
                    );
                }

                JSONArray data = root.optJSONArray("data");
                List<Dish> dishes = new ArrayList<>();

                if (data != null) {
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject item = data.optJSONObject(i);
                        if (item == null) continue;

                        int id = item.optInt("id", 0);
                        String name = item.optString("name", "Food item");
                        String description =
                                item.optString("description", "");
                        String category =
                                item.optString("category_name", "");
                        String image = item.optString("image_url", "");

                        if (image.isEmpty()) {
                            image = item.optString("image_path", "");
                        }

                        if (!image.isEmpty()
                                && !image.startsWith("http")) {
                            image = "https://uhd.com.ng/chickennco/"
                                    + image.replaceFirst("^/+", "");
                        }

                        double price = item.has("base_price")
                                ? item.optDouble("base_price", 0)
                                : item.optDouble("price", 0);

                        boolean available =
                                item.optInt("is_available", 1) == 1;

                        dishes.add(new Dish(
                                id,
                                name,
                                description,
                                category,
                                image,
                                price,
                                available
                        ));
                    }
                }

                MAIN.post(() -> callback.onSuccess(dishes));

            } catch (Exception e) {
                String message = e.getMessage() == null
                        ? "Unable to connect to Chicken & Co."
                        : e.getMessage();

                MAIN.post(() -> callback.onError(message));

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    private static String readStream(InputStream stream)
            throws Exception {
        if (stream == null) return "";

        StringBuilder result = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }

        return result.toString();
    }
}
