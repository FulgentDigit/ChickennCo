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
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

    // PREMIUM CHICKEN & CO COLOURS
    private final int RED = Color.rgb(72, 5, 16);
    private final int RED_LIGHT = Color.rgb(125, 15, 30);
    private final int BRIGHT_RED = Color.rgb(220, 35, 50);
    private final int GOLD = Color.rgb(255, 190, 45);
    private final int ORANGE = Color.rgb(255, 112, 45);
    private final int WHITE = Color.WHITE;
    private final int CREAM = Color.rgb(255, 247, 241);
    private final int TEXT = Color.rgb(45, 32, 35);
    private final int MUTED = Color.rgb(130, 115, 118);
    private final int LIGHT_RED = Color.rgb(255, 235, 237);

    private LinearLayout root;
    private LinearLayout content;
    private ExecutorService imageExecutor;

    private final String BASE =
            "https://uhd.com.ng/chickennco/";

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imageExecutor = Executors.newFixedThreadPool(4);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(RED);

        setContentView(root);

        buildHomepage();
    }

    private void buildHomepage() {
        root.removeAllViews();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(false);
        scrollView.setBackgroundColor(RED);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(12), dp(16), dp(24));

        scrollView.addView(content);

        root.addView(scrollView,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        buildHeader();
        buildHero();
        buildMenuIntro();
        buildFeaturedSection();
        buildPromoSection();
        buildDeveloperCredit();
        buildBottomNavigation();
    }

    // --------------------------------------------------
    // HEADER
    // --------------------------------------------------

    private void buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(4), dp(6), dp(4), dp(16));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setBackground(roundBackground(WHITE, 16));
        logo.setPadding(dp(4), dp(4), dp(4), dp(4));

        header.addView(logo,
                new LinearLayout.LayoutParams(dp(58), dp(58)));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(10), 0, 0, 0);

        TextView name = text("CHICKEN & CO", 20, WHITE, true);
        name.setLetterSpacing(0.04f);

        TextView subtitle = text(
                "GOOD FOOD. GREAT MOMENTS.",
                9, GOLD, true);

        subtitle.setLetterSpacing(0.09f);

        brand.addView(name);
        brand.addView(subtitle);

        header.addView(brand,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout basketBox = new LinearLayout(this);
        basketBox.setGravity(Gravity.CENTER);
        basketBox.setBackground(roundBackground(WHITE, 15));
        basketBox.setPadding(dp(12), dp(10), dp(12), dp(10));

        TextView basket = text("🛒", 24, RED, true);
        basketBox.addView(basket);

        basketBox.setOnClickListener(v -> showBasket());

        header.addView(basketBox);

        content.addView(header);
    }

    // --------------------------------------------------
    // HERO SECTION
    // --------------------------------------------------

    private void buildHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(22), dp(25), dp(22), dp(24));
        hero.setBackground(roundBackground(RED_LIGHT, 26));

        TextView tag = text(
                "✦  WELCOME TO CHICKEN & CO  ✦",
                10, GOLD, true);

        tag.setLetterSpacing(0.08f);
        hero.addView(tag);

        TextView headline = text(
                "Your cravings.\nOur delicious\nmasterpiece.",
                31, WHITE, true);

        headline.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD));

        headline.setPadding(0, dp(15), 0, dp(10));

        hero.addView(headline);

        TextView description = text(
                "Experience the irresistible taste of freshly "
                        + "prepared chicken, mouth-watering combos "
                        + "and unforgettable flavours.",
                14, Color.rgb(255, 232, 233), false);

        description.setLineSpacing(dp(4), 1f);
        hero.addView(description);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams buttonsParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        buttonsParams.topMargin = dp(20);

        hero.addView(buttons, buttonsParams);

        Button orderButton = button(
                "EXPLORE MENU  →", GOLD, RED);

        buttons.addView(orderButton,
                new LinearLayout.LayoutParams(0, dp(50), 1));

        orderButton.setOnClickListener(v -> openMenu());

        TextView basketButton = text(
                "🛒  BASKET", 12, WHITE, true);

        basketButton.setGravity(Gravity.CENTER);
        basketButton.setPadding(dp(12), dp(14), dp(12), dp(14));
        basketButton.setBackground(roundBackground(
                Color.rgb(155, 25, 40), 14));

        LinearLayout.LayoutParams basketParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(50));

        basketParams.leftMargin = dp(10);

        buttons.addView(basketButton, basketParams);

        basketButton.setOnClickListener(v -> showBasket());

        TextView bottomTag = text(
                "🍗  CRISPY  •  JUICY  •  DELICIOUS",
                10, GOLD, true);

        bottomTag.setLetterSpacing(0.04f);
        bottomTag.setPadding(0, dp(18), 0, 0);

        hero.addView(bottomTag);

        content.addView(hero);
    }

    // --------------------------------------------------
    // MENU INTRODUCTION
    // --------------------------------------------------

    private void buildMenuIntro() {
        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(2), dp(25), dp(2), dp(8));

        TextView eyebrow = text(
                "✦  MADE FRESH, SERVED WITH LOVE",
                10, GOLD, true);

        eyebrow.setLetterSpacing(0.08f);
        section.addView(eyebrow);

        TextView title = text(
                "Discover our menu",
                25, WHITE, true);

        title.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD));

        title.setPadding(0, dp(6), 0, dp(7));

        section.addView(title);

        TextView description = text(
                "From crispy chicken favourites to satisfying "
                        + "combos, juicy burgers and tasty sides, "
                        + "there's something delicious waiting for you.",
                13, Color.rgb(255, 224, 226), false);

        description.setLineSpacing(dp(3), 1f);

        section.addView(description);

        content.addView(section);
    }

    // --------------------------------------------------
    // FEATURED FOOD
    // --------------------------------------------------

    private void buildFeaturedSection() {
        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(dp(2), dp(17), dp(2), dp(13));

        TextView title = text(
                "Customer favourites",
                20, WHITE, true);

        title.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD));

        heading.addView(title,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView seeAll = text(
                "VIEW ALL  →", 11, GOLD, true);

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
        card.setPadding(dp(10), dp(10), dp(10), dp(10));
        card.setBackground(roundBackground(WHITE, 21));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(150));

        cardParams.bottomMargin = dp(13);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(roundBackground(LIGHT_RED, 15));
        image.setClipToOutline(true);

        card.addView(image,
                new LinearLayout.LayoutParams(dp(118), dp(130)));

        loadImage(image, MENU_IMAGES + dish.image);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(12), dp(3), dp(2), dp(3));

        card.addView(details,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));

        TextView category = text(
                dish.category, 9, BRIGHT_RED, true);

        category.setLetterSpacing(0.04f);
        category.setMaxLines(1);

        details.addView(category);

        TextView name = text(
                dish.name, 15, RED, true);

        name.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD));

        name.setPadding(0, dp(5), 0, dp(4));
        name.setMaxLines(2);

        details.addView(name);

        TextView desc = text(
                dish.description, 11, MUTED, false);

        desc.setMaxLines(2);
        desc.setLineSpacing(dp(2), 1f);

        details.addView(desc);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams bottomParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);

        bottomParams.topMargin = dp(7);

        details.addView(bottom, bottomParams);

        TextView price = text(
                "₦" + formatPrice(dish.price),
                15, BRIGHT_RED, true);

        bottom.addView(price,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView add = text("+ ADD", 11, WHITE, true);
        add.setGravity(Gravity.CENTER);
        add.setPadding(dp(12), dp(9), dp(12), dp(9));
        add.setBackground(roundBackground(BRIGHT_RED, 12));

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

            Toast.makeText(this,
                    dish.name + " added to basket",
                    Toast.LENGTH_SHORT).show();
        });

        card.setOnClickListener(v -> openMenu());

        return card;
    }

    // --------------------------------------------------
    // PROMOTIONAL SECTION
    // --------------------------------------------------

    private void buildPromoSection() {
        LinearLayout promo = new LinearLayout(this);
        promo.setOrientation(LinearLayout.VERTICAL);
        promo.setPadding(dp(21), dp(22), dp(21), dp(22));
        promo.setBackground(roundBackground(GOLD, 23));

        TextView tag = text(
                "✦  SHARE THE GOODNESS",
                10, RED, true);

        tag.setLetterSpacing(0.08f);

        promo.addView(tag);

        TextView title = text(
                "Good food is better\nwhen shared.",
                25, RED, true);

        title.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD));

        title.setPadding(0, dp(9), 0, dp(8));

        promo.addView(title);

        TextView body = text(
                "Make every meal a moment to remember. "
                        + "Explore our menu and find your new favourite.",
                13, RED, false);

        body.setLineSpacing(dp(3), 1f);

        promo.addView(body);

        Button menuButton = button(
                "ORDER YOUR FAVOURITES  →",
                RED, WHITE);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(49));

        params.topMargin = dp(17);

        promo.addView(menuButton, params);

        menuButton.setOnClickListener(v -> openMenu());

        LinearLayout.LayoutParams promoParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        promoParams.topMargin = dp(12);

        content.addView(promo, promoParams);
    }

    // --------------------------------------------------
    // DEVELOPER CREDIT
    // --------------------------------------------------

    private void buildDeveloperCredit() {
        LinearLayout credit = new LinearLayout(this);
        credit.setOrientation(LinearLayout.VERTICAL);
        credit.setGravity(Gravity.CENTER);
        credit.setPadding(0, dp(25), 0, dp(12));

        TextView label = text(
                "APP DEVELOPMENT & SUPPORT",
                9, Color.rgb(255, 205, 207), true);

        label.setLetterSpacing(0.12f);

        credit.addView(label);

        TextView developer = text(
                "FDC  •  +2347089364492",
                14, WHITE, true);

        developer.setPadding(0, dp(8), 0, dp(8));

        credit.addView(developer);

        TextView whatsapp = text(
                "CONTACT DEVELOPER ON WHATSAPP  ↗",
                10, GOLD, true);

        whatsapp.setLetterSpacing(0.04f);

        credit.addView(whatsapp);

        View.OnClickListener whatsappClick = v -> {
            String url = "https://wa.me/2347089364492"
                    + "?text=" + Uri.encode(
                    "Hello FDC, I would like to make an inquiry "
                            + "about the Chicken & Co app.");

            Intent intent = new Intent(
                    Intent.ACTION_VIEW, Uri.parse(url));

            startActivity(intent);
        };

        developer.setOnClickListener(whatsappClick);
        whatsapp.setOnClickListener(whatsappClick);

        content.addView(credit);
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
        nav.setPadding(dp(6), dp(7), dp(6), dp(7));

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

    private void addNavButton(LinearLayout nav,
                              String icon,
                              String label,
                              boolean selected,
                              Runnable action) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(0, dp(3), 0, dp(3));

        nav.addView(item,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));

        TextView iconView = text(
                icon, 22, selected ? BRIGHT_RED : RED, true);

        iconView.setGravity(Gravity.CENTER);

        item.addView(iconView);

        TextView labelView = text(
                label, 9, selected ? BRIGHT_RED : MUTED, true);

        labelView.setGravity(Gravity.CENTER);
        labelView.setPadding(0, dp(3), 0, 0);

        item.addView(labelView);

        item.setOnClickListener(v -> action.run());
    }

    // --------------------------------------------------
    // BASKET
    // --------------------------------------------------

    private void showBasket() {
        int count = CartManager.getInstance().getItemCount();
        double total = CartManager.getInstance().getTotal();

        new AlertDialog.Builder(this)
                .setTitle("🛒 Your Basket")
                .setMessage(
                        "Items: " + count
                                + "\n\nTotal: ₦" + formatPrice(total)
                                + "\n\nContinue shopping to add more "
                                + "delicious meals.")
                .setPositiveButton("EXPLORE MENU",
                        (dialog, which) -> openMenu())
                .setNegativeButton("CLOSE", null)
                .show();
    }

    // --------------------------------------------------
    // NAVIGATION
    // --------------------------------------------------

    private void openMenu() {
        startActivity(new Intent(this, MenuActivity.class));
    }

    private void openAbout() {
        startActivity(new Intent(this, AboutActivity.class));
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

                connection.setConnectTimeout(12000);
                connection.setReadTimeout(15000);
                connection.setRequestMethod("GET");
                connection.setDoInput(true);
                connection.connect();

                Bitmap bitmap = BitmapFactory.decodeStream(
                        connection.getInputStream());

                if (bitmap != null) {
                    runOnUiThread(() -> image.setImageBitmap(bitmap));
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

    private TextView text(String value, int size,
                          int color, boolean bold) {

        TextView view = new TextView(this);

        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(
                    Typeface.create("sans-serif", Typeface.BOLD));
        } else {
            view.setTypeface(
                    Typeface.create("sans-serif", Typeface.NORMAL));
        }

        return view;
    }

    private Button button(String value,
                         int backgroundColor,
                         int textColor) {

        Button button = new Button(this);

        button.setText(value);
        button.setTextSize(12);
        button.setTextColor(textColor);
        button.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD));
        button.setAllCaps(false);
        button.setPadding(dp(16), 0, dp(16), 0);

        button.setBackground(
                roundBackground(backgroundColor, 14));

        return button;
    }

    private GradientDrawable roundBackground(int color,
                                             int radius) {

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
        return String.format("%,.0f", value);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (imageExecutor != null) {
            imageExecutor.shutdownNow();
        }
    }
}
