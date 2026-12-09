
package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MenuActivity extends Activity {

    private final int RED = Color.rgb(72, 5, 16);
    private final int RED_LIGHT = Color.rgb(125, 15, 30);
    private final int BRIGHT_RED = Color.rgb(220, 35, 55);
    private final int GOLD = Color.rgb(255, 193, 7);
    private final int CREAM = Color.rgb(255, 245, 239);
    private final int WHITE = Color.WHITE;
    private final int DARK = Color.rgb(35, 25, 28);
    private final int MUTED = Color.rgb(115, 105, 108);
    private final int GREEN = Color.rgb(25, 145, 80);

    private final String IMAGE_BASE =
            "https://uhd.com.ng/chickennco/upload/menu/";

    private final String WHATSAPP_NUMBER =
            "2349137282177";

    private LinearLayout root;
    private LinearLayout content;
    private LinearLayout categoryContainer;
    private LinearLayout dishesContainer;
    private LinearLayout basketBar;

    private EditText searchInput;

    private ExecutorService imageExecutor;

    private String selectedCategory = "All";

    private final ArrayList<DishItem> menuItems =
            new ArrayList<>();

    private final ArrayList<DishItem> basketItems =
            new ArrayList<>();

    private static class DishItem {
        String name;
        String description;
        String category;
        String image;
        double price;

        DishItem(String name, String description,
                 String category, String image, double price) {
            this.name = name;
            this.description = description;
            this.category = category;
            this.image = image;
            this.price = price;
        }
    }

    // --------------------------------------------------
    // MENU ITEMS
    // Real image names from cPanel upload/menu
    // --------------------------------------------------

    private void prepareMenu() {

        menuItems.clear();

        menuItems.add(new DishItem(
                "Classic Fried Chicken",
                "Crispy, golden and delicious chicken.",
                "Chicken Meals", "images(2).jpg", 8500));

        menuItems.add(new DishItem(
                "Chicken & Chips",
                "Crispy chicken served with golden fries.",
                "Chicken Meals", "images(4).jpg", 9500));

        menuItems.add(new DishItem(
                "Grilled Chicken",
                "Smoky grilled chicken with signature seasoning.",
                "Chicken Meals", "images(6).jpg", 10000));

        menuItems.add(new DishItem(
                "Chicken Combo",
                "A satisfying combo for your cravings.",
                "Combos", "images(9).jpg", 12500));

        menuItems.add(new DishItem(
                "Family Chicken Bucket",
                "A generous meal for sharing with loved ones.",
                "Combos", "images(10).jpg", 25000));

        menuItems.add(new DishItem(
                "Chicken Burger",
                "Juicy chicken burger with fresh toppings.",
                "Burgers", "images(12).jpg", 6500));

        menuItems.add(new DishItem(
                "Beef Burger",
                "A tasty beef burger with special sauce.",
                "Burgers", "images(14).jpg", 7000));

        menuItems.add(new DishItem(
                "Double Cheese Burger",
                "Double flavour with delicious melted cheese.",
                "Burgers", "images(15).jpg", 9000));

        menuItems.add(new DishItem(
                "Spicy Chicken Wings",
                "Hot, spicy and irresistibly tasty.",
                "Wings", "images(16).jpg", 7500));

        menuItems.add(new DishItem(
                "BBQ Chicken Wings",
                "Smoky BBQ wings with a rich flavour.",
                "Wings", "images(17).jpg", 8000));

        menuItems.add(new DishItem(
                "French Fries",
                "Golden crispy fries, perfect for every meal.",
                "Sides", "images(18).jpg", 3000));

        menuItems.add(new DishItem(
                "Coleslaw",
                "Fresh, creamy and crunchy coleslaw.",
                "Sides", "images(19).jpg", 2500));

        menuItems.add(new DishItem(
                "Chicken Nuggets",
                "Bite-sized crispy chicken goodness.",
                "Sides", "images(20).jpg", 5500));

        menuItems.add(new DishItem(
                "Soft Drink",
                "A refreshing chilled soft drink.",
                "Drinks", "images(22).jpg", 1200));

        menuItems.add(new DishItem(
                "Fresh Juice",
                "A refreshing fruity drink.",
                "Drinks", "images(23).jpg", 2500));

        menuItems.add(new DishItem(
                "Milkshake",
                "A creamy and delightful milkshake.",
                "Drinks", "images(25).jpg", 4000));

        menuItems.add(new DishItem(
                "Special Chicken Platter",
                "A deliciously satisfying chicken platter.",
                "Chicken Meals", "images(26).jpg", 15000));

        menuItems.add(new DishItem(
                "Signature Chicken Meal",
                "One of our special flavour-packed meals.",
                "Chicken Meals", "images(27).jpg", 11000));

        menuItems.add(new DishItem(
                "Premium Combo",
                "A premium meal for a bigger appetite.",
                "Combos", "images(28).jpg", 18000));

        menuItems.add(new DishItem(
                "Chef's Special",
                "A tasty special selected for food lovers.",
                "Chicken Meals", "images(29).jpg", 13500));
    }

    // --------------------------------------------------
    // CREATE SCREEN
    // --------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imageExecutor = Executors.newFixedThreadPool(4);

        prepareMenu();

        buildScreen();
    }

    private void buildScreen() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(RED);

        setContentView(root);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(12), dp(16), dp(18));

        scroll.addView(content);

        root.addView(scroll,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0, 1));

        buildHeader();
        buildHero();
        buildSearch();
        buildCategories();
        buildMenuHeading();
        buildMenuList();
        buildBasketBar();
        buildBottomNavigation();

        renderMenu();
    }

    // --------------------------------------------------
    // HEADER
    // --------------------------------------------------

    private void buildHeader() {

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(5), 0, dp(16));

        TextView back = text("‹", 38, GOLD, true);
        back.setGravity(Gravity.CENTER);

        header.addView(back,
                new LinearLayout.LayoutParams(dp(38), dp(48)));

        back.setOnClickListener(v -> finish());

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        header.addView(logo,
                new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(9), 0, 0, 0);

        TextView name = text("CHICKEN & CO", 18,
                WHITE, true);
        name.setTypeface(Typeface.create("casual", Typeface.BOLD));

        TextView tagline = text("FLAVOUR THAT MAKES YOU SMILE",
                8, GOLD, true);

        brand.addView(name);
        brand.addView(tagline);

        header.addView(brand,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView basket = text("🛒", 22, RED, true);
        basket.setGravity(Gravity.CENTER);
        basket.setBackground(roundBackground(GOLD, 15));
        basket.setPadding(dp(11), dp(9), dp(11), dp(9));

        basket.setOnClickListener(v -> checkout());

        header.addView(basket);

        content.addView(header);
    }

    // --------------------------------------------------
    // HERO
    // --------------------------------------------------

    private void buildHero() {

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(20), dp(23), dp(20), dp(22));
        hero.setBackground(roundBackground(RED_LIGHT, 24));

        TextView eyebrow = text("WELCOME TO CHICKEN & CO", 10,
                GOLD, true);

        eyebrow.setLetterSpacing(0.10f);

        hero.addView(eyebrow);

        TextView heading = text(
                "Taste the joy.\nLove every bite!",
                31, WHITE, true);

        heading.setTypeface(
                Typeface.create("casual", Typeface.BOLD));

        heading.setPadding(0, dp(12), 0, dp(8));

        hero.addView(heading);

        TextView description = text(
                "Discover crispy chicken, mouth-watering burgers, "
                        + "delicious combos and refreshing drinks. "
                        + "Your next favourite meal is waiting!",
                13, CREAM, false);

        description.setLineSpacing(dp(3), 1f);

        hero.addView(description);

        TextView order = text("EXPLORE THE MENU  →",
                12, RED, true);

        order.setGravity(Gravity.CENTER);
        order.setPadding(dp(18), dp(14), dp(18), dp(14));
        order.setBackground(roundBackground(GOLD, 14));

        LinearLayout.LayoutParams orderParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(48));

        orderParams.topMargin = dp(18);

        hero.addView(order, orderParams);

        order.setOnClickListener(v -> {
            selectedCategory = "All";
            updateCategoryChips();
            renderMenu();
        });

        TextView footer = text(
                "🍗  FRESHLY PREPARED  •  FULL OF FLAVOUR",
                9, GOLD, true);

        footer.setPadding(0, dp(17), 0, 0);

        hero.addView(footer);

        content.addView(hero);
    }

    // --------------------------------------------------
    // SEARCH
    // --------------------------------------------------

    private void buildSearch() {

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding(dp(13), dp(3), dp(8), dp(3));
        searchRow.setBackground(roundBackground(WHITE, 16));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(54));

        params.topMargin = dp(18);

        content.addView(searchRow, params);

        TextView icon = text("⌕", 26, RED, true);
        icon.setGravity(Gravity.CENTER);

        searchRow.addView(icon,
                new LinearLayout.LayoutParams(dp(30),
                        ViewGroup.LayoutParams.MATCH_PARENT));

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setTextSize(13);
        searchInput.setTextColor(DARK);
        searchInput.setHintTextColor(MUTED);
        searchInput.setHint("Search your favourite food...");
        searchInput.setBackgroundColor(Color.TRANSPARENT);
        searchInput.setPadding(dp(5), 0, dp(5), 0);

        searchRow.addView(searchInput,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));

        TextView voice = text("🎤", 19, RED, true);
        voice.setGravity(Gravity.CENTER);
        voice.setPadding(dp(8), 0, dp(8), 0);

        searchRow.addView(voice);

        voice.setOnClickListener(v -> startVoiceSearch());

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                renderMenu();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // --------------------------------------------------
    // CATEGORY FILTERS
    // --------------------------------------------------

    private void buildCategories() {

        TextView heading = text("Choose your craving", 21,
                WHITE, true);

        heading.setTypeface(
                Typeface.create("casual", Typeface.BOLD));

        heading.setPadding(0, dp(22), 0, dp(12));

        content.addView(heading);

        HorizontalScrollView horizontal =
                new HorizontalScrollView(this);

        horizontal.setHorizontalScrollBarEnabled(false);

        categoryContainer = new LinearLayout(this);
        categoryContainer.setOrientation(LinearLayout.HORIZONTAL);

        horizontal.addView(categoryContainer);

        content.addView(horizontal);

        String[] categories = {
                "All", "Chicken Meals", "Combos",
                "Burgers", "Wings", "Sides", "Drinks"
        };

        for (String category : categories) {

            TextView chip = text(category, 11,
                    selectedCategory.equals(category) ? RED : WHITE,
                    true);

            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(15), dp(11), dp(15), dp(11));

            chip.setBackground(roundBackground(
                    selectedCategory.equals(category) ? GOLD : RED_LIGHT,
                    18));

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            dp(42));

            params.rightMargin = dp(8);

            categoryContainer.addView(chip, params);

            chip.setOnClickListener(v -> {
                selectedCategory = category;
                updateCategoryChips();
                renderMenu();
            });
        }
    }

    private void updateCategoryChips() {

        if (categoryContainer == null) return;

        for (int i = 0;
             i < categoryContainer.getChildCount(); i++) {

            View view = categoryContainer.getChildAt(i);

            if (view instanceof TextView) {

                TextView chip = (TextView) view;

                boolean selected = chip.getText()
                        .toString().equals(selectedCategory);

                chip.setTextColor(selected ? RED : WHITE);

                chip.setBackground(roundBackground(
                        selected ? GOLD : RED_LIGHT, 18));
            }
        }
    }

    // --------------------------------------------------
    // MENU HEADING AND LIST
    // --------------------------------------------------

    private void buildMenuHeading() {

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(0, dp(23), 0, dp(12));

        TextView title = text("Deliciously yours", 22,
                WHITE, true);

        title.setTypeface(
                Typeface.create("casual", Typeface.BOLD));

        heading.addView(title,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView priceLabel = text("ESTIMATED PRICES", 9,
                GOLD, true);

        heading.addView(priceLabel);

        content.addView(heading);
    }

    private void buildMenuList() {

        dishesContainer = new LinearLayout(this);
        dishesContainer.setOrientation(LinearLayout.VERTICAL);

        content.addView(dishesContainer);
    }

    private void renderMenu() {

        if (dishesContainer == null) return;

        dishesContainer.removeAllViews();

        String query = searchInput == null
                ? ""
                : searchInput.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        int displayed = 0;

        for (DishItem item : menuItems) {

            boolean categoryMatches =
                    selectedCategory.equals("All")
                            || item.category.equals(selectedCategory);

            boolean searchMatches =
                    item.name.toLowerCase(Locale.ROOT).contains(query)
                            || item.description.toLowerCase(
                            Locale.ROOT).contains(query)
                            || item.category.toLowerCase(
                            Locale.ROOT).contains(query);

            if (categoryMatches && searchMatches) {
                dishesContainer.addView(createDishCard(item));
                displayed++;
            }
        }

        if (displayed == 0) {

            TextView empty = text(
                    "No meals found. Try another search.",
                    14, WHITE, false);

            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(30), 0, dp(30));

            dishesContainer.addView(empty);
        }
    }

    // --------------------------------------------------
    // FOOD CARDS
    // --------------------------------------------------

    private View createDishCard(DishItem item) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(13));
        card.setBackground(roundBackground(WHITE, 22));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        cardParams.bottomMargin = dp(15);

        card.setLayoutParams(cardParams);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(roundBackground(CREAM, 16));
        image.setClipToOutline(true);

        card.addView(image,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(190)));

        loadImage(image, IMAGE_BASE + item.image);

        TextView category = text(
                "✦  " + item.category.toUpperCase(Locale.ROOT),
                9, BRIGHT_RED, true);

        category.setLetterSpacing(0.08f);
        category.setPadding(dp(4), dp(12), dp(4), dp(3));

        card.addView(category);

        TextView name = text(item.name, 20, RED, true);

        name.setTypeface(
                Typeface.create("casual", Typeface.BOLD));

        name.setPadding(dp(4), dp(3), dp(4), dp(5));

        card.addView(name);

        TextView description = text(
                item.description, 12, MUTED, false);

        description.setPadding(dp(4), 0, dp(4), dp(9));

        card.addView(description);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(dp(4), dp(5), dp(4), 0);

        card.addView(bottom);

        LinearLayout priceColumn = new LinearLayout(this);
        priceColumn.setOrientation(LinearLayout.VERTICAL);

        bottom.addView(priceColumn,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView priceLabel = text("PRICE", 9,
                MUTED, true);

        priceColumn.addView(priceLabel);

        TextView price = text(
                "₦" + formatPrice(item.price),
                22, BRIGHT_RED, true);

        price.setTypeface(
                Typeface.create("sans-serif-condensed", Typeface.BOLD));

        priceColumn.addView(price);

        TextView add = text("＋ ADD TO BASKET",
                11, WHITE, true);

        add.setGravity(Gravity.CENTER);
        add.setPadding(dp(14), dp(13), dp(14), dp(13));
        add.setBackground(roundBackground(BRIGHT_RED, 14));

        bottom.addView(add);

        add.setOnClickListener(v -> addToBasket(item));

        return card;
    }

    // --------------------------------------------------
    // ADD TO BASKET
    // --------------------------------------------------

    private void addToBasket(DishItem item) {

        Dish dish = new Dish(
                0,
                item.name,
                item.description,
                item.category,
                IMAGE_BASE + item.image,
                item.price,
                true
        );

        CartManager.getInstance().add(dish);

        basketItems.add(item);

        updateBasketBar();

        Toast.makeText(this,
                item.name + " added to basket",
                Toast.LENGTH_SHORT).show();
    }

    // --------------------------------------------------
    // BASKET SUMMARY
    // --------------------------------------------------

    private void buildBasketBar() {

        basketBar = new LinearLayout(this);
        basketBar.setOrientation(LinearLayout.HORIZONTAL);
        basketBar.setGravity(Gravity.CENTER_VERTICAL);
        basketBar.setPadding(dp(15), dp(10), dp(15), dp(10));
        basketBar.setBackground(roundBackground(RED_LIGHT, 18));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(68));

        params.topMargin = dp(10);

        content.addView(basketBar, params);

        updateBasketBar();
    }

    private void updateBasketBar() {

        if (basketBar == null) return;

        basketBar.removeAllViews();

        int count = CartManager.getInstance().getItemCount();

        double total = CartManager.getInstance().getTotal();

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        basketBar.addView(details,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView label = text(
                "YOUR BASKET  •  " + count + " ITEM(S)",
                10, GOLD, true);

        details.addView(label);

        TextView totalText = text(
                "₦" + formatPrice(total),
                21, WHITE, true);

        totalText.setPadding(0, dp(3), 0, 0);

        details.addView(totalText);

        TextView checkout = text("CHECKOUT  →",
                11, WHITE, true);

        checkout.setGravity(Gravity.CENTER);
        checkout.setPadding(dp(14), dp(13), dp(14), dp(13));
        checkout.setBackground(roundBackground(BRIGHT_RED, 13));

        basketBar.addView(checkout);

        checkout.setOnClickListener(v -> checkout());
    }

    // --------------------------------------------------
    // WHATSAPP ORDER
    // --------------------------------------------------

    private void checkout() {

        int count = CartManager.getInstance().getItemCount();

        double total = CartManager.getInstance().getTotal();

        if (count <= 0) {

            Toast.makeText(this,
                    "Your basket is empty. Add a meal first.",
                    Toast.LENGTH_LONG).show();

            return;
        }

        StringBuilder message = new StringBuilder();

        message.append("Hello Chicken & Co, I would like to place ")
                .append("an order.\n\n");

        message.append("*MY ORDER*\n");

        for (DishItem item : menuItems) {

            int quantity = 0;

            for (DishItem basketItem : basketItems) {
                if (basketItem.name.equals(item.name)) {
                    quantity++;
                }
            }

            if (quantity > 0) {

                message.append("• ")
                        .append(item.name)
                        .append(" x")
                        .append(quantity)
                        .append(" = ₦")
                        .append(formatPrice(item.price * quantity))
                        .append("\n");
            }
        }

        message.append("\n*Estimated Total: ₦")
                .append(formatPrice(total))
                .append("*\n\n");

        message.append("Please confirm my order. Thank you!");

        String url = "https://wa.me/"
                + WHATSAPP_NUMBER
                + "?text="
                + Uri.encode(message.toString());

        try {
            startActivity(new Intent(
                    Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this,
                    "WhatsApp could not be opened.",
                    Toast.LENGTH_LONG).show();
        }
    }

    // --------------------------------------------------
    // BOTTOM NAVIGATION
    // --------------------------------------------------

    private void buildBottomNavigation() {

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(WHITE);
        nav.setElevation(dp(12));
        nav.setPadding(dp(6), dp(8), dp(6), dp(8));

        root.addView(nav,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(68)));

        addNavButton(nav, "⌂", "HOME", false,
                () -> {
                    startActivity(new Intent(
                            this, MainActivity.class));
                    finish();
                });

        addNavButton(nav, "☰", "MENU", true,
                () -> {
                    selectedCategory = "All";

                    if (searchInput != null) {
                        searchInput.setText("");
                    }

                    updateCategoryChips();
                    renderMenu();
                });

        addNavButton(nav, "🛒", "BASKET", false,
                this::checkout);

        addNavButton(nav, "●", "ABOUT", false,
                () -> startActivity(new Intent(
                        this, AboutActivity.class)));
    }

    private void addNavButton(LinearLayout nav,
                              String icon,
                              String label,
                              boolean selected,
                              Runnable action) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);

        nav.addView(item,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));

        TextView iconView = text(icon, 21,
                selected ? BRIGHT_RED : RED, true);

        iconView.setGravity(Gravity.CENTER);

        item.addView(iconView);

        TextView labelView = text(label, 9,
                selected ? BRIGHT_RED : MUTED, true);

        labelView.setGravity(Gravity.CENTER);
        labelView.setPadding(0, dp(3), 0, 0);

        item.addView(labelView);

        item.setOnClickListener(v -> action.run());
    }

    // --------------------------------------------------
    // VOICE SEARCH
    // --------------------------------------------------

    private void startVoiceSearch() {

        Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault());

        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Say the food you want to search for");

        try {
            startActivityForResult(intent, 101);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Voice search is not available.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode,
                                   int resultCode,
                                   Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101
                && resultCode == RESULT_OK
                && data != null) {

            ArrayList<String> results =
                    data.getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                searchInput.setText(results.get(0));
            }
        }
    }

    // --------------------------------------------------
    // IMAGE LOADING
    // --------------------------------------------------

    private void loadImage(ImageView image, String imageUrl) {

        imageExecutor.execute(() -> {

            try {

                URL url = new URL(imageUrl);

                java.net.HttpURLConnection connection =
                        (java.net.HttpURLConnection)
                                url.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                connection.setInstanceFollowRedirects(true);

                Bitmap bitmap = BitmapFactory.decodeStream(
                        connection.getInputStream());

                connection.disconnect();

                if (bitmap != null) {
                    runOnUiThread(() ->
                            image.setImageBitmap(bitmap));
                }

            } catch (Exception ignored) {
            }
        });
    }

    // --------------------------------------------------
    // UI HELPERS
    // --------------------------------------------------

    private TextView text(String value,
                          int size,
                          int color,
                          boolean bold) {

        TextView view = new TextView(this);

        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        view.setTypeface(
                Typeface.create(
                        "sans-serif",
                        bold ? Typeface.BOLD : Typeface.NORMAL));

        return view;
    }

    private GradientDrawable roundBackground(
            int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(float value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private String formatPrice(double value) {

        return String.format(Locale.US, "%,.0f", value);
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (imageExecutor != null) {
            imageExecutor.shutdownNow();
        }
    }
}
