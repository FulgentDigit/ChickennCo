package com.chickennco.app;

import com.chickennco.app.R;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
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
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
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

    private final String WHATSAPP_NUMBER = "2349137282177";

    private FrameLayout root;
    private LinearLayout mainLayout;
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
    private TextView floatingBasketCount;

    private ExecutorService imageExecutor;

    private String selectedCategory = "All";

    private final ArrayList<Dish> menuItems = new ArrayList<>();
    private final ArrayList<Dish> basketItems = new ArrayList<>();

    private MediaRecorder recorder;
    private MediaPlayer player;
    private File voiceFile;

    private boolean isRecording = false;

    private static final int REQUEST_VOICE_SEARCH = 101;
    private static final int REQUEST_RECORD_AUDIO = 102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imageExecutor = Executors.newFixedThreadPool(4);

        buildScreen();
        loadLiveMenu();
    }

    // --------------------------------------------------
    // LOAD LIVE MENU
    // --------------------------------------------------

    private void loadLiveMenu() {

        if (dishesContainer != null) {
            dishesContainer.removeAllViews();

            TextView loading = text(
                    "Loading Chicken & Co menu...",
                    15, WHITE, true
            );

            loading.setGravity(Gravity.CENTER);
            loading.setPadding(0, dp(30), 0, dp(30));
            dishesContainer.addView(loading);
        }

        MenuApi.loadMenu(new MenuApi.Callback() {

            @Override
            public void onSuccess(List<Dish> dishes, String currency) {

                if (isFinishing()) return;

                menuItems.clear();
                menuItems.addAll(dishes);

                selectedCategory = "All";

                buildCategoryChips();
                buildSlidingAlbum();
                renderMenu();
            }

            @Override
            public void onError(String message) {

                if (isFinishing()) return;

                dishesContainer.removeAllViews();

                TextView error = text(
                        "Unable to load menu.\n\n"
                                + message
                                + "\n\nTAP HERE TO RETRY",
                        14, WHITE, true
                );

                error.setGravity(Gravity.CENTER);
                error.setPadding(dp(15), dp(30), dp(15), dp(30));
                error.setOnClickListener(v -> loadLiveMenu());

                dishesContainer.addView(error);

                Toast.makeText(
                        MenuActivity.this,
                        message,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    // --------------------------------------------------
    // SCREEN
    // --------------------------------------------------

    private void buildScreen() {

        root = new FrameLayout(this);
        root.setBackgroundColor(RED);
        setContentView(root);

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(RED);

        root.addView(mainLayout, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(false);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(12), dp(16), dp(18));

        scroll.addView(content);

        mainLayout.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1
        ));

        buildHeader();
        buildHero();
        buildSlidingAlbum();
        buildSearch();
        buildCategories();
        buildCustomOrder();
        buildMenuHeading();
        buildMenuList();
        buildBasketBar();
        buildBottomNavigation();
        buildFloatingButtons();
    }

    // --------------------------------------------------
    // HEADER
    // --------------------------------------------------

    private void buildHeader() {

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(5), 0, dp(15));

        TextView back = text("‹", 38, GOLD, true);
        back.setGravity(Gravity.CENTER);

        header.addView(back, new LinearLayout.LayoutParams(
                dp(38), dp(48)
        ));

        back.setOnClickListener(v -> finish());

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        header.addView(logo, new LinearLayout.LayoutParams(
                dp(48), dp(48)
        ));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(9), 0, 0, 0);

        brand.addView(text("CHICKEN & CO", 18, WHITE, true));
        brand.addView(text(
                "FLAVOUR THAT MAKES YOU SMILE",
                8, GOLD, true
        ));

        header.addView(brand, new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
        ));

        TextView basket = text("🛒", 22, RED, true);
        basket.setGravity(Gravity.CENTER);
        basket.setBackground(roundBackground(GOLD, 15));
        basket.setPadding(dp(11), dp(9), dp(11), dp(9));
        basket.setOnClickListener(v -> checkout());

        header.addView(basket);

        content.addView(header);
    }

    // --------------------------------------------------
    // HERO SECTION
    // --------------------------------------------------

    private void buildHero() {

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(20), dp(23), dp(20), dp(22));
        hero.setBackground(roundBackground(RED_LIGHT, 24));

        TextView welcome = text(
                "WELCOME TO CHICKEN & CO IJEBU ODE",
                12, GOLD, true
        );

        welcome.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );

        welcome.setLetterSpacing(0.06f);
        hero.addView(welcome);

        TextView heading = text(
                "Taste the joy.\nLove every bite!",
                33, WHITE, true
        );

        heading.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );

        heading.setLetterSpacing(-0.025f);
        heading.setLineSpacing(dp(2), 1f);
        heading.setPadding(0, dp(13), 0, dp(9));

        hero.addView(heading);

        TextView description = text(
                "Discover crispy chicken, mouth-watering burgers, "
                        + "delicious combos and refreshing drinks. "
                        + "Your next favourite meal is waiting!",
                13, CREAM, false
        );

        description.setTypeface(
                Typeface.create("sans-serif-medium", Typeface.NORMAL)
        );

        description.setLineSpacing(dp(3), 1f);
        hero.addView(description);

        TextView order = text(
                "EXPLORE THE MENU  →",
                12, RED, true
        );

        order.setGravity(Gravity.CENTER);
        order.setPadding(dp(18), dp(14), dp(18), dp(14));
        order.setBackground(roundBackground(GOLD, 14));

        LinearLayout.LayoutParams orderParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(48)
                );

        orderParams.topMargin = dp(18);
        hero.addView(order, orderParams);

        order.setOnClickListener(v -> {
            selectedCategory = "All";
            updateCategoryChips();
            renderMenu();
        });

        TextView fresh = text(
                "🍗  FRESHLY PREPARED  •  FULL OF FLAVOUR",
                9, GOLD, true
        );

        fresh.setPadding(0, dp(12), 0, 0);
        hero.addView(fresh);

        content.addView(hero);
    }

    // --------------------------------------------------
    // SLIDING FOOD ALBUM
    // --------------------------------------------------

    private void buildSlidingAlbum() {

        if (albumContainer == null) {

            LinearLayout section = new LinearLayout(this);
            section.setOrientation(LinearLayout.VERTICAL);

            TextView title = text(
                    "A taste of what's waiting",
                    21, WHITE, true
            );

            title.setTypeface(
                    Typeface.create("sans-serif-black", Typeface.BOLD)
            );

            title.setPadding(0, dp(22), 0, dp(4));
            section.addView(title);

            section.addView(text(
                    "Swipe through our favourites and tap a picture to expand it.",
                    11, CREAM, false
            ));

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
        }

        albumContainer.removeAllViews();

        int count = Math.min(8, menuItems.size());

        for (int i = 0; i < count; i++) {
            albumContainer.addView(createAlbumCard(menuItems.get(i)));
        }
    }

    private View createAlbumCard(Dish dish) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(8), dp(8), dp(8), dp(9));
        card.setBackground(roundBackground(WHITE, 16));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        dp(205),
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.rightMargin = dp(10);
        card.setLayoutParams(params);

        ImageView image = makeImage();

        card.addView(image, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(112)
        ));

        loadImage(image, dish.getImageUrl());
        image.setOnClickListener(v -> showExpandedImage(
                dish.getImageUrl(),
                dish.getName()
        ));

        TextView name = text(dish.getName(), 13, RED, true);
        name.setMaxLines(2);
        name.setPadding(dp(2), dp(7), dp(2), dp(2));
        card.addView(name);

        card.addView(text(
                "₦" + formatPrice(dish.getPrice()),
                15, BRIGHT_RED, true
        ));

        TextView add = text("＋ ADD", 10, WHITE, true);
        add.setGravity(Gravity.CENTER);
        add.setPadding(dp(8), dp(9), dp(8), dp(9));
        add.setBackground(roundBackground(BRIGHT_RED, 11));

        LinearLayout.LayoutParams addParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        addParams.topMargin = dp(7);
        card.addView(add, addParams);

        add.setOnClickListener(v -> addToBasket(dish));

        return card;
    }

    // --------------------------------------------------
    // SEARCH
    // --------------------------------------------------

    private void buildSearch() {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(13), dp(3), dp(8), dp(3));
        row.setBackground(roundBackground(WHITE, 16));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(54)
                );

        params.topMargin = dp(15);
        content.addView(row, params);

        TextView icon = text("⌕", 26, RED, true);
        icon.setGravity(Gravity.CENTER);

        row.addView(icon, new LinearLayout.LayoutParams(
                dp(30),
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setTextSize(13);
        searchInput.setTextColor(DARK);
        searchInput.setHintTextColor(MUTED);
        searchInput.setHint("Search your favourite food...");
        searchInput.setBackgroundColor(Color.TRANSPARENT);
        searchInput.setPadding(dp(5), 0, dp(5), 0);

        row.addView(searchInput, new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1
        ));

        TextView voice = text("🎤", 19, RED, true);
        voice.setGravity(Gravity.CENTER);
        voice.setPadding(dp(8), 0, dp(8), 0);
        row.addView(voice);

        voice.setOnClickListener(v -> startVoiceSearch());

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
                            android.text.Editable e) {}
                }
        );
    }

    // --------------------------------------------------
    // CATEGORIES
    // --------------------------------------------------

    private void buildCategories() {

        TextView heading = text(
                "Choose your craving",
                21, WHITE, true
        );

        heading.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );

        heading.setPadding(0, dp(22), 0, dp(12));
        content.addView(heading);

        HorizontalScrollView horizontal =
                new HorizontalScrollView(this);

        horizontal.setHorizontalScrollBarEnabled(false);

        categoryContainer = new LinearLayout(this);
        categoryContainer.setOrientation(LinearLayout.HORIZONTAL);

        horizontal.addView(categoryContainer);
        content.addView(horizontal);

        buildCategoryChips();
    }

    private void buildCategoryChips() {

        if (categoryContainer == null) return;

        categoryContainer.removeAllViews();

        Set<String> categories = new LinkedHashSet<>();
        categories.add("All");

        for (Dish dish : menuItems) {
            String category = dish.getCategory();

            if (category != null && !category.trim().isEmpty()) {
                categories.add(category);
            }
        }

        for (String category : categories) {

            boolean selected = selectedCategory.equals(category);

            TextView chip = text(
                    category,
                    11,
                    selected ? RED : WHITE,
                    true
            );

            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(14), dp(10), dp(14), dp(10));
            chip.setBackground(roundBackground(
                    selected ? GOLD : RED_LIGHT,
                    18
            ));

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            dp(42)
                    );

            params.rightMargin = dp(7);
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

        for (int i = 0; i < categoryContainer.getChildCount(); i++) {

            View view = categoryContainer.getChildAt(i);

            if (view instanceof TextView) {

                TextView chip = (TextView) view;

                boolean selected = chip.getText().toString()
                        .equals(selectedCategory);

                chip.setTextColor(selected ? RED : WHITE);
                chip.setBackground(roundBackground(
                        selected ? GOLD : RED_LIGHT,
                        18
                ));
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
                "Deliciously yours",
                22, WHITE, true
        );

        title.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );

        heading.addView(title, new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
        ));

        heading.addView(text("LIVE MENU • ₦", 9, GOLD, true));
        content.addView(heading);
    }

    private void buildMenuList() {

        dishesContainer = new LinearLayout(this);
        dishesContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(dishesContainer);
    }

    // --------------------------------------------------
    // RENDER MENU
    // --------------------------------------------------

    private void renderMenu() {

        if (dishesContainer == null) return;

        dishesContainer.removeAllViews();

        String query = searchInput == null
                ? ""
                : searchInput.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        ArrayList<Dish> filtered = new ArrayList<>();

        for (Dish dish : menuItems) {

            String name = safe(dish.getName()).toLowerCase(Locale.ROOT);
            String description = safe(dish.getDescription())
                    .toLowerCase(Locale.ROOT);
            String category = safe(dish.getCategory())
                    .toLowerCase(Locale.ROOT);

            boolean categoryMatch =
                    selectedCategory.equals("All")
                            || safe(dish.getCategory()).equals(selectedCategory);

            boolean searchMatch =
                    name.contains(query)
                            || description.contains(query)
                            || category.contains(query);

            if (categoryMatch && searchMatch) {
                filtered.add(dish);
            }
        }

        if (filtered.isEmpty()) {

            TextView empty = text(
                    menuItems.isEmpty()
                            ? "Menu is loading or unavailable. Tap to retry."
                            : "No meals found. Try another search.",
                    14, WHITE, false
            );

            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(10), dp(30), dp(10), dp(30));
            empty.setOnClickListener(v -> loadLiveMenu());
            dishesContainer.addView(empty);
            return;
        }

        for (int i = 0; i < filtered.size(); i += 2) {

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.TOP);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            rowParams.bottomMargin = dp(12);
            dishesContainer.addView(row, rowParams);

            Dish first = filtered.get(i);

            row.addView(createDishCard(first),
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    ));

            if (i + 1 < filtered.size()) {

                View gap = new View(this);

                row.addView(gap, new LinearLayout.LayoutParams(
                        dp(10), dp(1)
                ));

                Dish second = filtered.get(i + 1);

                row.addView(createDishCard(second),
                        new LinearLayout.LayoutParams(
                                0,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                1
                        ));

            } else {

                View spacer = new View(this);

                row.addView(spacer, new LinearLayout.LayoutParams(
                        0, dp(1), 1
                ));
            }
        }
    }

    // --------------------------------------------------
    // FOOD CARD
    // --------------------------------------------------

    private View createDishCard(Dish dish) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(8), dp(8), dp(8), dp(10));
        card.setBackground(roundBackground(WHITE, 18));

        ImageView image = makeImage();

        card.addView(image, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(125)
        ));

        loadImage(image, dish.getImageUrl());

        image.setOnClickListener(v -> showExpandedImage(
                dish.getImageUrl(),
                dish.getName()
        ));

        TextView category = text(
                "✦ " + safe(dish.getCategory()).toUpperCase(Locale.ROOT),
                8, BRIGHT_RED, true
        );

        category.setMaxLines(1);
        category.setPadding(dp(2), dp(8), dp(2), dp(2));
        card.addView(category);

        TextView name = text(safe(dish.getName()), 15, RED, true);
        name.setMaxLines(2);
        name.setMinLines(2);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        name.setPadding(dp(2), dp(2), dp(2), dp(4));
        card.addView(name);

        TextView description = text(
                safe(dish.getDescription()),
                10, MUTED, false
        );

        description.setMaxLines(3);
        description.setMinLines(2);
        description.setPadding(dp(2), 0, dp(2), dp(6));
        card.addView(description);

        TextView price = text(
                "₦" + formatPrice(dish.getPrice()),
                17, BRIGHT_RED, true
        );

        price.setMaxLines(1);
        card.addView(price);

        TextView favourite = text("☆ SAVE TO FAVOURITES", 9, RED, true);
        favourite.setGravity(Gravity.CENTER);
        favourite.setPadding(dp(5), dp(8), dp(5), dp(8));
        favourite.setBackground(roundBackground(CREAM, 10));
        LinearLayout.LayoutParams favParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        favParams.topMargin = dp(6);
        card.addView(favourite, favParams);
        favourite.setOnClickListener(v -> saveFavourite(dish));

        TextView add = text("＋ ADD TO BASKET", 9, WHITE, true);
        add.setGravity(Gravity.CENTER);
        add.setPadding(dp(5), dp(11), dp(5), dp(11));
        add.setBackground(roundBackground(BRIGHT_RED, 11));

        LinearLayout.LayoutParams addParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        addParams.topMargin = dp(8);
        card.addView(add, addParams);

        add.setOnClickListener(v -> addToBasket(dish));

        return card;
    }

    // --------------------------------------------------
    // EXPAND FOOD IMAGE WHEN TAPPED
    // --------------------------------------------------

    private void showExpandedImage(String imageUrl, String foodName) {

        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            Toast.makeText(this, "Image is not available.", Toast.LENGTH_SHORT).show();
            return;
        }

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(Color.BLACK);

        ImageView expanded = new ImageView(this);
        expanded.setScaleType(ImageView.ScaleType.FIT_CENTER);

        frame.addView(expanded, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        TextView close = text("✕", 25, WHITE, true);
        close.setGravity(Gravity.CENTER);
        close.setBackground(roundBackground(RED_LIGHT, 30));

        FrameLayout.LayoutParams closeParams =
                new FrameLayout.LayoutParams(dp(48), dp(48));

        closeParams.gravity = Gravity.TOP | Gravity.END;
        closeParams.setMargins(0, dp(20), dp(18), 0);
        frame.addView(close, closeParams);

        TextView caption = text(
                safe(foodName),
                16, WHITE, true
        );

        caption.setGravity(Gravity.CENTER);
        caption.setBackgroundColor(0x99000000);

        FrameLayout.LayoutParams captionParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(60),
                        Gravity.BOTTOM
                );

        frame.addView(caption, captionParams);

        close.setOnClickListener(v -> dialog.dismiss());
        expanded.setOnClickListener(v -> dialog.dismiss());

        dialog.setContentView(frame);

        Window window = dialog.getWindow();

        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
        }

        dialog.show();

        if (window != null) {
            window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
        }

        loadImage(expanded, imageUrl);
    }

    // --------------------------------------------------
    // IMAGE VIEW
    // --------------------------------------------------

    private ImageView makeImage() {

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(roundBackground(CREAM, 13));
        image.setClipToOutline(true);

        return image;
    }

    // --------------------------------------------------
    // IMAGE LOADER
    // --------------------------------------------------

    private void loadImage(ImageView image, String imageUrl) {

        if (imageUrl == null || imageUrl.trim().isEmpty()) return;
        if (imageExecutor == null || imageExecutor.isShutdown()) return;

        imageExecutor.execute(() -> {

            HttpURLConnection connection = null;
            Bitmap bitmap = null;

            try {

                URL url = new URL(imageUrl);

                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                connection.setInstanceFollowRedirects(true);
                connection.connect();

                bitmap = BitmapFactory.decodeStream(
                        connection.getInputStream()
                );

            } catch (Exception ignored) {

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

            final Bitmap result = bitmap;

            if (result != null && !isFinishing()) {
                runOnUiThread(() -> {
                    if (!isFinishing()) {
                        image.setImageBitmap(result);
                    }
                });
            }
        });
    }

    // --------------------------------------------------
    // ADD TO BASKET
    // --------------------------------------------------

    private void saveFavourite(Dish dish) {
        if (ApiClient.token(this).isEmpty()) {
            Toast.makeText(this, "Sign in to save favourites.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }
        try {
            org.json.JSONObject body = new org.json.JSONObject();
            body.put("product_id", dish.getId());
            new Thread(() -> {
                try {
                    ApiClient.request(this, "favorites.php", "POST", body, true);
                    runOnUiThread(() -> Toast.makeText(this, "Saved to favourites.", Toast.LENGTH_SHORT).show());
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();
        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void addToBasket(Dish dish) {

        if (dish.getId() <= 0) {

            Toast.makeText(
                    this,
                    "Invalid product ID. Please refresh the menu.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        CartManager.getInstance().add(dish);
        basketItems.add(dish);

        updateBasketBar();
        updateFloatingBasket();

        Toast.makeText(
                this,
                dish.getName() + " added to basket",
                Toast.LENGTH_SHORT
        ).show();
    }

    // --------------------------------------------------
    // CUSTOM ORDER PANEL
    // --------------------------------------------------

    private void buildCustomOrder() {

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(17), dp(18), dp(17), dp(18));
        panel.setBackground(roundBackground(WHITE, 22));

        LinearLayout.LayoutParams panelParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        panelParams.topMargin = dp(12);
        content.addView(panel, panelParams);

        TextView title = text("Create your own order", 21, RED, true);
        title.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        panel.addView(title);

        TextView intro = text(
                "Can't find exactly what you want? Tell us what "
                        + "you would like prepared.",
                12, MUTED, false
        );

        intro.setPadding(0, dp(5), 0, dp(13));
        panel.addView(intro);

        panel.addView(text("WRITE YOUR ORDER", 10, BRIGHT_RED, true));

        customOrderInput = new EditText(this);
        customOrderInput.setGravity(Gravity.TOP | Gravity.START);
        customOrderInput.setTextSize(13);
        customOrderInput.setTextColor(DARK);
        customOrderInput.setHintTextColor(MUTED);
        customOrderInput.setHint("Describe your custom food order...");
        customOrderInput.setMinLines(4);
        customOrderInput.setPadding(dp(12), dp(12), dp(12), dp(12));
        customOrderInput.setBackground(roundBackground(CREAM, 13));

        LinearLayout.LayoutParams inputParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(125)
                );

        inputParams.topMargin = dp(8);
        panel.addView(customOrderInput, inputParams);

        TextView sendText = text("SEND CUSTOM ORDER  →", 11, WHITE, true);
        sendText.setGravity(Gravity.CENTER);
        sendText.setPadding(dp(12), dp(14), dp(12), dp(14));
        sendText.setBackground(roundBackground(GREEN, 13));

        LinearLayout.LayoutParams sendParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        sendParams.topMargin = dp(10);
        panel.addView(sendText, sendParams);
        sendText.setOnClickListener(v -> sendCustomTextOrder());

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(235, 225, 220));

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        dividerParams.topMargin = dp(18);
        dividerParams.bottomMargin = dp(15);
        panel.addView(divider, dividerParams);

        panel.addView(text("RECORD A VOICE NOTE", 10, BRIGHT_RED, true));
        panel.addView(text(
                "Speak naturally and tell us what you would like.",
                12, MUTED, false
        ));

        recordingStatus = text(
                "No voice note recorded yet.",
                11, MUTED, false
        );

        recordingStatus.setPadding(0, dp(10), 0, dp(10));
        panel.addView(recordingStatus);

        LinearLayout voiceButtons = new LinearLayout(this);
        voiceButtons.setOrientation(LinearLayout.HORIZONTAL);
        panel.addView(voiceButtons);

        recordButton = text("● RECORD", 11, WHITE, true);
        recordButton.setGravity(Gravity.CENTER);
        recordButton.setPadding(dp(13), dp(13), dp(13), dp(13));
        recordButton.setBackground(roundBackground(BRIGHT_RED, 12));

        voiceButtons.addView(recordButton,
                new LinearLayout.LayoutParams(0, dp(46), 1));

        playButton = text("▶ PLAY", 11, RED, true);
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
                10, WHITE, true
        );

        sendVoice.setGravity(Gravity.CENTER);
        sendVoice.setPadding(dp(12), dp(14), dp(12), dp(14));
        sendVoice.setBackground(roundBackground(GREEN, 13));

        LinearLayout.LayoutParams voiceSendParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        voiceSendParams.topMargin = dp(11);
        panel.addView(sendVoice, voiceSendParams);
        sendVoice.setOnClickListener(v -> sendVoiceNote());
    }

    private void sendCustomTextOrder() {

        String order = customOrderInput.getText().toString().trim();

        if (order.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please describe the food you want.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String message = "Hello Chicken & Co!\n\n"
                + "*CUSTOM FOOD ORDER*\n\n"
                + order
                + "\n\nPlease let me know the price "
                + "and availability. Thank you!";

        openWhatsAppText(message);
    }

    // --------------------------------------------------
    // AUDIO PERMISSION
    // --------------------------------------------------

    private void requestRecordingPermission() {

        if (Build.VERSION.SDK_INT >= 23
                && ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
        ) != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    REQUEST_RECORD_AUDIO
            );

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
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == REQUEST_RECORD_AUDIO) {

            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                startRecording();

            } else {

                Toast.makeText(
                        this,
                        "Microphone permission is needed to record.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    // --------------------------------------------------
    // RECORD AUDIO
    // --------------------------------------------------

    private void startRecording() {

        try {

            if (player != null) {
                player.release();
                player = null;
            }

            voiceFile = new File(
                    getCacheDir(),
                    "chickennco_voice_order.m4a"
            );

            if (voiceFile.exists()) voiceFile.delete();

            if (Build.VERSION.SDK_INT >= 31) {
                recorder = new MediaRecorder(this);
            } else {
                recorder = new MediaRecorder();
            }

            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setAudioEncodingBitRate(96000);
            recorder.setAudioSamplingRate(44100);
            recorder.setOutputFile(voiceFile.getAbsolutePath());

            recorder.prepare();
            recorder.start();

            isRecording = true;
            recordButton.setText("■ STOP RECORDING");
            recordingStatus.setText("Recording in progress... Speak now.");

        } catch (Exception e) {

            isRecording = false;
            releaseRecorder();

            Toast.makeText(
                    this,
                    "Unable to start recording. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void stopRecording() {

        if (recorder == null) return;

        try {

            recorder.stop();

            recordingStatus.setText(
                    "Voice note ready. You can play or send it."
            );

            Toast.makeText(
                    this,
                    "Voice note saved",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            if (voiceFile != null && voiceFile.exists()) {
                voiceFile.delete();
            }

            recordingStatus.setText(
                    "Recording was too short. Please record again."
            );

        } finally {

            releaseRecorder();
            isRecording = false;
            recordButton.setText("● RECORD");
        }
    }

    private void releaseRecorder() {

        if (recorder != null) {
            try {
                recorder.release();
            } catch (Exception ignored) {}
            recorder = null;
        }
    }

    // --------------------------------------------------
    // PLAY AUDIO
    // --------------------------------------------------

    private void playVoiceNote() {

        if (isRecording) {
            Toast.makeText(
                    this,
                    "Stop recording before playing.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (voiceFile == null || !voiceFile.exists()) {
            Toast.makeText(
                    this,
                    "Please record a voice note first.",
                    Toast.LENGTH_SHORT
            ).show();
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
                playButton.setText("▶ PLAY");
            });

            player.prepare();
            player.start();
            playButton.setText("▶ PLAYING");

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to play this recording.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // --------------------------------------------------
    // SEND VOICE NOTE
    // --------------------------------------------------

    private void sendVoiceNote() {

        if (isRecording) {
            Toast.makeText(
                    this,
                    "Stop recording before sending.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (voiceFile == null || !voiceFile.exists()) {
            Toast.makeText(
                    this,
                    "Please record your voice note first.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        try {

            Uri audioUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    voiceFile
            );

            String note = customOrderInput == null
                    ? ""
                    : customOrderInput.getText().toString().trim();

            String message = "Hello Chicken & Co! I am sending my voice "
                    + "note for a custom food order.\n\n"
                    + (note.isEmpty()
                    ? "Please listen to my voice note."
                    : "My written instructions:\n" + note);

            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("audio/mp4");
            share.putExtra(Intent.EXTRA_STREAM, audioUri);
            share.putExtra(Intent.EXTRA_TEXT, message);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            share.setPackage("com.whatsapp");

            try {
                startActivity(share);
            } catch (Exception e) {
                share.setPackage(null);
                startActivity(Intent.createChooser(
                        share,
                        "Send voice order"
                ));
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to share the voice note.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // --------------------------------------------------
    // BASKET BAR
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
                        dp(68)
                );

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
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                ));

        details.addView(text(
                "YOUR BASKET • " + count + " ITEM(S)",
                10, GOLD, true
        ));

        TextView totalText = text(
                "₦" + formatPrice(total),
                21, WHITE, true
        );

        totalText.setPadding(0, dp(3), 0, 0);
        details.addView(totalText);

        TextView checkout = text("CHECKOUT →", 11, WHITE, true);
        checkout.setGravity(Gravity.CENTER);
        checkout.setPadding(dp(14), dp(13), dp(14), dp(13));
        checkout.setBackground(roundBackground(BRIGHT_RED, 13));

        basketBar.addView(checkout);
        checkout.setOnClickListener(v -> checkout());
    }

    // --------------------------------------------------
    // FLOATING WHATSAPP AND BASKET BUTTONS
    // --------------------------------------------------

    private void buildFloatingButtons() {

        LinearLayout floating = new LinearLayout(this);
        floating.setOrientation(LinearLayout.VERTICAL);
        floating.setGravity(Gravity.CENTER);
        floating.setPadding(dp(5), dp(5), dp(5), dp(5));

        FrameLayout.LayoutParams floatingParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        floatingParams.gravity = Gravity.BOTTOM | Gravity.END;
        floatingParams.setMargins(0, 0, dp(13), dp(82));

        root.addView(floating, floatingParams);

        TextView whatsapp = text("☎", 23, WHITE, true);
        whatsapp.setGravity(Gravity.CENTER);
        whatsapp.setBackground(roundBackground(GREEN, 50));
        whatsapp.setElevation(dp(8));

        LinearLayout.LayoutParams whatsappParams =
                new LinearLayout.LayoutParams(dp(56), dp(56));

        whatsappParams.bottomMargin = dp(10);
        floating.addView(whatsapp, whatsappParams);

        whatsapp.setOnClickListener(v -> openWhatsAppText(
                "Hello Chicken & Co! I would like to make an enquiry."
        ));

        FrameLayout basketFrame = new FrameLayout(this);
        basketFrame.setBackground(roundBackground(BRIGHT_RED, 50));
        basketFrame.setElevation(dp(8));

        floating.addView(basketFrame,
                new LinearLayout.LayoutParams(dp(56), dp(56)));

        TextView basketIcon = text("🛒", 23, WHITE, true);
        basketIcon.setGravity(Gravity.CENTER);

        basketFrame.addView(basketIcon,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                ));

        floatingBasketCount = text("0", 10, RED, true);
        floatingBasketCount.setGravity(Gravity.CENTER);
        floatingBasketCount.setBackground(roundBackground(GOLD, 30));

        FrameLayout.LayoutParams countParams =
                new FrameLayout.LayoutParams(dp(21), dp(21));

        countParams.gravity = Gravity.TOP | Gravity.END;
        basketFrame.addView(floatingBasketCount, countParams);

        basketFrame.setOnClickListener(v -> checkout());

        updateFloatingBasket();
    }

    private void updateFloatingBasket() {

        if (floatingBasketCount != null) {
            floatingBasketCount.setText(
                    String.valueOf(
                            CartManager.getInstance().getItemCount()
                    )
            );
        }
    }

    // --------------------------------------------------
    // CHECKOUT
    // --------------------------------------------------

    private void checkout() {

        int count = CartManager.getInstance().getItemCount();

        if (count <= 0) {
            Toast.makeText(
                    this,
                    "Your basket is empty. Add a meal first.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        Intent intent = new Intent(this, CheckoutActivity.class);
        startActivity(intent);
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

        mainLayout.addView(nav,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(68)
                ));

        addNavButton(nav, "⌂", "HOME", false, () -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        addNavButton(nav, "☰", "MENU", true, () -> {
            selectedCategory = "All";

            if (searchInput != null) {
                searchInput.setText("");
            }

            updateCategoryChips();
            renderMenu();
        });

        addNavButton(nav, "🛒", "BASKET", false, this::checkout);

        addNavButton(nav, "●", "ABOUT", false, () -> {
            startActivity(new Intent(this, AboutActivity.class));
        });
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
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1
                ));

        TextView iconView = text(
                icon, 21, selected ? BRIGHT_RED : RED, true
        );

        iconView.setGravity(Gravity.CENTER);
        item.addView(iconView);

        TextView labelView = text(
                label, 9, selected ? BRIGHT_RED : MUTED, true
        );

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
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault()
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Say the food you want to search for"
        );

        try {
            startActivityForResult(intent, REQUEST_VOICE_SEARCH);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Voice search is not available.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_VOICE_SEARCH
                && resultCode == RESULT_OK
                && data != null) {

            ArrayList<String> results =
                    data.getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS
                    );

            if (results != null
                    && !results.isEmpty()
                    && searchInput != null) {

                searchInput.setText(results.get(0));
            }
        }
    }

    // --------------------------------------------------
    // WHATSAPP
    // --------------------------------------------------

    private void openWhatsAppText(String message) {

        String url = "https://wa.me/"
                + WHATSAPP_NUMBER
                + "?text="
                + Uri.encode(message);

        try {
            startActivity(new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
            ));
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Unable to open WhatsApp.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // --------------------------------------------------
    // UI HELPERS
    // --------------------------------------------------

    private TextView text(
            String value,
            int size,
            int color,
            boolean bold) {

        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        view.setTypeface(Typeface.create(
                "sans-serif",
                bold ? Typeface.BOLD : Typeface.NORMAL
        ));

        return view;
    }

    private GradientDrawable roundBackground(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(float value) {

        return (int) (
                value * getResources().getDisplayMetrics().density
        );
    }

    private String formatPrice(double value) {

        return String.format(Locale.US, "%,.0f", value);
    }

    private String safe(String value) {

        return value == null ? "" : value;
    }

    // --------------------------------------------------
    // CLEANUP
    // --------------------------------------------------

    @Override
    protected void onDestroy() {

        if (isRecording) {
            try {
                if (recorder != null) recorder.stop();
            } catch (Exception ignored) {}
        }

        releaseRecorder();

        if (player != null) {
            try {
                player.release();
            } catch (Exception ignored) {}
            player = null;
        }

        if (imageExecutor != null) {
            imageExecutor.shutdownNow();
        }

        super.onDestroy();
    }
}
