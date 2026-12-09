package com.fulgentbridge.chickennco;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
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

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.net.URL;
import java.net.HttpURLConnection;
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
    private LinearLayout albumContainer;

    private EditText searchInput;
    private EditText customOrderInput;

    private TextView recordingStatus;
    private TextView recordButton;
    private TextView playButton;

    private ExecutorService imageExecutor;

    private String selectedCategory = "All";

    private final ArrayList<DishItem> menuItems =
            new ArrayList<>();

    private final ArrayList<DishItem> basketItems =
            new ArrayList<>();

    private MediaRecorder recorder;
    private MediaPlayer player;
    private File voiceFile;

    private boolean isRecording = false;
    private boolean isPlaying = false;

    private static final int REQUEST_VOICE_SEARCH = 101;
    private static final int REQUEST_RECORD_AUDIO = 102;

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
                "A generous meal for sharing.",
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
                "Golden crispy fries.",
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
                "A special flavour-packed meal.",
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
    // SCREEN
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
        scroll.setVerticalScrollBarEnabled(false);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(12), dp(16), dp(20));

        scroll.addView(content);

        root.addView(scroll,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0, 1));

        buildHeader();
        buildHero();
        buildSlidingAlbum();
        buildSearch();
        buildCategories();
        buildMenuHeading();
        buildMenuList();
        buildCustomOrder();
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

        brand.addView(text("CHICKEN & CO", 18, WHITE, true));
        brand.addView(text(
                "FLAVOUR THAT MAKES YOU SMILE", 8, GOLD, true));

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

        hero.addView(text(
                "WELCOME TO CHICKEN & CO", 10, GOLD, true));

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

        TextView order = text(
                "EXPLORE THE MENU  →", 12, RED, true);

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
    // SLIDING FOOD PHOTO ALBUM
    // --------------------------------------------------

    private void buildSlidingAlbum() {

        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);

        TextView title = text(
                "A taste of what's waiting", 21, WHITE, true);

        title.setTypeface(
                Typeface.create("casual", Typeface.BOLD));

        title.setPadding(0, dp(22), 0, dp(4));

        section.addView(title);

        section.addView(text(
                "Swipe through our favourites and add directly.",
                11, CREAM, false));

        HorizontalScrollView slider =
                new HorizontalScrollView(this);

        slider.setHorizontalScrollBarEnabled(false);
        slider.setOverScrollMode(View.OVER_SCROLL_NEVER);

        albumContainer = new LinearLayout(this);
        albumContainer.setOrientation(LinearLayout.HORIZONTAL);
        albumContainer.setPadding(0, dp(13), 0, dp(5));

        slider.addView(albumContainer);

        section.addView(slider);

        content.addView(section);

        int albumCount = Math.min(10, menuItems.size());

        for (int i = 0; i < albumCount; i++) {
            albumContainer.addView(
                    createAlbumCard(menuItems.get(i)));
        }
    }

    private View createAlbumCard(DishItem item) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(9), dp(9), dp(9), dp(10));
        card.setBackground(roundBackground(WHITE, 18));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(dp(230),
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        params.rightMargin = dp(12);
        card.setLayoutParams(params);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(roundBackground(CREAM, 13));
        image.setClipToOutline(true);

        card.addView(image,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(135)));

        loadImage(image, IMAGE_BASE + item.image);

        TextView name = text(item.name, 15, RED, true);
        name.setPadding(dp(2), dp(9), dp(2), dp(3));
        card.addView(name);

        TextView price = text(
                "₦" + formatPrice(item.price),
                17, BRIGHT_RED, true);

        card.addView(price);

        TextView add = text(
                "＋ ADD TO BASKET", 10, WHITE, true);

        add.setGravity(Gravity.CENTER);
        add.setPadding(dp(10), dp(11), dp(10), dp(11));
        add.setBackground(roundBackground(BRIGHT_RED, 12));

        LinearLayout.LayoutParams addParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        addParams.topMargin = dp(9);

        card.addView(add, addParams);

        add.setOnClickListener(v -> addToBasket(item));

        return card;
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

        params.topMargin = dp(15);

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

        TextView heading = text(
                "Choose your craving", 21, WHITE, true);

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

        TextView title = text(
                "Deliciously yours", 22, WHITE, true);

        title.setTypeface(
                Typeface.create("casual", Typeface.BOLD));

        heading.addView(title,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        heading.addView(text(
                "ESTIMATED PRICES", 9, GOLD, true));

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

        priceColumn.addView(text("PRICE", 9, MUTED, true));

        TextView price = text(
                "₦" + formatPrice(item.price),
                22, BRIGHT_RED, true);

        price.setTypeface(
                Typeface.create("sans-serif-condensed", Typeface.BOLD));

        priceColumn.addView(price);

        TextView add = text(
                "＋ ADD TO BASKET", 11, WHITE, true);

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
    // CUSTOM ORDER TEXT PAD AND VOICE NOTE
    // --------------------------------------------------

    private void buildCustomOrder() {

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(17), dp(18), dp(17), dp(18));
        panel.setBackground(roundBackground(WHITE, 22));

        LinearLayout.LayoutParams panelParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        panelParams.topMargin = dp(12);

        content.addView(panel, panelParams);

        TextView title = text(
                "Create your own order", 21, RED, true);

        title.setTypeface(
                Typeface.create("casual", Typeface.BOLD));

        panel.addView(title);

        TextView intro = text(
                "Can't find exactly what you want? Tell us what "
                        + "you would like prepared.",
                12, MUTED, false);

        intro.setPadding(0, dp(5), 0, dp(13));

        panel.addView(intro);

        TextView textLabel = text(
                "WRITE YOUR ORDER", 10, BRIGHT_RED, true);

        panel.addView(textLabel);

        customOrderInput = new EditText(this);
        customOrderInput.setGravity(Gravity.TOP | Gravity.START);
        customOrderInput.setTextSize(13);
        customOrderInput.setTextColor(DARK);
        customOrderInput.setHintTextColor(MUTED);
        customOrderInput.setHint(
                "Example: I want a large roasted chicken, "
                        + "fried rice, extra sauce and two drinks...");
        customOrderInput.setMinLines(4);
        customOrderInput.setPadding(
                dp(12), dp(12), dp(12), dp(12));

        customOrderInput.setBackground(roundBackground(CREAM, 13));

        LinearLayout.LayoutParams inputParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(125));

        inputParams.topMargin = dp(8);

        panel.addView(customOrderInput, inputParams);

        TextView sendText = text(
                "SEND CUSTOM ORDER  →", 11, WHITE, true);

        sendText.setGravity(Gravity.CENTER);
        sendText.setPadding(dp(12), dp(14), dp(12), dp(14));
        sendText.setBackground(roundBackground(GREEN, 13));

        LinearLayout.LayoutParams sendParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        sendParams.topMargin = dp(10);

        panel.addView(sendText, sendParams);

        sendText.setOnClickListener(v -> sendCustomTextOrder());

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(235, 225, 220));

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1));

        dividerParams.topMargin = dp(18);
        dividerParams.bottomMargin = dp(15);

        panel.addView(divider, dividerParams);

        panel.addView(text(
                "RECORD A VOICE NOTE", 10, BRIGHT_RED, true));

        panel.addView(text(
                "Speak naturally and tell us what you would like.",
                12, MUTED, false));

        recordingStatus = text(
                "No voice note recorded yet.",
                11, MUTED, false);

        recordingStatus.setPadding(0, dp(10), 0, dp(10));

        panel.addView(recordingStatus);

        LinearLayout voiceButtons = new LinearLayout(this);
        voiceButtons.setOrientation(LinearLayout.HORIZONTAL);
        voiceButtons.setGravity(Gravity.CENTER_VERTICAL);

        panel.addView(voiceButtons);

        recordButton = text(
                "● RECORD", 11, WHITE, true);

        recordButton.setGravity(Gravity.CENTER);
        recordButton.setPadding(dp(13), dp(13), dp(13), dp(13));
        recordButton.setBackground(roundBackground(BRIGHT_RED, 12));

        voiceButtons.addView(recordButton,
                new LinearLayout.LayoutParams(0,
                        dp(46), 1));

        playButton = text(
                "▶ PLAY", 11, RED, true);

        playButton.setGravity(Gravity.CENTER);
        playButton.setPadding(dp(13), dp(13), dp(13), dp(13));
        playButton.setBackground(roundBackground(GOLD, 12));

        LinearLayout.LayoutParams playParams =
                new LinearLayout.LayoutParams(0, dp(46), 1);

        playParams.leftMargin = dp(8);

        voiceButtons.addView(playButton, playParams);

        recordButton.setOnClickListener(v -> {
            if (isRecording) {
                stopRecording();
            } else {
                requestRecordingPermission();
            }
        });

        playButton.setOnClickListener(v -> playVoiceNote());

        TextView sendVoice = text(
                "SEND VOICE NOTE THROUGH WHATSAPP  →",
                10, WHITE, true);

        sendVoice.setGravity(Gravity.CENTER);
        sendVoice.setPadding(dp(12), dp(14), dp(12), dp(14));
        sendVoice.setBackground(roundBackground(GREEN, 13));

        LinearLayout.LayoutParams voiceSendParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        voiceSendParams.topMargin = dp(11);

        panel.addView(sendVoice, voiceSendParams);

        sendVoice.setOnClickListener(v -> sendVoiceNote());
    }

    private void sendCustomTextOrder() {

        String order = customOrderInput.getText()
                .toString().trim();

        if (order.isEmpty()) {
            Toast.makeText(this,
                    "Please describe the food you want.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String message =
                "Hello Chicken & Co!\n\n"
                        + "*CUSTOM FOOD ORDER*\n\n"
                        + order
                        + "\n\nPlease let me know the price "
                        + "and availability. Thank you!";

        openWhatsAppText(message);
    }

    // --------------------------------------------------
    // VOICE RECORDING
    // --------------------------------------------------

    private void requestRecordingPermission() {

        if (Build.VERSION.SDK_INT >= 23
                && ContextCompat.checkSelfPermission(
                this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    REQUEST_RECORD_AUDIO);

            return;
        }

        startRecording();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == REQUEST_RECORD_AUDIO) {

            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                startRecording();

            } else {
                Toast.makeText(this,
                        "Microphone permission is needed to record.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void startRecording() {

        try {

            if (player != null) {
                player.release();
                player = null;
            }

            voiceFile = new File(
                    getCacheDir(),
                    "chickennco_voice_order.m4a");

            if (voiceFile.exists()) {
                voiceFile.delete();
            }

            recorder = new MediaRecorder();

            recorder.setAudioSource(
                    MediaRecorder.AudioSource.MIC);

            recorder.setOutputFormat(
                    MediaRecorder.OutputFormat.MPEG_4);

            recorder.setAudioEncoder(
                    MediaRecorder.AudioEncoder.AAC);

            recorder.setAudioEncodingBitRate(96000);
            recorder.setAudioSamplingRate(44100);
            recorder.setOutputFile(voiceFile.getAbsolutePath());

            recorder.prepare();
            recorder.start();

            isRecording = true;

            recordButton.setText("■ STOP RECORDING");
            recordingStatus.setText(
                    "Recording in progress... Speak now.");

            Toast.makeText(this,
                    "Recording started",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {

            isRecording = false;

            if (recorder != null) {
                try {
                    recorder.release();
                } catch (Exception ignored) {
                }
                recorder = null;
            }

            Toast.makeText(this,
                    "Unable to start recording. Please try again.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void stopRecording() {

        if (recorder == null) return;

        try {

            recorder.stop();

            recordingStatus.setText(
                    "Voice note ready. You can play or send it.");

            Toast.makeText(this,
                    "Voice note saved",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {

            if (voiceFile != null && voiceFile.exists()) {
                voiceFile.delete();
            }

            recordingStatus.setText(
                    "Recording was too short. Please record again.");

        } finally {

            try {
                recorder.release();
            } catch (Exception ignored) {
            }

            recorder = null;
            isRecording = false;

            recordButton.setText("● RECORD");
        }
    }

    private void playVoiceNote() {

        if (isRecording) {
            Toast.makeText(this,
                    "Stop recording before playing.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (voiceFile == null || !voiceFile.exists()) {
            Toast.makeText(this,
                    "Please record a voice note first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {

            if (player != null) {
                player.release();
                player = null;
            }

            player = new MediaPlayer();
            player.setDataSource(voiceFile.getAbsolutePath());

            player.setOnCompletionListener(mp -> {
                mp.release();
                player = null;
                isPlaying = false;
                playButton.setText("▶ PLAY");
            });

            player.prepare();
            player.start();

            isPlaying = true;
            playButton.setText("▶ PLAYING");

        } catch (Exception e) {

            Toast.makeText(this,
                    "Unable to play this recording.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void sendVoiceNote() {

        if (isRecording) {
            Toast.makeText(this,
                    "Stop recording before sending.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (voiceFile == null || !voiceFile.exists()) {
            Toast.makeText(this,
                    "Please record your voice note first.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        try {

            Uri audioUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    voiceFile);

            String note = customOrderInput == null
                    ? ""
                    : customOrderInput.getText().toString().trim();

            String message =
                    "Hello Chicken & Co! I am sending my voice "
                            + "note for a custom food order.\n\n"
                            + (note.isEmpty()
                            ? "Please listen to my voice note."
                            : "My written instructions:\n" + note);

            Intent share = new Intent(Intent.ACTION_SEND);

            share.setType("audio/mp4");
            share.putExtra(Intent.EXTRA_STREAM, audioUri);
            share.putExtra(Intent.EXTRA_TEXT, message);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            try {
                share.setPackage("com.whatsapp");
                startActivity(share);
            } catch (Exception e) {
                share.setPackage(null);
                startActivity(Intent.createChooser(
                        share, "Send voice order"));
            }

        } catch (Exception e) {

            Toast.makeText(this,
                    "Unable to share the voice note.",
                    Toast.LENGTH_LONG).show();
        }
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

        details.addView(text(
                "YOUR BASKET  •  " + count + " ITEM(S)",
                10, GOLD, true));

        TextView totalText = text(
                "₦" + formatPrice(total),
                21, WHITE, true);

        totalText.setPadding(0, dp(3), 0, 0);
        details.addView(totalText);

        TextView checkout = text(
                "CHECKOUT  →", 11, WHITE, true);

        checkout.setGravity(Gravity.CENTER);
        checkout.setPadding(dp(14), dp(13), dp(14), dp(13));
        checkout.setBackground(roundBackground(BRIGHT_RED, 13));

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

        openWhatsAppText(message.toString());
    }

    private void openWhatsAppText(String message) {

        String url = "https://wa.me/"
                + WHATSAPP_NUMBER
                + "?text="
                + Uri.encode(message);

        try {

            startActivity(new Intent(
                    Intent.ACTION_VIEW, Uri.parse(url)));

        } catch (Exception e) {

            Toast.makeText(this,
                    "Unable to open WhatsApp.",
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

        addNavButton(nav, "⌂", "HOME", false, () -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        addNavButton(nav, "☰", "MENU", true, () -> {
            selectedCategory = "All";
            searchInput.setText("");
            updateCategoryChips();
            renderMenu();
        });

        addNavButton(nav, "🛒", "BASKET", false, this::checkout);

        addNavButton(nav, "●", "ABOUT", false, () ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    private void addNavButton(
            LinearLayout nav,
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
            startActivityForResult(intent, REQUEST_VOICE_SEARCH);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Voice search is not available.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_VOICE_SEARCH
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

            HttpURLConnection connection = null;

            try {

                URL url = new URL(imageUrl);

                connection = (HttpURLConnection)
                        url.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                connection.setInstanceFollowRedirects(true);

                connection.connect();

                Bitmap bitmap = BitmapFactory.decodeStream(
                        connection.getInputStream());

                if (bitmap != null && !isFinishing()) {

                    runOnUiThread(() -> {
                        if (!isFinishing()) {
                            image.setImageBitmap(bitmap);
                        }
                    });
                }

            } catch (Exception ignored) {

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // --------------------------------------------------
    // UI HELPERS
    // --------------------------------------------------

    private TextView text(
            String value, int size, int color, boolean bold) {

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

    // --------------------------------------------------
    // CLEANUP
    // --------------------------------------------------

    @Override
    protected void onDestroy() {

        if (isRecording) {
            try {
                recorder.stop();
            } catch (Exception ignored) {
            }
        }

        if (recorder != null) {
            try {
                recorder.release();
            } catch (Exception ignored) {
            }
            recorder = null;
        }

        if (player != null) {
            try {
                player.release();
            } catch (Exception ignored) {
            }
            player = null;
        }

        if (imageExecutor != null) {
            imageExecutor.shutdownNow();
        }

        super.onDestroy();
    }
}
