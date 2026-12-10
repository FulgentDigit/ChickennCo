package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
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

public class OrderHistoryActivity extends Activity {

    LinearLayout list;
    ProgressBar progress;
    Button refreshButton;

    final int BURGUNDY = 0xff650d24;
    final int GOLD = 0xffdeae5b;
    final int BG = 0xfff8f4ef;
    final int DARK = 0xff30252a;
    final int MUTED = 0xff80747a;
    final int GREEN = 0xff237a45;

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

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(20), dp(24), dp(20), dp(24));

        scroll.addView(list);
        setContentView(scroll);

        buildHeader();
        load();
    }

    void buildHeader() {

        TextView brand = new TextView(this);
        brand.setText("CHICKEN & CO.");
        brand.setTextSize(13);
        brand.setTextColor(GOLD);
        brand.setTypeface(null, Typeface.BOLD);
        brand.setLetterSpacing(0.15f);
        list.addView(brand);

        TextView title = new TextView(this);
        title.setText("My Orders");
        title.setTextSize(29);
        title.setTextColor(BURGUNDY);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(10), 0, dp(6));
        list.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("View your previous orders and track their status.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(MUTED);
        subtitle.setPadding(0, 0, 0, dp(20));
        list.addView(subtitle);

        LinearLayout headerCard = new LinearLayout(this);
        headerCard.setOrientation(LinearLayout.HORIZONTAL);
        headerCard.setGravity(Gravity.CENTER_VERTICAL);
        headerCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        headerCard.setBackground(round(BURGUNDY, 16));

        TextView icon = new TextView(this);
        icon.setText("🛍");
        icon.setTextSize(28);
        headerCard.addView(icon);

        LinearLayout headerText = new LinearLayout(this);
        headerText.setOrientation(LinearLayout.VERTICAL);

        TextView heading = new TextView(this);
        heading.setText("Your food journey");
        heading.setTextSize(16);
        heading.setTextColor(Color.WHITE);
        heading.setTypeface(null, Typeface.BOLD);
        headerText.addView(heading);

        TextView description = new TextView(this);
        description.setText("All your orders in one place");
        description.setTextSize(12);
        description.setTextColor(0xffeadde0);
        description.setPadding(0, dp(4), 0, 0);
        headerText.addView(description);

        LinearLayout.LayoutParams textParams =
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1);

        textParams.setMargins(dp(12), 0, 0, 0);
        headerCard.addView(headerText, textParams);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(22));
        list.addView(headerCard, cardParams);

        TextView section = new TextView(this);
        section.setText("ORDER HISTORY");
        section.setTextSize(12);
        section.setTextColor(BURGUNDY);
        section.setTypeface(null, Typeface.BOLD);
        section.setLetterSpacing(0.1f);
        section.setPadding(0, 0, 0, dp(12));
        list.addView(section);

        progress = new ProgressBar(this);
        progress.setIndeterminate(true);
        progress.setIndeterminateTintList(
                android.content.res.ColorStateList.valueOf(BURGUNDY)
        );

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(dp(40), dp(40));

        progressParams.gravity = Gravity.CENTER;
        list.addView(progress, progressParams);
    }

    void load() {

        if (ApiClient.token(this).isEmpty()) {

            showLoginRequired();
            return;
        }

        new Thread(() -> {
            try {

                JSONObject response = ApiClient.request(
                        this,
                        "order_history.php",
                        "GET",
                        null,
                        true
                );

                JSONArray orders = response.optJSONArray("data");

                runOnUiThread(() -> {

                    progress.setVisibility(View.GONE);

                    if (orders == null || orders.length() == 0) {
                        showEmpty();
                        return;
                    }

                    for (int i = 0; i < orders.length(); i++) {

                        JSONObject order = orders.optJSONObject(i);

                        if (order == null) continue;

                        int id = order.optInt("id",
                                order.optInt("order_id", 0));

                        String status = order.optString("status", "pending");

                        double total = order.optDouble("total_amount",
                                order.optDouble("total", 0));

                        String date = order.optString("created_at",
                                order.optString("order_date", "—"));

                        addOrderCard(id, status, total, date);
                    }

                    addRefreshButton();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);

                    showError(e.getMessage() == null
                            ? "Unable to load order history."
                            : e.getMessage());

                    addRefreshButton();
                });
            }
        }).start();
    }

    void addOrderCard(int id, String status,
                      double total, String date) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(round(Color.WHITE, 16));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(14));
        list.addView(card, cardParams);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView orderNumber = new TextView(this);
        orderNumber.setText("ORDER #" + id);
        orderNumber.setTextSize(15);
        orderNumber.setTextColor(BURGUNDY);
        orderNumber.setTypeface(null, Typeface.BOLD);

        top.addView(orderNumber, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView statusBadge = new TextView(this);
        statusBadge.setText(formatStatus(status));
        statusBadge.setTextSize(11);
        statusBadge.setTypeface(null, Typeface.BOLD);
        statusBadge.setTextColor(statusColor(status));
        statusBadge.setPadding(dp(10), dp(6), dp(10), dp(6));
        statusBadge.setBackground(round(statusBackground(status), 20));

        top.addView(statusBadge);

        card.addView(top);

        TextView dateText = new TextView(this);
        dateText.setText(date);
        dateText.setTextSize(12);
        dateText.setTextColor(MUTED);
        dateText.setPadding(0, dp(10), 0, dp(14));
        card.addView(dateText);

        View divider = new View(this);
        divider.setBackgroundColor(0xffeee5df);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        card.addView(divider, dividerParams);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(0, dp(14), 0, 0);

        LinearLayout totalBox = new LinearLayout(this);
        totalBox.setOrientation(LinearLayout.VERTICAL);

        TextView totalLabel = new TextView(this);
        totalLabel.setText("TOTAL AMOUNT");
        totalLabel.setTextSize(10);
        totalLabel.setTextColor(MUTED);
        totalLabel.setTypeface(null, Typeface.BOLD);
        totalBox.addView(totalLabel);

        TextView totalText = new TextView(this);
        totalText.setText(money(total));
        totalText.setTextSize(18);
        totalText.setTextColor(BURGUNDY);
        totalText.setTypeface(null, Typeface.BOLD);
        totalText.setPadding(0, dp(4), 0, 0);
        totalBox.addView(totalText);

        bottom.addView(totalBox, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Button details = new Button(this);
        details.setText("VIEW DETAILS");
        details.setTextSize(11);
        details.setTextColor(Color.WHITE);
        details.setTypeface(null, Typeface.BOLD);
        details.setAllCaps(false);
        details.setBackground(round(BURGUNDY, 12));

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(dp(120), dp(42));

        bottom.addView(details, detailsParams);

        card.addView(bottom);

        View.OnClickListener openDetails = v -> {

            if (id <= 0) {
                Toast.makeText(this,
                        "Invalid order ID",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(
                    this,
                    OrderDetailsActivity.class
            );

            intent.putExtra("order_id", id);
            startActivity(intent);
        };

        details.setOnClickListener(openDetails);
        card.setOnClickListener(openDetails);
    }

    void showLoginRequired() {

        progress.setVisibility(View.GONE);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(20), dp(24), dp(20), dp(24));
        card.setBackground(round(Color.WHITE, 18));

        TextView icon = new TextView(this);
        icon.setText("👤");
        icon.setTextSize(38);
        icon.setGravity(Gravity.CENTER);
        card.addView(icon);

        TextView title = new TextView(this);
        title.setText("Sign in to view your orders");
        title.setTextSize(18);
        title.setTextColor(BURGUNDY);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(12), 0, dp(8));
        card.addView(title);

        TextView message = new TextView(this);
        message.setText(
                "Order history is available for registered customers. " +
                "You can still place orders as a guest."
        );
        message.setTextSize(14);
        message.setTextColor(MUTED);
        message.setGravity(Gravity.CENTER);
        card.addView(message);

        Button login = new Button(this);
        login.setText("SIGN IN");
        login.setTextColor(Color.WHITE);
        login.setTypeface(null, Typeface.BOLD);
        login.setAllCaps(false);
        login.setBackground(round(BURGUNDY, 12));

        LinearLayout.LayoutParams loginParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(50)
                );

        loginParams.setMargins(0, dp(20), 0, dp(10));
        card.addView(login, loginParams);

        login.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class))
        );

        Button register = new Button(this);
        register.setText("CREATE ACCOUNT");
        register.setTextColor(BURGUNDY);
        register.setTypeface(null, Typeface.BOLD);
        register.setAllCaps(false);
        register.setBackground(round(BG, 12, GOLD, dp(2)));

        card.addView(register, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
        ));

        register.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );

        list.addView(card);
    }

    void showEmpty() {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(20), dp(24), dp(20), dp(24));
        card.setBackground(round(Color.WHITE, 16));

        TextView icon = new TextView(this);
        icon.setText("🛍");
        icon.setTextSize(36);
        icon.setGravity(Gravity.CENTER);
        card.addView(icon);

        TextView title = new TextView(this);
        title.setText("No orders yet");
        title.setTextSize(18);
        title.setTextColor(BURGUNDY);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(12), 0, dp(8));
        card.addView(title);

        TextView message = new TextView(this);
        message.setText("Your orders will appear here once you place one.");
        message.setTextSize(14);
        message.setTextColor(MUTED);
        message.setGravity(Gravity.CENTER);
        card.addView(message);

        list.addView(card);

        addRefreshButton();
    }

    void showError(String message) {

        TextView error = new TextView(this);
        error.setText(message);
        error.setTextSize(14);
        error.setTextColor(BURGUNDY);
        error.setGravity(Gravity.CENTER);
        error.setPadding(dp(18), dp(20), dp(18), dp(20));
        error.setBackground(round(Color.WHITE, 16));

        list.addView(error);
    }

    void addRefreshButton() {

        if (refreshButton != null) return;

        refreshButton = new Button(this);
        refreshButton.setText("REFRESH ORDERS");
        refreshButton.setTextColor(Color.WHITE);
        refreshButton.setTextSize(14);
        refreshButton.setTypeface(null, Typeface.BOLD);
        refreshButton.setAllCaps(false);
        refreshButton.setBackground(round(BURGUNDY, 14));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(52)
                );

        params.setMargins(0, dp(16), 0, dp(10));
        list.addView(refreshButton, params);

        refreshButton.setOnClickListener(v -> {

            list.removeAllViews();
            refreshButton = null;

            buildHeader();
            load();
        });
    }

    int statusColor(String status) {

        String s = status.toLowerCase(Locale.US);

        if (s.contains("completed") || s.contains("delivered")) {
            return GREEN;
        }

        if (s.contains("cancel")) {
            return 0xffb3261e;
        }

        if (s.contains("ready")) {
            return 0xff9a6500;
        }

        return BURGUNDY;
    }

    int statusBackground(String status) {

        String s = status.toLowerCase(Locale.US);

        if (s.contains("completed") || s.contains("delivered")) {
            return 0xffe5f4e9;
        }

        if (s.contains("cancel")) {
            return 0xffffe8e6;
        }

        if (s.contains("ready")) {
            return 0xfffff1d6;
        }

        return 0xfff3e7e9;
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
