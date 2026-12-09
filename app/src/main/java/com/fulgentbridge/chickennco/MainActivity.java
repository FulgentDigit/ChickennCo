package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URL;
import java.net.HttpURLConnection;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    // CHICKEN & CO PREMIUM COLOURS
    private final int RED = Color.rgb(72, 5, 16);
    private final int RED_LIGHT = Color.rgb(125, 15, 30);
    private final int BRIGHT_RED = Color.rgb(220, 35, 50);
    private final int GOLD = Color.rgb(255, 190, 45);
    private final int WHITE = Color.WHITE;
    private final int CREAM = Color.rgb(255, 247, 241);
    private final int TEXT = Color.rgb(45, 32, 35);
    private final int MUTED = Color.rgb(130, 115, 118);
    private final int LIGHT_RED = Color.rgb(255, 235, 237);

    private LinearLayout root;
    private LinearLayout content;

    private ExecutorService imageExecutor;

    private final Handler marqueeHandler =
            new Handler(Looper.getMainLooper());

    private HorizontalScrollView marqueeScroll;
    private Runnable marqueeRunnable;

    private final String MENU_IMAGES =
            "https://uhd.com.ng/chickennco/upload/menu/";

    private static class FeaturedDish {
        String name;
        String description;
        String category;
        String image;
        double price;

        FeaturedDish(String name, String description,
                     String category, String image, double price) {
            this.name = name;
            this.description = description;
            this.category = category;
            this.image = image;
            this.price = price;
        }
    }

    private final FeaturedDish[] featuredDishes = {
            new FeaturedDish(
                    "Classic Fried Chicken",
                    "Crispy outside, tender and juicy inside.",
                    "CHICKEN FAVOURITE",
                    "images(2).jpg",
                    8500
            ),
            new FeaturedDish(
                    "Chicken & Chips",
                    "Golden fries with delicious crispy chicken.",
                    "SIGNATURE COMBO",
                    "images(4).jpg",
                    9500
            ),
            new FeaturedDish(
                    "Grilled Chicken",
                    "Smoky grilled goodness with signature flavour.",
                    "GRILL SPECIAL",
                    "images(6).jpg",
                    10000
            ),
            new FeaturedDish(
                    "Spicy Chicken Wings",
                    "A fiery, flavour-packed irresistible treat.",
                    "SPICY FAVOURITE",
                    "images(9).jpg",
                    7500
            ),
            new FeaturedDish(
                    "Chicken Burger",
                    "A delicious burger packed with flavour.",
                    "BURGER SPECIAL",
                    "images(10).jpg",
                    6500
            ),
            new FeaturedDish(
                    "Family Chicken Bucket",
                    "A generous treat made for sharing.",
                    "FAMILY COMBO",
                    "images(12).jpg",
                    25000
            )
    };

    private final String[] showcaseImages = {
            "images(2).jpg",
            "images(4).jpg",
            "images(6).jpg",
            "images(9).jpg",
            "images(10).jpg",
            "images(12).jpg"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imageExecutor = Executors.newFixedThreadPool(5);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(RED);

        setContentView(root);

        buildHomepage();
    }

    // --------------------------------------------------
    // MAIN HOMEPAGE
    // --------------------------------------------------

    private void buildHomepage() {
        stopMarquee();

        root.removeAllViews();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(false);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setBackgroundColor(RED);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(RED);

        scrollView.addView(content);

        root.addView(scrollView,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0, 1));

        // Full-width image heading
        buildHero();

        buildMenuIntro();
        buildFeaturedSection();
        buildPromoSection();
        buildBottomNavigation();
    }

    // --------------------------------------------------
    // FULL-WIDTH HERO / BRANDING
    // --------------------------------------------------

    private void buildHero() {

        FrameLayout hero = new FrameLayout(this);

        hero.setBackgroundColor(RED);

        hero.setLayoutParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(440)));

        // Full-width background image
        ImageView background = new ImageView(this);
        background.setImageResource(R.drawable.bc);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);

        hero.addView(background,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));

        // Dark gradient overlay for readable text
        View shade = new View(this);

        GradientDrawable overlay = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{
                        0x99000000,
                        0x55000000,
                        0xAA480510,
                        0xF2480510
                });

        shade.setBackground(overlay);

        hero.addView(shade,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout heroContent = new LinearLayout(this);
        heroContent.setOrientation(LinearLayout.VERTICAL);
        heroContent.setPadding(
                dp(20), dp(18), dp(20), dp(25));

        FrameLayout.LayoutParams contentParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);

        heroContent.setGravity(Gravity.BOTTOM);

        hero.addView(heroContent, contentParams);

        // Brand header
        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setOrientation(LinearLayout.HORIZONTAL);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setBackground(roundBackground(WHITE, 15));
        logo.setPadding(dp(4), dp(4), dp(4), dp(4));

        brandRow.addView(logo,
                new LinearLayout.LayoutParams(dp(58), dp(58)));

        LinearLayout brandText = new LinearLayout(this);
        brandText.setOrientation(LinearLayout.VERTICAL);
        brandText.setPadding(dp(11), 0, 0, 0);

        TextView brandName = text(
                "CHICKEN & CO",
                21, WHITE, true);

        brandName.setLetterSpacing(0.04f);

        TextView brandTagline = text(
                "GOOD FOOD. GREAT MOMENTS.",
                9, GOLD, true);

        brandTagline.setLetterSpacing(0.10f);

        brandText.addView(brandName);
        brandText.addView(brandTagline);

        brandRow.addView(brandText,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1));

        TextView basketIcon = text("🛒", 23, RED, true);
        basketIcon.setGravity(Gravity.CENTER);
        basketIcon.setBackground(roundBackground(WHITE, 15));
        basketIcon.setPadding(
                dp(12), dp(10), dp(12), dp(10));

        basketIcon.setOnClickListener(v -> showBasket());

        brandRow.addView(basketIcon);

        heroContent.addView(brandRow);

        // Small premium label
        TextView welcome = text(
                "✦  WELCOME TO YOUR NEW FAVOURITE SPOT  ✦",
                10, GOLD, true);

        welcome.setLetterSpacing(0.07f);
        welcome.setPadding(0, dp(36), 0, dp(10));

        heroContent.addView(welcome);

        // Main restaurant identity
        TextView headline = text(
                "The No.1 Eatery\nin Ijebu Ode",
                36, WHITE, true);

        headline.setTypeface(
                Typeface.create(
                        "sans-serif-black",
                        Typeface.BOLD));

        headline.setLineSpacing(dp(1), 1f);

        heroContent.addView(headline);

        TextView description = text(
                "Chicken & Co brings you delicious chicken, "
                        + "mouth-watering meals and unforgettable "
                        + "moments, freshly prepared with love.",
                14,
                Color.rgb(255, 235, 230),
                false);

        description.setLineSpacing(dp(4), 1f);
        description.setPadding(0, dp(11), 0, 0);

        heroContent.addView(description);

        // Call-to-action buttons
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams buttonsParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        buttonsParams.topMargin = dp(21);

        heroContent.addView(buttons, buttonsParams);

        Button explore = button(
                "EXPLORE MENU  →",
                GOLD, RED);

        buttons.addView(explore,
                new LinearLayout.LayoutParams(
                        0, dp(51), 1));

        explore.setOnClickListener(v -> openMenu());

        TextView basket = text(
                "🛒  BASKET",
                12, WHITE, true);

        basket.setGravity(Gravity.CENTER);
        basket.setBackground(roundBackground(
                Color.rgb(145, 20, 37), 14));

        basket.setPadding(
                dp(14), dp(12), dp(14), dp(12));

        LinearLayout.LayoutParams basketParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(51));

        basketParams.leftMargin = dp(10);

        buttons.addView(basket, basketParams);

        basket.setOnClickListener(v -> showBasket());

        TextView bottomTag = text(
                "🍗  CRISPY  •  JUICY  •  DELICIOUS",
                10, GOLD, true);

        bottomTag.setLetterSpacing(0.05f);
        bottomTag.setPadding(0, dp(19), 0, 0);

        heroContent.addView(bottomTag);

        content.addView(hero);
    }

    // --------------------------------------------------
    // MENU INTRODUCTION
    // --------------------------------------------------

    private void buildMenuIntro() {

        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(
                dp(19), dp(29), dp(19), dp(12));

        TextView eyebrow = text(
                "✦  MADE FRESH, SERVED WITH LOVE",
                10, GOLD, true);

        eyebrow.setLetterSpacing(0.08f);

        section.addView(eyebrow);

        TextView title = text(
                "Discover our menu",
                26, WHITE, true);

        title.setTypeface(
                Typeface.create(
                        "sans-serif-black",
                        Typeface.BOLD));

        title.setPadding(0, dp(7), 0, dp(8));

        section.addView(title);

        TextView description = text(
                "From crispy chicken favourites to satisfying "
                        + "combos, juicy burgers and tasty sides, "
                        + "there's something delicious waiting for you.",
                13,
                Color.rgb(255, 224, 226),
                false);

        description.setLineSpacing(dp(3), 1f);

        section.addView(description);

        content.addView(section);
    }

    // --------------------------------------------------
    // CUSTOMER FAVOURITES
    // --------------------------------------------------

    private void buildFeaturedSection() {

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(
                dp(19), dp(17), dp(19), dp(14));

        TextView title = text(
                "Customer favourites",
                21, WHITE, true);

        title.setTypeface(
                Typeface.create(
                        "sans-serif-black",
                        Typeface.BOLD));

        heading.addView(title,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1));

        TextView seeAll = text(
                "VIEW ALL  →",
                11, GOLD, true);

        seeAll.setOnClickListener(v -> openMenu());

        heading.addView(seeAll);

        content.addView(heading);

        for (FeaturedDish dish : featuredDishes) {
            content.addView(createDishCard(dish));
        }
    }

    private View createDishCard(FeaturedDish dish) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(
                dp(10), dp(10), dp(10), dp(10));

        card.setBackground(roundBackground(WHITE, 20));
        card.setElevation(dp(4));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(151));

        cardParams.leftMargin = dp(17);
        cardParams.rightMargin = dp(17);
        cardParams.bottomMargin = dp(16);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(roundBackground(LIGHT_RED, 15));
        image.setClipToOutline(true);

        card.addView(image,
                new LinearLayout.LayoutParams(
                        dp(119), dp(131)));

        loadImage(image, MENU_IMAGES + dish.image);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(
                dp(12), dp(3), dp(2), dp(3));

        card.addView(details,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1));

        TextView category = text(
                dish.category,
                9, BRIGHT_RED, true);

        category.setLetterSpacing(0.04f);
        category.setMaxLines(1);

        details.addView(category);

        TextView name = text(
                dish.name,
                15, RED, true);

        name.setTypeface(
                Typeface.create(
                        "sans-serif-black",
                        Typeface.BOLD));

        name.setPadding(0, dp(5), 0, dp(4));
        name.setMaxLines(2);

        details.addView(name);

        TextView desc = text(
                dish.description,
                11, MUTED, false);

        desc.setMaxLines(2);
        desc.setLineSpacing(dp(2), 1f);

        details.addView(desc);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams bottomParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0, 1);

        bottomParams.topMargin = dp(7);

        details.addView(bottom, bottomParams);

        TextView price = text(
                "₦" + formatPrice(dish.price),
                15, BRIGHT_RED, true);

        bottom.addView(price,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1));

        TextView add = text(
                "+ ADD",
                11, WHITE, true);

        add.setGravity(Gravity.CENTER);
        add.setPadding(
                dp(12), dp(9), dp(12), dp(9));

        add.setBackground(roundBackground(
                BRIGHT_RED, 12));

        bottom.addView(add);

        add.setOnClickListener(v -> {

            Dish item = new Dish(
                    0,
                    dish.name,
                    dish.description,
                    dish.category,
                    MENU_IMAGES + dish.image,
                    dish.price,
                    true
            );

            CartManager.getInstance().add(item);

            Toast.makeText(
                    this,
                    dish.name + " added to basket",
                    Toast.LENGTH_SHORT
            ).show();
        });

        card.setOnClickListener(v -> openMenu());

        // Gentle entrance animation
        card.setAlpha(0f);
        card.setTranslationY(dp(14));

        card.animate()
                .alpha(1f)
                .translationY(0)
                .setDuration(450)
                .start();

        return card;
    }

    // --------------------------------------------------
    // GOOD FOOD IS BETTER SHARED
    // --------------------------------------------------

    private void buildPromoSection() {

        LinearLayout promo = new LinearLayout(this);
        promo.setOrientation(LinearLayout.VERTICAL);
        promo.setPadding(
                dp(19), dp(22), dp(19), dp(23));

        promo.setBackground(roundBackground(GOLD, 24));
        promo.setClipToOutline(true);

        LinearLayout.LayoutParams promoParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        promoParams.leftMargin = dp(15);
        promoParams.rightMargin = dp(15);
        promoParams.topMargin = dp(15);
        promoParams.bottomMargin = dp(24);

        content.addView(promo, promoParams);

        TextView tag = text(
                "✦  GOOD TIMES START WITH GOOD FOOD",
                10, RED, true);

        tag.setLetterSpacing(0.07f);

        promo.addView(tag);

        TextView title = text(
                "Good food is\nbetter shared.",
                29, RED, true);

        title.setTypeface(
                Typeface.create(
                        "sans-serif-black",
                        Typeface.BOLD));

        title.setPadding(0, dp(9), 0, dp(8));

        promo.addView(title);

        TextView body = text(
                "Bring your favourite people together. "
                        + "Enjoy delicious meals, share the smiles "
                        + "and make every moment special.",
                13, RED, false);

        body.setLineSpacing(dp(4), 1f);

        promo.addView(body);

        // Moving food photography strip
        buildFoodMarquee(promo);

        TextView closing = text(
                "MORE FLAVOUR. MORE JOY. MORE TO SHARE.",
                9, RED, true);

        closing.setGravity(Gravity.CENTER);
        closing.setLetterSpacing(0.05f);
        closing.setPadding(0, dp(13), 0, 0);

        promo.addView(closing);

        Button menuButton = button(
                "ORDER YOUR FAVOURITES  →",
                RED, WHITE);

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(50));

        buttonParams.topMargin = dp(17);

        promo.addView(menuButton, buttonParams);

        menuButton.setOnClickListener(v -> openMenu());
    }

    // --------------------------------------------------
    // CONTINUOUS FOOD IMAGE SHOWCASE
    // --------------------------------------------------

    private void buildFoodMarquee(LinearLayout parent) {

        marqueeScroll = new HorizontalScrollView(this);
        marqueeScroll.setHorizontalScrollBarEnabled(false);
        marqueeScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        marqueeScroll.setFillViewport(false);

        LinearLayout.LayoutParams scrollParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(132));

        scrollParams.topMargin = dp(17);

        parent.addView(marqueeScroll, scrollParams);

        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);

        marqueeScroll.addView(strip);

        // Duplicate images make the scrolling loop seamless.
        for (int pass = 0; pass < 2; pass++) {

            for (String filename : showcaseImages) {

                FrameLayout tile = new FrameLayout(this);

                LinearLayout.LayoutParams tileParams =
                        new LinearLayout.LayoutParams(
                                dp(190), dp(120));

                tileParams.rightMargin = dp(10);

                strip.addView(tile, tileParams);

                ImageView photo = new ImageView(this);
                photo.setScaleType(
                        ImageView.ScaleType.CENTER_CROP);

                photo.setBackground(
                        roundBackground(RED_LIGHT, 16));

                photo.setClipToOutline(true);

                tile.addView(photo,
                        new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT));

                loadImage(photo, MENU_IMAGES + filename);

                // Small decorative dark overlay
                View photoShade = new View(this);

                GradientDrawable shade = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{
                                0x00000000,
                                0x55000000
                        });

                photoShade.setBackground(shade);

                tile.addView(photoShade,
                        new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT));
            }
        }

        startMarquee();
    }

    private void startMarquee() {

        stopMarquee();

        if (marqueeScroll == null) return;

        marqueeRunnable = new Runnable() {
            @Override
            public void run() {

                if (marqueeScroll == null) return;

                int halfWidth =
                        marqueeScroll.getChildAt(0).getWidth() / 2;

                if (halfWidth <= 0) {
                    marqueeHandler.postDelayed(this, 40);
                    return;
                }

                int next = marqueeScroll.getScrollX() + dp(2);

                if (next >= halfWidth) {
                    marqueeScroll.scrollTo(0, 0);
                } else {
                    marqueeScroll.scrollTo(next, 0);
                }

                marqueeHandler.postDelayed(this, 25);
            }
        };

        marqueeScroll.post(() ->
                marqueeHandler.post(marqueeRunnable));
    }

    private void stopMarquee() {

        if (marqueeRunnable != null) {
            marqueeHandler.removeCallbacks(marqueeRunnable);
            marqueeRunnable = null;
        }

        marqueeScroll = null;
    }

    // --------------------------------------------------
    // BOTTOM NAVIGATION
    // --------------------------------------------------

    private void buildBottomNavigation() {

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(WHITE);
        nav.setElevation(dp(14));

        nav.setPadding(
                dp(6), dp(7), dp(6), dp(7));

        root.addView(nav,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(68)));

        addNavButton(nav, "⌂", "HOME", true,
                this::buildHomepage);

        addNavButton(nav, "☰", "MENU", false,
                this::openMenu);

        addNavButton(nav, "🛒", "BASKET", false,
                this::showBasket);

        addNavButton(nav, "●", "ABOUT", false,
                this::openAbout);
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
        item.setPadding(0, dp(3), 0, dp(3));

        nav.addView(item,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1));

        TextView iconView = text(
                icon,
                22,
                selected ? BRIGHT_RED : RED,
                true);

        iconView.setGravity(Gravity.CENTER);

        item.addView(iconView);

        TextView labelView = text(
                label,
                9,
                selected ? BRIGHT_RED : MUTED,
                true);

        labelView.setGravity(Gravity.CENTER);
        labelView.setPadding(0, dp(3), 0, 0);

        item.addView(labelView);

        item.setOnClickListener(v -> action.run());
    }

    // --------------------------------------------------
    // BASKET
    // --------------------------------------------------

    private void showBasket() {

        int count =
                CartManager.getInstance().getItemCount();

        double total =
                CartManager.getInstance().getTotal();

        new AlertDialog.Builder(this)
                .setTitle("🛒 Your Basket")
                .setMessage(
                        "Items: " + count
                                + "\n\nTotal: ₦" + formatPrice(total)
                                + "\n\nContinue shopping to add more "
                                + "delicious meals.")
                .setPositiveButton(
                        "EXPLORE MENU",
                        (dialog, which) -> openMenu())
                .setNegativeButton("CLOSE", null)
                .show();
    }

    // --------------------------------------------------
    // NAVIGATION
    // --------------------------------------------------

    private void openMenu() {
        startActivity(
                new Intent(this, MenuActivity.class));
    }

    private void openAbout() {
        startActivity(
                new Intent(this, AboutActivity.class));
    }

    // --------------------------------------------------
    // IMAGE LOADING
    // --------------------------------------------------

    private void loadImage(
            ImageView image,
            String imageUrl) {

        imageExecutor.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(imageUrl);

                connection = (HttpURLConnection)
                        url.openConnection();

                connection.setConnectTimeout(12000);
                connection.setReadTimeout(15000);
                connection.setRequestMethod("GET");
                connection.setDoInput(true);
                connection.connect();

                Bitmap bitmap = BitmapFactory.decodeStream(
                        connection.getInputStream());

                if (bitmap != null && !isFinishing()) {

                    runOnUiThread(() -> {
                        if (!isFinishing() && image.getParent() != null) {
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
            String value,
            int size,
            int color,
            boolean bold) {

        TextView view = new TextView(this);

        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(
                    Typeface.create(
                            "sans-serif",
                            Typeface.BOLD));
        } else {
            view.setTypeface(
                    Typeface.create(
                            "sans-serif",
                            Typeface.NORMAL));
        }

        return view;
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
                Typeface.create(
                        "sans-serif-black",
                        Typeface.BOLD));

        button.setAllCaps(false);
        button.setPadding(dp(16), 0, dp(16), 0);

        button.setBackground(
                roundBackground(backgroundColor, 14));

        return button;
    }

    private GradientDrawable roundBackground(
            int color,
            int radius) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(float value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private String formatPrice(double value) {

        return String.format("%,.0f", value);
    }

    // --------------------------------------------------
    // CLEANUP
    // --------------------------------------------------

    @Override
    protected void onDestroy() {

        stopMarquee();

        super.onDestroy();

        if (imageExecutor != null) {
            imageExecutor.shutdownNow();
        }
    }
}
