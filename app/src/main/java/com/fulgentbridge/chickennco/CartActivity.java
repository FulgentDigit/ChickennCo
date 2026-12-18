package com.chickennco.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

public class CartActivity extends Activity {

    private final int BG = Color.rgb(37, 2, 10);
    private final int BG2 = Color.rgb(57, 5, 17);
    private final int RED = Color.rgb(178, 25, 49);
    private final int GOLD = Color.rgb(222, 174, 91);
    private final int CREAM = Color.rgb(255, 249, 241);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(119, 105, 105);
    private final int DARK = Color.rgb(43, 29, 31);

    private LinearLayout root;
    private LinearLayout itemsContainer;
    private TextView subtotalText;
    private TextView totalText;
    private TextView itemCountText;
    private Button checkoutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        buildScreen();
        refreshCart();
    }

    private void buildScreen() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        setContentView(root);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18), dp(17), dp(18), dp(17));
        header.setBackgroundColor(BG2);

        root.addView(header,
                new LinearLayout.LayoutParams(-1, -2));

        TextView back = text("‹", 36, GOLD, true);
        back.setGravity(Gravity.CENTER);
        header.addView(back,
                new LinearLayout.LayoutParams(dp(45), dp(45)));

        back.setOnClickListener(v -> finish());

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);
        heading.setPadding(dp(10), 0, 0, 0);

        header.addView(heading,
                new LinearLayout.LayoutParams(0, -2, 1));

        TextView title = text("MY BASKET", 20, WHITE, true);
        title.setLetterSpacing(0.07f);
        heading.addView(title);

        TextView subtitle = text(
                "Your delicious selection", 11, GOLD, false);
        subtitle.setPadding(0, dp(3), 0, 0);
        heading.addView(subtitle);

        TextView rewards = text("REWARDS", 9, GOLD, true);
        rewards.setGravity(Gravity.CENTER);
        rewards.setPadding(dp(8), dp(8), dp(8), dp(8));
        rewards.setBackground(shape(BG, 10));
        header.addView(rewards);
        rewards.setOnClickListener(v -> startActivity(
                new Intent(this, CustomerFeaturesActivity.class)));

        TextView owner = text("OWNER", 10, GOLD, true);
        owner.setGravity(Gravity.CENTER);
        owner.setPadding(dp(9), dp(8), dp(9), dp(8));
        owner.setBackground(shape(BG, 10));
        header.addView(owner);
        owner.setOnClickListener(v -> startActivity(
                new Intent(this, OwnerDashboardActivity.class)));

        TextView clear = text("CLEAR", 11, GOLD, true);
        clear.setGravity(Gravity.CENTER);
        clear.setPadding(dp(10), dp(8), dp(10), dp(8));
        clear.setBackground(shape(BG, 10));
        header.addView(clear);

        clear.setOnClickListener(v -> clearBasket());

        // Scroll area
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        root.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(18), dp(16), dp(20));

        scroll.addView(content);

        TextView sectionTitle = text(
                "YOUR ITEMS", 12, GOLD, true);
        sectionTitle.setLetterSpacing(0.12f);
        content.addView(sectionTitle);

        itemCountText = text(
                "0 items in your basket", 13, CREAM, false);
        itemCountText.setPadding(0, dp(6), 0, dp(15));
        content.addView(itemCountText);

        itemsContainer = new LinearLayout(this);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(itemsContainer);

        // Summary card
        LinearLayout summary = new LinearLayout(this);
        summary.setOrientation(LinearLayout.VERTICAL);
        summary.setPadding(dp(17), dp(17), dp(17), dp(17));
        summary.setBackground(shape(CREAM, 20));

        LinearLayout.LayoutParams sp =
                new LinearLayout.LayoutParams(-1, -2);

        sp.topMargin = dp(16);
        content.addView(summary, sp);

        TextView summaryTitle = text(
                "ORDER SUMMARY", 13, DARK, true);
        summaryTitle.setLetterSpacing(0.08f);
        summary.addView(summaryTitle);

        addSummaryRow(summary, "Subtotal", false);

        subtotalText = text("₦0", 15, DARK, true);

        LinearLayout subtotalRow = new LinearLayout(this);
        subtotalRow.setGravity(Gravity.CENTER_VERTICAL);
        subtotalRow.setPadding(0, dp(14), 0, dp(8));

        summary.addView(subtotalRow);

        TextView subtotalLabel = text(
                "Subtotal", 14, MUTED, false);

        subtotalRow.addView(subtotalLabel,
                new LinearLayout.LayoutParams(0, -2, 1));

        subtotalRow.addView(subtotalText);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(225, 213, 205));

        summary.addView(divider,
                new LinearLayout.LayoutParams(-1, dp(1)));

        LinearLayout totalRow = new LinearLayout(this);
        totalRow.setGravity(Gravity.CENTER_VERTICAL);
        totalRow.setPadding(0, dp(13), 0, 0);

        summary.addView(totalRow);

        TextView totalLabel = text(
                "TOTAL", 15, DARK, true);

        totalRow.addView(totalLabel,
                new LinearLayout.LayoutParams(0, -2, 1));

        totalText = text("₦0", 22, RED, true);
        totalRow.addView(totalText);

        TextView note = text(
                "Delivery charges, if applicable, are calculated at checkout.",
                11, MUTED, false);

        note.setPadding(0, dp(12), 0, 0);
        summary.addView(note);

        // Bottom checkout area
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(dp(17), dp(12), dp(17), dp(15));
        bottom.setBackgroundColor(BG2);

        root.addView(bottom,
                new LinearLayout.LayoutParams(-1, -2));

        checkoutButton = new Button(this);
        checkoutButton.setText("PROCEED TO CHECKOUT  →");
        checkoutButton.setTextSize(14);
        checkoutButton.setTextColor(BG);
        checkoutButton.setAllCaps(false);
        checkoutButton.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD));
        checkoutButton.setBackground(shape(GOLD, 15));

        bottom.addView(checkoutButton,
                new LinearLayout.LayoutParams(-1, dp(54)));

        checkoutButton.setOnClickListener(v -> checkout());

        TextView footer = text(
                "GOOD FOOD. GREAT MOMENTS.", 9, GOLD, true);
        footer.setGravity(Gravity.CENTER);
        footer.setLetterSpacing(0.12f);
        footer.setPadding(0, dp(10), 0, 0);

        bottom.addView(footer);
    }

    private void refreshCart() {

        itemsContainer.removeAllViews();

        CartManager cart = CartManager.getInstance();
        List<Dish> items = cart.getUniqueItems();

        int count = cart.getItemCount();
        double total = cart.getTotal();

        itemCountText.setText(
                count + (count == 1
                        ? " item in your basket"
                        : " items in your basket"));

        subtotalText.setText("₦" + money(total));
        totalText.setText("₦" + money(total));

        checkoutButton.setEnabled(count > 0);
        checkoutButton.setAlpha(count > 0 ? 1f : 0.5f);

        if (items.isEmpty()) {
            showEmptyBasket();
            return;
        }

        for (Dish dish : items) {
            createItemCard(dish);
        }
    }

    private void createItemCard(Dish dish) {

        CartManager cart = CartManager.getInstance();

        int quantity = cart.getQuantity(dish);
        double itemTotal = dish.getPrice() * quantity;

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(14), dp(15), dp(14));
        card.setBackground(shape(CREAM, 18));

        LinearLayout.LayoutParams cp =
                new LinearLayout.LayoutParams(-1, -2);

        cp.bottomMargin = dp(12);
        itemsContainer.addView(card, cp);

        // Dish name and remove button
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        card.addView(top);

        TextView name = text(
                dish.getName(), 17, DARK, true);

        top.addView(name,
                new LinearLayout.LayoutParams(0, -2, 1));

        TextView remove = text("✕", 14, RED, true);
        remove.setGravity(Gravity.CENTER);
        remove.setBackground(shape(
                Color.rgb(250, 230, 231), 10));

        top.addView(remove,
                new LinearLayout.LayoutParams(dp(35), dp(35)));

        remove.setOnClickListener(v -> {
            cart.remove(dish);
            refreshCart();
        });

        // Price
        TextView unitPrice = text(
                "₦" + money(dish.getPrice()) + " each",
                12, MUTED, false);

        unitPrice.setPadding(0, dp(7), 0, dp(12));
        card.addView(unitPrice);

        // Quantity controls
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);

        card.addView(controls);

        LinearLayout quantityBox = new LinearLayout(this);
        quantityBox.setOrientation(LinearLayout.HORIZONTAL);
        quantityBox.setGravity(Gravity.CENTER);
        quantityBox.setBackground(shape(
                Color.rgb(240, 228, 220), 12));

        controls.addView(quantityBox,
                new LinearLayout.LayoutParams(dp(125), dp(40)));

        TextView minus = text("−", 22, RED, true);
        minus.setGravity(Gravity.CENTER);

        quantityBox.addView(minus,
                new LinearLayout.LayoutParams(0, -1, 1));

        TextView qty = text(
                String.valueOf(quantity), 15, DARK, true);
        qty.setGravity(Gravity.CENTER);

        quantityBox.addView(qty,
                new LinearLayout.LayoutParams(dp(35), -1));

        TextView plus = text("+", 22, RED, true);
        plus.setGravity(Gravity.CENTER);

        quantityBox.addView(plus,
                new LinearLayout.LayoutParams(0, -1, 1));

        minus.setOnClickListener(v -> {
            cart.decreaseQuantity(dish);
            refreshCart();
        });

        plus.setOnClickListener(v -> {
            cart.increaseQuantity(dish);
            refreshCart();
        });

        // Item total
        LinearLayout totalGroup = new LinearLayout(this);
        totalGroup.setOrientation(LinearLayout.VERTICAL);
        totalGroup.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams tp =
                new LinearLayout.LayoutParams(0, -2, 1);

        controls.addView(totalGroup, tp);

        TextView totalLabel = text(
                "ITEM TOTAL", 9, MUTED, true);

        totalLabel.setGravity(Gravity.RIGHT);
        totalGroup.addView(totalLabel);

        TextView priceTotal = text(
                "₦" + money(itemTotal), 17, RED, true);

        priceTotal.setGravity(Gravity.RIGHT);
        priceTotal.setPadding(0, dp(3), 0, 0);

        totalGroup.addView(priceTotal);
    }

    private void showEmptyBasket() {

        LinearLayout empty = new LinearLayout(this);
        empty.setOrientation(LinearLayout.VERTICAL);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(20), dp(35), dp(20), dp(35));
        empty.setBackground(shape(BG2, 20));

        itemsContainer.addView(empty,
                new LinearLayout.LayoutParams(-1, -2));

        TextView icon = text("🛒", 48, WHITE, true);
        icon.setGravity(Gravity.CENTER);
        empty.addView(icon);

        TextView title = text(
                "Your basket is empty", 20, WHITE, true);

        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(12), 0, dp(7));
        empty.addView(title);

        TextView description = text(
                "Your favourite meals are waiting.\n"
                + "Add something delicious to get started.",
                13, CREAM, false);

        description.setGravity(Gravity.CENTER);
        description.setLineSpacing(dp(5), 1.1f);
        empty.addView(description);

        Button browse = new Button(this);
        browse.setText("EXPLORE MENU");
        browse.setTextColor(BG);
        browse.setTextSize(13);
        browse.setAllCaps(false);
        browse.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD));
        browse.setBackground(shape(GOLD, 13));

        LinearLayout.LayoutParams bp =
                new LinearLayout.LayoutParams(dp(190), dp(48));

        bp.topMargin = dp(20);
        empty.addView(browse, bp);

        browse.setOnClickListener(v -> {
            Intent intent = new Intent(this, MenuActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void clearBasket() {

        if (CartManager.getInstance().isEmpty()) {
            Toast.makeText(
                    this,
                    "Your basket is already empty.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        new android.app.AlertDialog.Builder(this)
                .setTitle("Clear Basket?")
                .setMessage(
                        "Are you sure you want to remove all meals?")
                .setPositiveButton("CLEAR", (dialog, which) -> {
                    CartManager.getInstance().clear();
                    refreshCart();
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void checkout() {

        if (CartManager.getInstance().isEmpty()) {
            Toast.makeText(
                    this,
                    "Please add meals to your basket first.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                CartActivity.this,
                CheckoutActivity.class
        );

        startActivity(intent);
    }

    private void addSummaryRow(
            LinearLayout parent, String label, boolean bold) {
        // Summary rows are built directly in buildScreen().
    }

    private TextView text(
            String value, int size, int color, boolean bold) {

        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setIncludeFontPadding(true);

        view.setTypeface(Typeface.create(
                "sans-serif",
                bold ? Typeface.BOLD : Typeface.NORMAL));

        return view;
    }

    private GradientDrawable shape(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(float value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private String money(double amount) {

        return String.format(
                Locale.US, "%,.0f", amount);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (root != null) {
            refreshCart();
        }
    }
}
