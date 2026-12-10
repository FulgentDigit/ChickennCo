package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    // PREMIUM CHICKEN & CO COLOURS
    private final int BG = Color.rgb(37, 2, 10);
    private final int BG2 = Color.rgb(57, 5, 17);
    private final int BURGUNDY = Color.rgb(105, 10, 29);
    private final int RED = Color.rgb(178, 25, 49);
    private final int GOLD = Color.rgb(222, 174, 91);
    private final int CREAM = Color.rgb(255, 249, 241);
    private final int WHITE = Color.WHITE;
    private final int DARK = Color.rgb(43, 29, 31);
    private final int MUTED = Color.rgb(119, 105, 105);

    private final String MENU_IMAGES =
            "https://uhd.com.ng/chickennco/upload/menu/";

    private LinearLayout root;
    private LinearLayout content;
    private ExecutorService imageExecutor;

    private TextView basketCount;

    private static class FeaturedDish {
        String name;
        String description;
        String category;
        String image;
        String liveImageUrl = "";
        String productCategory = "Menu";

        int productId = 0;
        double price;

        ImageView cardImage;
        TextView priceView;

        FeaturedDish(
                String name,
                String description,
                String category,
                String image,
                double price
        ) {
            this.name = name;
            this.description = description;
            this.category = category;
            this.image = image;
            this.price = price;
        }
    }

    private final FeaturedDish[] dishes = {

            new FeaturedDish(
                    "Classic Fried Chicken",
                    "Golden, crunchy coating with tender, juicy chicken inside.",
                    "THE CLASSIC",
                    "images(2).jpg",
                    8500
            ),

            new FeaturedDish(
                    "Chicken & Chips",
                    "Crispy chicken served with delicious golden fries.",
                    "SIGNATURE COMBO",
                    "images(4).jpg",
                    9500
            ),

            new FeaturedDish(
                    "Grilled Chicken",
                    "Beautifully grilled chicken with a rich smoky flavour.",
                    "FROM THE GRILL",
                    "images(6).jpg",
                    10000
            ),

            new FeaturedDish(
                    "Spicy Chicken Wings",
                    "Juicy wings coated in a bold, irresistible spicy flavour.",
                    "SPICY FAVOURITE",
                    "images(9).jpg",
                    7500
            ),

            new FeaturedDish(
                    "Chicken Burger",
                    "A satisfying burger packed with delicious chicken flavour.",
                    "BURGER SPECIAL",
                    "images(10).jpg",
                    6500
            ),

            new FeaturedDish(
                    "Family Chicken Bucket",
                    "A generous chicken feast made for sharing together.",
                    "MADE FOR SHARING",
                    "images(12).jpg",
                    25000
            )
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imageExecutor = Executors.newFixedThreadPool(4);

        Window window = getWindow();
        window.setStatusBarColor(BG);
        window.setNavigationBarColor(BG);
        window.getDecorView().setSystemUiVisibility(0);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        setContentView(root);

        buildHomepage();
        loadFeaturedProductIds();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBasketCount();
    }

    // ==================================================
    // HOMEPAGE
    // ==================================================

    private void buildHomepage() {

        root.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setBackgroundColor(BG);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(BG);

        scroll.addView(content);

        root.addView(
                scroll,
                new LinearLayout.LayoutParams(-1, 0, 1)
        );

        buildHero();
        buildQuickHighlights();
        buildMenuIntroduction();
        buildFeaturedSection();
        buildExperienceSection();
        buildServicesSection();
        buildOrderBanner();
        buildFooter();

        buildBottomNavigation();
    }

    // ==================================================
    // HERO
    // ==================================================

    private void buildHero() {

        FrameLayout hero = new FrameLayout(this);

        hero.setLayoutParams(
                new LinearLayout.LayoutParams(-1, dp(510))
        );

        ImageView background = new ImageView(this);
        background.setImageResource(R.drawable.bc);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);

        hero.addView(
                background,
                new FrameLayout.LayoutParams(-1, -1)
        );

        View shade = new View(this);

        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{
                        0x55000000,
                        0x44000000,
                        0xBB25020A,
                        0xF525020A
                }
        );

        shade.setBackground(gradient);

        hero.addView(
                shade,
                new FrameLayout.LayoutParams(-1, -1)
        );

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(21), dp(18), dp(21), dp(25));
        layout.setGravity(Gravity.BOTTOM);

        hero.addView(
                layout,
                new FrameLayout.LayoutParams(-1, -1)
        );

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.HORIZONTAL);
        brand.setGravity(Gravity.CENTER_VERTICAL);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setPadding(dp(4), dp(4), dp(4), dp(4));
        logo.setBackground(shape(WHITE, 16));

        brand.addView(
                logo,
                new LinearLayout.LayoutParams(dp(59), dp(59))
        );

        LinearLayout brandText = new LinearLayout(this);
        brandText.setOrientation(LinearLayout.VERTICAL);
        brandText.setPadding(dp(12), 0, 0, 0);

        TextView brandName = txt(
                "CHICKEN & CO", 20, WHITE, true
        );
        brandName.setLetterSpacing(0.08f);

        TextView brandSub = txt(
                "GOOD FOOD. GREAT MOMENTS.", 9, GOLD, true
        );
        brandSub.setLetterSpacing(0.13f);

        brandText.addView(brandName);
        brandText.addView(brandSub);

        brand.addView(
                brandText,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        LinearLayout basketButton = new LinearLayout(this);
        basketButton.setOrientation(LinearLayout.VERTICAL);
        basketButton.setGravity(Gravity.CENTER);
        basketButton.setPadding(
                dp(13), dp(7), dp(13), dp(7)
        );
        basketButton.setBackground(shape(GOLD, 15));

        TextView basketIcon = txt("🛒", 20, BG, true);
        basketIcon.setGravity(Gravity.CENTER);

        basketCount = txt("0 ITEMS", 8, BG, true);
        basketCount.setGravity(Gravity.CENTER);

        basketButton.addView(basketIcon);
        basketButton.addView(basketCount);

        basketButton.setOnClickListener(v -> showBasket());

        brand.addView(basketButton);
        layout.addView(brand);

        addSpace(layout, 49);

        TextView eyebrow = txt(
                "✦  THE CHICKEN & CO EXPERIENCE",
                11, GOLD, true
        );
        eyebrow.setLetterSpacing(0.12f);
        layout.addView(eyebrow);

        TextView headline = txt(
                "LOVE AT\nFIRST BITE.",
                47, WHITE, true
        );

        headline.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );
        headline.setLineSpacing(dp(-2), 0.98f);
        headline.setPadding(0, dp(10), 0, dp(8));
        layout.addView(headline);

        TextView description = txt(
                "Crispy favourites. Delicious meals. "
                        + "Unforgettable moments.",
                16, CREAM, false
        );

        description.setLineSpacing(dp(5), 1.1f);
        layout.addView(description);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams ap =
                new LinearLayout.LayoutParams(-1, -2);
        ap.topMargin = dp(23);

        layout.addView(actions, ap);

        Button explore = makeButton(
                "EXPLORE MENU  →", GOLD, BG
        );

        actions.addView(
                explore,
                new LinearLayout.LayoutParams(0, dp(53), 1)
        );

        explore.setOnClickListener(v -> openMenu());

        TextView basketText = txt(
                "🛒  MY BASKET", 12, WHITE, true
        );

        basketText.setGravity(Gravity.CENTER);
        basketText.setBackground(shape(BURGUNDY, 14));
        basketText.setPadding(
                dp(14), dp(13), dp(14), dp(13)
        );

        LinearLayout.LayoutParams bp =
                new LinearLayout.LayoutParams(-2, dp(53));
        bp.leftMargin = dp(10);

        actions.addView(basketText, bp);
        basketText.setOnClickListener(v -> showBasket());

        TextView bottom = txt(
                "FRESHLY PREPARED  •  MADE TO DELIGHT",
                9, GOLD, true
        );

        bottom.setLetterSpacing(0.10f);
        bottom.setPadding(0, dp(20), 0, 0);
        layout.addView(bottom);

        content.addView(hero);
    }

    private void updateBasketCount() {

        if (basketCount == null) {
            return;
        }

        int count = CartManager.getInstance().getItemCount();

        basketCount.setText(
                count + (count == 1 ? " ITEM" : " ITEMS")
        );
    }

    // ==================================================
    // QUICK HIGHLIGHTS
    // ==================================================

    private void buildQuickHighlights() {

        LinearLayout holder = new LinearLayout(this);
        holder.setOrientation(LinearLayout.HORIZONTAL);
        holder.setPadding(dp(13), dp(17), dp(13), dp(17));

        LinearLayout.LayoutParams hp =
                new LinearLayout.LayoutParams(-1, -2);

        hp.leftMargin = dp(9);
        hp.rightMargin = dp(9);

        content.addView(holder, hp);

        addHighlight(holder, "🍗", "CRISPY", "Chicken favourites");
        addHighlight(holder, "🔥", "FRESH", "Made with care");
        addHighlight(holder, "❤️", "DELICIOUS", "Worth every bite");
    }

    private void addHighlight(
            LinearLayout parent,
            String icon,
            String title,
            String subtitle
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(5), dp(13), dp(5), dp(13));
        card.setBackground(shape(BG2, 15));

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, dp(101), 1);

        p.setMargins(dp(4), 0, dp(4), 0);
        parent.addView(card, p);

        TextView emoji = txt(icon, 22, WHITE, true);
        emoji.setGravity(Gravity.CENTER);
        card.addView(emoji);

        TextView name = txt(title, 10, GOLD, true);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(5), 0, dp(3));
        card.addView(name);

        TextView desc = txt(subtitle, 8, CREAM, false);
        desc.setGravity(Gravity.CENTER);
        card.addView(desc);
    }

    // ==================================================
    // MENU INTRODUCTION
    // ==================================================

    private void buildMenuIntroduction() {

        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(20), dp(25), dp(20), dp(9));

        content.addView(section);

        TextView eyebrow = txt(
                "A LITTLE SOMETHING FOR EVERY CRAVING",
                10, GOLD, true
        );
        eyebrow.setLetterSpacing(0.10f);
        section.addView(eyebrow);

        TextView title = txt(
                "Made to make\nyou hungry.",
                31, WHITE, true
        );

        title.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );
        title.setLineSpacing(dp(-1), 1f);
        title.setPadding(0, dp(9), 0, dp(9));
        section.addView(title);

        TextView desc = txt(
                "Discover a delicious selection of crispy chicken, "
                        + "flavour-packed combos, juicy burgers and more. "
                        + "Your next favourite meal is waiting.",
                15, CREAM, false
        );

        desc.setLineSpacing(dp(5), 1.1f);
        section.addView(desc);
    }

    // ==================================================
    // FEATURED FOOD
    // ==================================================

    private void buildFeaturedSection() {

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(dp(20), dp(21), dp(20), dp(14));

        content.addView(heading);

        LinearLayout titleGroup = new LinearLayout(this);
        titleGroup.setOrientation(LinearLayout.VERTICAL);

        heading.addView(
                titleGroup,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        TextView eyebrow = txt(
                "HANDPICKED FOR YOU", 9, GOLD, true
        );
        eyebrow.setLetterSpacing(0.13f);
        titleGroup.addView(eyebrow);

        TextView title = txt(
                "Customer favourites", 23, WHITE, true
        );
        title.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );
        title.setPadding(0, dp(4), 0, 0);
        titleGroup.addView(title);

        TextView all = txt("VIEW ALL  →", 10, GOLD, true);
        all.setOnClickListener(v -> openMenu());
        heading.addView(all);

        for (FeaturedDish dish : dishes) {
            content.addView(createDishCard(dish));
        }
    }

    private View createDishCard(FeaturedDish dish) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(11), dp(11), dp(11), dp(13));
        card.setBackground(shape(CREAM, 21));
        card.setElevation(dp(5));

        LinearLayout.LayoutParams cp =
                new LinearLayout.LayoutParams(-1, -2);

        cp.leftMargin = dp(17);
        cp.rightMargin = dp(17);
        cp.topMargin = dp(8);
        cp.bottomMargin = dp(13);

        card.setLayoutParams(cp);

        FrameLayout imageFrame = new FrameLayout(this);
        imageFrame.setBackground(
                shape(Color.rgb(235, 222, 213), 16)
        );
        imageFrame.setClipToOutline(true);

        card.addView(
                imageFrame,
                new LinearLayout.LayoutParams(-1, dp(190))
        );

        ImageView photo = new ImageView(this);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);

        dish.cardImage = photo;

        imageFrame.addView(
                photo,
                new FrameLayout.LayoutParams(-1, -1)
        );

        loadImage(photo, getFeaturedImage(dish));

        TextView category = txt(
                dish.category, 9, WHITE, true
        );
        category.setLetterSpacing(0.08f);
        category.setGravity(Gravity.CENTER);
        category.setPadding(
                dp(12), dp(8), dp(12), dp(8)
        );
        category.setBackground(shape(RED, 20));

        FrameLayout.LayoutParams tagParams =
                new FrameLayout.LayoutParams(
                        -2, -2, Gravity.TOP | Gravity.LEFT
                );

        tagParams.setMargins(dp(10), dp(10), 0, 0);
        imageFrame.addView(category, tagParams);

        TextView name = txt(dish.name, 21, DARK, true);
        name.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );
        name.setPadding(dp(3), dp(13), dp(3), dp(5));
        card.addView(name);

        TextView desc = txt(
                dish.description, 15, MUTED, false
        );
        desc.setLineSpacing(dp(4), 1.1f);
        desc.setPadding(dp(3), 0, dp(3), dp(10));
        card.addView(desc);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(235, 222, 214));

        LinearLayout.LayoutParams dpLine =
                new LinearLayout.LayoutParams(-1, dp(1));
        dpLine.bottomMargin = dp(10);
        card.addView(divider, dpLine);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);

        card.addView(
                footer,
                new LinearLayout.LayoutParams(-1, dp(48))
        );

        LinearLayout priceGroup = new LinearLayout(this);
        priceGroup.setOrientation(LinearLayout.VERTICAL);

        footer.addView(
                priceGroup,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        TextView priceLabel = txt("PRICE", 9, MUTED, true);
        priceGroup.addView(priceLabel);

        TextView price = txt(
                "₦" + formatPrice(dish.price),
                19, RED, true
        );

        dish.priceView = price;

        price.setPadding(0, dp(2), 0, 0);
        priceGroup.addView(price);

        TextView add = txt(
                "+  ADD TO BASKET", 11, WHITE, true
        );
        add.setGravity(Gravity.CENTER);
        add.setPadding(dp(15), 0, dp(15), 0);
        add.setBackground(shape(RED, 13));

        footer.addView(
                add,
                new LinearLayout.LayoutParams(-2, dp(44))
        );

        add.setOnClickListener(v -> addDish(dish));
        card.setOnClickListener(v -> openMenu());

        return card;
    }

    private String getFeaturedImage(FeaturedDish dish) {

        if (dish.liveImageUrl != null
                && !dish.liveImageUrl.trim().isEmpty()) {
            return dish.liveImageUrl;
        }

        return MENU_IMAGES + dish.image;
    }

    // ==================================================
    // CONNECT FEATURED ITEMS TO LIVE DATABASE PRODUCTS
    // ==================================================

    private void loadFeaturedProductIds() {

        new Thread(() -> {

            try {

                JSONObject result = ApiClient.request(
                        this,
                        "menu.php",
                        "GET",
                        null,
                        false
                );

                if (result == null
                        || !result.optBoolean("success", false)) {
                    return;
                }

                JSONArray data = result.optJSONArray("data");

                if (data == null) {
                    return;
                }

                for (int i = 0; i < data.length(); i++) {

                    JSONObject product = data.optJSONObject(i);

                    if (product == null) {
                        continue;
                    }

                    int id = product.optInt(
                            "id",
                            product.optInt("product_id", 0)
                    );

                    String name = product.optString(
                            "name",
                            product.optString("product_name", "")
                    ).trim();

                    if (id <= 0 || name.isEmpty()) {
                        continue;
                    }

                    for (FeaturedDish dish : dishes) {

                        if (sameProductName(dish.name, name)) {

                            dish.productId = id;

                            dish.productCategory = product.optString(
                                    "category_name",
                                    "Menu"
                            );

                            double livePrice = readPrice(product);

                            if (livePrice > 0) {
                                dish.price = livePrice;
                            }

                            String imageUrl = product.optString(
                                    "image_url",
                                    product.optString("image", "")
                            );

                            if (!imageUrl.trim().isEmpty()) {
                                dish.liveImageUrl =
                                        resolveImageUrl(imageUrl);
                            }

                            runOnUiThread(() -> {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                if (dish.priceView != null) {
                                    dish.priceView.setText(
                                            "₦" + formatPrice(dish.price)
                                    );
                                }

                                if (dish.cardImage != null
                                        && !dish.liveImageUrl.isEmpty()) {
                                    loadImage(
                                            dish.cardImage,
                                            dish.liveImageUrl
                                    );
                                }
                            });

                            break;
                        }
                    }
                }

            } catch (Exception e) {

                android.util.Log.e(
                        "ChickenCo",
                        "Failed to load featured products",
                        e
                );
            }

        }).start();
    }

    private boolean sameProductName(String first, String second) {

        return normalizeName(first).equals(normalizeName(second));
    }

    private String normalizeName(String value) {

        if (value == null) {
            return "";
        }

        return value.toLowerCase(Locale.US)
                .replace("&", "and")
                .replaceAll("[^a-z0-9]", "");
    }

    private double readPrice(JSONObject product) {

        String[] fields = {
                "price",
                "selling_price",
                "unit_price",
                "product_price"
        };

        for (String field : fields) {

            Object value = product.opt(field);

            if (value == null || value == JSONObject.NULL) {
                continue;
            }

            try {

                if (value instanceof Number) {
                    double amount = ((Number) value).doubleValue();

                    if (amount > 0) {
                        return amount;
                    }
                }

                String clean = value.toString()
                        .replace("₦", "")
                        .replace(",", "")
                        .replace(" ", "")
                        .trim();

                double amount = Double.parseDouble(clean);

                if (amount > 0) {
                    return amount;
                }

            } catch (Exception ignored) {
            }
        }

        return 0;
    }

    private String resolveImageUrl(String image) {

        if (image == null || image.trim().isEmpty()) {
            return "";
        }

        image = image.trim();

        if (image.startsWith("https://")
                || image.startsWith("http://")) {
            return image;
        }

        if (image.startsWith("/")) {
            return "https://uhd.com.ng" + image;
        }

        if (image.startsWith("upload/")) {
            return "https://uhd.com.ng/chickennco/" + image;
        }

        return MENU_IMAGES + image;
    }

    private void addDish(FeaturedDish dish) {

        if (dish.productId <= 0) {

            Toast.makeText(
                    this,
                    "This meal is not currently available in the live menu.",
                    Toast.LENGTH_LONG
            ).show();

            openMenu();
            return;
        }

        String imageUrl = getFeaturedImage(dish);

        Dish item = new Dish(
                dish.productId,
                dish.name,
                dish.description,
                dish.productCategory,
                imageUrl,
                dish.price,
                true
        );

        CartManager.getInstance().add(item);

        updateBasketCount();

        Toast.makeText(
                this,
                dish.name + " added to your basket",
                Toast.LENGTH_SHORT
        ).show();
    }

    // ==================================================
    // FOOD EXPERIENCE STRIP
    // ==================================================

    private void buildExperienceSection() {

        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(20), dp(28), dp(20), dp(22));

        content.addView(section);

        TextView eyebrow = txt(
                "THE GOOD STUFF", 10, GOLD, true
        );
        eyebrow.setLetterSpacing(0.12f);
        section.addView(eyebrow);

        TextView title = txt(
                "Feast your eyes.", 25, WHITE, true
        );
        title.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );
        title.setPadding(0, dp(5), 0, dp(5));
        section.addView(title);

        TextView desc = txt(
                "A taste of the delicious moments waiting for you.",
                14, CREAM, false
        );
        section.addView(desc);

        HorizontalScrollView horizontal =
                new HorizontalScrollView(this);

        horizontal.setHorizontalScrollBarEnabled(false);
        horizontal.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout.LayoutParams hp =
                new LinearLayout.LayoutParams(-1, dp(165));

        hp.topMargin = dp(16);
        section.addView(horizontal, hp);

        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        horizontal.addView(strip);

        for (FeaturedDish dish : dishes) {

            FrameLayout tile = new FrameLayout(this);

            LinearLayout.LayoutParams tp =
                    new LinearLayout.LayoutParams(
                            dp(225), dp(155)
                    );

            tp.rightMargin = dp(12);
            strip.addView(tile, tp);

            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackground(shape(BURGUNDY, 16));
            image.setClipToOutline(true);

            tile.addView(
                    image,
                    new FrameLayout.LayoutParams(-1, -1)
            );

            loadImage(image, getFeaturedImage(dish));

            View overlay = new View(this);

            GradientDrawable shade = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{
                            0x00000000,
                            0xCC000000
                    }
            );

            overlay.setBackground(shade);

            tile.addView(
                    overlay,
                    new FrameLayout.LayoutParams(-1, -1)
            );

            TextView label = txt(
                    dish.name, 15, WHITE, true
            );
            label.setPadding(
                    dp(13), 0, dp(10), dp(12)
            );

            FrameLayout.LayoutParams lp =
                    new FrameLayout.LayoutParams(
                            -1, -2, Gravity.BOTTOM
                    );

            tile.addView(label, lp);
            tile.setOnClickListener(v -> openMenu());
        }
    }

    // ==================================================
    // SERVICES SECTION
    // ==================================================

    private void buildServicesSection() {

        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(18), dp(22), dp(18), dp(24));

        content.addView(section);

        TextView eyebrow = txt(
                "MORE FROM CHICKEN & CO", 10, GOLD, true
        );
        eyebrow.setLetterSpacing(0.12f);
        section.addView(eyebrow);

        TextView title = txt(
                "Your Chicken & Co", 25, WHITE, true
        );
        title.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );
        title.setPadding(0, dp(6), 0, dp(5));
        section.addView(title);

        TextView description = txt(
                "Everything you need for a delicious experience.",
                14, CREAM, false
        );
        section.addView(description);

        addServiceCard(
                section,
                "📦",
                "MY ORDERS",
                "View your previous orders and track order details.",
                this::openOrders
        );

        addServiceCard(
                section,
                "🎉",
                "CUSTOM ORDER",
                "Request special meals for celebrations and events.",
                this::openCustomOrder
        );

        addServiceCard(
                section,
                "🎵",
                "RESTAURANT MUSIC",
                "Explore the music available from Chicken & Co.",
                this::openMusic
        );

        addServiceCard(
                section,
                "👤",
                "MY ACCOUNT",
                "Sign in, create an account or manage your profile.",
                this::showAccount
        );
    }

    private void addServiceCard(
            LinearLayout parent,
            String icon,
            String heading,
            String description,
            Runnable action
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(15), dp(14), dp(15));
        card.setBackground(shape(BG2, 16));

        LinearLayout.LayoutParams cp =
                new LinearLayout.LayoutParams(-1, -2);

        cp.topMargin = dp(11);
        parent.addView(card, cp);

        TextView symbol = txt(icon, 27, WHITE, true);
        symbol.setGravity(Gravity.CENTER);

        card.addView(
                symbol,
                new LinearLayout.LayoutParams(dp(48), dp(48))
        );

        LinearLayout textGroup = new LinearLayout(this);
        textGroup.setOrientation(LinearLayout.VERTICAL);
        textGroup.setPadding(dp(12), 0, dp(5), 0);

        card.addView(
                textGroup,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        TextView name = txt(heading, 13, GOLD, true);
        textGroup.addView(name);

        TextView desc = txt(
                description, 12, CREAM, false
        );
        desc.setPadding(0, dp(5), 0, 0);
        desc.setLineSpacing(dp(3), 1.05f);
        textGroup.addView(desc);

        TextView arrow = txt("›", 30, GOLD, true);
        card.addView(arrow);

        card.setOnClickListener(v -> action.run());
    }

    // ==================================================
    // ORDER PROMOTION
    // ==================================================

    private void buildOrderBanner() {

        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setPadding(dp(21), dp(23), dp(21), dp(23));
        banner.setBackground(shape(GOLD, 22));

        LinearLayout.LayoutParams bp =
                new LinearLayout.LayoutParams(-1, -2);

        bp.setMargins(dp(16), dp(8), dp(16), dp(23));
        content.addView(banner, bp);

        TextView tag = txt(
                "✦  SOMETHING DELICIOUS IS CALLING",
                10, BG, true
        );
        tag.setLetterSpacing(0.08f);
        banner.addView(tag);

        TextView title = txt(
                "Good food.\nGreat company.",
                31, BG, true
        );

        title.setTypeface(
                Typeface.create("sans-serif-black", Typeface.BOLD)
        );
        title.setLineSpacing(dp(-1), 1f);
        title.setPadding(0, dp(10), 0, dp(9));
        banner.addView(title);

        TextView body = txt(
                "Make today a little more delicious. "
                        + "Explore the menu and find your new favourite.",
                14, BG, false
        );

        body.setLineSpacing(dp(4), 1.1f);
        banner.addView(body);

        Button order = makeButton(
                "ORDER SOMETHING DELICIOUS  →",
                BG, WHITE
        );

        LinearLayout.LayoutParams op =
                new LinearLayout.LayoutParams(-1, dp(53));

        op.topMargin = dp(18);
        banner.addView(order, op);

        order.setOnClickListener(v -> openMenu());
    }

    // ==================================================
    // FOOTER
    // ==================================================

    private void buildFooter() {

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(dp(15), dp(12), dp(15), dp(25));

        content.addView(footer);

        TextView name = txt(
                "CHICKEN & CO", 17, WHITE, true
        );
        name.setLetterSpacing(0.13f);
        name.setGravity(Gravity.CENTER);
        footer.addView(name);

        TextView slogan = txt(
                "GOOD FOOD. GREAT MOMENTS.", 9, GOLD, true
        );
        slogan.setLetterSpacing(0.12f);
        slogan.setGravity(Gravity.CENTER);
        slogan.setPadding(0, dp(5), 0, 0);
        footer.addView(slogan);

        TextView credit = txt(
                "A little happiness in every bite.",
                11, CREAM, false
        );
        credit.setGravity(Gravity.CENTER);
        credit.setPadding(0, dp(12), 0, 0);
        footer.addView(credit);
    }

    // ==================================================
    // FIXED BOTTOM NAVIGATION
    // ==================================================

    private void buildBottomNavigation() {

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(CREAM);
        nav.setElevation(dp(14));
        nav.setPadding(dp(5), dp(5), dp(5), dp(5));

        root.addView(
                nav,
                new LinearLayout.LayoutParams(-1, dp(68))
        );

        addNav(nav, "⌂", "HOME", true,
                this::scrollToTop);

        addNav(nav, "☰", "MENU", false,
                this::openMenu);

        addNav(nav, "🛒", "BASKET", false,
                this::showBasket);

        addNav(nav, "●", "ABOUT", false,
                this::openAbout);
    }

    private void scrollToTop() {

        if (content != null && content.getParent() instanceof ScrollView) {
            ((ScrollView) content.getParent()).smoothScrollTo(0, 0);
        }
    }

    private void addNav(
            LinearLayout parent,
            String icon,
            String label,
            boolean selected,
            Runnable action
    ) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);

        parent.addView(
                item,
                new LinearLayout.LayoutParams(0, -1, 1)
        );

        TextView symbol = txt(
                icon, 22, selected ? RED : MUTED, true
        );
        symbol.setGravity(Gravity.CENTER);
        item.addView(symbol);

        TextView caption = txt(
                label, 9, selected ? RED : MUTED, true
        );
        caption.setGravity(Gravity.CENTER);
        caption.setPadding(0, dp(2), 0, 0);
        item.addView(caption);

        item.setOnClickListener(v -> action.run());
    }

    // ==================================================
    // BASKET AND CHECKOUT
    // ==================================================

    private void showBasket() {

        int count = CartManager.getInstance().getItemCount();
        double total = CartManager.getInstance().getTotal();

        if (count <= 0) {

            new AlertDialog.Builder(this)
                    .setTitle("Your Basket")
                    .setMessage(
                            "Your basket is currently empty.\n\n"
                                    + "Explore our delicious menu and add "
                                    + "your favourite meals."
                    )
                    .setPositiveButton(
                            "EXPLORE MENU",
                            (dialog, which) -> openMenu()
                    )
                    .setNegativeButton("CLOSE", null)
                    .show();

            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Your Basket")
                .setMessage(
                        "Items: " + count
                                + "\n\nTotal: ₦" + formatPrice(total)
                                + "\n\nReady to complete your order?"
                )
                .setPositiveButton(
                        "PROCEED TO CHECKOUT",
                        (dialog, which) -> openCheckout()
                )
                .setNeutralButton(
                        "CONTINUE SHOPPING",
                        (dialog, which) -> openMenu()
                )
                .setNegativeButton("CLOSE", null)
                .show();
    }

    private void openCheckout() {
        startActivity(
                new Intent(this, CheckoutActivity.class)
        );
    }

    // ==================================================
    // ACCOUNT AND ACTIVITY NAVIGATION
    // ==================================================

    private void openLogin() {
        startActivity(
                new Intent(this, LoginActivity.class)
        );
    }

    private void openRegister() {
        startActivity(
                new Intent(this, RegisterActivity.class)
        );
    }

    private void openOrders() {
        startActivity(
                new Intent(this, OrderHistoryActivity.class)
        );
    }

    private void openCustomOrder() {
        startActivity(
                new Intent(this, CustomOrderActivity.class)
        );
    }

    private void openMusic() {
        startActivity(
                new Intent(this, MusicActivity.class)
        );
    }

    private void showAccount() {

        String token = ApiClient.token(this);

        boolean loggedIn =
                token != null && !token.trim().isEmpty();

        if (!loggedIn) {

            String[] options = {
                    "Sign In",
                    "Create Account",
                    "Continue as Guest",
                    "Close"
            };

            new AlertDialog.Builder(this)
                    .setTitle("My Account")
                    .setItems(options, (dialog, which) -> {

                        if (which == 0) {
                            openLogin();
                        } else if (which == 1) {
                            openRegister();
                        }

                    })
                    .show();

        } else {

            String[] options = {
                    "My Orders",
                    "Custom Order",
                    "Restaurant Music",
                    "Close"
            };

            new AlertDialog.Builder(this)
                    .setTitle("My Account")
                    .setItems(options, (dialog, which) -> {

                        if (which == 0) {
                            openOrders();
                        } else if (which == 1) {
                            openCustomOrder();
                        } else if (which == 2) {
                            openMusic();
                        }

                    })
                    .show();
        }
    }

    // ==================================================
    // MAIN NAVIGATION
    // ==================================================

    private void openMenu() {
        startActivity(
                new Intent(this, MenuActivity.class)
        );
    }

    private void openAbout() {
        startActivity(
                new Intent(this, AboutActivity.class)
        );
    }

    // ==================================================
    // IMAGE LOADING
    // ==================================================

    private void loadImage(ImageView image, String imageUrl) {

        if (image == null
                || imageUrl == null
                || imageUrl.trim().isEmpty()
                || imageExecutor == null
                || imageExecutor.isShutdown()) {
            return;
        }

        image.setTag(imageUrl);

        imageExecutor.execute(() -> {

            HttpURLConnection connection = null;
            Bitmap bitmap = null;

            try {

                URL url = new URL(imageUrl);

                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(12000);
                connection.setReadTimeout(15000);
                connection.setRequestMethod("GET");
                connection.setDoInput(true);
                connection.connect();

                int responseCode = connection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {

                    try (InputStream input =
                                 connection.getInputStream()) {
                        bitmap = BitmapFactory.decodeStream(input);
                    }
                }

                if (bitmap != null) {

                    Bitmap finalBitmap = bitmap;

                    runOnUiThread(() -> {

                        if (!isFinishing()
                                && !isDestroyed()
                                && image.getParent() != null
                                && imageUrl.equals(image.getTag())) {

                            image.setImageBitmap(finalBitmap);
                        }
                    });
                }

            } catch (Exception e) {

                android.util.Log.e(
                        "ChickenCo",
                        "Image loading failed: " + imageUrl,
                        e
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // ==================================================
    // UI HELPERS
    // ==================================================

    private TextView txt(
            String value,
            int size,
            int color,
            boolean bold
    ) {

        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setIncludeFontPadding(true);

        view.setTypeface(
                Typeface.create(
                        "sans-serif",
                        bold ? Typeface.BOLD : Typeface.NORMAL
                )
        );

        return view;
    }

    private Button makeButton(
            String label,
            int background,
            int foreground
    ) {

        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setTextColor(foreground);
        button.setAllCaps(false);

        button.setTypeface(
                Typeface.create(
                        "sans-serif-black",
                        Typeface.BOLD
                )
        );

        button.setPadding(dp(12), 0, dp(12), 0);
        button.setBackground(shape(background, 14));

        return button;
    }

    private GradientDrawable shape(
            int color,
            int radius
    ) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private void addSpace(
            LinearLayout parent,
            int height
    ) {

        View space = new View(this);

        parent.addView(
                space,
                new LinearLayout.LayoutParams(1, dp(height))
        );
    }

    private int dp(float value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private String formatPrice(double value) {

        return String.format(
                Locale.US,
                "%,.0f",
                value
        );
    }

    // ==================================================
    // CLEANUP
    // ==================================================

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (imageExecutor != null) {
            imageExecutor.shutdownNow();
        }
    }
}
