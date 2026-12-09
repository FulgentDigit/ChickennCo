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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private final int NAVY = Color.rgb(16, 27, 50);
    private final int ORANGE = Color.rgb(241, 90, 36);
    private final int GOLD = Color.rgb(255, 201, 40);
    private final int CREAM = Color.rgb(255, 248, 239);
    private final int WHITE = Color.WHITE;
    private final int TEXT = Color.rgb(42, 43, 48);
    private final int MUTED = Color.rgb(120, 120, 125);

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
                    "Crispy, juicy and freshly prepared.",
                    "Chicken Meals",
                    "classic-fried-chicken.jpg",
                    8500
            ),
            new FeaturedDish(
                    "Chicken & Chips",
                    "Golden fries served with delicious chicken.",
                    "Chicken Meals",
                    "chicken-and-chips.jpg",
                    9500
            ),
            new FeaturedDish(
                    "Grilled Chicken",
                    "Smoky flavour with our signature seasoning.",
                    "Grills",
                    "grilled-chicken.jpg",
                    10000
            ),
            new FeaturedDish(
                    "Spicy Chicken Wings",
                    "A bold, spicy and irresistible favourite.",
                    "Chicken Meals",
                    "spicy-chicken-wings.jpg",
                    7500
            )
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imageExecutor = Executors.newFixedThreadPool(3);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(CREAM);

        setContentView(root);

        buildHomepage();
    }

    private void buildHomepage() {
        root.removeAllViews();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(false);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(12), dp(18), dp(24));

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
        header.setPadding(dp(4), dp(8), dp(4), dp(14));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        header.addView(logo,
                new LinearLayout.LayoutParams(dp(58), dp(58)));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(10), 0, 0, 0);

        TextView name = text("CHICKEN & CO", 19, NAVY, true);
        name.setLetterSpacing(0.06f);

        TextView subtitle = text("GOOD FOOD. GREAT MOMENTS.", 9,
                ORANGE, true);
        subtitle.setLetterSpacing(0.10f);

        brand.addView(name);
        brand.addView(subtitle);

        header.addView(brand,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView basket = text("🛒", 25, NAVY, true);
        basket.setGravity(Gravity.CENTER);
        basket.setBackground(roundBackground(WHITE, 16));
        basket.setPadding(dp(12), dp(10), dp(12), dp(10));
        basket.setOnClickListener(v -> showBasket());

        header.addView(basket);

        content.addView(header);
    }

    // --------------------------------------------------
    // HERO SECTION
    // --------------------------------------------------

    private void buildHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(22), dp(24), dp(22), dp(24));
        hero.setBackground(roundBackground(NAVY, 24));

        TextView tag = text("THE CHICKEN & CO EXPERIENCE", 10,
                GOLD, true);
        tag.setLetterSpacing(0.12f);

        hero.addView(tag);

        TextView headline = text(
                "Craving something\nextraordinary?",
                29, WHITE, true);

        headline.setPadding(0, dp(14), 0, dp(8));

        hero.addView(headline);

        TextView description = text(
                "Freshly prepared chicken, irresistible flavours "
                        + "and delicious meals made to make your day.",
                14, Color.rgb(226, 230, 239), false);

        description.setLineSpacing(dp(3), 1f);

        hero.addView(description);

        Button orderButton = button("EXPLORE OUR MENU  →",
                ORANGE, WHITE);

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(50));

        buttonParams.topMargin = dp(20);

        hero.addView(orderButton, buttonParams);

        orderButton.setOnClickListener(v -> openMenu());

        TextView bottomTag = text(
                "🍗  CRISPY  •  JUICY  •  DELICIOUS",
                10, GOLD, true);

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
        section.setPadding(0, dp(26), 0, dp(8));

        TextView eyebrow = text("MADE FRESH, SERVED WITH LOVE",
                10, ORANGE, true);

        eyebrow.setLetterSpacing(0.10f);

        section.addView(eyebrow);

        TextView title = text("Discover our menu", 24,
                NAVY, true);

        title.setPadding(0, dp(5), 0, dp(6));

        section.addView(title);

        TextView description = text(
                "From crispy chicken favourites to satisfying "
                        + "combos and tasty sides, there's something "
                        + "delicious waiting for you.",
                13, MUTED, false);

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
        heading.setPadding(0, dp(18), 0, dp(12));

        TextView title = text("Customer favourites", 20,
                NAVY, true);

        heading.addView(title,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView seeAll = text("VIEW ALL  →", 11,
                ORANGE, true);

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
        card.setBackground(roundBackground(WHITE, 20));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(145));

        cardParams.bottomMargin = dp(12);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(roundBackground(CREAM, 15));
        image.setClipToOutline(true);

        card.addView(image,
                new LinearLayout.LayoutParams(dp(120), dp(125)));

        loadImage(image, MENU_IMAGES + dish.image);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(12), dp(4), dp(2), dp(4));

        card.addView(details,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));

        TextView category = text(dish.category.toUpperCase(),
                9, ORANGE, true);

        category.setLetterSpacing(0.06f);

        details.addView(category);

        TextView name = text(dish.name, 15, NAVY, true);
        name.setPadding(0, dp(5), 0, dp(3));

        details.addView(name);

        TextView desc = text(dish.description, 11, MUTED, false);
        desc.setMaxLines(2);

        details.addView(desc);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams bottomParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);

        bottomParams.topMargin = dp(8);

        details.addView(bottom, bottomParams);

        TextView price = text("₦" + formatPrice(dish.price),
                16, ORANGE, true);

        bottom.addView(price,
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView add = text("+ ADD", 11, WHITE, true);
        add.setGravity(Gravity.CENTER);
        add.setPadding(dp(12), dp(9), dp(12), dp(9));
        add.setBackground(roundBackground(ORANGE, 12));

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
        promo.setPadding(dp(20), dp(20), dp(20), dp(20));
        promo.setBackground(roundBackground(ORANGE, 22));

        TextView tag = text("SHARE THE GOODNESS", 10,
                GOLD, true);

        tag.setLetterSpacing(0.10f);

        promo.addView(tag);

        TextView title = text(
                "Good food is better\nwhen shared.",
                23, WHITE, true);

        title.setPadding(0, dp(8), 0, dp(8));

        promo.addView(title);

        TextView body = text(
                "Make every meal a moment to remember. "
                        + "Explore our menu and find your new favourite.",
                13, WHITE, false);

        promo.addView(body);

        Button menuButton = button("ORDER YOUR FAVOURITES",
                NAVY, WHITE);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(48));

        params.topMargin = dp(16);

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
        credit.setPadding(0, dp(24), 0, dp(12));

        TextView label = text("APP DEVELOPMENT & SUPPORT",
                9, MUTED, true);

        label.setLetterSpacing(0.12f);

        credit.addView(label);

        TextView developer = text(
                "FDC  •  +2347089364492",
                13, NAVY, true);

        developer.setPadding(0, dp(8), 0, dp(8));

        credit.addView(developer);

        TextView whatsapp = text(
                "CONTACT DEVELOPER ON WHATSAPP  ↗",
                10, ORANGE, true);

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
        nav.setElevation(dp(12));
        nav.setPadding(dp(6), dp(8), dp(6), dp(8));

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
        item.setPadding(0, dp(4), 0, dp(4));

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
    // BASKET
    // --------------------------------------------------

    private void showBasket() {
        int count = CartManager.getInstance().getItemCount();
        double total = CartManager.getInstance().getTotal();

        new AlertDialog.Builder(this)
                .setTitle("Your Basket")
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
            try {
                URL url = new URL(imageUrl);

                Bitmap bitmap = BitmapFactory.decodeStream(
                        url.openConnection().getInputStream());

                if (bitmap != null) {
                    runOnUiThread(() -> image.setImageBitmap(bitmap));
                }
            } catch (Exception ignored) {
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
                Typeface.create("sans-serif", Typeface.BOLD));
        button.setAllCaps(false);
        button.setPadding(dp(18), 0, dp(18), 0);

        button.setBackground(roundBackground(backgroundColor, 14));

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
