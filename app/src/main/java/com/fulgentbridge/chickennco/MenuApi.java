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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MenuApi {

    private static final String MENU_URL =
            "https://uhd.com.ng/chickennco/api/menu.php";

    private static final ExecutorService EXECUTOR =
            Executors.newSingleThreadExecutor();

    private static final Handler MAIN =
            new Handler(Looper.getMainLooper());

    private MenuApi() {}

    public interface Callback {
        void onSuccess(List<Dish> dishes, String currency);
        void onError(String message);
    }

    public static void loadMenu(Callback callback) {

        EXECUTOR.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(MENU_URL);

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(20000);
                connection.setRequestProperty(
                        "Accept", "application/json");

                int status = connection.getResponseCode();

                InputStream stream;

                if (status >= 200 && status < 300) {
                    stream = connection.getInputStream();
                } else {
                    stream = connection.getErrorStream();
                }

                if (stream == null) {
                    throw new Exception(
                            "The menu server returned no response.");
                }

                StringBuilder response = new StringBuilder();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                stream,
                                StandardCharsets.UTF_8
                        )
                );

                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                if (status < 200 || status >= 300) {
                    throw new Exception(
                            "Menu request failed. HTTP " + status);
                }

                JSONObject root =
                        new JSONObject(response.toString());

                if (!root.optBoolean("success", false)) {
                    throw new Exception(
                            root.optString(
                                    "message",
                                    "Unable to load menu."
                            )
                    );
                }

                JSONObject payload = root.optJSONObject("data");

                JSONArray rows;

                if (payload != null) {
                    rows = payload.optJSONArray("data");
                } else {
                    rows = root.optJSONArray("data");
                }

                if (rows == null) {
                    throw new Exception(
                            "Invalid menu response format.");
                }

                String currency = "NGN";

                if (payload != null) {
                    currency = payload.optString(
                            "currency",
                            root.optString("currency", "NGN")
                    );
                } else {
                    currency = root.optString(
                            "currency", "NGN");
                }

                List<Dish> dishes = new ArrayList<>();

                for (int i = 0; i < rows.length(); i++) {

                    JSONObject item = rows.optJSONObject(i);

                    if (item == null) {
                        continue;
                    }

                    int id = item.optInt("id", 0);

                    String name =
                            item.optString("name", "").trim();

                    String description =
                            item.optString("description", "");

                    String category =
                            item.optString(
                                    "category_name",
                                    "Menu"
                            );

                    String imageUrl =
                            item.optString("image_url", "");

                    double price =
                            item.optDouble("price", 0.0);

                    boolean available =
                            item.optBoolean("available", true);

                    if (id <= 0
                            || name.isEmpty()
                            || price < 0
                            || !available) {
                        continue;
                    }

                    Dish dish = new Dish(
                            id,
                            name,
                            description,
                            category,
                            imageUrl,
                            price,
                            available
                    );

                    dishes.add(dish);
                }

                final String finalCurrency = currency;

                MAIN.post(() ->
                        callback.onSuccess(
                                dishes,
                                finalCurrency
                        )
                );

            } catch (Exception e) {

                String message = e.getMessage();

                if (message == null
                        || message.trim().isEmpty()) {
                    message =
                            "Unable to load menu. Check your internet connection.";
                }

                final String error = message;

                MAIN.post(() ->
                        callback.onError(error)
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
}
