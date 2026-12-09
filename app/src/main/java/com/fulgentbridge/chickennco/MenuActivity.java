package com.fulgentbridge.chickennco;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MenuActivity extends AppCompatActivity {

    private static final int NAVY = Color.rgb(16, 27, 50);
    private static final int ORANGE = Color.rgb(241, 90, 36);
    private static final int YELLOW = Color.rgb(255, 201, 40);
    private static final int CREAM = Color.rgb(255, 248, 239);
    private static final int WHITE = Color.WHITE;
    private static final int MUTED = Color.rgb(112, 120, 135);

    private static final String IMAGE_BASE =
            "https://uhd.com.ng/chickennco/upload/menu/";

    private static final String WHATSAPP_NUMBER =
            "2349137282177";

    private final ExecutorService imageExecutor =
            Executors.newFixedThreadPool(4);

    private final List<MenuItemData> menuItems =
            new ArrayList<>();

    private LinearLayout page;
    private LinearLayout menuContainer;
    private LinearLayout categoryContainer;

    private EditText searchInput;
    private TextView basketLabel;

    private String selectedCategory = "All";

    private final String[] categories = {
            "All",
            "Chicken Meals",
            "Burgers",
            "Wings",
            "Sides",
            "Drinks"
    };

    private static class MenuItemData {
        int id;
        String name;
        String description;
        String category;
        String image;
        int price;
        boolean featured;

        MenuItemData(
                int id,
                String name,
                String description,
                String category,
                String image,
                int price,
                boolean featured) {

            this.id = id;
            this.name = name;
            this.description = description;
            this.category = category;
            this.image = image;
            this.price = price;
            this.featured = featured;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(NAVY);

        loadEstimatedMenu();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(CREAM);

        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(CREAM);

        scrollView.addView(page);

        setContentView(scrollView);

        createHeader();
        createHero();
        createSearch();
        createCategories();
        createFeaturedHeading();

        menuContainer = new LinearLayout(this);
        menuContainer.setOrientation(LinearLayout.VERTICAL);
        menuContainer.setPadding(dp(16), 0, dp(16), dp(20));

        page.addView(menuContainer);

        createOrderOptions();
        createBottomBasket();

        renderMenu();
        updateBasket();
    }

    private void loadEstimatedMenu() {

        // ESTIMATED PRICES IN NIGERIAN NAIRA.
        // Replace with confirmed restaurant prices later.

        menuItems.add(new MenuItemData(
                1, "Classic Fried Chicken",
                "Golden crispy chicken, freshly prepared.",
                "Chicken Meals", "images(10).jpg",
                8500, true));

        menuItems.add(new MenuItemData(
                2, "Chicken & Chips",
                "Crispy chicken served with golden fries.",
                "Chicken Meals", "images(12).jpg",
                9500, true));

        menuItems.add(new MenuItemData(
                3, "Grilled Chicken",
                "Juicy grilled chicken with rich seasoning.",
                "Chicken Meals", "images(14).jpg",
                10000, true));

        menuItems.add(new MenuItemData(
                4, "Chicken Combo Meal",
                "Chicken, fries and a refreshing drink.",
                "Chicken Meals", "images(15).jpg",
                12500, true));

        menuItems.add(new MenuItemData(
                5, "Chicken Burger",
                "Chicken burger with fresh vegetables.",
                "Burgers", "images(16).jpg",
                6500, true));

        menuItems.add(new MenuItemData(
                6, "Classic Beef Burger",
                "Beef patty, lettuce and signature sauce.",
                "Burgers", "images(17).jpg",
                7000, false));

        menuItems.add(new MenuItemData(
                7, "Double Cheese Burger",
                "Double burger layers with melted cheese.",
                "Burgers", "images(18).jpg",
                9000, true));

        menuItems.add(new MenuItemData(
                8, "Spicy Chicken Wings",
                "Flavourful wings with a spicy finish.",
                "Wings", "images(19).jpg",
                7500, true));

        menuItems.add(new MenuItemData(
                9, "BBQ Chicken Wings",
                "Wings coated in smoky BBQ sauce.",
                "Wings", "images(20).jpg",
                8000, false));

        menuItems.add(new MenuItemData(
                10, "French Fries",
                "Crispy golden potato fries.",
                "Sides", "images(22).jpg",
                3000, false));

        menuItems.add(new MenuItemData(
                11, "Coleslaw",
                "Fresh creamy coleslaw.",
                "Sides", "images(23).jpg",
                2500, false));

        menuItems.add(new MenuItemData(
                12, "Chicken Nuggets",
                "Bite-sized crispy chicken pieces.",
                "Sides", "images(25).jpg",
                5500, false));

        menuItems.add(new MenuItemData(
                13, "Soft Drink",
                "Chilled refreshing soft drink.",
                "Drinks", "images(26).jpg",
                1200, false));

        menuItems.add(new MenuItemData(
                14, "Fresh Juice",
                "Refreshing fruit juice.",
                "Drinks", "images(27).jpg",
                2500, false));

        menuItems.add(new MenuItemData(
                15, "Milkshake",
                "Creamy and delicious milkshake.",
                "Drinks", "images(28).jpg",
                4000, true));

        menuItems.add(new MenuItemData(
                16, "Family Chicken Bucket",
                "A generous chicken meal for sharing.",
                "Chicken Meals", "images(29).jpg",
                25000, true));
    }

    private void createHeader() {

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18), dp(14), dp(18), dp(14));
        header.setBackgroundColor(NAVY);

        ImageView logo = new ImageView(this);
        logo.setScaleType(ImageView.ScaleType.CENTER_INSIDE);

        loadImage(logo, "https://uhd.com.ng/chickennco/upload/about/ic_logo.jpg");

        header.addView(logo, new LinearLayout.LayoutParams(
                dp(45), dp(45)));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(10), 0, 0, 0);

        TextView name = text("CHICKEN & CO", 18, WHITE, true);
        TextView subtitle = text("OUR MENU", 10, YELLOW, true);

        brand.addView(name);
        brand.addView(subtitle);

        header.addView(brand, new LinearLayout.LayoutParams(
                0, -2, 1));

        TextView home = text("‹ HOME", 14, YELLOW, true);
        home.setPadding(dp(12), dp(10), dp(12), dp(10));

        home.setOnClickListener(v -> finish());

        header.addView(home);

        page.addView(header);
    }

    private void createHero() {

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(22), dp(28), dp(22), dp(28));
        hero.setBackgroundColor(NAVY);

        TextView badge = text(
                "FRESHLY PREPARED • GREAT TASTE",
                11, YELLOW, true);

        TextView heading = text(
                "What are you\ncraving today?",
                32, WHITE, true);

        heading.setTypeface(
                Typeface.create("serif", Typeface.BOLD));

        heading.setPadding(0, dp(14), 0, dp(12));

        TextView description = text(
                "Explore our delicious meals and find "
                + "your next favourite.",
                14, Color.rgb(220, 225, 235), false);

        hero.addView(badge);
        hero.addView(heading);
        hero.addView(description);

        page.addView(hero);
    }

    private void createSearch() {

        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(16), dp(18), dp(16), dp(8));

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setTextSize(14);
        searchInput.setHint("Search meals, burgers, wings...");
        searchInput.setPadding(dp(15), dp(12), dp(12), dp(12));
        searchInput.setBackground(background(WHITE, 16));

        searchRow.addView(searchInput, new LinearLayout.LayoutParams(
                0, dp(52), 1));

        Button voiceSearch = button("🎙", YELLOW, NAVY);

        LinearLayout.LayoutParams voiceParams =
                new LinearLayout.LayoutParams(dp(52), dp(52));

        voiceParams.leftMargin = dp(8);

        searchRow.addView(voiceSearch, voiceParams);

        voiceSearch.setOnClickListener(v -> startVoiceSearch());

        searchInput.addTextChangedListener(
                new android.text.TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start,
                            int count, int after) {}

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start,
                            int before, int count) {
                        renderMenu();
                    }

                    @Override
                    public void afterTextChanged(
                            android.text.Editable s) {}
                });

        section.addView(searchRow);

        page.addView(section);
    }

    private void createCategories() {

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);

        categoryContainer = new LinearLayout(this);
        categoryContainer.setOrientation(LinearLayout.HORIZONTAL);
        categoryContainer.setPadding(dp(16), dp(8), dp(16), dp(12));

        scroll.addView(categoryContainer);

        page.addView(scroll);

        renderCategories();
    }

    private void renderCategories() {

        categoryContainer.removeAllViews();

        for (String category : categories) {

            boolean selected =
                    category.equals(selectedCategory);

            TextView chip = text(
                    category,
                    13,
                    selected ? WHITE : NAVY,
                    true);

            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(17), dp(11), dp(17), dp(11));

            chip.setBackground(background(
                    selected ? ORANGE : WHITE, 30));

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(-2, dp(42));

            params.rightMargin = dp(9);

            categoryContainer.addView(chip, params);

            chip.setOnClickListener(v -> {
                selectedCategory = category;
                renderCategories();
                renderMenu();
            });
        }
    }

    private void createFeaturedHeading() {

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);
        heading.setPadding(dp(20), dp(12), dp(20), dp(10));

        TextView label = text(
                "CUSTOMER FAVOURITES",
                11, ORANGE, true);

        TextView title = text(
                "Popular Meals",
                25, NAVY, true);

        title.setTypeface(
                Typeface.create("serif", Typeface.BOLD));

        heading.addView(label);
        heading.addView(title);

        page.addView(heading);
    }

    private void renderMenu() {

        if (menuContainer == null) return;

        menuContainer.removeAllViews();

        String query = searchInput == null
                ? ""
                : searchInput.getText().toString()
                    .trim().toLowerCase(Locale.ROOT);

        int count = 0;

        for (MenuItemData item : menuItems) {

            boolean categoryMatch =
                    selectedCategory.equals("All")
                    || item.category.equals(selectedCategory);

            boolean searchMatch =
                    item.name.toLowerCase(Locale.ROOT)
                    .contains(query)
                    || item.category.toLowerCase(Locale.ROOT)
                    .contains(query)
                    || item.description.toLowerCase(Locale.ROOT)
                    .contains(query);

            if (!categoryMatch || !searchMatch) {
                continue;
            }

            menuContainer.addView(createDishCard(item));
            count++;
        }

        if (count == 0) {
            TextView empty = text(
                    "No meals found. Try another search.",
                    15, MUTED, false);

            empty.setPadding(dp(10), dp(25), dp(10), dp(25));

            menuContainer.addView(empty);
        }
    }

    private View createDishCard(MenuItemData item) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setBackground(background(WHITE, 20));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);

        cardParams.bottomMargin = dp(16);

        card.setLayoutParams(cardParams);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(background(CREAM, 15));
        image.setClipToOutline(true);

        card.addView(image, new LinearLayout.LayoutParams(
                -1, dp(185)));

        loadImage(image, item.image);

        if (item.featured) {

            TextView popular = text(
                    "★ POPULAR",
                    10, NAVY, true);

            popular.setGravity(Gravity.CENTER);
            popular.setPadding(dp(10), dp(6), dp(10), dp(6));
            popular.setBackground(background(YELLOW, 20));

            LinearLayout.LayoutParams badgeParams =
                    new LinearLayout.LayoutParams(-2, -2);

            badgeParams.topMargin = dp(10);

            card.addView(popular, badgeParams);
        }

        TextView category = text(
                item.category.toUpperCase(Locale.ROOT),
                10, ORANGE, true);

        category.setPadding(0, dp(12), 0, dp(5));

        card.addView(category);

        TextView name = text(
                item.name, 20, NAVY, true);

        name.setTypeface(
                Typeface.create("serif", Typeface.BOLD));

        card.addView(name);

        TextView description = text(
                item.description, 13, MUTED, false);

        description.setPadding(0, dp(5), 0, dp(10));

        card.addView(description);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);

        TextView price = text(
                "₦" + formatPrice(item.price),
                20, NAVY, true);

        bottom.addView(price, new LinearLayout.LayoutParams(
                0, -2, 1));

        Button addButton = button("+ ADD", ORANGE, WHITE);

        bottom.addView(addButton, new LinearLayout.LayoutParams(
                dp(105), dp(44)));

        addButton.setOnClickListener(v -> {

            Dish dish = new Dish(
                    item.id,
                    item.name,
                    item.description,
                    item.category,
                    IMAGE_BASE + item.image,
                    item.price,
                    true
            );

            CartManager.getInstance().add(dish);

            updateBasket();

            Toast.makeText(
                    this,
                    item.name + " added to basket",
                    Toast.LENGTH_SHORT
            ).show();
        });

        card.addView(bottom);

        return card;
    }

    private void createOrderOptions() {

        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(18), dp(25), dp(18), dp(25));
        section.setBackgroundColor(NAVY);

        TextView heading = text(
                "ORDER YOUR WAY",
                11, YELLOW, true);

        TextView title = text(
                "Voice or Text Order",
                24, WHITE, true);

        title.setTypeface(
                Typeface.create("serif", Typeface.BOLD));

        TextView description = text(
                "Tell us what you would like, or type "
                + "your order and send it to us.",
                14, Color.rgb(220, 225, 235), false);

        description.setPadding(0, dp(10), 0, dp(18));

        section.addView(heading);
        section.addView(title);
        section.addView(description);

        Button voiceOrder = button(
                "🎙  VOICE ORDER", YELLOW, NAVY);

        Button textOrder = button(
                "✉  TEXT ORDER", ORANGE, WHITE);

        section.addView(voiceOrder,
                new LinearLayout.LayoutParams(-1, dp(50)));

        LinearLayout.LayoutParams textParams =
                new LinearLayout.LayoutParams(-1, dp(50));

        textParams.topMargin = dp(12);

        section.addView(textOrder, textParams);

        voiceOrder.setOnClickListener(v -> startVoiceOrder());

        textOrder.setOnClickListener(v -> showTextOrderDialog());

        page.addView(section);
    }

    private void createBottomBasket() {

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(dp(18), dp(12), dp(18), dp(12));
        bottom.setBackgroundColor(ORANGE);

        basketLabel = text(
                "🛒  Basket • 0 items",
                15, WHITE, true);

        bottom.addView(basketLabel, new LinearLayout.LayoutParams(
                0, -2, 1));

        Button viewBasket = button(
                "VIEW BASKET", NAVY, WHITE);

        bottom.addView(viewBasket, new LinearLayout.LayoutParams(
                dp(140), dp(46)));

        viewBasket.setOnClickListener(v -> showBasket());

        page.addView(bottom);
    }

    private void updateBasket() {

        if (basketLabel == null) return;

        CartManager cart = CartManager.getInstance();

        basketLabel.setText(
                "🛒  Basket • "
                + cart.getItemCount()
                + " items • ₦"
                + formatPrice(cart.getTotal()));
    }

    private void showBasket() {

        CartManager cart = CartManager.getInstance();

        List<CartManager.CartItem> items = cart.getItems();

        if (items.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Your Basket")
                    .setMessage("Your basket is empty. Add a meal first.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        StringBuilder message = new StringBuilder();

        for (CartManager.CartItem item : items) {

            message.append(item.getDish().getName())
                    .append(" × ")
                    .append(item.getQuantity())
                    .append(" = ₦")
                    .append(formatPrice(
                            item.getDish().getPrice()
                            * item.getQuantity()))
                    .append("\n\n");
        }

        message.append("TOTAL: ₦")
                .append(formatPrice(cart.getTotal()));

        new AlertDialog.Builder(this)
                .setTitle("Your Basket")
                .setMessage(message.toString())
                .setNegativeButton("Continue Shopping", null)
                .setPositiveButton("Order on WhatsApp",
                        (dialog, which) -> {
                            sendBasketToWhatsApp();
                        })
                .show();
    }

    private void startVoiceSearch() {

        Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "en-NG");

        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Say the meal you want to search for");

        try {
            startActivityForResult(intent, 101);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Voice search is unavailable on this device.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void startVoiceOrder() {

        Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "en-NG");

        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak your Chicken & Co order");

        try {
            startActivityForResult(intent, 102);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Voice ordering is unavailable.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void showTextOrderDialog() {

        EditText input = new EditText(this);

        input.setHint(
                "Example: I want 2 chicken burgers and fries");

        input.setMinLines(3);
        input.setGravity(Gravity.TOP);
        input.setPadding(dp(15), dp(15), dp(15), dp(15));

        new AlertDialog.Builder(this)
                .setTitle("Text Your Order")
                .setMessage("Type the meals you would like:")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Send on WhatsApp",
                        (dialog, which) -> {

                            String order = input.getText()
                                    .toString().trim();

                            if (order.isEmpty()) {
                                Toast.makeText(
                                        this,
                                        "Please type your order.",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            openWhatsApp(order);
                        })
                .show();
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(
                requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) {
            return;
        }

        ArrayList<String> results =
                data.getStringArrayListExtra(
                        RecognizerIntent.EXTRA_RESULTS);

        if (results == null || results.isEmpty()) {
            return;
        }

        String spokenText = results.get(0);

        if (requestCode == 101) {

            if (searchInput != null) {
                searchInput.setText(spokenText);
            }

        } else if (requestCode == 102) {

            openWhatsApp(
                    "Hello Chicken & Co, I would like to place "
                    + "this voice-transcribed order:\n\n"
                    + spokenText);
        }
    }

    private void sendBasketToWhatsApp() {

        CartManager cart = CartManager.getInstance();

        StringBuilder order = new StringBuilder();

        order.append("Hello Chicken & Co!\n\n")
                .append("I would like to order:\n\n");

        for (CartManager.CartItem item : cart.getItems()) {

            order.append(item.getDish().getName())
                    .append(" × ")
                    .append(item.getQuantity())
                    .append("\n");
        }

        order.append("\nEstimated total: ₦")
                .append(formatPrice(cart.getTotal()));

        order.append("\n\nPlease confirm availability and final price.");

        openWhatsApp(order.toString());
    }

    private void openWhatsApp(String message) {

        try {
            String url = "https://wa.me/"
                    + WHATSAPP_NUMBER
                    + "?text="
                    + URLEncoder.encode(message, "UTF-8");

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url));

            startActivity(intent);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to open WhatsApp.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadImage(
            ImageView imageView,
            String imageUrl) {

        imageExecutor.execute(() -> {

            try {
                URL url = new URL(imageUrl);

                Bitmap bitmap = android.graphics.BitmapFactory
                        .decodeStream(
                                url.openConnection()
                                .getInputStream());

                if (bitmap != null) {
                    runOnUiThread(() ->
                            imageView.setImageBitmap(bitmap));
                }

            } catch (Exception ignored) {
                // Keep the image placeholder if loading fails.
            }
        });
    }

    private Button button(
            String value,
            int backgroundColor,
            int textColor) {

        Button button = new Button(this);

        button.setText(value);
        button.setTextSize(12);
        button.setTextColor(textColor);
        button.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD);

        button.setAllCaps(false);

        button.setBackground(
                background(backgroundColor, 30));

        return button;
    }

    private TextView text(
            String value,
            float size,
            int color,
            boolean bold) {

        TextView view = new TextView(this);

        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(
                    Typeface.DEFAULT,
                    Typeface.BOLD);
        }

        return view;
    }

    private GradientDrawable background(
            int color,
            int radius) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private String formatPrice(double price) {

        return String.format(
                Locale.US,
                "%,.0f",
                price);
    }

    private int dp(int value) {

        return (int) (
                value *
                getResources().getDisplayMetrics().density
                + 0.5f);
    }

    @Override
    protected void onDestroy() {

        imageExecutor.shutdownNow();

        super.onDestroy();
    }
}
