package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.Locale;

public class OrderDetailsActivity extends Activity {

    LinearLayout root;
    ProgressBar progress;

    final int BURGUNDY = 0xff650d24;
    final int GOLD = 0xffdeae5b;
    final int BG = 0xfff8f4ef;
    final int DARK = 0xff30252a;
    final int MUTED = 0xff80747a;
    final int GREEN = 0xff237a45;

    JSONObject orderData;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));

        scroll.addView(root);
        setContentView(scroll);

        buildHeader();

        int id = getIntent().getIntExtra("order_id", 0);

        if (id <= 0) {
            showError("Invalid order ID.");
            return;
        }

        loadOrder(id);
    }

    void buildHeader() {

        TextView brand = new TextView(this);
        brand.setText("CHICKEN & CO.");
        brand.setTextSize(13);
        brand.setTextColor(GOLD);
        brand.setTypeface(null, Typeface.BOLD);
        brand.setLetterSpacing(0.15f);
        root.addView(brand);

        TextView title = new TextView(this);
        title.setText("Order Details");
        title.setTextSize(28);
        title.setTextColor(BURGUNDY);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(10), 0, dp(6));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Review your order and its current status.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(MUTED);
        subtitle.setPadding(0, 0, 0, dp(20));
        root.addView(subtitle);

        progress = new ProgressBar(this);
        progress.setIndeterminate(true);
        progress.setIndeterminateTintList(
                android.content.res.ColorStateList.valueOf(BURGUNDY)
        );

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(dp(42), dp(42));

        p.gravity = Gravity.CENTER;
        root.addView(progress, p);
    }

    void loadOrder(int id) {

        new Thread(() -> {
            try {

                JSONObject response = ApiClient.request(
                        this,
                        "order_details.php?order_id=" + id,
                        "GET",
                        null,
                        true
                );

                JSONObject data = response.optJSONObject("data");

                if (data == null) {
                    data = response;
                }

                orderData = data;

                JSONObject finalData = data;

                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);
                    root.removeAllViews();
                    buildHeaderWithoutProgress();
                    displayOrder(finalData);
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);
                    showError(e.getMessage() == null
                            ? "Unable to load order details."
                            : e.getMessage());
                });
            }
        }).start();
    }

    void buildHeaderWithoutProgress() {

        TextView brand = new TextView(this);
        brand.setText("CHICKEN & CO.");
        brand.setTextSize(13);
        brand.setTextColor(GOLD);
        brand.setTypeface(null, Typeface.BOLD);
        root.addView(brand);

        TextView title = new TextView(this);
        title.setText("Order Details");
        title.setTextSize(28);
        title.setTextColor(BURGUNDY);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(10), 0, dp(6));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Review your order and its current status.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(MUTED);
        subtitle.setPadding(0, 0, 0, dp(20));
        root.addView(subtitle);
    }

    void displayOrder(JSONObject order) {

        int orderId = order.optInt("id",
                order.optInt("order_id", 0));

        String status = order.optString("status", "pending");
        String date = order.optString("created_at",
                order.optString("order_date", "—"));

        double total = order.optDouble("total",
                order.optDouble("total_amount",
                        order.optDouble("grand_total", 0)));

        String customerName = order.optString("customer_name", "Customer");
        String phone = order.optString("phone",
                order.optString("customer_phone", "—"));

        JSONArray items = order.optJSONArray("items");

        if (items == null) {
            items = order.optJSONArray("order_items");
        }

        LinearLayout statusCard = new LinearLayout(this);
        statusCard.setOrientation(LinearLayout.VERTICAL);
        statusCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        statusCard.setBackground(round(BURGUNDY, 18));

        TextView orderLabel = new TextView(this);
        orderLabel.setText("ORDER #" + orderId);
        orderLabel.setTextSize(12);
        orderLabel.setTextColor(GOLD);
        orderLabel.setTypeface(null, Typeface.BOLD);
        statusCard.addView(orderLabel);

        TextView statusText = new TextView(this);
        statusText.setText(formatStatus(status));
        statusText.setTextSize(23);
        statusText.setTextColor(Color.WHITE);
        statusText.setTypeface(null, Typeface.BOLD);
        statusText.setPadding(0, dp(8), 0, dp(6));
        statusCard.addView(statusText);

        TextView dateText = new TextView(this);
        dateText.setText(date);
        dateText.setTextSize(13);
        dateText.setTextColor(0xffeadde0);
        statusCard.addView(dateText);

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        statusParams.setMargins(0, 0, 0, dp(18));
        root.addView(statusCard, statusParams);

        addSectionTitle("CUSTOMER INFORMATION");

        LinearLayout customerCard = card();

        addInfoRow(customerCard, "Customer", customerName);
        addInfoRow(customerCard, "Phone", phone);

        String address = order.optString("delivery_address",
                order.optString("address", "—"));

        addInfoRow(customerCard, "Delivery Address", address);

        root.addView(customerCard);

        addSectionTitle("ORDER ITEMS");

        LinearLayout itemsCard = card();

        if (items == null || items.length() == 0) {

            TextView empty = new TextView(this);
            empty.setText("No order items were returned.");
            empty.setTextSize(14);
            empty.setTextColor(MUTED);
            itemsCard.addView(empty);

        } else {

            for (int i = 0; i < items.length(); i++) {

                JSONObject item = items.optJSONObject(i);

                if (item == null) continue;

                String name = item.optString("name",
                        item.optString("product_name",
                                item.optString("dish_name", "Food item")));

                int quantity = item.optInt("quantity",
                        item.optInt("qty", 1));

                double price = item.optDouble("price",
                        item.optDouble("unit_price", 0));

                double subtotal = item.optDouble("subtotal",
                        item.optDouble("total",
                                price * quantity));

                addItemRow(itemsCard, name, quantity, subtotal);

                if (i < items.length() - 1) {
                    View divider = new View(this);
                    divider.setBackgroundColor(0xffeee5df);

                    LinearLayout.LayoutParams dividerParams =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    dp(1)
                            );

                    dividerParams.setMargins(0, dp(12), 0, dp(12));
                    itemsCard.addView(divider, dividerParams);
                }
            }
        }

        root.addView(itemsCard);

        addSectionTitle("PAYMENT SUMMARY");

        LinearLayout paymentCard = card();

        double subtotal = order.optDouble("subtotal", total);
        double deliveryFee = order.optDouble("delivery_fee", 0);
        double tax = order.optDouble("tax", 0);

        addInfoRow(paymentCard, "Subtotal", money(subtotal));

        if (deliveryFee > 0) {
            addInfoRow(paymentCard, "Delivery Fee", money(deliveryFee));
        }

        if (tax > 0) {
            addInfoRow(paymentCard, "Tax", money(tax));
        }

        View divider = new View(this);
        divider.setBackgroundColor(0xffeee5df);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        dividerParams.setMargins(0, dp(12), 0, dp(12));
        paymentCard.addView(divider, dividerParams);

        addTotalRow(paymentCard, "TOTAL", money(total));

        root.addView(paymentCard);

        String paymentMethod = order.optString("payment_method", "—");
        String paymentStatus = order.optString("payment_status", "—");

        addSectionTitle("PAYMENT INFORMATION");

        LinearLayout paymentInfoCard = card();

        addInfoRow(paymentInfoCard, "Payment Method", paymentMethod);
        addInfoRow(paymentInfoCard, "Payment Status",
                formatStatus(paymentStatus));

        root.addView(paymentInfoCard);

        Button refresh = new Button(this);
        refresh.setText("REFRESH ORDER");
        refresh.setTextColor(Color.WHITE);
        refresh.setTextSize(14);
        refresh.setTypeface(null, Typeface.BOLD);
        refresh.setAllCaps(false);
        refresh.setBackground(round(BURGUNDY, 14));

        LinearLayout.LayoutParams refreshParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(52)
                );

        refreshParams.setMargins(0, dp(22), 0, dp(10));
        root.addView(refresh, refreshParams);

        refresh.setOnClickListener(v -> {
            root.removeAllViews();
            buildHeader();
            loadOrder(orderId);
        });

        Button close = new Button(this);
        close.setText("BACK");
        close.setTextColor(BURGUNDY);
        close.setTextSize(14);
        close.setTypeface(null, Typeface.BOLD);
        close.setAllCaps(false);
        close.setBackground(round(BG, 14, GOLD, dp(2)));

        LinearLayout.LayoutParams closeParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(52)
                );

        root.addView(close, closeParams);

        close.setOnClickListener(v -> finish());
    }

    LinearLayout card() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(16), dp(16), dp(16));
        layout.setBackground(round(Color.WHITE, 16));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(10));

        layout.setLayoutParams(params);

        return layout;
    }

    void addSectionTitle(String text) {

        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(12);
        title.setTextColor(BURGUNDY);
        title.setTypeface(null, Typeface.BOLD);
        title.setLetterSpacing(0.1f);
        title.setPadding(0, dp(8), 0, dp(12));

        root.addView(title);
    }

    void addInfoRow(LinearLayout parent, String label, String value) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView left = new TextView(this);
        left.setText(label);
        left.setTextSize(13);
        left.setTextColor(MUTED);

        TextView right = new TextView(this);
        right.setText(value == null || value.isEmpty() ? "—" : value);
        right.setTextSize(13);
        right.setTextColor(DARK);
        right.setTypeface(null, Typeface.BOLD);
        right.setGravity(Gravity.END);

        LinearLayout.LayoutParams leftParams =
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1);

        row.addView(left, leftParams);
        row.addView(right);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.setMargins(0, 0, 0, dp(12));

        parent.addView(row, rowParams);
    }

    void addItemRow(LinearLayout parent, String name,
                    int quantity, double subtotal) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText(name);
        title.setTextSize(14);
        title.setTextColor(DARK);
        title.setTypeface(null, Typeface.BOLD);

        info.addView(title);

        TextView qty = new TextView(this);
        qty.setText("Quantity: " + quantity);
        qty.setTextSize(12);
        qty.setTextColor(MUTED);
        qty.setPadding(0, dp(4), 0, 0);

        info.addView(qty);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1);

        row.addView(info, infoParams);

        TextView price = new TextView(this);
        price.setText(money(subtotal));
        price.setTextSize(14);
        price.setTextColor(BURGUNDY);
        price.setTypeface(null, Typeface.BOLD);

        row.addView(price);

        parent.addView(row);
    }

    void addTotalRow(LinearLayout parent, String label, String value) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView left = new TextView(this);
        left.setText(label);
        left.setTextSize(15);
        left.setTextColor(BURGUNDY);
        left.setTypeface(null, Typeface.BOLD);

        TextView right = new TextView(this);
        right.setText(value);
        right.setTextSize(19);
        right.setTextColor(BURGUNDY);
        right.setTypeface(null, Typeface.BOLD);

        row.addView(left, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        row.addView(right);

        parent.addView(row);
    }

    String formatStatus(String status) {

        if (status == null || status.isEmpty()) {
            return "Unknown";
        }

        status = status.replace("_", " ").trim();

        String[] words = status.split(" ");
        StringBuilder result = new StringBuilder();

        for (String word : words) {

            if (word.isEmpty()) continue;

            result.append(word.substring(0, 1).toUpperCase(Locale.US));

            if (word.length() > 1) {
                result.append(word.substring(1).toLowerCase(Locale.US));
            }

            result.append(" ");
        }

        return result.toString().trim();
    }

    String money(double amount) {

        NumberFormat format =
                NumberFormat.getNumberInstance(Locale.US);

        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);

        return "₦" + format.format(amount);
    }

    void showError(String message) {

        TextView error = new TextView(this);
        error.setText(message);
        error.setTextSize(15);
        error.setTextColor(BURGUNDY);
        error.setGravity(Gravity.CENTER);
        error.setPadding(dp(20), dp(24), dp(20), dp(24));
        error.setBackground(round(Color.WHITE, 16));

        root.addView(error);

        Button back = new Button(this);
        back.setText("GO BACK");
        back.setTextColor(Color.WHITE);
        back.setBackground(round(BURGUNDY, 12));

        root.addView(back);

        back.setOnClickListener(v -> finish());
    }

    GradientDrawable round(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    GradientDrawable round(int color, int radius,
                          int strokeColor, int strokeWidth) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        if (strokeWidth > 0) {
            drawable.setStroke(dp(strokeWidth), strokeColor);
        }

        return drawable;
    }

    int dp(float value) {

        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
