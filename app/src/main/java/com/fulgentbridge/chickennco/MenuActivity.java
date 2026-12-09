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
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MenuActivity extends Activity {

    private final int NAVY = Color.rgb(16, 27, 50);
    private final int ORANGE = Color.rgb(241, 90, 36);
    private final int GOLD = Color.rgb(255, 201, 40);
    private final int CREAM = Color.rgb(255, 248, 239);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(120, 120, 125);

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

    private final HashMap<String, Integer> selectedQuantities =
            new HashMap<>();

    private final ArrayList<DishItem> menuItems =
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
    // MENU CATALOG
    // --------------------------------------------------

    private void prepareMenu() {

        menuItems.clear();

        menuItems.add(new DishItem(
                "Classic Fried Chicken",
                "Crispy golden chicken, freshly prepared.",
                "Chicken Meals",
                "classic-fried-chicken.jpg",
                8500
        ));

        menuItems.add(new DishItem(
                "Chicken & Chips",
                "Crispy chicken served with golden fries.",
                "Chicken Meals",
                "chicken-and-chips.jpg",
                9500
        ));

        menuItems.add(new DishItem(
                "Grilled Chicken",
                "Smoky grilled chicken with signature seasoning.",
                "Chicken Meals",
                "grilled-chicken.jpg",
                10000
        ));

        menuItems.add(new DishItem(
                "Chicken Combo",
                "A satisfying chicken meal with tasty sides.",
                "Combos",
                "chicken-combo.jpg",
                12500
        ));

        menuItems.add(new DishItem(
                "Family Chicken Bucket",
                "A generous chicken bucket for sharing.",
                "Combos",
                "family-bucket.jpg",
                25000
        ));

        menuItems.add(new DishItem(
                "Chicken Burger",
                "A juicy chicken burger with fresh toppings.",
                "Burgers",
                "chicken-burger.jpg",
                6500
        ));

        menuItems.add(new DishItem(
                "Beef Burger",
                "A delicious beef burger with our special sauce.",
                "Burgers",
                "beef-burger.jpg",
                7000
        ));

        menuItems.add(new DishItem(
                "Double Cheese Burger",
                "Double layers of flavour and melted cheese.",
                "Burgers",
                "double-cheese-burger.jpg",
                9000
        ));

        menuItems.add(new DishItem(
                "Spicy Chicken Wings",
                "Hot, spicy and irresistibly delicious.",
                "Wings",
                "spicy-chicken-wings.jpg",
                7500
        ));

        menuItems.add(new DishItem(
                "BBQ Chicken Wings",
                "Sticky BBQ wings with a smoky finish.",
                "Wings",
                "bbq-chicken-wings.jpg",
                8000
        ));

        menuItems.add(new DishItem(
                "French Fries",
                "Golden crispy fries, perfect for any meal.",
                "Sides",
                "french-fries.jpg",
                3000
        ));

        menuItems.add(new DishItem(
                "Coleslaw",
                "Fresh, creamy and crunchy coleslaw.",
                "Sides",
                "coleslaw.jpg",
                2500
        ));

        menuItems.add(new DishItem(
                "Chicken Nuggets",
                "Bite-sized crispy chicken nuggets.",
                "Sides",
                "chicken-nuggets.jpg",
                5500
        ));

        menuItems.add(new DishItem(
                "Soft Drink",
                "A refreshing chilled soft drink.",
                "Drinks",
                "soft-drink.jpg",
                1200
        ));

        menuItems.add(new DishItem(
                "Fresh Juice",
                "A refreshing fruity drink.",
                "Drinks",
                "fresh-juice.jpg",
                2500
        ));

        menuItems.add(new DishItem(
                "Milkshake",
                "A creamy and delightful milkshake.",
                "Drinks",
                "milkshake.jpg",
                4000
        ));
    }

    // --------------------------------------------------
    // ACTIVITY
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
        root.setBackgroundColor(CREAM);

        setContentView(root);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(12), dp(18), dp(18));

        scroll.addView(content);

        root.addView(scroll,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0, 1));

        buildHeader();
        buildIntro();
        buildSearch();
        buildCategories();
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
        header.setPadding(0, dp(6), 0, dp(18));

        TextView back = text("‹", 36, NAVY, true);
        back.setGravity(Gravity.CENTER);

        header.addView(back,
                new LinearLayout.LayoutParams(dp(40), dp(48)));

        back.setOnClickListener(v -> finish());

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        header.addView(logo,
                new LinearLayout.LayoutParams(dp(45), dp(45)));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(8), 0, 0, 0);

        TextView name = text("CHICKEN & CO", 16,
                NAVY, true);

        TextView tagline = text("DELICIOUS MEALS. GREAT MOMENTS.",
                8, ORANGE, true);

        brand.addView(name);
        brand.addView(tagline);

        header.addView(brand,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView basket = text("🛒", 23, NAVY, true);
        basket.setGravity(Gravity.CENTER);
        basket.setBackground(roundBackground(WHITE, 14));
        basket.setPadding(dp(12), dp(8), dp(12), dp(8));

        basket.setOnClickListener(v -> checkout());

        header.addView(basket);

        content.addView(header);
    }

    // --------------------------------------------------
    // MENU INTRO
    // --------------------------------------------------

    private void buildIntro() {

        LinearLayout intro = new LinearLayout(this);
        intro.setOrientation(LinearLayout.VERTICAL);
        intro.setPadding(dp(20), dp(22), dp(20), dp(22));
        intro.setBackground(roundBackground(NAVY, 22));

        TextView eyebrow = text("OUR FOOD COLLECTION", 10,
                GOLD, true);

        eyebrow.setLetterSpacing(0.10f);

        intro.addView(eyebrow);

        TextView heading = text(
                "Find your next\nfavourite meal.",
                27, WHITE, true);

        heading.setPadding(0, dp(10), 0, dp(8));

        intro.addView(heading);

        TextView body = text(
                "Explore our delicious selection of chicken, "
                        + "burgers, combos, sides and refreshing drinks.",
                13, Color.rgb(224, 228, 236), false);

        body.setLineSpacing(dp(3), 1f);

        intro.addView(body);

        TextView badge = text(
                "🍗  FRESHLY PREPARED  •  FULL OF FLAVOUR",
                9, GOLD, true);

        badge.setPadding(0, dp(15), 0, 0);

        intro.addView(badge);

        content.addView(intro);
    }

    // --------------------------------------------------
    // SEARCH
    // --------------------------------------------------

    private void buildSearch() {

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding(dp(14), dp(4), dp(8), dp(4));
        searchRow.setBackground(roundBackground(WHITE, 16));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(54));

        params.topMargin = dp(18);

        content.addView(searchRow, params);

        TextView searchIcon = text("⌕", 25, MUTED, true);
        searchIcon.setGravity(Gravity.CENTER);

        searchRow.addView(searchIcon,
                new LinearLayout.LayoutParams(dp(30),
                        ViewGroup.LayoutParams.MATCH_PARENT));

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setTextSize(13);
        searchInput.setTextColor(NAVY);
        searchInput.setHintTextColor(MUTED);
        searchInput.setHint("Search meals, burgers, chicken...");
        searchInput.setBackgroundColor(Color.TRANSPARENT);
        searchInput.setPadding(dp(6), 0, dp(6), 0);

        searchRow.addView(searchInput,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));

        TextView voice = text("🎤", 19, NAVY, true);
        voice.setGravity(Gravity.CENTER);
        voice.setPadding(dp(8), 0, dp(8), 0);

        searchRow.addView(voice);

        voice.setOnClickListener(v -> startVoiceSearch());

        searchInput.addTextChangedListener(
                new android.text.TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start,
                            int count, int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start,
                            int before, int count) {
                        renderMenu();
                    }

                    @Override
                    public void afterTextChanged(
                            android.text.Editable s) {
                    }
                });
    }

    // --------------------------------------------------
    // CATEGORY FILTERS
    // --------------------------------------------------

    private void buildCategories() {

        TextView heading = text("Explore categories", 19,
                NAVY, true);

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
                    selectedCategory.equals(category)
                            ? WHITE : NAVY,
                    true);

            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(16), dp(12), dp(16), dp(12));

            chip.setBackground(roundBackground(
                    selectedCategory.equals(category)
                            ? ORANGE : WHITE,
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

        for (int i = 0; i < categoryContainer.getChildCount(); i++) {

            View view = categoryContainer.getChildAt(i);

            if (view instanceof TextView) {

                TextView chip = (TextView) view;

                boolean selected =
                        chip.getText().toString()
                                .equals(selectedCategory);

                chip.setTextColor(selected ? WHITE : NAVY);

                chip.setBackground(roundBackground(
                        selected ? ORANGE : WHITE,
                        18));
            }
        }
    }

    // --------------------------------------------------
    // MENU LIST
    // --------------------------------------------------

    private void buildMenuList() {

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);

        heading.setPadding(0, dp(22), 0, dp(12));

        TextView title = text("Our delicious menu", 20,
                NAVY, true);

        heading.addView(title,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView count = text("EST. PRICES", 9,
                ORANGE, true);

        heading.addView(count);

        content.addView(heading);

        dishesContainer = new LinearLayout(this);
        dishesContainer.setOrientation(LinearLayout.VERTICAL);

        content.addView(dishesContainer);
    }

    private void renderMenu() {

        if (dishesContainer == null) {
            return;
        }

        dishesContainer.removeAllViews();

        String query = "";

        if (searchInput != null) {
            query = searchInput.getText()
                    .toString().trim().toLowerCase(Locale.ROOT);
        }

        int displayed = 0;

        for (DishItem item : menuItems) {

            boolean categoryMatches =
                    selectedCategory.equals("All")
                            || item.category.equals(selectedCategory);

            boolean searchMatches =
                    item.name.toLowerCase(Locale.ROOT)
                            .contains(query)
                            || item.description.toLowerCase(Locale.ROOT)
                            .contains(query)
                            || item.category.toLowerCase(Locale.ROOT)
                            .contains(query);

            if (categoryMatches && searchMatches) {

                dishesContainer.addView(createDishCard(item));

                displayed++;
            }
        }

        if (displayed == 0) {

            TextView empty = text(
                    "No meals found. Try another search.",
                    14, MUTED, false);

            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(30), 0, dp(30));

            dishesContainer.addView(empty);
        }
    }

    // --------------------------------------------------
    // FOOD CARD
    // --------------------------------------------------

    private View createDishCard(DishItem item) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(12));
        card.setBackground(roundBackground(WHITE, 20));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        cardParams.bottomMargin = dp(14);

        card.setLayoutParams(cardParams);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(roundBackground(CREAM, 16));
        image.setClipToOutline(true);

        card.addView(image,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(175)));

        loadImage(image, IMAGE_BASE + item.image);

        TextView category = text(
                item.category.toUpperCase(Locale.ROOT),
                9, ORANGE, true);

        category.setLetterSpacing(0.08f);

        category.setPadding(dp(4), dp(12), dp(4), dp(3));

        card.addView(category);

        TextView name = text(item.name, 18, NAVY, true);

        name.setPadding(dp(4), dp(3), dp(4), dp(4));

        card.addView(name);

        TextView description = text(
                item.description, 12, MUTED, false);

        description.setPadding(dp(4), 0, dp(4), dp(8));

        card.addView(description);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(dp(4), dp(4), dp(4), 0);

        card.addView(bottom);

        LinearLayout priceLayout = new LinearLayout(this);
        priceLayout.setOrientation(LinearLayout.VERTICAL);

        bottom.addView(priceLayout,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView priceLabel = text("PRICE", 9,
                MUTED, true);

        priceLayout.addView(priceLabel);

        TextView price = text(
                "₦" + formatPrice(item.price),
                20, ORANGE, true);

        priceLayout.addView(price);

        TextView addButton = text("+  ADD TO BASKET",
                11, WHITE, true);

        addButton.setGravity(Gravity.CENTER);
        addButton.setPadding(dp(15), dp(13), dp(15), dp(13));
        addButton.setBackground(roundBackground(ORANGE, 14));

        bottom.addView(addButton);

        addButton.setOnClickListener(v -> addToBasket(item));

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

        int quantity = selectedQuantities.containsKey(item.name)
                ? selectedQuantities.get(item.name) + 1
                : 1;

        selectedQuantities.put(item.name, quantity);

        updateBasketBar();

        Toast.makeText(this,
                item.name + " added to basket",
                Toast.LENGTH_SHORT).show();
    }

    // --------------------------------------------------
    // BASKET SUMMARY BAR
    // --------------------------------------------------

    private void buildBasketBar() {

        basketBar = new LinearLayout(this);
        basketBar.setOrientation(LinearLayout.HORIZONTAL);
        basketBar.setGravity(Gravity.CENTER_VERTICAL);
        basketBar.setPadding(dp(16), dp(10), dp(16), dp(10));
        basketBar.setBackground(roundBackground(NAVY, 18));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(65));

        params.topMargin = dp(10);

        content.addView(basketBar, params);

        updateBasketBar();
    }

    private void updateBasketBar() {

        if (basketBar == null) {
            return;
        }

        basketBar.removeAllViews();

        int count = CartManager.getInstance().getItemCount();

        double total = CartManager.getInstance().getTotal();

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        basketBar.addView(details,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView countText = text(
                "YOUR BASKET  •  " + count + " ITEM(S)",
                10, GOLD, true);

        details.addView(countText);

        TextView totalText = text(
                "₦" + formatPrice(total),
                19, WHITE, true);

        totalText.setPadding(0, dp(3), 0, 0);

        details.addView(totalText);

        TextView checkout = text(
                "CHECKOUT  →",
                11, WHITE, true);

        checkout.setGravity(Gravity.CENTER);
        checkout.setPadding(dp(15), dp(13), dp(15), dp(13));
        checkout.setBackground(roundBackground(ORANGE, 13));

        basketBar.addView(checkout);

        checkout.setOnClickListener(v -> checkout());
    }

    // --------------------------------------------------
    // WHATSAPP CHECKOUT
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

            Integer quantity = selectedQuantities.get(item.name);

            if (quantity != null && quantity > 0) {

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

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url));

        try {
            startActivity(intent);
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
        nav.setElevation(dp(10));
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
                selected ? ORANGE : NAVY, true);

        iconView.setGravity(Gravity.CENTER);

        item.addView(iconView);

        TextView labelView = text(label, 9,
                selected ? ORANGE : MUTED, true);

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
                "Say the meal you want to search for");

        try {
            startActivityForResult(intent, 101);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Voice search is not available on this device.",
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
    // IMAGE LOADER
    // --------------------------------------------------

    private void loadImage(ImageView image, String imageUrl) {

        imageExecutor.execute(() -> {

            try {

                URL url = new URL(imageUrl);

                Bitmap bitmap = BitmapFactory.decodeStream(
                        url.openConnection().getInputStream());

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
