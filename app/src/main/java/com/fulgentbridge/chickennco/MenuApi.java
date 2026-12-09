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

        if (callback == null) return;

        EXECUTOR.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(MENU_URL);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(25000);
                connection.setUseCaches(false);
                connection.setInstanceFollowRedirects(true);

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                connection.setRequestProperty(
                        "Cache-Control",
                        "no-cache"
                );

                int status = connection.getResponseCode();

                InputStream stream =
                        (status >= 200 && status < 300)
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                if (stream == null) {
                    throw new Exception(
                            "The menu server returned an empty response."
                    );
                }

                StringBuilder response = new StringBuilder();

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                stream,
                                StandardCharsets.UTF_8
                        ))) {

                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }

                if (status < 200 || status >= 300) {
                    throw new Exception(
                            "Menu server error. HTTP " + status
                                    + ": " + response
                    );
                }

                String responseText = response.toString().trim();

                if (responseText.isEmpty()) {
                    throw new Exception(
                            "The menu server returned no menu data."
                    );
                }

                JSONObject root = new JSONObject(responseText);

                if (!root.optBoolean("success", false)) {
                    throw new Exception(
                            root.optString(
                                    "message",
                                    "The server could not load the menu."
                            )
                    );
                }

                JSONObject payload = root.optJSONObject("data");

                JSONArray rows;

                if (payload != null) {
                    rows = payload.optJSONArray("data");

                    if (rows == null) {
                        rows = payload.optJSONArray("items");
                    }
                } else {
                    rows = root.optJSONArray("data");

                    if (rows == null) {
                        rows = root.optJSONArray("items");
                    }
                }

                if (rows == null) {
                    throw new Exception(
                            "Invalid menu response: meal list is missing."
                    );
                }

                String currency = root.optString(
                        "currency",
                        "NGN"
                );

                if (payload != null) {
                    currency = payload.optString(
                            "currency",
                            currency
                    );
                }

                List<Dish> dishes = new ArrayList<>();

                for (int i = 0; i < rows.length(); i++) {

                    JSONObject item = rows.optJSONObject(i);

                    if (item == null) continue;

                    int id = item.optInt(
                            "id",
                            item.optInt("product_id", 0)
                    );

                    String name = item.optString(
                            "name",
                            item.optString("product_name", "")
                    ).trim();

                    String description = item.optString(
                            "description",
                            ""
                    );

                    String category = item.optString(
                            "category_name",
                            item.optString("category", "Menu")
                    );

                    String imageUrl = item.optString(
                            "image_url",
                            item.optString("image_path", "")
                    ).trim();

                    double price = item.optDouble(
                            "price",
                            item.optDouble("base_price", 0.0)
                    );

                    boolean available = item.optBoolean(
                            "available",
                            item.optBoolean("is_available", true)
                    );

                    if (id <= 0 || name.isEmpty() || price < 0) {
                        continue;
                    }

                    if (!available) continue;

                    if (!imageUrl.isEmpty()
                            && !imageUrl.startsWith("http://")
                            && !imageUrl.startsWith("https://")) {

                        imageUrl = "https://uhd.com.ng/chickennco/"
                                + imageUrl.replaceFirst("^/+", "");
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

                if (dishes.isEmpty()) {
                    throw new Exception(
                            "The server responded successfully but returned "
                                    + rows.length()
                                    + " menu records, with no valid available "
                                    + "meals. Check the PHP menu API and database."
                    );
                }

                final List<Dish> result = dishes;
                final String finalCurrency = currency;

                MAIN.post(() ->
                        callback.onSuccess(
                                result,
                                finalCurrency
                        )
                );

            } catch (Exception e) {

                String message = e.getMessage();

                if (message == null || message.trim().isEmpty()) {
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
