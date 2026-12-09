package com.fulgentbridge.chickennco;

import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
    private EditText searchInput;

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

        // PREMIUM HEADER
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(20, 18, 20, 18);
        header.setBackgroundColor(NAVY);

        LinearLayout brandBox = new LinearLayout(this);
        brandBox.setOrientation(LinearLayout.VERTICAL);

        TextView brand = text("CHICKEN & CO", 24, YELLOW, true);
        brandBox.addView(brand);

        TextView location = text(
                "IJEBU ODE  •  GOOD FOOD, GREAT MOMENTS",
                10, Color.WHITE, true
        );
        location.setPadding(0, 5, 0, 0);
        brandBox.addView(location);

        header.addView(brandBox, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
        ));

        TextView profile = text("●", 24, YELLOW, true);
        profile.setGravity(Gravity.CENTER);
        header.addView(profile);

        root.addView(header);

        // SCROLLABLE HOMEPAGE
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(18, 20, 18, 25);

        TextView greeting = text(
                "Hey, hungry?",
                28, NAVY, true
        );
        content.addView(greeting);

        TextView subtitle = text(
                "Your next delicious moment starts here.",
                14, TEXT, false
        );
        subtitle.setPadding(0, 6, 0, 18);
        content.addView(subtitle);

        // SEARCH BAR
        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setTextSize(14);
        searchInput.setHint("Search chicken, burgers, wings...");
        searchInput.setPadding(16, 12, 16, 12);
        searchInput.setBackground(background(Color.WHITE, 14));

        content.addView(searchInput, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        searchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                displayMenu();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // HERO PROMOTION
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(22, 24, 22, 24);
        hero.setBackground(background(ORANGE, 22));

        TextView tag = text(
                "🔥  THE CHICKEN & CO EXPERIENCE",
                11, YELLOW, true
        );
        hero.addView(tag);

        TextView heroTitle = text(
                "BOLD FLAVOUR.\nBIG CRAVINGS.",
                30, Color.WHITE, true
        );
        heroTitle.setPadding(0, 12, 0, 8);
        hero.addView(heroTitle);

        TextView heroDescription = text(
                "Crispy chicken, juicy burgers and irresistible bites. "
                        + "Made fresh. Served with love.",
                14, Color.WHITE, false
        );
        heroDescription.setPadding(0, 0, 0, 18);
        hero.addView(heroDescription);

        Button orderNow = button("EXPLORE OUR MENU  →", NAVY, Color.WHITE);
        orderNow.setOnClickListener(v -> openMenu());
        hero.addView(orderNow);

        LinearLayout.LayoutParams heroParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        heroParams.setMargins(0, 20, 0, 0);

        content.addView(hero, heroParams);

        // QUICK CATEGORIES
        TextView categoryHeading = text(
                "WHAT ARE YOU CRAVING?",
                20, NAVY, true
        );
        categoryHeading.setPadding(0, 24, 0, 12);
        content.addView(categoryHeading);

        LinearLayout categories = new LinearLayout(this);
        categories.setOrientation(LinearLayout.HORIZONTAL);

        addCategory(categories, "🍗\nChicken");
        addCategory(categories, "🍔\nBurgers");
        addCategory(categories, "🔥\nWings");
        addCategory(categories, "🍟\nSides");

        content.addView(categories);

        // FEATURED MENU
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setPadding(0, 25, 0, 10);

        TextView featuredTitle = text(
                "POPULAR PICKS",
                21, NAVY, true
        );

        titleRow.addView(featuredTitle,
                new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
                ));

        TextView viewAll = text(
                "VIEW ALL  →", 12, ORANGE, true
        );
        viewAll.setOnClickListener(v -> openMenu());
        titleRow.addView(viewAll);

        content.addView(titleRow);

        statusText = text(
                "Loading our delicious menu...",
                13, TEXT, false
        );
        statusText.setPadding(0, 0, 0, 8);
        content.addView(statusText);

        menuContainer = new LinearLayout(this);
        menuContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(menuContainer);

        // SECOND PROMO
        LinearLayout offer = new LinearLayout(this);
        offer.setOrientation(LinearLayout.VERTICAL);
        offer.setPadding(18, 18, 18, 18);
        offer.setBackground(background(NAVY, 18));

        TextView offerTitle = text(
                "GOOD FOOD IS BETTER TOGETHER",
                18, YELLOW, true
        );
        offer.addView(offerTitle);

        TextView offerText = text(
                "Discover our family combos and share the flavour.",
                13, Color.WHITE, false
        );
        offerText.setPadding(0, 8, 0, 12);
        offer.addView(offerText);

        Button offerButton = button("DISCOVER COMBOS", ORANGE, Color.WHITE);
        offerButton.setOnClickListener(v -> openMenu());
        offer.addView(offerButton);

        LinearLayout.LayoutParams offerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        offerParams.setMargins(0, 18, 0, 0);
        content.addView(offer, offerParams);

        scroll.addView(content);

        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1
        ));

        // FIXED BASKET BAR
        basketButton = text(
                "🛒  VIEW BASKET (0)",
                16, Color.WHITE, true
        );
        basketButton.setGravity(Gravity.CENTER);
        basketButton.setPadding(15, 16, 15, 16);
        basketButton.setBackground(background(NAVY, 0));
        basketButton.setOnClickListener(v -> showBasket());

        root.addView(basketButton);

        setContentView(root);
    }

    private void addCategory(LinearLayout row, String label) {

        TextView item = text(label, 13, NAVY, true);
        item.setGravity(Gravity.CENTER);
        item.setPadding(8, 14, 8, 14);
        item.setBackground(background(Color.WHITE, 15));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
                );

        params.setMargins(3, 0, 3, 0);
        row.addView(item, params);

        item.setOnClickListener(v -> {
            String category = label.replaceAll("[^A-Za-z]", "").trim();

            if (category.equalsIgnoreCase("Chicken")) {
                selectedCategory = "Chicken Meals";
            } else if (category.equalsIgnoreCase("Burgers")) {
                selectedCategory = "Burgers";
            } else if (category.equalsIgnoreCase("Wings")) {
                selectedCategory = "Wings";
            } else {
                selectedCategory = "Sides";
            }

            openMenu();
        });
    }

    private void openMenu() {
        try {
            Intent intent = new Intent(MainActivity.this, MenuActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Menu screen is not available yet.",
                    Toast.LENGTH_SHORT
            ).show();
        }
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
                            "Our menu is being updated. Explore the full menu."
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
                        "Menu temporarily unavailable."
                );

                Button retry = button("TRY AGAIN", ORANGE, Color.WHITE);
                retry.setOnClickListener(v -> loadMenu());
                menuContainer.addView(retry);
            }
        });
    }

    private void displayMenu() {

        if (menuContainer == null) return;

        menuContainer.removeAllViews();

        String query = searchInput == null
                ? ""
                : searchInput.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        int visibleCount = 0;

        for (Dish dish : allDishes) {

            String name = dish.getName() == null
                    ? ""
                    : dish.getName().toLowerCase(Locale.ROOT);

            String category = dish.getCategory() == null
                    ? ""
                    : dish.getCategory().toLowerCase(Locale.ROOT);

            if (!query.isEmpty()
                    && !name.contains(query)
                    && !category.contains(query)) {
                continue;
            }

            menuContainer.addView(createDishCard(dish));
            visibleCount++;

            if (visibleCount >= 4) break;
        }

        if (visibleCount == 0 && !allDishes.isEmpty()) {
            TextView empty = text(
                    "No matching items found. Try another search.",
                    14, TEXT, false
            );
            empty.setPadding(0, 20, 0, 20);
            menuContainer.addView(empty);
        }
    }

    private View createDishCard(Dish dish) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(17, 16, 17, 16);
        card.setBackground(background(Color.WHITE, 18));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 8, 0, 8);
        card.setLayoutParams(params);

        TextView category = text(
                dish.getCategory() == null
                        ? "CHICKEN & CO"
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
                money(dish.getPrice()), 18, ORANGE, true
        );
        price.setPadding(0, 10, 0, 10);
        card.addView(price);

        Button addButton = button(
                dish.isAvailable()
                        ? "ADD TO BASKET  +"
                        : "CURRENTLY UNAVAILABLE",
                ORANGE, Color.WHITE
        );

        addButton.setEnabled(dish.isAvailable());

        addButton.setOnClickListener(v -> {
            CartManager.getInstance().add(dish);
            updateBasketButton();

            Toast.makeText(
                    this,
                    dish.getName() + " added to basket",
                    Toast.LENGTH_SHORT
            ).show();
        });

        card.addView(addButton);

        return card;
    }

    private void showBasket() {

        List<CartManager.CartItem> items =
                CartManager.getInstance().getItems();

        if (items.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Your Basket")
                    .setMessage(
                            "Your basket is empty. Explore our menu "
                                    + "and add something delicious."
                    )
                    .setPositiveButton("EXPLORE MENU",
                            (dialog, which) -> openMenu())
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
                .setPositiveButton("CONTINUE SHOPPING",
                        (dialog, which) -> openMenu())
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

        if (basketButton == null) return;

        basketButton.setText(
                "🛒  VIEW BASKET ("
                        + CartManager.getInstance().getItemCount()
                        + ")"
        );
    }

    private Button button(String value, int bgColor, int textColor) {

        Button button = new Button(this);
        button.setText(value);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTypeface(null, Typeface.BOLD);
        button.setTextColor(textColor);
        button.setPadding(12, 10, 12, 10);

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(bgColor)
        );

        return button;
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
