package com.fulgentbridge.chickennco;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private final int NAVY = Color.rgb(16, 27, 50);
    private final int ORANGE = Color.rgb(241, 90, 36);
    private final int YELLOW = Color.rgb(255, 201, 40);
    private final int CREAM = Color.rgb(255, 248, 239);
    private final int TEXT = Color.rgb(32, 38, 56);

    private LinearLayout root;
    private LinearLayout menuContainer;
    private TextView basketButton;
    private TextView statusText;

    private final List<Dish> allDishes = new ArrayList<>();
    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(NAVY);

        buildHomeScreen();
        loadMenu();
    }

    private void buildHomeScreen() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(CREAM);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(22, 24, 22, 20);
        header.setBackgroundColor(NAVY);

        TextView brand = text("CHICKEN & CO", 25, YELLOW, true);
        header.addView(brand);

        TextView location = text(
                "GOOD FOOD. GREAT MOMENTS. · IJEBU ODE",
                11, Color.WHITE, true
        );
        location.setPadding(0, 6, 0, 0);
        header.addView(location);

        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(18, 20, 18, 24);

        TextView greeting = text(
                "Cravings? We've got you.",
                25, NAVY, true
        );
        content.addView(greeting);

        TextView subtitle = text(
                "Freshly prepared favourites, made for your appetite.",
                14, TEXT, false
        );
        subtitle.setPadding(0, 7, 0, 18);
        content.addView(subtitle);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(20, 22, 20, 22);
        hero.setBackground(background(ORANGE, 18));

        TextView heroTitle = text(
                "THE GOOD FOOD CLUB",
                21, Color.WHITE, true
        );
        hero.addView(heroTitle);

        TextView heroDescription = text(
                "Discover delicious meals, tasty sides and more.",
                14, Color.WHITE, false
        );
        heroDescription.setPadding(0, 8, 0, 0);
        hero.addView(heroDescription);

        content.addView(hero);

        TextView menuHeading = text(
                "Explore Our Menu",
                22, NAVY, true
        );
        menuHeading.setPadding(0, 24, 0, 12);
        content.addView(menuHeading);

        statusText = text(
                "Loading menu...",
                14, TEXT, false
        );
        content.addView(statusText);

        menuContainer = new LinearLayout(this);
        menuContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(menuContainer);

        scroll.addView(content);

        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1
        ));

        basketButton = text(
                "🛒  VIEW BASKET (0)",
                16, Color.WHITE, true
        );
        basketButton.setGravity(Gravity.CENTER);
        basketButton.setPadding(16, 17, 16, 17);
        basketButton.setBackground(background(NAVY, 0));
        basketButton.setOnClickListener(v -> showBasket());

        root.addView(basketButton);

        setContentView(root);
    }

    private void loadMenu() {

        statusText.setText("Connecting to Chicken & Co...");

        ApiClient.getMenu(new ApiClient.MenuCallback() {

            @Override
            public void onSuccess(List<Dish> dishes) {
                allDishes.clear();
                allDishes.addAll(dishes);

                if (dishes.isEmpty()) {
                    statusText.setText(
                            "Our menu is being updated. Please check again soon."
                    );
                    menuContainer.removeAllViews();
                    return;
                }

                statusText.setText(
                        dishes.size() + " delicious items available"
                );

                displayMenu();
            }

            @Override
            public void onError(String message) {
                statusText.setText(
                        "We couldn't load the menu. " + message
                );

                Button retry = new Button(MainActivity.this);
                retry.setText("TRY AGAIN");
                retry.setOnClickListener(v -> loadMenu());
                menuContainer.addView(retry);
            }
        });
    }

    private void displayMenu() {

        menuContainer.removeAllViews();

        List<String> categories = new ArrayList<>();
        categories.add("All");

        for (Dish dish : allDishes) {
            String category = dish.getCategory();

            if (category != null && !category.trim().isEmpty()
                    && !categories.contains(category)) {
                categories.add(category);
            }
        }

        LinearLayout categoryRow = new LinearLayout(this);
        categoryRow.setOrientation(LinearLayout.HORIZONTAL);

        for (String category : categories) {
            Button button = new Button(this);
            button.setText(category);
            button.setTextSize(11);
            button.setAllCaps(false);

            button.setOnClickListener(v -> {
                selectedCategory = category;
                displayMenu();
            });

            categoryRow.addView(button);
        }

        ScrollView categoryScroll = new ScrollView(this);
        categoryScroll.setHorizontalScrollBarEnabled(false);
        categoryScroll.addView(categoryRow);

        menuContainer.addView(categoryScroll);

        int visibleCount = 0;

        for (Dish dish : allDishes) {

            if (!"All".equals(selectedCategory)
                    && !selectedCategory.equals(dish.getCategory())) {
                continue;
            }

            menuContainer.addView(createDishCard(dish));
            visibleCount++;
        }

        if (visibleCount == 0) {
            TextView empty = text(
                    "No food items in this category yet.",
                    14, TEXT, false
            );
            empty.setPadding(0, 20, 0, 20);
            menuContainer.addView(empty);
        }
    }

    private View createDishCard(Dish dish) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 15, 16, 15);
        card.setBackground(background(Color.WHITE, 16));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 10, 0, 5);
        card.setLayoutParams(cardParams);

        TextView category = text(
                dish.getCategory() == null ? "CHICKEN & CO"
                        : dish.getCategory().toUpperCase(Locale.ROOT),
                10, ORANGE, true
        );
        card.addView(category);

        TextView name = text(
                dish.getName(), 19, NAVY, true
        );
        name.setPadding(0, 7, 0, 5);
        card.addView(name);

        if (dish.getDescription() != null
                && !dish.getDescription().trim().isEmpty()) {

            TextView description = text(
                    dish.getDescription(), 13, TEXT, false
            );
            card.addView(description);
        }

        TextView price = text(
                money(dish.getPrice()), 17, ORANGE, true
        );
        price.setPadding(0, 10, 0, 10);
        card.addView(price);

        Button addButton = new Button(this);

        if (dish.isAvailable()) {
            addButton.setText("ADD TO BASKET  +");
            addButton.setEnabled(true);
            addButton.setOnClickListener(v -> {
                CartManager.getInstance().add(dish);
                updateBasketButton();

                Toast.makeText(
                        this,
                        dish.getName() + " added to basket",
                        Toast.LENGTH_SHORT
                ).show();
            });
        } else {
            addButton.setText("CURRENTLY UNAVAILABLE");
            addButton.setEnabled(false);
        }

        addButton.setTextColor(Color.WHITE);
        addButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(ORANGE)
        );

        card.addView(addButton);

        return card;
    }

    private void showBasket() {

        List<CartManager.CartItem> items =
                CartManager.getInstance().getItems();

        if (items.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Your Basket")
                    .setMessage("Your basket is empty. Explore our menu and add something delicious.")
                    .setPositiveButton("EXPLORE MENU", null)
                    .show();
            return;
        }

        StringBuilder summary = new StringBuilder();

        for (CartManager.CartItem item : items) {
            summary.append(item.getDish().getName())
                    .append(" × ")
                    .append(item.getQuantity())
                    .append(" — ")
                    .append(money(
                            item.getDish().getPrice()
                                    * item.getQuantity()
                    ))
                    .append("\n\n");
        }

        summary.append("TOTAL: ")
                .append(money(CartManager.getInstance().getTotal()));

        new AlertDialog.Builder(this)
                .setTitle("Your Basket")
                .setMessage(summary.toString())
                .setPositiveButton("CONTINUE SHOPPING", null)
                .setNeutralButton("CLEAR BASKET", (dialog, which) -> {
                    CartManager.getInstance().clear();
                    updateBasketButton();
                    Toast.makeText(
                            this,
                            "Basket cleared",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
    }

    private void updateBasketButton() {
        basketButton.setText(
                "🛒  VIEW BASKET ("
                        + CartManager.getInstance().getItemCount()
                        + ")"
        );
    }

    private TextView text(
            String value, float size, int color, boolean bold) {

        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(null, Typeface.BOLD);
        }

        return view;
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private String money(double amount) {
        return "₦" + NumberFormat.getNumberInstance(
                Locale.US
        ).format(amount);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (basketButton != null) {
            updateBasketButton();
        }
    }
}
