package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends Activity {

    private static final int BG = 0xfff8f4ef;
    private static final int BURGUNDY = 0xff650d24;
    private static final int GOLD = 0xffdeae5b;
    private static final int TEXT = 0xff30252a;
    private static final int MUTED = 0xff80747a;
    private static final int WHITE = Color.WHITE;

    private static final String WHATSAPP_NUMBER = "2347065214656";

    private EditText customerName, phone, email;
    private EditText address, area, note;

    private RadioGroup fulfilmentGroup;
    private LinearLayout deliveryFields;

    private TextView deliveryFeeView, totalView;
    private Button placeOrderButton;

    private JSONArray orderItems;
    private JSONArray whatsappItems;

    private double subtotal;

    private boolean isPickup = false;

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

        // HEADER
        LinearLayout header = horizontalRow();

        TextView back = text("‹", 38, BURGUNDY);
        back.setGravity(Gravity.CENTER);
        back.setPadding(dp(8), 0, dp(12), 0);
        header.addView(back);

        back.setOnClickListener(v -> finish());

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);

        TextView title = text("Checkout", 26, BURGUNDY);
        title.setTypeface(null, Typeface.BOLD);

        heading.addView(title);
        heading.addView(text("Complete your order", 13, MUTED));

        header.addView(heading);
        root.addView(header);

        addSpace(root, 22);

        // ORDER SUMMARY
        LinearLayout summaryCard = card(root);
        summaryCard.addView(sectionTitle("YOUR ORDER"));

        List<Dish> items = CartManager.getInstance().getUniqueItems();

        orderItems = new JSONArray();
        whatsappItems = new JSONArray();
        subtotal = 0;

        if (items == null || items.isEmpty()) {

            summaryCard.addView(text("Your basket is empty.", 15, MUTED));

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

            int quantity = CartManager.getInstance().getQuantity(dish);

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

                JSONObject whatsappItem = new JSONObject();

                whatsappItem.put("name", dish.getName());
                whatsappItem.put("quantity", quantity);
                whatsappItem.put("price", dish.getPrice());
                whatsappItem.put("line_total", itemTotal);

                whatsappItems.put(whatsappItem);

            } catch (Exception ignored) {
            }
        }

        addDivider(summaryCard);

        addSummaryRow(
                summaryCard,
                "Subtotal",
                formatMoney(subtotal)
        );

        LinearLayout feeRow = horizontalRow();

        TextView feeLabel = text("Delivery fee", 14, TEXT);
        deliveryFeeView = text("₦0.00", 14, BURGUNDY);

        feeRow.addView(
                feeLabel,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        feeRow.addView(deliveryFeeView);

        addTopMargin(summaryCard, feeRow, 10);

        addDivider(summaryCard);

        LinearLayout totalRow = horizontalRow();

        TextView totalLabel = text("Order total", 17, TEXT);
        totalLabel.setTypeface(null, Typeface.BOLD);

        totalView = text(formatMoney(subtotal), 20, BURGUNDY);
        totalView.setTypeface(null, Typeface.BOLD);

        totalRow.addView(
                totalLabel,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        totalRow.addView(totalView);
        summaryCard.addView(totalRow);

        addSpace(root, 20);

        // CUSTOMER INFORMATION
        LinearLayout customerCard = card(root);
        customerCard.addView(sectionTitle("CUSTOMER INFORMATION"));

        addSpace(customerCard, 12);

        customerName = addInput(
                customerCard,
                "Full name *",
                "Enter your full name",
                false
        );

        phone = addInput(
                customerCard,
                "Phone number *",
                "Enter your phone number",
                false
        );

        phone.setInputType(
                android.text.InputType.TYPE_CLASS_PHONE
        );

        email = addInput(
                customerCard,
                "Email address (optional)",
                "Enter your email address",
                false
        );

        email.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        addSpace(root, 20);

        // DELIVERY OR PICKUP
        LinearLayout fulfilmentCard = card(root);

        fulfilmentCard.addView(
                sectionTitle("DELIVERY OR PICKUP")
        );

        addSpace(fulfilmentCard, 8);

        TextView fulfilmentDescription = text(
                "How would you like to receive your order?",
                13,
                MUTED
        );

        fulfilmentCard.addView(fulfilmentDescription);

        fulfilmentGroup = new RadioGroup(this);
        fulfilmentGroup.setOrientation(RadioGroup.VERTICAL);
        fulfilmentGroup.setPadding(0, dp(8), 0, dp(4));

        RadioButton deliveryOption = new RadioButton(this);
        deliveryOption.setId(View.generateViewId());
        deliveryOption.setText("Delivery");
        deliveryOption.setTextSize(15);
        deliveryOption.setTextColor(TEXT);

        deliveryOption.setButtonTintList(
                android.content.res.ColorStateList.valueOf(BURGUNDY)
        );

        RadioButton pickupOption = new RadioButton(this);
        pickupOption.setId(View.generateViewId());
        pickupOption.setText("Pickup");
        pickupOption.setTextSize(15);
        pickupOption.setTextColor(TEXT);

        pickupOption.setButtonTintList(
                android.content.res.ColorStateList.valueOf(BURGUNDY)
        );

        fulfilmentGroup.addView(deliveryOption);
        fulfilmentGroup.addView(pickupOption);

        fulfilmentCard.addView(fulfilmentGroup);

        deliveryOption.setChecked(true);

        // DELIVERY FIELDS
        deliveryFields = new LinearLayout(this);
        deliveryFields.setOrientation(LinearLayout.VERTICAL);

        addSpace(deliveryFields, 12);

        TextView deliveryInfo = text(
                "Delivery fees are determined by distance. " +
                "The restaurant will confirm your delivery fee based on your location.",
                13,
                BURGUNDY
        );

        deliveryInfo.setPadding(
                dp(12),
                dp(12),
                dp(12),
                dp(12)
        );

        deliveryInfo.setBackground(
                rounded(0xfffff5e7, 10, 0xffead7b5)
        );

        deliveryFields.addView(deliveryInfo);

        address = addInput(
                deliveryFields,
                "Delivery address *",
                "House number, street and landmark",
                true
        );

        area = addInput(
                deliveryFields,
                "Delivery location / area *",
                "Enter your area or neighbourhood",
                false
        );

        fulfilmentCard.addView(deliveryFields);

        fulfilmentGroup.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    isPickup = checkedId == pickupOption.getId();

                    deliveryFields.setVisibility(
                            isPickup ? View.GONE : View.VISIBLE
                    );

                    deliveryFeeView.setText(
                            isPickup ? "₦0.00" : "To be confirmed"
                    );

                    totalView.setText(formatMoney(subtotal));
                }
        );

        addSpace(root, 20);

        // ADDITIONAL INSTRUCTIONS
        LinearLayout noteCard = card(root);

        noteCard.addView(
                sectionTitle("ADDITIONAL INSTRUCTIONS")
        );

        addSpace(noteCard, 10);

        note = new EditText(this);

        note.setHint(
                "Any special instructions for your order? (Optional)"
        );

        note.setTextSize(15);
        note.setTextColor(TEXT);
        note.setHintTextColor(MUTED);
        note.setGravity(Gravity.TOP | Gravity.START);
        note.setMinLines(3);
        note.setMaxLines(5);

        note.setPadding(
                dp(14),
                dp(12),
                dp(14),
                dp(12)
        );

        note.setBackground(
                rounded(WHITE, 12, 0xffe5d9d3)
        );

        noteCard.addView(note);

        addSpace(root, 20);

        // PAYMENT METHOD
        LinearLayout paymentCard = card(root);

        paymentCard.addView(
                sectionTitle("PAYMENT METHOD")
        );

        addSpace(paymentCard, 12);

        LinearLayout paymentRow = horizontalRow();
        paymentRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView paymentIcon = text("₦", 25, GOLD);
        paymentIcon.setTypeface(null, Typeface.BOLD);

        LinearLayout paymentInfo = new LinearLayout(this);
        paymentInfo.setOrientation(LinearLayout.VERTICAL);
        paymentInfo.setPadding(dp(12), 0, 0, 0);

        TextView paymentName = text("Cash on Delivery", 16, TEXT);
        paymentName.setTypeface(null, Typeface.BOLD);

        paymentInfo.addView(paymentName);

        paymentInfo.addView(
                text(
                        "Pay when your order arrives or is collected",
                        12,
                        MUTED
                )
        );

        paymentRow.addView(paymentIcon);

        paymentRow.addView(
                paymentInfo,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView selected = text("✓", 22, BURGUNDY);
        selected.setTypeface(null, Typeface.BOLD);

        paymentRow.addView(selected);

        paymentCard.addView(paymentRow);

        addSpace(root, 24);

        // PLACE ORDER BUTTON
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
                dp(16),
                dp(15),
                dp(16),
                dp(15)
        );

        root.addView(
                placeOrderButton,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(58)
                )
        );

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

        if (orderItems == null || orderItems.length() == 0) {
            showMessage("Your basket is empty.");
            return;
        }

        for (int i = 0; i < orderItems.length(); i++) {

            JSONObject item = orderItems.optJSONObject(i);

            if (item == null || item.optInt("product_id") <= 0) {
                showMessage(
                        "A menu item is missing its database product ID."
                );
                return;
            }
        }

        String name = customerName.getText().toString().trim();

        String customerPhone = phone.getText().toString().trim();

        String customerEmail = email.getText().toString().trim();

        if (name.isEmpty()) {
            customerName.setError("Please enter your full name");
            customerName.requestFocus();
            return;
        }

        if (customerPhone.isEmpty()) {
            phone.setError("Please enter your phone number");
            phone.requestFocus();
            return;
        }

        if (!customerEmail.isEmpty() &&
                !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(customerEmail)
                        .matches()) {

            email.setError("Enter a valid email address");
            email.requestFocus();
            return;
        }

        String deliveryAddress = "";
        String deliveryArea = "";

        String orderType = isPickup ? "pickup" : "delivery";

        if (!isPickup) {

            deliveryAddress =
                    address.getText().toString().trim();

            deliveryArea =
                    area.getText().toString().trim();

            if (deliveryAddress.isEmpty()) {
                address.setError(
                        "Please enter your delivery address"
                );
                address.requestFocus();
                return;
            }

            if (deliveryArea.isEmpty()) {
                area.setError(
                        "Please enter your delivery area"
                );
                area.requestFocus();
                return;
            }
        }

        try {

            JSONObject body = new JSONObject();

            body.put("items", orderItems);
            body.put("customer_name", name);
            body.put("customer_phone", customerPhone);
            body.put("customer_email", customerEmail);
            body.put("order_type", orderType);
            body.put("delivery_address", deliveryAddress);
            body.put("delivery_area", deliveryArea);

            body.put(
                    "customer_note",
                    note.getText().toString().trim()
            );

            body.put("delivery_fee", 0);
            body.put("payment_method", "cash");

            setLoading(true);

            boolean authenticated =
                    !ApiClient.token(this).isEmpty();

            new Thread(() -> {

                try {

                    JSONObject response = ApiClient.request(
                            this,
                            "order_create.php",
                            "POST",
                            body,
                            authenticated
                    );

                    int orderId = response.optInt("order_id");

                    String orderNumber = response.optString(
                            "order_number",
                            ""
                    );

                    double orderTotal = response.optDouble(
                            "total_amount",
                            subtotal
                    );

                    CartManager.getInstance().clear();

                    runOnUiThread(() -> {

                        setLoading(false);

                        StringBuilder message =
                                new StringBuilder();

                        message.append("🐔 *CHICKEN & CO ORDER*\n\n");

                        message.append("Order Reference: ")
                                .append(orderNumber)
                                .append("\n");

                        message.append("Order ID: ")
                                .append(orderId)
                                .append("\n\n");

                        message.append("*CUSTOMER DETAILS*\n");

                        message.append("Name: ")
                                .append(name)
                                .append("\n");

                        message.append("Phone: ")
                                .append(customerPhone)
                                .append("\n");

                        if (!customerEmail.isEmpty()) {
                            message.append("Email: ")
                                    .append(customerEmail)
                                    .append("\n");
                        }

                        message.append("\n*ORDER TYPE*\n");

                        message.append(
                                isPickup
                                        ? "Pickup\n"
                                        : "Delivery\n"
                        );

                        if (!isPickup) {

                            message.append("Address: ")
                                    .append(
                                            address.getText()
                                                    .toString()
                                                    .trim()
                                    )
                                    .append("\n");

                            message.append("Area: ")
                                    .append(
                                            area.getText()
                                                    .toString()
                                                    .trim()
                                    )
                                    .append("\n");
                        }

                        message.append("\n*ORDER ITEMS*\n");

                        for (int i = 0;
                             i < whatsappItems.length();
                             i++) {

                            JSONObject item =
                                    whatsappItems.optJSONObject(i);

                            if (item == null) {
                                continue;
                            }

                            message.append(
                                            item.optString("name")
                                    )
                                    .append(" x ")
                                    .append(
                                            item.optInt("quantity")
                                    )
                                    .append(" = ")
                                    .append(
                                            formatMoney(
                                                    item.optDouble(
                                                            "line_total"
                                                    )
                                            )
                                    )
                                    .append("\n");
                        }

                        message.append("\nSubtotal: ")
                                .append(formatMoney(subtotal))
                                .append("\n");

                        message.append("Delivery Fee: ")
                                .append(
                                        isPickup
                                                ? "₦0.00"
                                                : "To be confirmed"
                                )
                                .append("\n");

                        message.append("*TOTAL: ")
                                .append(formatMoney(orderTotal))
                                .append("*\n\n");

                        String instructions =
                                note.getText()
                                        .toString()
                                        .trim();

                        if (!instructions.isEmpty()) {

                            message.append(
                                    "*Additional Instructions*\n"
                            );

                            message.append(instructions)
                                    .append("\n\n");
                        }

                        message.append(
                                "Payment Method: Cash\n\n"
                        );

                        message.append(
                                "Please confirm this order. Thank you!"
                        );

                        openWhatsApp(message.toString(), orderNumber);
                    });

                } catch (Exception e) {

                    runOnUiThread(() -> {

                        setLoading(false);

                        showMessage(
                                e.getMessage() == null
                                        ? "Unable to place order"
                                        : e.getMessage()
                        );
                    });
                }

            }).start();

        } catch (Exception e) {

            setLoading(false);

            showMessage(e.getMessage());
        }
    }

    private void openWhatsApp(
            String message,
            String orderNumber
    ) {

        try {

            String encodedMessage = URLEncoder.encode(
                    message,
                    "UTF-8"
            );

            String whatsappUrl =
                    "https://wa.me/"
                            + WHATSAPP_NUMBER
                            + "?text="
                            + encodedMessage;

            Intent whatsappIntent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(whatsappUrl)
            );

            startActivity(whatsappIntent);

            Toast.makeText(
                    this,
                    "Order saved. Please tap SEND in WhatsApp.",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            new AlertDialog.Builder(this)
                    .setTitle("Order Placed Successfully")
                    .setMessage(
                            "Your order has been saved.\n\n" +
                                    "Order Reference: " +
                                    orderNumber +
                                    "\n\nUnable to open WhatsApp automatically."
                    )
                    .setPositiveButton(
                            "CONTINUE",
                            (dialog, which) -> finish()
                    )
                    .show();
        }
    }

    private EditText addInput(
            LinearLayout parent,
            String label,
            String hint,
            boolean multiline
    ) {

        TextView title = text(label, 14, TEXT);
        title.setTypeface(null, Typeface.BOLD);

        parent.addView(title);

        EditText input = new EditText(this);

        input.setHint(hint);
        input.setTextSize(15);
        input.setTextColor(TEXT);
        input.setHintTextColor(MUTED);
        input.setSingleLine(!multiline);

        input.setPadding(
                dp(14),
                dp(12),
                dp(14),
                dp(12)
        );

        input.setBackground(
                rounded(WHITE, 12, 0xffe5d9d3)
        );

        if (multiline) {
            input.setGravity(Gravity.TOP | Gravity.START);
            input.setMinLines(3);
            input.setMaxLines(5);
        }

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dp(7);
        params.bottomMargin = dp(16);

        parent.addView(input, params);

        return input;
    }

    private void addSummaryRow(
            LinearLayout parent,
            String label,
            String value
    ) {

        LinearLayout row = horizontalRow();

        TextView left = text(label, 15, TEXT);
        left.setTypeface(null, Typeface.BOLD);

        TextView right = text(value, 15, BURGUNDY);
        right.setTypeface(null, Typeface.BOLD);

        row.addView(
                left,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        row.addView(right);

        parent.addView(row);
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

        row.addView(
                details,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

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

        card.setPadding(
                dp(16),
                dp(18),
                dp(16),
                dp(18)
        );

        card.setBackground(
                rounded(WHITE, 16, 0xffeee4de)
        );

        parent.addView(
                card,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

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

    private void addTopMargin(
            LinearLayout parent,
            View view,
            int margin
    ) {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dp(margin);

        parent.addView(view, params);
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

        parent.addView(
                space,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(height)
                )
        );
    }

    private GradientDrawable rounded(
            int color,
            int radius,
            int strokeColor
    ) {

        GradientDrawable drawable = new GradientDrawable();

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

    private void setLoading(boolean loading) {

        placeOrderButton.setEnabled(!loading);

        placeOrderButton.setText(
                loading
                        ? "PLACING ORDER..."
                        : "PLACE ORDER"
        );

        placeOrderButton.setAlpha(
                loading ? 0.65f : 1f
        );
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message == null
                        ? "Something went wrong."
                        : message,
                Toast.LENGTH_LONG
        ).show();
    }
}
