package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends Activity {

    private static final int BG = 0xfff8f4ef;
    private static final int BURGUNDY = 0xff650d24;
    private static final int DARK = 0xff25020a;
    private static final int GOLD = 0xffdeae5b;
    private static final int TEXT = 0xff30252a;
    private static final int MUTED = 0xff80747a;
    private static final int WHITE = Color.WHITE;

    private EditText address;
    private EditText note;
    private TextView totalView;
    private Button placeOrderButton;
    private ProgressBar progressBar;

    private JSONArray orderItems;
    private double subtotal;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        buildScreen();
    }

    private void buildScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(24));

        scroll.addView(root);
        setContentView(scroll);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextSize(38);
        back.setTextColor(BURGUNDY);
        back.setGravity(Gravity.CENTER);
        back.setPadding(dp(8), 0, dp(12), 0);
        header.addView(back);

        back.setOnClickListener(v -> finish());

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText("Checkout");
        title.setTextSize(26);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(BURGUNDY);

        TextView subtitle = new TextView(this);
        subtitle.setText("Complete your order");
        subtitle.setTextSize(13);
        subtitle.setTextColor(MUTED);

        heading.addView(title);
        heading.addView(subtitle);

        header.addView(heading);
        root.addView(header);

        addSpace(root, 22);

        // Order summary card
        LinearLayout summaryCard = card(root);

        TextView summaryTitle = sectionTitle("YOUR ORDER");
        summaryCard.addView(summaryTitle);

        List<Dish> items = CartManager.getInstance().getUniqueItems();

        orderItems = new JSONArray();
        subtotal = 0;

        if (items == null || items.isEmpty()) {

            TextView empty = text("Your basket is empty.", 15, MUTED);
            summaryCard.addView(empty);

            Button menuButton = new Button(this);
            menuButton.setText("BROWSE MENU");
            summaryCard.addView(menuButton);

            menuButton.setOnClickListener(v -> {
                startActivity(new Intent(this, MenuActivity.class));
                finish();
            });

            return;
        }

        for (Dish dish : items) {

            int quantity = CartManager.getInstance()
                    .getQuantity(dish);

            if (quantity <= 0) {
                quantity = 1;
            }

            double itemTotal = dish.getPrice() * quantity;
            subtotal += itemTotal;

            addOrderRow(
                    summaryCard,
                    dish.getName(),
                    quantity,
                    dish.getPrice(),
                    itemTotal
            );

            try {
                JSONObject item = new JSONObject();
                item.put("product_id", dish.getId());
                item.put("quantity", quantity);
                orderItems.put(item);

            } catch (Exception ignored) {
            }
        }

        addDivider(summaryCard);

        LinearLayout subtotalRow = horizontalRow();

        TextView subtotalLabel = text("Subtotal", 16, TEXT);
        subtotalLabel.setTypeface(null, Typeface.BOLD);

        totalView = text(
                formatMoney(subtotal),
                19,
                BURGUNDY
        );
        totalView.setTypeface(null, Typeface.BOLD);

        subtotalRow.addView(subtotalLabel,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                ));

        subtotalRow.addView(totalView);

        summaryCard.addView(subtotalRow);

        addSpace(root, 20);

        // Delivery information
        LinearLayout deliveryCard = card(root);

        deliveryCard.addView(
                sectionTitle("DELIVERY INFORMATION")
        );

        addSpace(deliveryCard, 8);

        TextView addressLabel = text(
                "Delivery address",
                14,
                TEXT
        );
        addressLabel.setTypeface(null, Typeface.BOLD);

        deliveryCard.addView(addressLabel);

        address = new EditText(this);
        address.setHint("Enter your full delivery address");
        address.setTextSize(15);
        address.setTextColor(TEXT);
        address.setHintTextColor(MUTED);
        address.setGravity(Gravity.TOP | Gravity.START);
        address.setMinLines(3);
        address.setMaxLines(5);
        address.setPadding(dp(14), dp(12), dp(14), dp(12));
        address.setBackground(rounded(WHITE, 12, 0xffe5d9d3));

        LinearLayout.LayoutParams addressParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        addressParams.topMargin = dp(8);
        deliveryCard.addView(address, addressParams);

        addSpace(deliveryCard, 18);

        TextView noteLabel = text(
                "Customer note (optional)",
                14,
                TEXT
        );
        noteLabel.setTypeface(null, Typeface.BOLD);

        deliveryCard.addView(noteLabel);

        note = new EditText(this);
        note.setHint("Special instructions for your order");
        note.setTextSize(15);
        note.setTextColor(TEXT);
        note.setHintTextColor(MUTED);
        note.setGravity(Gravity.TOP | Gravity.START);
        note.setMinLines(2);
        note.setMaxLines(4);
        note.setPadding(dp(14), dp(12), dp(14), dp(12));
        note.setBackground(rounded(WHITE, 12, 0xffe5d9d3));

        LinearLayout.LayoutParams noteParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        noteParams.topMargin = dp(8);
        deliveryCard.addView(note, noteParams);

        addSpace(root, 20);

        // Payment card
        LinearLayout paymentCard = card(root);

        paymentCard.addView(sectionTitle("PAYMENT METHOD"));

        addSpace(paymentCard, 12);

        LinearLayout paymentRow = horizontalRow();
        paymentRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView paymentIcon = text("₦", 25, GOLD);
        paymentIcon.setTypeface(null, Typeface.BOLD);

        LinearLayout paymentInfo = new LinearLayout(this);
        paymentInfo.setOrientation(LinearLayout.VERTICAL);
        paymentInfo.setPadding(dp(12), 0, 0, 0);

        TextView paymentName = text(
                "Cash on Delivery",
                16,
                TEXT
        );
        paymentName.setTypeface(null, Typeface.BOLD);

        TextView paymentDesc = text(
                "Pay when your order arrives",
                12,
                MUTED
        );

        paymentInfo.addView(paymentName);
        paymentInfo.addView(paymentDesc);

        paymentRow.addView(paymentIcon);

        paymentRow.addView(paymentInfo,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                ));

        TextView selected = text("✓", 22, BURGUNDY);
        selected.setTypeface(null, Typeface.BOLD);
        paymentRow.addView(selected);

        paymentCard.addView(paymentRow);

        addSpace(root, 24);

        // Place order button
        placeOrderButton = new Button(this);
        placeOrderButton.setText("PLACE ORDER");
        placeOrderButton.setTextColor(WHITE);
        placeOrderButton.setTextSize(16);
        placeOrderButton.setTypeface(null, Typeface.BOLD);
        placeOrderButton.setAllCaps(false);
        placeOrderButton.setBackground(
                rounded(BURGUNDY, 14, BURGUNDY)
        );

        placeOrderButton.setPadding(
                dp(16), dp(15), dp(16), dp(15)
        );

        root.addView(placeOrderButton,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(58)
                ));

        placeOrderButton.setOnClickListener(
                v -> placeOrder()
        );

        addSpace(root, 12);

        TextView footer = text(
                "Thank you for choosing Chicken & Co.",
                12,
                MUTED
        );

        footer.setGravity(Gravity.CENTER);
        root.addView(footer);
    }

    private void placeOrder() {

        if (ApiClient.token(this).isEmpty()) {

            Toast.makeText(
                    this,
                    "Please sign in first",
                    Toast.LENGTH_LONG
            ).show();

            startActivity(
                    new Intent(this, LoginActivity.class)
            );

            return;
        }

        if (orderItems == null || orderItems.length() == 0) {

            Toast.makeText(
                    this,
                    "Your basket is empty",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        for (int i = 0; i < orderItems.length(); i++) {

            JSONObject item = orderItems.optJSONObject(i);

            if (item == null ||
                    item.optInt("product_id") <= 0) {

                Toast.makeText(
                        this,
                        "A menu item is missing its database product ID.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }
        }

        String deliveryAddress =
                address.getText().toString().trim();

        if (deliveryAddress.isEmpty()) {

            address.setError("Delivery address required");
            address.requestFocus();
            return;
        }

        setLoading(true);

        try {

            JSONObject body = new JSONObject();

            body.put("items", orderItems);
            body.put("delivery_address", deliveryAddress);
            body.put(
                    "customer_note",
                    note.getText().toString().trim()
            );
            body.put("delivery_fee", 0);
            body.put("payment_method", "cash");

            new Thread(() -> {

                try {

                    JSONObject response = ApiClient.request(
                            this,
                            "order_create.php",
                            "POST",
                            body,
                            true
                    );

                    int orderId = response.optInt("order_id");

                    CartManager.getInstance().clear();

                    runOnUiThread(() -> {

                        setLoading(false);

                        new AlertDialog.Builder(this)
                                .setTitle("Order Placed!")
                                .setMessage(
                                        "Your order has been placed successfully.\n\n"
                                                + "Order ID: "
                                                + orderId
                                                + "\n\n"
                                                + "Thank you for choosing Chicken & Co."
                                )
                                .setCancelable(false)
                                .setPositiveButton(
                                        "CONTINUE",
                                        (dialog, which) -> finish()
                                )
                                .show();
                    });

                } catch (Exception e) {

                    runOnUiThread(() -> {

                        setLoading(false);

                        Toast.makeText(
                                this,
                                e.getMessage() == null
                                        ? "Unable to place order"
                                        : e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }

            }).start();

        } catch (Exception e) {

            setLoading(false);

            Toast.makeText(
                    this,
                    e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void setLoading(boolean loading) {

        placeOrderButton.setEnabled(!loading);

        placeOrderButton.setText(
                loading ? "PLACING ORDER..." : "PLACE ORDER"
        );

        placeOrderButton.setAlpha(
                loading ? 0.65f : 1f
        );
    }

    private void addOrderRow(
            LinearLayout parent,
            String name,
            int quantity,
            double price,
            double itemTotal
    ) {

        LinearLayout row = horizontalRow();
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        TextView itemName = text(name, 15, TEXT);
        itemName.setTypeface(null, Typeface.BOLD);

        TextView itemDetails = text(
                quantity + " × " + formatMoney(price),
                12,
                MUTED
        );

        details.addView(itemName);
        details.addView(itemDetails);

        TextView amount = text(
                formatMoney(itemTotal),
                15,
                BURGUNDY
        );

        amount.setTypeface(null, Typeface.BOLD);

        row.addView(details,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                ));

        row.addView(amount);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dp(12);

        parent.addView(row, params);
    }

    private LinearLayout card(LinearLayout parent) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(18), dp(16), dp(18));
        card.setBackground(
                rounded(WHITE, 16, 0xffeee4de)
        );

        parent.addView(card,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                ));

        return card;
    }

    private TextView sectionTitle(String value) {

        TextView title = text(value, 13, BURGUNDY);
        title.setTypeface(null, Typeface.BOLD);
        return title;
    }

    private TextView text(
            String value,
            int size,
            int color
    ) {

        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private LinearLayout horizontalRow() {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    private void addDivider(LinearLayout parent) {

        View divider = new View(this);
        divider.setBackgroundColor(0xffeee4de);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        params.topMargin = dp(16);
        params.bottomMargin = dp(16);

        parent.addView(divider, params);
    }

    private void addSpace(
            LinearLayout parent,
            int height
    ) {

        View space = new View(this);

        parent.addView(space,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(height)
                ));
    }

    private GradientDrawable rounded(
            int color,
            int radius,
            int strokeColor
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        if (strokeColor != color) {
            drawable.setStroke(dp(1), strokeColor);
        }

        return drawable;
    }

    private String formatMoney(double amount) {

        return String.format(
                Locale.US,
                "₦%,.2f",
                amount
        );
    }

    private int dp(float value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density + 0.5f
        );
    }
}
